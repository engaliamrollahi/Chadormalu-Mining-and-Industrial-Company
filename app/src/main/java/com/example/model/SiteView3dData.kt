package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold
import java.util.Locale

enum class SiteView3dCategory(
  val titleFa: String,
  val shortTitleFa: String,
  val accentColor: Color,
) {
  POWER_PLANTS("نیروگاه‌های چادرملو", "نیروگاه‌ها", MapnaCyan),
  STEEL_INDUSTRY("صنعتی، فولاد و پست‌ها", "صنعتی و فولاد", EmeraldEco),
  MINING("معدن و کارخانه تغلیظ", "معدن", ChadormaluAmber),
}

data class Site3dHotspot(
  val number: Int,
  val labelFa: String,
  val detail: String,
  /** Normalized horizontal coordinate [0f..1f] on the 3D oblique aerial render. */
  val xNorm: Float,
  /** Normalized vertical coordinate [0f..1f] on the 3D oblique aerial render. */
  val yNorm: Float,
  /** Real lat/lng offset in degrees relative to the site center for live satellite marker. */
  val latOffset: Double = 0.0,
  val lngOffset: Double = 0.0,
)

data class SiteView3dEntry(
  val id: String,
  val titleFa: String,
  val subtitleFa: String,
  val badgeText: String,
  val category: SiteView3dCategory,
  val mapPin: GoogleMapPin,
  @DrawableRes val aerialRenderRes: Int,
  val defaultZoom: Int = 18,
  val accentColor: Color,
  val hotspots: List<Site3dHotspot>,
) {
  /** Close-up tilted 3D Google Earth Web URL centered on the site (~420m distance, 60° tilt). */
  val googleEarth3dUrl: String
    get() =
      String.format(
        Locale.US,
        "https://earth.google.com/web/@%.6f,%.6f,1200a,420d,35y,0h,60t,0r",
        mapPin.latitude,
        mapPin.longitude,
      )

  /** Deep close-up Google Maps satellite view URL (zoom 20, satellite layer). */
  val googleMapsSatelliteUrl: String
    get() =
      String.format(
        Locale.US,
        "https://www.google.com/maps/@%.6f,%.6f,20z/data=!3m1!1e3",
        mapPin.latitude,
        mapPin.longitude,
      )
}

object SiteView3dRepository {

  private val ccppHotspots =
    listOf(
      Site3dHotspot(1, "سالن توربین‌های گاز و ژنراتور", "واحدهای گازی G11/G12 و G21/G22 زیمنس SGT5-2000E (V94.2)", 0.31f, 0.44f, 0.0005, -0.0004),
      Site3dHotspot(2, "بویلرهای بازیاب حرارت (HRSG) و دودکش‌ها", "بازیابی گاز اگزوز ۵۴۱°C و تولید بخار دوفشاره HP/LP", 0.44f, 0.35f, 0.0003, 0.0001),
      Site3dHotspot(3, "کندانسور هوایی (A-Frame ACC)", "تقطیر خشک بخار ۴ استریتی بدون مصرف آب برج تر در اقلیم کویر", 0.59f, 0.50f, -0.0003, 0.0004),
      Site3dHotspot(4, "پست و کلیدخانه ۴۰۰/۲۳۰kV", "ترانس‌های افزاینده GSU، گانتری‌ها و بریکرهای SF6", 0.78f, 0.60f, -0.0007, 0.0008),
      Site3dHotspot(5, "مخازن سوخت مایع (گازوئیل) و اسکید گاز", "پشتیبانی دوگانه‌سوز زمستانی و ایستگاه تقلیل فشار", 0.17f, 0.39f, 0.0008, -0.0009),
      Site3dHotspot(6, "ساختمان اداری، کنترل مرکزی و کارگاه‌ها", "اتاق فرمان DCS، سالن آموزش و پایش شبانه‌روزی", 0.27f, 0.62f, -0.0005, -0.0006),
    )

  private val solarHotspots =
    listOf(
      Site3dHotspot(1, "آرایه بلوک‌های فتوولتائیک (PV)", "چیدمان ردیفی پنل‌های خورشیدی با جاده‌های سرویس شستشو", 0.41f, 0.37f, 0.0004, -0.0004),
      Site3dHotspot(2, "پست‌های کمپکت ۲۵۰۰kVA", "تبدیل ولتاژ ۴۰۰V خروجی ACCBها به شبکه ۲۰kV", 0.39f, 0.76f, -0.0005, -0.0003),
      Site3dHotspot(3, "اتاق کنترل و ساختمان بهره‌برداری", "تابلوهای RTU، دیتالاگرهای Meteo و فیبرنوری", 0.72f, 0.46f, 0.0002, 0.0006),
      Site3dHotspot(4, "دکل هواشناسی و پایش باد Lufft", "ثبت برخط سرعت باد (قفل ۵۵°)، تابش و بارش", 0.63f, 0.42f, 0.0003, 0.0004),
      Site3dHotspot(5, "جاده محیطی، فنس حفاظتی و پست خروجی", "دسترسی ایمن ربات سولارواش و اتصال به شبکه", 0.85f, 0.44f, -0.0001, 0.0009),
    )

  private val miningHotspots =
    listOf(
      Site3dHotspot(1, "پیت روباز معدن سنگ‌آهن", "استخراج پله‌ای مگنتیت و هماتیت با ناوگان ماشین‌آلات سنگین", 0.33f, 0.52f, -0.0005, -0.0010),
      Site3dHotspot(2, "سنگ‌شکن اولیه و نوارنقاله اصلی", "خردایش اولیه سنگ معدن و انتقال پیوسته به کارخانه", 0.44f, 0.68f, -0.0009, 0.0001),
      Site3dHotspot(3, "سالن‌های تغلیظ و آسیاب‌های SAG/Ball", "تولید بیش از ۱۰ میلیون تن کنسانتره در سال", 0.77f, 0.42f, 0.0005, 0.0008),
      Site3dHotspot(4, "تیکنرهای دایره‌ای بازیافت آب", "ته‌نشینی باطله و بازگردانی حداکثری آب به مدار تولید", 0.78f, 0.64f, -0.0002, 0.0009),
      Site3dHotspot(5, "گنبد ذخیره و سد باطله", "انبارش کنسانتره و مدیریت زیست‌محیطی باطله", 0.66f, 0.25f, 0.0010, 0.0004),
    )

  private val pelletDriHotspots =
    listOf(
      Site3dHotspot(1, "برج کوره احیای مستقیم (MIDREX)", "کوره شفت تولید آهن اسفنجی با فلزشدگی بالای ۹۲٪", 0.50f, 0.44f, 0.0003, 0.0000),
      Site3dHotspot(2, "سالن‌های پخت و گندله‌سازی اردکان", "دیسک‌های گندله‌ساز و کوره پخت تراولینگ گریت", 0.66f, 0.38f, 0.0006, 0.0005),
      Site3dHotspot(3, "دپوهای کنسانتره و گندله پخته", "انبارش ماده اولیه با پل‌های نوارنقاله هوایی", 0.22f, 0.39f, 0.0004, -0.0008),
      Site3dHotspot(4, "مخازن آب و تیکنرهای فرآیندی", "مدار بسته خنک‌کاری و صرفه‌جویی آب صنعتی", 0.80f, 0.56f, -0.0004, 0.0009),
      Site3dHotspot(5, "ساختمان‌های پشتیبانی و راه دسترسی ریلی", "تخلیه واگن‌ها، آزمایشگاه کنترل کیفیت و ارسال محصول", 0.30f, 0.74f, -0.0007, -0.0005),
    )

  private val steelSubstationHotspots =
    listOf(
      Site3dHotspot(1, "سالن اصلی ذوب قوس الکتریکی (EAF) و ریخته‌گری", "تولید شمش بیلت و بلوم با کوره پاتیلی LF و CCM", 0.46f, 0.30f, 0.0006, -0.0002),
      Site3dHotspot(2, "سیلوهای غبارگیر صنعتی (Baghouse)", "جمع‌آوری غبار و کنترل آلایندگی ذوب فولاد", 0.64f, 0.34f, 0.0004, 0.0003),
      Site3dHotspot(3, "محوطه ذخیره قراضه و شارژ", "تغذیه مستقیم آهن اسفنجی و قراضه با جرثقیل‌های دروازه‌ای", 0.16f, 0.36f, 0.0005, -0.0009),
      Site3dHotspot(4, "پست فشارقوی ۴۰۰/۲۳۰kV و ترانس‌ها", "تغذیه مطمئن کوره‌های قوس و تبادل توان با شبکه سراسری", 0.72f, 0.66f, -0.0006, 0.0006),
      Site3dHotspot(5, "خطوط انتقال و دکل‌های خروج توان", "اتصال مستقیم بین نیروگاه سرو و شهرک فولادی اردکان", 0.36f, 0.78f, -0.0008, -0.0004),
    )

  val allSites: List<SiteView3dEntry> by lazy {
    listOf(
      SiteView3dEntry(
        id = "view3d_ccpp_sarv",
        titleFa = "نیروگاه سیکل ترکیبی سرو (۴۹۲ MW)",
        subtitleFa = "بلوک ۱ (G11/G12 + S1) و بلوک ۲ (G21/G22 + S2) + ACC و پست ۴۰۰kV",
        badgeText = "۴۹۲ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = IndustrialCompaniesRepository.sarvCcppPin,
        aerialRenderRes = R.drawable.img_aerial3d_ccpp_sarv_1798061712136,
        defaultZoom = 18,
        accentColor = MapnaCyan,
        hotspots = ccppHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_solar_omid",
        titleFa = "نیروگاه خورشیدی اول (امید • ترکردار)",
        subtitleFa = "۱۰ مگاوات • ۳۰ هکتار • ردیاب تک‌محوره DEGER + ۲۸٬۶۸۴ پنل",
        badgeText = "۱۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.omidMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 18,
        accentColor = SolarSunGold,
        hotspots = solarHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_solar_parto",
        titleFa = "نیروگاه خورشیدی دوم (پرتو • امید ۲)",
        subtitleFa = "۱۰ مگاوات • ۱۵ هکتار • پایه ثابت • ۱۴٬۹۳۰ پنل ۶۷۰W",
        badgeText = "۱۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.partoMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 18,
        accentColor = MapnaCyan,
        hotspots = solarHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_solar_bahabad",
        titleFa = "نیروگاه خورشیدی سوم (فروزان بهاباد)",
        subtitleFa = "۱۰ مگاوات • ۱۵ هکتار • شرق استان یزد (شهرستان بهاباد)",
        badgeText = "۱۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.bahabadMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 18,
        accentColor = EmeraldEco,
        hotspots = solarHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_solar_khezrabad",
        titleFa = "نیروگاه خورشیدی چهارم (خضرآباد اشکذر)",
        subtitleFa = "۱۰۰ مگاوات (فاز ۱: ۴۰ + فاز ۲: ۶۰ MW) • ~۱۴۰ هکتار",
        badgeText = "۱۰۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.khezrabadMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 17,
        accentColor = IronTerracotta,
        hotspots = solarHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_arfa_substation",
        titleFa = "پست برق ۴۰۰/۲۳۰ کیلوولت ارفع",
        subtitleFa = "کلیدخانه فوق‌توزیع مجاور نیروگاه سیکل ترکیبی سرو",
        badgeText = "400/230kV",
        category = SiteView3dCategory.STEEL_INDUSTRY,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "پست برق ۴۰۰ و ۲۳۰ کیلوولت ارفع",
            addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، مجاور نیروگاه سرو",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3935,53.7295",
            latitude = 32.3935,
            longitude = 53.7295,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
        defaultZoom = 19,
        accentColor = MapnaCyan,
        hotspots = steelSubstationHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_pelletizing",
        titleFa = "مجتمع گندله‌سازی اردکان",
        subtitleFa = "تولید سالانه ۳.۴ میلیون تن گندله پخته پرفلز",
        badgeText = "۳.۴M تن",
        category = SiteView3dCategory.STEEL_INDUSTRY,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "مجتمع گندله‌سازی اردکان (شرکت چادرملو)",
            addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، زون شمالی",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.4005,53.7220",
            latitude = 32.4005,
            longitude = 53.7220,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_pellet_dri_1798061715440,
        defaultZoom = 18,
        accentColor = EmeraldEco,
        hotspots = pelletDriHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_chadormalu_steel",
        titleFa = "کارخانه فولادسازی و احیا مستقیم چادرملو",
        subtitleFa = "مگامدول ۱.۵۵M تن DRI و ۱M تن شمش فولادی (EAF/LF/CCM)",
        badgeText = "۱M تن شمش",
        category = SiteView3dCategory.STEEL_INDUSTRY,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "کارخانه فولادسازی و مگامدول احیا مستقیم چادرملو",
            addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، زون ذوب و ریخته‌گری",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3920,53.7240",
            latitude = 32.3920,
            longitude = 53.7240,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
        defaultZoom = 18,
        accentColor = IronTerracotta,
        hotspots = steelSubstationHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_ghadir_dri",
        titleFa = "شرکت آهن و فولاد غدیر ایرانیان (IGISCO)",
        subtitleFa = "سایت ۸۶ هکتاری تولید آهن اسفنجی و بریکت گرم (HBI)",
        badgeText = "۸۰۰K+ DRI",
        category = SiteView3dCategory.STEEL_INDUSTRY,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "شرکت آهن و فولاد غدیر ایرانیان (IGISCO)",
            addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، سایت ۸۶ هکتاری",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3855,53.7195",
            latitude = 32.3855,
            longitude = 53.7195,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_pellet_dri_1798061715440,
        defaultZoom = 18,
        accentColor = EmeraldEco,
        hotspots = pelletDriHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_arfa_steel",
        titleFa = "شرکت آهن و فولاد ارفع",
        subtitleFa = "مجتمع یکپارچه احیا مستقیم، ذوب EAF و ریخته‌گری بیلت",
        badgeText = "۱M تن بیلت",
        category = SiteView3dCategory.STEEL_INDUSTRY,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "شرکت آهن و فولاد ارفع",
            addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، شهرک فولادی",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3790,53.7130",
            latitude = 32.3790,
            longitude = 53.7130,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
        defaultZoom = 18,
        accentColor = ChadormaluAmber,
        hotspots = steelSubstationHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_cpg_pars",
        titleFa = "شرکت بین‌المللی سی‌پی‌جی پارس (CPG Pars)",
        subtitleFa = "مرکز مهندسی، اجرای خورشیدی و ربات سولارواش چادرملو",
        badgeText = "EPC / O&M",
        category = SiteView3dCategory.STEEL_INDUSTRY,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "شرکت بین‌المللی سی‌پی‌جی پارس",
            addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، مرکز مهندسی چادرملو",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3970,53.7280",
            latitude = 32.3970,
            longitude = 53.7280,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 19,
        accentColor = SolarSunGold,
        hotspots = solarHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_mining_complex",
        titleFa = "مجتمع معدنی و کارخانه تغلیظ چادرملو",
        subtitleFa = "پیت روباز ساغند، سنگ‌شکن ژیراتوری و خطوط ۱ تا ۶ تغلیظ",
        badgeText = "۱۰M+ کنسانتره",
        category = SiteView3dCategory.MINING,
        mapPin = IndustrialCompaniesRepository.miningComplexPin,
        aerialRenderRes = R.drawable.img_aerial3d_mining_complex_1798061713306,
        defaultZoom = 16,
        accentColor = ChadormaluAmber,
        hotspots = miningHotspots,
      ),
      SiteView3dEntry(
        id = "view3d_sarmad_abarkuh",
        titleFa = "شرکت صنایع آهن و فولاد سرمد ابرکوه",
        subtitleFa = "کیلومتر ۱۵ جاده ابرکوه - یزد، مجتمع فولادی ابرکوه",
        badgeText = "ابرکوه یزد",
        category = SiteView3dCategory.MINING,
        mapPin =
          GoogleMapPin(
            placeTitleFa = "شرکت صنایع آهن و فولاد سرمد ابرکوه",
            addressFa = "کیلومتر ۱۵ جاده ابرکوه - یزد، استان یزد",
            mapsUrl = "https://www.google.com/maps/search/?api=1&query=31.1580,53.2650",
            latitude = 31.1580,
            longitude = 53.2650,
          ),
        aerialRenderRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
        defaultZoom = 17,
        accentColor = IronTerracotta,
        hotspots = steelSubstationHotspots,
      ),
    )
  }

  fun findById(id: String): SiteView3dEntry? = allSites.firstOrNull { it.id == id }
}
