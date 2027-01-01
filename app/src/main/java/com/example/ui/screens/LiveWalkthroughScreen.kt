package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LiveWalkthroughRepository
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughPoi
import com.example.model.WalkthroughWorldSpec
import com.example.ui.components.LiveWalkthroughSatelliteMode
import com.example.ui.components.VirtualWalkJoystick
import com.example.ui.components.WalkthroughActionButtonsCluster
import com.example.ui.components.WalkthroughCameraControlsColumn
import com.example.ui.components.WalkthroughDustParticle
import com.example.ui.components.WalkthroughEntityState
import com.example.ui.components.WalkthroughMinimapRadar
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.rememberCoroutineScope
import com.example.graphics.GraphicsQualityLevel
import com.example.ui.walkthrough3d.EngineerSkeletonRig
import com.example.ui.walkthrough3d.Gl3dEngineInspectorDialog
import com.example.ui.walkthrough3d.Gl3dPerformanceStats
import com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider
import com.example.ui.walkthrough3d.Gl3dWalkthroughViewport
import com.example.ui.walkthrough3d.GlbGltfLoader
import com.example.ui.walkthrough3d.ParsedGlbModel
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class WalkthroughMode(val titleFa: String) {
  OPEN_WORLD_3D("۳بعدی"),
  LIVE_SATELLITE("گوگل‌مپ"),
}

@Composable
fun LiveWalkthroughScreen(
  onBack: () -> Unit = {},
  globalGraphicsLevel: GraphicsQualityLevel = GraphicsQualityLevel.HIGH,
  onSelectGlobalGraphicsLevel: (GraphicsQualityLevel) -> Unit = {},
  onUnityBenchmarkCompleted: (com.example.graphics.GraphicsBenchmarkResult) -> Unit = {},
  onUnityRuntimeActiveTierChanged: (GraphicsQualityLevel) -> Unit = {},
  graphicsEngineType: com.example.graphics.GraphicsEngineType = com.example.graphics.GraphicsEngineType.OPENGL,
  graphicsEngineVariantId: String = com.example.graphics.GraphicsEngineCatalog.DEFAULT_VARIANT_ID,
  onOpenGraphicEngineDlc: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var selectedWorldId by rememberSaveable { mutableStateOf(LiveWalkthroughRepository.allWorlds.first().id) }
  var modeName by rememberSaveable { mutableStateOf(WalkthroughMode.OPEN_WORLD_3D.name) }
  var showWorldPicker by rememberSaveable { mutableStateOf(false) }
  var showLabels by rememberSaveable { mutableStateOf(true) }

  val activeMode = WalkthroughMode.entries.firstOrNull { it.name == modeName } ?: WalkthroughMode.OPEN_WORLD_3D
  val world = remember(selectedWorldId) { LiveWalkthroughRepository.findById(selectedWorldId) }

  Box(modifier = modifier.fillMaxSize().testTag("live_walkthrough_screen")) {
    when (activeMode) {
      WalkthroughMode.OPEN_WORLD_3D ->
        OpenWorld3dViewport(
          world = world,
          showLabels = showLabels,
          graphicsLevel = globalGraphicsLevel,
          graphicsEngineType = graphicsEngineType,
          graphicsEngineVariantId = graphicsEngineVariantId,
          onOpenGraphicEngineDlc = onOpenGraphicEngineDlc,
          onSelectGraphicsLevel = onSelectGlobalGraphicsLevel,
          onUnityBenchmarkCompleted = onUnityBenchmarkCompleted,
          onUnityRuntimeActiveTierChanged = onUnityRuntimeActiveTierChanged,
          onBack = onBack,
          onOpenWorldPicker = { showWorldPicker = true },
          onToggleMode = { modeName = WalkthroughMode.LIVE_SATELLITE.name },
          onToggleLabels = { showLabels = !showLabels },
        )

      WalkthroughMode.LIVE_SATELLITE -> {
        Box(modifier = Modifier.fillMaxSize()) {
          LiveWalkthroughSatelliteMode(
            world = world,
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
          )
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
              modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              WalkthroughBackCircle(onClick = onBack)
              WalkthroughWorldPill(world = world, onClick = { showWorldPicker = true }, modifier = Modifier.weight(1f))
              WalkthroughModePill(
                activeMode = activeMode,
                accent = world.accentColor,
                onClick = { modeName = WalkthroughMode.OPEN_WORLD_3D.name },
              )
            }
          }
        }
      }
    }
  }

  // World Selector Dialog (5 photorealistic Chadormalu sites!)
  if (showWorldPicker) {
    AlertDialog(
      onDismissRequest = { showWorldPicker = false },
      containerColor = Color(0xFF0B1C30),
      titleContentColor = Color.White,
      title = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Map, contentDescription = null, tint = EmeraldEco)
            Text("انتخاب نقشه پیمایش زنده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          }
        }
      },
      text = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Column(modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LiveWalkthroughRepository.allWorlds.forEach { w ->
              val isCur = w.id == world.id
              Surface(
                onClick = {
                  selectedWorldId = w.id
                  showWorldPicker = false
                },
                shape = RoundedCornerShape(14.dp),
                color = if (isCur) w.accentColor.copy(alpha = 0.22f) else Color(0xFF132A45),
                border = BorderStroke(if (isCur) 1.6.dp else 1.dp, if (isCur) w.accentColor else Color(0xFF284D76)),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("walkthrough_world_${w.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Surface(shape = RoundedCornerShape(10.dp), color = w.accentColor.copy(alpha = 0.2f), modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = w.accentColor, modifier = Modifier.size(20.dp))
                    }
                  }
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(w.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(w.subtitleFa, style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD), maxLines = 2)
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showWorldPicker = false }) { Text("بستن", color = Color(0xFF93C5FD)) }
      },
    )
  }
}

@Composable
private fun OpenWorld3dViewport(
  world: WalkthroughWorldSpec,
  showLabels: Boolean,
  graphicsLevel: GraphicsQualityLevel,
  graphicsEngineType: com.example.graphics.GraphicsEngineType,
  graphicsEngineVariantId: String,
  onOpenGraphicEngineDlc: () -> Unit,
  onSelectGraphicsLevel: (GraphicsQualityLevel) -> Unit,
  onUnityBenchmarkCompleted: (com.example.graphics.GraphicsBenchmarkResult) -> Unit,
  onUnityRuntimeActiveTierChanged: (GraphicsQualityLevel) -> Unit,
  onBack: () -> Unit,
  onOpenWorldPicker: () -> Unit,
  onToggleMode: () -> Unit,
  onToggleLabels: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val activeEngineVariant =
    remember(graphicsEngineVariantId) {
      com.example.graphics.GraphicsEngineCatalog.findVariant(graphicsEngineVariantId)
    }
  val isEngineVariantInstalled =
    remember(context, activeEngineVariant.variantId) {
      com.example.dlc.DlcHubManager.isEngineVariantInstalled(context, activeEngineVariant.variantId)
    }
  val appliedEngineProfile =
    remember(context, activeEngineVariant.variantId, isEngineVariantInstalled) {
      com.example.graphics.GraphicsProfileApplier.loadDownloadedProfile(context, activeEngineVariant.variantId)
    }
  var playerX by remember(world.id) { mutableFloatStateOf(world.spawnX) }
  var playerY by remember(world.id) { mutableFloatStateOf(world.spawnY) }
  var playerHeading by remember(world.id) { mutableFloatStateOf(-1.57f) }
  var vehicleX by remember(world.id) { mutableFloatStateOf(world.vehicleSpawnX) }
  var vehicleY by remember(world.id) { mutableFloatStateOf(world.vehicleSpawnY) }
  var vehicleHeading by remember(world.id) { mutableFloatStateOf(-1.57f) }
  var steerAngleDeg by remember(world.id) { mutableFloatStateOf(0f) }
  var wheelSpinDeg by remember(world.id) { mutableFloatStateOf(0f) }
  var playerJumpHeight by remember(world.id) { mutableFloatStateOf(0f) }
  var playerVy by remember(world.id) { mutableFloatStateOf(0f) }
  var landingSquash by remember(world.id) { mutableFloatStateOf(0f) }
  var inVehicle by remember(world.id) { mutableStateOf(false) }

  var camX by remember(world.id) { mutableFloatStateOf(world.spawnX) }
  var camY by remember(world.id) { mutableFloatStateOf(world.spawnY) }
  var camVelX by remember(world.id) { mutableFloatStateOf(0f) }
  var camVelY by remember(world.id) { mutableFloatStateOf(0f) }
  var cameraYawDeg by remember(world.id) { mutableFloatStateOf(0f) }
  var cameraPitchDeg by remember(world.id) { mutableFloatStateOf(26f) }
  var zoom by remember(world.id) { mutableFloatStateOf(world.defaultZoom) }

  var walkCycle by remember(world.id) { mutableFloatStateOf(0f) }
  var pulseTime by remember(world.id) { mutableFloatStateOf(0f) }
  var joyVec by remember(world.id) { mutableStateOf(Offset.Zero) }
  var isSprinting by remember(world.id) { mutableStateOf(false) }
  var isMoving by remember(world.id) { mutableStateOf(false) }
  var currentSpeedKmh by remember(world.id) { mutableFloatStateOf(0f) }
  var dayPhase by remember { mutableStateOf(WalkthroughDayPhase.DAY) }
  var highAerialCamera by remember(world.id) { mutableStateOf(false) }
  var dust by remember(world.id) { mutableStateOf<List<WalkthroughDustParticle>>(emptyList()) }
  var dustTimer by remember(world.id) { mutableFloatStateOf(0f) }

  var satelliteEnabled by rememberSaveable { mutableStateOf(false) }
  var satelliteStatus by remember(world.id) { mutableStateOf(Gl3dTerrainGeoProvider.SatelliteLoadStatus.IDLE) }
  var satelliteAttribution by remember(world.id) { mutableStateOf("") }
  var shadowsEnabled by rememberSaveable { mutableStateOf(true) }
  var cameraDistanceScale by rememberSaveable { mutableFloatStateOf(1.0f) }
  var lookSensitivity by rememberSaveable { mutableFloatStateOf(1.0f) }
  var showEngineInspector by rememberSaveable { mutableStateOf(false) }
  var gpuStats by remember { mutableStateOf(Gl3dPerformanceStats()) }
  var customGlbModel by remember { mutableStateOf<ParsedGlbModel?>(null) }
  var glbStatusMessage by remember { mutableStateOf<String?>(null) }
  var glbWarnings by remember { mutableStateOf<List<String>>(emptyList()) }
  var show3dContentUpdater by remember { mutableStateOf(false) }

  // Auto-load primary GLB dropped inside dlc/graphic_engine/{engine}/{ver}/renders/ when DLC pack is active
  LaunchedEffect(appliedEngineProfile.primaryGlbFile?.absolutePath) {
    val glbFile = appliedEngineProfile.primaryGlbFile ?: return@LaunchedEffect
    if (customGlbModel != null) return@LaunchedEffect
    val parsed =
      withContext(Dispatchers.IO) {
        GlbGltfLoader.loadFromDocumentUri(context, Uri.fromFile(glbFile))
      }
    parsed.onSuccess { model ->
      customGlbModel = model
      glbStatusMessage = "رندر ${activeEngineVariant.titleFa} از پوشه renders/ بارگذاری شد (${model.totalVertices} رأس)"
      glbWarnings = model.warnings
    }
  }

  val glbPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        glbStatusMessage = "در حال پردازش فایل GLB..."
        glbWarnings = emptyList()
        scope.launch {
          val parsed = withContext(Dispatchers.IO) { GlbGltfLoader.loadFromDocumentUri(context, uri) }
          parsed
            .onSuccess { model ->
              customGlbModel = model
              val texInfo = if (model.hasEmbeddedTextures) " • بافت همراه فعال" else ""
              glbStatusMessage = "بارگذاری موفق (${model.totalVertices} رأس$texInfo)"
              glbWarnings = model.warnings
            }
            .onFailure { err ->
              glbStatusMessage = "خطا: ${err.localizedMessage ?: "فایل نامعتبر"}"
              glbWarnings = emptyList()
            }
        }
      }
    }

  val unityPocLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { activityResult ->
      val data = activityResult.data ?: return@rememberLauncherForActivityResult
      val activeTier =
        data.getIntExtra(
          com.example.walkthrough.bridge.WalkthroughBridgeProtocol.EXTRA_RESULT_RUNTIME_ACTIVE_TIER,
          -1,
        )
      if (activeTier in 1..10) {
        onUnityRuntimeActiveTierChanged(GraphicsQualityLevel.fromTierIndex(activeTier))
      }
      val benchJson =
        data.getStringExtra(
          com.example.walkthrough.bridge.WalkthroughBridgeProtocol.EXTRA_RESULT_BENCHMARK_EVENT_JSON,
        )
      if (!benchJson.isNullOrBlank()) {
        val event = com.example.walkthrough.bridge.WalkthroughBridgeCodec.decodeEvent(benchJson).getOrNull()
        if (
          event != null &&
          event.type == com.example.walkthrough.bridge.BridgeEventType.ON_BENCHMARK_COMPLETE.wireName &&
          !event.cancelled &&
          !event.failed &&
          event.recommendedQualityLevel in 1..10
        ) {
          val recLevel = GraphicsQualityLevel.fromTierIndex(event.recommendedQualityLevel)
          val cpuSrc = com.example.graphics.MetricMeasurementSource.fromStorageName(event.cpuTimingSource)
          val gpuSrc = com.example.graphics.MetricMeasurementSource.fromStorageName(event.gpuTimingSource)
          val result =
            com.example.graphics.GraphicsBenchmarkResult(
              schemaVersion = com.example.graphics.GraphicsPresetCatalog.UNITY_BENCHMARK_SCHEMA_VERSION,
              timestampMs = System.currentTimeMillis(),
              durationMs = event.benchmarkDurationMs.coerceAtLeast(0L),
              sampleFrames = event.benchmarkSampleFrames.coerceAtLeast(0),
              avgFps = event.avgFps,
              avgFrameMs = event.frameTimeMs,
              p95FrameMs = event.p95FrameMs,
              frameVarianceMs = event.frameVarianceMs,
              recommendedLevel = recLevel,
              thermalStatus = event.thermalStatus,
              isLowRam = com.example.graphics.GraphicsBenchmarkRenderer.queryIsLowRam(context),
              glRenderer = event.gpuName,
              glVersion = event.graphicsApi,
              reasonFa = "پیشنهاد بر اساس بنچمارک واقعی صحنه Unity (${recLevel.titleFa})",
              reasonEn = "Recommended from real Unity scene benchmark (${recLevel.titleEn})",
              cancelled = event.cancelled,
              failed = event.failed,
              benchmarkSource = com.example.graphics.BenchmarkSource.UNITY_SCENE,
              medianFrameMs = event.medianFrameMs,
              p99FrameMs = event.p99FrameMs,
              sustainedPacingScore = event.sustainedPacingScore,
              cpuFrameMs = event.cpuFrameMs,
              cpuTimingSource = cpuSrc,
              gpuFrameMs = event.gpuFrameMs,
              gpuTimingSource = gpuSrc,
              usedMemoryMb = event.usedMemoryMb,
              systemRamMb = event.systemRamMb,
              deviceModel = event.deviceModel,
              androidVersion = event.androidVersion,
              screenWidth = event.screenWidth,
              screenHeight = event.screenHeight,
              refreshRateHz = event.refreshRateHz,
              isPowerSaveMode = event.isPowerSaveMode,
            )
          onUnityBenchmarkCompleted(result)
        }
      }
    }

  var inspectedPoi by remember(world.id) { mutableStateOf<WalkthroughPoi?>(null) }
  var showFastTravel by remember(world.id) { mutableStateOf(false) }

  // 60 FPS open-world physics + critically-damped spring follow camera + wall-slide collision
  LaunchedEffect(world.id) {
    var prev = 0L
    while (true) {
      withFrameNanos { now ->
        if (prev == 0L) prev = now
        val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.05f)
        prev = now
        pulseTime += dt

        val mag = hypot(joyVec.x, joyVec.y)
        if (mag > 0.12f) {
          isMoving = true
          val yawRad = Math.toRadians(cameraYawDeg.toDouble())
          val cosY = cos(yawRad).toFloat()
          val sinY = sin(yawRad).toFloat()
          val wxDir = joyVec.x * cosY + joyVec.y * sinY
          val wyDir = -joyVec.x * sinY + joyVec.y * cosY
          val clampedMag = mag.coerceAtMost(1f)
          val baseSpeed = if (inVehicle) 225f else 104f
          val boost = if (isSprinting) (if (inVehicle) 1.72f else 1.75f) else 1f
          val speed = baseSpeed * boost * clampedMag
          val targetKmh = (if (inVehicle) 46f else 6.0f) * boost * clampedMag
          currentSpeedKmh += (targetKmh - currentSpeedKmh) * (dt * 8f).coerceIn(0f, 1f)

          val radius = if (inVehicle) 14f else 7.5f
          val curX = if (inVehicle) vehicleX else playerX
          val curY = if (inVehicle) vehicleY else playerY
          // Smooth wall-sliding collision instead of sticking to corners
          val resolved =
            LiveWalkthroughRepository.resolveCollisionWithSlide(
              world = world,
              fromX = curX,
              fromY = curY,
              toX = curX + wxDir * speed * dt,
              toY = curY + wyDir * speed * dt,
              radius = radius,
            )
          val heading = atan2(wyDir, wxDir)
          val deltaHeading = LiveWalkthroughRepository.normalizeAngleRad(heading - (if (inVehicle) vehicleHeading else playerHeading))
          val targetSteer = Math.toDegrees(deltaHeading.toDouble()).toFloat().coerceIn(-28f, 28f)
          steerAngleDeg += (targetSteer - steerAngleDeg) * (dt * 12f).coerceIn(0f, 1f)

          if (inVehicle) {
            val movedDist = hypot(resolved.x - vehicleX, resolved.y - vehicleY)
            wheelSpinDeg = (wheelSpinDeg + EngineerSkeletonRig.computeWheelSpinDeltaDeg(movedDist / dt.coerceAtLeast(0.001f), 2.7f, dt)) % 360f
            vehicleX = resolved.x
            vehicleY = resolved.y
            vehicleHeading = heading
            playerX = resolved.x
            playerY = resolved.y
            playerHeading = heading
          } else {
            playerX = resolved.x
            playerY = resolved.y
            playerHeading = heading
          }
          walkCycle += dt * (if (isSprinting) 1.9f else 1.2f) * clampedMag

          dustTimer += dt
          if (dustTimer > (if (inVehicle) 0.045f else 0.12f) && (inVehicle || isSprinting)) {
            dustTimer = 0f
            dust =
              (dust.map { it.copy(life = it.life - dt * 1.4f, size = it.size + dt * 5f) }.filter { it.life > 0f } +
                WalkthroughDustParticle(resolved.x, resolved.y, life = 0.85f, size = if (inVehicle) 6f else 3.5f)).takeLast(18)
          }
        } else {
          isMoving = false
          steerAngleDeg += (0f - steerAngleDeg) * (dt * 10f).coerceIn(0f, 1f)
          currentSpeedKmh += (0f - currentSpeedKmh) * (dt * 9f).coerceIn(0f, 1f)
          if (currentSpeedKmh < 0.25f) currentSpeedKmh = 0f
          walkCycle += dt * 0.65f
        }

        // Jump / gravity / landing squash physics (on foot)
        if (playerJumpHeight > 0f || playerVy > 0f) {
          playerJumpHeight += playerVy * dt
          playerVy -= 185f * dt
          if (playerJumpHeight <= 0f) {
            playerJumpHeight = 0f
            playerVy = 0f
            landingSquash = 1f
          }
        } else if (landingSquash > 0f) {
          landingSquash = (landingSquash - dt * 4.5f).coerceAtLeast(0f)
        }

        if (dust.isNotEmpty() && !isMoving) {
          dust = dust.map { it.copy(life = it.life - dt * 1.5f, size = it.size + dt * 4f) }.filter { it.life > 0f }
        }

        // Critically-damped spring follow camera with subtle forward look-ahead
        val activeHeading = if (inVehicle) vehicleHeading else playerHeading
        val lookAheadDist = if (isMoving) (if (inVehicle) 18f else 9f) * (currentSpeedKmh / 35f).coerceIn(0.2f, 1.2f) else 0f
        val targetX = (if (inVehicle) vehicleX else playerX) + cos(activeHeading) * lookAheadDist
        val targetY = (if (inVehicle) vehicleY else playerY) + sin(activeHeading) * lookAheadDist
        val stiffness = 36f
        val damping = 12f
        val accX = (targetX - camX) * stiffness - camVelX * damping
        val accY = (targetY - camY) * stiffness - camVelY * damping
        camVelX += accX * dt
        camVelY += accY * dt
        camX += camVelX * dt
        camY += camVelY * dt
      }
    }
  }

  val nearPoi = remember(world.id, playerX, playerY) { LiveWalkthroughRepository.nearestPoi(world, playerX, playerY) }
  val nearVehicle = hypot(playerX - vehicleX, playerY - vehicleY) < 64f
  val (lat, lng) = LiveWalkthroughRepository.worldToLatLng(world, playerX, playerY)
  val elevationM = Gl3dTerrainGeoProvider.sampleElevationMeters(world, playerX, playerY).roundToInt()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .pointerInput(world.id, lookSensitivity) {
          detectTransformGestures { _, pan, gestureZoom, rotation ->
            if (gestureZoom != 1f) zoom = (zoom * gestureZoom).coerceIn(0.65f, 2.55f)
            if (rotation != 0f) {
              cameraYawDeg = (cameraYawDeg + rotation) % 360f
            } else if (hypot(pan.x, pan.y) > 3f && hypot(joyVec.x, joyVec.y) < 0.08f) {
              cameraYawDeg = (cameraYawDeg + pan.x * 0.22f * lookSensitivity) % 360f
              cameraPitchDeg = (cameraPitchDeg + pan.y * 0.16f * lookSensitivity).coerceIn(14f, 76f)
            }
          }
        },
  ) {
    Gl3dWalkthroughViewport(
      world = world,
      highAerialCamera = highAerialCamera,
      graphicsQualityLevel = graphicsLevel,
      appliedProfile = appliedEngineProfile,
      satelliteEnabled = satelliteEnabled,
      shadowsEnabled = shadowsEnabled,
      cameraPitchDeg = cameraPitchDeg,
      cameraDistanceScale = cameraDistanceScale,
      steerAngleDeg = steerAngleDeg,
      wheelSpinDeg = wheelSpinDeg,
      playerJumpHeight = playerJumpHeight,
      playerVerticalVel = playerVy,
      playerLandingSquash = landingSquash,
      speedPullbackFactor = (currentSpeedKmh / 50f).coerceIn(0f, 1f),
      customGlbModel = customGlbModel,
      onSatelliteStatusChanged = { status, attribution ->
        satelliteStatus = status
        satelliteAttribution = attribution
      },
      onStatsUpdated = { gpuStats = it },
      state =
        WalkthroughEntityState(
          playerX = playerX,
          playerY = playerY,
          playerHeadingRad = playerHeading,
          walkCycle = walkCycle,
          isMoving = isMoving,
          isSprinting = isSprinting,
          inVehicle = inVehicle,
          vehicleX = vehicleX,
          vehicleY = vehicleY,
          vehicleHeadingRad = vehicleHeading,
          cameraX = camX,
          cameraY = camY,
          cameraYawDeg = cameraYawDeg,
          zoom = zoom,
          pulseTime = pulseTime,
          dayPhase = dayPhase,
          showAerialOverlay = highAerialCamera,
          showLabels = showLabels,
          activePoiId = nearPoi?.id,
          dust = dust,
        ),
    )

    // Unified LTR HUD container guarantees ZERO RTL/LTR corner collision & maximizes open 3D viewport!
    var showQuickTools by rememberSaveable { mutableStateOf(false) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Box(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 8.dp)) {
        // TOP-LEFT CLUSTER: Single clean row (Back + World Picker + collapsible Tools button)
        Column(
          modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().padding(end = 90.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            WalkthroughBackCircle(onClick = onBack)
            WalkthroughWorldPill(world = world, onClick = onOpenWorldPicker, modifier = Modifier.weight(1f))
            Surface(
              onClick = { showQuickTools = !showQuickTools },
              shape = CircleShape,
              color = if (showQuickTools) Color(0xEE0E7490) else Color(0xDC061322),
              border = BorderStroke(1.2.dp, if (showQuickTools) Color(0xFF67E8F9) else ChadormaluAmber.copy(alpha = 0.78f)),
              shadowElevation = 6.dp,
              modifier = Modifier.size(48.dp).testTag("walkthrough_tools_toggle_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Tune,
                  contentDescription = if (showQuickTools) "بستن ابزارها" else "ابزارهای دوربین و نما",
                  tint = if (showQuickTools) Color.White else ChadormaluAmber,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          // Collapsible Quick-Tools Drawer (CLOSED by default so 3D viewport stays clean & spacious!)
          AnimatedVisibility(visible = showQuickTools, enter = fadeIn(), exit = fadeOut()) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = Color(0xE6061322),
              border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
              shadowElevation = 8.dp,
              modifier = Modifier.fillMaxWidth().testTag("walkthrough_tools_drawer"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  WalkthroughModePill(activeMode = WalkthroughMode.OPEN_WORLD_3D, accent = world.accentColor, onClick = onToggleMode)
                  Surface(
                    onClick = onToggleLabels,
                    shape = RoundedCornerShape(50),
                    color = if (showLabels) Color(0xDC0E7490) else Color(0xB80F2136),
                    border = BorderStroke(1.dp, if (showLabels) IndustrialCyan else Color(0xFF475569)),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_labels_toggle"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(Icons.AutoMirrored.Rounded.Label, contentDescription = "نمایش نام‌ها", tint = Color.White, modifier = Modifier.size(16.dp))
                      Text("نام", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                  }
                  Surface(
                    onClick = {
                      showQuickTools = false
                      showEngineInspector = true
                    },
                    shape = RoundedCornerShape(50),
                    color = Color(0xDC1C2E45),
                    border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.78f)),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_engine_inspector_button"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(Icons.Rounded.Tune, contentDescription = "تنظیمات موتور ۳D و عملکرد", tint = ChadormaluAmber, modifier = Modifier.size(16.dp))
                      Text("تنظیمات", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                  }
                }

                // Active graphics engine badge + direct DLC download action for Unity/Unreal profiles
                Surface(
                  onClick = {
                    if (!activeEngineVariant.isBuiltIn && !isEngineVariantInstalled) {
                      showQuickTools = false
                      onOpenGraphicEngineDlc()
                    } else {
                      showQuickTools = false
                      showEngineInspector = true
                    }
                  },
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (!isEngineVariantInstalled && !activeEngineVariant.isBuiltIn) {
                      ChadormaluAmber.copy(alpha = 0.18f)
                    } else {
                      Color(0xDC0E2238)
                    },
                  border =
                    BorderStroke(
                      1.dp,
                      if (!isEngineVariantInstalled && !activeEngineVariant.isBuiltIn) {
                        ChadormaluAmber.copy(alpha = 0.8f)
                      } else {
                        IndustrialCyan.copy(alpha = 0.55f)
                      },
                    ),
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("walkthrough_graphics_engine_badge"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = "موتور: ${graphicsEngineType.titleFa} (${activeEngineVariant.versionLabel})",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    Text(
                      text =
                        when {
                          appliedEngineProfile.isLoadedFromDlc -> "اعمال‌شده • DLC"
                          activeEngineVariant.isBuiltIn -> "داخلی"
                          isEngineVariantInstalled -> "آماده • DLC"
                          else -> "دانلود از DLC"
                        },
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color =
                        when {
                          appliedEngineProfile.isLoadedFromDlc -> Color(0xFF67E8F9)
                          activeEngineVariant.isBuiltIn -> EmeraldEco
                          isEngineVariantInstalled -> Color(0xFF67E8F9)
                          else -> ChadormaluAmber
                        },
                    )
                  }
                }

                WalkthroughCameraControlsColumn(
                  dayPhase = dayPhase,
                  aerialOverlayEnabled = highAerialCamera,
                  onCycleDayPhase = {
                    val all = WalkthroughDayPhase.entries
                    dayPhase = all[(all.indexOf(dayPhase) + 1) % all.size]
                  },
                  onToggleAerialOverlay = { highAerialCamera = !highAerialCamera },
                  onRotateLeft = { cameraYawDeg = (cameraYawDeg - 22.5f) % 360f },
                  onRotateRight = { cameraYawDeg = (cameraYawDeg + 22.5f) % 360f },
                  onZoomIn = { zoom = (zoom + 0.22f).coerceAtMost(2.55f) },
                  onZoomOut = { zoom = (zoom - 0.22f).coerceAtLeast(0.65f) },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }

          // Contextual POI Banner (only when near a site landmark)
          AnimatedVisibility(visible = nearPoi != null && !showQuickTools, enter = fadeIn(), exit = fadeOut()) {
            nearPoi?.let { poi ->
              Surface(
                onClick = { inspectedPoi = poi },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xE00C2338),
                border = BorderStroke(1.2.dp, poi.accentColor),
                modifier = Modifier.minimumInteractiveComponentSize().widthIn(max = 220.dp).testTag("walkthrough_poi_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = poi.accentColor, modifier = Modifier.size(15.dp))
                  Text(
                    poi.titleFa,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        // TOP-RIGHT CLUSTER: Compact Minimap Radar + sleek single-pill telemetry
        Column(
          modifier = Modifier.align(Alignment.TopEnd),
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          WalkthroughMinimapRadar(
            world = world,
            playerX = playerX,
            playerY = playerY,
            playerHeadingRad = playerHeading,
            vehicleX = vehicleX,
            vehicleY = vehicleY,
            cameraYawDeg = cameraYawDeg,
            activePoiId = nearPoi?.id,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC061322),
            border = BorderStroke(1.dp, world.accentColor.copy(alpha = 0.45f)),
          ) {
            Text(
              text =
                String.format(
                  Locale.US,
                  "%s • %d FPS • %dm%s",
                  activeEngineVariant.versionLabel.substringBefore(" "),
                  gpuStats.fps,
                  elevationM,
                  if (world.mapScaleLabelFa.isNotBlank()) " • ${world.mapScaleLabelFa.substringAfter("• ").trim()}" else "",
                ),
              style = MaterialTheme.typography.labelSmall,
              fontSize = 8.5.sp,
              color = Color(0xFFBAE6FD),
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }

        // BOTTOM-LEFT: Compact Virtual Joystick
        VirtualWalkJoystick(
          onVectorChanged = { joyVec = it },
          modifier = Modifier.align(Alignment.BottomStart),
        )

        // BOTTOM-RIGHT: Speedometer Dial + Action Buttons Cluster
        WalkthroughActionButtonsCluster(
          speedKmh = currentSpeedKmh.roundToInt(),
          accent = world.accentColor,
          isSprinting = isSprinting,
          nearVehicle = nearVehicle,
          inVehicle = inVehicle,
          nearPoiTitle = nearPoi?.titleFa,
          onToggleSprint = { isSprinting = !isSprinting },
          onJump = {
            if (!inVehicle && playerJumpHeight <= 0.05f) {
              playerVy = 68f
              landingSquash = 0f
            }
          },
          onToggleVehicle = {
            if (inVehicle) {
              inVehicle = false
              val exit = LiveWalkthroughRepository.resolveCollision(world, vehicleX + 20f, vehicleY + 12f, 7.5f)
              playerX = exit.x
              playerY = exit.y
            } else if (nearVehicle) {
              inVehicle = true
              playerJumpHeight = 0f
              playerVy = 0f
            }
          },
          onInspectPoi = { inspectedPoi = nearPoi },
          onOpenFastTravel = { showFastTravel = true },
          modifier = Modifier.align(Alignment.BottomEnd),
        )
      }
    }
  }

  // 3D Engine, PBR, LOD, Shadows, Camera, Satellite & GLB Inspector Dialog
  if (showEngineInspector) {
    Gl3dEngineInspectorDialog(
      stats = gpuStats,
      elevationMeters = elevationM,
      graphicsLevel = graphicsLevel,
      satelliteEnabled = satelliteEnabled,
      satelliteStatus = satelliteStatus,
      satelliteAttribution = satelliteAttribution,
      shadowsEnabled = shadowsEnabled,
      cameraDistanceScale = cameraDistanceScale,
      lookSensitivity = lookSensitivity,
      loadedGlbName = customGlbModel?.name,
      glbStatusMessage = glbStatusMessage,
      glbWarnings = glbWarnings,
      onSelectGraphicsLevel = onSelectGraphicsLevel,
      onToggleSatellite = { satelliteEnabled = it },
      onToggleShadows = { shadowsEnabled = it },
      onCameraDistanceChanged = { cameraDistanceScale = it },
      onLookSensitivityChanged = { lookSensitivity = it },
      onImportGlb = { glbPickerLauncher.launch(arrayOf("*/*")) },
      onClearGlb = {
        customGlbModel = null
        glbStatusMessage = null
        glbWarnings = emptyList()
      },
      onOpen3dContentUpdater = {
        showEngineInspector = false
        show3dContentUpdater = true
      },
      onLaunchUnityPoc = {
        showEngineInspector = false
        val intent =
          com.example.walkthrough.DefaultWalkthroughLauncher.buildUnityPocIntent(
            context = context,
            worldId = world.id,
            qualityLevel = graphicsLevel.tierIndex,
            dayPhase = dayPhase.name,
            language = "fa",
            isDarkTheme = true,
            isLowRamDevice = com.example.graphics.GraphicsBenchmarkRenderer.queryIsLowRam(context),
            thermalStatus = com.example.graphics.GraphicsBenchmarkRenderer.queryThermalStatus(context),
          )
        unityPocLauncher.launch(intent)
      },
      onDismiss = { showEngineInspector = false },
    )
  }

  if (show3dContentUpdater) {
    com.example.walkthrough.Walkthrough3dUpdaterDialog(
      onLoadLocalGlb = { file ->
        glbStatusMessage = "در حال بارگذاری ${file.name}..."
        glbWarnings = emptyList()
        scope.launch {
          val parsed =
            withContext(Dispatchers.IO) {
              GlbGltfLoader.loadFromDocumentUri(context, android.net.Uri.fromFile(file))
            }
          parsed
            .onSuccess { model ->
              customGlbModel = model
              val texInfo = if (model.hasEmbeddedTextures) " • بافت همراه فعال" else ""
              glbStatusMessage = "بارگذاری موفق از آپدیت ۳D (${model.totalVertices} رأس$texInfo)"
              glbWarnings = model.warnings
            }
            .onFailure { err ->
              glbStatusMessage = "خطا در خواندن ${file.name}: ${err.localizedMessage ?: "نامشخص"}"
            }
        }
      },
      onDismiss = { show3dContentUpdater = false },
    )
  }

  // POI Engineering Detail Dialog
  inspectedPoi?.let { poi ->
    AlertDialog(
      onDismissRequest = { inspectedPoi = null },
      containerColor = Color(0xFF0C2036),
      titleContentColor = Color.White,
      textContentColor = Color(0xFFE2E8F0),
      title = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = poi.accentColor)
            Column {
              Text(poi.titleFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text("${poi.categoryFa} • ${poi.kksCode}", style = MaterialTheme.typography.labelSmall, color = poi.accentColor)
            }
          }
        }
      },
      text = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(poi.summaryFa, style = MaterialTheme.typography.bodySmall)
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            poi.specs.forEach { (k, v) ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(k, style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
                Text(v, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
            Surface(shape = RoundedCornerShape(12.dp), color = ChadormaluAmber.copy(alpha = 0.14f), border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.5f))) {
              Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(18.dp))
                Text(poi.safetyTipFa, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFEF3C7))
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val (pLat, pLng) = LiveWalkthroughRepository.worldToLatLng(world, poi.x, poi.y)
            val url = String.format(Locale.US, "https://www.google.com/maps/@%.6f,%.6f,19z/data=!3m1!1e3", pLat, pLng)
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
          },
          colors = ButtonDefaults.buttonColors(containerColor = IndustrialCyan),
        ) {
          Text("Google Maps")
        }
      },
      dismissButton = {
        TextButton(onClick = { inspectedPoi = null }) { Text("بستن", color = Color(0xFF93C5FD)) }
      },
    )
  }

  // Fast Travel Teleport Dialog
  if (showFastTravel) {
    AlertDialog(
      onDismissRequest = { showFastTravel = false },
      containerColor = Color(0xFF0C2036),
      titleContentColor = Color.White,
      title = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.NearMe, contentDescription = null, tint = IndustrialCyan)
            Text("پرش سریع در ${world.shortTitleFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          }
        }
      },
      text = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            world.pois.forEach { poi ->
              val dist = LiveWalkthroughRepository.distanceMeters(world, playerX, playerY, poi.x, poi.y)
              Surface(
                onClick = {
                  val safe = LiveWalkthroughRepository.resolveCollision(world, poi.x, poi.y, 14f)
                  playerX = safe.x
                  playerY = safe.y
                  if (inVehicle) {
                    vehicleX = safe.x
                    vehicleY = safe.y
                  }
                  camX = safe.x
                  camY = safe.y
                  showFastTravel = false
                },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF132C47),
                border = BorderStroke(1.dp, poi.accentColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(poi.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${poi.categoryFa} • ${poi.kksCode}", style = MaterialTheme.typography.labelSmall, color = poi.accentColor)
                  }
                  Text("$dist m", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldEco)
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showFastTravel = false }) { Text("بستن", color = Color(0xFF93C5FD)) }
      },
    )
  }
}

@Composable
private fun WalkthroughBackCircle(onClick: () -> Unit) {
  Surface(
    shape = CircleShape,
    color = Color(0xDC061322),
    border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.6f)),
    shadowElevation = 6.dp,
    modifier = Modifier.size(44.dp),
  ) {
    IconButton(onClick = onClick, modifier = Modifier.testTag("walkthrough_back_button")) {
      Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = Color.White, modifier = Modifier.size(20.dp))
    }
  }
}

@Composable
private fun WalkthroughWorldPill(
  world: WalkthroughWorldSpec,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = Color(0xDC061322),
    border = BorderStroke(1.2.dp, world.accentColor.copy(alpha = 0.78f)),
    shadowElevation = 6.dp,
    modifier = modifier.minimumInteractiveComponentSize().testTag("walkthrough_world_picker_pill"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(Icons.Rounded.Map, contentDescription = null, tint = world.accentColor, modifier = Modifier.size(16.dp))
      Text(
        world.shortTitleFa,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
    }
  }
}

@Composable
private fun WalkthroughModePill(
  activeMode: WalkthroughMode,
  accent: Color,
  onClick: () -> Unit,
) {
  val nextLabel = if (activeMode == WalkthroughMode.OPEN_WORLD_3D) "گوگل‌مپ" else "۳بعدی"
  val nextIcon = if (activeMode == WalkthroughMode.OPEN_WORLD_3D) Icons.Rounded.Public else Icons.AutoMirrored.Rounded.DirectionsWalk
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = Color(0xDC061322),
    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
    shadowElevation = 6.dp,
    modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_mode_toggle_pill"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(nextIcon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
      Text(nextLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
    }
  }
}
