package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

data class GoogleMapPin(
  val placeTitleFa: String,
  val addressFa: String,
  val mapsUrl: String,
  val latitude: Double,
  val longitude: Double,
) {
  val coordinatesLabel: String
    get() = String.format("%.4f° N, %.4f° E", latitude, longitude)

  val fallbackSearchUrl: String
    get() = "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude"
}

data class SolarPlantProfile(
  val id: String,
  val shortCode: String,
  val title: String,
  val subtitle: String,
  val capacityMw: Int,
  val technologyBadge: String,
  val statusBadge: String,
  val commissioningDate: String,
  val areaHectares: String,
  val locationSummary: String,
  @DrawableRes val imageRes: Int,
  val accentColor: Color,
  val mapPin: GoogleMapPin,
  val quickSpecs: List<MetricSpec>,
  val detailContent: UnitDetailContent,
)

object SolarPlantsPortfolioRepository {

  val omidMapPin =
    GoogleMapPin(
      placeTitleFa = "نیروگاه خورشیدی ۱۰ مگاواتی امید (شهید فخری‌زاده)",
      addressFa = "اردکان، کیلومتر ۲۵ جاده اردکان - نائین (جوار مجتمع صنعتی چادرملو)",
      mapsUrl = "https://maps.app.goo.gl/FQ375jcspns3MGi46?g_st=ac",
      latitude = 32.3985,
      longitude = 53.7290,
    )

  val partoMapPin =
    GoogleMapPin(
      placeTitleFa = "نیروگاه خورشیدی دوم ۱۰ مگاواتی پرتو (امید ۲)",
      addressFa = "اردکان، مجاورت مجتمع صنعتی چادرملو (پایه ثابت ۱۵ هکتاری)",
      mapsUrl = "https://maps.app.goo.gl/VbTA1BKuppLvhm7U6?g_st=ac",
      latitude = 32.3955,
      longitude = 53.7335,
    )

  val bahabadMapPin =
    GoogleMapPin(
      placeTitleFa = "نیروگاه خورشیدی ۱۰ مگاواتی فروزان بهاباد",
      addressFa = "شهرستان بهاباد، استان یزد (سایت ۱۵ هکتاری خورشیدی چادرملو)",
      mapsUrl = "https://maps.app.goo.gl/ZvYSvnLpG4KyCwkh8?g_st=ac",
      latitude = 31.8740,
      longitude = 56.0225,
    )

  val khezrabadMapPin =
    GoogleMapPin(
      placeTitleFa = "نیروگاه خورشیدی ۱۰۰ مگاواتی خضرآباد اشکذر",
      addressFa = "دشت خضرآباد، شهرستان اشکذر، استان یزد",
      mapsUrl = "https://www.google.com/maps/search/?api=1&query=32.0250,53.9520",
      latitude = 32.0250,
      longitude = 53.9520,
    )

  private val partoDetailContent =
    UnitDetailContent(
      id = "solar_parto",
      title = "نیروگاه خورشیدی پرتو (امید ۲)",
      subtitle = "دومین نیروگاه خورشیدی ۱۰ مگاواتی چادرملو با استراکچر پایه ثابت در اردکان",
      badge = "۱۰ مگاوات • شهریور ۱۴۰۳",
      location = partoMapPin.addressFa,
      imageRes = R.drawable.img_solar_parto,
      description =
        "دومین نیروگاه خورشیدی ۱۰ مگاواتی شرکت معدنی و صنعتی چادرملو (شناخته‌شده با نام پرتو / امید ۲) در شهریور ۱۴۰۳ در زمینی به مساحت ۱۵ هکتار در مجاورت مجتمع صنعتی اردکان به بهره‌برداری رسید. این نیروگاه توسط شرکت بین‌المللی سی‌پی‌جی پارس (CPG Pars) با سرمایه‌گذاری بیش از ۲٬۳۰۰ میلیارد ریال اجرا شده است و با استفاده از ۱۴٬۹۳۰ پنل ۶۷۰ واتی پرقدرت، سالانه حدود ۲۱.۸ میلیون کیلووات‌ساعت برق پاک تولید می‌کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت نامی AC", "۱۰", "مگاوات"),
          MetricSpec("تعداد پنل ۶۷۰W", "۱۴٬۹۳۰", "ماژول راندمان بالا"),
          MetricSpec("اینورتر صنعتی", "۸۰", "واحد ۱۲۵ کیلوواتی"),
          MetricSpec("کمباینرباکس و پست", "۴۰ + ۴", "۴۰ باکس و ۴ پست ۲۰kV"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "parto_panels",
            tabTitle = "پنل‌ها و استراکچر ثابت",
            heading = "۱۴٬۹۳۰ پنل فتوولتائیک ۶۷۰ واتی روی سازه گالوانیزه پایه ثابت",
            summary =
              "برخلاف واحد اول امید که مجهز به ردیاب تک‌محوره است، در نیروگاه پرتو (امید ۲) به جایگزینی پنل‌های نسل جدید ۶۷۰ واتی با چیدمان ثابت رو به جنوب (با زاویه بهینه تابش کویری) مساحت اشغال‌شده از ۳۰ هکتار به ۱۵ هکتار کاهش یافته و هزینه نگهداری مکانیکی به حداقل رسیده است.",
            specs =
              listOf(
                MetricSpec("نوع سازه نصب", "پایه ثابت گالوانیزه گرم", "مقاوم در برابر طوفان شن کویری"),
                MetricSpec("مساحت سایت", "۱۵ هکتار", "بهره‌وری بالای سطح زمین"),
                MetricSpec("توان هر ماژول", "۶۷۰ وات", "مجموع ۱۴٬۹۳۰ ماژول (حدود ۱۰ MWp DC)"),
                MetricSpec("تولید پاک سالانه", "۲۱.۸ میلیون kWh", "تأمین انرژی سبز مجتمع اردکان"),
              ),
          ),
          TechnicalSubsystem(
            id = "parto_inverters",
            tabTitle = "اینورترها و کمباینر باکس",
            heading = "۸۰ دستگاه اینورتر ۱۲۵ کیلوواتی و ۴۰ کمباینرباکس تجمیع DC/AC",
            summary =
              "توان خروجی رشته‌های خورشیدی از طریق ۴۰ کمباینرباکس مجهز به حفاظت اضافه ولتاژ (SPD) و فیوزهای رشته‌ای، به ۸۰ اینورتر رشته‌ای ۱۲۵ کیلوواتی منتقل می‌شود تا با راندمان تبدیل بالا به شبکه داخلی ۲۳۰/۴۰۰ ولت و پس از آن به ترانسفورماتورهای افزاینده متصل گردد.",
            specs =
              listOf(
                MetricSpec("تعداد اینورترها", "۸۰ دستگاه", "توان نامی هر واحد ۱۲۵ kW"),
                MetricSpec("تعداد کمباینرباکس", "۴۰ باکس", "توزیع‌شده در زون‌های فیلد"),
                MetricSpec("بهره‌وری تبدیل", "بالاتر از ۹۸.۵٪", "ردیابی نقطه بیشینه توان (MPPT)"),
              ),
          ),
          TechnicalSubsystem(
            id = "parto_substation",
            tabTitle = "پست‌ها و کلیدخانه ۲۰ کیلوولت",
            heading = "۴ پست کامپکت افزاینده و ۱ کلیدخانه اصلی ۲۰ کیلوولت",
            summary =
              "خروجی اینورترها در ۴ پست فشار متوسط تجمیع و به سطح ولتاژ ۲۰ کیلوولت افزایش می‌یابد و سپس از طریق کلیدخانه ۲۰ کیلوولت اختصاصی و رله‌های حفاظتی به شینه توزیع مجتمع صنعتی چادرملو و شبکه متصل می‌شود.",
            specs =
              listOf(
                MetricSpec("پست‌های تجمیع", "۴ پست اختصاصی", "افزایش ولتاژ به ۲۰ کیلوولت"),
                MetricSpec("اتصال شبکه", "۱ کلیدخانه ۲۰ kV", "مجهز به حفاظت دیفرانسیل و فیدر"),
                MetricSpec("پیمانکار و مجری", "سی‌پی‌جی پارس (CPG Pars)", "بیش از ۲٬۳۰۰ میلیارد ریال سرمایه‌گذاری"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "جذب تابش در آرایه ثابت", "۱۴٬۹۳۰ ماژول ۶۷۰ واتی رو به جنوب روی سازه گالوانیزه ۱۵ هکتاری"),
          ProcessStage("۲", "تجمیع رشته‌ها در ۴۰ کمباینر", "حفاظت جریان مستقیم، کلیدزنی ایزوله و پایش جریان رشته‌ها"),
          ProcessStage("۳", "تبدیل DC به AC در ۸۰ اینورتر", "تولید برق متناوب سه فاز با اینورترهای ۱۲۵ کیلوواتی"),
          ProcessStage("۴", "پست‌های ۴ گانه و کلیدخانه ۲۰kV", "افزایش ولتاژ به ۲۰ کیلوولت و تزریق به شبکه برق مجتمع چادرملو"),
        ),
      operationalNotes =
        listOf(
          "به دلیل عدم وجود موتور و جک مکانیکی ترکر، خطاهای بادی و مکانیکی به صفر نزدیک است و تمرکز PM روی شستشوی پنل‌ها، پایش حرارتی ترمینال‌های ۴۰ کمباینرباکس و فیلتر اینورترهای ۱۲۵ کیلوواتی قرار دارد.",
          "پایش روزانه توازن جریان بین ۸۰ اینورتر برای شناسایی سریع افت راندمان، قطع فیوز رشته‌ای یا شاخه‌کشی معیوب ضروری است.",
          "کلیدخانه ۲۰ کیلوولت و ۴ پست کامپکت باید پیش از فصل اوج گرما (اردیبهشت تا شهریور) از نظر تهویه، ژل رطوبت‌گیر ترانس و تست عملکرد رله‌ها بازبینی شوند.",
          "شستشوی دوره‌ای ماژول‌های ۶۷۰ واتی پس از طوفان‌های گردوخاک اردکان باعث بازیابی ۱۰ تا ۱۸ درصدی توان خروجی لحظه‌ای می‌شود.",
        ),
      route = AppSectionRoute.SOLAR_POWER_PLANT,
    )

  private val bahabadDetailContent =
    UnitDetailContent(
      id = "solar_bahabad",
      title = "نیروگاه خورشیدی فروزان بهاباد",
      subtitle = "سومین نیروگاه خورشیدی ۱۰ مگاواتی چادرملو در شرق استان یزد (شهرستان بهاباد)",
      badge = "۱۰ مگاوات • بهمن ۱۴۰۳",
      location = bahabadMapPin.addressFa,
      imageRes = R.drawable.img_solar_bahabad,
      description =
        "نیروگاه خورشیدی ۱۰ مگاواتی فروزان بهاباد سومین نیروگاه فتوولتائیک گروه چادرملو است که در بهمن ۱۴۰۳ در زمینی به مساحت ۱۵ هکتار در شهرستان بهاباد استان یزد افتتاح شد. این نیروگاه با سرمایه‌گذاری حدود ۲٬۲۰۰ میلیارد ریال و طراحی پایه ثابت متناسب با اقلیم کویری و کوهپایه‌ای بهاباد احداث شده تا ضمن کمک به رفع ناترازی برق، پایداری شبکه توزیع منطقه را تقویت کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت نامی AC", "۱۰", "مگاوات"),
          MetricSpec("مساحت سایت", "۱۵", "هکتار"),
          MetricSpec("تاریخ بهره‌برداری", "بهمن ۱۴۰۳", "سومین خورشیدی کچاد"),
          MetricSpec("سرمایه‌گذاری طرح", "۲٬۲۰۰", "میلیارد ریال"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "bahabad_site",
            tabTitle = "اقلیم و آرایه خورشیدی",
            heading = "سایت ۱۵ هکتاری بهاباد با تابش مستقیم بالای فلات مرکزی",
            summary =
              "شهرستان بهاباد در شرق یزد از بالاترین شاخص‌های تابش روزانه خورشید (GHI > 2100 kWh/m²) و اختلاف دمای مناسب ارتفاعات برخوردار است که بازده سلول‌های سیلیکونی را نسبت به دشت‌های پست‌تر بهبود می‌بخشد.",
            specs =
              listOf(
                MetricSpec("تیپ سازه نصب", "پایه ثابت زاویه بهینه", "مقاومت بالا برابر بادهای محلی"),
                MetricSpec("تولید برآوردی سالانه", "حدود ۲۰ تا ۲۱ میلیون kWh", "پشتیبانی از شبکه شرق یزد"),
                MetricSpec("صرفه‌جویی مصرف آب", "بدون نیاز به آب خنک‌کن", "مزیت کلیدی در اقلیم خشک بهاباد"),
              ),
          ),
          TechnicalSubsystem(
            id = "bahabad_grid",
            tabTitle = "اینورتر و شبکه شرق یزد",
            heading = "تجهیزات تبدیل توان، پست ۲۰ کیلوولت و تقویت پایداری ولتاژ بهاباد",
            summary =
              "توان DC آرایه‌ها توسط زنجیره اینورترهای رشته‌ای به AC تبدیل شده و از طریق ترانسفورماتورهای افزاینده به شبکه ۲۰ کیلوولت شهرستان بهاباد تزریق می‌شود تا افت ولتاژ انتهای خط در پیک تابستان جبران گردد.",
            specs =
              listOf(
                MetricSpec("نقش در شبکه", "تزریق محلی و کاهش تلفات خط", "پشتیبانی اوج بار بهاباد"),
                MetricSpec("کاهش گاز گلخانه‌ای", "بیش از ۱۲٬۵۰۰ تن/سال", "معادل کاهش مصرف سوخت فسیلی"),
                MetricSpec("هم‌افزایی گروه", "کچاد و سی‌پی‌جی پارس", "مدیریت نگهداری متمرکز"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "دریافت تابش در ارتفاعات بهاباد", "بهره‌گیری از آسمان صاف کویری و زاویه ثابت بهینه پنل‌ها"),
          ProcessStage("۲", "تجمع و تبدیل توان فتوولتائیک", "جمع‌آوری جریان رشته‌ها در کمباینر و تبدیل در اینورترها"),
          ProcessStage("۳", "سنکرون با پست و کلیدخانه محلی", "حفاظت ولتاژ/فرکانس و تطبیق فاز در سطح ۲۰ کیلوولت"),
          ProcessStage("۴", "تزریق مستقیم به شبکه منطقه", "تقویت ولتاژ شبکه شهرستان بهاباد و تأمین برق پاک چادرملو"),
        ),
      operationalNotes =
        listOf(
          "به دلیل فاصله جغرافیایی سایت بهاباد از مجتمع اردکان، پایش از راه دور (SCADA) راندمان اینورترها و خطاهای شبکه توزیع منطقه اهمیت دوچندان دارد.",
          "بررسی منظم ولتاژ فیدر ۲۰ کیلوولت بهاباد در ساعات نیمه‌شب و اوج تابستان برای جلوگیری از تریپ‌های Overvoltage یا Undervoltage شبکه الزامی است.",
          "تمیزکاری فصلی پنل‌ها و کنترل اتصال زمین (Earthing) سازه‌های ثابت در خاک سنگلاخی کوهپایه‌ای بهاباد به صورت دوره‌ای انجام می‌شود.",
        ),
      route = AppSectionRoute.SOLAR_POWER_PLANT,
    )

  private val khezrabadDetailContent =
    UnitDetailContent(
      id = "solar_khezrabad",
      title = "نیروگاه خورشیدی ۱۰۰ مگاواتی خضرآباد",
      subtitle = "بزرگ‌ترین نیروگاه خورشیدی چادرملو در دشت خضرآباد اشکذر (فاز ۱: ۴۰ MW + فاز ۲: ۶۰ MW)",
      badge = "۱۰۰ مگاوات • طرح کلان",
      location = khezrabadMapPin.addressFa,
      imageRes = R.drawable.img_solar_khezrabad,
      description =
        "نیروگاه خورشیدی ۱۰۰ مگاواتی خضرآباد اشکذر بزرگ‌ترین پروژه انرژی تجدیدپذیر گروه چادرملو در استان یزد است که در زمینی حدود ۱۴۰ هکتار طراحی و در دو فاز (فاز اول ۴۰ مگاواتی به بهره‌برداری رسیده و فاز دوم توسعه ۶۰ مگاواتی) اجرا می‌شود. این مگاپروژه با سرمایه‌گذاری ارزی-ریالی در قالب طرح EPCF (حدود ۵۰ میلیون یورو معادل بیش از ۷٬۵۰۰ میلیارد تومان)، با استفاده از پنل‌های پرقدرت نسل جدید و صدها اینورتر صنعتی، برق پاک مورد نیاز توسعه فولاد سبز چادرملو را تأمین می‌نماید.",
      highlights =
        listOf(
          MetricSpec("ظرفیت کل طرح", "۱۰۰", "مگاوات (۴۰ + ۶۰ MW)"),
          MetricSpec("فاز اول فعال", "۴۰", "مگاوات آماده بهره‌برداری"),
          MetricSpec("مساحت دشت خضرآباد", "~۱۴۰", "هکتار سایت فتوولتائیک"),
          MetricSpec("اعتبار سرمایه‌گذاری", "~۵۰M €", "معادل ۷٬۵۰۰ میلیارد تومان"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "khezrabad_phases",
            tabTitle = "فازهای ۱ و ۲ (۴۰ + ۶۰ MW)",
            heading = "توسعه دو مرحله‌ای نیروگاه در شهرستان اشکذر استان یزد",
            summary =
              "پروژه خضرآباد به گونه‌ای طراحی شده که بخش ۴۰ مگاواتی آن به عنوان بزرگ‌ترین واحد خورشیدی تک‌سایت فاز اول در یزد وارد مدار شده و بخش ۶۰ مگاواتی تکمیلی، مجموع ظرفیت این سایت را به ۱۰۰ مگاوات می‌رساند.",
            specs =
              listOf(
                MetricSpec("ظرفیت فاز اول", "۴۰ مگاوات", "ورود به مدار تولید برق پاک"),
                MetricSpec("ظرفیت فاز دوم", "۶۰ مگاوات", "تکمیل مگاواحد ۱۰۰ مگاواتی"),
                MetricSpec("تولید سالانه کل ۱۰۰ MW", "حدود ۲۰۰+ میلیون kWh", "پشتیبانی صنایع انرژی‌بر استان"),
              ),
          ),
          TechnicalSubsystem(
            id = "khezrabad_tech",
            tabTitle = "پنل و ۳۷۵ اینورتر ۱۶۵kW",
            heading = "آرایه‌های مگاواتی با پنل‌های ۶۶۵W+ و اینورترهای ۱۶۵ کیلوواتی",
            summary =
              "در سایت خضرآباد از پنل‌های با راندمان بالا (حدود ۶۶۵ وات به بالا) و ناوگان بزرگ اینورترهای رشته‌ای ۱۶۵ کیلوواتی (حدود ۳۷۵ دستگاه در کل طرح) همراه با ایستگاه‌های ترانسفورماتور فشار متوسط و کلیدخانه‌های تجمیع استفاده می‌شود.",
            specs =
              listOf(
                MetricSpec("قدرت ماژول‌ها", "~۶۶۵ وات و بالاتر", "مونوکریستال بای‌فیشال / هاف‌سل"),
                MetricSpec("ظرفیت اینورترها", "۱۶۵ کیلووات / واحد", "حدود ۳۷۵ دستگاه در کل مگاپروژه"),
                MetricSpec("پست و انتقال", "پست فوق‌توزیع و خطوط اختصاصی", "تزریق مستقیم به رینگ صنعتی یزد"),
              ),
          ),
          TechnicalSubsystem(
            id = "khezrabad_green",
            tabTitle = "فولاد سبز و صرفه‌جویی سوخت",
            heading = "جایگزینی سوخت فسیلی و کاهش ردپای کربن محصولات چادرملو",
            summary =
              "بهره‌برداری کامل از ۱۰۰ مگاوات خضرآباد سالانه مانع انتشار حدود ۱۲۰ هزار تن گاز دی‌اکسیدکربن شده و در مصرف ده‌ها میلیون مترمکعب گاز طبیعی و میلیون‌ها لیتر آب صرفه‌جویی می‌کند تا چادرملو به پیشگام فولاد سبز کشور تبدیل شود.",
            specs =
              listOf(
                MetricSpec("صرفه‌جویی گاز طبیعی", "~۵۰ میلیون مترمکعب", "در سال پس از تکمیل ۱۰۰ MW"),
                MetricSpec("کاهش CO₂ سالانه", "حدود ۱۲۰٬۰۰۰ تن", "کاهش شدت کربن زنجیره فولاد"),
                MetricSpec("صرفه‌جویی آب صنعتی", "بیش از ۷۰٬۰۰۰ مترمکعب", "در مقایسه با نیروگاه حرارتی مرجع"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "تسطیح و استقرار سازه ۱۴۰ هکتاری", "پایه‌کوبی سازه‌های ثابت ردیفی در دشت آفتابی خضرآباد اشکذر"),
          ProcessStage("۲", "آرایه‌بندی و استرینگ پنل‌های ۶۶۵W", "اتصال سری رشته‌ها و تست عایقی (Megger) پیش از بهره‌برداری"),
          ProcessStage("۳", "ایستگاه‌های اینورتر ۱۶۵kW و اسکیدها", "تجمیع رشته‌ها در صدها اینورتر ۱۶۵ کیلوواتی و ترانسفورماتورهای پله"),
          ProcessStage("۴", "پست فوق‌توزیع و دیسپاچینگ", "ارسال انرژی پاک ۱۰۰ مگاواتی برای خطوط فولادسازی و شبکه سراسری"),
        ),
      operationalNotes =
        listOf(
          "مدیریت فیلد ۱۴۰ هکتاری نیازمند سیستم SCADA متمرکز جهت ردیابی استرینگ‌های معیوب، افت ولتاژ AC بین اسکیدها و دماهای داخلی ترانسفورماتورها است.",
          "پایش زاویه سایه‌اندازی ردیف‌ها و هماهنگی تیم‌های شستشوی مکانیزه در سایت بزرگ خضرآباد برای جلوگیری از افت فصلی بسیار حیاتی است.",
          "کنترل توان راکتیو (Reactive Power Control) و ضریب قدرت (PF) از سوی کلیدخانه اصلی در سایت ۱۰۰ مگاواتی مطابق با دستورالعمل دیسپاچینگ برق منطقه‌ای یزد انجام می‌شود.",
        ),
      route = AppSectionRoute.SOLAR_POWER_PLANT,
    )

  val allSolarPlants: List<SolarPlantProfile> =
    listOf(
      SolarPlantProfile(
        id = "solar_omid",
        shortCode = "SOLAR-01 • TRACKER",
        title = "نیروگاه خورشیدی اول (امید / شهید فخری‌زاده)",
        subtitle = "۱۰ مگاوات • ردیاب تک‌محوره DEGER + ۲۸٬۶۸۴ پنل + ۲۰۲ اینورتر KACO + سولارواش",
        capacityMw = 10,
        technologyBadge = "ترکردار DEGER",
        statusBadge = "بهمن ۱۳۹۹ • فعال",
        commissioningDate = "بهمن ۱۳۹۹",
        areaHectares = "۳۰ هکتار",
        locationSummary = "اردکان • کیلومتر ۲۵ جاده اردکان - نائین",
        imageRes = R.drawable.img_solar_power_plant,
        accentColor = SolarSunGold,
        mapPin = omidMapPin,
        quickSpecs =
          listOf(
            MetricSpec("ظرفیت", "۱۰ MW", "AC"),
            MetricSpec("تجهیز اصلی", "۲۰۲", "اینورتر KACO"),
            MetricSpec("رباتیک", "۵۰ ACCB", "سولارواش + ترکر"),
          ),
        detailContent = ChadormaluRepository.solarPowerPlantDetail,
      ),
      SolarPlantProfile(
        id = "solar_parto",
        shortCode = "SOLAR-02 • FIXED",
        title = "نیروگاه خورشیدی دوم (پرتو / امید ۲)",
        subtitle = "۱۰ مگاوات • پایه ثابت • ۱۴٬۹۳۰ پنل ۶۷۰W + ۸۰ اینورتر ۱۲۵kW + ۴۰ کمباینر",
        capacityMw = 10,
        technologyBadge = "پایه ثابت ۶۷۰W",
        statusBadge = "شهریور ۱۴۰۳ • فعال",
        commissioningDate = "شهریور ۱۴۰۳",
        areaHectares = "۱۵ هکتار",
        locationSummary = "اردکان • جوار مجتمع صنعتی چادرملو",
        imageRes = R.drawable.img_solar_parto,
        accentColor = IndustrialCyan,
        mapPin = partoMapPin,
        quickSpecs =
          listOf(
            MetricSpec("ظرفیت", "۱۰ MW", "AC"),
            MetricSpec("ماژول ۶۷۰W", "۱۴٬۹۳۰", "پنل"),
            MetricSpec("اینورتر ۱۲۵kW", "۸۰", "واحد"),
          ),
        detailContent = partoDetailContent,
      ),
      SolarPlantProfile(
        id = "solar_bahabad",
        shortCode = "SOLAR-03 • FIXED",
        title = "نیروگاه خورشیدی سوم (فروزان بهاباد)",
        subtitle = "۱۰ مگاوات • پایه ثابت کوهپایه‌ای • سرمایه‌گذاری ۲٬۲۰۰ میلیارد ریالی شرق یزد",
        capacityMw = 10,
        technologyBadge = "پایه ثابت بهاباد",
        statusBadge = "بهمن ۱۴۰۳ • فعال",
        commissioningDate = "بهمن ۱۴۰۳",
        areaHectares = "۱۵ هکتار",
        locationSummary = "استان یزد • شهرستان بهاباد",
        imageRes = R.drawable.img_solar_bahabad,
        accentColor = EmeraldEco,
        mapPin = bahabadMapPin,
        quickSpecs =
          listOf(
            MetricSpec("ظرفیت", "۱۰ MW", "AC"),
            MetricSpec("مساحت", "۱۵", "هکتار"),
            MetricSpec("بهره‌برداری", "بهمن ۱۴۰۳", "شبکه بهاباد"),
          ),
        detailContent = bahabadDetailContent,
      ),
      SolarPlantProfile(
        id = "solar_khezrabad",
        shortCode = "SOLAR-04 • 100 MW",
        title = "نیروگاه خورشیدی چهارم (خضرآباد اشکذر)",
        subtitle = "۱۰۰ مگاوات (فاز ۱: ۴۰ MW + فاز ۲: ۶۰ MW) • ۱۴۰ هکتار • ۳۷۵ اینورتر ۱۶۵kW",
        capacityMw = 100,
        technologyBadge = "طرح کلان ۱۰۰ MW",
        statusBadge = "۴۰ MW فعال + ۶۰ MW توسعه",
        commissioningDate = "فاز ۱ و ۲ (۱۴۰۳–۱۴۰۴)",
        areaHectares = "~۱۴۰ هکتار",
        locationSummary = "اشکذر یزد • دشت خضرآباد",
        imageRes = R.drawable.img_solar_khezrabad,
        accentColor = IronTerracotta,
        mapPin = khezrabadMapPin,
        quickSpecs =
          listOf(
            MetricSpec("ظرفیت کل", "۱۰۰ MW", "۴۰ + ۶۰"),
            MetricSpec("مساحت", "۱۴۰", "هکتار"),
            MetricSpec("سرمایه", "۵۰M €", "EPCF"),
          ),
        detailContent = khezrabadDetailContent,
      ),
    )

  fun findById(id: String): SolarPlantProfile =
    allSolarPlants.firstOrNull { it.id == id } ?: allSolarPlants.first()
}
