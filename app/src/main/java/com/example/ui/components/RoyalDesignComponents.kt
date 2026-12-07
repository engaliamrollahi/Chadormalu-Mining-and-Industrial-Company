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
import com.example.data.GraphicsQuality
import com.example.ui.theme.LocalAppVisualConfig
import com.example.ui.theme.RoyalWood

/**
 * Geometric turquoise-tile & warm royal-wood subtle backdrop.
 * Automatically skipped in Battery Saver or Low Graphics mode.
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

  val drawBackdrop = !visual.batterySaver && visual.graphicsQuality != GraphicsQuality.LOW

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(bgColor)
        .then(
          if (!drawBackdrop) Modifier
          else
            Modifier.drawWithCache {
              val tileStep = if (visual.graphicsQuality == GraphicsQuality.HIGH) 92.dp.toPx() else 136.dp.toPx()
              val lineColor = primary.copy(alpha = 0.055f)
              val accentColor = secondary.copy(alpha = 0.045f)
              val woodColor = RoyalWood.copy(alpha = 0.08f)

              val topGlow =
                Brush.radialGradient(
                  colors = listOf(primary.copy(alpha = 0.13f), Color.Transparent),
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
    content()
  }
}

/**
 * Elevated 3D Bevel Card inspired by Persian glazed turquoise tiles & inlaid royal wood.
 */
@Composable
fun Elevated3DBevelCard(
  modifier: Modifier = Modifier,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  onClick: (() -> Unit)? = null,
  enableHaptics: Boolean = true,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  val visual = LocalAppVisualConfig.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue =
        if (isPressed && visual.effectiveDurationScale > 0f) 0.975f else 1f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      label = "bevel_card_scale",
    )

  val cornerShape = RoundedCornerShape(visual.cornerRadius)
  val topRim = Color.White.copy(alpha = 0.16f)
  val bottomBevel = RoyalWood.copy(alpha = 0.42f)

  Surface(
    shape = cornerShape,
    color = containerColor,
    tonalElevation = if (visual.batterySaver) 1.dp else 4.dp,
    shadowElevation = if (visual.batterySaver) 2.dp else 8.dp,
    border = BorderStroke(1.1.dp, accentColor.copy(alpha = 0.36f)),
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(cornerShape)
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
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .drawBehind {
            // Subtle 3D top bevel highlight & bottom royal-wood shadow lip
            drawLine(
              color = topRim,
              start = Offset(16.dp.toPx(), 1.dp.toPx()),
              end = Offset(size.width - 16.dp.toPx(), 1.dp.toPx()),
              strokeWidth = 1.5.dp.toPx(),
            )
            drawLine(
              color = bottomBevel,
              start = Offset(14.dp.toPx(), size.height - 1.dp.toPx()),
              end = Offset(size.width - 14.dp.toPx(), size.height - 1.dp.toPx()),
              strokeWidth = 2.5.dp.toPx(),
            )
          }
          .padding(contentPadding),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      content = content,
    )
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
