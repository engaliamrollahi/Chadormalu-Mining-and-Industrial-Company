package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SolarPlantProfile
import com.example.model.SolarPlantsPortfolioRepository
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.openGoogleMapPin
import com.example.ui.components.springPressScale
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

@Composable
fun SolarPlantsHubScreen(
  onSelectPlant: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی", "نیروگاه", "نیروگاه‌های خورشیدی (۴ سایت)"))

      Elevated3DBevelCard(accentColor = SolarSunGold, contentPadding = PaddingValues(16.dp)) {
        SectionCrownHeader(
          title = "سبد ۴ نیروگاه خورشیدی چادرملو (۱۳۰ مگاوات)",
          subtitle = "تفکیک کامل مشخصات فنی، تجهیزات و موقعیت گوگل مپ هر چهار سایت خورشیدی",
          icon = Icons.Rounded.WbSunny,
          accentColor = SolarSunGold,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          SolarSummaryPill("مجموع سبد", "۱۳۰ MW", "۴ نیروگاه", SolarSunGold, Modifier.weight(1f))
          SolarSummaryPill("اردکان (۲ سایت)", "۲۰ MW", "امید + پرتو", MapnaCyan, Modifier.weight(1f))
          SolarSummaryPill("بهاباد + اشکذر", "۱۱۰ MW", "۱۰ + ۱۰۰ MW", EmeraldEco, Modifier.weight(1f))
        }
      }

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 680.dp
        if (isWide) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            plants.chunked(2).forEachIndexed { rowIdx, rowItems ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                rowItems.forEachIndexed { colIdx, plant ->
                  StaggeredEntrance(index = rowIdx * 2 + colIdx, modifier = Modifier.weight(1f)) {
                    SolarPlantPortfolioCard(
                      plant = plant,
                      onOpenDetail = { onSelectPlant(plant.id) },
                      onOpenMap = { openGoogleMapPin(context, plant.mapPin) },
                    )
                  }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
              }
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            plants.forEachIndexed { idx, plant ->
              StaggeredEntrance(index = idx) {
                SolarPlantPortfolioCard(
                  plant = plant,
                  onOpenDetail = { onSelectPlant(plant.id) },
                  onOpenMap = { openGoogleMapPin(context, plant.mapPin) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SolarSummaryPill(
  label: String,
  value: String,
  sub: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = color.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
      Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
  }
}

@Composable
private fun SolarPlantPortfolioCard(
  plant: SolarPlantProfile,
  onOpenDetail: () -> Unit,
  onOpenMap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Card(
    onClick = onOpenDetail,
    interactionSource = interactionSource,
    modifier = modifier.fillMaxWidth().springPressScale(interactionSource).testTag("solar_card_${plant.id}"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    border = BorderStroke(1.dp, plant.accentColor.copy(alpha = 0.42f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(modifier = Modifier.fillMaxWidth().height(166.dp)) {
        DrawableBannerImage(
          imageRes = plant.imageRes,
          contentDescription = plant.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.84f)))),
        )

        Row(
          modifier = Modifier.fillMaxWidth().align(Alignment.TopStart).padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(shape = RoundedCornerShape(50), color = plant.accentColor) {
            Text(
              text = plant.technologyBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.58f)) {
            Text(
              text = plant.statusBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = plant.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = plant.accentColor, modifier = Modifier.size(14.dp))
            Text(
              text = "${plant.locationSummary} • ${plant.areaHectares}",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.92f),
            )
          }
        }
      }

      Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = plant.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          plant.quickSpecs.forEach { spec ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(spec.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text(spec.value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = plant.accentColor)
                if (spec.unit.isNotBlank()) {
                  Text(spec.unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
              }
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onOpenDetail,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = plant.accentColor, contentColor = Color.White),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("solar_open_${plant.id}"),
          ) {
            Text("ورود به بخش", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }

          OutlinedButton(
            onClick = onOpenMap,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.5f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("solar_map_${plant.id}"),
          ) {
            Icon(Icons.Rounded.Map, contentDescription = "موقعیت گوگل مپ", tint = EmeraldEco, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("گوگل مپ", color = EmeraldEco, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
