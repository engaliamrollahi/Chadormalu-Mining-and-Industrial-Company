package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.model.TechnicalArticlesRepository
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.TechnicalArticlesSection
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import com.example.data.AnimationLevel
import com.example.data.CardFrameStyle
import com.example.data.GraphicsQuality
import com.example.ui.components.shimmerSheen
import com.example.ui.theme.LocalAppVisualConfig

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

  BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    val isWide = maxWidth >= 600.dp
    val portraitBannerHeight =
      when {
        maxHeight < 520.dp -> 88.dp
        maxHeight < 620.dp -> 102.dp
        else -> 112.dp
      }

    Column(
      modifier =
        Modifier
          .widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 34.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Section 1: Main Company Complexes
      SectionCrownHeader(
        title = UiText.homeSectionsTitle(localeCtx),
        subtitle = UiText.homeSectionsSubtitle(localeCtx),
        icon = Icons.Rounded.Factory,
        accentColor = MaterialTheme.colorScheme.primary,
      )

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
              bannerHeight = 124.dp,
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
              bannerHeight = 124.dp,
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
              bannerHeight = portraitBannerHeight,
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
              bannerHeight = portraitBannerHeight,
              testTag = "mining_complex_card",
              onClick = { triggerHaptic(); onMiningClick() },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      var showHomeArticles by rememberSaveable { mutableStateOf(false) }
      Surface(
        onClick = { triggerHaptic(); showHomeArticles = !showHomeArticles },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.1.dp, EmeraldEco.copy(alpha = 0.5f)),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("home_articles_expand_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmeraldEco.copy(alpha = 0.16f),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Article, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(22.dp))
            }
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "معرفی و مقالات تخصصی (${TechnicalArticlesRepository.articles.size} مقاله)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "روغن توربین و پایش وضعیت (kordizade)، تولید فولاد ایران (ahanmadan) و فناوری PERED",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            imageVector = if (showHomeArticles) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (showHomeArticles) "بستن مقالات" else "باز کردن مقالات",
            tint = EmeraldEco,
          )
        }
      }

      AnimatedVisibility(visible = showHomeArticles) {
        TechnicalArticlesSection(
          articles = TechnicalArticlesRepository.articles,
          headerTitle = "مقالات و معرفی فنی زنجیره فولاد، PERED و پایش نیروگاه",
          headerSubtitle = "قابل مشاهده برای پرسنل و مهمان در بخش معرفی صفحه اصلی",
        )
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
  bannerHeight: androidx.compose.ui.unit.Dp,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  val container = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(accentColor)
  val subtextColor = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val actionColor =
    if (visual.frameStyle == CardFrameStyle.QUIZ_BLUE || visual.frameStyle == CardFrameStyle.NAVY_GOLD) {
      Color(0xFFFBBF24)
    } else {
      accentColor
    }

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier
        .springPressScale(interactionSource)
        .shimmerSheen(is3d && visual.animationLevel == AnimationLevel.FULL && !visual.batterySaver)
        .testTag(testTag),
    shape = RoundedCornerShape(visual.cornerRadius),
    colors = CardDefaults.cardColors(containerColor = container),
    elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) 7.dp else 2.dp),
    border = BorderStroke(if (is3d) 1.3.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .then(
            if (!is3d) Modifier
            else
              Modifier.drawBehind {
                drawLine(
                  color = visual.resolvedBottomLipColor(),
                  start = Offset(10.dp.toPx(), size.height - 2.dp.toPx()),
                  end = Offset(size.width - 10.dp.toPx(), size.height - 2.dp.toPx()),
                  strokeWidth = 4.5.dp.toPx(),
                )
              },
          ),
    ) {
      Box(modifier = Modifier.fillMaxWidth().height(bannerHeight)) {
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
        Surface(shape = RoundedCornerShape(50), color = accentColor.copy(alpha = 0.92f), modifier = Modifier.align(Alignment.TopStart).padding(10.dp)) {
          Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = badgeText, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
          Text(text = locationLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
        }
      }
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(text = summary, style = MaterialTheme.typography.bodySmall, color = subtextColor, maxLines = 2)
        HorizontalDivider(color = borderColor.copy(alpha = 0.35f))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(text = "ورود به بخش $title", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = actionColor)
          Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = actionColor, modifier = Modifier.size(17.dp))
        }
      }
    }
  }
}
