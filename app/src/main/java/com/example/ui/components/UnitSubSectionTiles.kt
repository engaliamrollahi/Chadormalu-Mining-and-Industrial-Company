package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnimationLevel
import com.example.data.CardFrameStyle
import com.example.data.GraphicsQuality
import com.example.ui.screens.DrawableBannerImage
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
  headerSubtitle: String = "برای مشاهده جزئیات هر زیرمجموعه، کاشی مربوطه را لمس کنید",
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

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val isWide = maxWidth >= 600.dp
      if (isWide) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          tiles.chunked(2).forEach { rowTiles ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              rowTiles.forEach { tile ->
                UnitSubSectionPhotoCard(
                  tile = tile,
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
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          tiles.forEach { tile ->
            UnitSubSectionPhotoCard(
              tile = tile,
              onClick = { onSelectTile(tile) },
              modifier = Modifier.fillMaxWidth(),
            )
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
  val visual = LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  val container = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(tile.accentColor)
  val subtextColor = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val actionColor =
    if (visual.frameStyle == CardFrameStyle.QUIZ_BLUE || visual.frameStyle == CardFrameStyle.NAVY_GOLD) {
      Color(0xFFFBBF24)
    } else {
      tile.accentColor
    }

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier
        .springPressScale(interactionSource)
        .shimmerSheen(is3d && visual.animationLevel == AnimationLevel.FULL && !visual.batterySaver)
        .testTag(tile.testTag),
    shape = RoundedCornerShape(visual.cornerRadius),
    colors = CardDefaults.cardColors(containerColor = container),
    elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) 7.dp else 2.dp),
    border = BorderStroke(if (is3d) 1.3.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .then(
            if (!is3d) Modifier
            else
              Modifier.drawBehind {
                drawLine(
                  color = visual.resolvedBottomLipColor(),
                  start = Offset(10.dp.toPx(), size.height - 2.dp.toPx()),
                  end = Offset(size.width - 10.dp.toPx(), size.height - 2.dp.toPx()),
                  strokeWidth = 4.dp.toPx(),
                )
              },
          ),
    ) {
      Box(
        modifier = Modifier.fillMaxWidth().height(132.dp),
      ) {
        DrawableBannerImage(
          imageRes = tile.imageRes,
          contentDescription = tile.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.Black.copy(alpha = 0.10f),
                      Color.Black.copy(alpha = 0.78f),
                    ),
                ),
              ),
        )

        Surface(
          shape = RoundedCornerShape(50),
          color = tile.accentColor.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = tile.icon,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = tile.badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = tile.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = tile.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = tile.summary,
          style = MaterialTheme.typography.bodyMedium,
          color = subtextColor,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        HorizontalDivider(color = borderColor.copy(alpha = 0.35f))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "ورود به بخش ${tile.title}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = actionColor,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = actionColor,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
