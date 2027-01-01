package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GraphicsQuality
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.LocalAppVisualConfig
import com.example.ui.theme.SolarSunGold
import com.example.ui.theme.adaptiveColor
import kotlinx.coroutines.delay

internal data class HomeQuickAccessItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val gradientStart: Color,
  val gradientEnd: Color,
  val requiresPersonnel: Boolean,
  val onClick: () -> Unit,
)

private data class CorporateKpiChip(
  val value: String,
  val label: String,
  val accent: Color,
  val icon: ImageVector,
)

private val chadormaluCorporateKpis =
  listOf(
    CorporateKpiChip("۱۰+ م.ت", "کنسانتره", IndustrialCyan, Icons.Rounded.Landscape),
    CorporateKpiChip("۳.۴ م.ت", "گندله", ChadormaluAmber, Icons.Rounded.Factory),
    CorporateKpiChip("۱ م.ت", "فولاد", IronTerracotta, Icons.Rounded.Factory),
    CorporateKpiChip("۵۰۲+ MW", "انرژی", EmeraldEco, Icons.Rounded.Bolt),
  )

/**
 * Compact Chadormalu corporate headline capacity strip reflecting verified group metrics.
 */
@Composable
internal fun HomeCorporateStatsRibbon(
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val animScale = visual.effectiveDurationScale
  var visible by remember { mutableStateOf(animScale <= 0f) }

  LaunchedEffect(animScale) {
    if (animScale <= 0f) {
      visible = true
    } else {
      delay((60f * animScale).toLong().coerceAtMost(90L))
      visible = true
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(tween(visual.scaledDuration(260))) +
        slideInVertically(
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioLowBouncy,
              stiffness = Spring.StiffnessMediumLow,
            ),
        ) { it / 3 },
    modifier = modifier,
  ) {
    val container = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
    val border = visual.resolvedCardBorder(ChadormaluAmber)
    val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
    val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)

    Surface(
      shape = RoundedCornerShape((visual.cornerRadius - 4.dp).coerceIn(10.dp, 20.dp)),
      color = container.copy(alpha = if (visual.isDarkTheme) 0.90f else 0.96f),
      border = BorderStroke(1.dp, border.copy(alpha = 0.65f)),
      shadowElevation = if (visual.batterySaver) 1.dp else 3.dp,
      modifier = Modifier.fillMaxWidth().testTag("home_corporate_kpi_ribbon"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        chadormaluCorporateKpis.forEachIndexed { idx, chip ->
          if (idx > 0) {
            Box(
              modifier =
                Modifier
                  .width(1.dp)
                  .height(24.dp)
                  .background(border.copy(alpha = 0.35f)),
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = chip.icon,
                contentDescription = null,
                tint = chip.accent,
                modifier = Modifier.size(11.dp),
              )
              Text(
                text = chip.value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = chip.label,
              style = MaterialTheme.typography.labelSmall,
              color = mutedInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

/**
 * Modern quick-access cards section for the redesigned HomeScreen (v94.0):
 * - 4 columns on Expanded/Medium tablets (>= 600.dp)
 * - Balanced 2x2 grid on Compact phones
 * - Respects LocalAppVisualConfig, guest locks, staggered spring entrance & 48.dp touch targets.
 */
@Composable
internal fun HomeQuickAccessSection(
  isWide: Boolean,
  isGuestMode: Boolean,
  onAiStudioClick: () -> Unit,
  onLiveWalkthroughClick: () -> Unit,
  onLibraryClick: () -> Unit,
  onSystemsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val items =
    remember(onAiStudioClick, onLiveWalkthroughClick, onLibraryClick, onSystemsClick) {
      listOf(
        HomeQuickAccessItem(
          id = "ai_studio",
          title = "هوش مصنوعی جمنای",
          subtitle = "پرسش سمت‌محور",
          icon = Icons.Rounded.AutoAwesome,
          gradientStart = IndustrialCyan,
          gradientEnd = CobaltAccent,
          requiresPersonnel = false,
          onClick = onAiStudioClick,
        ),
        HomeQuickAccessItem(
          id = "live_3d",
          title = "پیمایش ۳بعدی",
          subtitle = "مقیاس گوگل‌مپ",
          icon = Icons.Rounded.ViewInAr,
          gradientStart = SolarSunGold,
          gradientEnd = IronTerracotta,
          requiresPersonnel = true,
          onClick = onLiveWalkthroughClick,
        ),
        HomeQuickAccessItem(
          id = "portal_library",
          title = "پورتال و کتابخانه",
          subtitle = "KKS • PDF • آمار",
          icon = Icons.Rounded.AutoStories,
          gradientStart = EmeraldEco,
          gradientEnd = Color(0xFF0F766E),
          requiresPersonnel = true,
          onClick = onLibraryClick,
        ),
        HomeQuickAccessItem(
          id = "systems",
          title = "سامانه‌ها و اخبار",
          subtitle = "ورزش • تچاد • فید",
          icon = Icons.Rounded.Apps,
          gradientStart = CobaltAccent,
          gradientEnd = IndustrialCyan,
          requiresPersonnel = true,
          onClick = onSystemsClick,
        ),
      )
    }

  val columns = if (isWide) 4 else 2
  val rows = remember(items, columns) { items.chunked(columns) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("home_quick_access_grid"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rows.forEachIndexed { rowIdx, rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowItems.forEachIndexed { colIdx, item ->
          HomeQuickAccessCard(
            item = item,
            index = rowIdx * columns + colIdx,
            isLocked = isGuestMode && item.requiresPersonnel,
            modifier = Modifier.weight(1f),
          )
        }
        if (rowItems.size < columns) {
          Spacer(modifier = Modifier.weight((columns - rowItems.size).toFloat()))
        }
      }
    }
  }
}

@Composable
private fun HomeQuickAccessCard(
  item: HomeQuickAccessItem,
  index: Int,
  isLocked: Boolean,
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val animScale = visual.effectiveDurationScale
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  var visible by remember { mutableStateOf(animScale <= 0f) }

  LaunchedEffect(index, animScale) {
    if (animScale <= 0f) {
      visible = true
    } else {
      delay(((45L + index * 45L) * animScale).toLong().coerceAtMost(240L))
      visible = true
    }
  }

  val containerColor = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(item.gradientStart)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val shape = RoundedCornerShape((visual.cornerRadius - 2.dp).coerceIn(12.dp, 24.dp))

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(tween(visual.scaledDuration(220))) +
        scaleIn(
          initialScale = 0.94f,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
        ),
    modifier = modifier,
  ) {
    Card(
      onClick = item.onClick,
      interactionSource = interactionSource,
      shape = shape,
      colors = CardDefaults.cardColors(containerColor = containerColor),
      elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) 4.dp else 1.dp),
      border = BorderStroke(if (is3d) 1.2.dp else 0.9.dp, borderColor.copy(alpha = 0.72f)),
      modifier =
        Modifier
          .fillMaxWidth()
          .height(68.dp)
          .springPressScale(interactionSource, pressedScale = 0.96f)
          .testTag("home_quick_card_${item.id}"),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        // Subtle corporate corner glow behind icon orb
        if (!visual.batterySaver) {
          Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(item.gradientStart.copy(alpha = if (visual.isDarkTheme) 0.18f else 0.11f), Color.Transparent),
                  center = Offset(size.width * 0.88f, size.height * 0.28f),
                  radius = size.maxDimension * 0.52f,
                ),
              center = Offset(size.width * 0.88f, size.height * 0.28f),
              radius = size.maxDimension * 0.52f,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(item.gradientStart, item.gradientEnd))),
          ) {
            Icon(
              imageVector = item.icon,
              contentDescription = item.title,
              tint = Color.White,
              modifier = Modifier.size(21.dp),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
          ) {
            Text(
              text = item.title,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = titleInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (isLocked) "ویژه پرسنل" else item.subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = if (isLocked) ChadormaluAmber else subInk,
              fontWeight = if (isLocked) FontWeight.Bold else FontWeight.Normal,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (isLocked) {
          Surface(
            shape = CircleShape,
            color = adaptiveColor(Color(0xFF0A1931).copy(alpha = 0.88f), Color(0xFFFFFBEB)),
            border = BorderStroke(0.9.dp, ChadormaluAmber.copy(alpha = 0.78f)),
            modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(18.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "قفل برای بازدید کننده سازمانی",
                tint = ChadormaluAmber,
                modifier = Modifier.size(11.dp),
              )
            }
          }
        }
      }
    }
  }
}
