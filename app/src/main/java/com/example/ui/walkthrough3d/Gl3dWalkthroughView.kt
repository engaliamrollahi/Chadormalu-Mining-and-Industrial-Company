package com.example.ui.walkthrough3d

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.opengl.GLSurfaceView
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.graphics.GraphicsQualityLevel
import com.example.model.WalkthroughWorldSpec
import com.example.ui.components.WalkthroughEntityState
import kotlin.math.roundToInt

@Composable
fun Gl3dWalkthroughViewport(
  world: WalkthroughWorldSpec,
  state: WalkthroughEntityState,
  highAerialCamera: Boolean,
  graphicsQualityLevel: GraphicsQualityLevel = GraphicsQualityLevel.HIGH,
  appliedProfile: com.example.graphics.AppliedGraphicsEngineProfile? = null,
  qualityPreset: Gl3dQualityPreset = Gl3dQualityPreset.AUTO,
  satelliteEnabled: Boolean = false,
  shadowsEnabled: Boolean = true,
  cameraPitchDeg: Float = 26f,
  cameraDistanceScale: Float = 1.0f,
  steerAngleDeg: Float = 0f,
  wheelSpinDeg: Float = 0f,
  playerJumpHeight: Float = 0f,
  playerVerticalVel: Float = 0f,
  playerLandingSquash: Float = 0f,
  speedPullbackFactor: Float = 0f,
  customGlbModel: ParsedGlbModel? = null,
  onSatelliteStatusChanged: (Gl3dTerrainGeoProvider.SatelliteLoadStatus, String) -> Unit = { _, _ -> },
  onStatsUpdated: (Gl3dPerformanceStats) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val isLowRam = remember(context) { Gl3dLodAndMemoryManager.detectLowRamDevice(context) }
  val graphicsConfig =
    remember(graphicsQualityLevel, appliedProfile) {
      com.example.graphics.GraphicsProfileApplier.applyToPresetConfig(
        graphicsQualityLevel.config(),
        appliedProfile,
      )
    }

  var projectedLabels by remember(world.id) { mutableStateOf<List<ProjectedLabel3d>>(emptyList()) }
  var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }
  var rawViewSize by remember { mutableStateOf(IntSize.Zero) }
  var loadedSatelliteBmp by remember(world.id) { mutableStateOf<Bitmap?>(null) }
  val mainHandler = remember { Handler(Looper.getMainLooper()) }

  val renderer =
    remember {
      Gl3dWalkthroughRenderer(
        onLabelsProjected = { list -> mainHandler.post { projectedLabels = list } },
        onStatsUpdated = { stats -> mainHandler.post { onStatsUpdated(stats) } },
      )
    }

  LaunchedEffect(world.id, satelliteEnabled) {
    if (satelliteEnabled && loadedSatelliteBmp == null) {
      onSatelliteStatusChanged(Gl3dTerrainGeoProvider.SatelliteLoadStatus.LOADING, "")
      val res =
        Gl3dTerrainGeoProvider.loadSatelliteMosaic(
          context,
          world,
          zoom = Gl3dTerrainGeoProvider.recommendedSatelliteZoom(world),
        )
      loadedSatelliteBmp = res.bitmap
      renderer.pendingSatelliteBitmap = res.bitmap
      renderer.pendingSatelliteUvRect = res.uvRect
      renderer.satelliteBitmapDirty = true
      onSatelliteStatusChanged(res.status, res.attribution)
    } else if (!satelliteEnabled) {
      renderer.satelliteEnabled = false
      onSatelliteStatusChanged(Gl3dTerrainGeoProvider.SatelliteLoadStatus.IDLE, "")
    }
  }

  LaunchedEffect(customGlbModel) {
    renderer.pendingGlbModel = customGlbModel
    renderer.glbModelDirty = true
  }

  renderer.activeWorld = world
  renderer.activeState = state
  renderer.highAerialCamera = highAerialCamera
  renderer.graphicsConfig = graphicsConfig
  renderer.qualityPreset = qualityPreset
  renderer.isLowRamDevice = isLowRam
  renderer.satelliteEnabled = satelliteEnabled && loadedSatelliteBmp != null
  renderer.shadowsEnabled = shadowsEnabled
  renderer.cameraPitchDeg = cameraPitchDeg
  renderer.cameraDistanceScale = cameraDistanceScale
  renderer.steerAngleDeg = steerAngleDeg
  renderer.wheelSpinDeg = wheelSpinDeg
  renderer.playerJumpHeight = playerJumpHeight
  renderer.playerVerticalVel = playerVerticalVel
  renderer.playerLandingSquash = playerLandingSquash
  renderer.speedPullbackFactor = speedPullbackFactor

  // Apply real EGL surface render resolution scaling when layout size or active preset changes
  LaunchedEffect(glViewRef, rawViewSize, graphicsConfig.renderResolutionScale) {
    val view = glViewRef ?: return@LaunchedEffect
    if (rawViewSize.width <= 0 || rawViewSize.height <= 0) return@LaunchedEffect
    val scale = graphicsConfig.renderResolutionScale.coerceIn(0.50f, 1.0f)
    if (scale >= 0.99f) {
      view.holder.setSizeFromLayout()
    } else {
      val scaledW = (rawViewSize.width * scale).roundToInt().coerceAtLeast(320)
      val scaledH = (rawViewSize.height * scale).roundToInt().coerceAtLeast(320)
      view.holder.setFixedSize(scaledW, scaledH)
    }
  }

  DisposableEffect(lifecycleOwner, glViewRef) {
    val obs = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> glViewRef?.onResume()
        Lifecycle.Event.ON_PAUSE -> glViewRef?.onPause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(obs)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(obs)
      mainHandler.removeCallbacksAndMessages(null)
      glViewRef?.queueEvent { renderer.releaseGlResources() }
    }
  }

  val textPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }
  val bgPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(215, 6, 17, 30)
        style = Paint.Style.FILL
      }
    }
  val strokePaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
      }
    }

  Box(modifier = modifier.fillMaxSize().onSizeChanged { rawViewSize = it }) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { ctx ->
        GLSurfaceView(ctx).apply {
          setEGLContextClientVersion(2)
          setEGLConfigChooser(8, 8, 8, 8, 16, 0)
          preserveEGLContextOnPause = true
          setRenderer(renderer)
          renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
          glViewRef = this
        }
      },
      update = {
        renderer.activeWorld = world
        renderer.activeState = state
        renderer.highAerialCamera = highAerialCamera
        renderer.graphicsConfig = graphicsConfig
        renderer.qualityPreset = qualityPreset
        renderer.satelliteEnabled = satelliteEnabled && loadedSatelliteBmp != null
        renderer.shadowsEnabled = shadowsEnabled
        renderer.cameraPitchDeg = cameraPitchDeg
        renderer.cameraDistanceScale = cameraDistanceScale
        renderer.steerAngleDeg = steerAngleDeg
        renderer.wheelSpinDeg = wheelSpinDeg
        renderer.playerJumpHeight = playerJumpHeight
        renderer.playerVerticalVel = playerVerticalVel
        renderer.playerLandingSquash = playerLandingSquash
        renderer.speedPullbackFactor = speedPullbackFactor
      },
    )

    if (state.showLabels && projectedLabels.isNotEmpty()) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        textPaint.textSize = (10.5f * density).coerceIn(24f, 36f)
        val padH = 9f * density
        val padGap = 7f * density
        val pillH = textPaint.textSize + 9f * density

        val placedRects =
          mutableListOf(
            RectF(0f, 0f, size.width, 138f * density),
            RectF(0f, 138f * density, 62f * density, size.height - 170f * density),
            RectF(0f, size.height - 180f * density, 165f * density, size.height),
            RectF(size.width - 175f * density, size.height - 220f * density, size.width, size.height),
          )
        var drawn = 0
        val maxLabels = 5

        drawIntoCanvas { canvas ->
          val nc = canvas.nativeCanvas
          for (lbl in projectedLabels.sortedBy { it.priority }) {
            if (drawn >= maxLabels) break
            val ax = lbl.screenPos.x
            val ay = lbl.screenPos.y
            if (ax !in 16f..(size.width - 16f) || ay !in 16f..(size.height - 16f)) continue

            val tw = textPaint.measureText(lbl.text)
            val halfW = tw * 0.5f + padH
            val py = ay - 14f * density
            val rect = RectF(ax - halfW, py - pillH * 0.5f, ax + halfW, py + pillH * 0.5f)
            val padded = RectF(rect.left - padGap, rect.top - padGap, rect.right + padGap, rect.bottom + padGap)

            if (rect.left < 6f * density || rect.right > size.width - 6f * density || rect.top < 10f * density || rect.bottom > size.height - 10f * density) {
              continue
            }
            if (placedRects.any { RectF.intersects(it, padded) }) continue

            val argb =
              android.graphics.Color.argb(
                225,
                (lbl.accentColor.red * 255).toInt(),
                (lbl.accentColor.green * 255).toInt(),
                (lbl.accentColor.blue * 255).toInt(),
              )
            strokePaint.color = argb
            nc.drawLine(ax, ay, ax, rect.bottom, strokePaint)
            nc.drawCircle(ax, ay, 3f * density, strokePaint)
            nc.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, bgPaint)
            nc.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, strokePaint)
            nc.drawText(lbl.text, ax, py + textPaint.textSize * 0.34f, textPaint)
            placedRects.add(padded)
            drawn++
          }
        }
      }
    }
  }
}
