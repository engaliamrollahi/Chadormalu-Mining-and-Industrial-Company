package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class HomeDeepRoute {
  INDUSTRIAL,
  MINING,
  SOLAR_HUB,
  COMBINED_CYCLE,
  PELLETIZING,
  STEELMAKING,
}

data class HomeUnitSpecPair(
  val label: String,
  val value: String,
)

data class HomeExplorerNode(
  val id: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val location: String,
  val summary: String,
  val accentHex: Long,
  @DrawableRes val heroImageRes: Int,
  @DrawableRes val galleryRes: List<Int> = listOf(heroImageRes),
  val specs: List<HomeUnitSpecPair> = emptyList(),
  val children: List<HomeExplorerNode> = emptyList(),
  val deepRoute: HomeDeepRoute? = null,
) {
  val isLeaf: Boolean get() = children.isEmpty()
}

/**
 * In-place hierarchical catalog for the Home screen sliding drill-down explorer.
 * Every image references a bundled real drawable resource and all specs come from
 * verified Chadormalu documentation already included in the repository.
 */
object HomeHierarchyCatalog {

  val omidSolarNode =
    HomeExplorerNode(
      id = "solar_omid",
      title = "خورشیدی امید چادرملو",
      subtitle = "۱۰ MW • ردیاب تک‌محوره",
      badge = "۱۰ مگاوات",
      location = "اردکان • جوار مجتمع صنعتی",
      summary = "نیروگاه ۱۰ مگاواتی امید با سامانه ردیاب تک‌محوره DEGER، ۲۸٬۶۸۴ پنل Half-Cell، ۲۰۲ اینورتر KACO، ۵۰ کمباینرباکس ACCB و ربات شستشوی سولارواش ۶ جکه.",
      accentHex = 0xFFF59E0B,
      heroImageRes = R.drawable.img_aerial3d_omid_exact_1798137999026,
      galleryRes =
        listOf(
          R.drawable.img_aerial3d_omid_exact_1798137999026,
          R.drawable.img_solar_power_plant,
          R.drawable.img_eq_solar_inverter_1796577611695,
          R.drawable.img_eq_solar_tracker_1796577653098,
          R.drawable.img_eq_solar_wash_1796577611245,
        ),
      specs =
        listOf(
          HomeUnitSpecPair("ظرفیت نامی", "۱۰ مگاوات"),
          HomeUnitSpecPair("تعداد پنل", "۲۸٬۶۸۴ Half-Cell"),
          HomeUnitSpecPair("اینورتر", "۲۰۲ دستگاه KACO"),
          HomeUnitSpecPair("سازه", "ترکر DEGER"),
          HomeUnitSpecPair("کمباینرباکس", "۵۰ واحد ACCB"),
          HomeUnitSpecPair("شستشو", "ربات سولارواش ۶ جکه"),
        ),
      deepRoute = HomeDeepRoute.SOLAR_HUB,
    )

  val solarSites: List<HomeExplorerNode> =
    listOf(
      omidSolarNode,
      HomeExplorerNode(
        id = "solar_parto",
        title = "خورشیدی پرتو",
        subtitle = "سازه ثابت • اردکان",
        badge = "ثابت",
        location = "اردکان • کیلومتر ۲۵ نائین",
        summary = "نیروگاه خورشیدی پرتو (امید ۲) با استراکچر ثابت خورشیدی در محدوده صنعتی چادرملو جهت تامین برق پاک و پایدار زنجیره فولاد.",
        accentHex = 0xFFFBBF24,
        heroImageRes = R.drawable.img_solar_parto,
        galleryRes = listOf(R.drawable.img_solar_parto, R.drawable.img_eq_solar_inverter_1796577611695, R.drawable.img_eq_accb_combiner_1796577654071),
        specs =
          listOf(
            HomeUnitSpecPair("نوع سازه", "ثابت (Fixed-Tilt)"),
            HomeUnitSpecPair("موقعیت", "اردکان، یزد"),
            HomeUnitSpecPair("کاربری", "تامین انرژی پاک"),
            HomeUnitSpecPair("شبکه اتصال", "پست صنعتی چادرملو"),
          ),
        deepRoute = HomeDeepRoute.SOLAR_HUB,
      ),
      HomeExplorerNode(
        id = "solar_bahabad",
        title = "خورشیدی فروزان بهاباد",
        subtitle = "بهاباد • انرژی تجدیدپذیر",
        badge = "بهاباد",
        location = "شهرستان بهاباد، استان یزد",
        summary = "سایت خورشیدی فروزان بهاباد در یکی از پرپتانسیل‌ترین نقاط تابش خورشیدی ایران جهت تقویت ظرفیت انرژی تجدیدپذیر چادرملو.",
        accentHex = 0xFFFB923C,
        heroImageRes = R.drawable.img_solar_bahabad,
        galleryRes = listOf(R.drawable.img_solar_bahabad, R.drawable.img_eq_weather_station_1796577653773),
        specs =
          listOf(
            HomeUnitSpecPair("موقعیت", "بهاباد، یزد"),
            HomeUnitSpecPair("فناوری", "فتوولتائیک (PV)"),
            HomeUnitSpecPair("پایش", "ایستگاه هواشناسی"),
            HomeUnitSpecPair("وضعیت", "زنجیره انرژی چادرملو"),
          ),
        deepRoute = HomeDeepRoute.SOLAR_HUB,
      ),
      HomeExplorerNode(
        id = "solar_khezrabad",
        title = "خورشیدی خضرآباد",
        subtitle = "۱۰۰ MW • یزد",
        badge = "۱۰۰ مگاوات",
        location = "منطقه خضرآباد، استان یزد",
        summary = "پروژه بزرگ نیروگاه خورشیدی ۱۰۰ مگاواتی خضرآباد به‌منظور توسعه مقیاس صنعتی تولید برق پاک و کاهش ناترازی انرژی صنایع فولادی.",
        accentHex = 0xFF34D399,
        heroImageRes = R.drawable.img_solar_khezrabad,
        galleryRes = listOf(R.drawable.img_solar_khezrabad, R.drawable.img_eq_substation_tx_1796577611826),
        specs =
          listOf(
            HomeUnitSpecPair("ظرفیت طرح", "۱۰۰ مگاوات"),
            HomeUnitSpecPair("موقعیت", "خضرآباد، یزد"),
            HomeUnitSpecPair("نوع", "نیروگاه مقیاس بزرگ"),
            HomeUnitSpecPair("هدف", "تامین پایدار صنعت"),
          ),
        deepRoute = HomeDeepRoute.SOLAR_HUB,
      ),
    )

  val sarvCombinedCycleNode =
    HomeExplorerNode(
      id = "power_sarv",
      title = "نیروگاه سیکل ترکیبی سرو",
      subtitle = "۴۹۲ MW • بلوک ۱ و ۲",
      badge = "۴۹۲ مگاوات",
      location = "اردکان • کیلومتر ۲۵ جاده نائین",
      summary = "نیروگاه ۴۹۲ مگاواتی (ISO) شامل ۲ بلوک (واحدهای گازی V94.2: G11/G12/G21/G22، بویلرهای بازیاب HRSG و واحدهای بخار S1/S2) مجهز به کندانسور هوایی ACC.",
      accentHex = 0xFF38BDF8,
      heroImageRes = R.drawable.img_combined_cycle_plant,
      galleryRes =
        listOf(
          R.drawable.img_combined_cycle_plant,
          R.drawable.img_aerial3d_sarv_exact_1798137999654,
          R.drawable.img_eq_gas_turbine_1796577612988,
          R.drawable.img_eq_steam_acc_1796577654268,
        ),
      specs =
        listOf(
          HomeUnitSpecPair("ظرفیت ISO", "۴۹۲ مگاوات"),
          HomeUnitSpecPair("واحدهای گازی", "G11، G12، G21، G22"),
          HomeUnitSpecPair("واحدهای بخار", "S1 و S2 (HRSG)"),
          HomeUnitSpecPair("توربین گاز", "زیمنس V94.2"),
          HomeUnitSpecPair("خنک‌کاری", "ACC / مدار بسته MPR"),
          HomeUnitSpecPair("کدگذاری", "استاندارد KKS"),
        ),
      deepRoute = HomeDeepRoute.COMBINED_CYCLE,
    )

  val powerPlantsNode =
    HomeExplorerNode(
      id = "ind_power_plants",
      title = "نیروگاه‌ها",
      subtitle = "خورشیدی • سیکل ترکیبی سرو",
      badge = "۵۰۲+ MW",
      location = "اردکان، بهاباد و خضرآباد",
      summary = "سبد تولید برق پاک و حرارتی چادرملو شامل نیروگاه سیکل ترکیبی سرو و ۴ نیروگاه خورشیدی.",
      accentHex = 0xFF0EA5E9,
      heroImageRes = R.drawable.img_combined_cycle_plant,
      children =
        listOf(
          HomeExplorerNode(
            id = "power_solar_group",
            title = "نیروگاه‌های خورشیدی",
            subtitle = "۴ سایت: امید، پرتو، بهاباد، خضرآباد",
            badge = "۴ سایت",
            location = "استان یزد",
            summary = "انتخاب یکی از ۴ سایت خورشیدی چادرملو برای مشاهده مشخصات و تصاویر عمومی.",
            accentHex = 0xFFF59E0B,
            heroImageRes = R.drawable.img_solar_power_plant,
            children = solarSites,
            deepRoute = HomeDeepRoute.SOLAR_HUB,
          ),
          sarvCombinedCycleNode,
        ),
      deepRoute = HomeDeepRoute.COMBINED_CYCLE,
    )

  val industrialRootNode =
    HomeExplorerNode(
      id = "division_industrial",
      title = "مجتمع صنعتی و شرکت‌ها",
      subtitle = "اردکان • کیلومتر ۲۵ نائین + ابرکوه",
      badge = "۸ مجموعه",
      location = "سایت ۷۸۰ هکتاری اردکان و شرکت‌های تابعه",
      summary = "زنجیره کامل تولید انرژی، گندله‌سازی، احیا مستقیم، فولادسازی، پست‌های فشار قوی و شرکت‌های تابعه چادرملو.",
      accentHex = 0xFF06B6D4,
      heroImageRes = R.drawable.img_steel_plant,
      children =
        listOf(
          powerPlantsNode,
          HomeExplorerNode(
            id = "ind_pellet_dri",
            title = "گندله‌سازی و احیا مستقیم",
            subtitle = "۳.۴ م.ت گندله • ۱.۵۵ م.ت DRI",
            badge = "اردکان",
            location = "کیلومتر ۲۵ جاده اردکان-نائین",
            summary = "تولید سالانه ۳.۴ میلیون تن گندله سنگ‌آهن و ۱.۵۵ میلیون تن آهن اسفنجی در مگامدول MIDREX با کنترل DCS.",
            accentHex = 0xFFE08A00,
            heroImageRes = R.drawable.img_aerial3d_pellet_dri_1798061715440,
            galleryRes = listOf(R.drawable.img_aerial3d_pellet_dri_1798061715440, R.drawable.img_eq_pellet_dri_1796577655034),
            specs =
              listOf(
                HomeUnitSpecPair("ظرفیت گندله", "۳.۴ میلیون تن"),
                HomeUnitSpecPair("آهن اسفنجی", "۱.۵۵ میلیون تن"),
                HomeUnitSpecPair("فناوری احیا", "MIDREX"),
                HomeUnitSpecPair("وسعت سایت", "۷۸۰ هکتار"),
              ),
            deepRoute = HomeDeepRoute.PELLETIZING,
          ),
          HomeExplorerNode(
            id = "ind_steel_chadormalu",
            title = "فولادسازی چادرملو",
            subtitle = "۱ م.ت • EAF و CCM",
            badge = "فولادسازی",
            location = "مجتمع صنعتی اردکان",
            summary = "تولید سالانه ۱ میلیون تن شمش بیلت و بلوم با کوره قوس الکتریکی (EAF)، کوره پاتیلی (LF) و ماشین ریخته‌گری مداوم (CCM).",
            accentHex = 0xFFA78BFA,
            heroImageRes = R.drawable.img_steel_plant,
            galleryRes = listOf(R.drawable.img_steel_plant, R.drawable.img_arfa_steel),
            specs =
              listOf(
                HomeUnitSpecPair("ظرفیت تولید", "۱ میلیون تن شمش"),
                HomeUnitSpecPair("کوره ذوب", "قوس الکتریکی (EAF)"),
                HomeUnitSpecPair("متالورژی", "کوره پاتیلی (LF)"),
                HomeUnitSpecPair("ریخته‌گری", "مداوم (CCM)"),
              ),
            deepRoute = HomeDeepRoute.STEELMAKING,
          ),
          HomeExplorerNode(
            id = "ind_arfa_steel",
            title = "آهن و فولاد ارفع",
            subtitle = "اردکان • تولید شمش",
            badge = "تابعه",
            location = "کیلومتر ۲۵ جاده اردکان-نائین",
            summary = "از شرکت‌های پیشرو در تولید آهن اسفنجی و شمش فولادی با مشارکت راهبردی شرکت معدنی و صنعتی چادرملو.",
            accentHex = 0xFF60A5FA,
            heroImageRes = R.drawable.img_arfa_steel,
            galleryRes = listOf(R.drawable.img_arfa_steel, R.drawable.img_arfa_substation),
            specs =
              listOf(
                HomeUnitSpecPair("محصول اصلی", "شمش و آهن اسفنجی"),
                HomeUnitSpecPair("موقعیت", "اردکان، یزد"),
                HomeUnitSpecPair("وضعیت", "شرکت تابعه/همکار"),
                HomeUnitSpecPair("تغذیه برق", "پست ۲۳۰kV ارفع"),
              ),
            deepRoute = HomeDeepRoute.INDUSTRIAL,
          ),
          HomeExplorerNode(
            id = "ind_arfa_substation",
            title = "پست ۴۰۰/۲۳۰kV ارفع",
            subtitle = "کلیدخانه و انتقال نیرو",
            badge = "۲۳۰/۴۰۰kV",
            location = "جوار نیروگاه سیکل ترکیبی سرو",
            summary = "پست فشار قوی جهت تبادل توان، تغذیه پایدار کوره‌های ذوب و اتصال واحدهای نیروگاهی به شبکه سراسری برق.",
            accentHex = 0xFF2DD4BF,
            heroImageRes = R.drawable.img_arfa_substation,
            galleryRes = listOf(R.drawable.img_arfa_substation, R.drawable.img_eq_substation_tx_1796577611826),
            specs =
              listOf(
                HomeUnitSpecPair("سطح ولتاژ", "۴۰۰ / ۲۳۰ کیلوولت"),
                HomeUnitSpecPair("موقعیت", "جوار نیروگاه سرو"),
                HomeUnitSpecPair("کاربری", "انتقال توان صنعتی"),
                HomeUnitSpecPair("ایمنی", "سیستم حفاظتی GIS/AIS"),
              ),
            deepRoute = HomeDeepRoute.INDUSTRIAL,
          ),
          HomeExplorerNode(
            id = "ind_ghadir",
            title = "غدیر ایرانیان",
            subtitle = "آهن و فولاد • احیا مستقیم",
            badge = "تابعه",
            location = "منطقه صنعتی اردکان",
            summary = "تولیدکننده آهن اسفنجی (DRI) در محور صنعتی اردکان با بهره‌گیری از فناوری احیا مستقیم و تغذیه از گندله چادرملو.",
            accentHex = 0xFF34D399,
            heroImageRes = R.drawable.img_ghadir_dri,
            galleryRes = listOf(R.drawable.img_ghadir_dri, R.drawable.img_eq_pellet_dri_1796577655034),
            specs =
              listOf(
                HomeUnitSpecPair("محصول اصلی", "آهن اسفنجی (DRI)"),
                HomeUnitSpecPair("خوراک", "گندله سنگ‌آهن"),
                HomeUnitSpecPair("موقعیت", "اردکان، یزد"),
                HomeUnitSpecPair("حوزه", "زنجیره فولاد"),
              ),
            deepRoute = HomeDeepRoute.INDUSTRIAL,
          ),
          HomeExplorerNode(
            id = "ind_sarmad",
            title = "فولاد سرمد ابرکوه",
            subtitle = "نورد و شمش فولادی",
            badge = "ابرکوه",
            location = "شهرستان ابرکوه، استان یزد",
            summary = "مجتمع صنعتی فولاد سرمد ابرکوه در بخش تولید شمش و محصولات طویل فولادی در استان یزد.",
            accentHex = 0xFFFB7185,
            heroImageRes = R.drawable.img_aerial3d_steel_substation_1798061715806,
            galleryRes = listOf(R.drawable.img_aerial3d_steel_substation_1798061715806, R.drawable.img_steel_plant),
            specs =
              listOf(
                HomeUnitSpecPair("موقعیت", "ابرکوه، یزد"),
                HomeUnitSpecPair("حوزه فعالیت", "فولاد و نورد"),
                HomeUnitSpecPair("نقش", "تکمیل زنجیره ارزش"),
                HomeUnitSpecPair("استان", "یزد"),
              ),
            deepRoute = HomeDeepRoute.INDUSTRIAL,
          ),
          HomeExplorerNode(
            id = "ind_cpg_pars",
            title = "سی‌پی‌جی پارس",
            subtitle = "خدمات فنی و انرژی",
            badge = "تابعه",
            location = "مجتمع صنعتی چادرملو",
            summary = "شرکت ارائه‌دهنده خدمات تخصصی فنی، مهندسی و پشتیبانی انرژی در مجموعه چادرملو.",
            accentHex = 0xFF94A3B8,
            heroImageRes = R.drawable.img_eq_substation_tx_1796577611826,
            galleryRes = listOf(R.drawable.img_eq_substation_tx_1796577611826, R.drawable.img_combined_cycle_plant),
            specs =
              listOf(
                HomeUnitSpecPair("حوزه", "فنی و انرژی"),
                HomeUnitSpecPair("پوشش", "مجموعه صنعتی چادرملو"),
                HomeUnitSpecPair("خدمات", "پشتیبانی بهره‌برداری"),
                HomeUnitSpecPair("وضعیت", "شرکت گروه"),
              ),
            deepRoute = HomeDeepRoute.INDUSTRIAL,
          ),
        ),
      deepRoute = HomeDeepRoute.INDUSTRIAL,
    )

  val miningRootNode =
    HomeExplorerNode(
      id = "division_mining",
      title = "مجتمع معدنی چادرملو",
      subtitle = "یزد • ۱۸۰ کیلومتری شمال شرقی",
      badge = "۴ بخش",
      location = "بیابان ساغند، استان یزد",
      summary = "استخراج سنگ‌آهن روباز پله‌ای با ذخیره ۳۲۰ میلیون تنی و تولید بیش از ۱۰ میلیون تن کنسانتره و آپاتیت در سال.",
      accentHex = 0xFFE08A00,
      heroImageRes = R.drawable.img_mining_complex,
      children =
        listOf(
          HomeExplorerNode(
            id = "mine_open_pit",
            title = "معدن روباز ساغند",
            subtitle = "ذخیره ۳۲۰ میلیون تنی",
            badge = "استخراج",
            location = "۱۸۰ کیلومتری شمال شرقی یزد",
            summary = "بهره‌برداری روباز پله‌ای سنگ‌آهن با ناوگان ماشین‌آلات سنگین معدنی، حفاری و بارگیری ایمن.",
            accentHex = 0xFFE08A00,
            heroImageRes = R.drawable.img_aerial3d_mining_complex_1798061713306,
            galleryRes = listOf(R.drawable.img_aerial3d_mining_complex_1798061713306, R.drawable.img_mining_complex),
            specs =
              listOf(
                HomeUnitSpecPair("ذخیره کل", "۳۲۰ میلیون تن"),
                HomeUnitSpecPair("روش استخراج", "روباز پله‌ای"),
                HomeUnitSpecPair("فاصله از یزد", "۱۸۰ کیلومتر"),
                HomeUnitSpecPair("ماده معدنی", "سنگ‌آهن مگنتیت"),
              ),
            deepRoute = HomeDeepRoute.MINING,
          ),
          HomeExplorerNode(
            id = "mine_crusher",
            title = "سنگ‌شکن و انتقال مواد",
            subtitle = "ژیراتوری ۱٬۶۰۰ تن/ساعت",
            badge = "خردایش",
            location = "سایت معدن چادرملو",
            summary = "سنگ‌شکن ژیراتوری با ظرفیت ۱٬۶۰۰ تن در ساعت همراه با نوارنقاله‌های پیوسته برای تغذیه خطوط فرآوری.",
            accentHex = 0xFFF59E0B,
            heroImageRes = R.drawable.img_mining_complex,
            galleryRes = listOf(R.drawable.img_mining_complex, R.drawable.img_eq_mining_mill_1796577613351),
            specs =
              listOf(
                HomeUnitSpecPair("نوع سنگ‌شکن", "ژیراتوری"),
                HomeUnitSpecPair("ظرفیت اسمی", "۱٬۶۰۰ تن/ساعت"),
                HomeUnitSpecPair("انتقال", "نوارنقاله‌های طولانی"),
                HomeUnitSpecPair("خروجی", "خوراک آسیاب SAG"),
              ),
            deepRoute = HomeDeepRoute.MINING,
          ),
          HomeExplorerNode(
            id = "mine_concentrate",
            title = "کارخانه کنسانتره",
            subtitle = "۱۰+ م.ت در سال",
            badge = "فرآوری",
            location = "مجتمع معدنی چادرملو",
            summary = "خطوط آسیاب SAG/Ball و جداکننده‌های مغناطیسی LIMS و WHIMS با ظرفیت تولید بیش از ۱۰ میلیون تن کنسانتره در سال.",
            accentHex = 0xFF38BDF8,
            heroImageRes = R.drawable.img_eq_mining_mill_1796577613351,
            galleryRes = listOf(R.drawable.img_eq_mining_mill_1796577613351, R.drawable.img_aerial3d_mining_complex_1798061713306),
            specs =
              listOf(
                HomeUnitSpecPair("ظرفیت سالانه", "۱۰+ میلیون تن"),
                HomeUnitSpecPair("آسیاب‌ها", "SAG و Ball Mill"),
                HomeUnitSpecPair("جداکننده", "LIMS و WHIMS"),
                HomeUnitSpecPair("کاربرد", "خوراک گندله‌سازی"),
              ),
            deepRoute = HomeDeepRoute.MINING,
          ),
          HomeExplorerNode(
            id = "mine_apatite",
            title = "واحد آپاتیت و بازیابی",
            subtitle = "بازیافت مواد همراه",
            badge = "آپاتیت",
            location = "مجتمع معدنی چادرملو",
            summary = "بازیابی کنسانتره آپاتیت از باطله خطوط سنگ‌آهن جهت تامین مواد اولیه صنایع شیمیایی و کشاورزی کشور.",
            accentHex = 0xFF34D399,
            heroImageRes = R.drawable.img_eq_pellet_dri_1796577655034,
            galleryRes = listOf(R.drawable.img_eq_pellet_dri_1796577655034, R.drawable.img_mining_complex),
            specs =
              listOf(
                HomeUnitSpecPair("محصول", "کنسانتره آپاتیت"),
                HomeUnitSpecPair("خوراک", "باطله فرآوری سنگ‌آهن"),
                HomeUnitSpecPair("هدف", "بهره‌وری کامل معدن"),
                HomeUnitSpecPair("کاربری", "صنایع فسفاته"),
              ),
            deepRoute = HomeDeepRoute.MINING,
          ),
        ),
      deepRoute = HomeDeepRoute.MINING,
    )

  val rootDivisions: List<HomeExplorerNode> = listOf(industrialRootNode, miningRootNode)

  fun resolvePath(nodeIds: List<String>): List<HomeExplorerNode> {
    val result = mutableListOf<HomeExplorerNode>()
    var pool = rootDivisions
    for (id in nodeIds) {
      val match = pool.firstOrNull { it.id == id } ?: break
      result.add(match)
      pool = match.children
    }
    return result
  }
}
