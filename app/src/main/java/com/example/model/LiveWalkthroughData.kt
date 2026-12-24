package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot

enum class WalkthroughStructureKind {
  TURBINE_HALL,
  BUILDING,
  BLUE_SHED,
  SOLAR_BLOCK,
  CYLINDRICAL_TANK,
  THICKENER,
  DOME,
  HRSG_BLOCK,
  FURNACE_TOWER,
  SUBSTATION_SKID,
  CONVEYOR,
  COOLING_BAY,
  LAMP,
  FENCE_POST,
  WEATHER_MAST,
}

enum class WalkthroughDayPhase(val titleFa: String) {
  DAY("روز"),
  SUNSET("غروب"),
  NIGHT("شب"),
}

data class WalkthroughStructure(
  val id: String,
  val kind: WalkthroughStructureKind,
  val x: Float,
  val y: Float,
  val width: Float,
  val depth: Float,
  val height: Float,
  val roofColor: Color,
  val wallColor: Color,
  val accentColor: Color = MapnaCyan,
  val collidable: Boolean = true,
  val label: String? = null,
)

data class WalkthroughRoad(
  val points: List<Pair<Float, Float>>,
  val width: Float,
  val isConcrete: Boolean = false,
)

data class WalkthroughPoi(
  val id: String,
  val titleFa: String,
  val kksCode: String,
  val categoryFa: String,
  val summaryFa: String,
  val specs: List<Pair<String, String>>,
  val safetyTipFa: String,
  val x: Float,
  val y: Float,
  val accentColor: Color = MapnaCyan,
)

data class WalkthroughWorldSpec(
  val id: String,
  val shortTitleFa: String,
  val titleFa: String,
  val subtitleFa: String,
  val badgeText: String,
  val mapPin: GoogleMapPin,
  @DrawableRes val aerialRenderRes: Int,
  val hasExactAerialMatch: Boolean,
  val worldHalfWidth: Float,
  val worldHalfDepth: Float,
  val spawnX: Float,
  val spawnY: Float,
  val vehicleSpawnX: Float,
  val vehicleSpawnY: Float,
  val vehicleNameFa: String,
  val groundBaseColor: Color,
  val groundAccentColor: Color,
  val accentColor: Color,
  val roads: List<WalkthroughRoad>,
  val structures: List<WalkthroughStructure>,
  val pois: List<WalkthroughPoi>,
  val apronRects: List<WalkthroughApron> = emptyList(),
  val defaultLatSpanPerUnit: Double = 0.000018,
  val defaultLngSpanPerUnit: Double = 0.000021,
)

data class WalkthroughApron(
  val x: Float,
  val y: Float,
  val width: Float,
  val depth: Float,
  val color: Color,
)

data class WalkthroughCollisionResult(
  val x: Float,
  val y: Float,
  val collided: Boolean,
)

object LiveWalkthroughRepository {

  private fun solarRows(
    prefix: String,
    startX: Float,
    startY: Float,
    cols: Int,
    rows: Int,
    blockW: Float,
    blockD: Float,
    gapX: Float,
    gapY: Float,
  ): List<WalkthroughStructure> {
    val result = mutableListOf<WalkthroughStructure>()
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        result.add(
          WalkthroughStructure(
            id = "${prefix}_${r}_$c",
            kind = WalkthroughStructureKind.SOLAR_BLOCK,
            x = startX + c * (blockW + gapX),
            y = startY + r * (blockD + gapY),
            width = blockW,
            depth = blockD,
            height = 7f,
            roofColor = Color(0xFF1A3A68),
            wallColor = Color(0xFF475569),
            accentColor = SolarSunGold,
            collidable = true,
          ),
        )
      }
    }
    return result
  }

  private fun lampPosts(prefix: String, coords: List<Pair<Float, Float>>): List<WalkthroughStructure> =
    coords.mapIndexed { idx, (lx, ly) ->
      WalkthroughStructure(
        id = "${prefix}_lamp_$idx",
        kind = WalkthroughStructureKind.LAMP,
        x = lx,
        y = ly,
        width = 4f,
        depth = 4f,
        height = 36f,
        roofColor = Color(0xFFFEF08A),
        wallColor = Color(0xFF64748B),
        accentColor = Color(0xFFFDE047),
        collidable = false,
      )
    }

  private val sarvWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_ccpp_sarv",
      shortTitleFa = "سیکل ترکیبی سرو",
      titleFa = "نیروگاه سیکل ترکیبی سرو (۴۹۲ MW)",
      subtitleFa = "مخازن استوانه‌ای، بلوک‌های گازی/بخار، سوله شمال‌غربی و محوطه پشتیبانی",
      badgeText = "۴۹۲ MW",
      mapPin = IndustrialCompaniesRepository.sarvCcppPin,
      aerialRenderRes = R.drawable.img_aerial3d_sarv_exact_1798137999654,
      hasExactAerialMatch = true,
      worldHalfWidth = 340f,
      worldHalfDepth = 290f,
      spawnX = 72f,
      spawnY = 58f,
      vehicleSpawnX = 112f,
      vehicleSpawnY = 44f,
      vehicleNameFa = "خودرو گشت بهره‌برداری سرو",
      groundBaseColor = Color(0xFFD6C3A5),
      groundAccentColor = Color(0xFFC4AF8E),
      accentColor = MapnaCyan,
      apronRects =
        listOf(
          // Bermed tank compound
          WalkthroughApron(-92f, 44f, 162f, 128f, Color(0xFFBBA584)),
          // Main turbine block concrete pad
          WalkthroughApron(-120f, -158f, 210f, 118f, Color(0xFFCBD5E1)),
          // SE workshop/vehicle yard
          WalkthroughApron(195f, 138f, 150f, 138f, Color(0xFF94A3B8)),
          // Solar edge ground
          WalkthroughApron(228f, -188f, 150f, 132f, Color(0xFFCBB99B)),
        ),
      roads =
        listOf(
          // Main diagonal/corridor access road separating power plant and solar field
          WalkthroughRoad(listOf(-270f to 250f, -110f to 165f, 65f to 75f, 190f to -65f, 300f to -230f), 34f),
          // Internal ring road around tanks and up to turbine block
          WalkthroughRoad(listOf(-185f to 130f, -20f to 118f, 58f to 45f, -35f to -68f, -200f to -78f, -255f to 28f, -185f to 130f), 20f),
          // Access spur to turbine hall
          WalkthroughRoad(listOf(-35f to -68f, 15f to -142f, -155f to -198f), 18f),
          // Yard connector
          WalkthroughRoad(listOf(65f to 75f, 155f to 115f, 200f to 175f), 18f),
        ),
      structures =
        listOf(
          // Dual iconic cylindrical storage tanks (matching exact Google Maps aerial layout)
          WalkthroughStructure(
            id = "sarv_tank_west",
            kind = WalkthroughStructureKind.CYLINDRICAL_TANK,
            x = -126f,
            y = 70f,
            width = 62f,
            depth = 62f,
            height = 46f,
            roofColor = Color(0xFFECE2CE),
            wallColor = Color(0xFFDFD3BC),
            accentColor = ChadormaluAmber,
            label = "مخزن ۱",
          ),
          WalkthroughStructure(
            id = "sarv_tank_east",
            kind = WalkthroughStructureKind.CYLINDRICAL_TANK,
            x = -48f,
            y = 14f,
            width = 62f,
            depth = 62f,
            height = 48f,
            roofColor = Color(0xFFECE2CE),
            wallColor = Color(0xFFDFD3BC),
            accentColor = ChadormaluAmber,
            label = "مخزن ۲",
          ),
          // Main Turbine Hall (V94.2 / Steam hall)
          WalkthroughStructure(
            id = "sarv_turbine_hall",
            kind = WalkthroughStructureKind.TURBINE_HALL,
            x = -168f,
            y = -150f,
            width = 96f,
            depth = 52f,
            height = 54f,
            roofColor = Color(0xFFE2E8F0),
            wallColor = Color(0xFFCBD5E1),
            accentColor = MapnaCyan,
            label = "سالن توربین",
          ),
          // HRSG / Boiler & exhaust stack block
          WalkthroughStructure(
            id = "sarv_hrsg_g11",
            kind = WalkthroughStructureKind.HRSG_BLOCK,
            x = -95f,
            y = -182f,
            width = 48f,
            depth = 38f,
            height = 68f,
            roofColor = Color(0xFF94A3B8),
            wallColor = Color(0xFF64748B),
            accentColor = Color(0xFF38BDF8),
            label = "HRSG G11",
          ),
          WalkthroughStructure(
            id = "sarv_hrsg_g12",
            kind = WalkthroughStructureKind.HRSG_BLOCK,
            x = -34f,
            y = -156f,
            width = 46f,
            depth = 34f,
            height = 62f,
            roofColor = Color(0xFF94A3B8),
            wallColor = Color(0xFF64748B),
            accentColor = Color(0xFF38BDF8),
            label = "HRSG G12",
          ),
          // Blue-roof NW warehouse/workshop shed
          WalkthroughStructure(
            id = "sarv_nw_shed",
            kind = WalkthroughStructureKind.BLUE_SHED,
            x = 8f,
            y = -212f,
            width = 56f,
            depth = 36f,
            height = 34f,
            roofColor = Color(0xFF1D6FC2),
            wallColor = Color(0xFFE2E8F0),
            accentColor = MapnaCyan,
            label = "سوله تأسیسات",
          ),
          // Control / Electrical Building (blue roof small)
          WalkthroughStructure(
            id = "sarv_control_bldg",
            kind = WalkthroughStructureKind.BLUE_SHED,
            x = -80f,
            y = -132f,
            width = 36f,
            depth = 26f,
            height = 24f,
            roofColor = Color(0xFF0284C7),
            wallColor = Color(0xFFF1F5F9),
            accentColor = Color(0xFF22D3EE),
            label = "اتاق فرمان",
          ),
          // Far-west industrial shed
          WalkthroughStructure(
            id = "sarv_west_hall",
            kind = WalkthroughStructureKind.BUILDING,
            x = -258f,
            y = -138f,
            width = 58f,
            depth = 36f,
            height = 30f,
            roofColor = Color(0xFFCBD5E1),
            wallColor = Color(0xFF94A3B8),
            accentColor = EmeraldEco,
          ),
          // SE Support Yard Buildings
          WalkthroughStructure(
            id = "sarv_se_workshop_1",
            kind = WalkthroughStructureKind.BUILDING,
            x = 165f,
            y = 128f,
            width = 48f,
            depth = 28f,
            height = 24f,
            roofColor = Color(0xFF60A5FA),
            wallColor = Color(0xFFE2E8F0),
            accentColor = MapnaCyan,
            label = "کارگاه پشتیبانی",
          ),
          WalkthroughStructure(
            id = "sarv_se_workshop_2",
            kind = WalkthroughStructureKind.BUILDING,
            x = 232f,
            y = 152f,
            width = 44f,
            depth = 26f,
            height = 22f,
            roofColor = Color(0xFFCBD5E1),
            wallColor = Color(0xFF94A3B8),
            accentColor = ChadormaluAmber,
          ),
          WalkthroughStructure(
            id = "sarv_pump_house",
            kind = WalkthroughStructureKind.SUBSTATION_SKID,
            x = -212f,
            y = 86f,
            width = 28f,
            depth = 22f,
            height = 18f,
            roofColor = Color(0xFFE8DCCA),
            wallColor = Color(0xFFD6C5AE),
            accentColor = ChadormaluAmber,
            label = "پمپاژ",
          ),
          // Gatehouse near main corridor
          WalkthroughStructure(
            id = "sarv_gatehouse",
            kind = WalkthroughStructureKind.BUILDING,
            x = 22f,
            y = 18f,
            width = 20f,
            depth = 16f,
            height = 16f,
            roofColor = Color(0xFFE2E8F0),
            wallColor = Color(0xFFCBD5E1),
            accentColor = EmeraldEco,
          ),
        ) +
          // Neighboring solar array corner visible NE across the main road
          solarRows("sarv_adj_pv", 178f, -210f, cols = 4, rows = 3, blockW = 26f, blockD = 12f, gapX = 10f, gapY = 12f) +
          lampPosts(
            "sarv",
            listOf(
              -170f to 118f,
              -10f to 105f,
              46f to 58f,
              125f to 2f,
              178f to -54f,
              -108f to -95f,
              -15f to -110f,
              180f to 108f,
            ),
          ),
      pois =
        listOf(
          WalkthroughPoi(
            id = "poi_sarv_tanks",
            titleFa = "مخازن استوانه‌ای ذخیره سوخت/آب",
            kksCode = "00MBN10BB001 / 00GCA",
            categoryFa = "ذخیره‌سازی",
            summaryFa = "دو مخزن دایره‌ای اصلی در حوضچه حفاظتی (Bund Wall) برای ذخیره سوخت جایگزین (گازوئیل) و آب سرویس نیروگاه سیکل ترکیبی سرو.",
            specs = listOf("چیدمان" to "۲ مخزن در حوضچه ایزوله", "دسترسی" to "رینگ جاده ایمنی داخلی", "پایش" to "سطح‌سنج راداری و شیر اطمینان"),
            safetyTipFa = "در محدوده مخازن رعایت قوانین منطقه پرخطر (Ex)، عدم استفاده از ابزار جرقه‌زا و کنترل دمای حوضچه الزامی است.",
            x = -86f,
            y = 42f,
            accentColor = ChadormaluAmber,
          ),
          WalkthroughPoi(
            id = "poi_sarv_turbine",
            titleFa = "سالن توربین گاز زیمنس V94.2",
            kksCode = "11MBA10AM001",
            categoryFa = "واحد تولید اصلی",
            summaryFa = "قلب نیروگاه سیکل ترکیبی سرو شامل واحدهای گازی ۱۶۶ مگاواتی، سیستم روغن روانکاری و جکینگ (MBV/MKV) و هیدرولیک ۱۶۰ بار.",
            specs = listOf("توان ISO" to "۱۶۶ MW هر واحد گازی", "دور نامی" to "۳۰۰۰ rpm", "دمای اگزوز" to "۵۴۰°C"),
            safetyTipFa = "استفاده از گوشی ایمنی دوبل، کلاه ایمنی و عینک محافظ داخل سالن توربین ضروری است.",
            x = -168f,
            y = -114f,
            accentColor = MapnaCyan,
          ),
          WalkthroughPoi(
            id = "poi_sarv_hrsg",
            titleFa = "بویلر بازیاب (HRSG) و دودکش‌ها",
            kksCode = "11HAD10 / 12HAD10",
            categoryFa = "بازیابی حرارت",
            summaryFa = "تولید بخار پرفشار (HP) و کم‌فشار (LP) از گازهای داغ خروجی توربین گاز جهت تغذیه توربین بخار ۱۶۰ مگاواتی.",
            specs = listOf("نوع" to "دوفشاره با دایورتر دمپر", "پمپ تغذیه" to "BFWP 10LAC", "حفاظت" to "۱۹ تریپ ایمنی فعال"),
            safetyTipFa = "مراقب سطوح داغ، عایق‌های حرارتی و خطوط بخار پرفشار اطراف درام‌ها باشید.",
            x = -64f,
            y = -132f,
            accentColor = Color(0xFF38BDF8),
          ),
          WalkthroughPoi(
            id = "poi_sarv_shed",
            titleFa = "سوله تأسیسات و پشتیبانی فنی",
            kksCode = "00UKA20",
            categoryFa = "کارگاه و انبار",
            summaryFa = "انبار قطعات یدکی حساس، ابزار دقیق، فیلترهای هوای ورودی و تجهیزات تعمیرات اساسی نیروگاه سرو.",
            specs = listOf("سقف" to "آبی صنعتی ضلع شمال‌غربی", "کاربری" to "پشتیبانی مکانیک/برق", "دسترسی" to "جاده ماشین‌رو مستقیم"),
            safetyTipFa = "هنگام حرکت زیر جرثقیل سقفی در سوله، فاصله ایمن از بار معلق را حفظ کنید.",
            x = 8f,
            y = -182f,
            accentColor = MapnaCyan,
          ),
          WalkthroughPoi(
            id = "poi_sarv_yard",
            titleFa = "محوطه کارگاه و ناوگان جنوب‌شرقی",
            kksCode = "00UZA10",
            categoryFa = "لجستیک و ترابری",
            summaryFa = "محل استقرار خودروهای خدماتی، انبار تجهیزات سنگین و هماهنگی ورود پیمانکاران در ضلع جنوب‌شرقی جاده اصلی.",
            specs = listOf("موقعیت" to "شرق جاده اصلی دسترسی", "ناوگان" to "خودروهای گشت و پشتیبانی", "کنترل" to "مجوز ورود PTW"),
            safetyTipFa = "حداکثر سرعت خودرو در محوطه نیروگاه ۲۰ کیلومتر بر ساعت است.",
            x = 165f,
            y = 104f,
            accentColor = EmeraldEco,
          ),
          WalkthroughPoi(
            id = "poi_sarv_solar_edge",
            titleFa = "حاشیه نیروگاه خورشیدی همجوار",
            kksCode = "50PVS",
            categoryFa = "اتصال سبز",
            summaryFa = "ردیف‌های پنل فتوولتائیک نیروگاه خورشیدی همجوار سرو که در آن سوی جاده اصلی شمال‌شرقی قرار دارند.",
            specs = listOf("جهت پنل" to "شمالی-جنوبی با ردیاب", "نوع" to "Half-Cell Mono PERC", "فاصله" to "مجاورت مستقیم جاده اصلی"),
            safetyTipFa = "از عبور عرضی بدون احتیاط از جاده ارتباطی اصلی نیروگاه خودداری کنید.",
            x = 200f,
            y = -152f,
            accentColor = SolarSunGold,
          ),
        ),
    )

  private val omidSolarWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_solar_omid",
      shortTitleFa = "خورشیدی امید",
      titleFa = "نیروگاه خورشیدی امید (۱۰ MW ترکردار)",
      subtitleFa = "حیاط اینورترها، ساختمان کنترل، سوله آبی، جاده خمیده و مزرعه پنل‌ها",
      badgeText = "۱۰ MW",
      mapPin = SolarPlantsPortfolioRepository.omidMapPin,
      aerialRenderRes = R.drawable.img_aerial3d_omid_exact_1798137999026,
      hasExactAerialMatch = true,
      worldHalfWidth = 340f,
      worldHalfDepth = 290f,
      spawnX = 28f,
      spawnY = 104f,
      vehicleSpawnX = 68f,
      vehicleSpawnY = 82f,
      vehicleNameFa = "باگی گشت و سولارواش امید",
      groundBaseColor = Color(0xFFD9C5A3),
      groundAccentColor = Color(0xFFC8B088),
      accentColor = SolarSunGold,
      apronRects =
        listOf(
          // Fenced electrical substation / control compound (west side matching exact Google Maps photo)
          WalkthroughApron(-120f, 38f, 220f, 185f, Color(0xFF9EA7B3)),
        ),
      roads =
        listOf(
          // Curved access & panel service road matching exact aerial render
          WalkthroughRoad(listOf(-15f to 255f, 38f to 165f, 68f to 96f, 44f to 22f, -10f to -35f, 145f to -115f, 285f to -175f), 28f),
          // North perimeter service avenue
          WalkthroughRoad(listOf(-235f to -68f, -10f to -35f), 20f),
          // East solar field central aisle
          WalkthroughRoad(listOf(68f to 96f, 285f to 18f), 18f),
        ),
      structures =
        listOf(
          // Rows of inverter & compact substation skids (NW inside fenced compound)
          WalkthroughStructure("omid_inv_1", WalkthroughStructureKind.SUBSTATION_SKID, -196f, -14f, 24f, 16f, 20f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), MapnaCyan, label = "اینورتر ۱"),
          WalkthroughStructure("omid_inv_2", WalkthroughStructureKind.SUBSTATION_SKID, -162f, -14f, 24f, 16f, 20f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), MapnaCyan),
          WalkthroughStructure("omid_inv_3", WalkthroughStructureKind.SUBSTATION_SKID, -128f, -14f, 24f, 16f, 20f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), MapnaCyan),
          WalkthroughStructure("omid_inv_4", WalkthroughStructureKind.SUBSTATION_SKID, -196f, 22f, 24f, 16f, 20f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          WalkthroughStructure("omid_inv_5", WalkthroughStructureKind.SUBSTATION_SKID, -162f, 22f, 24f, 16f, 20f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          WalkthroughStructure("omid_inv_6", WalkthroughStructureKind.SUBSTATION_SKID, -128f, 22f, 24f, 16f, 20f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          // Beige control & RTU buildings
          WalkthroughStructure("omid_ctrl_1", WalkthroughStructureKind.BUILDING, -82f, 16f, 34f, 24f, 22f, Color(0xFFEBDCC2), Color(0xFFD6C2A2), ChadormaluAmber, label = "اتاق فرمان"),
          WalkthroughStructure("omid_ctrl_2", WalkthroughStructureKind.BUILDING, -42f, -12f, 36f, 22f, 20f, Color(0xFFEBDCC2), Color(0xFFD6C2A2), ChadormaluAmber),
          WalkthroughStructure("omid_ctrl_3", WalkthroughStructureKind.BUILDING, -34f, 34f, 44f, 24f, 22f, Color(0xFFEBDCC2), Color(0xFFD6C2A2), EmeraldEco, label = "بهره‌برداری"),
          // Iconic blue-roof workshop shed inside west yard
          WalkthroughStructure("omid_blue_shed", WalkthroughStructureKind.BLUE_SHED, -92f, 68f, 36f, 26f, 24f, Color(0xFF1E78CC), Color(0xFFF1F5F9), MapnaCyan, label = "سوله پشتیبانی"),
          // Weather mast
          WalkthroughStructure("omid_meteo", WalkthroughStructureKind.WEATHER_MAST, 8f, 6f, 6f, 6f, 52f, Color(0xFF38BDF8), Color(0xFF94A3B8), Color(0xFF38BDF8), collidable = false, label = "دکل Lufft"),
        ) +
          // Massive northern PV array blocks
          solarRows("omid_pv_n", -18f, -210f, cols = 6, rows = 4, blockW = 38f, blockD = 16f, gapX = 12f, gapY = 14f) +
          // Southern / eastern PV array blocks
          solarRows("omid_pv_s", 104f, -38f, cols = 4, rows = 5, blockW = 38f, blockD = 16f, gapX = 12f, gapY = 18f) +
          lampPosts(
            "omid",
            listOf(
              -10f to 108f,
              -205f to 112f,
              -212f to -40f,
              52f to 122f,
              86f to -28f,
              152f to -108f,
            ),
          ),
      pois =
        listOf(
          WalkthroughPoi(
            id = "poi_omid_inverters",
            titleFa = "ردیف اینورترهای KACO و پست‌های کمپکت",
            kksCode = "50BRU / 50BFA",
            categoryFa = "تبدیل توان",
            summaryFa = "۲۰۲ اینورتر استرینگ KACO و پست‌های کمپکت ۲۵۰۰kVA که برق DC پنل‌ها را به شبکه ۲۰kV منتقل می‌کنند.",
            specs = listOf("تعداد اینورتر" to "۲۰۲ واحد KACO", "تابلو ACCB" to "۵۰ عدد", "خروجی" to "20kV شبکه"),
            safetyTipFa = "خطر برق‌گرفتگی DC با ولتاژ بالا در روزهای آفتابی حتی پس از قطع کلید AC باقی است.",
            x = -162f,
            y = 48f,
            accentColor = MapnaCyan,
          ),
          WalkthroughPoi(
            id = "poi_omid_control",
            titleFa = "ساختمان اتاق کنترل و RTU",
            kksCode = "50CYA / SCADA",
            categoryFa = "پایش هوشمند",
            summaryFa = "مرکز مانیتورینگ تولید ۱۰ مگاوات، پایش خطای اینورترها، دیتالاگر هواشناسی و فرمان قفل باد ردیاب‌ها.",
            specs = listOf("ظرفیت کل" to "۱۰ MW AC", "مساحت سایت" to "۳۰ هکتار", "مانیتورینگ" to "SCADA آنلاین"),
            safetyTipFa = "پیش از خروج به مزرعه در وزش باد شدید، وضعیت قفل ۵۵° ترکرها را بررسی کنید.",
            x = -56f,
            y = 58f,
            accentColor = ChadormaluAmber,
          ),
          WalkthroughPoi(
            id = "poi_omid_shed",
            titleFa = "سوله آبی کارگاه و انبار قطعات",
            kksCode = "50UKA10",
            categoryFa = "نگهداری",
            summaryFa = "سوله پشتیبانی نگهداری ربات سولارواش، ابزار عیب‌یابی IV-Curve، فیوزهای DC و قطعات یدکی ترکر DEGER.",
            specs = listOf("ربات شستشو" to "سولارواش ۶ جکه", "پایش" to "PLC زیمنس", "موقعیت" to "حیاط غربی"),
            safetyTipFa = "از عایق‌دستکش کلاس ۰ برای تست و تعویض فیوزهای استرینگ استفاده کنید.",
            x = -92f,
            y = 94f,
            accentColor = MapnaCyan,
          ),
          WalkthroughPoi(
            id = "poi_omid_pv_north",
            titleFa = "بلوک‌های فتوولتائیک شمال‌شرقی",
            kksCode = "50PVS10",
            categoryFa = "آرایه پنل‌ها",
            summaryFa = "بخش اصلی ۲۸٬۶۸۴ پنل فتوولتائیک سوار بر ردیاب تک‌محوره DEGER EKS1 با راهروهای مناسب تردد شستشو.",
            specs = listOf("تعداد پنل" to "۲۸٬۶۸۴ عدد", "ردیاب" to "DEGER تک‌محوره", "شستشو" to "مسیر صاف ربات"),
            safetyTipFa = "زیر پنل‌های در حال چرخش توقف نکنید و از کلاه و کرم ضدآفتاب استفاده کنید.",
            x = 128f,
            y = -115f,
            accentColor = SolarSunGold,
          ),
          WalkthroughPoi(
            id = "poi_omid_meteo",
            titleFa = "ایستگاه هواشناسی و باد‌سنج Lufft",
            kksCode = "50CYA10",
            categoryFa = "ایمنی باد",
            summaryFa = "اندازه‌گیری برخط سرعت و جهت باد، تابش خورشیدی (GHI/POA)، دما و رطوبت جهت ایمنی ترکرها.",
            specs = listOf("آستانه باد" to "قفل در ۵۵°", "سنسور" to "Lufft + Pyranometer", "ارتباط" to "فیبرنوری / Modbus"),
            safetyTipFa = "هرگونه انحراف دکل یا خطای سنسور باد را فوراً به کنترل اعلام نمایید.",
            x = 24f,
            y = 20f,
            accentColor = Color(0xFF38BDF8),
          ),
        ),
    )

  private val miningWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_mining_chadormalu",
      shortTitleFa = "معدن و تغلیظ",
      titleFa = "مجتمع معدن و تغلیظ چادرملو (یزد)",
      subtitleFa = "پیت روباز، سنگ‌شکن اولیه، نوارنقاله، آسیاب‌های SAG/Ball و تیکنرها",
      badgeText = "۱۰M تن",
      mapPin =
        GoogleMapPin(
          placeTitleFa = "مجتمع معدنی و کارخانه تغلیظ چادرملو",
          addressFa = "۱۸۰ کیلومتری شمال شرقی یزد",
          mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.2880,55.5240",
          latitude = 32.2880,
          longitude = 55.5240,
        ),
      aerialRenderRes = R.drawable.img_aerial3d_mining_complex_1798061713306,
      hasExactAerialMatch = false,
      worldHalfWidth = 340f,
      worldHalfDepth = 290f,
      spawnX = 20f,
      spawnY = 120f,
      vehicleSpawnX = 64f,
      vehicleSpawnY = 112f,
      vehicleNameFa = "پیکاپ ایمنی معدن چادرملو",
      groundBaseColor = Color(0xFFAE8D70),
      groundAccentColor = Color(0xFF8C6B50),
      accentColor = ChadormaluAmber,
      apronRects =
        listOf(
          WalkthroughApron(-145f, 35f, 185f, 200f, Color(0xFF7B5B44)),
          WalkthroughApron(135f, -35f, 210f, 165f, Color(0xFF94A3B8)),
        ),
      roads =
        listOf(
          WalkthroughRoad(listOf(-230f to 165f, -45f to 150f, 75f to 118f, 165f to 80f, 265f to 25f), 28f),
          WalkthroughRoad(listOf(42f to 125f, 52f to -45f, 180f to -145f), 22f),
        ),
      structures =
        listOf(
          WalkthroughStructure("mine_crusher", WalkthroughStructureKind.BUILDING, -32f, 92f, 44f, 34f, 36f, Color(0xFFCBD5E1), Color(0xFF64748B), ChadormaluAmber, label = "سنگ‌شکن"),
          WalkthroughStructure("mine_conveyor", WalkthroughStructureKind.CONVEYOR, 38f, 28f, 118f, 14f, 22f, Color(0xFFE2E8F0), Color(0xFF475569), IronTerracotta, collidable = false),
          WalkthroughStructure("mine_sag_hall", WalkthroughStructureKind.TURBINE_HALL, 128f, -46f, 108f, 52f, 50f, Color(0xFFE2E8F0), Color(0xFF94A3B8), MapnaCyan, label = "سالن تغلیظ"),
          WalkthroughStructure("mine_dome", WalkthroughStructureKind.DOME, 86f, -148f, 68f, 68f, 48f, Color(0xFFE2E8F0), Color(0xFFCBD5E1), ChadormaluAmber, label = "گنبد کنسانتره"),
          WalkthroughStructure("mine_thick_1", WalkthroughStructureKind.THICKENER, 185f, 78f, 56f, 56f, 20f, Color(0xFF0E7490), Color(0xFFCBD5E1), Color(0xFF22D3EE), label = "تیکنر ۱"),
          WalkthroughStructure("mine_thick_2", WalkthroughStructureKind.THICKENER, 245f, 38f, 52f, 52f, 20f, Color(0xFF0E7490), Color(0xFFCBD5E1), Color(0xFF22D3EE), label = "تیکنر ۲"),
          WalkthroughStructure("mine_office", WalkthroughStructureKind.BLUE_SHED, -10f, -68f, 46f, 28f, 24f, Color(0xFF1D6FC2), Color(0xFFE2E8F0), MapnaCyan, label = "دفتر فنی"),
        ) +
          lampPosts("mine", listOf(-25f to 148f, 78f to 118f, 165f to 82f, 54f to -18f, 132f to -108f)),
      pois =
        listOf(
          WalkthroughPoi(
            id = "poi_mine_crusher",
            titleFa = "سنگ‌شکن اولیه ژیراتوری",
            kksCode = "CH-MIN-CRU",
            categoryFa = "خردایش",
            summaryFa = "دریافت سنگ‌آهن خام از دامپتراک‌ها با ظرفیت خردایش تا ۱٬۶۰۰ تن در ساعت و انتقال پیوسته روی نوارنقاله.",
            specs = listOf("ظرفیت" to "۱۶۰۰ تن/ساعت", "نوع" to "Gyratory Crusher", "ذخیره معدن" to "۳۲۰ میلیون تن"),
            safetyTipFa = "در محدوده تخلیه دامپتراک‌ها و دهانه سنگ‌شکن هرگز بدون کمربند ایمنی و مجوز قرار نگیرید.",
            x = -32f,
            y = 128f,
            accentColor = ChadormaluAmber,
          ),
          WalkthroughPoi(
            id = "poi_mine_conc",
            titleFa = "سالن‌های آسیاب SAG/Ball و تغلیظ",
            kksCode = "CH-MIN-CON",
            categoryFa = "فرآوری",
            summaryFa = "خطوط پرظرفیت آسیاب و جداکننده‌های مغناطیسی LIMS/WHIMS با تولید سالانه بیش از ۱۰ میلیون تن کنسانتره.",
            specs = listOf("تولید سالانه" to "+۱۰ میلیون تن", "آسیاب‌ها" to "SAG و Ball Mill", "جداسازی" to "مغناطیسی تر"),
            safetyTipFa = "استفاده از حفاظ گوش، عینک و ماسک گردوغبار در سالن آسیاب‌ها اجباری است.",
            x = 128f,
            y = -8f,
            accentColor = MapnaCyan,
          ),
          WalkthroughPoi(
            id = "poi_mine_thick",
            titleFa = "تیکنرهای بازیافت آب صنعتی",
            kksCode = "CH-MIN-THK",
            categoryFa = "بازیافت آب",
            summaryFa = "ته‌نشینی دوغاب باطله و بازگردانی حداکثری آب تصفیه‌شده به مدار تغلیظ جهت صرفه‌جویی حیاتی در اقلیم کویری.",
            specs = listOf("تعداد" to "تیکنرهای دایره‌ای بتنی", "کاربری" to "کاهش مصرف آب خام", "پایش" to "فلوکلانت و تورک ریک"),
            safetyTipFa = "روی پل‌های گردان تیکنر حتماً از نرده‌های ایمنی و جلیقه نجات در نقاط مجاور آب استفاده کنید.",
            x = 185f,
            y = 118f,
            accentColor = Color(0xFF22D3EE),
          ),
        ),
    )

  private val steelWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_steel_ardakan",
      shortTitleFa = "فولاد و پست ارفع",
      titleFa = "کارخانه فولادسازی و پست ۴۰۰/۲۳۰kV اردکان",
      subtitleFa = "کوره قوس الکتریکی (EAF)، غبارگیر Baghouse، احیا مستقیم و کلیدخانه فشارقوی",
      badgeText = "۱M تن شمش",
      mapPin =
        GoogleMapPin(
          placeTitleFa = "کارخانه فولادسازی و پست برق ارفع (اردکان)",
          addressFa = "کیلومتر ۲۵ جاده اردکان - نائین",
          mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3928,53.7268",
          latitude = 32.3928,
          longitude = 53.7268,
        ),
      aerialRenderRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
      hasExactAerialMatch = false,
      worldHalfWidth = 340f,
      worldHalfDepth = 290f,
      spawnX = 12f,
      spawnY = 122f,
      vehicleSpawnX = 62f,
      vehicleSpawnY = 122f,
      vehicleNameFa = "خودرو بازرسی فولاد اردکان",
      groundBaseColor = Color(0xFFC5BEB0),
      groundAccentColor = Color(0xFFABA394),
      accentColor = IronTerracotta,
      apronRects =
        listOf(
          WalkthroughApron(-52f, -65f, 220f, 165f, Color(0xFF94A3B8)),
          WalkthroughApron(162f, 52f, 168f, 148f, Color(0xFF7B8794)),
        ),
      roads =
        listOf(
          WalkthroughRoad(listOf(-250f to 135f, 65f to 135f, 275f to 135f), 28f),
          WalkthroughRoad(listOf(65f to 135f, 65f to -195f), 22f),
          WalkthroughRoad(listOf(-185f to 135f, -185f to -110f), 20f),
        ),
      structures =
        listOf(
          WalkthroughStructure("st_eaf_hall", WalkthroughStructureKind.TURBINE_HALL, -68f, -68f, 134f, 62f, 62f, Color(0xFF94A3B8), Color(0xFF64748B), IronTerracotta, label = "ذوب EAF/CCM"),
          WalkthroughStructure("st_dri_tower", WalkthroughStructureKind.FURNACE_TOWER, -172f, -92f, 44f, 44f, 82f, Color(0xFFCBD5E1), Color(0xFF64748B), ChadormaluAmber, label = "برج MIDREX"),
          WalkthroughStructure("st_baghouse_1", WalkthroughStructureKind.CYLINDRICAL_TANK, 22f, -120f, 34f, 34f, 48f, Color(0xFFE2E8F0), Color(0xFF94A3B8), EmeraldEco, label = "Baghouse"),
          WalkthroughStructure("st_baghouse_2", WalkthroughStructureKind.CYLINDRICAL_TANK, 22f, -72f, 34f, 34f, 44f, Color(0xFFE2E8F0), Color(0xFF94A3B8), EmeraldEco),
          WalkthroughStructure("st_sub_tr1", WalkthroughStructureKind.SUBSTATION_SKID, 128f, 28f, 34f, 26f, 28f, Color(0xFFE2E8F0), Color(0xFF94A3B8), MapnaCyan, label = "ترانس ۴۰۰kV"),
          WalkthroughStructure("st_sub_tr2", WalkthroughStructureKind.SUBSTATION_SKID, 182f, 28f, 34f, 26f, 28f, Color(0xFFE2E8F0), Color(0xFF94A3B8), MapnaCyan),
          WalkthroughStructure("st_sub_ctrl", WalkthroughStructureKind.BLUE_SHED, 155f, 86f, 52f, 28f, 22f, Color(0xFF0284C7), Color(0xFFF1F5F9), MapnaCyan, label = "پست ارفع"),
          WalkthroughStructure("st_scrap_shed", WalkthroughStructureKind.BUILDING, -168f, 42f, 68f, 44f, 28f, Color(0xFFCBD5E1), Color(0xFF64748B), IronTerracotta, label = "قراضه و شارژ"),
        ) +
          lampPosts("steel", listOf(-180f to 118f, -35f to 118f, 88f to 118f, 225f to 118f, 82f to -45f)),
      pois =
        listOf(
          WalkthroughPoi(
            id = "poi_st_eaf",
            titleFa = "سالن ذوب قوس الکتریکی (EAF) و CCM",
            kksCode = "CH-IND-STL-EAF",
            categoryFa = "فولادسازی",
            summaryFa = "تولید سالانه ۱ میلیون تن شمش بیلت و بلوم با استفاده از آهن اسفنجی داغ، کوره پاتیلی LF و ریخته‌گری مداوم.",
            specs = listOf("ظرفیت" to "۱ میلیون تن شمش", "کوره" to "EAF + LF + CCM", "تغذیه" to "DRI + قراضه"),
            safetyTipFa = "لباس ضدحریق (آلومینیزه)، شیلد صورت و چکمه ایمنی در محدوده پاتیل مذاب الزامی است.",
            x = -68f,
            y = -20f,
            accentColor = IronTerracotta,
          ),
          WalkthroughPoi(
            id = "poi_st_dri",
            titleFa = "مگامدول احیای مستقیم (MIDREX)",
            kksCode = "CH-IND-DRI",
            categoryFa = "آهن اسفنجی",
            summaryFa = "برج کوره شفت تولید سالانه ۱.۵۵ میلیون تن آهن اسفنجی با فلزشدگی بالای ۹۲٪ برای خوراک مستقیم کوره قوس.",
            specs = listOf("ظرفیت" to "۱.۵۵ میلیون تن/سال", "فناوری" to "MIDREX", "فلزشدگی" to "بالای ۹۲٪"),
            safetyTipFa = "در طبقات بالایی برج همیشه از هارنس ایمنی و دتکتور گاز CO استفاده کنید.",
            x = -172f,
            y = -52f,
            accentColor = ChadormaluAmber,
          ),
          WalkthroughPoi(
            id = "poi_st_sub",
            titleFa = "پست برق ۴۰۰/۲۳۰ کیلوولت ارفع",
            kksCode = "00BCC / 00BAT",
            categoryFa = "کلیدخانه فشارقوی",
            summaryFa = "تبادل مطمئن توان نیروگاه سیکل ترکیبی سرو با کوره‌های قوس الکتریکی فولاد و شبکه سراسری.",
            specs = listOf("سطح ولتاژ" to "۴۰۰ / ۲۳۰ kV", "ترانس‌ها" to "OLTC قدرت", "حفاظت" to "رله‌های دیفرانسیل و دیستانس"),
            safetyTipFa = "رعایت حریم ایمنی فشارقوی و مجوز قطع برق (LOTO) پیش از هرگونه ورود الزامی است.",
            x = 155f,
            y = 112f,
            accentColor = MapnaCyan,
          ),
        ),
    )

  val allWorlds: List<WalkthroughWorldSpec> =
    listOf(sarvWorld, omidSolarWorld, miningWorld, steelWorld)

  fun findById(id: String): WalkthroughWorldSpec =
    allWorlds.firstOrNull { it.id == id } ?: sarvWorld

  fun resolveCollision(
    world: WalkthroughWorldSpec,
    nextX: Float,
    nextY: Float,
    radius: Float,
  ): WalkthroughCollisionResult {
    var x = nextX.coerceIn(-world.worldHalfWidth + radius, world.worldHalfWidth - radius)
    var y = nextY.coerceIn(-world.worldHalfDepth + radius, world.worldHalfDepth - radius)
    var collided = (x != nextX || y != nextY)

    for (s in world.structures) {
      if (!s.collidable) continue
      when (s.kind) {
        WalkthroughStructureKind.CYLINDRICAL_TANK,
        WalkthroughStructureKind.THICKENER,
        WalkthroughStructureKind.DOME,
        -> {
          val minR = (s.width * 0.5f) + radius
          val dx = x - s.x
          val dy = y - s.y
          val d = hypot(dx, dy)
          if (d < minR) {
            collided = true
            if (d > 0.001f) {
              val push = minR / d
              x = s.x + dx * push
              y = s.y + dy * push
            } else {
              y = s.y + minR
            }
          }
        }
        else -> {
          val halfW = s.width * 0.5f + radius
          val halfD = s.depth * 0.5f + radius
          val dx = x - s.x
          val dy = y - s.y
          if (abs(dx) < halfW && abs(dy) < halfD) {
            collided = true
            val overlapX = halfW - abs(dx)
            val overlapY = halfD - abs(dy)
            if (overlapX < overlapY) {
              x += if (dx >= 0f) overlapX else -overlapX
            } else {
              y += if (dy >= 0f) overlapY else -overlapY
            }
          }
        }
      }
    }

    x = x.coerceIn(-world.worldHalfWidth + radius, world.worldHalfWidth - radius)
    y = y.coerceIn(-world.worldHalfDepth + radius, world.worldHalfDepth - radius)
    return WalkthroughCollisionResult(x = x, y = y, collided = collided)
  }

  fun worldToLatLng(world: WalkthroughWorldSpec, wx: Float, wy: Float): Pair<Double, Double> {
    val lat = world.mapPin.latitude - wy * world.defaultLatSpanPerUnit
    val lng = world.mapPin.longitude + wx * world.defaultLngSpanPerUnit
    return lat to lng
  }

  fun nearestPoi(world: WalkthroughWorldSpec, px: Float, py: Float, maxDist: Float = 86f): WalkthroughPoi? =
    world.pois
      .map { it to hypot(it.x - px, it.y - py) }
      .filter { it.second <= maxDist }
      .minByOrNull { it.second }
      ?.first

  fun distanceMeters(x1: Float, y1: Float, x2: Float, y2: Float): Int =
    (hypot(x2 - x1, y2 - y1) * 1.45f).toInt()

  fun normalizeAngleRad(rad: Float): Float {
    var a = rad
    val twoPi = (2.0 * PI).toFloat()
    while (a > PI) a -= twoPi
    while (a < -PI) a += twoPi
    return a
  }

  fun angleCosSin(deg: Float): Pair<Float, Float> {
    val r = Math.toRadians(deg.toDouble())
    return cos(r).toFloat() to kotlin.math.sin(r).toFloat()
  }
}
