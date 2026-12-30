package com.example.ui.walkthrough3d

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.BuildConfig
import com.example.graphics.GraphicsPresetConfig
import com.example.graphics.GraphicsQualityLevel
import com.example.model.LiveWalkthroughRepository
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import com.example.ui.components.WalkthroughEntityState
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal data class ProjectedLabel3d(
  val text: String,
  val screenPos: Offset,
  val accentColor: Color,
  val priority: Float,
  val isPoi: Boolean,
)

internal class Gl3dWalkthroughRenderer(
  private val onLabelsProjected: (List<ProjectedLabel3d>) -> Unit,
  private val onStatsUpdated: (Gl3dPerformanceStats) -> Unit,
) : GLSurfaceView.Renderer {

  private var programId = 0
  private var skyProgramId = 0

  // Main PBR shader handles
  private var uMvpHandle = 0
  private var uModelHandle = 0
  private var uTexHandle = 0
  private var uUseTexHandle = 0
  private var uTintHandle = 0
  private var uLightDirHandle = 0
  private var uLightColorHandle = 0
  private var uSkyColorHandle = 0
  private var uGroundBounceHandle = 0
  private var uFogColorHandle = 0
  private var uFogRangeHandle = 0
  private var uCamPosHandle = 0
  private var uSpecParamsHandle = 0
  private var uPbrParamsHandle = 0
  private var uUvOffsetHandle = 0
  private var uPostParamsHandle = 0

  // Sky dome handles
  private var uSkyMvpHandle = 0
  private var uSkyTopHandle = 0
  private var uSkyHorizonHandle = 0
  private var uSkySunDirHandle = 0
  private var uSkySunColorHandle = 0

  private val textureAtlas = Gl3dTextureAtlas()
  private var dynamicMeshes: Gl3dDynamicMeshes? = null

  // Progressive 2-stage static batches
  private var terrainMeshes: List<GpuMesh> = emptyList()
  private var structureMeshes: List<GpuMesh> = emptyList()
  private var satellitePadMesh: GpuMesh? = null
  private var satelliteTexId: Int = 0
  private var customGlbAssets: List<GlbGpuAsset> = emptyList()

  private var builtWorldId: String? = null
  private var builtLodTier: Gl3dLodTier = Gl3dLodTier.HIGH
  private var builtTerrainGrid: Int = 48
  private var builtDetailTier: Int = 2
  private var builtPropDensity: Float = 0.9f
  private var loadedTexMaxSize: Int = 0
  private var lastRequestedAniso: Float = 0f
  private var lastViewDistance: Float = 0f
  private var stage1Built = false
  private var stage2Built = false
  private var smoothedCamDist = 132f
  private var smoothedCamElev = 60f

  @Volatile var activeWorld: WalkthroughWorldSpec? = null
  @Volatile var activeState: WalkthroughEntityState? = null
  @Volatile var highAerialCamera: Boolean = false
  @Volatile var graphicsConfig: GraphicsPresetConfig = GraphicsQualityLevel.HIGH.config()
  @Volatile var qualityPreset: Gl3dQualityPreset = Gl3dQualityPreset.AUTO
  @Volatile var isLowRamDevice: Boolean = false
  @Volatile var satelliteEnabled: Boolean = false
  @Volatile var shadowsEnabled: Boolean = true
  @Volatile var cameraPitchDeg: Float = 26f
  @Volatile var cameraDistanceScale: Float = 1.0f
  @Volatile var steerAngleDeg: Float = 0f
  @Volatile var wheelSpinDeg: Float = 0f
  @Volatile var playerJumpHeight: Float = 0f
  @Volatile var playerVerticalVel: Float = 0f
  @Volatile var playerLandingSquash: Float = 0f
  @Volatile var pendingSatelliteBitmap: Bitmap? = null
  @Volatile var pendingSatelliteUvRect: Gl3dTerrainGeoProvider.UvRect = Gl3dTerrainGeoProvider.UvRect(0f, 0f, 1f, 1f)
  @Volatile var satelliteBitmapDirty: Boolean = false
  @Volatile var pendingGlbModel: ParsedGlbModel? = null
  @Volatile var glbModelDirty: Boolean = false
  @Volatile var speedPullbackFactor: Float = 0f

  private var viewWidth = 1
  private var viewHeight = 1
  private var lastLabelPostMs = 0L
  private var lastStatsPostMs = 0L
  private var frameCounter = 0
  private var fpsWindowStartMs = 0L
  private var currentFps = 60

  private val projMatrix = FloatArray(16)
  private val viewMatrix = FloatArray(16)
  private val vpMatrix = FloatArray(16)
  private val modelMatrix = FloatArray(16)
  private val mvpMatrix = FloatArray(16)
  private val tmpWorldPt = FloatArray(4)
  private val tmpClipPt = FloatArray(4)
  private val projectedBuffer = ArrayList<ProjectedLabel3d>(32)

  // Reusable lighting arrays (zero per-frame heap allocations!)
  private val skyTopArr = FloatArray(3)
  private val skyHorArr = FloatArray(3)
  private val lightDirArr = FloatArray(3)
  private val lightColArr = FloatArray(3)
  private val skyAmbArr = FloatArray(3)
  private val bounceAmbArr = FloatArray(3)
  private val sunColArr = FloatArray(3)

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    // Reset stale GL handles if EGL context was recreated
    programId = 0
    skyProgramId = 0
    satelliteTexId = 0
    terrainMeshes = emptyList()
    structureMeshes = emptyList()
    satellitePadMesh = null
    customGlbAssets = emptyList()
    dynamicMeshes = null

    GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    GLES20.glDepthFunc(GLES20.GL_LEQUAL)
    GLES20.glDisable(GLES20.GL_CULL_FACE)
    GLES20.glEnable(GLES20.GL_BLEND)
    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

    programId = compileProgram(MAIN_VERTEX_SHADER, MAIN_FRAGMENT_SHADER, "MainPBR")
    uMvpHandle = GLES20.glGetUniformLocation(programId, "uMvp")
    uModelHandle = GLES20.glGetUniformLocation(programId, "uModel")
    uTexHandle = GLES20.glGetUniformLocation(programId, "uTex")
    uUseTexHandle = GLES20.glGetUniformLocation(programId, "uUseTex")
    uTintHandle = GLES20.glGetUniformLocation(programId, "uTint")
    uLightDirHandle = GLES20.glGetUniformLocation(programId, "uLightDir")
    uLightColorHandle = GLES20.glGetUniformLocation(programId, "uLightColor")
    uSkyColorHandle = GLES20.glGetUniformLocation(programId, "uSkyColor")
    uGroundBounceHandle = GLES20.glGetUniformLocation(programId, "uGroundBounce")
    uFogColorHandle = GLES20.glGetUniformLocation(programId, "uFogColor")
    uFogRangeHandle = GLES20.glGetUniformLocation(programId, "uFogRange")
    uCamPosHandle = GLES20.glGetUniformLocation(programId, "uCamPos")
    uSpecParamsHandle = GLES20.glGetUniformLocation(programId, "uSpecParams")
    uPbrParamsHandle = GLES20.glGetUniformLocation(programId, "uPbrParams")
    uUvOffsetHandle = GLES20.glGetUniformLocation(programId, "uUvOffset")
    uPostParamsHandle = GLES20.glGetUniformLocation(programId, "uPostParams")

    skyProgramId = compileProgram(SKY_VERTEX_SHADER, SKY_FRAGMENT_SHADER, "SkyDome")
    uSkyMvpHandle = GLES20.glGetUniformLocation(skyProgramId, "uMvp")
    uSkyTopHandle = GLES20.glGetUniformLocation(skyProgramId, "uTopColor")
    uSkyHorizonHandle = GLES20.glGetUniformLocation(skyProgramId, "uHorizonColor")
    uSkySunDirHandle = GLES20.glGetUniformLocation(skyProgramId, "uSunDir")
    uSkySunColorHandle = GLES20.glGetUniformLocation(skyProgramId, "uSunColor")

    val cfg = graphicsConfig
    textureAtlas.loadAll(cfg.textureMaxSize, cfg.anisotropyLevel)
    loadedTexMaxSize = cfg.textureMaxSize
    lastRequestedAniso = cfg.anisotropyLevel
    dynamicMeshes = Gl3dDynamicMeshes.create()
    builtWorldId = null
    lastViewDistance = 0f
    stage1Built = false
    stage2Built = false
    fpsWindowStartMs = System.currentTimeMillis()
    if (pendingSatelliteBitmap != null) satelliteBitmapDirty = true
    if (pendingGlbModel != null) glbModelDirty = true
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
    viewWidth = width.coerceAtLeast(1)
    viewHeight = height.coerceAtLeast(1)
    GLES20.glViewport(0, 0, viewWidth, viewHeight)
    val aspect = viewWidth.toFloat() / viewHeight.toFloat()
    val farPlane = graphicsConfig.viewDistance.coerceAtLeast(1200f)
    lastViewDistance = farPlane
    Matrix.perspectiveM(projMatrix, 0, 52f, aspect, 4f, farPlane)
  }

  override fun onDrawFrame(gl: GL10?) {
    if (programId == 0 || skyProgramId == 0) return
    val world = activeWorld ?: return
    val state = activeState ?: return
    val dyn = dynamicMeshes ?: return

    val cfg = graphicsConfig
    val worldSpan = world.worldHalfWidth.coerceAtLeast(world.worldHalfDepth)
    val worldViewScale = (worldSpan / 580f).coerceIn(1.0f, 2.75f)
    val desiredFarPlane = maxOf(cfg.viewDistance * worldViewScale, worldSpan * 2.45f).coerceAtLeast(1800f)
    if (kotlin.math.abs(lastViewDistance - desiredFarPlane) > 10f) {
      val aspect = viewWidth.toFloat() / viewHeight.toFloat()
      lastViewDistance = desiredFarPlane
      Matrix.perspectiveM(projMatrix, 0, 52f, aspect, 4f, lastViewDistance)
    }

    if (loadedTexMaxSize != cfg.textureMaxSize) {
      textureAtlas.loadAll(cfg.textureMaxSize, cfg.anisotropyLevel)
      loadedTexMaxSize = cfg.textureMaxSize
      lastRequestedAniso = cfg.anisotropyLevel
    } else if (kotlin.math.abs(lastRequestedAniso - cfg.anisotropyLevel) > 0.1f) {
      textureAtlas.updateAnisotropy(cfg.anisotropyLevel)
      lastRequestedAniso = cfg.anisotropyLevel
    }

    val desiredLod =
      Gl3dLodAndMemoryManager.selectLod(
        distanceToCamera = if (highAerialCamera) 340f else 150f,
        config = cfg,
        isLowRamDevice = isLowRamDevice,
      )

    if (builtWorldId != world.id) {
      disposeWorldMeshes()
      builtWorldId = world.id
      builtLodTier = desiredLod
      builtTerrainGrid = cfg.terrainGridSize
      builtDetailTier = cfg.modelDetailTier
      builtPropDensity = cfg.propDensity
      stage1Built = false
      stage2Built = false
    } else {
      if (builtTerrainGrid != cfg.terrainGridSize && stage1Built) {
        disposeMeshList(terrainMeshes)
        terrainMeshes = emptyList()
        builtTerrainGrid = cfg.terrainGridSize
        stage1Built = false
      }
      if ((desiredLod != builtLodTier || builtDetailTier != cfg.modelDetailTier || kotlin.math.abs(builtPropDensity - cfg.propDensity) > 0.04f) && stage2Built) {
        disposeMeshList(structureMeshes)
        structureMeshes = emptyList()
        builtLodTier = desiredLod
        builtDetailTier = cfg.modelDetailTier
        builtPropDensity = cfg.propDensity
        stage2Built = false
      }
    }

    if (!stage1Built) {
      terrainMeshes = Gl3dWorldBuilder.buildTerrainAndRoadsStage(world, terrainGridSize = builtTerrainGrid)
      if (satellitePadMesh == null) {
        satellitePadMesh = Gl3dWorldBuilder.buildGeoSatellitePadOverlay(world, pendingSatelliteUvRect)
      }
      stage1Built = true
    } else if (!stage2Built) {
      structureMeshes = Gl3dWorldBuilder.buildStructuresAndPropsStage(
        world = world,
        lod = builtLodTier,
        modelDetailTier = builtDetailTier,
        propDensity = builtPropDensity,
      )
      stage2Built = true
    }

    // Upload real satellite mosaic texture & rebuild pad mesh with exact Web Mercator UVs
    if (satelliteBitmapDirty) {
      satelliteBitmapDirty = false
      val bmp = pendingSatelliteBitmap
      if (satelliteTexId != 0) {
        GLES20.glDeleteTextures(1, intArrayOf(satelliteTexId), 0)
        satelliteTexId = 0
      }
      if (bmp != null && !bmp.isRecycled) {
        satelliteTexId = uploadExternalBitmapTexture(bmp)
      }
      satellitePadMesh?.let { GLES20.glDeleteBuffers(1, intArrayOf(it.vboId), 0) }
      satellitePadMesh = Gl3dWorldBuilder.buildGeoSatellitePadOverlay(world, pendingSatelliteUvRect)
    }

    // Upload GLB model & embedded textures, disposing previous assets safely
    if (glbModelDirty) {
      glbModelDirty = false
      disposeGlbAssets()
      customGlbAssets = pendingGlbModel?.let { GlbGltfLoader.uploadToGpuAssets(it) }.orEmpty()
    }

    applyLightingPalette(state.dayPhase)

    GLES20.glClearColor(skyHorArr[0], skyHorArr[1], skyHorArr[2], 1f)
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

    // Orbit + Vertical Pitch + Vehicle/Aerial Smooth Blend + Collision Clamp
    val camYawRad = Math.toRadians(state.cameraYawDeg.toDouble())
    val modeBaseDist =
      when {
        highAerialCamera -> (worldSpan * 0.44f).coerceIn(310f, 680f)
        state.inVehicle -> 178f
        else -> 132f
      } * cameraDistanceScale.coerceIn(0.65f, 1.55f)
    val zoomScale = (world.defaultZoom / state.zoom.coerceIn(0.6f, 2.6f)).coerceIn(0.45f, 1.95f)
    val targetDist = (modeBaseDist + speedPullbackFactor * (if (highAerialCamera) 24f else 32f)) * zoomScale
    val pitchRad =
      Math.toRadians(
        (if (highAerialCamera) cameraPitchDeg.coerceIn(38f, 76f) else cameraPitchDeg.coerceIn(14f, 68f)).toDouble(),
      )
    val targetHoriz = (targetDist * cos(pitchRad)).toFloat().coerceAtLeast(36f)
    val targetElev = (targetDist * sin(pitchRad)).toFloat().coerceAtLeast(22f)

    // Smooth camera transition when switching between foot, SUV, and aerial modes
    smoothedCamDist += (targetHoriz - smoothedCamDist) * 0.14f
    smoothedCamElev += (targetElev - smoothedCamElev) * 0.14f

    val groundTargetY = Gl3dTerrainGeoProvider.sampleWalkableSurfaceY(world, state.cameraX, state.cameraY)
    val targetX = state.cameraX
    val targetY = groundTargetY + (if (highAerialCamera) 8f else if (state.inVehicle) 14f else 12f)
    val targetZ = state.cameraY

    val rawCamX = targetX + sin(camYawRad).toFloat() * smoothedCamDist
    val rawCamY = targetY + smoothedCamElev
    val rawCamZ = targetZ + cos(camYawRad).toFloat() * smoothedCamDist
    val camTerrainY = Gl3dTerrainGeoProvider.sampleTerrainLocalY(rawCamX, rawCamZ, world.worldHalfWidth, world.worldHalfDepth)

    val (camX, camY, camZ) =
      if (highAerialCamera) {
        Triple(rawCamX, rawCamY.coerceAtLeast(camTerrainY + 18f), rawCamZ)
      } else {
        LiveWalkthroughRepository.resolveCameraCollision(world, targetX, targetZ, rawCamX, rawCamY, rawCamZ, camTerrainY, clearance = 8f)
      }

    Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
    Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

    var drawCalls = 0
    var totalVerts = 0

    // 1. Sky Dome
    GLES20.glDepthMask(false)
    GLES20.glUseProgram(skyProgramId)
    Matrix.setIdentityM(modelMatrix, 0)
    Matrix.translateM(modelMatrix, 0, camX, 0f, camZ)
    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uSkyMvpHandle, 1, false, mvpMatrix, 0)
    GLES20.glUniform3fv(uSkyTopHandle, 1, skyTopArr, 0)
    GLES20.glUniform3fv(uSkyHorizonHandle, 1, skyHorArr, 0)
    GLES20.glUniform3fv(uSkySunDirHandle, 1, lightDirArr, 0)
    GLES20.glUniform3fv(uSkySunColorHandle, 1, sunColArr, 0)
    drawRawVboPositionOnly(dyn.skyDome)
    drawCalls++
    GLES20.glDepthMask(true)

    // 2. Main PBR Pipeline
    GLES20.glUseProgram(programId)
    GLES20.glUniform3fv(uLightDirHandle, 1, lightDirArr, 0)
    GLES20.glUniform3fv(uLightColorHandle, 1, lightColArr, 0)
    GLES20.glUniform3fv(uSkyColorHandle, 1, skyAmbArr, 0)
    GLES20.glUniform3fv(uGroundBounceHandle, 1, bounceAmbArr, 0)
    GLES20.glUniform3fv(uFogColorHandle, 1, skyHorArr, 0)
    GLES20.glUniform2f(uFogRangeHandle, cfg.fogStart * worldViewScale, cfg.fogEnd * worldViewScale)
    GLES20.glUniform3f(uPostParamsHandle, cfg.aoStrength, cfg.reflectionQuality / 3f, cfg.postProcessQuality / 3f)
    GLES20.glUniform3f(uCamPosHandle, camX, camY, camZ)
    GLES20.glUniform1i(uTexHandle, 0)

    Matrix.setIdentityM(modelMatrix, 0)
    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uModelHandle, 1, false, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, mvpMatrix, 0)
    GLES20.glUniform4f(uTintHandle, 1f, 1f, 1f, 1f)
    GLES20.glUniform1f(uUseTexHandle, 1f)

    for (mesh in terrainMeshes) {
      GLES20.glUniform2f(uUvOffsetHandle, 0f, 0f)
      GLES20.glUniform3f(uSpecParamsHandle, mesh.shininess, mesh.specStrength, mesh.emissive)
      GLES20.glUniform2f(uPbrParamsHandle, mesh.metallic, mesh.roughness)
      GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
      GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureAtlas.idOf(mesh.texture))
      drawMeshVbo(mesh)
      drawCalls++
      totalVerts += mesh.vertexCount
    }

    // Real geo-referenced satellite mosaic draped with exact Web Mercator UV cropping
    if (satelliteEnabled && satelliteTexId != 0) {
      satellitePadMesh?.let { sat ->
        GLES20.glUniform2f(uUvOffsetHandle, 0f, 0f)
        GLES20.glUniform3f(uSpecParamsHandle, sat.shininess, sat.specStrength, 0.04f)
        GLES20.glUniform2f(uPbrParamsHandle, 0f, 0.90f)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, satelliteTexId)
        drawMeshVbo(sat)
        drawCalls++
        totalVerts += sat.vertexCount
      }
    }

    // Optional sun-aligned ground contact shadows under major buildings, towers & tanks
    val effectiveShadows = shadowsEnabled && cfg.shadowsEnabled && state.dayPhase != WalkthroughDayPhase.NIGHT
    if (effectiveShadows) {
      val shadowOpacity = (0.24f + cfg.shadowQuality * 0.08f).coerceAtMost(0.46f)
      drawCalls +=
        Gl3dDynamicDrawer.drawStructureContactShadows(
          renderer = this,
          meshes = dyn,
          world = world,
          camX = camX,
          camZ = camZ,
          sunDirX = lightDirArr[0],
          sunDirZ = lightDirArr[2],
          sunElev = lightDirArr[1],
          maxDrawDist = cfg.shadowDistance,
          shadowOpacity = shadowOpacity,
        )
    }

    // Restore identity matrix before drawing static world batches
    Matrix.setIdentityM(modelMatrix, 0)
    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uModelHandle, 1, false, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, mvpMatrix, 0)
    GLES20.glUniform4f(uTintHandle, 1f, 1f, 1f, 1f)
    GLES20.glUniform1f(uUseTexHandle, 1f)

    for (mesh in structureMeshes) {
      val waterScroll = if (mesh.texture == GlMatTex.WATER_POND) (state.pulseTime * 0.045f) % 1f else 0f
      val emBoost =
        when {
          mesh.texture == GlMatTex.GLASS_OFFICE && state.dayPhase == WalkthroughDayPhase.NIGHT -> 0.58f
          mesh.texture == GlMatTex.SOLID_WHITE && state.dayPhase != WalkthroughDayPhase.DAY -> 0.85f
          else -> mesh.emissive
        }
      GLES20.glUniform2f(uUvOffsetHandle, waterScroll, waterScroll * 0.6f)
      GLES20.glUniform3f(uSpecParamsHandle, mesh.shininess, mesh.specStrength, emBoost)
      GLES20.glUniform2f(uPbrParamsHandle, mesh.metallic, mesh.roughness)
      GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
      GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureAtlas.idOf(mesh.texture))
      drawMeshVbo(mesh)
      drawCalls++
      totalVerts += mesh.vertexCount
    }

    // Optional imported/bundled glTF 2.0 (.glb) model with embedded baseColor textures
    if (customGlbAssets.isNotEmpty()) {
      val gx = world.spawnX + 38f
      val gz = world.spawnY - 22f
      val gy = Gl3dTerrainGeoProvider.sampleWalkableSurfaceY(world, gx, gz) + 6f
      val rot = (state.pulseTime * 18f) % 360f
      for (asset in customGlbAssets) {
        drawMeshAt(
          asset.mesh, gx, gy, gz, rot, 10f, 10f, 10f, 1f, 1f, 1f, 1f,
          useTex = asset.textureId != 0,
          customTextureId = asset.textureId,
        )
        drawCalls++
        totalVerts += asset.mesh.vertexCount
      }
    }

    // 4. Dynamic Entities grounded accurately onto walkable roads/aprons/terrain
    GLES20.glUniform2f(uUvOffsetHandle, 0f, 0f)
    val vehGroundY = Gl3dTerrainGeoProvider.sampleWalkableSurfaceY(world, state.vehicleX, state.vehicleY)
    val bounce = if (speedPullbackFactor > 0.05f) sin(state.pulseTime * 11f) * 0.16f * speedPullbackFactor else 0f
    Gl3dDynamicDrawer.drawPatrolPickup(
      renderer = this,
      meshes = dyn,
      vx = state.vehicleX,
      vz = state.vehicleY,
      groundY = vehGroundY,
      headingRad = state.vehicleHeadingRad,
      accent = world.accentColor,
      pulseTime = state.pulseTime,
      nightMode = state.dayPhase != WalkthroughDayPhase.DAY,
      shadowsEnabled = shadowsEnabled && cfg.shadowsEnabled,
      sunDirX = lightDirArr[0],
      sunDirZ = lightDirArr[2],
      sunElev = lightDirArr[1],
      steerDeg = steerAngleDeg,
      wheelSpinDeg = wheelSpinDeg,
      suspensionBounce = bounce,
    )
    drawCalls += 32

    if (!state.inVehicle) {
      val plGroundY = Gl3dTerrainGeoProvider.sampleWalkableSurfaceY(world, state.playerX, state.playerY)
      Gl3dDynamicDrawer.drawEngineer(
        renderer = this,
        meshes = dyn,
        px = state.playerX,
        pz = state.playerY,
        groundY = plGroundY,
        jumpHeight = playerJumpHeight,
        verticalVel = playerVerticalVel,
        landingSquash = playerLandingSquash,
        headingRad = state.playerHeadingRad,
        walkCycle = state.walkCycle,
        isMoving = state.isMoving,
        isSprinting = state.isSprinting,
        shadowsEnabled = shadowsEnabled && cfg.shadowsEnabled,
        sunDirX = lightDirArr[0],
        sunDirZ = lightDirArr[2],
        sunElev = lightDirArr[1],
      )
      drawCalls += 36
    }

    // Distance-culled dust puffs
    if (cfg.effectsEnabled || state.inVehicle) {
      val maxDustDist = 420f + cfg.propDensity * 220f
      for (p in state.dust) {
        if (hypot(p.x - camX, p.y - camZ) > maxDustDist) continue
        val sz = p.size * 1.4f
        val py = Gl3dTerrainGeoProvider.sampleWalkableSurfaceY(world, p.x, p.y) + 1.4f + (1f - p.life) * 5f
        drawMeshAt(dyn.unitCylSolid, p.x, py, p.y, 0f, sz, sz * 0.55f, sz, 0.90f, 0.82f, 0.68f, (p.life * 0.45f).coerceIn(0f, 1f), useTex = false)
        drawCalls++
      }
    }

    // Distance & preset-culled HRSG steam plumes
    if (cfg.effectsEnabled && builtLodTier != Gl3dLodTier.LOW) {
      val maxPlumeDist = (680f + cfg.propDensity * 420f) * worldViewScale
      for (s in world.structures) {
        if (s.kind != WalkthroughStructureKind.HRSG_BLOCK) continue
        if (hypot(s.x - camX, s.y - camZ) > maxPlumeDist) continue
        val baseY = s.height * 1.95f + 4f
        val puffCount = if (cfg.postProcessQuality >= 2) 2 else 1
        for (k in 0..puffCount) {
          val phase = ((state.pulseTime * 0.35f + k * 0.33f) % 1f)
          val py = baseY + phase * 58f
          val driftX = s.x + phase * 22f
          val pz = s.y - s.depth * 0.12f - phase * 14f
          val puffSz = 7f + phase * 16f
          val alpha = (1f - phase) * 0.42f
          drawMeshAt(dyn.unitCylSolid, driftX, py, pz, 0f, puffSz, puffSz * 0.72f, puffSz, 0.95f, 0.96f, 0.98f, alpha, useTex = false, emissiveBoost = 0.25f)
          drawCalls++
        }
      }
    }

    drawCalls += Gl3dDynamicDrawer.drawPoiBeacons(this, dyn, world, state.activePoiId, state.pulseTime, camX, camZ)

    // 5. Rolling FPS & Performance Telemetry (~4 Hz)
    val nowMs = System.currentTimeMillis()
    frameCounter++
    if (nowMs - fpsWindowStartMs >= 500L) {
      val elapsedSec = ((nowMs - fpsWindowStartMs) / 1000f).coerceAtLeast(0.1f)
      currentFps = (frameCounter / elapsedSec).toInt().coerceIn(1, 120)
      frameCounter = 0
      fpsWindowStartMs = nowMs
    }
    if (nowMs - lastStatsPostMs > 260L) {
      lastStatsPostMs = nowMs
      val loadProg = if (stage2Built) 1f else if (stage1Built) 0.55f else 0.15f
      onStatsUpdated(
        Gl3dPerformanceStats(
          fps = currentFps,
          drawCalls = drawCalls,
          totalVertices = totalVerts,
          estimatedVramMb = Gl3dLodAndMemoryManager.estimateVramMb(
            totalVertices = totalVerts,
            textureMaxSize = cfg.textureMaxSize,
            hasSatelliteMosaic = satelliteEnabled && satelliteTexId != 0,
          ),
          activeLod = builtLodTier,
          loadedGlbCount = if (customGlbAssets.isNotEmpty()) 1 else 0,
          satelliteActive = satelliteEnabled && satelliteTexId != 0,
          loadProgress = loadProg,
          activePresetLabel = cfg.level.titleFa,
          renderScale = cfg.renderResolutionScale,
          anisotropyApplied = textureAtlas.activeAnisotropy,
        ),
      )
    }

    // 6. 3D -> 2D Screen Labels (~20 Hz, reusing pre-allocated buffer)
    if (nowMs - lastLabelPostMs > 45L) {
      lastLabelPostMs = nowMs
      if (state.showLabels) {
        projectedBuffer.clear()
        world.pois.forEach { poi ->
          val sp = projectToScreen(poi.x, if (poi.id == state.activePoiId) 76f else 62f, poi.y)
          if (sp != null) {
            val dist = hypot(poi.x - state.playerX, poi.y - state.playerY)
            projectedBuffer.add(
              ProjectedLabel3d(
                text = poi.titleFa,
                screenPos = sp,
                accentColor = poi.accentColor,
                priority = if (poi.id == state.activePoiId) -10000f else dist,
                isPoi = true,
              ),
            )
          }
        }
        world.structures.forEach { s ->
          val lbl = s.label ?: return@forEach
          val sp = projectToScreen(s.x, s.height + 16f, s.y)
          if (sp != null) {
            val dist = hypot(s.x - state.playerX, s.y - state.playerY)
            projectedBuffer.add(
              ProjectedLabel3d(
                text = lbl,
                screenPos = sp,
                accentColor = s.accentColor,
                priority = 550f + dist,
                isPoi = false,
              ),
            )
          }
        }
        onLabelsProjected(projectedBuffer.toList())
      } else {
        onLabelsProjected(emptyList())
      }
    }
  }

  private fun applyLightingPalette(phase: WalkthroughDayPhase) {
    when (phase) {
      WalkthroughDayPhase.DAY -> {
        setVec3(skyTopArr, 0.16f, 0.43f, 0.78f)
        setVec3(skyHorArr, 0.84f, 0.78f, 0.70f)
        setVec3(lightDirArr, 0.48f, 0.78f, 0.40f)
        setVec3(lightColArr, 1.15f, 1.06f, 0.92f)
        setVec3(skyAmbArr, 0.44f, 0.56f, 0.74f)
        setVec3(bounceAmbArr, 0.40f, 0.30f, 0.20f)
        setVec3(sunColArr, 1.0f, 0.96f, 0.82f)
      }
      WalkthroughDayPhase.SUNSET -> {
        setVec3(skyTopArr, 0.20f, 0.14f, 0.36f)
        setVec3(skyHorArr, 0.95f, 0.50f, 0.24f)
        setVec3(lightDirArr, -0.68f, 0.26f, -0.68f)
        setVec3(lightColArr, 1.20f, 0.66f, 0.32f)
        setVec3(skyAmbArr, 0.36f, 0.25f, 0.36f)
        setVec3(bounceAmbArr, 0.32f, 0.18f, 0.10f)
        setVec3(sunColArr, 1.0f, 0.65f, 0.28f)
      }
      WalkthroughDayPhase.NIGHT -> {
        setVec3(skyTopArr, 0.015f, 0.03f, 0.10f)
        setVec3(skyHorArr, 0.06f, 0.10f, 0.22f)
        setVec3(lightDirArr, 0.35f, 0.75f, -0.55f)
        setVec3(lightColArr, 0.34f, 0.46f, 0.70f)
        setVec3(skyAmbArr, 0.12f, 0.18f, 0.30f)
        setVec3(bounceAmbArr, 0.06f, 0.08f, 0.12f)
        setVec3(sunColArr, 0.75f, 0.86f, 1.0f)
      }
    }
  }

  private fun setVec3(dst: FloatArray, x: Float, y: Float, z: Float) {
    dst[0] = x; dst[1] = y; dst[2] = z
  }

  internal fun drawMeshAt(
    mesh: GpuMesh,
    x: Float,
    y: Float,
    z: Float,
    yawDeg: Float,
    sx: Float,
    sy: Float,
    sz: Float,
    r: Float,
    g: Float,
    b: Float,
    a: Float,
    pitchDeg: Float = 0f,
    rollDeg: Float = 0f,
    useTex: Boolean = false,
    emissiveBoost: Float = 0f,
    metallicOverride: Float? = null,
    roughnessOverride: Float? = null,
    customTextureId: Int = 0,
  ) {
    Matrix.setIdentityM(modelMatrix, 0)
    Matrix.translateM(modelMatrix, 0, x, y, z)
    if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
    if (pitchDeg != 0f) Matrix.rotateM(modelMatrix, 0, pitchDeg, 1f, 0f, 0f)
    if (rollDeg != 0f) Matrix.rotateM(modelMatrix, 0, rollDeg, 0f, 0f, 1f)
    Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

    GLES20.glUniformMatrix4fv(uModelHandle, 1, false, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, mvpMatrix, 0)
    GLES20.glUniform4f(uTintHandle, r, g, b, a)
    GLES20.glUniform1f(uUseTexHandle, if (useTex) 1f else 0f)
    GLES20.glUniform3f(uSpecParamsHandle, mesh.shininess, mesh.specStrength, mesh.emissive + emissiveBoost)
    GLES20.glUniform2f(uPbrParamsHandle, metallicOverride ?: mesh.metallic, roughnessOverride ?: mesh.roughness)
    if (useTex) {
      GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
      GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, if (customTextureId != 0) customTextureId else textureAtlas.idOf(mesh.texture))
    }
    drawMeshVbo(mesh)
  }

  private fun projectToScreen(wx: Float, wy: Float, wz: Float): Offset? {
    tmpWorldPt[0] = wx
    tmpWorldPt[1] = wy
    tmpWorldPt[2] = wz
    tmpWorldPt[3] = 1f
    Matrix.multiplyMV(tmpClipPt, 0, vpMatrix, 0, tmpWorldPt, 0)
    val w = tmpClipPt[3]
    if (w <= 2f) return null
    val ndcX = tmpClipPt[0] / w
    val ndcY = tmpClipPt[1] / w
    if (ndcX < -1.1f || ndcX > 1.1f || ndcY < -1.1f || ndcY > 1.1f) return null
    return Offset(
      x = (ndcX * 0.5f + 0.5f) * viewWidth,
      y = (1f - (ndcY * 0.5f + 0.5f)) * viewHeight,
    )
  }

  private fun uploadExternalBitmapTexture(bmp: Bitmap): Int {
    val ids = IntArray(1)
    GLES20.glGenTextures(1, ids, 0)
    val id = ids[0]
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
    GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
    return id
  }

  private fun drawMeshVbo(mesh: GpuMesh) {
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, mesh.vboId)
    GLES20.glEnableVertexAttribArray(0)
    GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, 0)
    GLES20.glEnableVertexAttribArray(1)
    GLES20.glVertexAttribPointer(1, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, 3 * 4)
    GLES20.glEnableVertexAttribArray(2)
    GLES20.glVertexAttribPointer(2, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, 6 * 4)
    GLES20.glEnableVertexAttribArray(3)
    GLES20.glVertexAttribPointer(3, 4, GLES20.GL_FLOAT, false, STRIDE_BYTES, 8 * 4)
    GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
  }

  private fun drawRawVboPositionOnly(mesh: GpuMesh) {
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, mesh.vboId)
    GLES20.glEnableVertexAttribArray(0)
    GLES20.glVertexAttribPointer(0, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, 0)
    GLES20.glDisableVertexAttribArray(1)
    GLES20.glDisableVertexAttribArray(2)
    GLES20.glDisableVertexAttribArray(3)
    GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
  }

  private fun disposeMeshList(list: List<GpuMesh>) {
    if (list.isNotEmpty()) {
      val ids = list.map { it.vboId }.toIntArray()
      GLES20.glDeleteBuffers(ids.size, ids, 0)
    }
  }

  private fun disposeGlbAssets() {
    if (customGlbAssets.isNotEmpty()) {
      val vboIds = customGlbAssets.map { it.mesh.vboId }.toIntArray()
      GLES20.glDeleteBuffers(vboIds.size, vboIds, 0)
      val texIds = customGlbAssets.map { it.textureId }.filter { it != 0 }.toIntArray()
      if (texIds.isNotEmpty()) GLES20.glDeleteTextures(texIds.size, texIds, 0)
      customGlbAssets = emptyList()
    }
  }

  private fun disposeWorldMeshes() {
    disposeMeshList(terrainMeshes)
    disposeMeshList(structureMeshes)
    satellitePadMesh?.let { GLES20.glDeleteBuffers(1, intArrayOf(it.vboId), 0) }
    terrainMeshes = emptyList()
    structureMeshes = emptyList()
    satellitePadMesh = null
  }

  /**
   * Releases all GPU VBOs, textures, and shader programs safely on the GL thread during teardown.
   */
  fun releaseGlResources() {
    disposeWorldMeshes()
    disposeGlbAssets()
    if (satelliteTexId != 0) {
      GLES20.glDeleteTextures(1, intArrayOf(satelliteTexId), 0)
      satelliteTexId = 0
    }
    dynamicMeshes?.let { dyn ->
      disposeMeshList(listOf(dyn.unitBoxSolid, dyn.unitCylSolid, dyn.unitSphereSolid, dyn.shadowQuad, dyn.beaconDiamond, dyn.skyDome))
      dynamicMeshes = null
    }
    textureAtlas.dispose()
    if (programId != 0) {
      GLES20.glDeleteProgram(programId)
      programId = 0
    }
    if (skyProgramId != 0) {
      GLES20.glDeleteProgram(skyProgramId)
      skyProgramId = 0
    }
  }

  private fun compileProgram(vsSrc: String, fsSrc: String, tag: String): Int {
    val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSrc, "$tag:VS")
    val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSrc, "$tag:FS")
    if (vs == 0 || fs == 0) {
      if (vs != 0) GLES20.glDeleteShader(vs)
      if (fs != 0) GLES20.glDeleteShader(fs)
      return 0
    }
    val prog = GLES20.glCreateProgram()
    GLES20.glAttachShader(prog, vs)
    GLES20.glAttachShader(prog, fs)
    GLES20.glBindAttribLocation(prog, 0, "aPos")
    GLES20.glBindAttribLocation(prog, 1, "aNormal")
    GLES20.glBindAttribLocation(prog, 2, "aUv")
    GLES20.glBindAttribLocation(prog, 3, "aColor")
    GLES20.glLinkProgram(prog)
    val linkStatus = IntArray(1)
    GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
    GLES20.glDeleteShader(vs)
    GLES20.glDeleteShader(fs)
    if (linkStatus[0] == 0) {
      if (BuildConfig.DEBUG) {
        Log.e(LOG_TAG, "Program link failed ($tag): ${GLES20.glGetProgramInfoLog(prog)}")
      }
      GLES20.glDeleteProgram(prog)
      return 0
    }
    return prog
  }

  private fun compileShader(type: Int, src: String, label: String): Int {
    val sh = GLES20.glCreateShader(type)
    GLES20.glShaderSource(sh, src)
    GLES20.glCompileShader(sh)
    val status = IntArray(1)
    GLES20.glGetShaderiv(sh, GLES20.GL_COMPILE_STATUS, status, 0)
    if (status[0] == 0) {
      if (BuildConfig.DEBUG) {
        Log.e(LOG_TAG, "Shader compile failed ($label): ${GLES20.glGetShaderInfoLog(sh)}")
      }
      GLES20.glDeleteShader(sh)
      return 0
    }
    return sh
  }

  companion object {
    private const val LOG_TAG = "Gl3dWalkthrough"

    private const val MAIN_VERTEX_SHADER = """
      uniform mat4 uMvp;
      uniform mat4 uModel;
      uniform vec2 uUvOffset;
      attribute vec3 aPos;
      attribute vec3 aNormal;
      attribute vec2 aUv;
      attribute vec4 aColor;
      varying vec3 vWorldPos;
      varying vec3 vNormal;
      varying vec2 vUv;
      varying vec4 vColor;
      void main() {
        vec4 wp = uModel * vec4(aPos, 1.0);
        vWorldPos = wp.xyz;
        vec3 nWorld = mat3(uModel[0].xyz, uModel[1].xyz, uModel[2].xyz) * aNormal;
        vNormal = (length(nWorld) > 0.0001) ? normalize(nWorld) : vec3(0.0, 1.0, 0.0);
        vUv = aUv + uUvOffset;
        vColor = aColor;
        gl_Position = uMvp * vec4(aPos, 1.0);
      }
    """

    // Hardened Cook-Torrance Microfacet PBR (roughness >= 0.14 guards FP16 GGX underflow + zero-vector guards)
    private const val MAIN_FRAGMENT_SHADER = """
      #ifdef GL_FRAGMENT_PRECISION_HIGH
        precision highp float;
      #else
        precision mediump float;
      #endif
      uniform sampler2D uTex;
      uniform float uUseTex;
      uniform vec4 uTint;
      uniform vec3 uLightDir;
      uniform vec3 uLightColor;
      uniform vec3 uSkyColor;
      uniform vec3 uGroundBounce;
      uniform vec3 uFogColor;
      uniform vec2 uFogRange;
      uniform vec3 uCamPos;
      uniform vec3 uSpecParams;
      uniform vec2 uPbrParams;
      uniform vec3 uPostParams;
      varying vec3 vWorldPos;
      varying vec3 vNormal;
      varying vec2 vUv;
      varying vec4 vColor;

      const float PI = 3.14159265;

      vec3 safeNorm(vec3 v, vec3 fallback) {
        float l = length(v);
        return (l > 0.0001) ? (v / l) : fallback;
      }

      vec3 acesFilm(vec3 x) {
        return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
      }

      void main() {
        vec4 texSample = (uUseTex > 0.5) ? texture2D(uTex, vUv) : vec4(1.0);
        vec4 baseCol = texSample * vColor * uTint;
        if (baseCol.a < 0.05) discard;

        vec3 albedo = pow(max(baseCol.rgb, vec3(0.001)), vec3(2.2));
        float metallic = clamp(uPbrParams.x, 0.0, 1.0);
        float roughness = clamp(uPbrParams.y, 0.14, 1.0);
        float aoStrength = clamp(uPostParams.x, 0.0, 1.0);
        float reflStrength = clamp(uPostParams.y, 0.0, 1.0);
        float postTier = clamp(uPostParams.z, 0.0, 1.0);

        vec3 N = safeNorm(vNormal, vec3(0.0, 1.0, 0.0));
        vec3 L = safeNorm(uLightDir, vec3(0.0, 1.0, 0.0));
        vec3 V = safeNorm(uCamPos - vWorldPos, vec3(0.0, 0.0, 1.0));
        vec3 H = safeNorm(L + V, N);

        float ndl = max(dot(N, L), 0.0);
        float ndv = max(dot(N, V), 0.001);
        float ndh = max(dot(N, H), 0.0);
        float hdv = max(dot(H, V), 0.0);

        float a = roughness * roughness;
        float a2 = max(a * a, 0.0004);
        float denom = (ndh * ndh * (a2 - 1.0) + 1.0);
        float D = a2 / max(PI * denom * denom, 0.001);

        vec3 F0 = mix(vec3(0.04), albedo, metallic);
        vec3 F = F0 + (1.0 - F0) * pow(clamp(1.0 - hdv, 0.0, 1.0), 5.0);

        float k = ((roughness + 1.0) * (roughness + 1.0)) * 0.125;
        float gv = ndv / max(ndv * (1.0 - k) + k, 0.001);
        float gl = ndl / max(ndl * (1.0 - k) + k, 0.001);
        float G = gv * gl;

        vec3 specular = (D * F * G) / max(4.0 * ndv * ndl, 0.004);
        vec3 kD = (vec3(1.0) - F) * (1.0 - metallic);
        vec3 direct = (kD * albedo / PI + specular * uSpecParams.y) * uLightColor * (ndl * 2.15);

        float hemi = N.y * 0.5 + 0.5;
        float cavityAo = mix(1.0, 0.58 + 0.42 * hemi, aoStrength);
        vec3 envColor = mix(uGroundBounce, uSkyColor, hemi);
        vec3 iblDiffuse = kD * albedo * envColor * (1.12 * cavityAo);

        // Fresnel sky-horizon reflection boosted cleanly by preset reflectionQuality
        float fresnelGrazing = pow(clamp(1.0 - ndv, 0.0, 1.0), 3.2);
        vec3 reflDir = reflect(-V, N);
        float skyFactor = clamp(reflDir.y * 0.5 + 0.5, 0.0, 1.0);
        vec3 reflEnv = mix(uFogColor, uSkyColor * 1.18, skyFactor);
        vec3 iblSpec = F0 * envColor * (1.0 - roughness * 0.72) * 0.60;
        iblSpec += reflEnv * mix(F0, vec3(0.95), fresnelGrazing * 0.55) * (1.0 - roughness) * (0.48 * reflStrength);

        vec3 emissive = albedo * uSpecParams.z * 1.30;
        vec3 hdr = direct + iblDiffuse + iblSpec + emissive;
        vec3 mapped = (postTier > 0.2) ? acesFilm(hdr * (0.94 + 0.14 * postTier)) : clamp(hdr / (hdr + vec3(1.0)), 0.0, 1.0);
        vec3 srgbOut = pow(max(mapped, vec3(0.0)), vec3(1.0 / 2.2));
        if (postTier > 0.65) {
          float luma = dot(srgbOut, vec3(0.299, 0.587, 0.114));
          srgbOut = clamp(mix(vec3(luma), srgbOut, 1.07), 0.0, 1.0);
        }

        float dist = length(uCamPos - vWorldPos);
        float fog = clamp((dist - uFogRange.x) / max(uFogRange.y - uFogRange.x, 1.0), 0.0, 1.0);
        gl_FragColor = vec4(mix(srgbOut, uFogColor, fog * fog), baseCol.a);
      }
    """

    private const val SKY_VERTEX_SHADER = """
      uniform mat4 uMvp;
      attribute vec3 aPos;
      varying vec3 vDir;
      void main() {
        float l = length(aPos);
        vDir = (l > 0.0001) ? (aPos / l) : vec3(0.0, 1.0, 0.0);
        gl_Position = uMvp * vec4(aPos, 1.0);
      }
    """

    private const val SKY_FRAGMENT_SHADER = """
      precision mediump float;
      uniform vec3 uTopColor;
      uniform vec3 uHorizonColor;
      uniform vec3 uSunDir;
      uniform vec3 uSunColor;
      varying vec3 vDir;
      void main() {
        vec3 d = (length(vDir) > 0.0001) ? normalize(vDir) : vec3(0.0, 1.0, 0.0);
        vec3 sd = (length(uSunDir) > 0.0001) ? normalize(uSunDir) : vec3(0.0, 1.0, 0.0);
        float h = clamp(d.y * 1.15, 0.0, 1.0);
        vec3 sky = mix(uHorizonColor, uTopColor, pow(h, 0.65));
        float sunAmt = max(dot(d, sd), 0.0);
        sky += uSunColor * pow(sunAmt, 38.0) * 0.45;
        sky += uSunColor * smoothstep(0.9965, 0.9992, sunAmt) * 0.95;
        gl_FragColor = vec4(sky, 1.0);
      }
    """
  }
}
