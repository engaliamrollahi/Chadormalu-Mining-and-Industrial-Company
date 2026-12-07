package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.springPressScale
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.MapnaDeepBlue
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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی", "نیروگاه"))

      StaggeredEntrance(index = 0) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "انتخاب نیروگاه",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "برای ورود به بخش‌های معرفی، تجهیزات و نکات بهره‌برداری یکی را انتخاب کنید",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Elevated3DBevelCard(
        accentColor = MapnaCyan,
        contentPadding = PaddingValues(14.dp),
        onClick = onPowerShowcaseClick,
        modifier = Modifier.testTag("power_hub_showcase_banner"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = SolarSunGold, modifier = Modifier.size(28.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("معرفی و نمودارهای تولید انرژی (۶۲۲ مگاوات)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("کارت‌های اطلاعاتی ۴ خورشیدی (۱۳۰ MW) + سیکل ترکیبی سرو (۴۹۲ MW) و نمودارها", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MapnaCyan)
        }
      }

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            PowerOptionCard(
              title = "نیروگاه‌های خورشیدی (۴ سایت)",
              subtitle =
                "سبد ۱۳۰ مگاواتی شامل امید ۱۰MW ترکردار، پرتو/امید۲ ۱۰MW ثابت، فروزان بهاباد ۱۰MW و طرح ۱۰۰MW خضرآباد اشکذر",
              badge = "۴ نیروگاه • ۱۳۰ MW",
              specs = listOf("امید ۱۰MW ترکر", "پرتو و بهاباد ۱۰MW", "خضرآباد ۱۰۰MW"),
              imageRes = R.drawable.img_solar_power_plant,
              icon = Icons.Rounded.WbSunny,
              accentColor = SolarSunGold,
              buttonColor = Color(0xFFD97706),
              testTag = "solar_power_plant_card",
              onClick = onSolarClick,
              modifier = Modifier.weight(1f),
            )
            PowerOptionCard(
              title = "نیروگاه سیکل ترکیبی",
              subtitle =
                "نیروگاه سیکل ترکیبی سرو چادرملو با ظرفیت نامی ۴۹۲ مگاوات؛ ۲ توربین گاز ۱۶۶ مگاواتی، ۲ بویلر HRSG و ۱ توربین بخار ۱۶۰ مگاواتی با خنک‌کن ACC",
              badge = "۴۹۲ مگاوات (ISO)",
              specs = listOf("۴۹۲ مگاوات (ISO)", "۲×۱۶۶ + ۱۶۰ MW", "سیستم خنک‌کن ACC"),
              imageRes = R.drawable.img_combined_cycle_plant,
              icon = Icons.Rounded.ElectricBolt,
              accentColor = MapnaCyan,
              buttonColor = MapnaDeepBlue,
              testTag = "combined_cycle_power_plant_card",
              onClick = onCombinedCycleClick,
              modifier = Modifier.weight(1f),
            )
          }
        } else {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            PowerOptionCard(
              title = "نیروگاه‌های خورشیدی (۴ سایت)",
              subtitle =
                "سبد ۱۳۰ مگاواتی شامل امید ۱۰MW ترکردار، پرتو/امید۲ ۱۰MW ثابت، فروزان بهاباد ۱۰MW و طرح ۱۰۰MW خضرآباد اشکذر",
              badge = "۴ نیروگاه • ۱۳۰ MW",
              specs = listOf("امید ۱۰MW ترکر", "پرتو و بهاباد ۱۰MW", "خضرآباد ۱۰۰MW"),
              imageRes = R.drawable.img_solar_power_plant,
              icon = Icons.Rounded.WbSunny,
              accentColor = SolarSunGold,
              buttonColor = Color(0xFFD97706),
              testTag = "solar_power_plant_card",
              onClick = onSolarClick,
              modifier = Modifier.fillMaxWidth(),
            )
            PowerOptionCard(
              title = "نیروگاه سیکل ترکیبی",
              subtitle =
                "نیروگاه سیکل ترکیبی سرو چادرملو با ظرفیت نامی ۴۹۲ مگاوات؛ ۲ توربین گاز ۱۶۶ مگاواتی، ۲ بویلر HRSG و ۱ توربین بخار ۱۶۰ مگاواتی با خنک‌کن ACC",
              badge = "۴۹۲ مگاوات (ISO)",
              specs = listOf("۴۹۲ مگاوات (ISO)", "۲×۱۶۶ + ۱۶۰ MW", "سیستم خنک‌کن ACC"),
              imageRes = R.drawable.img_combined_cycle_plant,
              icon = Icons.Rounded.ElectricBolt,
              accentColor = MapnaCyan,
              buttonColor = MapnaDeepBlue,
              testTag = "combined_cycle_power_plant_card",
              onClick = onCombinedCycleClick,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PowerOptionCard(
  title: String,
  subtitle: String,
  badge: String,
  specs: List<String>,
  @DrawableRes imageRes: Int,
  icon: ImageVector,
  accentColor: Color,
  buttonColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier.springPressScale(interactionSource).testTag(testTag),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(modifier = Modifier.fillMaxWidth().height(165.dp)) {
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
                  listOf(Color.Black.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.72f)),
                ),
              ),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = accentColor,
          modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          specs.forEach { spec ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.weight(1f),
            ) {
              Text(
                text = spec,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
              )
            }
          }
        }

        Button(
          onClick = onClick,
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = Color.White),
        ) {
          Text(
            text = "مشاهده مشخصات فنی",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
