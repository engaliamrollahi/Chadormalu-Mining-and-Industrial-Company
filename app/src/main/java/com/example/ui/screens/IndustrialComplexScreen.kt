package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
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
      // Breadcrumb & Heading
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی"))

      Text(
        text = "واحدهای مجتمع صنعتی چادرملو",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text =
          "مجتمع صنعتی در اردکان یزد با تمرکز بر تولید برق، فولادسازی و فرآوری پیشرفته گندله و آهن اسفنجی فعالیت می‌کند.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      // Option 1: نیروگاه (Power Plants: Solar & Combined Cycle)
      IndustrialUnitCard(
        title = "نیروگاه",
        subtitle = "بخش تولید انرژی شامل نیروگاه خورشیدی و نیروگاه سیکل ترکیبی (با مشارکت گروه مپنا)",
        badge = "۲ گزینه نیروگاهی",
        imageRes = R.drawable.img_combined_cycle_plant,
        icon = Icons.Rounded.Bolt,
        accentColor = MapnaCyan,
        metaItems = listOf("نیروگاه خورشیدی", "نیروگاه سیکل ترکیبی"),
        testTag = "industrial_power_plant_option",
        onClick = onPowerPlantClick,
      )

      // Option 2: فولاد سازی (Steelmaking)
      IndustrialUnitCard(
        title = "فولاد سازی",
        subtitle = "کارخانه ذوب و ریخته‌گری مداوم شمش فولادی با کوره قوس الکتریکی و ظرفیت ۱.۳ میلیون تن",
        badge = "ذوب و ریخته‌گری",
        imageRes = R.drawable.img_steel_plant,
        icon = Icons.Rounded.LocalFireDepartment,
        accentColor = ChadormaluAmber,
        metaItems = listOf("کوره قوس EAF", "ریخته‌گری مداوم ۵ شاخه"),
        testTag = "industrial_steelmaking_option",
        onClick = onSteelmakingClick,
      )

      // Option 3: گندله‌سازی و احیا مستقیم
      IndustrialUnitCard(
        title = "گندله‌سازی و احیا مستقیم",
        subtitle = "تبدیل کنسانتره سنگ‌آهن به گندله پخته و تولید آهن اسفنجی با خلوص بالا",
        badge = "زنجیره میانی فولاد",
        imageRes = R.drawable.img_mining_complex,
        icon = Icons.Rounded.Grain,
        accentColor = IronTerracotta,
        metaItems = listOf("گندله ۳.۴ میلیون تن", "احیا مستقیم ۱.۵۵ میلیون تن"),
        testTag = "industrial_pelletizing_option",
        onClick = onPelletizingClick,
      )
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
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Thumbnail Image with accent icon overlay
      Box(
        modifier = Modifier.size(width = 104.dp, height = 112.dp).clip(RoundedCornerShape(16.dp)),
      ) {
        Image(
          painter = painterResource(id = imageRes),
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
          shape = RoundedCornerShape(10.dp),
          color = accentColor,
          modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.padding(6.dp).size(18.dp),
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
