package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.TrainingTreeNode
import com.example.model.TrainingTreeRepository
import com.example.model.TreeEquipmentDetail
import com.example.ui.components.MiniSquareMenuTile
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid

private data class TreeBreadcrumbTileItem(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val accentColor: Color,
  val jumpIndex: Int,
  val isSelected: Boolean,
  val testTag: String,
)

@Composable
internal fun TrainingTreeBrowserPane(
  path: List<TrainingTreeNode>,
  onSelectNode: (TrainingTreeNode) -> Unit,
  onJumpToPathIndex: (Int) -> Unit,
  onGenerateBarcode: (code: String, label: String) -> Unit,
  onAskAi: (TrainingTreeNode, TreeEquipmentDetail) -> Unit,
  modifier: Modifier = Modifier,
  topHeader: (@Composable () -> Unit)? = null,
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
    topHeader?.invoke()

    if (path.isNotEmpty()) {
      val rootAccent = MaterialTheme.colorScheme.primary
      val breadcrumbItems =
        buildList {
          add(
            TreeBreadcrumbTileItem(
              title = "چادرملو (CH)",
              subtitle = "ریشه",
              icon = Icons.Rounded.Home,
              accentColor = rootAccent,
              jumpIndex = -1,
              isSelected = false,
              testTag = "tree_breadcrumb_root",
            ),
          )
          path.forEachIndexed { idx, node ->
            val isLast = idx == path.lastIndex
            add(
              TreeBreadcrumbTileItem(
                title = node.codeSegment,
                subtitle = "سطح ${idx + 1}",
                icon =
                  if (node.detail != null) Icons.Rounded.PrecisionManufacturing
                  else Icons.Rounded.Layers,
                accentColor = node.accentColor,
                jumpIndex = idx,
                isSelected = isLast,
                testTag = "tree_breadcrumb_${node.id}",
              ),
            )
          }
        }

      Column(
        modifier = Modifier.fillMaxWidth().testTag("tree_breadcrumb_square_grid"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        breadcrumbItems.chunked(3).forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowItems.forEach { item ->
              MiniSquareMenuTile(
                title = item.title,
                subtitle = item.subtitle,
                icon = item.icon,
                accentColor = item.accentColor,
                selected = item.isSelected,
                testTag = item.testTag,
                onClick = { if (!item.isSelected) onJumpToPathIndex(item.jumpIndex) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
              )
            }
            repeat(3 - rowItems.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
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
