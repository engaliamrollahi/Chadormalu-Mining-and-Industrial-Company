package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class WalkthroughStructureKind {
  TURBINE_HALL,
  BUILDING,
  BLUE_SHED,
  SOLAR_BLOCK,
  CYLINDRICAL_TANK,
  THICKENER,
  DOME,
  HRSG_BLOCK,
  ACC_BANK,
  FURNACE_TOWER,
  SUBSTATION_SKID,
  SUBSTATION_BAY,
  TRANSMISSION_TOWER,
  PARKING_CANOPY,
  CONVEYOR,
  WATER_POND,
  GATE_HOUSE,
  LAMP,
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
  val accentColor: Color = IndustrialCyan,
  val angleDeg: Float = 0f,
  val collidable: Boolean = true,
  val label: String? = null,
)

data class WalkthroughRoad(
  val points: List<Pair<Float, Float>>,
  val width: Float,
  val isBoulevard: Boolean = false,
  val isConcrete: Boolean = false,
  val isDirt: Boolean = false,
  val hasCenterLine: Boolean = true,
)

data class WalkthroughTreeRow(
  val points: List<Pair<Float, Float>>,
  val spacing: Float = 24f,
  val radius: Float = 8f,
)

data class WalkthroughApron(
  val x: Float,
  val y: Float,
  val width: Float,
  val depth: Float,
  val color: Color,
  val angleDeg: Float = 0f,
  val hasFenceBorder: Boolean = false,
  val label: String? = null,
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
  val accentColor: Color = IndustrialCyan,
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
  val treeRows: List<WalkthroughTreeRow> = emptyList(),
  val structures: List<WalkthroughStructure>,
  val pois: List<WalkthroughPoi>,
  val apronRects: List<WalkthroughApron> = emptyList(),
  val defaultZoom: Float = 1.42f,
  val defaultLatSpanPerUnit: Double = 0.000018,
  val defaultLngSpanPerUnit: Double = 0.000021,
  val metersPerUnit: Float = 1.0f,
  val satelliteZoom: Int = 16,
  val realWidthMeters: Int = 1000,
  val realDepthMeters: Int = 1000,
  val mapScaleLabelFa: String = "",
)

data class WalkthroughCollisionResult(
  val x: Float,
  val y: Float,
  val collided: Boolean,
)

object LiveWalkthroughRepository {

  private fun angledSolarBand(
    prefix: String,
    centerX: Float,
    centerY: Float,
    count: Int,
    rowLen: Float,
    rowDepth: Float,
    stepX: Float,
    stepY: Float,
    angleDeg: Float,
  ): List<WalkthroughStructure> {
    val startX = centerX - stepX * (count - 1) * 0.5f
    val startY = centerY - stepY * (count - 1) * 0.5f
    return (0 until count).map { i ->
      WalkthroughStructure(
        id = "${prefix}_$i",
        kind = WalkthroughStructureKind.SOLAR_BLOCK,
        x = startX + stepX * i,
        y = startY + stepY * i,
        width = rowLen,
        depth = rowDepth,
        height = 8f,
        roofColor = Color(0xFF173660),
        wallColor = Color(0xFF475569),
        accentColor = SolarSunGold,
        angleDeg = angleDeg,
        collidable = true,
      )
    }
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
        height = 34f,
        roofColor = Color(0xFFFEF08A),
        wallColor = Color(0xFF64748B),
        accentColor = Color(0xFFFDE047),
        collidable = false,
      )
    }

  private fun towerRow(prefix: String, coords: List<Pair<Float, Float>>): List<WalkthroughStructure> =
    coords.mapIndexed { idx, (tx, ty) ->
      WalkthroughStructure(
        id = "${prefix}_twr_$idx",
        kind = WalkthroughStructureKind.TRANSMISSION_TOWER,
        x = tx,
        y = ty,
        width = 16f,
        depth = 16f,
        height = 68f,
        roofColor = Color(0xFF94A3B8),
        wallColor = Color(0xFF64748B),
        accentColor = IndustrialCyan,
        collidable = false,
      )
    }

  /**
   * 1. MASTER WORLD — Chadormalu Industrial Complex (Faithfully built from user's real Google Maps screenshots:
   * Atarabad highway, teardrop entrance roundabout, tree-lined divided boulevard + blue covered parking,
   * Rahyar Training Center, Arfa Iron & Steel, Ghadir Iron & Steel, Ardakan Pelletizing, Sarv CCPP,
   * Omid 1/2 Solar, and Sarv 400/230/63kV Substation!)
   */
  private val chadormaluMasterWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_chadormalu_master",
      shortTitleFa = "کل مجتمع چادرملو",
      titleFa = "مجتمع صنعتی چادرملو (نقشه کامل)",
      subtitleFa = "ورودی بلوار، رهیار، ارفع، غدیر، گندله‌سازی، سرو، خورشیدی و پست برق",
      badgeText = "نقشه کامل",
      mapPin =
        GoogleMapPin(
          placeTitleFa = "مجتمع صنعتی و معدنی چادرملو (اردکان)",
          addressFa = "کیلومتر ۲۵ جاده اردکان - نائین (عطراباد)",
          mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3932,53.7248",
          latitude = 32.3932,
          longitude = 53.7248,
        ),
      aerialRenderRes = R.drawable.img_aerial3d_pellet_dri_1798061715440,
      hasExactAerialMatch = false,
      worldHalfWidth = 580f,
      worldHalfDepth = 520f,
      spawnX = 28f,
      spawnY = 230f,
      vehicleSpawnX = 60f,
      vehicleSpawnY = 205f,
      vehicleNameFa = "خودرو گشت مجتمع صنعتی چادرملو",
      groundBaseColor = Color(0xFFD2B892),
      groundAccentColor = Color(0xFFBFA279),
      accentColor = EmeraldEco,
      defaultZoom = 1.25f,
      apronRects =
        listOf(
          // Arfa Iron & Steel zone (SW-west of boulevard)
          WalkthroughApron(-185f, 82f, 255f, 235f, Color(0xFF7D8590), hasFenceBorder = true, label = "Arfa Iron & Steel"),
          // Ghadir Iranian Iron & Steel zone (NW-west)
          WalkthroughApron(-195f, -152f, 240f, 190f, Color(0xFF838E9B), hasFenceBorder = true, label = "فولاد غدیر ایرانیان"),
          // Ardakan Pelletizing & Steel Core (North-central)
          WalkthroughApron(-15f, -260f, 340f, 165f, Color(0xFF717B87), hasFenceBorder = true, label = "گندله‌سازی اردکان"),
          // Staff blue covered parking lot (East of entrance gate)
          WalkthroughApron(98f, 195f, 86f, 118f, Color(0xFF6B7280), hasFenceBorder = true),
          // Rahyar Training & Research Center (SE polygon courtyard)
          WalkthroughApron(208f, 128f, 170f, 155f, Color(0xFFB5A38A), hasFenceBorder = true, label = "مرکز آموزش رهیار"),
          // Sarv CCPP + Substation east complex
          WalkthroughApron(342f, -100f, 195f, 215f, Color(0xFFC1AA89), hasFenceBorder = true, label = "نیروگاه سرو و پست"),
          // Solar Omid 1 & 2 far-east block
          WalkthroughApron(485f, -245f, 130f, 260f, Color(0xFFD6BC93), hasFenceBorder = true, label = "نیروگاه خورشیدی امید"),
        ),
      roads =
        listOf(
          // Atarabad / Ardakan-Naein main highway along the south edge
          WalkthroughRoad(listOf(-560f to 362f, -200f to 378f, 32f to 392f, 310f to 415f, 560f to 435f), 46f, isBoulevard = true),
          // Iconic Teardrop Entrance Roundabout (left & right arms)
          WalkthroughRoad(listOf(-38f to 386f, -12f to 332f, 18f to 272f, 28f to 228f), 22f),
          WalkthroughRoad(listOf(98f to 395f, 72f to 334f, 42f to 272f, 28f to 228f), 22f),
          // Long divided tree-lined main entrance boulevard heading straight north
          WalkthroughRoad(listOf(28f to 228f, 28f to -415f), 42f, isBoulevard = true),
          // West perimeter avenue around Arfa & Ghadir
          WalkthroughRoad(listOf(-345f to 225f, -345f to -385f, 28f to -385f), 22f),
          // Horizontal industrial cross-boulevards (matching Google Maps rectangles!)
          WalkthroughRoad(listOf(-345f to 215f, 28f to 215f, 305f to 215f), 22f),
          WalkthroughRoad(listOf(-345f to -28f, 28f to -28f, 455f to -28f), 22f),
          WalkthroughRoad(listOf(-345f to -195f, 28f to -195f, 460f to -195f), 22f),
          // Arfa Iron & Steel winding inner streets
          WalkthroughRoad(listOf(-275f to 160f, -195f to 118f, -145f to 132f, -108f to 62f, -210f to 38f), 14f),
          WalkthroughRoad(listOf(-195f to 118f, -180f to 18f, -88f to -28f), 13f),
          // Ghadir grid road
          WalkthroughRoad(listOf(-215f to -28f, -215f to -195f), 14f),
          // East sector connecting corridor (Rahyar -> Sarv -> Omid)
          WalkthroughRoad(listOf(262f to 215f, 262f to -385f), 24f),
          WalkthroughRoad(listOf(422f to 180f, 422f to -415f), 18f),
          // Parking lot entrance spur
          WalkthroughRoad(listOf(28f to 215f, 98f to 215f), 16f),
          // Rahyar angled internal loop
          WalkthroughRoad(listOf(148f to 165f, 202f to 102f, 255f to 148f, 212f to 190f, 148f to 165f), 12f),
        ),
      treeRows =
        listOf(
          // Lush green trees lining BOTH sides + median of main entrance boulevard (matches user's photo!)
          WalkthroughTreeRow(listOf(2f to 360f, 2f to -185f), spacing = 20f, radius = 8.5f),
          WalkthroughTreeRow(listOf(54f to 360f, 54f to -185f), spacing = 20f, radius = 8.5f),
          WalkthroughTreeRow(listOf(28f to 240f, 28f to -180f), spacing = 26f, radius = 6f),
          // Teardrop island border trees
          WalkthroughTreeRow(listOf(-22f to 378f, 4f to 312f, 28f to 260f, 54f to 312f, 82f to 386f), spacing = 18f, radius = 7.5f),
          // East avenue edge trees toward Sarv
          WalkthroughTreeRow(listOf(262f to 85f, 262f to -180f), spacing = 28f, radius = 7f),
        ),
      structures =
        listOf(
          // Security Gatehouse right on the divided entrance boulevard
          WalkthroughStructure("m_gate", WalkthroughStructureKind.GATE_HOUSE, 28f, 248f, 34f, 14f, 16f, Color(0xFFE2E8F0), Color(0xFFCBD5E1), EmeraldEco, label = "نگهبانی ورودی"),
          // Iconic double rows of BLUE-ROOF covered staff parking canopies!
          WalkthroughStructure("m_park_l1", WalkthroughStructureKind.PARKING_CANOPY, 82f, 165f, 16f, 54f, 11f, Color(0xFF1D6FC2), Color(0xFF475569), IndustrialCyan),
          WalkthroughStructure("m_park_l2", WalkthroughStructureKind.PARKING_CANOPY, 82f, 224f, 16f, 44f, 11f, Color(0xFF1D6FC2), Color(0xFF475569), IndustrialCyan),
          WalkthroughStructure("m_park_r1", WalkthroughStructureKind.PARKING_CANOPY, 108f, 165f, 16f, 54f, 11f, Color(0xFF1E40AF), Color(0xFF475569), IndustrialCyan),
          WalkthroughStructure("m_park_r2", WalkthroughStructureKind.PARKING_CANOPY, 108f, 224f, 16f, 44f, 11f, Color(0xFF1E40AF), Color(0xFF475569), IndustrialCyan),
          WalkthroughStructure("m_park_blue_shed", WalkthroughStructureKind.BLUE_SHED, 130f, 232f, 22f, 34f, 18f, Color(0xFF1D4ED8), Color(0xFFE2E8F0), IndustrialCyan, label = "پارکینگ مسقف"),

          // Rahyar Training & Research Center (SE distinctive angled buildings!)
          WalkthroughStructure("m_rahyar_1", WalkthroughStructureKind.BUILDING, 198f, 102f, 48f, 22f, 22f, Color(0xFFDDD2C0), Color(0xFFC2B29A), EmeraldEco, angleDeg = -28f, label = "مرکز رهیار"),
          WalkthroughStructure("m_rahyar_2", WalkthroughStructureKind.BUILDING, 240f, 132f, 42f, 20f, 20f, Color(0xFFDDD2C0), Color(0xFFC2B29A), EmeraldEco, angleDeg = 52f),
          WalkthroughStructure("m_rahyar_3", WalkthroughStructureKind.BLUE_SHED, 178f, 156f, 38f, 20f, 18f, Color(0xFF0284C7), Color(0xFFE2E8F0), IndustrialCyan, angleDeg = 32f),

          // Arfa Iron and Steel (SW industrial complex)
          WalkthroughStructure("m_arfa_eaf", WalkthroughStructureKind.TURBINE_HALL, -162f, 88f, 112f, 52f, 52f, Color(0xFF64748B), Color(0xFF475569), IronTerracotta, label = "فولاد ارفع"),
          WalkthroughStructure("m_arfa_ccm", WalkthroughStructureKind.TURBINE_HALL, -225f, 12f, 86f, 40f, 40f, Color(0xFF94A3B8), Color(0xFF64748B), IronTerracotta),
          WalkthroughStructure("m_arfa_wh", WalkthroughStructureKind.BLUE_SHED, -278f, 74f, 44f, 76f, 30f, Color(0xFF1D6FC2), Color(0xFFCBD5E1), IndustrialCyan),
          WalkthroughStructure("m_arfa_dome", WalkthroughStructureKind.DOME, -120f, 168f, 48f, 48f, 34f, Color(0xFFB5A58E), Color(0xFF9E8D76), ChadormaluAmber),
          WalkthroughStructure("m_arfa_thick", WalkthroughStructureKind.THICKENER, -182f, 168f, 42f, 42f, 16f, Color(0xFF0E7490), Color(0xFFCBD5E1), Color(0xFF22D3EE)),

          // Ghadir Iranian Iron & Steel (NW sector)
          WalkthroughStructure("m_ghadir_wh", WalkthroughStructureKind.BLUE_SHED, -110f, -125f, 92f, 44f, 34f, Color(0xFF1D6FC2), Color(0xFFE2E8F0), IndustrialCyan, label = "انبار فولاد غدیر"),
          WalkthroughStructure("m_ghadir_dri", WalkthroughStructureKind.FURNACE_TOWER, -242f, -142f, 42f, 42f, 72f, Color(0xFFCBD5E1), Color(0xFF64748B), ChadormaluAmber, label = "احیا مستقیم غدیر"),
          WalkthroughStructure("m_ghadir_hall", WalkthroughStructureKind.TURBINE_HALL, -180f, -88f, 74f, 36f, 38f, Color(0xFF94A3B8), Color(0xFF64748B), IronTerracotta),

          // Ardakan Pelletizing & Chadormalu Steelmaking Core (North)
          WalkthroughStructure("m_pellet_1", WalkthroughStructureKind.TURBINE_HALL, -112f, -268f, 118f, 52f, 52f, Color(0xFF475569), Color(0xFF334155), ChadormaluAmber, label = "گندله‌سازی اردکان"),
          WalkthroughStructure("m_pellet_2", WalkthroughStructureKind.FURNACE_TOWER, 8f, -280f, 46f, 46f, 78f, Color(0xFF94A3B8), Color(0xFF475569), IronTerracotta, label = "مگامدول DRI"),
          WalkthroughStructure("m_pellet_blue", WalkthroughStructureKind.BLUE_SHED, 98f, -268f, 88f, 44f, 32f, Color(0xFF0284C7), Color(0xFFCBD5E1), IndustrialCyan),
          WalkthroughStructure("m_pellet_pond1", WalkthroughStructureKind.WATER_POND, 178f, -315f, 48f, 36f, 4f, Color(0xFF0D4D4A), Color(0xFF475569), Color(0xFF2DD4BF), collidable = false),
          WalkthroughStructure("m_pellet_pond2", WalkthroughStructureKind.WATER_POND, 232f, -315f, 48f, 36f, 4f, Color(0xFF0F3D5E), Color(0xFF475569), Color(0xFF38BDF8), collidable = false),

          // Sarv CCPP (East center, twin tanks + main turbine/HRSG block)
          WalkthroughStructure("m_sarv_t1", WalkthroughStructureKind.CYLINDRICAL_TANK, 305f, -52f, 36f, 36f, 34f, Color(0xFFECE2CE), Color(0xFFDFD3BC), ChadormaluAmber, label = "مخازن سرو"),
          WalkthroughStructure("m_sarv_t2", WalkthroughStructureKind.CYLINDRICAL_TANK, 348f, -52f, 36f, 36f, 36f, Color(0xFFECE2CE), Color(0xFFDFD3BC), ChadormaluAmber),
          WalkthroughStructure("m_sarv_gt", WalkthroughStructureKind.TURBINE_HALL, 336f, -158f, 78f, 38f, 44f, Color(0xFFE2E8F0), Color(0xFF94A3B8), IndustrialCyan, label = "سیکل ترکیبی سرو"),
          WalkthroughStructure("m_sarv_acc", WalkthroughStructureKind.ACC_BANK, 382f, -118f, 44f, 48f, 30f, Color(0xFF64748B), Color(0xFF475569), Color(0xFF38BDF8)),
          WalkthroughStructure("m_sarv_sub", WalkthroughStructureKind.SUBSTATION_BAY, 332f, 48f, 92f, 74f, 16f, Color(0xFF94A3B8), Color(0xFF64748B), IndustrialCyan, label = "پست ۴۰۰kV سرو"),
        ) +
          angledSolarBand("m_omid_pv1", 482f, -205f, count = 6, rowLen = 84f, rowDepth = 10f, stepX = 0f, stepY = 18f, angleDeg = -28f) +
          angledSolarBand("m_omid_pv2", 482f, -310f, count = 5, rowLen = 84f, rowDepth = 10f, stepX = 0f, stepY = 18f, angleDeg = -28f) +
          towerRow("m_twr", listOf(292f to 105f, 392f to 105f, 392f to 18f, 432f to -78f)) +
          lampPosts("m", listOf(8f to 212f, 48f to 165f, 48f to 45f, 48f to -78f, 48f to -195f, 262f to -28f, -155f to 215f)),
      pois =
        listOf(
          WalkthroughPoi("m_poi_gate", "گیت ورودی و پارکینگ مسقف آبی", "CH-GATE-01", "ورودی اصلی", "بلوار دوقلوی درخت‌کاری‌شده ورودی مجتمع صنعتی چادرملو پس از میدان قطره‌ای جاده اردکان-نائین، همراه با پارکینگ مسقف آبی پرسنل.", listOf("مسیر" to "محور عطراباد ← بلوار شمالی", "پارکینگ" to "۲ ردیف سایبان آبی"), "حداکثر سرعت مجاز در بلوار ورودی ۴۰ کیلومتر بر ساعت است.", 52f, 224f, EmeraldEco),
          WalkthroughPoi("m_poi_rahyar", "مرکز آموزش و پژوهش رهیار", "CH-EDU-01", "آموزش و پژوهش", "ساختمان‌ها و محوطه هندسی زاویه‌دار مرکز آموزش تخصصی و پژوهش‌های فنی چادرملو در ضلع جنوب‌شرقی بلوار اصلی.", listOf("موقعیت" to "ضلع جنوب‌شرقی مجتمع", "کاربری" to "کلاس‌های فنی و کارگاهی"), "در مسیرهای عابر پیاده محوطه آموزشی حق تقدم با فراگیران است.", 202f, 136f, EmeraldEco),
          WalkthroughPoi("m_poi_arfa", "کارخانه آهن و فولاد ارفع", "CH-IND-ARFA", "فولادسازی", "واحد ذوب قوس الکتریکی (EAF)، ریخته‌گری مداوم، گنبد انبار مواد و شبکه راه‌های داخلی ضلع غربی مجتمع چادرملو.", listOf("موقعیت" to "ضلع غربی بلوار اصلی", "واحدها" to "ذوب، CCM و تیکنر"), "ورود به محوطه ذوب نیازمند لباس ضدحریق و کلاه ایمنی است.", -162f, 128f, IronTerracotta),
          WalkthroughPoi("m_poi_ghadir", "آهن و فولاد غدیر ایرانیان (واحد انبارها)", "CH-IND-GHD", "احیا مستقیم و انبار", "واحد انبارهای آبی و مجتمع احیای مستقیم غدیر ایرانیان در شمال‌غربی بلوار اصلی مجتمع چادرملو.", listOf("بخش" to "واحد انبارها و DRI", "موقعیت" to "شمال فولاد ارفع"), "در نزدیکی انبارها به تردد لیفتراک‌ها و جرثقیل‌ها دقت کنید.", -155f, -102f, IndustrialCyan),
          WalkthroughPoi("m_poi_pellet", "گندله‌سازی اردکان و کارخانجات فولاد", "CH-IND-PEL", "تولید مرکزی", "قلب صنعتی مجتمع شامل گندله‌سازی ۳.۴ میلیون تنی اردکان، مگامدول DRI چادرملو و حوضچه‌های ذخیره آب صنعتی.", listOf("ظرفیت گندله" to "۳.۴ میلیون تن/سال", "DRI" to "۱.۵۵ میلیون تن/سال"), "در محوطه فرآیندی استفاده از ماسک گردوغبار و گوشی ایمنی الزامی است.", -52f, -218f, ChadormaluAmber),
          WalkthroughPoi("m_poi_sarv", "نیروگاه سیکل ترکیبی سرو و پست ۴۰۰kV", "CH-IND-CCPP", "نیروگاه", "واحدهای گازی و بخار ۴۹۲ MW سرو، مخازن استوانه‌ای دوگانه، کندانسور هوایی ACC و پست ۴۰۰/۲۳۰/۶۳kV سرو.", listOf("ظرفیت" to "۴۹۲ MW ISO", "پست برق" to "400/230/63 kV"), "رعایت حریم فشارقوی و مجوز کار PTW پیش از ورود به پست و توربین ضروری است.", 330f, -92f, IndustrialCyan),
          WalkthroughPoi("m_poi_solar", "نیروگاه خورشیدی امید ۱ و ۲", "50PVS", "انرژی پاک", "مزارع خورشیدی چادرملو در ضلع شرقی مجتمع صنعتی با ردیف‌های مورب ردیاب تک‌محوره و پنل‌های Half-Cell.", listOf("ظرفیت" to "۱۰+۱۰ MW", "جهت‌گیری" to "مورب موازی"), "از عبور نزدیک ردیاب‌های در حال چرخش و تابلوهای DC بدون عایق خودداری کنید.", 452f, -210f, SolarSunGold),
        ),
    )

  /**
   * 2. SARV CCPP — Faithfully built from user's Sarv_CCPP__c68c6d69.png!
   */
  private val sarvWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_ccpp_sarv",
      shortTitleFa = "سیکل ترکیبی سرو",
      titleFa = "نیروگاه سیکل ترکیبی سرو (۴۹۲ MW)",
      subtitleFa = "مخازن دوقلو، محور درختی، بلوک Work (توربین + ACC)، سوله آبی و انبارهای غربی",
      badgeText = "۴۹۲ MW",
      mapPin = IndustrialCompaniesRepository.sarvCcppPin,
      aerialRenderRes = R.drawable.img_aerial3d_sarv_exact_1798137999654,
      hasExactAerialMatch = true,
      worldHalfWidth = 380f,
      worldHalfDepth = 360f,
      spawnX = 96f,
      spawnY = 140f,
      vehicleSpawnX = 114f,
      vehicleSpawnY = 90f,
      vehicleNameFa = "خودرو گشت بهره‌برداری سرو",
      groundBaseColor = Color(0xFFD9BE98),
      groundAccentColor = Color(0xFFC6A97F),
      accentColor = IndustrialCyan,
      defaultZoom = 1.38f,
      apronRects =
        listOf(
          // Twin tanks bund compound (bottom center matching Sarv_CCPP screenshot!)
          WalkthroughApron(8f, 208f, 118f, 82f, Color(0xFFCCB28D), hasFenceBorder = true, label = "مخازن سوخت/آب"),
          // Main Turbine / HRSG / ACC compound ("Work" NE area)
          WalkthroughApron(125f, -145f, 178f, 152f, Color(0xFFB5BAC1), hasFenceBorder = true, label = "بلوک اصلی سرو"),
          // Control / Blue shed yard below Work
          WalkthroughApron(118f, 8f, 78f, 128f, Color(0xFFAAB2BC), hasFenceBorder = true),
          // NW blue roof auxiliary yard
          WalkthroughApron(-168f, -162f, 165f, 132f, Color(0xFFC7B293), hasFenceBorder = true),
          // West industrial yard
          WalkthroughApron(-182f, 88f, 146f, 232f, Color(0xFFBEB09B), hasFenceBorder = true),
        ),
      roads =
        listOf(
          // Bottom east-west perimeter main road
          WalkthroughRoad(listOf(-355f to 275f, 355f to 275f), 26f, isBoulevard = true),
          // Central north-south tree-lined road rising past tanks -> control -> Work block
          WalkthroughRoad(listOf(92f to 275f, 92f to -65f, 125f to -65f, 125f to -235f), 22f, isBoulevard = true),
          // Horizontal road between tanks and Work
          WalkthroughRoad(listOf(-155f to 96f, 92f to 96f, 275f to 96f), 16f),
          // Tank perimeter ring
          WalkthroughRoad(listOf(-68f to 275f, -68f to 158f, 68f to 158f, 68f to 275f), 14f),
          // East solar service curving road
          WalkthroughRoad(listOf(188f to 275f, 232f to 145f, 268f to 10f, 305f to -210f), 16f),
          // West yard branching streets matching Sarv_CCPP grey lines!
          WalkthroughRoad(listOf(-135f to 235f, -135f to -55f, -268f to -55f), 14f),
          WalkthroughRoad(listOf(-135f to 55f, -245f to 42f), 12f),
          WalkthroughRoad(listOf(-135f to 145f, -238f to 145f), 12f),
          WalkthroughRoad(listOf(-135f to -25f, -45f to -25f), 12f),
          // Top perimeter avenue
          WalkthroughRoad(listOf(-330f to -275f, 330f to -275f), 16f),
        ),
      treeRows =
        listOf(
          WalkthroughTreeRow(listOf(74f to 250f, 74f to -50f), spacing = 22f, radius = 6.5f),
          WalkthroughTreeRow(listOf(110f to 250f, 110f to 75f), spacing = 22f, radius = 6.5f),
        ),
      structures =
        listOf(
          // Iconic twin cylindrical storage tanks inside bottom bund
          WalkthroughStructure("s_tank_1", WalkthroughStructureKind.CYLINDRICAL_TANK, -18f, 208f, 44f, 44f, 42f, Color(0xFFEDE2CC), Color(0xFFDCCCAE), ChadormaluAmber, label = "مخزن ۱"),
          WalkthroughStructure("s_tank_2", WalkthroughStructureKind.CYLINDRICAL_TANK, 34f, 208f, 44f, 44f, 44f, Color(0xFFEDE2CC), Color(0xFFDCCCAE), ChadormaluAmber, label = "مخزن ۲"),
          // Blue roof control/workshop buildings along central corridor
          WalkthroughStructure("s_ctrl_1", WalkthroughStructureKind.BUILDING, 128f, -14f, 34f, 24f, 22f, Color(0xFFEEE3CE), Color(0xFFD4C5AB), ChadormaluAmber),
          WalkthroughStructure("s_ctrl_blue", WalkthroughStructureKind.BLUE_SHED, 124f, 22f, 32f, 22f, 20f, Color(0xFF1D6FC2), Color(0xFFF1F5F9), IndustrialCyan, label = "ساختمان آبی"),
          WalkthroughStructure("s_ctrl_2", WalkthroughStructureKind.BUILDING, 134f, 56f, 42f, 20f, 20f, Color(0xFFEEE3CE), Color(0xFFD4C5AB), EmeraldEco),
          // Main Gas Turbine Halls (G11/G12) + HRSG + ACC bank ("Work")
          WalkthroughStructure("s_gt_1", WalkthroughStructureKind.TURBINE_HALL, 92f, -155f, 84f, 36f, 46f, Color(0xFFE2E8F0), Color(0xFF94A3B8), IndustrialCyan, label = "توربین V94.2"),
          WalkthroughStructure("s_hrsg_1", WalkthroughStructureKind.HRSG_BLOCK, 118f, -206f, 44f, 28f, 66f, Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF38BDF8), label = "HRSG"),
          WalkthroughStructure("s_acc", WalkthroughStructureKind.ACC_BANK, 178f, -152f, 48f, 74f, 32f, Color(0xFF475569), Color(0xFF334155), Color(0xFF38BDF8), label = "ACC"),
          // Iconic long blue-roof building NW (matches Sarv_CCPP!)
          WalkthroughStructure("s_nw_blue", WalkthroughStructureKind.BLUE_SHED, -172f, -182f, 112f, 32f, 30f, Color(0xFF1E5ED8), Color(0xFFE2E8F0), IndustrialCyan, label = "سالن تأسیسات غربی"),
          // West industrial yard buildings
          WalkthroughStructure("s_wy_1", WalkthroughStructureKind.BUILDING, -178f, 24f, 42f, 28f, 22f, Color(0xFFCBD5E1), Color(0xFF94A3B8), EmeraldEco),
          WalkthroughStructure("s_wy_2", WalkthroughStructureKind.BLUE_SHED, -172f, 88f, 38f, 26f, 22f, Color(0xFF0284C7), Color(0xFFE2E8F0), IndustrialCyan),
          WalkthroughStructure("s_wy_3", WalkthroughStructureKind.SUBSTATION_SKID, -212f, 152f, 46f, 26f, 20f, Color(0xFFE2E8F0), Color(0xFFCBD5E1), ChadormaluAmber),
          // Gatehouse at bottom junction
          WalkthroughStructure("s_gate", WalkthroughStructureKind.GATE_HOUSE, 56f, 245f, 22f, 16f, 16f, Color(0xFFE2E8F0), Color(0xFFCBD5E1), EmeraldEco),
        ) +
          // Neighboring Omid Power Plant PV strips along far-east border
          angledSolarBand("s_omid_edge", 318f, -45f, count = 7, rowLen = 58f, rowDepth = 10f, stepX = 0f, stepY = 24f, angleDeg = -18f) +
          lampPosts("sarv", listOf(92f to 165f, 92f to 42f, 92f to -45f, 125f to -118f, -68f to 158f, -135f to 96f, 220f to 145f)),
      pois =
        listOf(
          WalkthroughPoi("sp_tanks", "مخازن دوقلوی ذخیره نیروگاه سرو", "00MBN10BB001", "ذخیره‌سازی", "دو مخزن استوانه‌ای بزرگ داخل حوضچه حفاظتی ضلع جنوبی نیروگاه سیکل ترکیبی سرو.", listOf("چیدمان" to "۲ مخزن در حوضچه Bund", "کاربری" to "سوخت جایگزین و آب"), "در اطراف مخازن استعمال دخانیات و ابزار جرقه‌زا ممنوع است.", 8f, 148f, ChadormaluAmber),
          WalkthroughPoi("sp_ctrl", "ساختمان آبی و اتاق‌های پشتیبانی", "00UKA10", "بهره‌برداری", "محوطه ساختمان‌های اداری، انبار ابزار و اتاق‌های کنترل در امتداد جاده اصلی درخت‌کاری‌شده.", listOf("موقعیت" to "شرق بلوار درخت‌کاری‌شده", "دسترسی" to "مستقیم به بلوک اصلی"), "سرعت مجاز تردد خودرو در محوطه داخلی ۲۰ km/h است.", 102f, 22f, IndustrialCyan),
          WalkthroughPoi("sp_work", "بلوک اصلی توربین V94.2، HRSG و ACC", "11MBA / 10MAW", "تولید اصلی", "سالن توربین‌های گازی زیمنس، بویلرهای بازیاب حرارت و بانک کندانسور هوایی (ACC) در ضلع شمال‌شرقی.", listOf("توان کل" to "۴۹۲ MW ISO", "توربین گاز" to "SGT5-2000E"), "استفاده از گوشی ایمنی و کلاه در تمام بخش‌های بلوک اصلی ضروری است.", 125f, -108f, IndustrialCyan),
          WalkthroughPoi("sp_nw", "سالن تأسیسات آبی شمال‌غربی", "00UKA25", "پشتیبانی فنی", "سوله کشیده آبی‌رنگ در ضلع شمال‌غربی سایت نیروگاه جهت تعمیرات و نگهداری تجهیزات.", listOf("سقف" to "آبی صنعتی", "موقعیت" to "ضلع شمال‌غربی"), "هنگام عبور از مسیرهای انبار به تردد جرثقیل و لیفتراک توجه کنید.", -172f, -142f, IndustrialCyan),
          WalkthroughPoi("sp_omid", "نیروگاه خورشیدی امید (حاشیه شرقی)", "50PVS10", "نیروگاه خورشیدی", "ردیف‌های پنل فتوولتائیک نیروگاه خورشیدی امید که دقیقاً در امتداد ضلع شرقی سرو قرار دارند.", listOf("ظرفیت" to "۱۰ MW", "مجاورت" to "ضلع شرقی جاده سرو"), "تردد داخل مزرعه خورشیدی با هماهنگی اتاق فرمان انجام شود.", 285f, -20f, SolarSunGold),
        ),
    )

  /**
   * 3. SOLAR OMID 1 & 2 — Faithfully built from user's Solar_1_omid_a3ea4789.png & Solar_2_64773751.png!
   */
  private val solarOmidWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_solar_omid",
      shortTitleFa = "خورشیدی امید ۱و۲",
      titleFa = "نیروگاه‌های خورشیدی امید ۱ و ۲",
      subtitleFa = "ردیف‌های مورب واقعی، حوضچه‌های شمالی، جاده مرکزی و ساختمان کنترل آبی",
      badgeText = "۱۰+۱۰ MW",
      mapPin = SolarPlantsPortfolioRepository.omidMapPin,
      aerialRenderRes = R.drawable.img_aerial3d_omid_exact_1798137999026,
      hasExactAerialMatch = true,
      worldHalfWidth = 420f,
      worldHalfDepth = 360f,
      spawnX = 4f,
      spawnY = 122f,
      vehicleSpawnX = 4f,
      vehicleSpawnY = 162f,
      vehicleNameFa = "باگی گشت و سولارواش امید",
      groundBaseColor = Color(0xFFDAB687),
      groundAccentColor = Color(0xFFC7A06F),
      accentColor = SolarSunGold,
      defaultZoom = 1.32f,
      apronRects =
        listOf(
          // Left site: Omid 1 (NW-SE angled solar rows, horizontal divider road, SW blue control building)
          WalkthroughApron(-180f, 0f, 290f, 440f, Color(0xFFD7B282), hasFenceBorder = true, label = "خورشیدی امید ۱ (۱۰MW)"),
          // Right site: Omid 2 (NE-SW angled solar rows, two dark ponds at NE corner!)
          WalkthroughApron(185f, 0f, 290f, 440f, Color(0xFFD5AF7F), hasFenceBorder = true, label = "خورشیدی امید ۲ (پرتو)"),
        ),
      roads =
        listOf(
          // Perimeter outer road surrounding both solar sites
          WalkthroughRoad(listOf(-338f to 240f, 345f to 240f, 345f to -240f, -338f to -240f, -338f to 240f), 18f, isDirt = true),
          // Central corridor separating Omid 1 & Omid 2
          WalkthroughRoad(listOf(4f to 260f, 4f to -260f), 26f, isBoulevard = true),
          // Omid 1 exact horizontal divider road between North & South half (Solar_2 screenshot!)
          WalkthroughRoad(listOf(-325f to 4f, -35f to 4f), 16f),
          // Omid 1 west vertical service edge road
          WalkthroughRoad(listOf(-305f to 220f, -305f to -220f), 14f),
          // Omid 2 vertical service road turning west at bottom (Solar_1_omid screenshot!)
          WalkthroughRoad(listOf(212f to -235f, 212f to 198f, 48f to 198f), 15f),
          WalkthroughRoad(listOf(212f to -45f, 165f to -45f), 12f),
        ),
      treeRows =
        listOf(
          WalkthroughTreeRow(listOf(4f to 220f, 4f to -200f), spacing = 42f, radius = 5.5f),
        ),
      structures =
        listOf(
          // Omid 1 SW blue-roof control/inverter station (matches Solar_2 screenshot!)
          WalkthroughStructure("o1_ctrl", WalkthroughStructureKind.BLUE_SHED, -282f, 202f, 42f, 24f, 22f, Color(0xFF1D6FC2), Color(0xFFF1F5F9), IndustrialCyan, label = "کنترل امید ۱"),
          // Omid 1 scattered small inverter skids
          WalkthroughStructure("o1_inv1", WalkthroughStructureKind.SUBSTATION_SKID, -198f, -182f, 14f, 12f, 14f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          WalkthroughStructure("o1_inv2", WalkthroughStructureKind.SUBSTATION_SKID, -188f, -34f, 14f, 12f, 14f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          WalkthroughStructure("o1_inv3", WalkthroughStructureKind.SUBSTATION_SKID, -192f, 68f, 14f, 12f, 14f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          WalkthroughStructure("o1_inv4", WalkthroughStructureKind.SUBSTATION_SKID, -155f, 195f, 14f, 12f, 14f, Color(0xFFF1F5F9), Color(0xFFCBD5E1), SolarSunGold),
          // Omid 2 two iconic dark green/black water evaporation ponds at NE corner (matches Solar_1_omid!)
          WalkthroughStructure("o2_pond1", WalkthroughStructureKind.WATER_POND, 268f, -190f, 68f, 42f, 4f, Color(0xFF0B3A35), Color(0xFF334155), Color(0xFF2DD4BF), collidable = false, label = "حوضچه آب"),
          WalkthroughStructure("o2_pond2", WalkthroughStructureKind.WATER_POND, 268f, -138f, 68f, 42f, 4f, Color(0xFF112D1E), Color(0xFF334155), Color(0xFF10B981), collidable = false),
          // Weather mast between both plants
          WalkthroughStructure("o_meteo", WalkthroughStructureKind.WEATHER_MAST, 36f, 22f, 6f, 6f, 52f, Color(0xFF38BDF8), Color(0xFF94A3B8), Color(0xFF38BDF8), collidable = false, label = "دکل Lufft"),
          // Omid 2 gate / control box
          WalkthroughStructure("o2_ctrl", WalkthroughStructureKind.SUBSTATION_SKID, 168f, 206f, 28f, 18f, 18f, Color(0xFFEDE2CC), Color(0xFFD6C5AE), ChadormaluAmber, label = "کنترل امید ۲"),
        ) +
          // Omid 1: Diagonal NW-SE rows split north & south (angleDeg = 42f matches Solar_2!)
          angledSolarBand("o1_n", -178f, -110f, count = 8, rowLen = 132f, rowDepth = 9f, stepX = 24f, stepY = 0f, angleDeg = 42f) +
          angledSolarBand("o1_s", -178f, 108f, count = 8, rowLen = 132f, rowDepth = 9f, stepX = 24f, stepY = 0f, angleDeg = 42f) +
          // Omid 2: Diagonal NE-SW rows in two staggered bands (angleDeg = -34f matches Solar_1_omid!)
          angledSolarBand("o2_w", 118f, -90f, count = 6, rowLen = 108f, rowDepth = 9f, stepX = 0f, stepY = 26f, angleDeg = -34f) +
          angledSolarBand("o2_e", 252f, 28f, count = 8, rowLen = 108f, rowDepth = 9f, stepX = 0f, stepY = 26f, angleDeg = -34f) +
          angledSolarBand("o2_sw", 118f, 108f, count = 5, rowLen = 96f, rowDepth = 9f, stepX = 0f, stepY = 24f, angleDeg = -34f) +
          lampPosts("omid", listOf(4f to 165f, 4f to 25f, 4f to -145f, -282f to 175f, 212f to 145f, 212f to -85f)),
      pois =
        listOf(
          WalkthroughPoi("op_omid1", "نیروگاه خورشیدی امید ۱ (۱۰ MW)", "50PVS-OMID1", "ردیاب تک‌محوره", "آرایه‌های مورب NW-SE در دو بخش شمالی و جنوبی با جاده میانی افقی و ساختمان کنترل آبی در گوشه جنوب‌غربی.", listOf("پنل‌ها" to "۲۸٬۶۸۴ عدد", "ردیاب" to "DEGER EKS1"), "در نزدیکی استرینگ‌های DC هنگام آفتاب‌تابش احتیاط کنید.", -175f, 16f, SolarSunGold),
          WalkthroughPoi("op_o1_ctrl", "ساختمان آبی کنترل و اینورتر امید ۱", "50BRU-01", "اتاق کنترل", "ایستگاه جمع‌آوری توان، تابلوهای ACCB و مانیتورینگ اینورترهای KACO در گوشه جنوب‌غربی سایت امید ۱.", listOf("اینورتر" to "۲۰۲ واحد KACO", "ACCB" to "۵۰ تابلو"), "پیش از کار روی تابلوهای AC/DC مجوز LOTO دریافت کنید.", -272f, 168f, IndustrialCyan),
          WalkthroughPoi("op_omid2", "نیروگاه خورشیدی امید ۲ (پرتو • ۱۰ MW)", "50PVS-OMID2", "پایه ثابت", "بلوک‌های مورب NE-SW با جاده سرتاسری داخلی و مسیر گردش ربات شستشو مطابق نقشه گوگل.", listOf("ظرفیت" to "۱۰ MW AC", "آرایش" to "ردیف‌های موازی مورب"), "در جاده مرکزی مراقب عبور خودروهای خدماتی و سولارواش باشید.", 185f, 12f, ChadormaluAmber),
          WalkthroughPoi("op_ponds", "حوضچه‌های ذخیره آب شمال‌شرقی امید ۲", "50GCA-POND", "تأمین آب شستشو", "دو حوضچه تاریک ذخیره و ته‌نشینی آب جهت شستشوی دوره‌ای پنل‌های خورشیدی در گوشه شمال‌شرقی سایت.", listOf("تعداد" to "۲ حوضچه", "کاربری" to "ذخیره آب سولارواش"), "لبه حوضچه‌ها لغزنده است؛ فاصله ایمن را حفظ کنید.", 225f, -155f, Color(0xFF2DD4BF)),
        ),
    )

  /**
   * 4. SARV 400/230/63 kV POWER SUBSTATION — Faithfully built from user's Sub_station__b1803a6a.png!
   */
  private val substationWorld: WalkthroughWorldSpec =
    WalkthroughWorldSpec(
      id = "walk_substation_sarv",
      shortTitleFa = "پست ۴۰۰kV سرو",
      titleFa = "پست برق ۴۰۰/۲۳۰/۶۳ کیلوولت سرو",
      subtitleFa = "کلیدخانه ۴۰۰kV غربی، بی‌های ۲۳۰/۶۳kV شرقی، جاده نردبانی و برج‌های انتقال",
      badgeText = "400/230kV",
      mapPin =
        GoogleMapPin(
          placeTitleFa = "Sarv 400/230/63 kV Power Substation",
          addressFa = "مجاور نیروگاه سیکل ترکیبی سرو، اردکان",
          mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3935,53.7295",
          latitude = 32.3935,
          longitude = 53.7295,
        ),
      aerialRenderRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
      hasExactAerialMatch = false,
      worldHalfWidth = 360f,
      worldHalfDepth = 360f,
      spawnX = -10f,
      spawnY = 195f,
      vehicleSpawnX = -10f,
      vehicleSpawnY = 135f,
      vehicleNameFa = "خودرو بازرسی فشارقوی پست سرو",
      groundBaseColor = Color(0xFFC6C1B8),
      groundAccentColor = Color(0xFFADA89F),
      accentColor = Color(0xFF38BDF8),
      defaultZoom = 1.38f,
      apronRects =
        listOf(
          // Main gravel switchyard fenced plot
          WalkthroughApron(0f, 0f, 440f, 520f, Color(0xFF9EA5AF), hasFenceBorder = true),
          // West 400kV switchyard gravel deck
          WalkthroughApron(-120f, -60f, 175f, 145f, Color(0xFF8C949E), label = "400 kV Bay"),
          // East 230/63kV switchyard deck
          WalkthroughApron(62f, 25f, 130f, 345f, Color(0xFF8C949E), label = "230 / 63 kV"),
        ),
      roads =
        listOf(
          // Exact outer ring & north access road from Sub_station__b1803a6a.png!
          WalkthroughRoad(listOf(-205f to 228f, -10f to 228f, -10f to -190f, -198f to -190f, -198f to 28f), 16f, isConcrete = true),
          WalkthroughRoad(listOf(-10f to -190f, 138f to -190f, 138f to 228f, -10f to 228f), 16f, isConcrete = true),
          // North-east spur road
          WalkthroughRoad(listOf(138f to -190f, 212f to -190f, 212f to -238f), 14f, isConcrete = true),
          // Exact horizontal ladder cross-aisles inside the 230/63kV east bay!
          WalkthroughRoad(listOf(-10f to -130f, 138f to -130f), 11f, isConcrete = true, hasCenterLine = false),
          WalkthroughRoad(listOf(-10f to -65f, 138f to -65f), 11f, isConcrete = true, hasCenterLine = false),
          WalkthroughRoad(listOf(-10f to 0f, 138f to 0f), 11f, isConcrete = true, hasCenterLine = false),
          WalkthroughRoad(listOf(-10f to 65f, 138f to 65f), 11f, isConcrete = true, hasCenterLine = false),
          WalkthroughRoad(listOf(-10f to 130f, 138f to 130f), 11f, isConcrete = true, hasCenterLine = false),
          WalkthroughRoad(listOf(-10f to 180f, 138f to 180f), 11f, isConcrete = true, hasCenterLine = false),
        ),
      structures =
        listOf(
          // Iconic beige control & relay building at north end of east bay!
          WalkthroughStructure("sub_relay_n", WalkthroughStructureKind.BUILDING, 24f, -162f, 24f, 44f, 24f, Color(0xFFEEE0C2), Color(0xFFD9C7A3), ChadormaluAmber, label = "اتاق رله و کنترل"),
          WalkthroughStructure("sub_aux_ne", WalkthroughStructureKind.BUILDING, 195f, -172f, 42f, 16f, 20f, Color(0xFFEEE0C2), Color(0xFFD9C7A3), IndustrialCyan),
          // West 400kV parallel gantry bays
          WalkthroughStructure("sub_400_1", WalkthroughStructureKind.SUBSTATION_BAY, -118f, -108f, 148f, 34f, 28f, Color(0xFFCBD5E1), Color(0xFF64748B), IndustrialCyan),
          WalkthroughStructure("sub_400_2", WalkthroughStructureKind.SUBSTATION_BAY, -118f, -52f, 148f, 34f, 28f, Color(0xFFCBD5E1), Color(0xFF64748B), IndustrialCyan),
          WalkthroughStructure("sub_400_3", WalkthroughStructureKind.SUBSTATION_BAY, -118f, 4f, 148f, 34f, 28f, Color(0xFFCBD5E1), Color(0xFF64748B), IndustrialCyan),
          // East 230/63kV bay rows + transformers
          WalkthroughStructure("sub_230_1", WalkthroughStructureKind.SUBSTATION_BAY, 64f, -96f, 118f, 34f, 24f, Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFF38BDF8)),
          WalkthroughStructure("sub_230_2", WalkthroughStructureKind.SUBSTATION_BAY, 64f, -32f, 118f, 34f, 24f, Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFF38BDF8)),
          WalkthroughStructure("sub_230_3", WalkthroughStructureKind.SUBSTATION_BAY, 64f, 34f, 118f, 34f, 24f, Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFF38BDF8)),
          WalkthroughStructure("sub_230_4", WalkthroughStructureKind.SUBSTATION_BAY, 64f, 98f, 118f, 34f, 24f, Color(0xFFCBD5E1), Color(0xFF64748B), EmeraldEco),
          WalkthroughStructure("sub_230_5", WalkthroughStructureKind.SUBSTATION_BAY, 64f, 155f, 118f, 30f, 22f, Color(0xFFCBD5E1), Color(0xFF64748B), EmeraldEco),
          // North-east auxiliary bay
          WalkthroughStructure("sub_ne_bay", WalkthroughStructureKind.SUBSTATION_BAY, 118f, -222f, 148f, 28f, 22f, Color(0xFFCBD5E1), Color(0xFF64748B), ChadormaluAmber),
          // Main Power Transformers
          WalkthroughStructure("sub_tr1", WalkthroughStructureKind.SUBSTATION_SKID, 20f, -65f, 20f, 18f, 24f, Color(0xFFF1F5F9), Color(0xFF94A3B8), ChadormaluAmber, label = "ترانس T1"),
          WalkthroughStructure("sub_tr2", WalkthroughStructureKind.SUBSTATION_SKID, 20f, 34f, 20f, 18f, 24f, Color(0xFFF1F5F9), Color(0xFF94A3B8), ChadormaluAmber, label = "ترانس T2"),
          WalkthroughStructure("sub_tr3", WalkthroughStructureKind.SUBSTATION_SKID, 20f, 130f, 20f, 18f, 24f, Color(0xFFF1F5F9), Color(0xFF94A3B8), ChadormaluAmber),
        ) +
          // Outer HV transmission towers (matching north, west, east edges of Sub_station screenshot!)
          towerRow(
            "sub_twr",
            listOf(
              -120f to -285f, -45f to -285f, 35f to -285f, 115f to -285f,
              -245f to -130f, -245f to -40f, -245f to 55f, -245f to 160f,
              185f to -75f, 185f to 25f, 185f to 125f,
            ),
          ) +
          lampPosts("sub", listOf(-10f to 180f, -10f to 65f, -10f to -65f, -10f to -175f, 138f to 0f)),
      pois =
        listOf(
          WalkthroughPoi("sub_p_400", "کلیدخانه ۴۰۰ کیلوولت (ضلع غربی)", "00BCC-400", "فشارقوی", "بی‌های موازی ۴۰۰kV با گانتری‌های فولادی، بریکرهای SF6 و خطوط اتصال به نیروگاه سرو.", listOf("سطح ولتاژ" to "۴۰۰ kV", "تعداد ردیف" to "۳ بی اصلی"), "خطر قوس الکتریکی و ولتاژ القایی؛ فاصله ایمنی را رعایت کنید.", -118f, 35f, IndustrialCyan),
          WalkthroughPoi("sub_p_230", "کلیدخانه ۲۳۰/۶۳ کیلوولت و جاده نردبانی", "00BBE-230", "انتقال", "شبکه منظم ۶ خیابان عرضی برای دسترسی به بریکرها، ترانسفورماتورهای جریان و ولتاژ و باس‌های خروجی.", listOf("سطح ولتاژ" to "230 / 63 kV", "آرایش" to "نردبانی ۶ ردیفه"), "قبل از نزدیک‌شدن به هر بی وضعیت ایزولاتورها و کلید زمین را بررسی کنید.", 64f, 65f, Color(0xFF38BDF8)),
          WalkthroughPoi("sub_p_ctrl", "ساختمان اتاق رله، کنترل و حفاظت", "00CYA-SUB", "مرکز فرمان", "ساختمان بژرنگ شمال پست شامل رله‌های دیفرانسیل، دیستانس، اسکادا و باتری‌خانه DC.", listOf("موقعیت" to "انتهای شمالی جاده اصلی", "حفاظت" to "رله‌های دیجیتال"), "ورود به اتاق رله تنها با مجوز دیسپاچینگ مجاز است.", 24f, -118f, ChadormaluAmber),
        ),
    )

  /**
   * 5. MINING & CONCENTRATOR COMPLEX (Chadormalu, Yazd)
   */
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
      worldHalfWidth = 360f,
      worldHalfDepth = 320f,
      spawnX = 24f,
      spawnY = 128f,
      vehicleSpawnX = 72f,
      vehicleSpawnY = 122f,
      vehicleNameFa = "پیکاپ ایمنی معدن چادرملو",
      groundBaseColor = Color(0xFFB8926E),
      groundAccentColor = Color(0xFF967150),
      accentColor = ChadormaluAmber,
      defaultZoom = 1.38f,
      apronRects =
        listOf(
          WalkthroughApron(-155f, 35f, 195f, 220f, Color(0xFF7D5A3F), hasFenceBorder = true, label = "پیت روباز معدن"),
          WalkthroughApron(145f, -35f, 220f, 175f, Color(0xFF8E9AA6), hasFenceBorder = true, label = "کارخانه تغلیظ"),
        ),
      roads =
        listOf(
          WalkthroughRoad(listOf(-250f to 175f, -45f to 155f, 75f to 122f, 175f to 82f, 285f to 25f), 28f, isBoulevard = true),
          WalkthroughRoad(listOf(42f to 130f, 52f to -45f, 195f to -155f), 22f),
        ),
      structures =
        listOf(
          WalkthroughStructure("mine_crusher", WalkthroughStructureKind.BUILDING, -32f, 92f, 44f, 34f, 38f, Color(0xFFCBD5E1), Color(0xFF64748B), ChadormaluAmber, label = "سنگ‌شکن"),
          WalkthroughStructure("mine_conveyor", WalkthroughStructureKind.CONVEYOR, 38f, 28f, 118f, 14f, 22f, Color(0xFFE2E8F0), Color(0xFF475569), IronTerracotta, collidable = false),
          WalkthroughStructure("mine_sag_hall", WalkthroughStructureKind.TURBINE_HALL, 134f, -46f, 112f, 54f, 52f, Color(0xFFE2E8F0), Color(0xFF94A3B8), IndustrialCyan, label = "آسیاب SAG/Ball"),
          WalkthroughStructure("mine_dome", WalkthroughStructureKind.DOME, 86f, -158f, 68f, 68f, 48f, Color(0xFFE2E8F0), Color(0xFFCBD5E1), ChadormaluAmber, label = "گنبد کنسانتره"),
          WalkthroughStructure("mine_thick_1", WalkthroughStructureKind.THICKENER, 190f, 78f, 56f, 56f, 20f, Color(0xFF0E7490), Color(0xFFCBD5E1), Color(0xFF22D3EE), label = "تیکنر ۱"),
          WalkthroughStructure("mine_thick_2", WalkthroughStructureKind.THICKENER, 252f, 38f, 52f, 52f, 20f, Color(0xFF0E7490), Color(0xFFCBD5E1), Color(0xFF22D3EE), label = "تیکنر ۲"),
          WalkthroughStructure("mine_office", WalkthroughStructureKind.BLUE_SHED, -10f, -68f, 48f, 28f, 24f, Color(0xFF1D6FC2), Color(0xFFE2E8F0), IndustrialCyan, label = "دفتر فنی معدن"),
        ) +
          lampPosts("mine", listOf(-25f to 148f, 78f to 118f, 165f to 82f, 54f to -18f, 132f to -108f)),
      pois =
        listOf(
          WalkthroughPoi("poi_mine_crusher", "سنگ‌شکن اولیه ژیراتوری", "CH-MIN-CRU", "خردایش", "دریافت سنگ‌آهن خام از دامپتراک‌ها با ظرفیت تا ۱٬۶۰۰ تن در ساعت.", listOf("ظرفیت" to "۱۶۰۰ تن/ساعت", "ذخیره معدن" to "۳۲۰ میلیون تن"), "در محدوده تخلیه دامپتراک‌ها احتیاط کامل الزامی است.", -32f, 132f, ChadormaluAmber),
          WalkthroughPoi("poi_mine_conc", "سالن آسیاب SAG/Ball و تغلیظ", "CH-MIN-CON", "فرآوری", "تولید سالانه بیش از ۱۰ میلیون تن کنسانتره سنگ‌آهن با جداکننده‌های مغناطیسی.", listOf("تولید سالانه" to "+۱۰ میلیون تن", "فناوری" to "LIMS / WHIMS"), "حفاظ گوش، عینک و ماسک گردوغبار اجباری است.", 134f, -4f, IndustrialCyan),
          WalkthroughPoi("poi_mine_thick", "تیکنرهای بازیافت آب صنعتی", "CH-MIN-THK", "بازیافت آب", "بازگردانی حداکثری آب فرآیندی به مدار تولید در اقلیم کویری.", listOf("کاربری" to "کاهش مصرف آب خام"), "روی پل گردان تیکنر حتماً از نرده‌های ایمنی استفاده کنید.", 190f, 118f, Color(0xFF22D3EE)),
        ),
    )

  private const val EARTH_METERS_PER_LAT_DEG = 111_320.0

  private fun WalkthroughWorldSpec.withRealGoogleMapsScale(
    layoutSpread: Float,
    footprintScale: Float,
    roadWidthScale: Float,
    heightScale: Float,
    metersPerUnit: Float,
    satelliteZoom: Int,
  ): WalkthroughWorldSpec {
    val newHalfW = worldHalfWidth * layoutSpread
    val newHalfD = worldHalfDepth * layoutSpread
    val realW = (newHalfW * 2f * metersPerUnit).toInt()
    val realD = (newHalfD * 2f * metersPerUnit).toInt()
    val latSpanPerUnit = metersPerUnit.toDouble() / EARTH_METERS_PER_LAT_DEG
    val lngMetersPerDeg = (EARTH_METERS_PER_LAT_DEG * cos(Math.toRadians(mapPin.latitude))).coerceAtLeast(20_000.0)
    val lngSpanPerUnit = metersPerUnit.toDouble() / lngMetersPerDeg
    val apronScale = footprintScale + (layoutSpread - footprintScale) * 0.45f
    val scaleLabel =
      if (realW >= 1000 || realD >= 1000) {
        String.format(java.util.Locale.US, "%.1f×%.1f km", realW / 1000f, realD / 1000f)
      } else {
        "${realW}×${realD} m"
      }

    return copy(
      worldHalfWidth = newHalfW,
      worldHalfDepth = newHalfD,
      spawnX = spawnX * layoutSpread,
      spawnY = spawnY * layoutSpread,
      vehicleSpawnX = vehicleSpawnX * layoutSpread,
      vehicleSpawnY = vehicleSpawnY * layoutSpread,
      apronRects =
        apronRects.map { ap ->
          ap.copy(
            x = ap.x * layoutSpread,
            y = ap.y * layoutSpread,
            width = ap.width * apronScale,
            depth = ap.depth * apronScale,
          )
        },
      roads =
        roads.map { r ->
          r.copy(
            points = r.points.map { (px, py) -> (px * layoutSpread) to (py * layoutSpread) },
            width = (r.width * roadWidthScale).coerceAtLeast(r.width + 4f),
          )
        },
      treeRows =
        treeRows.map { tr ->
          tr.copy(
            points = tr.points.map { (tx, ty) -> (tx * layoutSpread) to (ty * layoutSpread) },
            spacing = tr.spacing * (layoutSpread * 0.72f),
            radius = tr.radius * 1.15f,
          )
        },
      structures =
        structures.map { s ->
          val isTinyFixture = s.kind == WalkthroughStructureKind.LAMP || s.kind == WalkthroughStructureKind.WEATHER_MAST
          val fScale = if (isTinyFixture) 1.10f else footprintScale
          val hScale = if (isTinyFixture) 1.15f else heightScale
          s.copy(
            x = s.x * layoutSpread,
            y = s.y * layoutSpread,
            width = s.width * fScale,
            depth = s.depth * fScale,
            height = s.height * hScale,
          )
        },
      pois =
        pois.map { p ->
          p.copy(
            x = p.x * layoutSpread,
            y = p.y * layoutSpread,
          )
        },
      defaultZoom = (defaultZoom * 0.90f).coerceIn(1.0f, 1.38f),
      defaultLatSpanPerUnit = latSpanPerUnit,
      defaultLngSpanPerUnit = lngSpanPerUnit,
      metersPerUnit = metersPerUnit,
      satelliteZoom = satelliteZoom,
      realWidthMeters = realW,
      realDepthMeters = realD,
      mapScaleLabelFa = "مقیاس گوگل‌مپ • $scaleLabel",
    )
  }

  val allWorlds: List<WalkthroughWorldSpec> =
    listOf(
      chadormaluMasterWorld.withRealGoogleMapsScale(
        layoutSpread = 2.60f,
        footprintScale = 1.28f,
        roadWidthScale = 1.40f,
        heightScale = 1.22f,
        metersPerUnit = 1.45f,
        satelliteZoom = 14,
      ),
      sarvWorld.withRealGoogleMapsScale(
        layoutSpread = 2.20f,
        footprintScale = 1.22f,
        roadWidthScale = 1.35f,
        heightScale = 1.18f,
        metersPerUnit = 0.72f,
        satelliteZoom = 16,
      ),
      solarOmidWorld.withRealGoogleMapsScale(
        layoutSpread = 2.15f,
        footprintScale = 1.20f,
        roadWidthScale = 1.35f,
        heightScale = 1.15f,
        metersPerUnit = 0.85f,
        satelliteZoom = 15,
      ),
      substationWorld.withRealGoogleMapsScale(
        layoutSpread = 2.10f,
        footprintScale = 1.18f,
        roadWidthScale = 1.30f,
        heightScale = 1.15f,
        metersPerUnit = 0.58f,
        satelliteZoom = 16,
      ),
      miningWorld.withRealGoogleMapsScale(
        layoutSpread = 2.50f,
        footprintScale = 1.25f,
        roadWidthScale = 1.38f,
        heightScale = 1.20f,
        metersPerUnit = 1.45f,
        satelliteZoom = 15,
      ),
    )

  fun findById(id: String): WalkthroughWorldSpec =
    allWorlds.firstOrNull { it.id == id } ?: allWorlds.first()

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
        WalkthroughStructureKind.PARKING_CANOPY,
        WalkthroughStructureKind.WATER_POND,
        WalkthroughStructureKind.TRANSMISSION_TOWER,
        WalkthroughStructureKind.SUBSTATION_BAY,
        -> Unit
        else -> {
          // Support rotated OBB collision cleanly!
          val rad = Math.toRadians((-s.angleDeg).toDouble())
          val cs = cos(rad).toFloat()
          val sn = sin(rad).toFloat()
          val dx = x - s.x
          val dy = y - s.y
          val lx = dx * cs - dy * sn
          val ly = dx * sn + dy * cs
          val halfW = s.width * 0.5f + radius
          val halfD = s.depth * 0.5f + radius
          if (abs(lx) < halfW && abs(ly) < halfD) {
            collided = true
            val overlapX = halfW - abs(lx)
            val overlapY = halfD - abs(ly)
            val nlx = if (overlapX < overlapY) lx + (if (lx >= 0f) overlapX else -overlapX) else lx
            val nly = if (overlapX < overlapY) ly else ly + (if (ly >= 0f) overlapY else -overlapY)
            x = s.x + nlx * cs + nly * sn
            y = s.y - nlx * sn + nly * cs
          }
        }
      }
    }

    x = x.coerceIn(-world.worldHalfWidth + radius, world.worldHalfWidth - radius)
    y = y.coerceIn(-world.worldHalfDepth + radius, world.worldHalfDepth - radius)
    return WalkthroughCollisionResult(x = x, y = y, collided = collided)
  }

  /**
   * Axis-separated smooth wall-sliding collision: when moving diagonally into a wall,
   * picks the resolved position that preserves the greatest valid forward displacement
   * so players and vehicles slide cleanly along boundaries and obstacle edges.
   */
  fun resolveCollisionWithSlide(
    world: WalkthroughWorldSpec,
    fromX: Float,
    fromY: Float,
    toX: Float,
    toY: Float,
    radius: Float,
  ): WalkthroughCollisionResult {
    val full = resolveCollision(world, toX, toY, radius)
    if (!full.collided) return full
    val slideX = resolveCollision(world, toX, fromY, radius)
    val slideY = resolveCollision(world, fromX, toY, radius)

    val distFull = hypot(full.x - fromX, full.y - fromY)
    val distX = hypot(slideX.x - fromX, slideX.y - fromY)
    val distY = hypot(slideY.x - fromX, slideY.y - fromY)

    val best =
      when {
        distFull >= distX && distFull >= distY -> full
        distX >= distY -> slideX
        else -> slideY
      }
    return WalkthroughCollisionResult(best.x, best.y, collided = true)
  }

  fun worldToLatLng(world: WalkthroughWorldSpec, wx: Float, wy: Float): Pair<Double, Double> {
    val lat = world.mapPin.latitude - wy * world.defaultLatSpanPerUnit
    val lng = world.mapPin.longitude + wx * world.defaultLngSpanPerUnit
    return lat to lng
  }

  fun nearestPoi(
    world: WalkthroughWorldSpec,
    px: Float,
    py: Float,
    maxDist: Float = (world.worldHalfWidth * 0.14f).coerceIn(115f, 210f),
  ): WalkthroughPoi? =
    world.pois
      .map { it to hypot(it.x - px, it.y - py) }
      .filter { it.second <= maxDist }
      .minByOrNull { it.second }
      ?.first

  fun distanceMeters(world: WalkthroughWorldSpec, x1: Float, y1: Float, x2: Float, y2: Float): Int =
    (hypot(x2 - x1, y2 - y1) * world.metersPerUnit).toInt()

  fun distanceMeters(x1: Float, y1: Float, x2: Float, y2: Float): Int =
    (hypot(x2 - x1, y2 - y1) * 1.45f).toInt()

  fun normalizeAngleRad(rad: Float): Float {
    var a = rad
    val twoPi = (2.0 * PI).toFloat()
    while (a > PI) a -= twoPi
    while (a < -PI) a += twoPi
    return a
  }

  /**
   * Pulls the camera smoothly in front of any collidable building/tank blocking line-of-sight
   * between `(targetX, targetZ)` and desired `(camX, camZ)`, and clamps camera height safely
   * above `minTerrainY + 8f` to eliminate clipping into walls or terrain.
   */
  fun resolveCameraCollision(
    world: WalkthroughWorldSpec,
    targetX: Float,
    targetZ: Float,
    desiredCamX: Float,
    desiredCamY: Float,
    desiredCamZ: Float,
    minTerrainY: Float = 0f,
    clearance: Float = 8f,
  ): Triple<Float, Float, Float> {
    var bestT = 1f
    val dx = desiredCamX - targetX
    val dz = desiredCamZ - targetZ
    val segLen = hypot(dx, dz)

    if (segLen > 1f) {
      // Sample 10 ray steps from target outward to detect first obstacle intersection
      val steps = 10
      for (i in 1..steps) {
        val t = i.toFloat() / steps
        val sx = targetX + dx * t
        val sz = targetZ + dz * t
        val hit =
          world.structures.any { s ->
            if (!s.collidable) return@any false
            if (desiredCamY > s.height + clearance) return@any false
            when (s.kind) {
              WalkthroughStructureKind.PARKING_CANOPY,
              WalkthroughStructureKind.WATER_POND,
              WalkthroughStructureKind.TRANSMISSION_TOWER,
              WalkthroughStructureKind.SUBSTATION_BAY,
              -> false
              WalkthroughStructureKind.CYLINDRICAL_TANK,
              WalkthroughStructureKind.THICKENER,
              WalkthroughStructureKind.DOME,
              -> hypot(sx - s.x, sz - s.y) < (s.width * 0.5f + clearance)
              else -> {
                val rad = Math.toRadians((-s.angleDeg).toDouble())
                val cs = cos(rad).toFloat()
                val sn = sin(rad).toFloat()
                val ox = sx - s.x
                val oz = sz - s.y
                val lx = ox * cs - oz * sn
                val lz = ox * sn + oz * cs
                abs(lx) < (s.width * 0.5f + clearance) && abs(lz) < (s.depth * 0.5f + clearance)
              }
            }
          }
        if (hit) {
          bestT = ((i - 1).toFloat() / steps).coerceAtLeast(0.28f)
          break
        }
      }
    }

    val safeX = targetX + dx * bestT
    val safeZ = targetZ + dz * bestT
    val safeY = desiredCamY.coerceAtLeast(minTerrainY + clearance)
    return Triple(safeX, safeY, safeZ)
  }
}
