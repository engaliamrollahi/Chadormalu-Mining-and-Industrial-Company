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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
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
  isGuestMode: Boolean = prefs.isGuestMode,
  onIndustrialClick: () -> Unit,
  onMiningClick: () -> Unit,
  onLiveWalkthroughClick: () -> Unit = {},
  onLibraryClick: () -> Unit = {},
  onSystemsClick: () -> Unit = {},
  onGuideClick: () -> Unit = {},
  onSettingsClick: () -> Unit = {},
  onAboutClick: () -> Unit = {},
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

  val menuTiles =
    remember(localeCtx, isGuestMode, onLibraryClick, onSystemsClick, onProfileClick, onGuideClick, onSettingsClick, onAboutClick) {
      listOf(
        HomeMenuTileSpec(
          title = UiText.tabLibrary(localeCtx),
          icon = androidx.compose.material.icons.Icons.Rounded.AutoStories,
          accentColor = Color(0xFFF59E0B),
          testTag = "nav_tab_library",
          showLock = isGuestMode,
          onClick = onLibraryClick,
        ),
        HomeMenuTileSpec(
          title = UiText.tabSystems(localeCtx),
          icon = androidx.compose.material.icons.Icons.Rounded.Language,
          accentColor = Color(0xFF10B981),
          testTag = "nav_tab_systems",
          showLock = isGuestMode,
          onClick = onSystemsClick,
        ),
        HomeMenuTileSpec(
          title = UiText.tabProfile(localeCtx),
          icon = androidx.compose.material.icons.Icons.Rounded.Person,
          accentColor = Color(0xFFA78BFA),
          testTag = "nav_tab_profile",
          showLock = isGuestMode,
          onClick = onProfileClick,
        ),
        HomeMenuTileSpec(
          title = UiText.tabGuide(localeCtx),
          icon = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.MenuBook,
          accentColor = Color(0xFF22D3EE),
          testTag = "nav_tab_guide",
          showLock = false,
          onClick = onGuideClick,
        ),
        HomeMenuTileSpec(
          title = UiText.tabSettings(localeCtx),
          icon = androidx.compose.material.icons.Icons.Rounded.Settings,
          accentColor = Color(0xFFF472B6),
          testTag = "nav_tab_settings",
          showLock = false,
          onClick = onSettingsClick,
        ),
        HomeMenuTileSpec(
          title = UiText.tabAbout(localeCtx),
          icon = androidx.compose.material.icons.Icons.Rounded.Info,
          accentColor = Color(0xFFFBBF24),
          testTag = "nav_tab_about",
          showLock = false,
          onClick = onAboutClick,
        ),
      )
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize().testTag("home_screen"), contentAlignment = Alignment.TopCenter) {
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
          .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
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

      // Section 2: All Former Tabs Consolidated into Organized Home Menu + Live Open-World Walkthrough
      SectionCrownHeader(
        title = "منوی اصلی برنامه",
        subtitle = "دسترسی یکپارچه به پیمایش زنده ۳بعدی، کتابخانه، سامانه‌ها، پروفایل، راهنما، تنظیمات و درباره",
        icon = androidx.compose.material.icons.Icons.Rounded.GridView,
        accentColor = ChadormaluAmber,
      )

      StaggeredEntrance(index = 2) {
        LiveWalkthroughHomeBanner(
          onClick = { triggerHaptic(); onLiveWalkthroughClick() },
        )
      }

      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        menuTiles.chunked(2).forEachIndexed { rowIdx, rowTiles ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            rowTiles.forEachIndexed { colIdx, tile ->
              StaggeredEntrance(index = rowIdx * 2 + colIdx + 2, modifier = Modifier.weight(1f)) {
                com.example.ui.components.CompactSquareSectionCard(
                  title = tile.title,
                  icon = tile.icon,
                  accentColor = tile.accentColor,
                  testTag = tile.testTag,
                  showLockBadge = tile.showLock,
                  onClick = { triggerHaptic(); tile.onClick() },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
            if (rowTiles.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

private data class HomeMenuTileSpec(
  val title: String,
  val icon: ImageVector,
  val accentColor: Color,
  val testTag: String,
  val showLock: Boolean,
  val onClick: () -> Unit,
)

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

@Composable
private fun LiveWalkthroughHomeBanner(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  val accent = Color(0xFF10B981)
  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier
        .fillMaxWidth()
        .springPressScale(interactionSource)
        .shimmerSheen(is3d && visual.animationLevel == AnimationLevel.FULL && !visual.batterySaver)
        .testTag("nav_live_walkthrough"),
    shape = RoundedCornerShape(visual.cornerRadius),
    colors = CardDefaults.cardColors(containerColor = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)),
    elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) 6.dp else 2.dp),
    border = BorderStroke(if (is3d) 1.4.dp else 1.dp, accent.copy(alpha = 0.72f)),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              listOf(
                Color(0xFF0E7490).copy(alpha = 0.28f),
                Color(0xFF059669).copy(alpha = 0.20f),
                Color.Transparent,
              ),
            ),
          )
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.22f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.DirectionsWalk,
            contentDescription = "پیمایش زنده جهان‌باز",
            tint = Color(0xFF34D399),
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "پیمایش زنده",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface),
          )
          Surface(shape = RoundedCornerShape(50), color = Color(0xFF059669)) {
            Text(
              text = "جهان‌باز ۳بعدی",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        Text(
          text = "پیاده‌روی و رانندگی در نیروگاه سرو، خورشیدی امید، معدن و فولاد بر اساس نقشه گوگل",
          style = MaterialTheme.typography.bodySmall,
          color = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant),
          maxLines = 2,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        tint = Color(0xFF34D399),
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
