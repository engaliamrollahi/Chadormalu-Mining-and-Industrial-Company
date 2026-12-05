package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppSectionRoute {
  HOME,
  LIBRARY,
  AI_ASSISTANT,
  PROFILE,
  SETTINGS,
  ABOUT,
  GUIDE,
  INDUSTRIAL_COMPLEX,
  MINING_COMPLEX,
  POWER_PLANT_HUB,
  SOLAR_POWER_PLANT,
  COMBINED_CYCLE_POWER_PLANT,
  STEELMAKING,
  PELLETIZING_DRI,
}

data class MetricSpec(
  val label: String,
  val value: String,
  val unit: String = "",
)

data class ProcessStage(
  val stepNumber: String,
  val title: String,
  val description: String,
)

data class TechnicalSubsystem(
  val id: String,
  val tabTitle: String,
  val heading: String,
  val summary: String,
  val specs: List<MetricSpec>,
)

data class UnitDetailContent(
  val id: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val location: String,
  @DrawableRes val imageRes: Int,
  val description: String,
  val highlights: List<MetricSpec>,
  val subsystems: List<TechnicalSubsystem>,
  val processStages: List<ProcessStage>,
  val route: AppSectionRoute,
)

object ChadormaluRepository {

  val miningComplexDetail =
    UnitDetailContent(
      id = "mining",
      title = "مجتمع معدنی چادرملو",
      subtitle = "تأمین‌کننده اصلی کنسانتره سنگ‌آهن و سنگ‌آهن دانه‌بندی در کشور",
      badge = "تأسیس شرکت: ۱۳۷۱ • نماد: کچاد",
      location = "۱۸۰ کیلومتری شمال شرقی یزد — حاشیه کویر ساغند (اردکان)",
      imageRes = R.drawable.img_mining_complex,
      description =
        "کانسار سنگ‌آهن چادرملو در سال ۱۳۱۹ توسط مهندس سبحانی کشف شد و شرکت معدنی و صنعتی چادرملو در خرداد ۱۳۷۱ به ثبت رسید. بهره‌برداری رسمی از این معدن در سال ۱۳۷۶ آغاز شد. این مجتمع با ذخیره استخراج‌شدنی حدود ۳۲۰ میلیون تن، سالانه بیش از ۱۰ میلیون تن کنسانتره سنگ‌آهن، حدود ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی‌شده و محصول جانبی آپاتیت (فسفات) تولید می‌کند.",
      highlights =
        listOf(
          MetricSpec("ذخیره استخراج‌شدنی", "۳۲۰", "میلیون تن"),
          MetricSpec("کنسانتره سنگ‌آهن", "۱۰+", "میلیون تن/سال"),
          MetricSpec("سنگ‌آهن دانه‌بندی", "۱.۲", "میلیون تن/سال"),
          MetricSpec("آغاز بهره‌برداری", "۱۳۷۶", "خورشیدی"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "extraction",
            tabTitle = "استخراج معدن",
            heading = "عملیات استخراج روباز و زمین‌شناسی معدن",
            summary =
              "استخراج کانسنگ آهن مگنتیت و هماتیت در قلب کویر مرکزی ایران به روش روباز پله‌ای و ارسال کانسنگ به واحدهای خردایش و تغلیظ.",
            specs =
              listOf(
                MetricSpec("ذخیره کل استخراجی", "حدود ۳۲۰ میلیون تن", "سنگ‌آهن"),
                MetricSpec("سال کشف معدن", "۱۳۱۹ خورشیدی", "مهندس سبحانی"),
                MetricSpec("موقعیت جغرافیایی", "۱۸۰ کیلومتری یزد", "حاشیه کویر ساغند"),
              ),
          ),
          TechnicalSubsystem(
            id = "concentrate",
            tabTitle = "فرآوری و کنسانتره",
            heading = "خطوط تولید کنسانتره سنگ‌آهن و آپاتیت",
            summary =
              "تبدیل کانسنگ استخراج‌شده به کنسانتره سنگ‌آهن پرعیار برای تغذیه کارخانه‌های گندله‌سازی و تولید سنگ‌آهن دانه‌بندی مناسب کوره‌های بلند.",
            specs =
              listOf(
                MetricSpec("ظرفیت کنسانتره", "بیش از ۱۰ میلیون تن", "در سال (تا ۱۰.۵ میلیون تن)"),
                MetricSpec("سنگ‌آهن دانه‌بندی", "حدود ۱.۲ میلیون تن", "در سال"),
                MetricSpec("محصول جانبی", "آپاتیت (فسفات)", "بازیابی کانی همراه"),
              ),
          ),
          TechnicalSubsystem(
            id = "corporate",
            tabTitle = "اطلاعات شرکتی",
            heading = "ساختار سهامداری و بورس اوراق بهادار",
            summary =
              "شرکت معدنی و صنعتی چادرملو (سهامی عام) با سرمایه‌گذاری اولیه بانک سپه و شرکت ملی فولاد ایران تأسیس شد و اکنون در بورس تهران پذیرفته شده است.",
            specs =
              listOf(
                MetricSpec("تاریخ ثبت شرکت", "خرداد ۱۳۷۱", "انتقال به تهران: ۱۳۷۷"),
                MetricSpec("نماد معاملاتی بورس", "کچاد", "بورس تهران"),
                MetricSpec("سهامداران عمده", "امید، ایمیدرو و ومعادن", "و سایر سهامداران"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "اکتشاف و استخراج روباز", "برداشت کانسنگ سنگ‌آهن از توده معدنی چادرملو در ۱۸۰ کیلومتری یزد"),
          ProcessStage("۲", "خردایش و دانه‌بندی", "تولید سنگ‌آهن دانه‌بندی‌شده (۱.۲ میلیون تن) و تغذیه خطوط آسیاب"),
          ProcessStage("۳", "تغلیظ و جداسازی", "تولید بیش از ۱۰ میلیون تن کنسانتره سنگ‌آهن و بازیابی آپاتیت"),
          ProcessStage("۴", "ارسال به مجتمع صنعتی اردکان", "تأمین خوراک کارخانه گندله‌سازی چادرملو در کیلومتر ۲۵ جاده اردکان - نائین"),
        ),
      route = AppSectionRoute.MINING_COMPLEX,
    )

  val solarPowerPlantDetail =
    UnitDetailContent(
      id = "solar",
      title = "نیروگاه خورشیدی چادرملو",
      subtitle = "توسعه انرژی‌های تجدیدپذیر و تولید فولاد سبز در استان یزد",
      badge = "انرژی پاک • فتوولتائیک",
      location = "استان یزد — اردکان، خضرآباد و بهاباد",
      imageRes = R.drawable.img_solar_power_plant,
      description =
        "شرکت معدنی و صنعتی چادرملو در راستای مسئولیت‌های اجتماعی، حفظ محیط زیست و حرکت به سمت «فولاد سبز» و پایداری شبکه برق، سرمایه‌گذاری گسترده‌ای در احداث نیروگاه‌های خورشیدی (از جمله نیروگاه‌های خورشیدی ۱۰ مگاواتی در منطقه اردکان و طرح‌های توسعه‌ای در خضرآباد یزد و بهاباد) انجام داده است.",
      highlights =
        listOf(
          MetricSpec("واحدهای بهره‌برداری", "۱۰", "مگاواتی اردکان"),
          MetricSpec("نوع فناوری", "فتوولتائیک", "انرژی خورشیدی"),
          MetricSpec("مناطق توسعه", "اردکان و یزد", "خضرآباد و بهاباد"),
          MetricSpec("هدف راهبردی", "فولاد سبز", "کاهش آلایندگی"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "pv_arrays",
            tabTitle = "مزارع خورشیدی",
            heading = "تولید برق پاک در پهنه‌های آفتابی استان یزد",
            summary =
              "استفاده از اقلیم کویری و تابش بالای خورشید در شهرستان اردکان و سایر نقاط استان یزد جهت تولید برق پاک و کاهش فشار بر شبکه سراسری.",
            specs =
              listOf(
                MetricSpec("ظرفیت واحد شاخص", "۱۰ مگاوات", "سایت اردکان"),
                MetricSpec("طرح‌های استانی", "خضرآباد و بهاباد", "توسعه نیروگاهی"),
                MetricSpec("اتصال به شبکه", "شبکه سراسری", "و پشتیبانی مجتمع"),
              ),
          ),
          TechnicalSubsystem(
            id = "green_steel",
            tabTitle = "فولاد سبز و محیط زیست",
            heading = "همسویی با استانداردهای زیست‌محیطی",
            summary =
              "تأمین بخشی از انرژی مورد نیاز زنجیره صنعتی از منابع تجدیدپذیر جهت کاهش ردپای کربن و صرفه‌جویی در مصرف سوخت‌های فسیلی.",
            specs =
              listOf(
                MetricSpec("منبع انرژی", "تابش خورشید", "تجدیدپذیر و پایدار"),
                MetricSpec("مصرف آب فرآیندی", "حداقل ممکن", "سازگار با اقلیم کویری"),
                MetricSpec("نقش در مجتمع", "پشتیبانی اوج بار", "ساعات گرم روز"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "تبدیل تابش به جریان مستقیم", "جذب نور خورشید در پنل‌های فتوولتائیک مزارع خورشیدی اردکان و یزد"),
          ProcessStage("۲", "تبدیل در اینورترهای صنعتی", "تبدیل برق DC به جریان متناوب (AC) هم‌فاز با شبکه"),
          ProcessStage("۳", "تزریق به شبکه برق", "کمک به تأمین برق پاک مجتمع صنعتی و پایداری شبکه منطقه‌ای"),
        ),
      route = AppSectionRoute.SOLAR_POWER_PLANT,
    )

  val combinedCycleDetail =
    UnitDetailContent(
      id = "combined_cycle",
      title = "نیروگاه سیکل ترکیبی چادرملو (سرو)",
      subtitle = "تأمین پایدار برق مجتمع با ظرفیت نامی ۴۹۲ مگاوات در شرایط ایزو",
      badge = "سیکل ترکیبی • ۴۹۲ مگاوات",
      location = "استان یزد، کیلومتر ۲۵ جاده اردکان - نائین (مساحت ۱۰۰ هکتار)",
      imageRes = R.drawable.img_combined_cycle_plant,
      description =
        "نیروگاه سیکل ترکیبی چادرملو (معروف به نیروگاه سرو چادرملو) در مجاورت مجتمع گندله‌سازی اردکان احداث شده است تا برق پایدار واحدهای صنعتی و معدنی شرکت را تأمین کند. این نیروگاه شامل ۲ واحد گازی ۱۶۶ مگاواتی، ۲ بویلر بازیاب حرارتی (HRSG) و ۱ واحد بخار ۱۶۰ مگاواتی با سیستم خنک‌کننده هوایی (ACC) است.",
      highlights =
        listOf(
          MetricSpec("ظرفیت نامی کل", "۴۹۲", "مگاوات (ISO)"),
          MetricSpec("واحدهای گازی", "۲ × ۱۶۶", "مگاوات"),
          MetricSpec("واحد بخار", "۱ × ۱۶۰", "مگاوات"),
          MetricSpec("سیستم خنک‌کن", "ACC هوایی", "کم‌مصرف آب"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "gas_turbines",
            tabTitle = "واحدهای گازی",
            heading = "دو واحد توربین ژنراتور گازی ۱۶۶ مگاواتی",
            summary =
              "نخستین واحد گازی این نیروگاه در تیرماه ۱۳۹۳ و دومین واحد در شهریور ۱۳۹۳ سنکرون و در آذر ۱۳۹۳ به بهره‌برداری رسید.",
            specs =
              listOf(
                MetricSpec("ظرفیت هر واحد گازی", "۱۶۶ مگاوات", "مجموعاً ۳۳۲ مگاوات"),
                MetricSpec("سوخت اصلی", "گاز طبیعی", "سوخت پاک صنعتی"),
                MetricSpec("سوخت پشتیبان", "نفت‌گاز (گازوئیل)", "پایداری تولید"),
              ),
          ),
          TechnicalSubsystem(
            id = "steam_hrsg",
            tabTitle = "بخش بخار و HRSG",
            heading = "دو بویلر بازیاب حرارت و توربین بخار ۱۶۰ مگاواتی",
            summary =
              "دو دستگاه بویلر بازیاب حرارتی (HRSG) مجهز به مشعل اضافی و یک واحد توربین بخار ۱۶۰ مگاواتی که در اردیبهشت ۱۳۹۵ سنکرون و در بهمن ۱۳۹۶ افتتاح شد.",
            specs =
              listOf(
                MetricSpec("ظرفیت توربین بخار", "۱۶۰ مگاوات", "تبدیل به سیکل ترکیبی"),
                MetricSpec("بویلر بازیاب (HRSG)", "۲ دستگاه", "مجهز به مشعل اضافی"),
                MetricSpec("سیستم خنک‌کننده", "ACC (هوا خنک)", "متناسب با اقلیم کویری"),
              ),
          ),
          TechnicalSubsystem(
            id = "timeline_expansion",
            tabTitle = "تاریخچه و توسعه",
            heading = "روزشمار پروژه و طرح توسعه ۵۴۶ مگاواتی اردکان",
            summary =
              "قرارداد احداث نیروگاه در آذر ۱۳۹۱ منعقد شد و پس از تکمیل موفقیت‌آمیز بلوک ۴۹۲ مگاواتی، طرح توسعه نیروگاه سیکل ترکیبی ۵۴۶ مگاواتی اردکان نیز پیگیری شده است.",
            specs =
              listOf(
                MetricSpec("آغاز پروژه", "آذر ۱۳۹۱", "عقد قرارداد احداث"),
                MetricSpec("افتتاح واحد بخار", "بهمن ۱۳۹۶", "تکمیل چرخه ترکیبی"),
                MetricSpec("طرح توسعه‌ای", "نیروگاه ۵۴۶ مگاواتی", "توسعه زیرساخت برق"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "بهره‌برداری واحدهای گازی (۱۳۹۳)", "تولید ۳۳۲ مگاوات برق توسط دو توربین گاز ۱۶۶ مگاواتی"),
          ProcessStage("۲", "بازیابی حرارت در بویلرهای HRSG", "تولید بخار پرفشار از گرمای اگزوز توربین‌های گاز با مشعل کمکی"),
          ProcessStage("۳", "بهره‌برداری بخش بخار (۱۳۹۵–۱۳۹۶)", "تولید ۱۶۰ مگاوات برق در توربین بخار و رسیدن به ظرفیت ۴۹۲ مگاوات"),
          ProcessStage("۴", "خنک‌کاری در سیستم ACC", "تقطیر بخار با کندانسور هوایی بدون نیاز به مصرف آب بالا در اردکان"),
        ),
      route = AppSectionRoute.COMBINED_CYCLE_POWER_PLANT,
    )

  val steelmakingDetail =
    UnitDetailContent(
      id = "steelmaking",
      title = "کارخانه فولادسازی چادرملو",
      subtitle = "تولید شمش فولادی (بیلت و بلوم) در مجتمع صنعتی اردکان",
      badge = "ظرفیت: ۱ میلیون تن شمش/سال",
      location = "کیلومتر ۲۵ جاده اردکان - نائین — مجتمع صنعتی چادرملو",
      imageRes = R.drawable.img_steel_plant,
      description =
        "کارخانه فولادسازی مجتمع صنعتی چادرملو حلقه نهایی تکمیل زنجیره ارزش سنگ‌آهن تا فولاد است که در کیلومتر ۲۵ جاده اردکان - نائین احداث شده و با دریافت آهن اسفنجی از واحد احیای مستقیم، سالانه حدود ۱ میلیون تن شمش فولادی تولید می‌کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت تولید شمش", "۱", "میلیون تن در سال"),
          MetricSpec("محصول اصلی", "بیلت و بلوم", "شمش فولادی"),
          MetricSpec("ماده اولیه", "آهن اسفنجی", "مگامدول اردکان"),
          MetricSpec("تأمین برق", "نیروگاه اختصاصی", "سیکل ترکیبی چادرملو"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "melting",
            tabTitle = "ذوب و پالایش",
            heading = "واحد ذوب قوس الکتریکی و متالورژی ثانویه",
            summary =
              "تبدیل آهن اسفنجی تولیدشده در مگامدول اردکان به فولاد مذاب با ترکیب شیمیایی کنترل‌شده و حذف ناخالصی‌ها.",
            specs =
              listOf(
                MetricSpec("ظرفیت اسمی سالانه", "۱ میلیون تن", "شمش فولادی"),
                MetricSpec("موقعیت استقرار", "مجتمع صنعتی اردکان", "کیلومتر ۲۵ اردکان - نائین"),
                MetricSpec("خوراک اصلی کوره", "آهن اسفنجی", "سایت اردکان"),
              ),
          ),
          TechnicalSubsystem(
            id = "casting",
            tabTitle = "ریخته‌گری و محصول",
            heading = "ریخته‌گری مداوم شمش‌های فولادی",
            summary =
              "انجماد و برش شمش‌های فولادی (بیلت و بلوم) جهت عرضه به صنایع نورد داخلی و بازارهای صادراتی.",
            specs =
              listOf(
                MetricSpec("انواع شمش", "بیلت و بلوم", "کربنی و ساختمانی"),
                MetricSpec("پشتیبانی انرژی", "۴۹۲ مگاوات", "نیروگاه سیکل ترکیبی سرو"),
                MetricSpec("زنجیره تأمین", "معدن تا فولاد", "یکپارچه درون‌سازمانی"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "تأمین آهن اسفنجی", "دریافت محصول مگامدول احیای مستقیم در مجتمع صنعتی اردکان"),
          ProcessStage("۲", "ذوب و پالایش فولاد", "ذوب آهن اسفنجی در کوره ذوب و تنظیم عیار آلیاژی"),
          ProcessStage("۳", "ریخته‌گری مداوم", "تولید ۱ میلیون تن شمش فولادی در سال در قالب بیلت و بلوم"),
        ),
      route = AppSectionRoute.STEELMAKING,
    )

  val pelletizingDriDetail =
    UnitDetailContent(
      id = "pelletizing",
      title = "گندله‌سازی و احیا مستقیم",
      subtitle = "تولید ۳.۴ میلیون تن گندله و ۱.۵۵ میلیون تن آهن اسفنجی در سال",
      badge = "مجتمع صنعتی اردکان",
      location = "کیلومتر ۲۵ جاده اردکان - نائین (مساحت ۷۸۰ هکتار)",
      imageRes = R.drawable.img_mining_complex,
      description =
        "مجتمع صنعتی چادرملو در کیلومتر ۲۵ جاده اردکان - نائین و در زمینی به مساحت ۷۸۰ هکتار احداث شده است. کارخانه گندله‌سازی اردکان با ظرفیت حدود ۳.۴ میلیون تن در سال کنسانتره معدن را به گندله تبدیل می‌کند و واحد احیای مستقیم (مگامدول) با ظرفیت ۱.۵۵ میلیون تن در سال آهن اسفنجی مورد نیاز فولادسازی را تولید می‌نماید.",
      highlights =
        listOf(
          MetricSpec("ظرفیت گندله‌سازی", "۳.۴", "میلیون تن/سال"),
          MetricSpec("ظرفیت آهن اسفنجی", "۱.۵۵", "میلیون تن/سال"),
          MetricSpec("مساحت سایت اردکان", "۷۸۰", "هکتار"),
          MetricSpec("واحد احیا", "مگامدول", "تولید آهن اسفنجی"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "pellet",
            tabTitle = "کارخانه گندله‌سازی",
            heading = "تبدیل کنسانتره سنگ‌آهن به گندله پخته",
            summary =
              "فرآوری کنسانتره ارسالی از مجتمع معدنی چادرملو به گندله سنگ‌آهن با استحکام و تخلخل مناسب جهت شارژ در واحدهای احیای مستقیم.",
            specs =
              listOf(
                MetricSpec("ظرفیت تولید سالانه", "حدود ۳.۴ میلیون تن", "گندله سنگ‌آهن"),
                MetricSpec("ماده اولیه", "کنسانتره چادرملو", "انتقال از معدن"),
                MetricSpec("موقعیت", "جاده اردکان - نائین", "کیلومتر ۲۵"),
              ),
          ),
          TechnicalSubsystem(
            id = "dri",
            tabTitle = "احیا مستقیم (مگامدول)",
            heading = "کارخانه تولید آهن اسفنجی اردکان",
            summary =
              "واحد مگامدول احیای مستقیم جهت اکسیژن‌زدایی از گندله سنگ‌آهن و تولید آهن اسفنجی برای تغذیه کارخانه فولادسازی چادرملو.",
            specs =
              listOf(
                MetricSpec("ظرفیت آهن اسفنجی", "۱.۵۵ میلیون تن", "در سال"),
                MetricSpec("تأمین برق پایدار", "نیروگاه چادرملو", "واقع در جوار مجتمع"),
                MetricSpec("کاربرد محصول", "خوراک فولادسازی", "تولید شمش فولادی"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "دریافت کنسانتره سنگ‌آهن", "تأمین خوراک از خطوط کنسانتره معدن چادرملو"),
          ProcessStage("۲", "تولید گندله در اردکان", "تولید سالانه ۳.۴ میلیون تن گندله سنگ‌آهن"),
          ProcessStage("۳", "احیا در مگامدول", "تولید ۱.۵۵ میلیون تن آهن اسفنجی برای واحد فولادسازی"),
        ),
      route = AppSectionRoute.PELLETIZING_DRI,
    )

  val allUnits: List<UnitDetailContent> =
    listOf(
      miningComplexDetail,
      solarPowerPlantDetail,
      combinedCycleDetail,
      steelmakingDetail,
      pelletizingDriDetail,
    )

  fun findUnitById(id: String): UnitDetailContent? = allUnits.firstOrNull { it.id == id }
}
