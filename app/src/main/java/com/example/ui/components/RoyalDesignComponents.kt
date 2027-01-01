package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AnimationLevel
import com.example.data.CardFrameStyle
import com.example.data.GraphicsQuality
import com.example.ui.theme.LocalAppVisualConfig
import com.example.ui.theme.RoyalWood

/**
 * Geometric turquoise-tile, warm royal-wood, and live weather scenery backdrop.
 * Automatically simplified in Battery Saver or Low Graphics mode.
 */
@Composable
fun RoyalGeometricBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val visual = LocalAppVisualConfig.current
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val bgColor = MaterialTheme.colorScheme.background

  val drawBackdrop = !visual.batterySaver && !visual.highContrast && visual.graphicsQuality != GraphicsQuality.LOW

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(bgColor)
        .then(
          if (!drawBackdrop) Modifier
          else
            Modifier.drawWithCache {
              val isDark = visual.isDarkTheme
              val tileStep = if (visual.graphicsQuality == GraphicsQuality.HIGH) 92.dp.toPx() else 136.dp.toPx()
              val lineColor = primary.copy(alpha = if (isDark) 0.055f else 0.045f)
              val accentColor = secondary.copy(alpha = if (isDark) 0.045f else 0.035f)
              val woodColor = RoyalWood.copy(alpha = if (isDark) 0.08f else 0.025f)

              val topGlow =
                Brush.radialGradient(
                  colors = listOf(primary.copy(alpha = if (isDark) 0.13f else 0.06f), Color.Transparent),
                  center = Offset(size.width * 0.82f, size.height * 0.08f),
                  radius = (size.maxDimension * 0.55f).coerceAtLeast(1f),
                )
              val bottomWoodGlow =
                Brush.radialGradient(
                  colors = listOf(woodColor, Color.Transparent),
                  center = Offset(size.width * 0.16f, size.height * 0.90f),
                  radius = (size.maxDimension * 0.55f).coerceAtLeast(1f),
                )

              onDrawBehind {
                drawRect(brush = topGlow)
                drawRect(brush = bottomWoodGlow)

                var y = 0f
                var row = 0
                while (y < size.height + tileStep) {
                  var x = if (row % 2 == 0) 0f else tileStep * 0.5f
                  while (x < size.width + tileStep) {
                    val half = tileStep * 0.32f
                    val path =
                      Path().apply {
                        moveTo(x, y - half)
                        lineTo(x + half, y)
                        lineTo(x, y + half)
                        lineTo(x - half, y)
                        close()
                      }
                    drawPath(path = path, color = lineColor, style = Stroke(width = 1.dp.toPx()))
                    if (visual.graphicsQuality == GraphicsQuality.HIGH) {
                      drawCircle(color = accentColor, radius = 2.2.dp.toPx(), center = Offset(x, y))
                    }
                    x += tileStep
                  }
                  y += tileStep * 0.85f
                  row++
                }
              }
            },
        ),
  ) {
    if (!visual.highContrast) {
      LiveWeatherSceneryOverlay(weatherMode = visual.weatherMode)
    }
    content()
  }
}

/**
 * Elevated 3D Bevel Card supporting all 5 Frame Styles (Quiz Blue default, Sky Blue, Navy Gold, Light Glass, Theme Match),
 * bright top highlight, deep 3D shadow lip, press sink, and optional glass shimmer.
 */
@Composable
fun Elevated3DBevelCard(
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  containerColor: Color? = null,
  onClick: (() -> Unit)? = null,
  enableHaptics: Boolean = true,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  val visual = LocalAppVisualConfig.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && visual.effectiveDurationScale > 0f) 0.978f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
      label = "bevel_card_scale",
    )

  val cornerShape = RoundedCornerShape(visual.cornerRadius)
  val resolvedBg = containerColor ?: visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val resolvedBorder = visual.resolvedCardBorder(accentColor)
  val resolvedContent =
    when {
      visual.highContrast -> visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
      containerColor != null -> MaterialTheme.colorScheme.onSurface
      else -> visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
    }

  val topRim =
    if (visual.isDarkTheme) Color.White.copy(alpha = if (is3d && !visual.highContrast) 0.28f else 0.08f)
    else Color.White.copy(alpha = if (is3d && !visual.highContrast) 0.72f else 0.20f)
  val bottomBevel = visual.resolvedBottomLipColor()
  val pressOffsetY = if (isPressed && is3d && visual.effectiveDurationScale > 0f) 2.5f else 0f

  Surface(
    shape = cornerShape,
    color = resolvedBg,
    contentColor = resolvedContent,
    tonalElevation = if (visual.batterySaver || visual.highContrast || !is3d) 0.dp else 4.dp,
    shadowElevation = if (visual.batterySaver || visual.highContrast || !is3d) 0.dp else 10.dp,
    border = BorderStroke(if (visual.highContrast) visual.resolvedCardBorderWidth else if (is3d) 1.3.dp else 1.dp, resolvedBorder),
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
          translationY = pressOffsetY.dp.toPx()
        }
        .clip(cornerShape)
        .shimmerSheen(is3d && !visual.highContrast && visual.animationLevel == AnimationLevel.FULL && !visual.batterySaver)
        .then(
          if (onClick != null) {
            Modifier.clickable(
              interactionSource = interactionSource,
              indication = androidx.compose.material3.ripple(),
            ) {
              if (enableHaptics && visual.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              }
              onClick()
            }
          } else Modifier,
        ),
  ) {
    CompositionLocalProvider(LocalContentColor provides resolvedContent) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .then(
              if (!is3d) Modifier
              else
                Modifier.drawBehind {
                  // Bright upper 3D rim + deep bottom 3D bevel lip
                  drawLine(
                    color = topRim,
                    start = Offset(14.dp.toPx(), 1.5.dp.toPx()),
                    end = Offset(size.width - 14.dp.toPx(), 1.5.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                  )
                  drawLine(
                    color = bottomBevel,
                    start = Offset(10.dp.toPx(), size.height - 2.dp.toPx()),
                    end = Offset(size.width - 10.dp.toPx(), size.height - 2.dp.toPx()),
                    strokeWidth = 4.5.dp.toPx(),
                  )
                },
            )
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
      )
    }
  }
}

/**
 * Crown Header inspired by Persian architectural finials & royal headers.
 */
@Composable
fun SectionCrownHeader(
  title: String,
  subtitle: String? = null,
  icon: ImageVector = Icons.Rounded.AutoAwesome,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  badgeText: String? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (!badgeText.isNullOrBlank()) {
      Surface(
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
      ) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
fun BouncyActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  containerColor: Color = MaterialTheme.colorScheme.primary,
  contentColor: Color = MaterialTheme.colorScheme.onPrimary,
  enabled: Boolean = true,
  onSoundTrigger: (() -> Unit)? = null,
) {
  val visual = LocalAppVisualConfig.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && visual.effectiveDurationScale > 0f) 0.94f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "bouncy_btn_scale",
    )

  Button(
    onClick = {
      if (visual.hapticsEnabled) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
      onSoundTrigger?.invoke()
      onClick()
    },
    enabled = enabled,
    interactionSource = interactionSource,
    shape = RoundedCornerShape((visual.cornerRadius - 4.dp).coerceAtLeast(10.dp)),
    colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
    modifier =
      modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
      },
  ) {
    if (icon != null) {
      Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
  }
}
