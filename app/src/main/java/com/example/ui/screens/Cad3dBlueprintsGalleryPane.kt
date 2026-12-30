package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Cad3dBlueprint
import com.example.model.Cad3dBlueprintsRepository
import com.example.model.Cad3dPlantCategory
import com.example.ui.components.Cad3dBlueprintViewer
import com.example.ui.components.SubSectionBackBar
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

private enum class Cad3dFilter(val label: String, val testTag: String) {
  ALL("همه (۱۲)", "cad3d_filter_all"),
  CCPP("سیکل ترکیبی (۸)", "cad3d_filter_ccpp"),
  SOLAR("خورشیدی (۴)", "cad3d_filter_solar"),
}

@Composable
fun Cad3dBlueprintsGalleryPane(
  modifier: Modifier = Modifier,
) {
  var selectedBlueprintId by rememberSaveable { mutableStateOf<String?>(null) }
  var activeFilterName by rememberSaveable { mutableStateOf(Cad3dFilter.ALL.name) }
  val activeFilter =
    Cad3dFilter.entries.firstOrNull { it.name == activeFilterName } ?: Cad3dFilter.ALL

  val selectedBlueprint =
    remember(selectedBlueprintId) {
      selectedBlueprintId?.let { Cad3dBlueprintsRepository.findById(it) }
    }

  val filteredBlueprints =
    remember(activeFilter) {
      when (activeFilter) {
        Cad3dFilter.ALL -> Cad3dBlueprintsRepository.allBlueprints
        Cad3dFilter.CCPP -> Cad3dBlueprintsRepository.ccppBlueprints
        Cad3dFilter.SOLAR -> Cad3dBlueprintsRepository.solarBlueprints
      }
    }

  BackHandler(enabled = selectedBlueprint != null) {
    selectedBlueprintId = null
  }

  AnimatedContent(
    targetState = selectedBlueprint,
    transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
    label = "cad3d_gallery_transition",
    modifier = modifier.fillMaxSize().testTag("cad3d_gallery_pane"),
  ) { current ->
    if (current != null) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SubSectionBackBar(
          title = current.titleFa,
          backLabel = "بازگشت به فهرست نقشه‌های سه‌بعدی",
          onBackClick = { selectedBlueprintId = null },
          testTag = "cad3d_back_to_gallery",
        )
        Cad3dBlueprintViewer(blueprint = current)
        Spacer(modifier = Modifier.height(12.dp))
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Intro Header Card
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = IndustrialCyan.copy(alpha = 0.14f),
              modifier = Modifier.size(48.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  Icons.Rounded.ViewInAr,
                  contentDescription = null,
                  tint = IndustrialCyan,
                  modifier = Modifier.size(26.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "نقشه‌های سه‌بعدی ایزومتریک (CAD 3D)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  "۱۲ نقشه فنی سه‌بعدی با سبک خطی مهندسی (مشابه نقشه لوب‌اویل پیوست) برای تمام بخش‌های نیروگاه سیکل ترکیبی سرو و خورشیدی چادرملو همراه با شماره‌گذاری تعاملی و کدهای KKS.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Plant Category Filter Chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Cad3dFilter.entries.forEach { filter ->
            val selected = activeFilter == filter
            val chipColor =
              when (filter) {
                Cad3dFilter.ALL -> MaterialTheme.colorScheme.primary
                Cad3dFilter.CCPP -> IndustrialCyan
                Cad3dFilter.SOLAR -> SolarSunGold
              }
            val chipIcon =
              when (filter) {
                Cad3dFilter.ALL -> Icons.Rounded.AutoAwesome
                Cad3dFilter.CCPP -> Icons.Rounded.Bolt
                Cad3dFilter.SOLAR -> Icons.Rounded.WbSunny
              }
            FilterChip(
              selected = selected,
              onClick = { activeFilterName = filter.name },
              leadingIcon = {
                Icon(chipIcon, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = chipColor.copy(alpha = 0.2f),
                  selectedLabelColor = chipColor,
                  selectedLeadingIconColor = chipColor,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag(filter.testTag),
            )
          }
        }

        // 2-Column Blueprint Cards Grid
        val rows = remember(filteredBlueprints) { filteredBlueprints.chunked(2) }
        rows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            rowItems.forEach { bp ->
              Cad3dBlueprintCard(
                blueprint = bp,
                onClick = { selectedBlueprintId = bp.id },
                modifier = Modifier.weight(1f),
              )
            }
            if (rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun Cad3dBlueprintCard(
  blueprint: Cad3dBlueprint,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = blueprint.category.accentColor

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    tonalElevation = 1.dp,
    modifier = modifier.minimumInteractiveComponentSize().testTag("cad3d_card_${blueprint.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Crisp white drafting preview thumbnail
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(4.dp),
      ) {
        Image(
          painter = painterResource(id = blueprint.imageRes),
          contentDescription = blueprint.titleFa,
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize(),
        )
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = accent.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
        ) {
          Text(
            text = "${blueprint.callouts.size} جزء",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = blueprint.kksGroup,
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = blueprint.titleFa,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
