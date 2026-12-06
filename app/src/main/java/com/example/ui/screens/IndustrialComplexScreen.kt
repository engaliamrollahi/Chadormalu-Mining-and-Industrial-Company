package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.springPressScale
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

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 16.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی"))

      StaggeredEntrance(index = 0) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "واحدهای مجتمع صنعتی اردکان",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "کیلومتر ۲۵ جاده اردکان - نائین • بخش مورد نظر را انتخاب کنید",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Option 1: نیروگاه
      StaggeredEntrance(index = 0) {
        IndustrialUnitCard(
          title = "نیروگاه",
          subtitle = "نیروگاه خورشیدی امید (۱۰ مگاوات) و سیکل ترکیبی سرو (۴۹۲ مگاوات)",
          badge = "۲ گزینه",
          imageRes = R.drawable.img_combined_cycle_plant,
          icon = Icons.Rounded.Bolt,
          accentColor = MapnaCyan,
          metaItems = listOf("خورشیدی", "سیکل ترکیبی"),
          testTag = "industrial_power_plant_option",
          onClick = onPowerPlantClick,
        )
      }

      // Option 2: فولاد سازی
      StaggeredEntrance(index = 1) {
        IndustrialUnitCard(
          title = "فولاد سازی",
          subtitle = "تولید سالانه ۱ میلیون تن شمش فولادی بیلت و بلوم از آهن اسفنجی",
          badge = "۱ میلیون تن",
          imageRes = R.drawable.img_steel_plant,
          icon = Icons.Rounded.LocalFireDepartment,
          accentColor = ChadormaluAmber,
          metaItems = listOf("کوره قوس EAF", "ریخته‌گری CCM"),
          testTag = "industrial_steelmaking_option",
          onClick = onSteelmakingClick,
        )
      }

      // Option 3: گندله‌سازی و احیا مستقیم
      StaggeredEntrance(index = 2) {
        IndustrialUnitCard(
          title = "گندله‌سازی و احیا مستقیم",
          subtitle = "تولید گندله (۳.۴ میلیون تن) و آهن اسفنجی مگامدول (۱.۵۵ میلیون تن)",
          badge = "زنجیره میانی",
          imageRes = R.drawable.img_mining_complex,
          icon = Icons.Rounded.Grain,
          accentColor = IronTerracotta,
          metaItems = listOf("گندله ۳.۴ م.ت", "آهن اسفنجی ۱.۵۵ م.ت"),
          testTag = "industrial_pelletizing_option",
          onClick = onPelletizingClick,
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

@Composable
private fun IndustrialUnitCard(
  title: String,
  subtitle: String,
  badge: String,
  @DrawableRes imageRes: Int,
  icon: ImageVector,
  accentColor: Color,
  metaItems: List<String>,
  testTag: String,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = Modifier.fillMaxWidth().springPressScale(interactionSource).testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier.size(width = 92.dp, height = 98.dp).clip(RoundedCornerShape(14.dp)),
      ) {
        DrawableBannerImage(
          imageRes = imageRes,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                ),
              ),
        )
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = accentColor,
          modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.padding(5.dp).size(16.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = accentColor.copy(alpha = 0.14f),
          ) {
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall,
              color = accentColor,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }

        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          metaItems.forEach { meta ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(26.dp),
      )
    }
  }
}
