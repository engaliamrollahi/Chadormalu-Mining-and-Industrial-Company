package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import com.example.R
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan

@Composable
fun IndustrialComplexScreen(
  onPowerPlantClick: () -> Unit,
  onSteelmakingClick: () -> Unit,
  onPelletizingClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val industrialTiles =
    remember {
      listOf(
        UnitSubSectionTileModel(
          key = "power_plant",
          title = "نیروگاه",
          subtitle = "خورشیدی امید (۱۰ مگاوات) • سیکل ترکیبی سرو (۴۹۲ مگاوات)",
          summary = "ورود به دو زیرمجموعه نیروگاه خورشیدی و نیروگاه سیکل ترکیبی سرو چادرملو",
          badgeText = "۲ نیروگاه",
          imageRes = R.drawable.img_combined_cycle_plant,
          icon = Icons.Rounded.Bolt,
          accentColor = MapnaCyan,
          testTag = "industrial_power_plant_option",
        ),
        UnitSubSectionTileModel(
          key = "steelmaking",
          title = "فولاد سازی",
          subtitle = "کوره قوس EAF • کوره پاتیلی LF • ریخته‌گری CCM",
          summary = "تولید سالانه ۱ میلیون تن شمش فولادی بیلت و بلوم از آهن اسفنجی",
          badgeText = "۱ میلیون تن",
          imageRes = R.drawable.img_steel_plant,
          icon = Icons.Rounded.LocalFireDepartment,
          accentColor = ChadormaluAmber,
          testTag = "industrial_steelmaking_option",
        ),
        UnitSubSectionTileModel(
          key = "pelletizing",
          title = "گندله‌سازی و احیا مستقیم",
          subtitle = "گندله ۳.۴ میلیون تن • آهن اسفنجی مگامدول ۱.۵۵ میلیون تن",
          summary = "دیسک‌های گندله‌ساز، کوره پخت ۱۳۰۰°C، رآکتور MIDREX و ریفرمر کاتالیستی",
          badgeText = "زنجیره میانی",
          imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
          icon = Icons.Rounded.Grain,
          accentColor = IronTerracotta,
          testTag = "industrial_pelletizing_option",
        ),
      )
    }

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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی"))

      StaggeredEntrance(index = 0) {
        UnitSubSectionTilesGrid(
          unitTitle = "مجتمع صنعتی اردکان",
          tiles = industrialTiles,
          headerTitle = "واحدهای مجتمع صنعتی اردکان",
          headerSubtitle = "کیلومتر ۲۵ جاده اردکان - نائین • بخش مورد نظر را انتخاب کنید",
          onSelectTile = { tile ->
            when (tile.key) {
              "power_plant" -> onPowerPlantClick()
              "steelmaking" -> onSteelmakingClick()
              "pelletizing" -> onPelletizingClick()
            }
          },
        )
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
