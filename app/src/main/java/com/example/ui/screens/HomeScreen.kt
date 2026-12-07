package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPreferencesState
import com.example.i18n.LocalAppLocale
import com.example.i18n.UiText
import com.example.model.AvatarPortraitBadge
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

@Composable
fun HomeScreen(
  prefs: UserPreferencesState = UserPreferencesState(),
  hapticsEnabled: Boolean = prefs.hapticsEnabled,
  onIndustrialClick: () -> Unit,
  onMiningClick: () -> Unit,
  onSolarClick: () -> Unit = {},
  onCombinedCycleClick: () -> Unit = {},
  onPowerShowcaseClick: () -> Unit = {},
  onSteelmakingClick: () -> Unit = {},
  onPelletizingClick: () -> Unit = {},
  onAiStudioClick: () -> Unit = {},
  onProfileClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val haptics = LocalHapticFeedback.current
  val localeCtx = LocalAppLocale.current

  fun triggerHaptic() {
    if (hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Personalized Royal 3D Welcome Card + Energy/Coins + Direct AI Studio Pill
      Elevated3DBevelCard(
        accentColor = MaterialTheme.colorScheme.primary,
        contentPadding = PaddingValues(14.dp),
        onClick = {
          triggerHaptic()
          onProfileClick()
        },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AvatarPortraitBadge(prefs = prefs, size = 50.dp)
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = UiText.welcomeBanner(localeCtx, prefs.userName),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(15.dp))
                Text("${prefs.coins} 🪙", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ChadormaluAmber)
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(15.dp))
                Text("${prefs.energy}/15 ⚡", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF97316))
              }
            }
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MapnaCyan.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.5f)),
            modifier =
              Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  triggerHaptic()
                  onAiStudioClick()
                }
                .testTag("home_ai_studio_shortcut"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MapnaCyan, modifier = Modifier.size(16.dp))
              Text("AI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MapnaCyan)
            }
          }
        }
      }

      // Section 1: Main Company Complexes
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCrownHeader(
          title = UiText.homeSectionsTitle(localeCtx),
          subtitle = UiText.homeSectionsSubtitle(localeCtx),
          icon = Icons.Rounded.Factory,
          accentColor = MaterialTheme.colorScheme.primary,
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val isWide = maxWidth >= 600.dp
          if (isWide) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              StaggeredEntrance(index = 0, modifier = Modifier.weight(1f)) {
                DivisionCard(
                  title = "مجتمع صنعتی و شرکت‌ها",
                  locationLabel = "اردکان • کیلومتر ۲۵ نائین + ابرکوه",
                  summary = "نیروگاه‌ها + کچاد، غدیر ایرانیان، ارفع، سی‌پی‌جی پارس و سرمد ابرکوه",
                  badgeText = "۷ مجموعه و شرکت",
                  imageRes = R.drawable.img_steel_plant,
                  icon = Icons.Rounded.Factory,
                  accentColor = MapnaCyan,
                  testTag = "industrial_complex_card",
                  onClick = { triggerHaptic(); onIndustrialClick() },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
              StaggeredEntrance(index = 1, modifier = Modifier.weight(1f)) {
                DivisionCard(
                  title = "مجتمع معدنی",
                  locationLabel = "یزد • ۱۸۰ کیلومتری شمال شرقی",
                  summary = "استخراج سنگ‌آهن، کنسانتره ۱۰+ میلیون تن و آپاتیت",
                  badgeText = "استخراج و فرآوری",
                  imageRes = R.drawable.img_mining_complex,
                  icon = Icons.Rounded.Landscape,
                  accentColor = ChadormaluAmber,
                  testTag = "mining_complex_card",
                  onClick = { triggerHaptic(); onMiningClick() },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          } else {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              StaggeredEntrance(index = 0) {
                DivisionCard(
                  title = "مجتمع صنعتی و شرکت‌ها",
                  locationLabel = "اردکان • کیلومتر ۲۵ نائین + ابرکوه",
                  summary = "نیروگاه‌ها + کچاد، غدیر ایرانیان، ارفع، سی‌پی‌جی پارس و سرمد ابرکوه",
                  badgeText = "۷ مجموعه و شرکت",
                  imageRes = R.drawable.img_steel_plant,
                  icon = Icons.Rounded.Factory,
                  accentColor = MapnaCyan,
                  testTag = "industrial_complex_card",
                  onClick = { triggerHaptic(); onIndustrialClick() },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
              StaggeredEntrance(index = 1) {
                DivisionCard(
                  title = "مجتمع معدنی",
                  locationLabel = "یزد • ۱۸۰ کیلومتری شمال شرقی",
                  summary = "استخراج سنگ‌آهن، کنسانتره ۱۰+ میلیون تن و آپاتیت",
                  badgeText = "استخراج و فرآوری",
                  imageRes = R.drawable.img_mining_complex,
                  icon = Icons.Rounded.Landscape,
                  accentColor = ChadormaluAmber,
                  testTag = "mining_complex_card",
                  onClick = { triggerHaptic(); onMiningClick() },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }
      }

      // Section 2: Quick Direct Access to Key Units (All Photo Tile Cards)
      StaggeredEntrance(index = 2) {
        val quickTiles =
          remember {
            listOf(
              UnitSubSectionTileModel(
                key = "solar",
                title = "نیروگاه‌های خورشیدی (۴ سایت)",
                subtitle = "امید ۱۰MW، پرتو ۱۰MW، بهاباد ۱۰MW و خضرآباد ۱۰۰MW",
                summary = "معرفی تفکیک‌شده هر ۴ نیروگاه خورشیدی + موقعیت گوگل مپ، تجهیزات و سولارواش",
                badgeText = "۴ سایت • ۱۳۰ MW",
                imageRes = R.drawable.img_solar_power_plant,
                icon = Icons.Rounded.WbSunny,
                accentColor = SolarSunGold,
                testTag = "quick_unit_solar",
              ),
              UnitSubSectionTileModel(
                key = "combined_cycle",
                title = "سیکل ترکیبی سرو",
                subtitle = "۴۹۲ مگاوات ISO • ۱۸ اسلاید تخصصی",
                summary = "واحدهای گازی SGT5، HRSG، کندانسور، خنک‌کن ACC و سیستم‌های کمکی",
                badgeText = "بلوک نیروگاهی",
                imageRes = R.drawable.img_combined_cycle_plant,
                icon = Icons.Rounded.Bolt,
                accentColor = MapnaCyan,
                testTag = "quick_unit_combined_cycle",
              ),
              UnitSubSectionTileModel(
                key = "steelmaking",
                title = "فولادسازی",
                subtitle = "۱ میلیون تن شمش • EAF، LF و CCM",
                summary = "کوره قوس الکتریکی، ترانس OLTC، پاتیلی LF و ریخته‌گری مداوم",
                badgeText = "ذوب و ریخته‌گری",
                imageRes = R.drawable.img_steel_plant,
                icon = Icons.Rounded.LocalFireDepartment,
                accentColor = ChadormaluAmber,
                testTag = "quick_unit_steelmaking",
              ),
              UnitSubSectionTileModel(
                key = "pelletizing",
                title = "گندله و احیا مستقیم",
                subtitle = "۳.۴ م.ت گندله • ۱.۵۵ م.ت آهن اسفنجی",
                summary = "دیسک گندله‌ساز، کوره پخت ۱۳۰۰°C، مگامدول و ریفرمر MIDREX",
                badgeText = "زنجیره میانی",
                imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
                icon = Icons.Rounded.Grain,
                accentColor = IronTerracotta,
                testTag = "quick_unit_pelletizing",
              ),
            )
          }

        UnitSubSectionTilesGrid(
          unitTitle = "واحدها",
          tiles = quickTiles,
          headerTitle = "دسترسی سریع واحدها",
          headerSubtitle = "ورود مستقیم به نیروگاه‌های خورشیدی، سیکل ترکیبی، فولاد و گندله",
          onSelectTile = { tile ->
            triggerHaptic()
            when (tile.key) {
              "solar" -> onSolarClick()
              "combined_cycle" -> onCombinedCycleClick()
              "steelmaking" -> onSteelmakingClick()
              "pelletizing" -> onPelletizingClick()
            }
          },
        )
      }

      // Section 3: Dedicated Power Generation Info Cards & Energy Charts Hub
      StaggeredEntrance(index = 3) {
        Elevated3DBevelCard(
          accentColor = SolarSunGold,
          contentPadding = PaddingValues(14.dp),
          onClick = {
            triggerHaptic()
            onPowerShowcaseClick()
          },
          modifier = Modifier.testTag("home_power_showcase_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = SolarSunGold.copy(alpha = 0.2f),
              border = BorderStroke(1.dp, SolarSunGold.copy(alpha = 0.55f)),
              modifier = Modifier.size(48.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = SolarSunGold, modifier = Modifier.size(26.dp))
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "معرفی نیروگاه‌ها و نمودارهای تولید انرژی",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "کارت‌های اطلاعاتی ۱۳۰ MW خورشیدی (۴ سایت) + ۴۹۲ MW سیکل ترکیبی و نمودارها",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = SolarSunGold)
          }
        }
      }
    }
  }
}

@Composable
private fun DivisionCard(
  title: String,
  locationLabel: String,
  summary: String,
  badgeText: String,
  @DrawableRes imageRes: Int,
  icon: ImageVector,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier.springPressScale(interactionSource).testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
        DrawableBannerImage(
          imageRes = imageRes,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize().background(
              Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.78f))),
            ),
        )
        Surface(shape = RoundedCornerShape(50), color = accentColor.copy(alpha = 0.92f), modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
          Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = badgeText, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
          Text(text = locationLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
        }
      }
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(text = "ورود به بخش $title", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accentColor)
          Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}
