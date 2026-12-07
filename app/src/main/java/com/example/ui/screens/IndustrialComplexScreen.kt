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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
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
import com.example.R
import com.example.model.IndustrialCompaniesRepository
import com.example.model.IndustrialCompanyProfile
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.openGoogleMapPin
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

@Composable
fun IndustrialComplexScreen(
  onPowerPlantClick: () -> Unit,
  onCompanyClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  val companies = remember { IndustrialCompaniesRepository.allCompanies }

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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی و شرکت‌های فولادی"))

      // Featured Power Plants Division Card
      StaggeredEntrance(index = 0) {
        Elevated3DBevelCard(
          accentColor = MapnaCyan,
          contentPadding = PaddingValues(0.dp),
          onClick = onPowerPlantClick,
          modifier = Modifier.testTag("industrial_power_plant_option"),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(154.dp)) {
            DrawableBannerImage(
              imageRes = R.drawable.img_combined_cycle_plant,
              contentDescription = "بخش نیروگاهی چادرملو",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier
                  .fillMaxSize()
                  .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.84f)))),
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = SolarSunGold,
              modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            ) {
              Text(
                text = "۴ نیروگاه خورشیدی (۱۳۰ MW) + سیکل ترکیبی سرو (۴۹۲ MW)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1204),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MapnaCyan, modifier = Modifier.size(20.dp))
                Text(
                  text = "بخش نیروگاهی چادرملو",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
              Text(
                text = "امید ۱۰MW، پرتو ۱۰MW، بهاباد ۱۰MW، خضرآباد ۱۰۰MW + سیکل ترکیبی سرو ۴۹۲MW",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "ورود به بخش نیروگاه‌های خورشیدی و سیکل ترکیبی",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MapnaCyan,
            )
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MapnaCyan)
          }
        }
      }

      SectionCrownHeader(
        title = "شرکت‌ها و کارخانه‌های مجتمع صنعتی و فولادسازی",
        subtitle = "تفکیک شرکت‌های فعال در محور کیلومتر ۲۵ اردکان–نائین و استان یزد به همراه موقعیت گوگل مپ",
        icon = Icons.Rounded.Business,
        accentColor = ChadormaluAmber,
      )

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 680.dp
        if (isWide) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            companies.chunked(2).forEachIndexed { rowIdx, rowItems ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                rowItems.forEachIndexed { colIdx, company ->
                  StaggeredEntrance(index = rowIdx * 2 + colIdx + 1, modifier = Modifier.weight(1f)) {
                    IndustrialCompanyTileCard(
                      company = company,
                      onOpenDetail = { onCompanyClick(company.id) },
                      onOpenMap = { openGoogleMapPin(context, company.mapPin) },
                    )
                  }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
              }
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            companies.forEachIndexed { idx, company ->
              StaggeredEntrance(index = idx + 1) {
                IndustrialCompanyTileCard(
                  company = company,
                  onOpenDetail = { onCompanyClick(company.id) },
                  onOpenMap = { openGoogleMapPin(context, company.mapPin) },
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
private fun IndustrialCompanyTileCard(
  company: IndustrialCompanyProfile,
  onOpenDetail: () -> Unit,
  onOpenMap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Card(
    onClick = onOpenDetail,
    interactionSource = interactionSource,
    modifier = modifier.fillMaxWidth().springPressScale(interactionSource).testTag("company_card_${company.id}"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    border = BorderStroke(1.dp, company.accentColor.copy(alpha = 0.4f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
        DrawableBannerImage(
          imageRes = company.imageRes,
          contentDescription = company.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.84f)))),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = company.accentColor.copy(alpha = 0.94f),
          modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        ) {
          Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Factory, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(company.sectorBadge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
          }
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(company.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = company.accentColor, modifier = Modifier.size(13.dp))
            Text(
              text = company.mapPin.coordinatesLabel,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.9f),
            )
          }
        }
      }

      Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = company.headlineSpec,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = company.accentColor,
        )
        Text(
          text = company.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onOpenDetail,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = company.accentColor, contentColor = Color.White),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("company_open_${company.id}"),
          ) {
            Text("معرفی و تجهیزات", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }
          OutlinedButton(
            onClick = onOpenMap,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.5f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("company_map_${company.id}"),
          ) {
            Icon(Icons.Rounded.Map, contentDescription = "موقعیت گوگل مپ", tint = EmeraldEco, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("نقشه", color = EmeraldEco, fontWeight = FontWeight.Bold)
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
