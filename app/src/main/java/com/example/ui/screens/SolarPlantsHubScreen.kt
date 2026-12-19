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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.SolarPlantsPortfolioRepository
import com.example.ui.components.CompactSquareSectionCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.SolarSunGold

@Composable
fun SolarPlantsHubScreen(
  onSelectPlant: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val plants = remember { SolarPlantsPortfolioRepository.allSolarPlants }

  Box(
    modifier = modifier.fillMaxSize().testTag("solar_plants_hub_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی", "نیروگاه", "نیروگاه‌های خورشیدی"))

      SectionCrownHeader(
        title = "نیروگاه‌های خورشیدی چادرملو",
        subtitle = "برای مشاهده معرفی و موقعیت مکانی هر سایت، کاشی مربوطه را لمس کنید",
        icon = Icons.Rounded.WbSunny,
        accentColor = SolarSunGold,
      )

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        plants.chunked(2).forEachIndexed { rowIdx, rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            rowItems.forEachIndexed { colIdx, plant ->
              StaggeredEntrance(index = rowIdx * 2 + colIdx, modifier = Modifier.weight(1f)) {
                CompactSquareSectionCard(
                  title = plant.title,
                  icon = Icons.Rounded.WbSunny,
                  accentColor = plant.accentColor,
                  testTag = "solar_card_${plant.id}",
                  onClick = { onSelectPlant(plant.id) },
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
