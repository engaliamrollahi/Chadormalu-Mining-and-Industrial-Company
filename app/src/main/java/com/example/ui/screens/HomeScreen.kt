package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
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
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.MapnaCyan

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
      // Super App Top Header Banner
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().testTag("home_super_app_banner"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = UiText.superAppTitle(localeCtx),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "پورتال جامع مجتمع معدنی، زنجیره فولاد، نیروگاه‌های خورشیدی و سیکل ترکیبی و آموزش مهندسی",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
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
                  summary = "نیروگاه‌ها + کچاد، غدیر ایرانیان، ارفع، پست ارفع، سی‌پی‌جی پارس و سرمد ابرکوه",
                  badgeText = "۸ مجموعه و شرکت",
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
                  summary = "نیروگاه‌ها + کچاد، غدیر ایرانیان، ارفع، پست ارفع، سی‌پی‌جی پارس و سرمد ابرکوه",
                  badgeText = "۸ مجموعه و شرکت",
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
