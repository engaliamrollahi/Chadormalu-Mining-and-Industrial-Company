package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.TrainingTreeNode
import com.example.model.TrainingTreeRepository
import com.example.model.TreeEquipmentDetail
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid

@Composable
internal fun TrainingTreeBrowserPane(
  path: List<TrainingTreeNode>,
  onSelectNode: (TrainingTreeNode) -> Unit,
  onJumpToPathIndex: (Int) -> Unit,
  onGenerateBarcode: (code: String, label: String) -> Unit,
  onAskAi: (TrainingTreeNode, TreeEquipmentDetail) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  LaunchedEffect(path.size, path.lastOrNull()?.id) {
    scrollState.scrollTo(0)
  }

  val currentNode = path.lastOrNull()
  val childNodes = currentNode?.children ?: TrainingTreeRepository.roots

  Column(
    modifier =
      modifier.fillMaxSize()
        .verticalScroll(scrollState)
        .navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (path.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = { onJumpToPathIndex(-1) },
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(
            text = "چادرملو (CH)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
        path.forEachIndexed { idx, node ->
          Text("←", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          val isLast = idx == path.lastIndex
          Surface(
            onClick = { if (!isLast) onJumpToPathIndex(idx) },
            shape = RoundedCornerShape(10.dp),
            color =
              if (isLast) node.accentColor.copy(alpha = 0.2f)
              else MaterialTheme.colorScheme.surfaceVariant,
            border = if (isLast) BorderStroke(1.dp, node.accentColor) else null,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = node.codeSegment,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isLast) node.accentColor else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }

    val leafDetail = currentNode?.detail
    if (leafDetail != null) {
      TrainingEquipmentDetailPane(
        node = currentNode,
        detail = leafDetail,
        onGenerateBarcode = onGenerateBarcode,
        onAskAiAboutNode = onAskAi,
      )
    } else {
      val tileModels =
        remember(childNodes) {
          childNodes.map { node ->
            UnitSubSectionTileModel(
              key = node.id,
              title = node.title,
              subtitle = node.subtitle,
              summary = node.summary,
              badgeText = node.badgeText,
              imageRes = node.imageRes,
              icon =
                if (node.detail != null) Icons.Rounded.PrecisionManufacturing
                else Icons.Rounded.AccountTree,
              accentColor = node.accentColor,
              testTag = "tree_tile_${node.id}",
            )
          }
        }

      UnitSubSectionTilesGrid(
        unitTitle = currentNode?.title ?: "درختواره تجهیزات چادرملو",
        tiles = tileModels,
        headerTitle =
          currentNode?.title
            ?: "انتخاب شاخه اصلی (صنعت IND / معدن MIN)",
        headerSubtitle =
          currentNode?.subtitle
            ?: "مثال مسیر کامل: صنعت ← سیکل ترکیبی ← توربین ← لوب اویل ← پمپ DC (کد CH + زیمنس KKS)",
        onSelectTile = { tile ->
          childNodes.firstOrNull { it.id == tile.key }?.let(onSelectNode)
        },
      )
    }
  }
}
