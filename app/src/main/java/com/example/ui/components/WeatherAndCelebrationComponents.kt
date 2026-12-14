package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnimationLevel
import com.example.data.GraphicsQuality
import com.example.data.UiCelebrationEvent
import com.example.data.WeatherEnvironmentMode
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.LocalAppVisualConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private data class SceneryParticle(
  val seedX: Float,
  val seedY: Float,
  val speed: Float,
  val sizeDp: Float,
  val drift: Float,
  val colorIdx: Int,
)

@Composable
fun LiveWeatherSceneryOverlay(
  weatherMode: WeatherEnvironmentMode,
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  if (weatherMode == WeatherEnvironmentMode.OFF || visual.batterySaver) return

  val particles =
    remember(weatherMode, visual.graphicsQuality) {
      val count =
        when (visual.graphicsQuality) {
          GraphicsQuality.HIGH -> 22
          GraphicsQuality.BALANCED -> 13
          GraphicsQuality.LOW -> 7
        }
      List(count) { i ->
        SceneryParticle(
          seedX = ((i * 73 + 17) % 100) / 100f,
          seedY = ((i * 41 + 9) % 100) / 100f,
          speed = 0.65f + ((i * 19) % 10) * 0.08f,
          sizeDp = 5f + ((i * 13) % 7),
          drift = ((i % 5) - 2) * 0.06f,
          colorIdx = i % 4,
        )
      }
    }

  val animateMotion = visual.animationLevel != AnimationLevel.OFF && !visual.batterySaver
  val cycleMs = (9_500 * visual.speedPreset.durationScale).toInt().coerceAtLeast(2_400)
  val tickProgress =
    if (animateMotion) {
      val inf = rememberInfiniteTransition(label = "weather_cycle")
      val valState by
        inf.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec = infiniteRepeatable(tween(cycleMs, easing = LinearEasing), RepeatMode.Restart),
          label = "weather_t",
        )
      valState
    } else {
      0.35f
    }

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@Canvas

    when (weatherMode) {
      WeatherEnvironmentMode.LEAF_FALL -> {
        drawRect(
          brush =
            Brush.verticalGradient(
              listOf(
                Color(0xFF0A3A2E).copy(alpha = if (visual.isDarkTheme) 0.42f else 0.14f),
                Color.Transparent,
                Color(0xFF14532D).copy(alpha = if (visual.isDarkTheme) 0.30f else 0.10f),
              ),
            ),
        )
        val leafPalette =
          listOf(
            Color(0xFF34D399).copy(alpha = 0.42f),
            Color(0xFFFBBF24).copy(alpha = 0.48f),
            Color(0xFFF97316).copy(alpha = 0.40f),
            Color(0xFF10B981).copy(alpha = 0.38f),
          )
        particles.forEach { p ->
          val prog = (p.seedY + tickProgress * p.speed) % 1f
          val y = prog * (h + 40f) - 20f
          val sway = sin(prog * 2f * PI.toFloat() + p.seedX * 6f) * 26.dp.toPx()
          val x = ((p.seedX + prog * p.drift) * w + sway).coerceIn(-20f, w + 20f)
          val leafW = p.sizeDp.dp.toPx() * 1.45f
          val leafH = p.sizeDp.dp.toPx() * 0.85f
          rotate(degrees = prog * 240f + p.seedX * 180f, pivot = Offset(x, y)) {
            drawOval(
              color = leafPalette[p.colorIdx],
              topLeft = Offset(x - leafW / 2f, y - leafH / 2f),
              size = Size(leafW, leafH),
            )
          }
        }
      }

      WeatherEnvironmentMode.SUNSHINE -> {
        val sunCenter = Offset(w * 0.85f, h * 0.10f)
        drawCircle(
          brush =
            Brush.radialGradient(
              listOf(Color(0xFFFDE047).copy(alpha = 0.28f), Color(0xFFF59E0B).copy(alpha = 0.08f), Color.Transparent),
              center = sunCenter,
              radius = size.maxDimension * 0.48f,
            ),
          radius = size.maxDimension * 0.48f,
          center = sunCenter,
        )
        particles.take(10).forEachIndexed { idx, p ->
          val shimmerAlpha = 0.12f + 0.14f * sin((tickProgress + idx * 0.1f) * 2f * PI.toFloat())
          drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = shimmerAlpha.coerceIn(0.05f, 0.32f)),
            radius = p.sizeDp.dp.toPx() * 0.65f,
            center = Offset(p.seedX * w, p.seedY * h * 0.72f),
          )
        }
      }

      WeatherEnvironmentMode.RAIN_CLOUDY -> {
        drawRect(
          brush =
            Brush.verticalGradient(
              listOf(Color(0xFF1E3A5F).copy(alpha = 0.34f), Color.Transparent),
            ),
        )
        particles.forEach { p ->
          val prog = (p.seedY + tickProgress * p.speed * 1.5f) % 1f
          val y = prog * h
          val x = ((p.seedX + prog * 0.06f) % 1f) * w
          drawLine(
            color = Color(0xFF7DD3FC).copy(alpha = 0.34f),
            start = Offset(x, y),
            end = Offset(x - 6.dp.toPx(), y + 18.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
          )
        }
      }

      WeatherEnvironmentMode.WINTER_SNOW -> {
        drawRect(
          brush =
            Brush.verticalGradient(
              listOf(Color(0xFF0F294A).copy(alpha = 0.32f), Color.Transparent),
            ),
        )
        particles.forEach { p ->
          val prog = (p.seedY + tickProgress * p.speed * 0.7f) % 1f
          val sway = cos(prog * 2f * PI.toFloat() + p.seedX * 4f) * 18.dp.toPx()
          val x = (p.seedX * w + sway).coerceIn(0f, w)
          val y = prog * h
          drawCircle(
            color = Color.White.copy(alpha = 0.50f),
            radius = (p.sizeDp * 0.45f).dp.toPx(),
            center = Offset(x, y),
          )
        }
      }

      WeatherEnvironmentMode.MOONLIGHT_NIGHT -> {
        drawRect(
          brush =
            Brush.verticalGradient(
              listOf(Color(0xFF030B1E).copy(alpha = 0.48f), Color.Transparent),
            ),
        )
        val moonCenter = Offset(w * 0.16f, h * 0.12f)
        drawCircle(
          brush =
            Brush.radialGradient(
              listOf(Color(0xFFBAE6FD).copy(alpha = 0.25f), Color.Transparent),
              center = moonCenter,
              radius = 90.dp.toPx(),
            ),
          radius = 90.dp.toPx(),
          center = moonCenter,
        )
        drawCircle(color = Color(0xFFE0F2FE).copy(alpha = 0.72f), radius = 16.dp.toPx(), center = moonCenter)
        drawCircle(
          color = Color(0xFF061530),
          radius = 13.dp.toPx(),
          center = Offset(moonCenter.x + 6.dp.toPx(), moonCenter.y - 4.dp.toPx()),
        )
        particles.forEachIndexed { idx, p ->
          val twinkle = 0.25f + 0.55f * ((sin((tickProgress * 2f + idx * 0.3f) * PI.toFloat()) + 1f) / 2f)
          drawCircle(
            color = Color(0xFFE0F2FE).copy(alpha = twinkle),
            radius = 1.6.dp.toPx(),
            center = Offset(p.seedX * w, p.seedY * h * 0.68f),
          )
        }
      }

      WeatherEnvironmentMode.OFF -> Unit
    }
  }
}

fun Modifier.shimmerSheen(enabled: Boolean): Modifier =
  if (!enabled) this
  else
    this.drawWithContent {
      drawContent()
      drawRect(
        brush =
          Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.08f), Color.Transparent),
            start = Offset(0f, 0f),
            end = Offset(size.width * 0.75f, size.height * 0.45f),
          ),
      )
    }

@Composable
fun CelebrationConfettiOverlay(
  event: UiCelebrationEvent?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(event) {
    if (event != null) {
      delay(2_900L)
      onDismiss()
    }
  }

  val inf = rememberInfiniteTransition(label = "confetti_fall")
  val progress by
    inf.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
      label = "confetti_t",
    )

  AnimatedVisibility(
    visible = event != null,
    enter = fadeIn() + scaleIn(initialScale = 0.88f),
    exit = fadeOut(),
    modifier = modifier.fillMaxSize(),
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val colors = listOf(Color(0xFFFBBF24), Color(0xFF34D399), Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFFB7185))
        repeat(36) { idx ->
          val sx = ((idx * 37 + 11) % 100) / 100f
          val sy = ((idx * 23) % 100) / 100f
          val y = ((sy + progress * 1.4f) % 1f) * size.height
          val x = sx * size.width + sin((progress * 6f + idx) * PI.toFloat()) * 16.dp.toPx()
          rotate(degrees = progress * 360f + idx * 30f, pivot = Offset(x, y)) {
            drawRect(
              color = colors[idx % colors.size],
              topLeft = Offset(x, y),
              size = Size(8.dp.toPx(), 12.dp.toPx()),
            )
          }
        }
      }

      if (event != null) {
        val (title, subtitle) =
          when (event) {
            is UiCelebrationEvent.LevelUp ->
              "تبریک! ارتقا به سطح ${event.newLevel} 🎉" to "ظرفیت انرژی قهوه شما به‌صورت خودکار ۱۰/۱۰ شارژ شد!"
            is UiCelebrationEvent.GiftClaimed ->
              event.title to "+${event.coins} سکه و +${event.xp} XP به حساب شما اضافه شد"
            is UiCelebrationEvent.ExamMilestone ->
              event.title to "پیشرفت و دقت پاسخ‌گویی در کارنامه شما ثبت گردید"
          }
        Surface(
          onClick = onDismiss,
          shape = RoundedCornerShape(20.dp),
          color = Color(0xFF103774),
          border = BorderStroke(1.8.dp, ChadormaluAmber),
          shadowElevation = 10.dp,
          modifier = Modifier.padding(top = 84.dp, start = 20.dp, end = 20.dp).fillMaxWidth().testTag("celebration_banner"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(Icons.Rounded.Celebration, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(30.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
              Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFDE68A))
            }
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
          }
        }
      }
    }
  }
}
