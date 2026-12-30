package com.example.graphics

import android.opengl.GLSurfaceView
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import java.util.concurrent.atomic.AtomicBoolean
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Non-blocking, cancellable overlay dialog running the real OpenGL ES benchmark scene
 * and reporting honest progress and live FPS telemetry.
 */
@Composable
fun GraphicsBenchmarkOverlay(
  isEnglish: Boolean,
  onComplete: (GraphicsBenchmarkResult) -> Unit,
  onDismissCancelled: (GraphicsBenchmarkResult) -> Unit,
) {
  val context = LocalContext.current
  val mainHandler = remember { Handler(Looper.getMainLooper()) }
  val currentOnComplete by rememberUpdatedState(onComplete)
  val currentOnDismissCancelled by rememberUpdatedState(onDismissCancelled)
  var progress by remember { mutableFloatStateOf(0f) }
  var liveFps by remember { mutableFloatStateOf(0f) }
  val delivered = remember { AtomicBoolean(false) }
  val disposed = remember { AtomicBoolean(false) }

  val renderer = remember(context) {
    GraphicsBenchmarkRenderer(
      context = context.applicationContext,
      onProgress = { p, fps ->
        mainHandler.post {
          if (!disposed.get() && !delivered.get()) {
            progress = p
            liveFps = fps
          }
        }
      },
      onFinished = { result ->
        if (delivered.compareAndSet(false, true)) {
          mainHandler.post {
            if (!disposed.get()) {
              if (result.cancelled) currentOnDismissCancelled(result)
              else currentOnComplete(result)
            }
          }
        }
      },
    )
  }

  DisposableEffect(Unit) {
    onDispose {
      disposed.set(true)
      renderer.requestCancel()
      mainHandler.removeCallbacksAndMessages(null)
    }
  }

  Dialog(
    onDismissRequest = { renderer.requestCancel() },
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
      usePlatformDefaultWidth = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color(0xFF0F1B2B),
      border = BorderStroke(1.2.dp, Color(0xFF2B4C6F)),
      tonalElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .testTag("graphics_benchmark_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0D9488).copy(alpha = 0.22f),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = if (isEnglish) "Graphics benchmark" else "بنچمارک گرافیک",
                tint = Color(0xFF2DD4BF),
                modifier = Modifier.size(22.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isEnglish) "Android GPU Baseline Diagnostic" else "تشخیص پایه گرافیک اندروید (OpenGL ES)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              text = if (isEnglish) {
                "General OpenGL ES CPU-wall frame pacing (GPU timer unavailable). Unity scene runs its own benchmark when linked."
              } else {
                "سنجش عمومی زمان فریم OpenGL ES (تایمر GPU ناموجود). صحنه Unity پس از اتصال، بنچمارک اختصاصی خود را اجرا می‌کند."
              },
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFCBD5E1),
            )
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A1422)),
        ) {
          AndroidView(
            modifier = Modifier.matchParentSize(),
            factory = { ctx ->
              GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                preserveEGLContextOnPause = true
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
              }
            },
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(10.dp),
          ) {
            Text(
              text = if (liveFps > 0f) "${liveFps.toInt()} FPS" else if (isEnglish) "Warming up…" else "در حال گرم‌شدن...",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF5EEAD4),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        LinearProgressIndicator(
          progress = { progress },
          color = Color(0xFF2DD4BF),
          trackColor = Color(0xFF1E354F),
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50)),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${(progress * 100f).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF94A3B8),
          )
          OutlinedButton(
            onClick = { renderer.requestCancel() },
            border = BorderStroke(1.dp, Color(0xFF475569)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE2E8F0)),
            modifier = Modifier.testTag("graphics_benchmark_cancel_btn"),
          ) {
            Text(if (isEnglish) "Skip" else "انصراف")
          }
        }
      }
    }
  }
}
