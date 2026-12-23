package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.Cad3dBlueprint
import com.example.model.Cad3dCalloutPin
import kotlin.math.roundToInt

/**
 * Interactive 3D isometric CAD blueprint sheet with pinch-to-zoom, pan,
 * toggleable numbered pins & leader lines, fullscreen dialog, and KKS legend.
 */
@Composable
fun Cad3dBlueprintViewer(
  blueprint: Cad3dBlueprint,
  modifier: Modifier = Modifier,
) {
  var selectedPinNumber by rememberSaveable(blueprint.id) {
    mutableIntStateOf(blueprint.callouts.firstOrNull()?.number ?: 1)
  }
  var showPins by rememberSaveable(blueprint.id) { mutableStateOf(true) }
  var showLeaderLines by rememberSaveable(blueprint.id) { mutableStateOf(true) }
  var fullscreenOpen by rememberSaveable(blueprint.id) { mutableStateOf(false) }

  val selectedCallout =
    remember(blueprint, selectedPinNumber) {
      blueprint.callouts.firstOrNull { it.number == selectedPinNumber }
        ?: blueprint.callouts.firstOrNull()
    }

  val accent = blueprint.category.accentColor

  Column(
    modifier = modifier.fillMaxWidth().testTag("cad3d_viewer_${blueprint.id}"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Engineering Drawing Title Block
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
          ) {
            Text(
              text = blueprint.category.shortTitleFa,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = accent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = blueprint.kksGroup,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        Text(
          text = blueprint.titleFa,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = blueprint.subtitleFa,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "مرجع فنی: ${blueprint.sourceRef}",
          style = MaterialTheme.typography.labelSmall,
          color = accent,
        )
      }
    }

    // Viewer Controls Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FilterChip(
        selected = showPins,
        onClick = { showPins = !showPins },
        leadingIcon = {
          Icon(Icons.AutoMirrored.Rounded.Label, contentDescription = null, modifier = Modifier.size(16.dp))
        },
        label = { Text("نشانگر اجزا", style = MaterialTheme.typography.labelSmall) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent.copy(alpha = 0.18f),
            selectedLabelColor = accent,
            selectedLeadingIconColor = accent,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("cad3d_toggle_pins"),
      )
      FilterChip(
        selected = showLeaderLines,
        onClick = { showLeaderLines = !showLeaderLines },
        enabled = showPins,
        leadingIcon = {
          Icon(Icons.Rounded.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
        },
        label = { Text("خطوط راهنما", style = MaterialTheme.typography.labelSmall) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent.copy(alpha = 0.18f),
            selectedLabelColor = accent,
            selectedLeadingIconColor = accent,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("cad3d_toggle_lines"),
      )
      Spacer(modifier = Modifier.weight(1f))
      Surface(
        onClick = { fullscreenOpen = true },
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("cad3d_fullscreen_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            Icons.Rounded.Fullscreen,
            contentDescription = "نمایش تمام‌صفحه نقشه",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "بزرگ‌نمایی",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    // Crisp White Engineering Sheet Canvas
    BlueprintZoomableCanvas(
      blueprint = blueprint,
      selectedPinNumber = selectedPinNumber,
      showPins = showPins,
      showLeaderLines = showLeaderLines,
      accent = accent,
      onSelectPin = { selectedPinNumber = it },
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(blueprint.aspectRatio.coerceIn(0.72f, 1.45f)),
    )

    // Selected Component Spotlight Card
    AnimatedVisibility(visible = selectedCallout != null) {
      selectedCallout?.let { pin ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = accent.copy(alpha = 0.10f),
          border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth().testTag("cad3d_selected_callout_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.size(30.dp).clip(CircleShape).background(accent),
            ) {
              Text(
                text = pin.number.toString(),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = pin.labelFa,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = pin.kksCode,
                  style = MaterialTheme.typography.labelSmall,
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  color = accent,
                )
              }
              Text(
                text = pin.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    // Engineering Note
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          Icons.Rounded.Info,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp).padding(top = 1.dp),
        )
        Text(
          text = blueprint.engineeringNote,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    // Numbered Components Legend (matching attached blueprint callouts)
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      ) {
        Text(
          text = "راهنمای شماره‌گذاری اجزای نقشه (${blueprint.callouts.size} جزء فنی)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
        blueprint.callouts.forEachIndexed { idx, pin ->
          Cad3dLegendRow(
            pin = pin,
            isSelected = pin.number == selectedPinNumber,
            accent = accent,
            onClick = { selectedPinNumber = pin.number },
          )
          if (idx != blueprint.callouts.lastIndex) {
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
              modifier = Modifier.padding(horizontal = 14.dp),
            )
          }
        }
      }
    }
  }

  if (fullscreenOpen) {
    Cad3dFullscreenDialog(
      blueprint = blueprint,
      selectedPinNumber = selectedPinNumber,
      showPins = showPins,
      showLeaderLines = showLeaderLines,
      accent = accent,
      onTogglePins = { showPins = !showPins },
      onToggleLines = { showLeaderLines = !showLeaderLines },
      onSelectPin = { selectedPinNumber = it },
      onDismiss = { fullscreenOpen = false },
    )
  }
}

@Composable
private fun BlueprintZoomableCanvas(
  blueprint: Cad3dBlueprint,
  selectedPinNumber: Int,
  showPins: Boolean,
  showLeaderLines: Boolean,
  accent: Color,
  onSelectPin: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var scale by remember(blueprint.id) { mutableFloatStateOf(1f) }
  var offsetX by remember(blueprint.id) { mutableFloatStateOf(0f) }
  var offsetY by remember(blueprint.id) { mutableFloatStateOf(0f) }

  val density = LocalDensity.current

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Box(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color.White)
          .border(1.5.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
          .pointerInput(blueprint.id) {
            detectTransformGestures { _, pan, zoom, _ ->
              val newScale = (scale * zoom).coerceIn(1f, 3.6f)
              scale = newScale
              if (newScale > 1f) {
                val maxX = (size.width * (newScale - 1f)) / 2f
                val maxY = (size.height * (newScale - 1f)) / 2f
                offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
              } else {
                offsetX = 0f
                offsetY = 0f
              }
            }
          },
    ) {
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxSize()
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offsetX
              translationY = offsetY
            },
      ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        Image(
          painter = painterResource(id = blueprint.imageRes),
          contentDescription = "نقشه سه‌بعدی ایزومتریک ${blueprint.titleFa}",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().padding(6.dp),
        )

        // Subtle engineering border frame inside the sheet (just like CAD PDF)
        Canvas(modifier = Modifier.fillMaxSize()) {
          val pad = 4.dp.toPx()
          drawRect(
            color = Color(0xFF334155).copy(alpha = 0.4f),
            topLeft = Offset(pad, pad),
            size = androidx.compose.ui.geometry.Size(size.width - pad * 2, size.height - pad * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
          )

          if (showPins && showLeaderLines) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            blueprint.callouts.forEach { pin ->
              val target = Offset(pin.xNorm * size.width, pin.yNorm * size.height)
              val badgeEdgeX =
                if (pin.xNorm < 0.5f) (pin.xNorm - 0.08f).coerceAtLeast(0.06f) * size.width
                else (pin.xNorm + 0.08f).coerceAtMost(0.94f) * size.width
              val badgeEdgeY = (pin.yNorm - 0.055f).coerceAtLeast(0.06f) * size.height
              val isSel = pin.number == selectedPinNumber
              drawLine(
                color = if (isSel) accent else Color(0xFF0F172A),
                start = Offset(badgeEdgeX, badgeEdgeY),
                end = target,
                strokeWidth = if (isSel) 2.2.dp.toPx() else 1.dp.toPx(),
                pathEffect = if (isSel) null else dash,
              )
              drawCircle(
                color = if (isSel) accent else Color(0xFF0F172A),
                radius = if (isSel) 4.dp.toPx() else 2.5.dp.toPx(),
                center = target,
              )
            }
          }
        }

        if (showPins) {
          val pinHalfPx = with(density) { 12.dp.toPx() }
          blueprint.callouts.forEach { pin ->
            val badgeXNorm =
              if (showLeaderLines) {
                if (pin.xNorm < 0.5f) (pin.xNorm - 0.08f).coerceAtLeast(0.06f)
                else (pin.xNorm + 0.08f).coerceAtMost(0.94f)
              } else {
                pin.xNorm
              }
            val badgeYNorm =
              if (showLeaderLines) (pin.yNorm - 0.055f).coerceAtLeast(0.06f)
              else pin.yNorm
            val isSel = pin.number == selectedPinNumber

            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.offset {
                    IntOffset(
                      (badgeXNorm * widthPx - pinHalfPx).roundToInt(),
                      (badgeYNorm * heightPx - pinHalfPx).roundToInt(),
                    )
                  }
                  .minimumInteractiveComponentSize()
                  .size(if (isSel) 26.dp else 22.dp)
                  .clip(CircleShape)
                  .background(if (isSel) accent else Color(0xFF0F172A).copy(alpha = 0.88f))
                  .border(1.5.dp, Color.White, CircleShape)
                  .clickable { onSelectPin(pin.number) },
            ) {
              Text(
                text = pin.number.toString(),
                color = Color.White,
                fontSize = if (isSel) 11.sp else 10.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Quick Zoom HUD bottom-start
      Row(
        modifier =
          Modifier.align(Alignment.BottomStart)
            .padding(8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.78f)),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = {
            val next = (scale - 0.5f).coerceAtLeast(1f)
            scale = next
            if (next == 1f) {
              offsetX = 0f
              offsetY = 0f
            }
          },
        ) {
          Icon(
            Icons.Rounded.Remove,
            contentDescription = "کوچک‌نمایی",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = "${(scale * 100).roundToInt()}٪",
          color = Color.White,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
        )
        IconButton(
          onClick = { scale = (scale + 0.5f).coerceAtMost(3.6f) },
        ) {
          Icon(
            Icons.Rounded.Add,
            contentDescription = "بزرگ‌نمایی",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
        if (scale > 1.05f) {
          IconButton(
            onClick = {
              scale = 1f
              offsetX = 0f
              offsetY = 0f
            },
          ) {
            Icon(
              Icons.Rounded.Refresh,
              contentDescription = "بازنشانی بزرگ‌نمایی",
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Cad3dLegendRow(
  pin: Cad3dCalloutPin,
  isSelected: Boolean,
  accent: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .background(if (isSelected) accent.copy(alpha = 0.11f) else Color.Transparent)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(26.dp)
          .clip(CircleShape)
          .background(if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant),
    ) {
      Text(
        text = pin.number.toString(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
      )
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = pin.labelFa,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = pin.kksCode,
        style = MaterialTheme.typography.labelSmall,
        fontFamily = FontFamily.Monospace,
        color = accent,
      )
    }
  }
}

@Composable
private fun Cad3dFullscreenDialog(
  blueprint: Cad3dBlueprint,
  selectedPinNumber: Int,
  showPins: Boolean,
  showLeaderLines: Boolean,
  accent: Color,
  onTogglePins: () -> Unit,
  onToggleLines: () -> Unit,
  onSelectPin: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val selectedCallout = blueprint.callouts.firstOrNull { it.number == selectedPinNumber }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.background,
      modifier = Modifier.fillMaxSize(),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = blueprint.titleFa,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = blueprint.kksGroup,
              style = MaterialTheme.typography.labelSmall,
              fontFamily = FontFamily.Monospace,
              color = accent,
            )
          }
          IconButton(onClick = onTogglePins) {
            Icon(
              Icons.AutoMirrored.Rounded.Label,
              contentDescription = "نمایش/مخفی نشانگرها",
              tint = if (showPins) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onToggleLines, enabled = showPins) {
            Icon(
              Icons.Rounded.Timeline,
              contentDescription = "نمایش/مخفی خطوط راهنما",
              tint = if (showPins && showLeaderLines) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "بستن تمام‌صفحه")
          }
        }

        BlueprintZoomableCanvas(
          blueprint = blueprint,
          selectedPinNumber = selectedPinNumber,
          showPins = showPins,
          showLeaderLines = showLeaderLines,
          accent = accent,
          onSelectPin = onSelectPin,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )

        selectedCallout?.let { pin ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = accent.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "${pin.number}. ${pin.labelFa}  (${pin.kksCode})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = pin.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
      }
    }
  }
}
