package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

@Composable
fun StaggeredEntrance(
  index: Int = 0,
  delayPerItemMs: Int = 18,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  if (index <= 0) {
    Box(modifier = modifier) { content() }
    return
  }

  var visible by remember { mutableStateOf(false) }

  LaunchedEffect(index) {
    delay((index * delayPerItemMs).coerceAtMost(55).toLong())
    visible = true
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)),
    modifier = modifier,
  ) {
    content()
  }
}

fun Modifier.springPressScale(
  interactionSource: MutableInteractionSource,
  pressedScale: Float = 0.98f,
): Modifier = composed {
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) pressedScale else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "press_scale",
    )
  this.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

fun Modifier.animatedAuroraGlow(
  primaryColor: Color,
  secondaryColor: Color,
): Modifier =
  this.drawWithCache {
    val startCenter = Offset(size.width * 0.28f, size.height * 0.30f)
    val startRadius = size.maxDimension * 0.65f
    val primaryBrush =
      Brush.radialGradient(
        colors = listOf(primaryColor.copy(alpha = 0.16f), Color.Transparent),
        center = startCenter,
        radius = startRadius.coerceAtLeast(1f),
      )

    val endCenter = Offset(size.width * 0.78f, size.height * 0.72f)
    val endRadius = size.maxDimension * 0.52f
    val secondaryBrush =
      Brush.radialGradient(
        colors = listOf(secondaryColor.copy(alpha = 0.13f), Color.Transparent),
        center = endCenter,
        radius = endRadius.coerceAtLeast(1f),
      )

    onDrawBehind {
      drawCircle(brush = primaryBrush, radius = startRadius, center = startCenter)
      drawCircle(brush = secondaryBrush, radius = endRadius, center = endCenter)
    }
  }

@Composable
fun PulsingBeacon(
  modifier: Modifier = Modifier,
  minScale: Float = 1f,
  maxScale: Float = 1f,
  content: @Composable () -> Unit,
) {
  Box(modifier = modifier) {
    content()
  }
}
