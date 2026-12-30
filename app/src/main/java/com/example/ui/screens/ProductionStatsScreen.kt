package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.AnnualProductionPoint
import com.example.model.CompanyNewsRepository
import com.example.model.ProductionSeriesId
import com.example.model.ProductionStatsRepository
import com.example.model.ValueChainSlice
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun ProductionStatsScreen(
  animateCharts: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  var selectedSeriesName by rememberSaveable { mutableStateOf(ProductionSeriesId.CONCENTRATE.name) }
  val selectedSeries =
    remember(selectedSeriesName) {
      ProductionSeriesId.entries.firstOrNull { it.name == selectedSeriesName } ?: ProductionSeriesId.CONCENTRATE
    }

  val annualPoints = ProductionStatsRepository.annualSeries
  val slices = remember { ProductionStatsRepository.valueChainSlices() }
  val latest = remember { ProductionStatsRepository.latestPoint() }
  val yoyPct = remember(selectedSeries) { ProductionStatsRepository.yoyGrowthPercent(selectedSeries) }
  val utilPct = remember(selectedSeries) { ProductionStatsRepository.capacityUtilizationPercent(selectedSeries) }
  val nominalCap =
    if (selectedSeries == ProductionSeriesId.ALL) ProductionStatsRepository.totalNominalSolidMt()
    else selectedSeries.nominalCapacity

  fun openSafeLink(url: String) {
    if (!CompanyNewsRepository.isSafeExternalUrl(url)) return
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
      Toast.makeText(context, "مرورگر برای باز کردن پیوند در دسترس نیست", Toast.LENGTH_SHORT).show()
    }
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("production_stats_screen"),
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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی و معدنی", "نمودار آمار تولید سالانه"))

      StaggeredEntrance(index = 0) {
        SectionCrownHeader(
          title = "نمودارهای تعاملی تولید سالانه چادرملو",
          subtitle = "مقایسه روند تولید ۱۳۹۸ تا ۱۴۰۴، ظرفیت اسمی و سهم محصولات زنجیره معدن تا فولاد",
          icon = Icons.Rounded.Assessment,
          accentColor = IndustrialCyan,
        )
      }

      // Product filter strip
      StaggeredEntrance(index = 1) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("production_series_filter_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ProductionStatsRepository.filterSeries.forEach { series ->
            val isSelected = series == selectedSeries
            FilterChip(
              selected = isSelected,
              onClick = { selectedSeriesName = series.name },
              label = {
                Text(
                  text = series.shortLabelFa,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = series.color.copy(alpha = 0.2f),
                  selectedLabelColor = series.color,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("production_filter_${series.name.lowercase()}"),
            )
          }
        }
      }

      // KPI Summary Row
      StaggeredEntrance(index = 2) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ProductionKpiCard(
            title = "تولید ۱۴۰۴ (تقریبی)",
            value = "${formatOneDec(latest.valueFor(selectedSeries))} م.ت",
            subtitle = selectedSeries.shortLabelFa,
            accentColor = selectedSeries.color,
            modifier = Modifier.weight(1f),
          )
          ProductionKpiCard(
            title = "ظرفیت اسمی",
            value = "${formatOneDec(nominalCap)} م.ت",
            subtitle = "بهره‌برداری ${utilPct.roundToInt()}٪",
            accentColor = ChadormaluAmber,
            modifier = Modifier.weight(1f),
          )
          ProductionKpiCard(
            title = "رشد سالانه",
            value = "${if (yoyPct >= 0) "+" else ""}${formatOneDec(yoyPct)}٪",
            subtitle = "نسبت به ۱۴۰۳",
            accentColor = if (yoyPct >= 0f) EmeraldEco else MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 1) Interactive Annual Bar Chart with nominal capacity line
      StaggeredEntrance(index = 3) {
        AnnualBarComparisonChartCard(
          points = annualPoints,
          series = selectedSeries,
          nominalCapacity = nominalCap,
          animateCharts = animateCharts,
        )
      }

      // 2) Interactive Multi-series / Trend Line Chart
      StaggeredEntrance(index = 4) {
        AnnualTrendLineChartCard(
          points = annualPoints,
          selectedSeries = selectedSeries,
          animateCharts = animateCharts,
        )
      }

      // 3) Interactive Value-Chain Donut Breakdown
      StaggeredEntrance(index = 5) {
        ValueChainDonutChartCard(
          slices = slices,
          activeSeries = selectedSeries,
          onSelectSeries = { selectedSeriesName = it.name },
          animateCharts = animateCharts,
        )
      }

      // Transparent Data Disclaimer Card
      StaggeredEntrance(index = 6) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
          modifier = Modifier.fillMaxWidth().testTag("production_disclaimer_card"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = ChadormaluAmber,
                modifier = Modifier.size(20.dp).padding(top = 2.dp),
              )
              Text(
                text = ProductionStatsRepository.disclaimerFa,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = { openSafeLink(ProductionStatsRepository.OFFICIAL_CODAL_URL) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("production_open_codal"),
              ) {
                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("سامانه کدال", style = MaterialTheme.typography.labelMedium)
              }
              OutlinedButton(
                onClick = { openSafeLink(ProductionStatsRepository.OFFICIAL_SITE_URL) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("production_open_site"),
              ) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("وبگاه چادرملو", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProductionKpiCard(
  title: String,
  value: String,
  subtitle: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    tonalElevation = 2.dp,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = accentColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun AnnualBarComparisonChartCard(
  points: List<AnnualProductionPoint>,
  series: ProductionSeriesId,
  nominalCapacity: Float,
  animateCharts: Boolean,
) {
  var selectedIdx by rememberSaveable { mutableIntStateOf(points.lastIndex) }
  val safeIdx = selectedIdx.coerceIn(0, points.lastIndex)
  val activePoint = points[safeIdx]
  val maxValue = remember(points, series, nominalCapacity) {
    maxOf(points.maxOf { it.valueFor(series) }, nominalCapacity) * 1.12f
  }

  val progress = remember { Animatable(if (animateCharts) 0f else 1f) }
  LaunchedEffect(series, animateCharts) {
    if (animateCharts) {
      progress.snapTo(0f)
      progress.animateTo(1f, tween(620))
    } else {
      progress.snapTo(1f)
    }
  }

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)

  Elevated3DBevelCard(
    accentColor = series.color,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.testTag("production_bar_chart_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "نمودار ستونی تولید سالانه — ${series.titleFa}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "برای مشاهده عدد دقیق و مقایسه با ظرفیت اسمی، هر ستون را لمس کنید",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = series.color.copy(alpha = 0.16f),
      ) {
        Text(
          text = "${activePoint.jalaliYear}: ${formatTwoDec(activePoint.valueFor(series))} م.ت",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = series.color,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        )
      }
    }

    Spacer(Modifier.height(6.dp))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(190.dp)
              .pointerInput(points.size) {
                detectTapGestures { offset ->
                  val slotW = size.width.toFloat() / points.size.coerceAtLeast(1)
                  selectedIdx = (offset.x / slotW).toInt().coerceIn(0, points.lastIndex)
                }
              }
              .testTag("production_bar_chart_canvas"),
        ) {
          val h = size.height
          val w = size.width
          val topPad = 14.dp.toPx()
          val bottomPad = 6.dp.toPx()
          val chartH = (h - topPad - bottomPad).coerceAtLeast(10f)

          // Horizontal grid lines
          for (i in 0..4) {
            val y = topPad + chartH * (i / 4f)
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
          }

          // Nominal capacity dashed reference line
          val capRatio = (nominalCapacity / maxValue).coerceIn(0f, 1f)
          val capY = topPad + chartH * (1f - capRatio)
          drawLine(
            color = ChadormaluAmber,
            start = Offset(0f, capY),
            end = Offset(w, capY),
            strokeWidth = 1.6.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
          )

          // Bars
          val slotW = w / points.size.coerceAtLeast(1)
          val barW = slotW * 0.56f
          points.forEachIndexed { idx, pt ->
            val v = pt.valueFor(series)
            val ratio = ((v / maxValue) * progress.value).coerceIn(0f, 1f)
            val barH = chartH * ratio
            val x = idx * slotW + (slotW - barW) / 2f
            val y = topPad + chartH - barH
            val isSel = idx == safeIdx
            val brush =
              Brush.verticalGradient(
                colors =
                  if (isSel) listOf(series.color, series.color.copy(alpha = 0.65f))
                  else listOf(series.color.copy(alpha = 0.55f), series.color.copy(alpha = 0.25f)),
                startY = y,
                endY = y + barH.coerceAtLeast(1f),
              )
            drawRoundRect(
              brush = brush,
              topLeft = Offset(x, y),
              size = Size(barW, barH),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            if (isSel) {
              drawRoundRect(
                color = series.color,
                topLeft = Offset(x - 1.5.dp.toPx(), y - 1.5.dp.toPx()),
                size = Size(barW + 3.dp.toPx(), barH + 1.5.dp.toPx()),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx()),
              )
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
          points.forEachIndexed { idx, pt ->
            val isSel = idx == safeIdx
            Text(
              text = pt.jalaliYear.toString(),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Normal,
              color = if (isSel) series.color else MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f).clickable { selectedIdx = idx },
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      LegendDotLabel(color = series.color, label = "تولید سالانه (میلیون تن)")
      LegendDotLabel(color = ChadormaluAmber, label = "خط‌چین: ظرفیت اسمی (${formatOneDec(nominalCapacity)} م.ت)")
    }
  }
}

@Composable
private fun AnnualTrendLineChartCard(
  points: List<AnnualProductionPoint>,
  selectedSeries: ProductionSeriesId,
  animateCharts: Boolean,
) {
  var selectedIdx by rememberSaveable { mutableIntStateOf(points.lastIndex) }
  val safeIdx = selectedIdx.coerceIn(0, points.lastIndex)
  val activePoint = points[safeIdx]

  val plottedSeries =
    remember(selectedSeries) {
      if (selectedSeries == ProductionSeriesId.ALL) ProductionStatsRepository.individualSeries
      else listOf(selectedSeries)
    }

  val maxValue =
    remember(points, plottedSeries) {
      val maxV =
        plottedSeries.maxOf { s -> points.maxOf { it.valueFor(s) } }
      (maxV * 1.15f).coerceAtLeast(1f)
    }

  val progress = remember { Animatable(if (animateCharts) 0f else 1f) }
  LaunchedEffect(selectedSeries, animateCharts) {
    if (animateCharts) {
      progress.snapTo(0f)
      progress.animateTo(1f, tween(700))
    } else {
      progress.snapTo(1f)
    }
  }

  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)

  Elevated3DBevelCard(
    accentColor = EmeraldEco,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.testTag("production_line_chart_card"),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(18.dp))
      Text(
        text =
          if (selectedSeries == ProductionSeriesId.ALL) "مقایسه روند همه محصولات (۱۳۹۸ تا ۱۴۰۴)"
          else "منحنی رشد سالانه — ${selectedSeries.shortLabelFa}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
    }

    Text(
      text = "سال انتخاب‌شده: ${activePoint.jalaliYear} • تولید برق داخلی تقریبی: ${activePoint.powerGwh.roundToInt()} GWh",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Canvas(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(175.dp)
            .pointerInput(points.size) {
              detectTapGestures { offset ->
                val padX = 12.dp.toPx()
                val usable = (size.width - padX * 2f).coerceAtLeast(1f)
                val ratio = ((offset.x - padX) / usable).coerceIn(0f, 1f)
                selectedIdx = (ratio * points.lastIndex).roundToInt().coerceIn(0, points.lastIndex)
              }
            }
            .testTag("production_line_chart_canvas"),
      ) {
        val padX = 12.dp.toPx()
        val padY = 14.dp.toPx()
        val chartW = (size.width - padX * 2f).coerceAtLeast(1f)
        val chartH = (size.height - padY * 2f).coerceAtLeast(1f)

        for (i in 0..3) {
          val y = padY + chartH * (i / 3f)
          drawLine(gridColor, Offset(padX, y), Offset(padX + chartW, y), strokeWidth = 1.dp.toPx())
        }

        val stepX = if (points.size > 1) chartW / (points.size - 1) else 0f
        val selX = padX + safeIdx * stepX
        drawLine(
          color = EmeraldEco.copy(alpha = 0.45f),
          start = Offset(selX, padY),
          end = Offset(selX, padY + chartH),
          strokeWidth = 1.2.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
        )

        plottedSeries.forEach { s ->
          val path = Path()
          val fillPath = Path()
          points.forEachIndexed { idx, pt ->
            val x = padX + idx * stepX
            val ratio = ((pt.valueFor(s) / maxValue) * progress.value).coerceIn(0f, 1f)
            val y = padY + chartH * (1f - ratio)
            if (idx == 0) {
              path.moveTo(x, y)
              fillPath.moveTo(x, padY + chartH)
              fillPath.lineTo(x, y)
            } else {
              path.lineTo(x, y)
              fillPath.lineTo(x, y)
            }
          }
          if (plottedSeries.size == 1) {
            fillPath.lineTo(padX + (points.size - 1) * stepX, padY + chartH)
            fillPath.close()
            drawPath(
              path = fillPath,
              brush = Brush.verticalGradient(listOf(s.color.copy(alpha = 0.30f), Color.Transparent)),
            )
          }
          drawPath(
            path = path,
            color = s.color,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          // Dot markers
          points.forEachIndexed { idx, pt ->
            val x = padX + idx * stepX
            val ratio = ((pt.valueFor(s) / maxValue) * progress.value).coerceIn(0f, 1f)
            val y = padY + chartH * (1f - ratio)
            val isSel = idx == safeIdx
            drawCircle(
              color = s.color,
              radius = if (isSel) 5.5.dp.toPx() else 3.dp.toPx(),
              center = Offset(x, y),
            )
            if (isSel) {
              drawCircle(color = Color.White, radius = 2.4.dp.toPx(), center = Offset(x, y))
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      plottedSeries.forEach { s ->
        LegendDotLabel(
          color = s.color,
          label = "${s.shortLabelFa}: ${formatTwoDec(activePoint.valueFor(s))} م.ت",
        )
      }
    }
  }
}

@Composable
private fun ValueChainDonutChartCard(
  slices: List<ValueChainSlice>,
  activeSeries: ProductionSeriesId,
  onSelectSeries: (ProductionSeriesId) -> Unit,
  animateCharts: Boolean,
) {
  val totalLatest = remember(slices) { slices.sumOf { it.latestMt.toDouble() }.toFloat().coerceAtLeast(1f) }
  val sweepProgress = remember { Animatable(if (animateCharts) 0f else 1f) }
  LaunchedEffect(animateCharts) {
    if (animateCharts) {
      sweepProgress.snapTo(0f)
      sweepProgress.animateTo(1f, tween(800))
    } else {
      sweepProgress.snapTo(1f)
    }
  }

  Elevated3DBevelCard(
    accentColor = ChadormaluAmber,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.testTag("production_donut_chart_card"),
  ) {
    Text(
      text = "سهم وزنی محصولات در سال ۱۴۰۴ (معدن تا فولاد)",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = "برای فیلتر کردن کل نمودارها، بخش‌های حلقه یا برچسب محصولات را لمس کنید",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(Modifier.height(6.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier.size(152.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier =
            Modifier
              .fillMaxSize()
              .pointerInput(slices) {
                detectTapGestures { offset ->
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val dx = offset.x - cx
                  val dy = offset.y - cy
                  val dist = sqrt(dx * dx + dy * dy)
                  if (dist < size.width * 0.22f || dist > size.width * 0.52f) return@detectTapGestures
                  var angle = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() + 90f
                  if (angle < 0f) angle += 360f
                  var cursor = 0f
                  for (slice in slices) {
                    val sweep = (slice.latestMt / totalLatest) * 360f
                    if (angle in cursor..(cursor + sweep)) {
                      onSelectSeries(slice.id)
                      break
                    }
                    cursor += sweep
                  }
                }
              }
              .testTag("production_donut_canvas"),
        ) {
          val strokeW = 24.dp.toPx()
          val inset = strokeW / 2f + 4.dp.toPx()
          val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
          var startAngle = -90f
          slices.forEach { slice ->
            val rawSweep = (slice.latestMt / totalLatest) * 360f
            val sweep = (rawSweep * sweepProgress.value - 2.2f).coerceAtLeast(1f)
            val isHighlighted = activeSeries == ProductionSeriesId.ALL || activeSeries == slice.id
            drawArc(
              color = if (isHighlighted) slice.color else slice.color.copy(alpha = 0.28f),
              startAngle = startAngle,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = Offset(inset, inset),
              size = arcSize,
              style = Stroke(width = if (activeSeries == slice.id) strokeW + 5.dp.toPx() else strokeW, cap = StrokeCap.Butt),
            )
            startAngle += rawSweep
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "${formatOneDec(totalLatest)} م.ت",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "مجموع وزنی",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        slices.forEach { slice ->
          val pct = ((slice.latestMt / totalLatest) * 100f).roundToInt()
          val isActive = activeSeries == slice.id
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isActive) slice.color.copy(alpha = 0.16f) else Color.Transparent,
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .minimumInteractiveComponentSize()
                .clickable { onSelectSeries(slice.id) }
                .padding(horizontal = 6.dp, vertical = 4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(modifier = Modifier.size(10.dp).background(slice.color, CircleShape))
                Text(
                  text = slice.labelFa,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                )
              }
              Text(
                text = "${formatOneDec(slice.latestMt)} م.ت ($pct٪)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDotLabel(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
    Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

private fun formatOneDec(value: Float): String = String.format(java.util.Locale.US, "%.1f", value)
private fun formatTwoDec(value: Float): String = String.format(java.util.Locale.US, "%.2f", value)
