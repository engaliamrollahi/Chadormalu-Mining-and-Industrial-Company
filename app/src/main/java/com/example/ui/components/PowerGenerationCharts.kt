package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.CapacitySlice
import com.example.model.HourlyGenerationPoint
import com.example.model.MonthlyGenerationPoint
import com.example.model.PowerPlantFilter
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import kotlin.math.roundToInt

/**
 * Interactive 24-hour energy generation curve comparing Omid Solar (0-10 MW)
 * and Sarv Combined Cycle (0-500 MW) using native Compose Canvas.
 */
@Composable
fun HourlyGenerationChartCard(
  points: List<HourlyGenerationPoint>,
  filter: PowerPlantFilter,
  isEnglish: Boolean,
  animateCharts: Boolean,
  modifier: Modifier = Modifier,
) {
  var selectedIdx by rememberSaveable { mutableIntStateOf(6) } // Midday 12:00 peak by default
  val safeIdx = selectedIdx.coerceIn(0, (points.size - 1).coerceAtLeast(0))
  val activePoint = points.getOrNull(safeIdx)

  val animProgress = remember { Animatable(if (animateCharts) 0f else 1f) }
  LaunchedEffect(filter, animateCharts) {
    if (animateCharts) {
      animProgress.snapTo(0f)
      animProgress.animateTo(1f, tween(650))
    } else {
      animProgress.snapTo(1f)
    }
  }

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
  val showSolar = filter != PowerPlantFilter.COMBINED_CYCLE
  val showCcpp = filter != PowerPlantFilter.SOLAR

  Elevated3DBevelCard(
    accentColor = IndustrialCyan,
    contentPadding = PaddingValues(14.dp),
    modifier = modifier.testTag("hourly_generation_chart_card"),
  ) {
    Text(
      text = if (isEnglish) "24-Hour Generation Profile (Hourly Curve)" else "نمودار منحنی تولید ساعتی شبانه‌روز (۲۴ ساعت)",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text =
        if (isEnglish) "Tap anywhere on the chart to inspect exact MW output by hour"
        else "برای مشاهده توان دقیق هر ساعت، روی نقاط نمودار لمس کنید",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    // Legend Row
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
      if (showCcpp) {
        ChartLegendItem(
          color = IndustrialCyan,
          label = if (isEnglish) "Sarv CCPP (MW / 492)" else "سیکل ترکیبی سرو (MW)",
        )
      }
      if (showSolar) {
        ChartLegendItem(
          color = SolarSunGold,
          label =
            if (isEnglish) {
              if (showCcpp) "Omid Solar (0–10 MW scaled)" else "Omid Solar (MW / 10)"
            } else {
              if (showCcpp) "خورشیدی امید (مقیاس‌نمایی ۱۰ MW)" else "خورشیدی امید (MW)"
            },
        )
      }
    }

    // Active Point Callout Pill
    if (activePoint != null) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${activePoint.label}:00 • ${activePoint.ambientTempC}°C",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showSolar) {
              Text(
                text = "☀️ ${String.format("%.1f", activePoint.solarMw)} MW",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = SolarSunGold,
              )
            }
            if (showCcpp) {
              Text(
                text = "⚡ ${activePoint.ccppMw.roundToInt()} MW",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = IndustrialCyan,
              )
            }
          }
        }
      }
    }

    // LTR Time-Axis Container for mathematically natural Left-to-Right 00->22 clock curve
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(178.dp)
              .pointerInput(points.size) {
                detectTapGestures { offset ->
                  if (points.isNotEmpty() && size.width > 0) {
                    val padX = 24f
                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val ratio = ((offset.x - padX) / usableW).coerceIn(0f, 1f)
                    val nearest = (ratio * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                    selectedIdx = nearest
                  }
                }
              }
              .testTag("hourly_generation_canvas"),
        ) {
          val w = size.width
          val h = size.height
          val padH = 16.dp.toPx()
          val padVTop = 14.dp.toPx()
          val padVBottom = 14.dp.toPx()
          val chartW = (w - padH * 2f).coerceAtLeast(1f)
          val chartH = (h - padVTop - padVBottom).coerceAtLeast(1f)

          // Horizontal reference grid lines
          for (step in 0..4) {
            val y = padVTop + chartH * (step / 4f)
            drawLine(
              color = gridColor,
              start = Offset(padH, y),
              end = Offset(w - padH, y),
              strokeWidth = 1.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
            )
          }

          if (points.size < 2) return@Canvas
          val dx = chartW / (points.size - 1)
          val progress = animProgress.value

          // Draw Combined Cycle Curve (normalized to 500 MW scale)
          if (showCcpp) {
            val ccppPts =
              points.mapIndexed { idx, p ->
                val x = padH + idx * dx
                val norm = (p.ccppMw / 500f).coerceIn(0f, 1f) * progress
                val y = padVTop + chartH * (1f - norm)
                Offset(x, y)
              }
            drawSmoothSeries(ccppPts, padVTop + chartH, IndustrialCyan)
          }

          // Draw Solar Curve (10 MW scale)
          if (showSolar) {
            val solarPts =
              points.mapIndexed { idx, p ->
                val x = padH + idx * dx
                val norm = (p.solarMw / 10f).coerceIn(0f, 1f) * progress
                val y = padVTop + chartH * (1f - norm)
                Offset(x, y)
              }
            drawSmoothSeries(solarPts, padVTop + chartH, SolarSunGold)
          }

          // Active Vertical Crosshair & Highlight Dots
          val selX = padH + safeIdx * dx
          drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(selX, padVTop),
            end = Offset(selX, padVTop + chartH),
            strokeWidth = 1.5.dp.toPx(),
          )
          val pt = points[safeIdx]
          if (showCcpp) {
            val ccppY = padVTop + chartH * (1f - (pt.ccppMw / 500f).coerceIn(0f, 1f) * progress)
            drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(selX, ccppY))
            drawCircle(color = IndustrialCyan, radius = 4.dp.toPx(), center = Offset(selX, ccppY))
          }
          if (showSolar) {
            val solarY = padVTop + chartH * (1f - (pt.solarMw / 10f).coerceIn(0f, 1f) * progress)
            drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(selX, solarY))
            drawCircle(color = SolarSunGold, radius = 4.dp.toPx(), center = Offset(selX, solarY))
          }
        }

        // X-axis Hour Labels
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          points.forEachIndexed { idx, pt ->
            val isSel = idx == safeIdx
            Text(
              text = pt.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
              color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.clickable { selectedIdx = idx }.padding(horizontal = 2.dp, vertical = 2.dp),
            )
          }
        }
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothSeries(
  pts: List<Offset>,
  baselineY: Float,
  color: Color,
) {
  if (pts.isEmpty()) return
  val linePath = Path().apply {
    moveTo(pts.first().x, pts.first().y)
    for (i in 0 until pts.lastIndex) {
      val p0 = pts[i]
      val p1 = pts[i + 1]
      val midX = (p0.x + p1.x) / 2f
      cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
    }
  }
  val fillPath = Path().apply {
    addPath(linePath)
    lineTo(pts.last().x, baselineY)
    lineTo(pts.first().x, baselineY)
    close()
  }
  drawPath(
    path = fillPath,
    brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.34f), color.copy(alpha = 0.02f))),
  )
  drawPath(
    path = linePath,
    color = color,
    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
}

/**
 * Interactive 12-month bar chart with mode toggle between Solar (MWh) and Combined Cycle (GWh).
 */
@Composable
fun MonthlyGenerationBarChartCard(
  months: List<MonthlyGenerationPoint>,
  filter: PowerPlantFilter,
  isEnglish: Boolean,
  animateCharts: Boolean,
  modifier: Modifier = Modifier,
) {
  var showSolarFocus by rememberSaveable(filter) {
    mutableStateOf(filter == PowerPlantFilter.SOLAR)
  }
  var selectedMonthIdx by rememberSaveable { mutableIntStateOf(2) } // Khordad Solar peak
  val safeIdx = selectedMonthIdx.coerceIn(0, (months.size - 1).coerceAtLeast(0))
  val activeMonth = months.getOrNull(safeIdx)

  val animProgress = remember { Animatable(if (animateCharts) 0f else 1f) }
  LaunchedEffect(showSolarFocus, filter, animateCharts) {
    if (animateCharts) {
      animProgress.snapTo(0f)
      animProgress.animateTo(1f, tween(550))
    } else {
      animProgress.snapTo(1f)
    }
  }

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)

  Elevated3DBevelCard(
    accentColor = if (showSolarFocus) SolarSunGold else EmeraldEco,
    contentPadding = PaddingValues(14.dp),
    modifier = modifier.testTag("monthly_generation_chart_card"),
  ) {
    Text(
      text = if (isEnglish) "Monthly Energy Output (12 Jalali Months)" else "نمودار تولید انرژی ماهانه (۱۲ ماه سال)",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )

    if (filter == PowerPlantFilter.ALL) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = !showSolarFocus,
          onClick = { showSolarFocus = false },
          label = { Text(if (isEnglish) "Combined Cycle (GWh)" else "سیکل ترکیبی (GWh)") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = IndustrialCyan.copy(alpha = 0.22f)),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("monthly_toggle_ccpp"),
        )
        FilterChip(
          selected = showSolarFocus,
          onClick = { showSolarFocus = true },
          label = { Text(if (isEnglish) "Omid Solar (MWh)" else "خورشیدی امید (MWh)") },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SolarSunGold.copy(alpha = 0.22f)),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("monthly_toggle_solar"),
        )
      }
    }

    val effectiveSolar = filter == PowerPlantFilter.SOLAR || (filter == PowerPlantFilter.ALL && showSolarFocus)

    if (activeMonth != null) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, (if (effectiveSolar) SolarSunGold else IndustrialCyan).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = if (isEnglish) "${activeMonth.monthEn} • Avg ${activeMonth.avgTempC}°C" else "ماه ${activeMonth.monthFa} • دمای میانگین ${activeMonth.avgTempC}°C",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (effectiveSolar) {
                  "ضریب ظرفیت خورشیدی: ${activeMonth.solarCapacityFactorPct}٪"
                } else {
                  "آماده‌به‌کاری سیکل ترکیبی: ${activeMonth.ccppAvailabilityPct}٪"
                },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text =
              if (effectiveSolar) "${activeMonth.solarMwh.roundToInt()} MWh"
              else "${activeMonth.ccppGwh.roundToInt()} GWh",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (effectiveSolar) SolarSunGold else IndustrialCyan,
          )
        }
      }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(168.dp)
              .pointerInput(months.size) {
                detectTapGestures { offset ->
                  if (months.isNotEmpty() && size.width > 0) {
                    val colW = size.width / months.size.toFloat()
                    selectedMonthIdx = (offset.x / colW).toInt().coerceIn(0, months.lastIndex)
                  }
                }
              }
              .testTag("monthly_generation_canvas"),
        ) {
          val w = size.width
          val h = size.height
          val topPad = 10.dp.toPx()
          val bottomPad = 6.dp.toPx()
          val chartH = (h - topPad - bottomPad).coerceAtLeast(1f)

          for (step in 0..3) {
            val y = topPad + chartH * (step / 3f)
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
          }

          if (months.isEmpty()) return@Canvas
          val slotW = w / months.size
          val barW = (slotW * 0.56f).coerceIn(8.dp.toPx(), 24.dp.toPx())
          val maxVal = if (effectiveSolar) 2450f else 330f

          months.forEachIndexed { idx, pt ->
            val rawVal = if (effectiveSolar) pt.solarMwh else pt.ccppGwh
            val ratio = (rawVal / maxVal).coerceIn(0f, 1f) * animProgress.value
            val barH = (chartH * ratio).coerceAtLeast(4.dp.toPx())
            val left = idx * slotW + (slotW - barW) / 2f
            val top = topPad + (chartH - barH)
            val isSelected = idx == safeIdx
            val baseColor = if (effectiveSolar) SolarSunGold else IndustrialCyan
            val brush =
              if (isSelected) {
                Brush.verticalGradient(listOf(EmeraldEco, baseColor))
              } else {
                Brush.verticalGradient(listOf(baseColor.copy(alpha = 0.88f), baseColor.copy(alpha = 0.45f)))
              }
            drawRoundRect(
              brush = brush,
              topLeft = Offset(left, top),
              size = Size(barW, barH),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          months.forEachIndexed { idx, pt ->
            val isSel = idx == safeIdx
            Text(
              text = if (isEnglish) pt.monthEn else pt.monthFa,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
              color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f).clickable { selectedMonthIdx = idx }.padding(vertical = 3.dp),
            )
          }
        }
      }
    }
  }
}

/**
 * Donut Ring Chart displaying exact capacity mix across all 502 MW units + Thermal & Environmental Efficiency Bars.
 */
@Composable
fun CapacityDonutAndEfficiencyCard(
  slices: List<CapacitySlice>,
  benchmarks: List<Triple<String, Float, Color>>,
  isEnglish: Boolean,
  animateCharts: Boolean,
  modifier: Modifier = Modifier,
) {
  val totalMw = slices.sumOf { it.capacityMw.toDouble() }.toFloat().coerceAtLeast(1f)
  val animSweep = remember { Animatable(if (animateCharts) 0f else 1f) }
  LaunchedEffect(animateCharts) {
    if (animateCharts) {
      animSweep.snapTo(0f)
      animSweep.animateTo(1f, tween(700))
    } else {
      animSweep.snapTo(1f)
    }
  }

  Elevated3DBevelCard(
    accentColor = EmeraldEco,
    contentPadding = PaddingValues(14.dp),
    modifier = modifier.testTag("capacity_donut_card"),
  ) {
    val totalInt = totalMw.roundToInt()
    Text(
      text = if (isEnglish) "Installed Capacity Mix ($totalInt MW Total) & Efficiency" else "سهم ظرفیت نصب‌شده (مجموع $totalInt مگاوات) و شاخص‌های راندمان",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(modifier = Modifier.size(134.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(124.dp).testTag("capacity_donut_canvas")) {
          val strokePx = 20.dp.toPx()
          val inset = strokePx / 2f
          val arcSize = Size(size.width - strokePx, size.height - strokePx)
          var startAngle = -90f
          slices.forEach { slice ->
            val fullSweep = (slice.capacityMw / totalMw) * 360f
            val drawnSweep = (fullSweep - 2.5f).coerceAtLeast(2f) * animSweep.value
            drawArc(
              color = slice.color,
              startAngle = startAngle,
              sweepAngle = drawnSweep,
              useCenter = false,
              topLeft = Offset(inset, inset),
              size = arcSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Butt),
            )
            startAngle += fullSweep
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "${totalMw.roundToInt()}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "MW",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        slices.forEach { slice ->
          val pct = ((slice.capacityMw / totalMw) * 100f)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
              Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(slice.color))
              Text(
                text = if (isEnglish) slice.titleEn else slice.titleFa,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
              )
            }
            Text(
              text = "${slice.capacityMw.roundToInt()} MW (${String.format("%.1f", pct)}٪)",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = slice.color,
            )
          }
        }
      }
    }

    Spacer(Modifier.height(4.dp))

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      benchmarks.forEach { (label, ratio, color) ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${(ratio * 100).roundToInt()}٪", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
          }
          LinearProgressIndicator(
            progress = { (ratio * animSweep.value).coerceIn(0f, 1f) },
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
          )
        }
      }
    }
  }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}
