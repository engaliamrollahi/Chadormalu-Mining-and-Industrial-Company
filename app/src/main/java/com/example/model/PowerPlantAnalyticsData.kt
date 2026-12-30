package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

enum class PowerPlantFilter(val titleFa: String, val titleEn: String) {
  ALL("همه نیروگاه‌ها (۶۲۲ MW)", "All Plants (622 MW)"),
  SOLAR("سبد خورشیدی (۱۳۰ MW)", "Solar Portfolio (130 MW)"),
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
  val mapPin: GoogleMapPin? = null,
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
        titleFa = "نیروگاه خورشیدی اول: امید (شهید فخری‌زاده)",
        titleEn = "Solar 1: Chadormalu Omid (Tracker)",
        subtitleFa = "انرژی پاک فتوولتائیک با ردیاب تک‌محوره DEGER در ۳۰ هکتار اردکان",
        subtitleEn = "Single-Axis DEGER Tracker PV Facility (Ardakan)",
        badgeFa = "۱۰ مگاوات ترکردار • بهمن ۱۳۹۹",
        badgeEn = "10 MW Tracker • Feb 2021",
        locationFa = SolarPlantsPortfolioRepository.omidMapPin.addressFa,
        locationEn = "Km 25 Ardakan-Naein Rd • 30 Hectares",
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
          "در بهمن ۱۳۹۹ سنکرون شد. شامل ۲۰۲ لاین پنل مونوکریستال روی ردیاب تک‌محوره شرق‌به‌غرب (۰ تا ۱۰۵ درجه) با سنسور نور MLD، حفاظت باد ۵۵ درجه، ۲۳۴ کیلومتر کابل DC و سامانه شستشوی رباتیک سولارواش روی تراکتور ۴۷۵.",
        engineeringSummaryEn =
          "Synchronized in Feb 2021 with 202 tracker rows (0°–105°), MLD sensors, D100 wind stow (55°), 234 km DC cabling, and automated 6-jack SolarWash robot.",
        imageRes = R.drawable.img_solar_power_plant,
        accentColor = SolarSunGold,
        route = AppSectionRoute.SOLAR_POWER_PLANT,
        mapPin = SolarPlantsPortfolioRepository.omidMapPin,
      ),
      PlantShowcaseInfoCard(
        id = "solar_parto",
        titleFa = "نیروگاه خورشیدی دوم: پرتو (امید ۲)",
        titleEn = "Solar 2: Parto / Omid 2 (Fixed-Tilt)",
        subtitleFa = "پایه ثابت نسل جدید با پنل‌های ۶۷۰ واتی در ۱۵ هکتار اردکان",
        subtitleEn = "10 MW Fixed-Tilt 670W PV Facility (Ardakan)",
        badgeFa = "۱۰ مگاوات پایه ثابت • شهریور ۱۴۰۳",
        badgeEn = "10 MW Fixed • Sep 2024",
        locationFa = SolarPlantsPortfolioRepository.partoMapPin.addressFa,
        locationEn = "Adjacent to Chadormalu Ardakan Complex • 15 Ha",
        ratedCapacityMw = 10.0,
        annualGenerationLabelFa = "۲۱.۸ گیگاوات‌ساعت / سال",
        annualGenerationLabelEn = "21.8 GWh / Year",
        efficiencyLabel = "بهره‌وری سطح ۱۵ هکتار با پنل ۶۷۰W",
        highlights =
          listOf(
            MetricSpec("ظرفیت نامی", "۱۰", "مگاوات AC"),
            MetricSpec("پنل ۶۷۰W", "۱۴٬۹۳۰", "ماژول"),
            MetricSpec("اینورتر", "۸۰", "۱۲۵ کیلووات"),
            MetricSpec("کمباینرباکس", "۴۰", "باکس DC"),
            MetricSpec("پست و کلیدخانه", "۴ + ۱", "۲۰ کیلوولت"),
            MetricSpec("مجری طرح", "CPG Pars", "۲٬۳۰۰B ریال"),
          ),
        engineeringSummaryFa =
          "در شهریور ۱۴۰۳ توسط سی‌پی‌جی پارس با ۱۴٬۹۳۰ پنل ۶۷۰ واتی، ۸۰ اینورتر ۱۲۵ کیلوواتی، ۴۰ کمباینرباکس و ۴ پست به همراه ۱ کلیدخانه ۲۰ کیلوولت با سرمایه‌گذاری ۲٬۳۰۰ میلیارد ریال به بهره‌برداری رسید.",
        engineeringSummaryEn =
          "Commissioned Sep 2024 by CPG Pars with 14,930 × 670W modules, 80 × 125kW inverters, 40 combiner boxes, and 4 substations + 20kV switchgear.",
        imageRes = R.drawable.img_solar_parto,
        accentColor = IndustrialCyan,
        route = AppSectionRoute.SOLAR_POWER_PLANT,
        mapPin = SolarPlantsPortfolioRepository.partoMapPin,
      ),
      PlantShowcaseInfoCard(
        id = "solar_bahabad",
        titleFa = "نیروگاه خورشیدی سوم: فروزان بهاباد",
        titleEn = "Solar 3: Forouzan Bahabad (Fixed-Tilt)",
        subtitleFa = "پشتیبانی انرژی پاک و پایداری شبکه شرق استان یزد (شهرستان بهاباد)",
        subtitleEn = "10 MW Fixed-Tilt Grid Support (Bahabad, Yazd)",
        badgeFa = "۱۰ مگاوات پایه ثابت • بهمن ۱۴۰۳",
        badgeEn = "10 MW Fixed • Feb 2025",
        locationFa = SolarPlantsPortfolioRepository.bahabadMapPin.addressFa,
        locationEn = "Bahabad County, Yazd • 15 Hectares",
        ratedCapacityMw = 10.0,
        annualGenerationLabelFa = "۲۱ گیگاوات‌ساعت / سال",
        annualGenerationLabelEn = "21 GWh / Year",
        efficiencyLabel = "تابش بالای شرق یزد بدون مصرف آب",
        highlights =
          listOf(
            MetricSpec("ظرفیت نامی", "۱۰", "مگاوات AC"),
            MetricSpec("مساحت سایت", "۱۵", "هکتار"),
            MetricSpec("تاریخ افتتاح", "بهمن ۱۴۰۳", "سومین خورشیدی"),
            MetricSpec("سرمایه‌گذاری", "۲٬۲۰۰", "میلیارد ریال"),
            MetricSpec("شبکه هدف", "۲۰ kV", "شرق استان یزد"),
            MetricSpec("صرفه‌جویی کربن", "۱۲.۵K", "تن CO₂ / سال"),
          ),
        engineeringSummaryFa =
          "سومین نیروگاه خورشیدی ۱۰ مگاواتی چادرملو در شرق استان یزد (بهاباد) که با سرمایه‌گذاری ۲٬۲۰۰ میلیارد ریال به شبکه ۲۰ کیلوولت منطقه متصل شده و پایداری ولتاژ در پیک تابستان را تقویت می‌کند.",
        engineeringSummaryEn =
          "Inaugurated Feb 2025 on 15 ha in Bahabad with 2,200B IRR investment to strengthen eastern Yazd 20kV grid voltage and clean supply.",
        imageRes = R.drawable.img_solar_bahabad,
        accentColor = EmeraldEco,
        route = AppSectionRoute.SOLAR_POWER_PLANT,
        mapPin = SolarPlantsPortfolioRepository.bahabadMapPin,
      ),
      PlantShowcaseInfoCard(
        id = "solar_khezrabad",
        titleFa = "نیروگاه خورشیدی چهارم: طرح کلان خضرآباد",
        titleEn = "Solar 4: Khezrabad Ashkezar (100 MW)",
        subtitleFa = "بزرگ‌ترین نیروگاه خورشیدی چادرملو در ۲ فاز (۴۰ MW + ۶۰ MW)",
        subtitleEn = "100 MW Utility-Scale Solar Project (Phase 1+2)",
        badgeFa = "۱۰۰ مگاوات • ۴۰ MW + ۶۰ MW",
        badgeEn = "100 MW • 40 + 60 MW",
        locationFa = SolarPlantsPortfolioRepository.khezrabadMapPin.addressFa,
        locationEn = "Khezrabad Plain, Ashkezar, Yazd • ~140 Ha",
        ratedCapacityMw = 100.0,
        annualGenerationLabelFa = "۲۰۰+ گیگاوات‌ساعت / سال",
        annualGenerationLabelEn = "200+ GWh / Year",
        efficiencyLabel = "پنل‌های ۶۶۵W+ • ~۳۷۵ اینورتر ۱۶۵kW",
        highlights =
          listOf(
            MetricSpec("ظرفیت کل طرح", "۱۰۰", "مگاوات"),
            MetricSpec("فاز اول", "۴۰ MW", "در مدار تولید"),
            MetricSpec("فاز دوم توسعه", "۶۰ MW", "تکمیل مگاواحد"),
            MetricSpec("مساحت دشت", "~۱۴۰", "هکتار"),
            MetricSpec("سرمایه EPCF", "۵۰M €", "۷٬۵۰۰ میلیارد ت"),
            MetricSpec("کاهش CO₂", "۱۲۰K", "تن در سال"),
          ),
        engineeringSummaryFa =
          "مگاپروژه ۱۰۰ مگاواتی خضرآباد اشکذر (فاز اول ۴۰ مگاواتی و فاز دوم ۶۰ مگاواتی) در مساحت حدود ۱۴۰ هکتار با پنل‌های نسل جدید ۶۶۵W+ و ۳۷۵ اینورتر ۱۶۵ کیلوواتی جهت تولید فولاد سبز چادرملو.",
        engineeringSummaryEn =
          "100 MW mega-solar facility in Ashkezar (40 MW Phase 1 + 60 MW Phase 2) over ~140 ha with 665W+ modules and ~375 × 165kW inverters.",
        imageRes = R.drawable.img_solar_khezrabad,
        accentColor = IronTerracotta,
        route = AppSectionRoute.SOLAR_POWER_PLANT,
        mapPin = SolarPlantsPortfolioRepository.khezrabadMapPin,
      ),
      PlantShowcaseInfoCard(
        id = "ccpp_sarv",
        titleFa = "نیروگاه سیکل ترکیبی سرو چادرملو",
        titleEn = "Chadormalu Sarv Combined Cycle Plant",
        subtitleFa = "تولید پایدار برق مجتمع معدنی و فولادسازی با خنک‌کن خشک ACC",
        subtitleEn = "Baseload Power Generation with Water-Saving ACC Cooling",
        badgeFa = "۴۹۲ مگاوات ISO • راندمان ۵۶٪",
        badgeEn = "492 MW ISO • 56% Efficiency",
        locationFa = IndustrialCompaniesRepository.sarvCcppPin.addressFa,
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
          "از ۲ توربین گاز ۱۶۶ مگاواتی (حداکثر مکانیکی ۱۷۳ MW)، ۲ بویلر بازیاب HRSG و ۱ توربین بخار ۱۶۰ مگاواتی تشکیل شده است. با استفاده از کندانسور هوایی ACC مصرف آب به حداقل رسیده و پایداری کامل شبکه مجتمع تضمین می‌شود.",
        engineeringSummaryEn =
          "Combines two 166 MW gas turbines, two HRSG heat-recovery boilers, and one 160 MW steam turbine with dry ACC condensers and VM600 protection.",
        imageRes = R.drawable.img_combined_cycle_plant,
        accentColor = IndustrialCyan,
        route = AppSectionRoute.COMBINED_CYCLE_POWER_PLANT,
        mapPin = IndustrialCompaniesRepository.sarvCcppPin,
      ),
    )

  /** Typical 24-hour generation profile for Chadormalu Ardakan site (Omid 10MW reference + Sarv CCPP). */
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

  /** 12 Persian calendar months comparing 10MW Solar Unit (MWh) vs Sarv Combined Cycle (GWh). */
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
      CapacitySlice("gt1", "توربین گاز ۱ سرو", "Sarv Gas Turbine 1", 166f, IndustrialCyan),
      CapacitySlice("gt2", "توربین گاز ۲ سرو", "Sarv Gas Turbine 2", 166f, Color(0xFF0284C7)),
      CapacitySlice("st1", "توربین بخار سرو", "Sarv Steam Turbine", 160f, EmeraldEco),
      CapacitySlice("sol3", "خورشیدی امید+پرتو+بهاباد", "Omid+Parto+Bahabad (3×10 MW)", 30f, SolarSunGold),
      CapacitySlice("khezr", "طرح کلان خضرآباد اشکذر", "Khezrabad Solar (100 MW)", 100f, IronTerracotta),
    )

  val efficiencyBenchmarks: List<Triple<String, Float, Color>> =
    listOf(
      Triple("سیکل ترکیبی سرو (گاز + بخار HRSG)", 0.56f, IndustrialCyan),
      Triple("توربین گاز چرخه ساده (مقایسه مرجع)", 0.35f, ChadormaluAmber),
      Triple("راندمان سیستم خورشیدی امید (ترکر + پنل)", 0.22f, SolarSunGold),
      Triple("ضریب دسترسی سالانه بلوک نیروگاهی", 0.93f, EmeraldEco),
    )
}
