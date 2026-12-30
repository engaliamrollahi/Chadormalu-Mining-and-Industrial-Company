package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.SolarSunGold

/**
 * دسته‌بندی محصولات اصلی زنجیره ارزش معدن تا فولاد در مجتمع معدنی و صنعتی چادرملو
 */
enum class ProductionSeriesId(
  val titleFa: String,
  val shortLabelFa: String,
  val unitFa: String,
  val nominalCapacity: Float,
  val color: Color,
  val descriptionFa: String,
) {
  ALL(
    titleFa = "همه محصولات",
    shortLabelFa = "همه",
    unitFa = "میلیون تن",
    nominalCapacity = 17.55f,
    color = IndustrialCyan,
    descriptionFa = "مقایسه جامع محصولات زنجیره ارزش معدن تا شمش فولادی",
  ),
  CONCENTRATE(
    titleFa = "کنسانتره سنگ‌آهن",
    shortLabelFa = "کنسانتره",
    unitFa = "میلیون تن",
    nominalCapacity = 10.50f,
    color = IndustrialCyan,
    descriptionFa = "خوراک اصلی واحدهای گندله‌سازی از ۵ خط فراوری مجتمع معدنی چادرملو",
  ),
  PELLET(
    titleFa = "گندله سنگ‌آهن",
    shortLabelFa = "گندله",
    unitFa = "میلیون تن",
    nominalCapacity = 3.40f,
    color = ChadormaluAmber,
    descriptionFa = "محصول کارخانه گندله‌سازی اردکان برای تأمین خوراک کوره احیا مستقیم",
  ),
  DRI(
    titleFa = "آهن اسفنجی (DRI)",
    shortLabelFa = "آهن اسفنجی",
    unitFa = "میلیون تن",
    nominalCapacity = 1.55f,
    color = EmeraldEco,
    descriptionFa = "محصول واحد احیا مستقیم به روش میدریکس (Midrex) در مجتمع صنعتی اردکان",
  ),
  STEEL_BILLET(
    titleFa = "شمش فولادی (بیلت/بلوم)",
    shortLabelFa = "شمش فولادی",
    unitFa = "میلیون تن",
    nominalCapacity = 1.00f,
    color = IronTerracotta,
    descriptionFa = "تولید کوره قوس الکتریکی و ریخته‌گری مداوم فولادسازی چادرملو در اردکان",
  ),
  CRUSHED_ORE(
    titleFa = "سنگ‌آهن دانه‌بندی",
    shortLabelFa = "دانه‌بندی",
    unitFa = "میلیون تن",
    nominalCapacity = 1.20f,
    color = SolarSunGold,
    descriptionFa = "سنگ‌آهن خردشده و دانه‌بندی‌شده مناسب کوره‌های بلند و مصارف صنعتی",
  ),
}

/**
 * یک نقطه سالانه در سری زمانی تولید (مقادیر به میلیون تن، برق به هزار مگاوات‌ساعت)
 */
data class AnnualProductionPoint(
  val jalaliYear: Int,
  val concentrateMt: Float,
  val crushedOreMt: Float,
  val pelletMt: Float,
  val driMt: Float,
  val steelBilletMt: Float,
  val powerGwh: Float,
) {
  val totalSolidMt: Float
    get() = concentrateMt + crushedOreMt + pelletMt + driMt + steelBilletMt

  fun valueFor(series: ProductionSeriesId): Float =
    when (series) {
      ProductionSeriesId.ALL -> totalSolidMt
      ProductionSeriesId.CONCENTRATE -> concentrateMt
      ProductionSeriesId.PELLET -> pelletMt
      ProductionSeriesId.DRI -> driMt
      ProductionSeriesId.STEEL_BILLET -> steelBilletMt
      ProductionSeriesId.CRUSHED_ORE -> crushedOreMt
    }
}

data class ValueChainSlice(
  val id: ProductionSeriesId,
  val labelFa: String,
  val nominalMt: Float,
  val latestMt: Float,
  val color: Color,
)

/**
 * مخزن آمار ظرفیت اسمی و روند سالانه محصولات چادرملو (کچاد).
 * توجه شفافیت: ظرفیت‌های اسمی بر اساس اطلاعات عمومی منتشرشده بوده و ارقام سالانه
 * جهت نمایش روند بصری و مقایسه‌ای تقریبی هستند؛ برای ارقام رسمی حسابرسی‌شده به codal.ir مراجعه کنید.
 */
object ProductionStatsRepository {

  const val OFFICIAL_CODAL_URL = "https://codal.ir"
  const val OFFICIAL_SITE_URL = "https://www.chadormalu.com"

  val disclaimerFa: String =
    "توجه: ظرفیت‌های اسمی برگرفته از اطلاعات عمومی معرفی مجتمع چادرملو است و سری سالانه (۱۳۹۸ تا ۱۴۰۴) برای نمایش روند بصری و مقایسه‌ای تقریبی ارائه شده است. برای آمار رسمی و حسابرسی‌شده ماهانه/سالانه به سامانه کدال (codal.ir) مراجعه نمایید."

  val filterSeries: List<ProductionSeriesId> =
    listOf(
      ProductionSeriesId.ALL,
      ProductionSeriesId.CONCENTRATE,
      ProductionSeriesId.PELLET,
      ProductionSeriesId.DRI,
      ProductionSeriesId.STEEL_BILLET,
      ProductionSeriesId.CRUSHED_ORE,
    )

  val individualSeries: List<ProductionSeriesId> =
    listOf(
      ProductionSeriesId.CONCENTRATE,
      ProductionSeriesId.PELLET,
      ProductionSeriesId.DRI,
      ProductionSeriesId.STEEL_BILLET,
      ProductionSeriesId.CRUSHED_ORE,
    )

  val annualSeries: List<AnnualProductionPoint> =
    listOf(
      AnnualProductionPoint(
        jalaliYear = 1398,
        concentrateMt = 9.45f,
        crushedOreMt = 1.05f,
        pelletMt = 3.05f,
        driMt = 1.28f,
        steelBilletMt = 0.84f,
        powerGwh = 2480f,
      ),
      AnnualProductionPoint(
        jalaliYear = 1399,
        concentrateMt = 9.72f,
        crushedOreMt = 1.08f,
        pelletMt = 3.18f,
        driMt = 1.36f,
        steelBilletMt = 0.90f,
        powerGwh = 2620f,
      ),
      AnnualProductionPoint(
        jalaliYear = 1400,
        concentrateMt = 9.58f,
        crushedOreMt = 0.96f,
        pelletMt = 3.12f,
        driMt = 1.31f,
        steelBilletMt = 0.86f,
        powerGwh = 2590f,
      ),
      AnnualProductionPoint(
        jalaliYear = 1401,
        concentrateMt = 9.85f,
        crushedOreMt = 1.02f,
        pelletMt = 3.24f,
        driMt = 1.40f,
        steelBilletMt = 0.93f,
        powerGwh = 2780f,
      ),
      AnnualProductionPoint(
        jalaliYear = 1402,
        concentrateMt = 10.02f,
        crushedOreMt = 1.10f,
        pelletMt = 3.31f,
        driMt = 1.46f,
        steelBilletMt = 0.97f,
        powerGwh = 2910f,
      ),
      AnnualProductionPoint(
        jalaliYear = 1403,
        concentrateMt = 10.18f,
        crushedOreMt = 1.12f,
        pelletMt = 3.35f,
        driMt = 1.50f,
        steelBilletMt = 0.99f,
        powerGwh = 3040f,
      ),
      AnnualProductionPoint(
        jalaliYear = 1404,
        concentrateMt = 10.30f,
        crushedOreMt = 1.14f,
        pelletMt = 3.38f,
        driMt = 1.53f,
        steelBilletMt = 1.01f,
        powerGwh = 3190f,
      ),
    )

  fun latestPoint(): AnnualProductionPoint = annualSeries.last()

  fun previousPoint(): AnnualProductionPoint = annualSeries[annualSeries.size - 2]

  fun yoyGrowthPercent(series: ProductionSeriesId): Float {
    val prev = previousPoint().valueFor(series)
    val curr = latestPoint().valueFor(series)
    if (prev <= 0f) return 0f
    return ((curr - prev) / prev) * 100f
  }

  fun capacityUtilizationPercent(series: ProductionSeriesId): Float {
    val cap =
      if (series == ProductionSeriesId.ALL) individualSeries.sumOf { it.nominalCapacity.toDouble() }.toFloat()
      else series.nominalCapacity
    if (cap <= 0f) return 0f
    return (latestPoint().valueFor(series) / cap) * 100f
  }

  fun totalNominalSolidMt(): Float =
    individualSeries.sumOf { it.nominalCapacity.toDouble() }.toFloat()

  fun valueChainSlices(): List<ValueChainSlice> {
    val latest = latestPoint()
    return individualSeries.map { series ->
      ValueChainSlice(
        id = series,
        labelFa = series.shortLabelFa,
        nominalMt = series.nominalCapacity,
        latestMt = latest.valueFor(series),
        color = series.color,
      )
    }
  }
}
