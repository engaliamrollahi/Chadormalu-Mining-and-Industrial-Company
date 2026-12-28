package com.example.ui.walkthrough3d

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.opengl.GLSurfaceView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.WalkthroughWorldSpec
import com.example.ui.components.WalkthroughEntityState

@Composable
fun Gl3dWalkthroughViewport(
  world: WalkthroughWorldSpec,
  state: WalkthroughEntityState,
  highAerialCamera: Boolean,
  modifier: Modifier = Modifier,
) {
  val lifecycleOwner = LocalLifecycleOwner.current
  var projectedLabels by remember(world.id) { mutableStateOf<List<ProjectedLabel3d>>(emptyList()) }
  var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

  val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
  val renderer =
    remember {
      Gl3dWalkthroughRenderer(
        onLabelsProjected = { list ->
          mainHandler.post { projectedLabels = list }
        },
      )
    }

  renderer.activeWorld = world
  renderer.activeState = state
  renderer.highAerialCamera = highAerialCamera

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

  Box(modifier = modifier.fillMaxSize()) {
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
      },
    )

    // Crisp HUD-safe non-overlapping Persian floating labels projected directly from 3D world space
    if (state.showLabels && projectedLabels.isNotEmpty()) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        textPaint.textSize = (10.5f * density).coerceIn(24f, 36f)
        val padH = 9f * density
        val padGap = 7f * density
        val pillH = textPaint.textSize + 9f * density

        val placedRects =
          mutableListOf(
            RectF(0f, 0f, size.width, 138f * density), // Top bar + radar
            RectF(0f, 138f * density, 62f * density, size.height - 170f * density), // Left camera rail
            RectF(0f, size.height - 180f * density, 165f * density, size.height), // Bottom-left joystick
            RectF(size.width - 175f * density, size.height - 220f * density, size.width, size.height), // Bottom-right speedometer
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
