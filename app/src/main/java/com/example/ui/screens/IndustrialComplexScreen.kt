package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.PanoramaHorizontal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.IndustrialCompaniesRepository
import com.example.ui.components.CompactSquareSectionCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan

private data class IndustrialSquareItem(
  val title: String,
  val icon: androidx.compose.ui.graphics.vector.ImageVector,
  val accentColor: androidx.compose.ui.graphics.Color,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
fun IndustrialComplexScreen(
  onPowerPlantClick: () -> Unit,
  onCompanyClick: (String) -> Unit,
  onProductionStatsClick: () -> Unit = {},
  onVirtualTourClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val companies = remember { IndustrialCompaniesRepository.allCompanies }

  val squareItems =
    remember(companies, onPowerPlantClick, onCompanyClick, onProductionStatsClick, onVirtualTourClick) {
      buildList {
        add(
          IndustrialSquareItem(
            title = "بخش نیروگاهی چادرملو",
            icon = Icons.Rounded.Bolt,
            accentColor = IndustrialCyan,
            testTag = "industrial_power_plant_option",
            onClick = onPowerPlantClick,
          ),
        )
        add(
          IndustrialSquareItem(
            title = "نمودار آمار تولید سالانه",
            icon = Icons.Rounded.Assessment,
            accentColor = EmeraldEco,
            testTag = "industrial_production_stats_option",
            onClick = onProductionStatsClick,
          ),
        )
        add(
          IndustrialSquareItem(
            title = "تور مجازی و پانوراما",
            icon = Icons.Rounded.PanoramaHorizontal,
            accentColor = ChadormaluAmber,
            testTag = "industrial_virtual_tour_option",
            onClick = onVirtualTourClick,
          ),
        )
        companies.forEach { company ->
          add(
            IndustrialSquareItem(
              title = company.title,
              icon = Icons.Rounded.Factory,
              accentColor = company.accentColor,
              testTag = "company_card_${company.id}",
              onClick = { onCompanyClick(company.id) },
            ),
          )
        }
      }
    }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 16.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی و شرکت‌های فولادی"))

      SectionCrownHeader(
        title = "نیروگاه‌ها و شرکت‌های مجتمع صنعتی",
        subtitle = "برای مشاهده معرفی و موقعیت مکانی هر بخش، کاشی مربوطه را لمس کنید",
        icon = Icons.Rounded.Business,
        accentColor = ChadormaluAmber,
      )

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        squareItems.chunked(2).forEachIndexed { rowIdx, rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            rowItems.forEachIndexed { colIdx, item ->
              StaggeredEntrance(index = rowIdx * 2 + colIdx, modifier = Modifier.weight(1f)) {
                CompactSquareSectionCard(
                  title = item.title,
                  icon = item.icon,
                  accentColor = item.accentColor,
                  testTag = item.testTag,
                  onClick = item.onClick,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
fun BreadcrumbBar(
  items: List<String>,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items.forEachIndexed { index, label ->
        val isLast = index == items.lastIndex
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
          color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!isLast) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}
