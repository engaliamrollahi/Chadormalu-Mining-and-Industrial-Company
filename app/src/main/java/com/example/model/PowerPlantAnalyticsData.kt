package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

enum class PowerPlantFilter(val titleFa: String, val titleEn: String) {
  ALL("هر دو نیروگاه (۵۰۲ MW)", "All Plants (502 MW)"),
  SOLAR("خورشیدی امید (۱۰ MW)", "Omid Solar (10 MW)"),
  COMBINED_CYCLE("سیکل ترکیبی سرو (۴۹۲ MW)", "Sarv CCPP (492 MW)"),
}

data class PlantShowcaseInfoCard(
  val id: String,
  val titleFa: String,
  val titleEn: String,
  val subtitleFa: String,
  val subtitleEn: String,
  val badgeFa: String,
  val badgeEn: String,
  val locationFa: String,
  val locationEn: String,
  val ratedCapacityMw: Double,
  val annualGenerationLabelFa: String,
  val annualGenerationLabelEn: String,
  val efficiencyLabel: String,
  val highlights: List<MetricSpec>,
  val engineeringSummaryFa: String,
  val engineeringSummaryEn: String,
  @DrawableRes val imageRes: Int,
  val accentColor: Color,
  val route: AppSectionRoute,
)

data class HourlyGenerationPoint(
  val hour: Int,
  val label: String,
  val solarMw: Float,
  val ccppMw: Float,
  val ambientTempC: Int,
)

data class MonthlyGenerationPoint(
  val monthIndex: Int,
  val monthFa: String,
  val monthEn: String,
  val solarMwh: Float,
  val ccppGwh: Float,
  val solarCapacityFactorPct: Int,
  val ccppAvailabilityPct: Int,
  val avgTempC: Int,
)

data class CapacitySlice(
  val id: String,
  val titleFa: String,
  val titleEn: String,
  val capacityMw: Float,
  val color: Color,
)

object PowerPlantAnalyticsRepository {

  val plantInfoCards: List<PlantShowcaseInfoCard> =
    listOf(
      PlantShowcaseInfoCard(
        id = "solar_omid",
        titleFa = "نیروگاه خورشیدی امید چادرملو",
        titleEn = "Chadormalu Omid Solar Power Plant",
        subtitleFa = "انرژی پاک فتوولتائیک با ردیاب تک‌محوره DEGER در مسیر فولاد سبز",
        subtitleEn = "Single-Axis DEGER Tracker PV Facility Supporting Green Steel",
        badgeFa = "۱۰ مگاوات • راندمان ۲۲٪",
        badgeEn = "10 MW • 22% Efficiency",
        locationFa = "استان یزد • سایت ۳۰ هکتاری اردکان (+ طرح‌های خضرآباد و بهاباد)",
        locationEn = "Yazd • Ardakan 30-Hectare Site (+ Khezrabad & Bahabad)",
        ratedCapacityMw = 10.0,
        annualGenerationLabelFa = "۲۱.۵ گیگاوات‌ساعت / سال",
        annualGenerationLabelEn = "21.5 GWh / Year",
        efficiencyLabel = "۲۲٪ (پنل‌های Half-Cell + ترکر MLD)",
        highlights =
          listOf(
            MetricSpec("ظرفیت نامی", "۱۰", "مگاوات AC"),
            MetricSpec("تعداد پنل‌ها", "۲۸٬۶۸۴", "Half-Cell"),
            MetricSpec("اینورتر KACO", "۲۰۲", "مدل 60.0TL3"),
            MetricSpec("کمباینرباکس", "۵۰", "باکس ACCB"),
            MetricSpec("پست کمپکت", "۵ × ۲.۵", "MVA (20kV)"),
            MetricSpec("ردیاب خورشیدی", "۴۰۳", "موتور DEGER"),
          ),
        engineeringSummaryFa =
          "در بهمن ۱۳۹۹ سنکرون شد. شامل ۲۰۲ لاین پنل مونوکریستال روی ردیاب تک‌محوره شرق‌به‌غرب (۰ تا ۱۰۵ درجه) با سنسور نور MLD و حفاظت باد D100 (موقعیت امن ۵۵ درجه)، ۲۳۴ کیلومتر کابل DC و سامانه شستشوی رباتیک سولارواش روی تراکتور ۴۷۵ برای حفظ حداکثر بازده در اقلیم کویری.",
        engineeringSummaryEn =
          "Grid-synchronized in Feb 2021 with 202 tracker rows (0°–105°), MLD irradiance sensors, D100 wind protection (55° stow), 234 km HIS DC cabling, and automated 6-jack SolarWash maintenance.",
        imageRes = R.drawable.img_solar_power_plant,
        accentColor = SolarSunGold,
        route = AppSectionRoute.SOLAR_POWER_PLANT,
      ),
      PlantShowcaseInfoCard(
        id = "ccpp_sarv",
        titleFa = "نیروگاه سیکل ترکیبی سرو چادرملو",
        titleEn = "Chadormalu Sarv Combined Cycle Plant",
        subtitleFa = "تولید پایدار برق مجتمع معدنی و فولادسازی با خنک‌کن خشک ACC",
        subtitleEn = "Baseload Power Generation with Water-Saving ACC Cooling",
        badgeFa = "۴۹۲ مگاوات ISO • راندمان ۵۶٪",
        badgeEn = "492 MW ISO • 56% Efficiency",
        locationFa = "کیلومتر ۲۵ جاده اردکان - نائین (مساحت ۱۰۰ هکتار)",
        locationEn = "Km 25 Ardakan-Naein Rd (100-Hectare Site)",
        ratedCapacityMw = 492.0,
        annualGenerationLabelFa = "۳٬۶۱۸ گیگاوات‌ساعت / سال",
        annualGenerationLabelEn = "3,618 GWh / Year",
        efficiencyLabel = "۵۶٪ (برایتون گازی + بازیاب بخار HRSG)",
        highlights =
          listOf(
            MetricSpec("ظرفیت نامی ISO", "۴۹۲", "مگاوات کل"),
            MetricSpec("واحدهای گازی", "۲ × ۱۶۶", "MW (SGT5/V94.2)"),
            MetricSpec("واحد بخار", "۱ × ۱۶۰", "MW (۳۰۰۰ rpm)"),
            MetricSpec("بویلر بازیاب", "۲ دستگاه", "HRSG + Duct Burner"),
            MetricSpec("کندانسور", "ACC", "هواخنک کم‌آب"),
            MetricSpec("طرح توسعه", "۵۴۶ MW", "پشتیبانی اردکان"),
          ),
        engineeringSummaryFa =
          "از ۲ توربین گاز ۱۶۶ مگاواتی (حداکثر مکانیکی ۱۷۳ MW)، ۲ بویلر بازیاب HRSG و ۱ توربین بخار ۱۶۰ مگاواتی تشکیل شده است. با استفاده از کندانسور هوایی ACC مصرف آب به حداقل رسیده و کنترل IGV (۱۰۲ تا ۱۴۲ درجه)، احتراق Premix کم‌آلاینده و پایش VM600 پایداری کامل فرکانس و توان شبکه را تضمین می‌کند.",
        engineeringSummaryEn =
          "Combines two 166 MW gas turbines, two HRSG heat-recovery boilers, and one 160 MW steam turbine with dry ACC condensers, Premix low-NOx combustion, and VM600 vibration protection.",
        imageRes = R.drawable.img_combined_cycle_plant,
        accentColor = MapnaCyan,
        route = AppSectionRoute.COMBINED_CYCLE_POWER_PLANT,
      ),
    )

  /** Typical 24-hour generation profile for Chadormalu Ardakan site (clear spring/autumn day). */
  val hourlyCurve24h: List<HourlyGenerationPoint> =
    listOf(
      HourlyGenerationPoint(0, "00", 0.0f, 442f, 18),
      HourlyGenerationPoint(2, "02", 0.0f, 438f, 16),
      HourlyGenerationPoint(4, "04", 0.0f, 435f, 15),
      HourlyGenerationPoint(6, "06", 1.1f, 446f, 17),
      HourlyGenerationPoint(8, "08", 5.8f, 464f, 22),
      HourlyGenerationPoint(10, "10", 8.6f, 470f, 27),
      HourlyGenerationPoint(12, "12", 9.3f, 466f, 32),
      HourlyGenerationPoint(14, "14", 9.1f, 460f, 34),
      HourlyGenerationPoint(16, "16", 7.4f, 462f, 31),
      HourlyGenerationPoint(18, "18", 2.3f, 472f, 26),
      HourlyGenerationPoint(20, "20", 0.0f, 468f, 22),
      HourlyGenerationPoint(22, "22", 0.0f, 452f, 19),
    )

  /** 12 Persian calendar months comparing Solar (MWh) vs Combined Cycle (GWh). */
  val monthlyProfile12m: List<MonthlyGenerationPoint> =
    listOf(
      MonthlyGenerationPoint(0, "فرو", "Far", 1890f, 308f, 26, 94, 21),
      MonthlyGenerationPoint(1, "ارد", "Ord", 2140f, 312f, 29, 95, 25),
      MonthlyGenerationPoint(2, "خرد", "Kho", 2290f, 304f, 31, 93, 31),
      MonthlyGenerationPoint(3, "تیر", "Tir", 2260f, 292f, 30, 91, 37),
      MonthlyGenerationPoint(4, "مرد", "Mor", 2180f, 294f, 29, 91, 36),
      MonthlyGenerationPoint(5, "شهر", "Sha", 2090f, 302f, 28, 93, 30),
      MonthlyGenerationPoint(6, "مهر", "Meh", 1840f, 310f, 25, 95, 23),
      MonthlyGenerationPoint(7, "آبا", "Aba", 1560f, 306f, 22, 94, 16),
      MonthlyGenerationPoint(8, "آذر", "Aza", 1290f, 300f, 18, 93, 10),
      MonthlyGenerationPoint(9, "دی", "Dey", 1220f, 296f, 17, 92, 8),
      MonthlyGenerationPoint(10, "بهم", "Bah", 1360f, 298f, 19, 93, 11),
      MonthlyGenerationPoint(11, "اسف", "Esf", 1640f, 302f, 23, 94, 16),
    )

  val capacityBreakdownSlices: List<CapacitySlice> =
    listOf(
      CapacitySlice("gt1", "توربین گاز ۱ سرو", "Sarv Gas Turbine 1", 166f, MapnaCyan),
      CapacitySlice("gt2", "توربین گاز ۲ سرو", "Sarv Gas Turbine 2", 166f, Color(0xFF0284C7)),
      CapacitySlice("st1", "توربین بخار سرو", "Sarv Steam Turbine", 160f, EmeraldEco),
      CapacitySlice("sol", "نیروگاه خورشیدی امید", "Omid Solar PV", 10f, SolarSunGold),
    )

  val efficiencyBenchmarks: List<Triple<String, Float, Color>> =
    listOf(
      Triple("سیکل ترکیبی سرو (گاز + بخار HRSG)", 0.56f, MapnaCyan),
      Triple("توربین گاز چرخه ساده (مقایسه مرجع)", 0.35f, ChadormaluAmber),
      Triple("راندمان سیستم خورشیدی امید (ترکر + پنل)", 0.22f, SolarSunGold),
      Triple("ضریب دسترسی سالانه بلوک نیروگاهی", 0.93f, EmeraldEco),
    )
}
