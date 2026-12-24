package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimationLevel
import com.example.data.GraphicsQuality
import com.example.ui.theme.LocalAppVisualConfig

data class UnitSubSectionTileModel(
  val key: String,
  val title: String,
  val subtitle: String,
  val summary: String,
  val badgeText: String,
  @DrawableRes val imageRes: Int,
  val icon: ImageVector,
  val accentColor: Color,
  val testTag: String,
)

@Composable
fun SubSectionBackBar(
  title: String,
  backLabel: String,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "subsection_back_button",
) {
  Surface(
    onClick = onBackClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = backLabel,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = backLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun UnitSubSectionTilesGrid(
  unitTitle: String,
  tiles: List<UnitSubSectionTileModel>,
  onSelectTile: (UnitSubSectionTileModel) -> Unit,
  modifier: Modifier = Modifier,
  headerTitle: String = "بخش‌های $unitTitle",
  headerSubtitle: String = "برای ورود به هر بخش، کاشی مربوطه را لمس کنید",
  showHeader: Boolean = true,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (showHeader) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = headerTitle,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = headerSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Always render 2 compact square icon+title cards per row on all screen sizes
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      tiles.chunked(2).forEach { rowTiles ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          rowTiles.forEach { tile ->
            CompactSquareSectionCard(
              title = tile.title,
              icon = tile.icon,
              accentColor = tile.accentColor,
              testTag = tile.testTag,
              onClick = { onSelectTile(tile) },
              modifier = Modifier.weight(1f),
            )
          }
          if (rowTiles.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
fun UnitSubSectionPhotoCard(
  tile: UnitSubSectionTileModel,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  CompactSquareSectionCard(
    title = tile.title,
    icon = tile.icon,
    accentColor = tile.accentColor,
    testTag = tile.testTag,
    onClick = onClick,
    modifier = modifier,
  )
}

@Composable
fun CompactSquareSectionCard(
  title: String,
  icon: ImageVector,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  showLockBadge: Boolean = false,
) {
  val visual = LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  val container = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(accentColor)
  val titleColor = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier
        .aspectRatio(1f)
        .minimumInteractiveComponentSize()
        .springPressScale(interactionSource)
        .shimmerSheen(is3d && visual.animationLevel == AnimationLevel.FULL && !visual.batterySaver)
        .testTag(testTag),
    shape = RoundedCornerShape(visual.cornerRadius),
    colors = CardDefaults.cardColors(containerColor = container),
    elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) 5.dp else 1.5.dp),
    border = BorderStroke(if (is3d) 1.2.dp else 1.dp, borderColor),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .then(
            if (!is3d) Modifier
            else
              Modifier.drawBehind {
                drawLine(
                  color = visual.resolvedBottomLipColor(),
                  start = Offset(12.dp.toPx(), size.height - 2.dp.toPx()),
                  end = Offset(size.width - 12.dp.toPx(), size.height - 2.dp.toPx()),
                  strokeWidth = 3.5.dp.toPx(),
                )
              },
          )
          .padding(horizontal = 10.dp, vertical = 12.dp),
    ) {
      if (showLockBadge) {
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFFF59E0B).copy(alpha = 0.2f),
          border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f)),
          modifier = Modifier.align(Alignment.TopEnd).size(26.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = androidx.compose.material.icons.Icons.Rounded.Lock,
              contentDescription = "قفل برای مهمان",
              tint = Color(0xFFF59E0B),
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = accentColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
          modifier = Modifier.size(56.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = if (showLockBadge) "$title (قفل برای مهمان)" else title,
              tint = accentColor,
              modifier = Modifier.size(30.dp),
            )
          }
        }

        Spacer(modifier = Modifier.size(10.dp))

        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(lineHeight = 19.sp),
          fontWeight = FontWeight.Bold,
          color = titleColor,
          textAlign = TextAlign.Center,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

/**
 * Compact square menu tile used for Library quick tools, equipment-tree path breadcrumbs,
 * and equipment-detail section selectors — replacing clipped horizontal scroll chip rows
 * with a clean, symmetrical, tap-friendly 3D tile grid.
 */
@Composable
fun MiniSquareMenuTile(
  title: String,
  icon: ImageVector,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  selected: Boolean = false,
) {
  val visual = LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  val baseContainer = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val container =
    if (selected) accentColor.copy(alpha = 0.22f)
    else baseContainer
  val borderColor =
    if (selected) accentColor
    else visual.resolvedCardBorder(accentColor).copy(alpha = 0.55f)
  val titleColor =
    if (selected) MaterialTheme.colorScheme.onSurface
    else visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .springPressScale(interactionSource)
        .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = container),
    elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) (if (selected) 5.dp else 3.dp) else 1.dp),
    border = BorderStroke(if (selected) 1.6.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .fillMaxHeight()
          .then(
            if (!is3d) Modifier
            else
              Modifier.drawBehind {
                drawLine(
                  color = if (selected) accentColor.copy(alpha = 0.65f) else visual.resolvedBottomLipColor(),
                  start = Offset(10.dp.toPx(), size.height - 2.dp.toPx()),
                  end = Offset(size.width - 10.dp.toPx(), size.height - 2.dp.toPx()),
                  strokeWidth = 3.dp.toPx(),
                )
              },
          )
          .padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
    ) {
      Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (selected) accentColor.copy(alpha = 0.28f) else accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (selected) 0.7f else 0.35f)),
        modifier = Modifier.size(34.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accentColor,
            modifier = Modifier.size(19.dp),
          )
        }
      }

      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
          color = accentColor,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        color = titleColor,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

