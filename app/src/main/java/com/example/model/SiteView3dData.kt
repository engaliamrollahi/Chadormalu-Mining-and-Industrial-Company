package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import java.util.Locale

enum class SiteView3dCategory(
  val titleFa: String,
  val shortTitleFa: String,
  val accentColor: Color,
) {
  POWER_PLANTS("نیروگاه‌های چادرملو", "نیروگاه‌ها", IndustrialCyan),
  STEEL_INDUSTRY("صنعتی، فولاد و پست‌ها", "صنعتی و فولاد", EmeraldEco),
  MINING("معدن و کارخانه تغلیظ", "معدن", ChadormaluAmber),
}

data class Site3dHotspot(
  val number: Int,
  val labelFa: String,
  val detail: String,
  /**
   * Normalized horizontal coordinate [0f..1f] on the exact satellite-matched 3D aerial render.
   * Only rendered as a pin when [SiteView3dEntry.isExactSatelliteRender] is true.
   */
  val xNorm: Float,
  /**
   * Normalized vertical coordinate [0f..1f] on the exact satellite-matched 3D aerial render.
   * Only rendered as a pin when [SiteView3dEntry.isExactSatelliteRender] is true.
   */
  val yNorm: Float,
)

data class SiteView3dEntry(
  val id: String,
  val titleFa: String,
  val subtitleFa: String,
  val badgeText: String,
  val category: SiteView3dCategory,
  val mapPin: GoogleMapPin,
  @DrawableRes val aerialRenderRes: Int,
  val defaultZoom: Int = 17,
  val accentColor: Color,
  val hotspots: List<Site3dHotspot>,
  /** True only when [aerialRenderRes] was generated directly from the real Google Maps satellite view. */
  val isExactSatelliteRender: Boolean = false,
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

  /** Deep close-up Google Maps satellite view URL (zoom 19, satellite layer). */
  val googleMapsSatelliteUrl: String
    get() =
      String.format(
        Locale.US,
        "https://www.google.com/maps/@%.6f,%.6f,19z/data=!3m1!1e3",
        mapPin.latitude,
        mapPin.longitude,
      )
}

object SiteView3dRepository {

  // Measured directly against img_aerial3d_sarv_exact_1798137999654 (based on real Google Maps satellite view)
  private val sarvExactHotspots =
    listOf(
      Site3dHotspot(1, "مخازن استوانه‌ای بزرگ ذخیره (سوخت/آب)", "دو مخزن دایره‌ای بزرگ داخل محوطه حوضچه حفاظتی جنوب‌غربی", 0.36f, 0.56f),
      Site3dHotspot(2, "کریدور و جاده اصلی دسترسی نیروگاه", "محور ارتباطی مستقیم بین محوطه نیروگاه سرو و نیروگاه خورشیدی همجوار", 0.65f, 0.48f),
      Site3dHotspot(3, "ساختمان‌های صنعتی و سوله آبی شمال‌غربی", "سوله‌ها، پایه‌های تجهیزات و بخش‌های تأسیساتی ضلع شمال‌غربی سایت", 0.25f, 0.16f),
      Site3dHotspot(4, "محوطه کارگاه و تجهیزات جنوب‌شرقی", "انبار، پارکینگ ماشین‌آلات و ساختمان‌های پشتیبانی مجاور جاده", 0.80f, 0.72f),
      Site3dHotspot(5, "آرایه نیروگاه خورشیدی همجوار (امید)", "ادامه ردیف پنل‌های فتوولتائیک در ضلع شمال‌شرقی آن سوی جاده", 0.88f, 0.15f),
    )

  // Measured directly against img_aerial3d_omid_exact_1798137999026 (based on real Google Maps satellite view)
  private val omidExactHotspots =
    listOf(
      Site3dHotspot(1, "آرایه بلوک‌های فتوولتائیک (PV)", "ردیف‌های متراکم پنل‌های خورشیدی با جهت شمالی-جنوبی در نیمه شرقی سایت", 0.62f, 0.31f),
      Site3dHotspot(2, "ردیف تجهیزات برق و اینورتر/کمپکت", "مجموعه واحدهای سفیدرنگ تبدیل و توزیع در ضلع شمال‌غربی محوطه حصارکشی‌شده", 0.21f, 0.48f),
      Site3dHotspot(3, "ساختمان‌های کنترل و بهره‌برداری", "ساختمان‌های بژرنگ اتاق فرمان، تابلوهای RTU و دیتالاگر هواشناسی", 0.39f, 0.48f),
      Site3dHotspot(4, "سوله آبی‌رنگ کارگاه و پشتیبانی", "ساختمان پشتیبانی با سقف آبی در داخل حیاط عملیاتی ضلع غربی", 0.40f, 0.59f),
      Site3dHotspot(5, "جاده خمیده دسترسی و سرویس پنل‌ها", "مسیر ارتباطی اصلی ورود به محوطه و تردد ربات سولارواش", 0.65f, 0.63f),
    )

  private val solarOverviewItems =
    listOf(
      Site3dHotspot(1, "آرایه بلوک‌های فتوولتائیک (PV)", "چیدمان ردیفی پنل‌های خورشیدی با جاده‌های سرویس شستشو", 0.41f, 0.37f),
      Site3dHotspot(2, "پست‌های کمپکت ۲۵۰۰kVA", "تبدیل ولتاژ ۴۰۰V خروجی ACCBها به شبکه ۲۰kV", 0.39f, 0.72f),
      Site3dHotspot(3, "اتاق کنترل و ساختمان بهره‌برداری", "تابلوهای RTU، دیتالاگرهای Meteo و فیبرنوری", 0.72f, 0.46f),
      Site3dHotspot(4, "دکل هواشناسی و پایش باد Lufft", "ثبت برخط سرعت باد (قفل ۵۵°)، تابش و بارش", 0.63f, 0.42f),
      Site3dHotspot(5, "جاده محیطی، فنس حفاظتی و پست خروجی", "دسترسی ایمن ربات سولارواش و اتصال به شبکه", 0.85f, 0.44f),
    )

  private val miningOverviewItems =
    listOf(
      Site3dHotspot(1, "پیت روباز معدن سنگ‌آهن", "استخراج پله‌ای مگنتیت و هماتیت با ناوگان ماشین‌آلات سنگین", 0.33f, 0.52f),
      Site3dHotspot(2, "سنگ‌شکن اولیه و نوارنقاله اصلی", "خردایش اولیه سنگ معدن و انتقال پیوسته به کارخانه", 0.44f, 0.68f),
      Site3dHotspot(3, "سالن‌های تغلیظ و آسیاب‌های SAG/Ball", "تولید بیش از ۱۰ میلیون تن کنسانتره در سال", 0.77f, 0.42f),
      Site3dHotspot(4, "تیکنرهای دایره‌ای بازیافت آب", "ته‌نشینی باطله و بازگردانی حداکثری آب به مدار تولید", 0.78f, 0.64f),
      Site3dHotspot(5, "گنبد ذخیره و سد باطله", "انبارش کنسانتره و مدیریت زیست‌محیطی باطله", 0.66f, 0.25f),
    )

  private val pelletDriOverviewItems =
    listOf(
      Site3dHotspot(1, "برج کوره احیای مستقیم (MIDREX)", "کوره شفت تولید آهن اسفنجی با فلزشدگی بالای ۹۲٪", 0.50f, 0.44f),
      Site3dHotspot(2, "سالن‌های پخت و گندله‌سازی اردکان", "دیسک‌های گندله‌ساز و کوره پخت تراولینگ گریت", 0.66f, 0.38f),
      Site3dHotspot(3, "دپوهای کنسانتره و گندله پخته", "انبارش ماده اولیه با پل‌های نوارنقاله هوایی", 0.22f, 0.39f),
      Site3dHotspot(4, "مخازن آب و تیکنرهای فرآیندی", "مدار بسته خنک‌کاری و صرفه‌جویی آب صنعتی", 0.80f, 0.56f),
      Site3dHotspot(5, "ساختمان‌های پشتیبانی و راه دسترسی ریلی", "تخلیه واگن‌ها، آزمایشگاه کنترل کیفیت و ارسال محصول", 0.30f, 0.74f),
    )

  private val steelSubstationOverviewItems =
    listOf(
      Site3dHotspot(1, "سالن اصلی ذوب قوس الکتریکی (EAF) و ریخته‌گری", "تولید شمش بیلت و بلوم با کوره پاتیلی LF و CCM", 0.46f, 0.30f),
      Site3dHotspot(2, "سیلوهای غبارگیر صنعتی (Baghouse)", "جمع‌آوری غبار و کنترل آلایندگی ذوب فولاد", 0.64f, 0.34f),
      Site3dHotspot(3, "محوطه ذخیره قراضه و شارژ", "تغذیه مستقیم آهن اسفنجی و قراضه با جرثقیل‌های دروازه‌ای", 0.16f, 0.36f),
      Site3dHotspot(4, "پست فشارقوی ۴۰۰/۲۳۰kV و ترانس‌ها", "تغذیه مطمئن کوره‌های قوس و تبادل توان با شبکه سراسری", 0.72f, 0.66f),
      Site3dHotspot(5, "خطوط انتقال و دکل‌های خروج توان", "اتصال مستقیم بین نیروگاه سرو و شهرک فولادی اردکان", 0.36f, 0.78f),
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
        aerialRenderRes = R.drawable.img_aerial3d_sarv_exact_1798137999654,
        defaultZoom = 17,
        accentColor = IndustrialCyan,
        hotspots = sarvExactHotspots,
        isExactSatelliteRender = true,
      ),
      SiteView3dEntry(
        id = "view3d_solar_omid",
        titleFa = "نیروگاه خورشیدی اول (امید • ترکردار)",
        subtitleFa = "۱۰ مگاوات • ۳۰ هکتار • ردیاب تک‌محوره DEGER + ۲۸٬۶۸۴ پنل",
        badgeText = "۱۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.omidMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_omid_exact_1798137999026,
        defaultZoom = 17,
        accentColor = SolarSunGold,
        hotspots = omidExactHotspots,
        isExactSatelliteRender = true,
      ),
      SiteView3dEntry(
        id = "view3d_solar_parto",
        titleFa = "نیروگاه خورشیدی دوم (پرتو • امید ۲)",
        subtitleFa = "۱۰ مگاوات • ۱۵ هکتار • پایه ثابت • ۱۴٬۹۳۰ پنل ۶۷۰W",
        badgeText = "۱۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.partoMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 17,
        accentColor = IndustrialCyan,
        hotspots = solarOverviewItems,
        isExactSatelliteRender = false,
      ),
      SiteView3dEntry(
        id = "view3d_solar_bahabad",
        titleFa = "نیروگاه خورشیدی سوم (فروزان بهاباد)",
        subtitleFa = "۱۰ مگاوات • ۱۵ هکتار • شرق استان یزد (شهرستان بهاباد)",
        badgeText = "۱۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.bahabadMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 17,
        accentColor = EmeraldEco,
        hotspots = solarOverviewItems,
        isExactSatelliteRender = false,
      ),
      SiteView3dEntry(
        id = "view3d_solar_khezrabad",
        titleFa = "نیروگاه خورشیدی چهارم (خضرآباد اشکذر)",
        subtitleFa = "۱۰۰ مگاوات (فاز ۱: ۴۰ + فاز ۲: ۶۰ MW) • ~۱۴۰ هکتار",
        badgeText = "۱۰۰ MW",
        category = SiteView3dCategory.POWER_PLANTS,
        mapPin = SolarPlantsPortfolioRepository.khezrabadMapPin,
        aerialRenderRes = R.drawable.img_aerial3d_solar_omid_1798061713119,
        defaultZoom = 16,
        accentColor = IronTerracotta,
        hotspots = solarOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 18,
        accentColor = IndustrialCyan,
        hotspots = steelSubstationOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 17,
        accentColor = EmeraldEco,
        hotspots = pelletDriOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 17,
        accentColor = IronTerracotta,
        hotspots = steelSubstationOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 17,
        accentColor = EmeraldEco,
        hotspots = pelletDriOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 17,
        accentColor = ChadormaluAmber,
        hotspots = steelSubstationOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 17,
        accentColor = SolarSunGold,
        hotspots = solarOverviewItems,
        isExactSatelliteRender = false,
      ),
      SiteView3dEntry(
        id = "view3d_mining_complex",
        titleFa = "مجتمع معدنی و کارخانه تغلیظ چادرملو",
        subtitleFa = "پیت روباز ساغند، سنگ‌شکن ژیراتوری و خطوط ۱ تا ۶ تغلیظ",
        badgeText = "۱۰M+ کنسانتره",
        category = SiteView3dCategory.MINING,
        mapPin = IndustrialCompaniesRepository.miningComplexPin,
        aerialRenderRes = R.drawable.img_aerial3d_mining_complex_1798061713306,
        defaultZoom = 15,
        accentColor = ChadormaluAmber,
        hotspots = miningOverviewItems,
        isExactSatelliteRender = false,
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
        defaultZoom = 16,
        accentColor = IronTerracotta,
        hotspots = steelSubstationOverviewItems,
        isExactSatelliteRender = false,
      ),
    )
  }

  fun findById(id: String): SiteView3dEntry? = allSites.firstOrNull { it.id == id }
}
