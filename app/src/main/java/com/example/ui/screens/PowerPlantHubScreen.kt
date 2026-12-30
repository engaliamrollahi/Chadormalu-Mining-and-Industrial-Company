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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.CompactSquareSectionCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

@Composable
fun PowerPlantHubScreen(
  onSolarClick: () -> Unit,
  onCombinedCycleClick: () -> Unit,
  onPowerShowcaseClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 16.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی", "نیروگاه"))

      StaggeredEntrance(index = 0) {
        SectionCrownHeader(
          title = "بخش نیروگاهی چادرملو",
          subtitle = "برای ورود به هر نیروگاه یا نمودارهای تولید، کاشی مربوطه را لمس کنید",
          icon = Icons.Rounded.Bolt,
          accentColor = IndustrialCyan,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          StaggeredEntrance(index = 1, modifier = Modifier.weight(1f)) {
            CompactSquareSectionCard(
              title = "نیروگاه‌های خورشیدی",
              icon = Icons.Rounded.WbSunny,
              accentColor = SolarSunGold,
              testTag = "solar_power_plant_card",
              onClick = onSolarClick,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          StaggeredEntrance(index = 2, modifier = Modifier.weight(1f)) {
            CompactSquareSectionCard(
              title = "نیروگاه سیکل ترکیبی",
              icon = Icons.Rounded.ElectricBolt,
              accentColor = IndustrialCyan,
              testTag = "combined_cycle_power_plant_card",
              onClick = onCombinedCycleClick,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          StaggeredEntrance(index = 3, modifier = Modifier.weight(1f)) {
            CompactSquareSectionCard(
              title = "نمودارهای تولید انرژی",
              icon = Icons.Rounded.ShowChart,
              accentColor = SolarSunGold,
              testTag = "power_hub_showcase_banner",
              onClick = onPowerShowcaseClick,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}
