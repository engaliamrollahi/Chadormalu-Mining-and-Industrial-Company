package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

data class IndustrialCompanyProfile(
  val id: String,
  val title: String,
  val shortTag: String,
  val sectorBadge: String,
  val headlineSpec: String,
  val summary: String,
  @DrawableRes val imageRes: Int,
  val accentColor: Color,
  val mapPin: GoogleMapPin,
  val detailContent: UnitDetailContent,
)

object IndustrialCompaniesRepository {

  val sarvCcppPin =
    GoogleMapPin(
      placeTitleFa = "نیروگاه سیکل ترکیبی سرو چادرملو (۴۹۲ مگاوات)",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، سایت نیروگاهی مجتمع صنعتی چادرملو",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3962,53.7314",
      latitude = 32.3962,
      longitude = 53.7314,
    )

  val miningComplexPin =
    GoogleMapPin(
      placeTitleFa = "مجتمع معدنی و کارخانه تغلیظ چادرملو",
      addressFa = "۱۸۰ کیلومتری شمال شرقی یزد، جاده یزد - طبس، حاشیه کویر ساغند",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.2886,55.4958",
      latitude = 32.2886,
      longitude = 55.4958,
    )

  private val pelletizingPin =
    GoogleMapPin(
      placeTitleFa = "مجتمع گندله‌سازی اردکان (شرکت چادرملو)",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، زون شمالی مجتمع صنعتی چادرملو",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.4005,53.7220",
      latitude = 32.4005,
      longitude = 53.7220,
    )

  private val chadormaluSteelPin =
    GoogleMapPin(
      placeTitleFa = "کارخانه فولادسازی و مگامدول احیا مستقیم چادرملو",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، زون ذوب و ریخته‌گری کچاد",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3920,53.7240",
      latitude = 32.3920,
      longitude = 53.7240,
    )

  private val ghadirSteelPin =
    GoogleMapPin(
      placeTitleFa = "شرکت آهن و فولاد غدیر ایرانیان (IGISCO)",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، سایت ۸۶ هکتاری آهن و فولاد غدیر ایرانیان",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3855,53.7195",
      latitude = 32.3855,
      longitude = 53.7195,
    )

  private val arfaSteelPin =
    GoogleMapPin(
      placeTitleFa = "شرکت آهن و فولاد ارفع (مجتمع فولاد ارفع اردکان)",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، شهرک صنعتی فولادی اردکان",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3790,53.7130",
      latitude = 32.3790,
      longitude = 53.7130,
    )

  private val arfaSubstationPin =
    GoogleMapPin(
      placeTitleFa = "پست برق ۴۰۰ و ۲۳۰ کیلوولت ارفع (جوار نیروگاه سرو)",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، مجاور نیروگاه سیکل ترکیبی سرو و کارخانه فولاد ارفع",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3935,53.7295",
      latitude = 32.3935,
      longitude = 53.7295,
    )

  private val cpgParsPin =
    GoogleMapPin(
      placeTitleFa = "شرکت بین‌المللی معدنی و صنعتی سی‌پی‌جی پارس (CPG Pars)",
      addressFa = "کیلومتر ۲۵ جاده اردکان - نائین، مرکز مهندسی، بهره‌برداری و اجرای پروژه‌های انرژی چادرملو",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.3970,53.7280",
      latitude = 32.3970,
      longitude = 53.7280,
    )

  private val sarmadAbarkuhPin =
    GoogleMapPin(
      placeTitleFa = "شرکت صنایع آهن و فولاد سرمد ابرکوه",
      addressFa = "کیلومتر ۱۵ جاده ابرکوه - یزد، شهرستان ابرکوه، استان یزد",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=31.1580,53.2650",
      latitude = 31.1580,
      longitude = 53.2650,
    )

  private val ghadirDetail =
    UnitDetailContent(
      id = "company_ghadir",
      title = "آهن و فولاد غدیر ایرانیان",
      subtitle = "تولیدکننده بزرگ آهن اسفنجی (DRI) و بریکت گرم (HBI) در مجتمع اردکان",
      badge = "سهام‌داری مشترک کچاد و غدیر • ۸۶ هکتار",
      location = ghadirSteelPin.addressFa,
      imageRes = R.drawable.img_ghadir_dri,
      description =
        "شرکت آهن و فولاد غدیر ایرانیان با مشارکت استراتژیک شرکت معدنی و صنعتی چادرملو، هلدینگ غدیر و ایمیدرو در زمینی به مساحت ۸۶ هکتار در کیلومتر ۲۵ جاده اردکان - نائین احداث شده است. این مجتمع با دریافت گندله از خطوط گندله‌سازی چادرملو، سالانه حدود ۸۰۰ تا ۹۰۰ هزار تن آهن اسفنجی سرد و بریکت گرم (HBI) با درجه فلزشدگی بالا تولید و به واحدهای ذوب داخلی و صادراتی ارسال می‌کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت اسمی DRI", "۸۰۰+", "هزار تن در سال"),
          MetricSpec("تکنولوژی فرآیند", "MIDREX", "گازمحور + HBI"),
          MetricSpec("مساحت سایت", "۸۶", "هکتار"),
          MetricSpec("تأمین ماده اولیه", "گندله کچاد", "جوار گندله‌سازی اردکان"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "ghadir_shaft",
            tabTitle = "کوره شفت احیای مستقیم",
            heading = "کوره احیای مستقیم و فرآیند تولید آهن اسفنجی و بریکت HBI",
            summary =
              "گندله پخته از بالای کوره شفت شارژ شده و در تماس با گاز داغ احیاکننده سرشار از H₂ و CO بدون ذوب‌شدن به آهن اسفنجی تبدیل می‌شود؛ بخشی از محصول به صورت گرم وارد دستگاه‌های بریکت‌ساز (HBI) برای حمل ایمن و صادرات می‌گردد.",
            specs =
              listOf(
                MetricSpec("درجه فلزشدگی", "بالای ۹۲٪", "کیفیت ممتاز شارژ EAF"),
                MetricSpec("محصول دوگانه", "آهن اسفنجی سرد + HBI", "انعطاف‌پذیر در ذخیره‌سازی و ارسال"),
              ),
          ),
          TechnicalSubsystem(
            id = "ghadir_reformer",
            tabTitle = "واحد ریفرمر و بازیافت گاز",
            heading = "ریفرمر کاتالیستی، رکوپراتور حرارتی و کمپرسورهای گاز فرآیندی",
            summary =
              "تبدیل کاتالیستی گاز طبیعی و گاز برگشتی بالای کوره به گاز احیاکننده، همراه با بازیافت گرمای دودکش جهت کاهش چشمگیر مصرف انرژی ویژه و آب صنعتی در سایت ۸۶ هکتاری اردکان.",
            specs =
              listOf(
                MetricSpec("کمپرسورهای اصلی", "کمپرسور گاز فرآیندی و هوا", "پایداری جریان مداوم"),
                MetricSpec("مدیریت آب", "برج‌های خنک‌کن و تصفیه مدار بسته", "بهره‌وری در اقلیم کویری"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "تأمین گندله از مجتمع اردکان", "دریافت گندله پخته با نوارنقاله و سرندکردن نرمه‌های ورودی"),
          ProcessStage("۲", "احیا در کوره شفت MIDREX", "اکسیژن‌زدایی گندله توسط گاز احیا در دمای حدود ۸۵۰–۹۰۰ درجه"),
          ProcessStage("۳", "بریکت‌سازی گرم (HBI) یا خنک‌کاری", "تراکم آهن اسفنجی داغ برای افزایش چگالی و کاهش اکسیداسیون"),
          ProcessStage("۴", "ذخیره‌سازی و ارسال به فولادسازان", "تغذیه کارخانه‌های ارفع، چادرملو و شبکه صادراتی"),
        ),
      operationalNotes =
        listOf(
          "پایش مستمر دمای سیلوهای آهن اسفنجی سرد و حفظ اتمسفر نیتروژن (ازت) جهت جلوگیری از خودگرمایی محصول ضروری است.",
          "کنترل نسبت H₂/CO خروجی ریفرمر و سلامت لوله‌های کاتالیستی نقش کلیدی در پایداری فلزشدگی و مصرف بهینه گاز دارد.",
        ),
      route = AppSectionRoute.PELLETIZING_DRI,
    )

  private val arfaDetail =
    UnitDetailContent(
      id = "company_arfa",
      title = "شرکت آهن و فولاد ارفع",
      subtitle = "مجتمع یکپارچه احیای مستقیم، ذوب قوس الکتریکی و ریخته‌گری مداوم شمش اردکان",
      badge = "کچاد و سرمایه‌گذاران • ۱ میلیون تن",
      location = arfaSteelPin.addressFa,
      imageRes = R.drawable.img_arfa_steel,
      description =
        "شرکت آهن و فولاد ارفع یکی از قطب‌های برجسته فولادسازی استان یزد و زیرمجموعه هم‌گروه در کیلومتر ۲۵ جاده اردکان - نائین است که شرکت چادرملو از سهام‌داران عمده آن به شمار می‌رود. این مجتمع با بهره‌گیری هم‌زمان از واحد احیای مستقیم (حدود ۸۰۰ هزار تن DRI)، کوره قوس الکتریکی (EAF)، کوره پاتیلی (LF) و ماشین ریخته‌گری مداوم (CCM)، سالانه نزدیک به یک میلیون تن شمش فولادی بیلت تولید می‌کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت شمش فولادی", "~۱", "میلیون تن در سال"),
          MetricSpec("واحد احیای مستقیم", "۸۰۰", "هزار تن DRI"),
          MetricSpec("خط تولید فولاد", "EAF+LF+CCM", "شمش بیلت ساختمانی و آلیاژی"),
          MetricSpec("هم‌جواری راهبردی", "اردکان", "در زنجیره گندله چادرملو"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "arfa_dri_melt",
            tabTitle = "احیا و شارژ مستقیم DRI",
            heading = "واحد احیای مستقیم ارفع و نوار شارژ پیوسته به کوره ذوب",
            summary =
              "اتصال مستقیم مگامدول احیای مستقیم به سوله‌های روزانه ذوب باعث شارژ یکنواخت آهن اسفنجی، کاهش مصرف الکترود گرافیتی و ثبات ترکیب مذاب در مقایسه با ذوب ۱۰۰٪ قراضه می‌شود.",
            specs =
              listOf(
                MetricSpec("نسبت شارژ اسفنجی", "۸۵ تا ۹۵٪ DRI", "کاهش ناخالصی مس و قلع"),
                MetricSpec("اتوماسیون شارژ", "تغذیه پنجمین سوراخ سقف کوره", "حداقل بازشدن سقف EAF"),
              ),
          ),
          TechnicalSubsystem(
            id = "arfa_eaf_ccm",
            tabTitle = "ذوب EAF، پاتیلی و ریخته‌گری",
            heading = "کوره قوس پرقدرت، متالورژی ثانویه و ماشین ریخته‌گری چندخطی",
            summary =
              "مذاب‌سازی سریع در کوره EAF، تنظیم دقیق آنالیز در کوره پاتیلی LF با تزریق آرگون و آلیاژها، و سپس انجماد مداوم شمش‌های مربع ۱۳۰×۱۳۰ تا ۱۵۰×۱۵۰ میلی‌متر در خطوط CCM.",
            specs =
              listOf(
                MetricSpec("مقطع شمش خروجی", "بیلت ۱۳۰ و ۱۵۰ mm", "گریدهای ۳SP، ۵SP و آلیاژی"),
                MetricSpec("غبارگیر صنعتی", "فیلتر بگ‌هاوس با بازیابی حرارت", "کنترل آلایندگی ذوب"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "احیای گندله در واحد DRI ارفع", "تولید آهن اسفنجی داغ/سرد با کیفیت متالورژیکی بالا"),
          ProcessStage("۲", "ذوب در کوره قوس الکتریکی (EAF)", "ذوب‌سازی مداوم با قوس سه‌فاز و سرباره پفکی"),
          ProcessStage("۳", "آلیاژدهی در کوره پاتیلی (LF)", "تنظیم دما، اکسیژن‌زدایی و شیمی نهایی مذاب"),
          ProcessStage("۴", "ریخته‌گری شمش بیلت (CCM)", "برش اتوماتیک، خنک‌کاری و ارسال به نوردکاران کشور"),
        ),
      operationalNotes =
        listOf(
          "همگام‌سازی دمای تخلیه پاتیل در EAF با برنامه ریخته‌گری متوالی (Sequence Casting) در CCM مهم‌ترین عامل بهره‌وری و کاهش افت نسوز پاتیل است.",
          "بازرسی سیستم خنک‌کن پانل‌های دیواره و سقف کوره EAF پیش از هر شیفت ذوب از خطرات نشت آب به داخل مذاب جلوگیری می‌کند.",
        ),
      route = AppSectionRoute.STEELMAKING,
    )

  private val cpgParsDetail =
    UnitDetailContent(
      id = "company_cpg",
      title = "شرکت بین‌المللی سی‌پی‌جی پارس",
      subtitle = "بازوی فنی، مهندسی، پیمانکاری انرژی پاک و نگهداری تجهیزات گروه چادرملو",
      badge = "مجری خورشیدی و سولارواش",
      location = cpgParsPin.addressFa,
      imageRes = R.drawable.img_eq_solar_wash_1796577611245,
      description =
        "شرکت بین‌المللی معدنی و صنعتی سی‌پی‌جی پارس (CPG Pars) به عنوان بازوی اجرایی و مهندسی تخصصی در زنجیره چادرملو، نقش محوری در احداث، راه‌اندازی و بهره‌برداری نیروگاه‌های خورشیدی چادرملو (امید ۱، پرتو / امید ۲، بهاباد و پروژه‌های توسعه) و همچنین طراحی و ساخت تجهیزات بومی مانند ربات مکانیزه شستشوی پنل‌های خورشیدی (SolarWash) بر عهده دارد.",
      highlights =
        listOf(
          MetricSpec("حوزه فعالیت", "EPC و O&M", "انرژی پاک و صنعتی"),
          MetricSpec("پروژه‌های شاخص", "۳×۱۰ MW +", "نیروگاه‌های خورشیدی"),
          MetricSpec("نوآوری بومی", "SolarWash", "ربات ۶ جکه تراکتوری"),
          MetricSpec("استاندارد اجرا", "۲٬۳۰۰B+ ریال", "بومی‌سازی تجهیزات"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "cpg_solar_epc",
            tabTitle = "اجرای نیروگاه‌های خورشیدی",
            heading = "طراحی، تأمین و بهره‌برداری نیروگاه‌های فتوولتائیک چادرملو",
            summary =
              "مدیریت صفر تا صد ساخت نیروگاه‌های ۱۰ مگاواتی امید (ترکردار)، پرتو / امید ۲ (پایه ثابت اردکان)، فروزان بهاباد و بهینه‌سازی بهره‌برداری شبکه در شرایط کویری یزد.",
            specs =
              listOf(
                MetricSpec("امید ۱ و پرتو ۲", "۲۰ مگاوات در اردکان", "فناوری‌های ترکردار و پایه ثابت"),
                MetricSpec("فروزان بهاباد", "۱۰ مگاوات شرق یزد", "احداث در ۱۵ هکتار"),
              ),
          ),
          TechnicalSubsystem(
            id = "cpg_solarwash",
            tabTitle = "ربات سولارواش و نگهداری",
            heading = "طراحی و بهره‌برداری ربات ۶ جکه شستشوی پنل خورشیدی",
            summary =
              "ربات بومی نصب‌شده بر روی تراکتور باغی ۴۷۵ با بازوی مفصلی و نازل‌های پاشش آب مقطر، قادر به شستشوی هزاران پنل در روز با حداقل مصرف آب و بدون خط‌انداختن روی شیشه ماژول‌ها است.",
            specs =
              listOf(
                MetricSpec("مبنای ایمنی", "سنسور زاویه + دمای آب", "حداکثر ΔT برابر ۱۰°C"),
                MetricSpec("بازه باد مجاز", "زیر ۱۰ متر بر ثانیه", "هماهنگ با سیستم SCADA"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "مطالعات پتانسیل‌سنجی و مهندسی", "طراحی برقی، سازه‌ای و حفاظت پست‌های فتوولتائیک و صنعتی"),
          ProcessStage("۲", "تأمین، اجرا و راه‌اندازی (EPC)", "نصب پنل‌ها، اینورترها، کمباینرها و تست شبکه ۲۰kV"),
          ProcessStage("۳", "بهره‌برداری و PM هوشمند (O&M)", "سولارواش دوره‌ای، ترموگرافی اتصالات و عیب‌یابی میدانی"),
        ),
      operationalNotes =
        listOf(
          "هماهنگی مجوزهای ایمنی سامانه پارسه و استقرار ناظر HSE پیش از هر عملیات شستشو یا تعمیرات کلیدی در سایت‌های اردکان الزامی است.",
          "ثبت مستندات بازرسی‌های دوره‌ای کمباینرباکس‌ها و اینورترها در سامانه یکپارچه، زمان رفع خرابی (MTTR) را به شدت کاهش می‌دهد.",
        ),
      route = AppSectionRoute.SOLAR_POWER_PLANT,
    )

  private val sarmadDetail =
    UnitDetailContent(
      id = "company_sarmad",
      title = "فولاد سرمد ابرکوه",
      subtitle = "تکمیل‌کننده زنجیره پایین‌دست چادرملو در تولید میلگرد شاخه و کلاف ساختمانی",
      badge = "زیرمجموعه کچاد • ابرکوه یزد",
      location = sarmadAbarkuhPin.addressFa,
      imageRes = R.drawable.img_eq_substation_tx_1796577611826,
      description =
        "شرکت صنایع آهن و فولاد سرمد ابرکوه به عنوان بازوی نورد و تولید مقاطع طویل فولادی گروه چادرملو در شهرستان ابرکوه استان یزد فعالیت می‌کند. این کارخانه با تبدیل شمش‌های بیلت تولیدی مجتمع‌های فولادسازی اردکان به میلگرد آجدار استاندارد (سایز ۸ تا ۳۲ میلی‌متر) و طرح توسعه ذوب و ریخته‌گری اختصاصی، زنجیره معدن تا محصول نهایی چادرملو را در استان یزد تکمیل می‌نماید.",
      highlights =
        listOf(
          MetricSpec("ظرفیت خط نورد", "۴۵۰+", "هزار تن میلگرد/سال"),
          MetricSpec("مواد اولیه", "شمش بیلت", "تأمین‌شده از اردکان"),
          MetricSpec("سایز تولیدی", "۸ تا ۳۲", "میلی‌متر (شاخه و کلاف)"),
          MetricSpec("موقعیت استقرار", "ابرکوه", "استان یزد"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "sarmad_reheat",
            tabTitle = "کوره پیش‌گرم و نورد گرم",
            heading = "کوره پیش‌گرم گام‌بردار و قفسه‌های نورد پیوسته",
            summary =
              "شمش‌های بیلت تا حدود ۱۱۵۰ تا ۱۲۰۰ درجه سانتی‌گراد در کوره پیش‌گرم حرارت دیده و سپس از ۱۸ تا ۲۲ قفسه نورد افقی و عمودی عبور می‌کنند تا به قطر و آج استاندارد برسند.",
            specs =
              listOf(
                MetricSpec("گرید استاندارد", "A3 / 400C & A2", "میلگرد آجدار ساختمانی"),
                MetricSpec("سردسازی کنترل‌شده", "سیستم ترمکس (Thermex)", "افزایش استحکام تسلیم و جوش‌پذیری"),
              ),
          ),
          TechnicalSubsystem(
            id = "sarmad_qc",
            tabTitle = "آزمایشگاه و بسته‌بندی اتوماتیک",
            heading = "کنترل کشش، خمش، بستر خنک‌کن و باندلینگ",
            summary =
              "تست‌های مخرب و غیرمخرب مکانیکی روی هر ذوب نوردشده، خنک‌کاری یکنواخت روی بستر شانه متحرک و بسته‌بندی خودکار ۱۲ متری جهت عرضه در بورس کالا.",
            specs =
              listOf(
                MetricSpec("بستر خنک‌کن", "Cooling Bed طول بالا", "جلوگیری از تاب‌برداشتن میلگرد"),
                MetricSpec("شبکه تأمین", "بازار داخلی و صادرات", "متصل به زنجیره کچاد"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "دریافت شمش بیلت از اردکان", "بازرسی شیمیایی و ابعادی بیلت‌های ۱۵۰×۱۵۰ ورودی"),
          ProcessStage("۲", "پیش‌گرمایش در کوره گام‌بردار", "رساندن یکنواخت شمش به دمای پلاستیک نورد بدون دکربوریزاسیون"),
          ProcessStage("۳", "نورد پیوسته و کوئنچ ترمکس", "کاهش سطح مقطع مرحله‌ای و ایجاد خواص مکانیکی استاندارد"),
          ProcessStage("۴", "خنک‌کاری، برش و بسته‌بندی", "باندل‌سازی استاندارد شاخه‌های ۱۲ متری با برچسب رهگیری"),
        ),
      operationalNotes =
        listOf(
          "تنظیم دقیق فشار و دبی آب نازل‌های ترمکس مستقیماً تعیین‌کننده استحکام نهایی و انعطاف‌پذیری میلگرد آجدار است.",
          "کنترل سایش غلتک‌های قفسه‌های پایانی نورد، دقت وزنی و ارتفاع آج میلگرد مطابق با استاندارد ملی ۳۱۳۲ را تضمین می‌کند.",
        ),
      route = AppSectionRoute.STEELMAKING,
    )

  private val arfaSubstationDetail =
    UnitDetailContent(
      id = "company_arfa_substation",
      title = "پست برق ۴۰۰ و ۲۳۰ کیلوولت ارفع",
      subtitle = "پست انتقال فشار قوی ۶۳۰ مگاواتی همجوار نیروگاه سرو و رینگ انتقال اردکان",
      badge = "۴۰۰ / ۲۳۰ kV • ۶۳۰ مگاوات",
      location = arfaSubstationPin.addressFa,
      imageRes = R.drawable.img_arfa_substation,
      description =
        "پست برق ۴۰۰ و ۲۳۰ کیلوولت ارفع در مجاورت مستقیم نیروگاه سیکل ترکیبی سرو و مجتمع صنعتی چادرملو (کیلومتر ۲۵ جاده اردکان - نائین) احداث شده است. این مجموعه شامل یک پست اصلی انتقال ۴۰۰ کیلوولت با ظرفیت پشتیبانی حدود ۶۳۰ مگاوات و یک پست داخلی ۲۳۰ کیلوولت (۲۳۰ مگاوات) است که ضمن تبادل انرژی با رینگ ۴۰۰ کیلوولت برق منطقه‌ای یزد و نیروگاه سرو، برق پایدار و باکیفیت کوره‌های قوس الکتریکی و خطوط احیای مستقیم ارفع را تأمین می‌کند.",
      highlights =
        listOf(
          MetricSpec("قدرت پست ۴۰۰kV", "۶۳۰", "مگاوات انتقال"),
          MetricSpec("پست داخلی ۲۳۰kV", "۲۳۰", "مگاوات توزیع"),
          MetricSpec("سطوح ولتاژ", "۴۰۰ / ۲۳۰ / ۳۳", "کیلوولت"),
          MetricSpec("هم‌جواری کلیدی", "نیروگاه سرو", "کیلومتر ۲۵ اردکان–نائین"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "arfa_sub_400",
            tabTitle = "سوییچ‌یارد ۴۰۰/۲۳۰ کیلوولت",
            heading = "پست فوق‌پیشرفته ۴۰۰ کیلوولت، بریکرهای SF6 و ترانسفورماتورهای قدرت",
            summary =
              "اتصال دوخطه به شبکه انتقال ۴۰۰ کیلوولت استان یزد و پست سرو اردکان، کاهش تلفات انتقال و تبدیل ولتاژ ۴۰۰ به ۲۳۰ کیلوولت با ترانسفورماتورهای قدرت کم‌تلفات و تپ‌چنجر اتوماتیک (OLTC).",
            specs =
              listOf(
                MetricSpec("ظرفیت پست اصلی", "۶۳۰ مگاوات", "مجهز به حفاظت دیفرانسیل باس‌بار"),
                MetricSpec("کلیدهای قدرت", "بریکرهای SF6 و سکسیونرها", "کلیدزنی سریع بارهای صنعتی"),
                MetricSpec("اتصال شبکه", "برق منطقه‌ای یزد + سرو", "تبادل انرژی با رینگ ۴۰۰kV اردکان"),
              ),
          ),
          TechnicalSubsystem(
            id = "arfa_sub_230_svc",
            tabTitle = "پست ۲۳۰kV و جبران‌ساز SVC",
            heading = "تغذیه ۲۳۰ کیلوولت کوره‌های ذوب EAF، فیلتر هارمونیک و SVC",
            summary =
              "پست داخلی ۲۳۰ کیلوولت به قدرت ۲۳۰ مگاوات، ولتاژ را به سطح ۳۳ کیلوولت برای ترانس‌های کوره قوس و واحدهای DRI می‌رساند و با سامانه جبران‌ساز توان راکتیو (SVC)، فلیکر و نوسانات لحظه‌ای قوس ذوب را خنثی می‌سازد.",
            specs =
              listOf(
                MetricSpec("قدرت بخش ۲۳۰kV", "۲۳۰ مگاوات", "تغذیه ذوب EAF و احیای مستقیم"),
                MetricSpec("کیفیت توان (PQ)", "SVC + فیلتر هارمونیک", "حذف فلیکر شبکه سراسری و نیروگاه سرو"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "دریافت توان از رینگ ۴۰۰kV و نیروگاه سرو", "تزریق پایدار انرژی از شبکه انتقال شمال یزد و بلوک ۴۹۲ مگاواتی"),
          ProcessStage("۲", "کاهش ولتاژ به ۲۳۰ کیلوولت", "تبدیل در ترانسفورماتورهای قدرت اصلی همراه با پایش گازهای محلول (DGA)"),
          ProcessStage("۳", "جبران توان راکتیو و حذف هارمونیک", "تثبیت ولتاژ شینه و جلوگیری از ضربه بار کوره‌های EAF به شبکه"),
          ProcessStage("۴", "تغذیه فیدرهای ۳۳kV ذوب و احیا", "تأمین برق بدون وقفه مجتمع آهن و فولاد ارفع در مجاورت نیروگاه"),
        ),
      operationalNotes =
        listOf(
          "هماهنگی رله‌های حفاظت دیفرانسیل و سنکرون چک بین باس ۴۰۰ کیلوولت ارفع و پست ۴۰۰ کیلوولت سرو اردکان در زمان پیک بار تابستان حیاتی است.",
          "پایش آنلاین دمای سیم‌پیچ ترانسفورماتورهای اصلی ۴۰۰/۲۳۰ کیلوولت و سطح فشار گاز SF6 در بریکرها از وظایف روزانه شیفت بهره‌برداری پست است.",
          "عملکرد صحیح بانک‌های خازنی و SVC هنگام استارت کوره قوس الکتریکی، از افت ولتاژ لحظه‌ای در مجتمع چادرملو و نیروگاه سرو جلوگیری می‌کند.",
        ),
      route = AppSectionRoute.INDUSTRIAL_COMPLEX,
    )

  val allCompanies: List<IndustrialCompanyProfile> =
    listOf(
      IndustrialCompanyProfile(
        id = "pelletizing",
        title = "گندله‌سازی و احیا مستقیم کچاد",
        shortTag = "CHADORMLU PELLET & DRI",
        sectorBadge = "۳.۴ م.ت گندله • ۱.۵۵ م.ت DRI",
        headlineSpec = "تأمین‌کننده اصلی گندله و آهن اسفنجی سایت اردکان",
        summary = "تبدیل کنسانتره معدن به گندله و مگامدول احیای مستقیم چادرملو در کیلومتر ۲۵ جاده اردکان - نائین",
        imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
        accentColor = IronTerracotta,
        mapPin = pelletizingPin,
        detailContent = ChadormaluRepository.pelletizingDriDetail,
      ),
      IndustrialCompanyProfile(
        id = "steelmaking",
        title = "فولادسازی و احیا مستقیم چادرملو",
        shortTag = "CHADORMLU STEELMAKING",
        sectorBadge = "۱ میلیون تن شمش بیلت/بلوم",
        headlineSpec = "کوره قوس الکتریکی EAF، پاتیلی LF و ریخته‌گری مداوم CCM",
        summary = "کارخانه ذوب و ریخته‌گری اختصاصی چادرملو متصل به مگامدول اردکان و نیروگاه سرو",
        imageRes = R.drawable.img_steel_plant,
        accentColor = ChadormaluAmber,
        mapPin = chadormaluSteelPin,
        detailContent = ChadormaluRepository.steelmakingDetail,
      ),
      IndustrialCompanyProfile(
        id = "company_ghadir",
        title = "شرکت آهن و فولاد غدیر ایرانیان",
        shortTag = "GHADIR IRANIAN (IGISCO)",
        sectorBadge = "۸۰۰+ هزار تن DRI و HBI",
        headlineSpec = "سایت مستقل ۸۶ هکتاری تولید آهن اسفنجی و بریکت گرم در اردکان",
        summary = "شرکت هم‌گروه کچاد و غدیر در کیلومتر ۲۵ جاده اردکان - نائین با فرآیند احیای مستقیم MIDREX",
        imageRes = R.drawable.img_ghadir_dri,
        accentColor = IndustrialCyan,
        mapPin = ghadirSteelPin,
        detailContent = ghadirDetail,
      ),
      IndustrialCompanyProfile(
        id = "company_arfa",
        title = "شرکت آهن و فولاد ارفع",
        shortTag = "ARFA IRON & STEEL",
        sectorBadge = "۱ میلیون تن شمش + ۸۰۰K DRI",
        headlineSpec = "مجتمع یکپارچه احیا مستقیم و فولادسازی EAF/CCM در اردکان",
        summary = "تولیدکننده شمش فولادی بیلت در کیلومتر ۲۵ جاده اردکان - نائین با سهام‌داری عمده چادرملو",
        imageRes = R.drawable.img_arfa_steel,
        accentColor = SolarSunGold,
        mapPin = arfaSteelPin,
        detailContent = arfaDetail,
      ),
      IndustrialCompanyProfile(
        id = "company_arfa_substation",
        title = "پست برق ۴۰۰ و ۲۳۰ کیلوولت ارفع",
        shortTag = "ARFA 400/230 KV SUBSTATION",
        sectorBadge = "۶۳۰ مگاوات • جوار نیروگاه سرو",
        headlineSpec = "پست انتقال ۴۰۰/۲۳۰ کیلوولت و پست داخلی ۲۳۰ MW در مجاورت نیروگاه سرو",
        summary = "اتصال پایدار شبکه انتقال ۴۰۰kV اردکان و نیروگاه سرو به کوره‌های قوس و واحدهای فولادی",
        imageRes = R.drawable.img_arfa_substation,
        accentColor = Color(0xFF0EA5E9),
        mapPin = arfaSubstationPin,
        detailContent = arfaSubstationDetail,
      ),
      IndustrialCompanyProfile(
        id = "company_cpg",
        title = "شرکت بین‌المللی سی‌پی‌جی پارس",
        shortTag = "CPG PARS ENGINEERING",
        sectorBadge = "EPC خورشیدی و ربات سولارواش",
        headlineSpec = "مجری نیروگاه‌های خورشیدی چادرملو و سامانه شستشوی رباتیک",
        summary = "بازوی مهندسی، اجرا و بهره‌برداری نیروگاه‌های امید ۱، پرتو ۲، بهاباد و پروژه‌های اردکان",
        imageRes = R.drawable.img_eq_solar_wash_1796577611245,
        accentColor = EmeraldEco,
        mapPin = cpgParsPin,
        detailContent = cpgParsDetail,
      ),
      IndustrialCompanyProfile(
        id = "company_sarmad",
        title = "صنایع آهن و فولاد سرمد ابرکوه",
        shortTag = "SARMAD ABARKUH STEEL",
        sectorBadge = "۴۵۰+ هزار تن میلگرد شاخه و کلاف",
        headlineSpec = "خط نورد گرم مقاطع طویل فولادی و ترمکس در ابرکوه یزد",
        summary = "واحد پایین‌دست گروه چادرملو برای تبدیل شمش اردکان به میلگرد استاندارد ساختمانی",
        imageRes = R.drawable.img_eq_substation_tx_1796577611826,
        accentColor = Color(0xFF8B5CF6),
        mapPin = sarmadAbarkuhPin,
        detailContent = sarmadDetail,
      ),
    )

  fun findCompanyById(id: String): IndustrialCompanyProfile? =
    allCompanies.firstOrNull { it.id == id }

  fun mapPinForUnitId(unitId: String): GoogleMapPin? =
    when (unitId) {
      "solar" -> SolarPlantsPortfolioRepository.omidMapPin
      "solar_parto" -> SolarPlantsPortfolioRepository.partoMapPin
      "solar_bahabad" -> SolarPlantsPortfolioRepository.bahabadMapPin
      "solar_khezrabad" -> SolarPlantsPortfolioRepository.khezrabadMapPin
      "combined_cycle" -> sarvCcppPin
      "mining" -> miningComplexPin
      else -> findCompanyById(unitId)?.mapPin
    }
}
