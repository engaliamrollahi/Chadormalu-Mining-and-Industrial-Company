package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.HomeExplorerNode
import com.example.ui.components.springPressScale
import com.example.ui.theme.adaptiveColor

/**
 * Balanced photo grid filling 100% of available height inside HomeScreen without scrolling
 * (1 col stacked when 2 children, 2 cols balanced when 3+ children).
 */
@Composable
internal fun HomeChildrenPhotoGrid(
  children: List<HomeExplorerNode>,
  gap: Dp,
  onSelectChild: (HomeExplorerNode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val columns = if (children.size <= 2) 1 else 2
  val rows = remember(children, columns) { children.chunked(columns) }

  Column(
    modifier = modifier.testTag("home_children_grid"),
    verticalArrangement = Arrangement.spacedBy(gap),
  ) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.spacedBy(gap),
      ) {
        rowItems.forEach { child ->
          ExplorerPhotoCard(
            node = child,
            isHeroSize = columns == 1,
            onClick = { onSelectChild(child) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
        if (rowItems.size < columns) {
          Spacer(modifier = Modifier.weight((columns - rowItems.size).toFloat()))
        }
      }
    }
  }
}

@Composable
private fun ExplorerPhotoCard(
  node: HomeExplorerNode,
  isHeroSize: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = Color(node.accentHex)
  val interaction = remember { MutableInteractionSource() }

  Card(
    onClick = onClick,
    interactionSource = interaction,
    shape = RoundedCornerShape(18.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    border = BorderStroke(1.1.dp, accent.copy(alpha = 0.50f)),
    modifier =
      modifier
        .springPressScale(interaction)
        .testTag("home_node_${node.id}"),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      DrawableBannerImage(
        imageRes = node.heroImageRes,
        contentDescription = node.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize().background(
            Brush.verticalGradient(
              listOf(
                Color.Black.copy(alpha = 0.10f),
                Color.Black.copy(alpha = 0.30f),
                Color.Black.copy(alpha = 0.88f),
              ),
            ),
          ),
      )

      Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.90f),
        modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          if (!node.isLeaf) {
            Icon(Icons.Rounded.Layers, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
          }
          Text(
            text = node.badge,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }
      }

      Column(
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(if (isHeroSize) 14.dp else 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = node.title,
          style = if (isHeroSize) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = node.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.22f),
            modifier = Modifier.size(if (isHeroSize) 30.dp else 22.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "مشاهده",
                tint = Color.White,
                modifier = Modifier.size(if (isHeroSize) 16.dp else 13.dp),
              )
            }
          }
        }
      }
    }
  }
}

/**
 * In-place leaf detail panel showing public photo gallery + verified specs grid right on Home.
 */
@Composable
internal fun HomeNodeDetailView(
  node: HomeExplorerNode,
  onOpenFullPage: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val accent = Color(node.accentHex)
  val gallery = node.galleryRes.ifEmpty { listOf(node.heroImageRes) }
  var selectedPhotoIdx by remember(node.id) { mutableIntStateOf(0) }
  val activePhoto = gallery.getOrElse(selectedPhotoIdx) { node.heroImageRes }
  val cardBg = adaptiveColor(Color(0xFF0E2138), Color.White)
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val mutedInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF475569))

  Column(
    modifier = modifier.testTag("home_node_detail_${node.id}"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // 1. Hero Public Photo (updates immediately when user taps any thumbnail)
    Card(
      shape = RoundedCornerShape(20.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
      border = BorderStroke(1.2.dp, accent.copy(alpha = 0.50f)),
      modifier = Modifier.fillMaxWidth().weight(1.05f),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        DrawableBannerImage(
          imageRes = activePhoto,
          contentDescription = node.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize().background(
              Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.82f))),
            ),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = accent.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
        ) {
          Text(
            text = node.badge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Column(
          modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(node.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Text(node.location, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.90f))
          }
        }
      }
    }

    // 2. Public Photo Thumbnail Strip (if multiple images available)
    if (gallery.size > 1) {
      Row(
        modifier = Modifier.fillMaxWidth().height(54.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        gallery.take(5).forEachIndexed { idx, resId ->
          val isSelected = idx == selectedPhotoIdx
          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .border(
                  width = if (isSelected) 2.2.dp else 1.dp,
                  color = if (isSelected) accent else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable { selectedPhotoIdx = idx }
                .testTag("home_detail_thumb_$idx"),
          ) {
            DrawableBannerImage(
              imageRes = resId,
              contentDescription = "تصویر ${idx + 1}",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }

    // 3. Public Specs & Summary Card (compact 2-column grid filling bottom area cleanly)
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = cardBg,
      border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth().weight(1f),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = node.summary,
            style = MaterialTheme.typography.bodySmall,
            color = mutedInk,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
          val specRows = remember(node.specs) { node.specs.chunked(2) }
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            specRows.forEach { pairRow ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                pairRow.forEach { spec ->
                  Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = adaptiveColor(Color.White.copy(alpha = 0.06f), Color(0xFFF1F5F9)),
                    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f),
                  ) {
                    Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)) {
                      Text(spec.label, style = MaterialTheme.typography.labelSmall, color = mutedInk, maxLines = 1)
                      Text(spec.value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = titleInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                  }
                }
                if (pairRow.size == 1) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }

        if (onOpenFullPage != null) {
          Button(
            onClick = onOpenFullPage,
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("home_detail_open_full_btn"),
          ) {
            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("مشاهده صفحه کامل و مهندسی", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
