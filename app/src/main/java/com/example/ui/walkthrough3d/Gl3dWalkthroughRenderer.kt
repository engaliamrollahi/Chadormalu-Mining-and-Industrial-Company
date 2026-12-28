package com.example.ui.walkthrough3d

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import com.example.ui.components.WalkthroughEntityState
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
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
  private var uSpecParamsHandle = 0 // x=shininess, y=specStrength, z=emissive
  private var uPbrParamsHandle = 0 // x=metallic, y=roughness
  private var uUvOffsetHandle = 0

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
  private var customGlbMeshes: List<GpuMesh> = emptyList()

  private var builtWorldId: String? = null
  private var builtLodTier: Gl3dLodTier = Gl3dLodTier.HIGH
  private var stage1Built = false
  private var stage2Built = false

  @Volatile var activeWorld: WalkthroughWorldSpec? = null
  @Volatile var activeState: WalkthroughEntityState? = null
  @Volatile var highAerialCamera: Boolean = false
  @Volatile var qualityPreset: Gl3dQualityPreset = Gl3dQualityPreset.AUTO
  @Volatile var isLowRamDevice: Boolean = false
  @Volatile var satelliteEnabled: Boolean = false
  @Volatile var steerAngleDeg: Float = 0f
  @Volatile var pendingSatelliteBitmap: Bitmap? = null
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

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    GLES20.glDepthFunc(GLES20.GL_LEQUAL)
    GLES20.glDisable(GLES20.GL_CULL_FACE)
    GLES20.glEnable(GLES20.GL_BLEND)
    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

    programId = compileProgram(MAIN_VERTEX_SHADER, MAIN_FRAGMENT_SHADER)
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

    skyProgramId = compileProgram(SKY_VERTEX_SHADER, SKY_FRAGMENT_SHADER)
    uSkyMvpHandle = GLES20.glGetUniformLocation(skyProgramId, "uMvp")
    uSkyTopHandle = GLES20.glGetUniformLocation(skyProgramId, "uTopColor")
    uSkyHorizonHandle = GLES20.glGetUniformLocation(skyProgramId, "uHorizonColor")
    uSkySunDirHandle = GLES20.glGetUniformLocation(skyProgramId, "uSunDir")
    uSkySunColorHandle = GLES20.glGetUniformLocation(skyProgramId, "uSunColor")

    textureAtlas.loadAll()
    dynamicMeshes = Gl3dDynamicMeshes.create()
    builtWorldId = null
    stage1Built = false
    stage2Built = false
    terrainMeshes = emptyList()
    structureMeshes = emptyList()
    satellitePadMesh = null
    satelliteTexId = 0
    customGlbMeshes = emptyList()
    fpsWindowStartMs = System.currentTimeMillis()
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
    viewWidth = width.coerceAtLeast(1)
    viewHeight = height.coerceAtLeast(1)
    GLES20.glViewport(0, 0, viewWidth, viewHeight)
    val aspect = viewWidth.toFloat() / viewHeight.toFloat()
    Matrix.perspectiveM(projMatrix, 0, 52f, aspect, 4f, 3400f)
  }

  override fun onDrawFrame(gl: GL10?) {
    val world = activeWorld ?: return
    val state = activeState ?: return
    val dyn = dynamicMeshes ?: return

    // Calculate LOD from active quality preset + device memory class
    val desiredLod =
      Gl3dLodAndMemoryManager.selectLod(
        distanceToCamera = if (highAerialCamera) 340f else 150f,
        preset = qualityPreset,
        isLowRamDevice = isLowRamDevice,
      )

    if (builtWorldId != world.id) {
      disposeWorldMeshes()
      builtWorldId = world.id
      builtLodTier = desiredLod
      stage1Built = false
      stage2Built = false
    } else if (desiredLod != builtLodTier && stage2Built) {
      disposeMeshList(structureMeshes)
      structureMeshes = emptyList()
      builtLodTier = desiredLod
      stage2Built = false
    }

    // Progressive 2-stage streaming build: terrain + roads on Frame 1, industrial buildings on Frame 2
    if (!stage1Built) {
      terrainMeshes = Gl3dWorldBuilder.buildTerrainAndRoadsStage(world)
      satellitePadMesh = Gl3dWorldBuilder.buildGeoSatellitePadOverlay(world)
      stage1Built = true
    } else if (!stage2Built) {
      structureMeshes = Gl3dWorldBuilder.buildStructuresAndPropsStage(world, builtLodTier)
      stage2Built = true
    }

    // Upload real satellite mosaic texture when fetched on IO thread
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
    }

    // Upload user-imported or bundled GLB model when available
    if (glbModelDirty) {
      glbModelDirty = false
      disposeMeshList(customGlbMeshes)
      customGlbMeshes = pendingGlbModel?.let { GlbGltfLoader.uploadToGpuMeshes(it) }.orEmpty()
    }

    // Physically calibrated lighting palette across Day / Sunset / Night
    val skyTop: FloatArray
    val skyHor: FloatArray
    val lightDir: FloatArray
    val lightCol: FloatArray
    val skyAmb: FloatArray
    val bounceAmb: FloatArray
    val sunCol: FloatArray

    when (state.dayPhase) {
      WalkthroughDayPhase.DAY -> {
        skyTop = floatArrayOf(0.16f, 0.43f, 0.78f)
        skyHor = floatArrayOf(0.84f, 0.78f, 0.70f)
        lightDir = floatArrayOf(0.48f, 0.78f, 0.40f)
        lightCol = floatArrayOf(1.18f, 1.08f, 0.94f)
        skyAmb = floatArrayOf(0.44f, 0.56f, 0.74f)
        bounceAmb = floatArrayOf(0.40f, 0.30f, 0.20f)
        sunCol = floatArrayOf(1.0f, 0.96f, 0.82f)
      }
      WalkthroughDayPhase.SUNSET -> {
        skyTop = floatArrayOf(0.20f, 0.14f, 0.36f)
        skyHor = floatArrayOf(0.95f, 0.50f, 0.24f)
        lightDir = floatArrayOf(-0.68f, 0.26f, -0.68f)
        lightCol = floatArrayOf(1.22f, 0.68f, 0.32f)
        skyAmb = floatArrayOf(0.36f, 0.25f, 0.36f)
        bounceAmb = floatArrayOf(0.32f, 0.18f, 0.10f)
        sunCol = floatArrayOf(1.0f, 0.65f, 0.28f)
      }
      WalkthroughDayPhase.NIGHT -> {
        skyTop = floatArrayOf(0.015f, 0.03f, 0.10f)
        skyHor = floatArrayOf(0.06f, 0.10f, 0.22f)
        lightDir = floatArrayOf(0.35f, 0.75f, -0.55f)
        lightCol = floatArrayOf(0.34f, 0.46f, 0.70f)
        skyAmb = floatArrayOf(0.12f, 0.18f, 0.30f)
        bounceAmb = floatArrayOf(0.06f, 0.08f, 0.12f)
        sunCol = floatArrayOf(0.75f, 0.86f, 1.0f)
      }
    }

    GLES20.glClearColor(skyHor[0], skyHor[1], skyHor[2], 1f)
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

    // Smooth Chase / Aerial Orbit Perspective Camera with dynamic speed pullback
    val camYawRad = Math.toRadians(state.cameraYawDeg.toDouble())
    val baseDist = (if (highAerialCamera) 295f else 132f) + speedPullbackFactor * (if (highAerialCamera) 24f else 28f)
    val zoomScale = (world.defaultZoom / state.zoom.coerceIn(0.6f, 2.6f)).coerceIn(0.45f, 1.95f)
    val camDist = baseDist * zoomScale
    val camElev = (if (highAerialCamera) 225f else 60f) * zoomScale.coerceIn(0.65f, 1.85f)

    val groundTargetY = Gl3dTerrainGeoProvider.sampleTerrainLocalY(state.cameraX, state.cameraY, world.worldHalfWidth, world.worldHalfDepth)
    val targetX = state.cameraX
    val targetY = groundTargetY + (if (highAerialCamera) 8f else 14f)
    val targetZ = state.cameraY
    val camX = targetX + sin(camYawRad).toFloat() * camDist
    val camY = targetY + camElev
    val camZ = targetZ + cos(camYawRad).toFloat() * camDist

    Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
    Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

    var drawCalls = 0
    var totalVerts = 0

    // 1. Render Gradient Sky Dome with Sun/Moon disc
    GLES20.glDepthMask(false)
    GLES20.glUseProgram(skyProgramId)
    Matrix.setIdentityM(modelMatrix, 0)
    Matrix.translateM(modelMatrix, 0, camX, 0f, camZ)
    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
    GLES20.glUniformMatrix4fv(uSkyMvpHandle, 1, false, mvpMatrix, 0)
    GLES20.glUniform3fv(uSkyTopHandle, 1, skyTop, 0)
    GLES20.glUniform3fv(uSkyHorizonHandle, 1, skyHor, 0)
    GLES20.glUniform3fv(uSkySunDirHandle, 1, lightDir, 0)
    GLES20.glUniform3fv(uSkySunColorHandle, 1, sunCol, 0)
    drawRawVboPositionOnly(dyn.skyDome)
    drawCalls++
    GLES20.glDepthMask(true)

    // 2. Configure Cook-Torrance Microfacet PBR + ACES Tone Mapping + Exponential Horizon Fog
    GLES20.glUseProgram(programId)
    GLES20.glUniform3fv(uLightDirHandle, 1, lightDir, 0)
    GLES20.glUniform3fv(uLightColorHandle, 1, lightCol, 0)
    GLES20.glUniform3fv(uSkyColorHandle, 1, skyAmb, 0)
    GLES20.glUniform3fv(uGroundBounceHandle, 1, bounceAmb, 0)
    GLES20.glUniform3fv(uFogColorHandle, 1, skyHor, 0)
    GLES20.glUniform2f(uFogRangeHandle, 580f, 1900f)
    GLES20.glUniform3f(uCamPosHandle, camX, camY, camZ)
    GLES20.glUniform1i(uTexHandle, 0)

    // 3. Draw static streamed batches (Stage 1 Terrain/Roads + optional Satellite Pad + Stage 2 Structures)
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

    // Real geo-referenced satellite mosaic draped directly onto the industrial pad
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

    for (mesh in structureMeshes) {
      val waterScroll = if (mesh.texture == GlMatTex.WATER_POND) (state.pulseTime * 0.045f) % 1f else 0f
      val emBoost =
        when {
          mesh.texture == GlMatTex.GLASS_OFFICE && state.dayPhase == WalkthroughDayPhase.NIGHT -> 0.62f
          mesh.texture == GlMatTex.SOLID_WHITE && state.dayPhase != WalkthroughDayPhase.DAY -> 0.88f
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

    // Optional imported/bundled glTF 2.0 (.glb) showcase model near spawn
    if (customGlbMeshes.isNotEmpty()) {
      val gx = world.spawnX + 38f
      val gz = world.spawnY - 22f
      val gy = Gl3dTerrainGeoProvider.sampleTerrainLocalY(gx, gz, world.worldHalfWidth, world.worldHalfDepth) + 6f
      val rot = (state.pulseTime * 18f) % 360f
      for (gm in customGlbMeshes) {
        drawMeshAt(gm, gx, gy, gz, rot, 10f, 10f, 10f, 1f, 1f, 1f, 1f, useTex = false)
        drawCalls++
        totalVerts += gm.vertexCount
      }
    }

    // 4. Dynamic Entities (4×4 SUV w/ Steering Front Wheels, Skeletal HSE Engineer, Dust, Steam, Beacons)
    GLES20.glUniform2f(uUvOffsetHandle, 0f, 0f)
    val vehGroundY = Gl3dTerrainGeoProvider.sampleTerrainLocalY(state.vehicleX, state.vehicleY, world.worldHalfWidth, world.worldHalfDepth)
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
      sunDirX = lightDir[0],
      sunDirZ = lightDir[2],
      sunElev = lightDir[1],
      steerDeg = steerAngleDeg,
    )
    drawCalls += 16

    if (!state.inVehicle) {
      val plGroundY = Gl3dTerrainGeoProvider.sampleTerrainLocalY(state.playerX, state.playerY, world.worldHalfWidth, world.worldHalfDepth)
      Gl3dDynamicDrawer.drawEngineer(
        renderer = this,
        meshes = dyn,
        px = state.playerX,
        pz = state.playerY,
        groundY = plGroundY,
        headingRad = state.playerHeadingRad,
        walkCycle = state.walkCycle,
        isMoving = state.isMoving,
        isSprinting = state.isSprinting,
        sunDirX = lightDir[0],
        sunDirZ = lightDir[2],
        sunElev = lightDir[1],
      )
      drawCalls += 24
    }

    // Dust puffs behind sprinting engineer or driving SUV
    for (p in state.dust) {
      val sz = p.size * 1.4f
      val py = Gl3dTerrainGeoProvider.sampleTerrainLocalY(p.x, p.y, world.worldHalfWidth, world.worldHalfDepth) + 1.5f + (1f - p.life) * 5f
      drawMeshAt(dyn.unitCylSolid, p.x, py, p.y, 0f, sz, sz * 0.55f, sz, 0.90f, 0.82f, 0.68f, (p.life * 0.45f).coerceIn(0f, 1f), useTex = false)
      drawCalls++
    }

    // Animated rising white steam plumes from HRSG stacks (LOD-culled on LOW tier)
    if (builtLodTier != Gl3dLodTier.LOW) {
      for (s in world.structures) {
        if (s.kind != WalkthroughStructureKind.HRSG_BLOCK) continue
        val baseY = s.height * 1.95f + 4f
        for (k in 0..2) {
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

    Gl3dDynamicDrawer.drawPoiBeacons(this, dyn, world, state.activePoiId, state.pulseTime)
    drawCalls += world.pois.size * 2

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
          estimatedVramMb = Gl3dLodAndMemoryManager.estimateVramMb(totalVerts, hasSatelliteMosaic = satelliteEnabled && satelliteTexId != 0),
          activeLod = builtLodTier,
          loadedGlbCount = if (customGlbMeshes.isNotEmpty()) 1 else 0,
          satelliteActive = satelliteEnabled && satelliteTexId != 0,
          loadProgress = loadProg,
        ),
      )
    }

    // 6. Project 3D world anchors to 2D screen space for HUD-safe Persian floating labels (~20 Hz)
    if (nowMs - lastLabelPostMs > 45L) {
      lastLabelPostMs = nowMs
      if (state.showLabels) {
        val projected = buildList {
          world.pois.forEach { poi ->
            val sp = projectToScreen(poi.x, if (poi.id == state.activePoiId) 76f else 62f, poi.y)
            if (sp != null) {
              val dist = kotlin.math.hypot(poi.x - state.playerX, poi.y - state.playerY)
              add(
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
              val dist = kotlin.math.hypot(s.x - state.playerX, s.y - state.playerY)
              add(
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
        }
        onLabelsProjected(projected)
      } else {
        onLabelsProjected(emptyList())
      }
    }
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
      GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureAtlas.idOf(mesh.texture))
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

  private fun disposeWorldMeshes() {
    disposeMeshList(terrainMeshes)
    disposeMeshList(structureMeshes)
    satellitePadMesh?.let { GLES20.glDeleteBuffers(1, intArrayOf(it.vboId), 0) }
    terrainMeshes = emptyList()
    structureMeshes = emptyList()
    satellitePadMesh = null
  }

  private fun compileProgram(vsSrc: String, fsSrc: String): Int {
    val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSrc)
    val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSrc)
    val prog = GLES20.glCreateProgram()
    GLES20.glAttachShader(prog, vs)
    GLES20.glAttachShader(prog, fs)
    GLES20.glBindAttribLocation(prog, 0, "aPos")
    GLES20.glBindAttribLocation(prog, 1, "aNormal")
    GLES20.glBindAttribLocation(prog, 2, "aUv")
    GLES20.glBindAttribLocation(prog, 3, "aColor")
    GLES20.glLinkProgram(prog)
    return prog
  }

  private fun compileShader(type: Int, src: String): Int {
    val sh = GLES20.glCreateShader(type)
    GLES20.glShaderSource(sh, src)
    GLES20.glCompileShader(sh)
    return sh
  }

  companion object {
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

    // Cook-Torrance Microfacet PBR (GGX + Schlick Fresnel + Smith G) + Hemisphere IBL + ACES Filmic Tone Mapping
    private const val MAIN_FRAGMENT_SHADER = """
      precision mediump float;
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
      varying vec3 vWorldPos;
      varying vec3 vNormal;
      varying vec2 vUv;
      varying vec4 vColor;

      const float PI = 3.14159265;

      vec3 acesFilm(vec3 x) {
        return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
      }

      void main() {
        vec4 texSample = (uUseTex > 0.5) ? texture2D(uTex, vUv) : vec4(1.0);
        vec4 baseCol = texSample * vColor * uTint;
        if (baseCol.a < 0.05) discard;

        // Convert sRGB albedo to linear space for physically accurate lighting
        vec3 albedo = pow(max(baseCol.rgb, vec3(0.001)), vec3(2.2));
        float metallic = clamp(uPbrParams.x, 0.0, 1.0);
        float roughness = clamp(uPbrParams.y, 0.08, 1.0);

        vec3 N = normalize(vNormal);
        vec3 L = normalize(uLightDir);
        vec3 V = normalize(uCamPos - vWorldPos);
        vec3 H = normalize(L + V);

        float ndl = max(dot(N, L), 0.0);
        float ndv = max(dot(N, V), 0.001);
        float ndh = max(dot(N, H), 0.0);
        float hdv = max(dot(H, V), 0.0);

        // GGX Normal Distribution (D)
        float a = roughness * roughness;
        float a2 = a * a;
        float denom = (ndh * ndh * (a2 - 1.0) + 1.0);
        float D = a2 / max(PI * denom * denom, 0.0001);

        // Schlick Fresnel (F)
        vec3 F0 = mix(vec3(0.04), albedo, metallic);
        vec3 F = F0 + (1.0 - F0) * pow(1.0 - hdv, 5.0);

        // Smith Schlick-GGX Geometry (G)
        float k = ((roughness + 1.0) * (roughness + 1.0)) * 0.125;
        float gv = ndv / (ndv * (1.0 - k) + k);
        float gl = ndl / (ndl * (1.0 - k) + k);
        float G = gv * gl;

        vec3 specular = (D * F * G) / max(4.0 * ndv * ndl, 0.001);
        vec3 kD = (vec3(1.0) - F) * (1.0 - metallic);
        vec3 direct = (kD * albedo / PI + specular * uSpecParams.y) * uLightColor * (ndl * 2.25);

        // Hemisphere IBL ambient + subtle rim bounce
        float hemi = N.y * 0.5 + 0.5;
        vec3 envColor = mix(uGroundBounce, uSkyColor, hemi);
        vec3 iblDiffuse = kD * albedo * envColor * 1.15;
        vec3 iblSpec = F0 * envColor * (1.0 - roughness * 0.72) * 0.65;
        vec3 emissive = albedo * uSpecParams.z * 1.35;

        vec3 linearLit = direct + iblDiffuse + iblSpec + emissive;
        vec3 mapped = acesFilm(linearLit);
        vec3 srgbOut = pow(max(mapped, vec3(0.0)), vec3(1.0 / 2.2));

        float dist = length(uCamPos - vWorldPos);
        float fog = clamp((dist - uFogRange.x) / (uFogRange.y - uFogRange.x), 0.0, 1.0);
        vec3 finalRgb = mix(srgbOut, uFogColor, fog * fog);
        gl_FragColor = vec4(finalRgb, baseCol.a);
      }
    """

    private const val SKY_VERTEX_SHADER = """
      uniform mat4 uMvp;
      attribute vec3 aPos;
      varying vec3 vDir;
      void main() {
        vDir = normalize(aPos);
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
        float h = clamp(vDir.y * 1.15, 0.0, 1.0);
        vec3 sky = mix(uHorizonColor, uTopColor, pow(h, 0.65));
        float sunAmt = max(dot(normalize(vDir), normalize(uSunDir)), 0.0);
        sky += uSunColor * pow(sunAmt, 38.0) * 0.45;
        sky += uSunColor * smoothstep(0.9965, 0.9992, sunAmt) * 0.95;
        gl_FragColor = vec4(sky, 1.0);
      }
    """
  }
}
