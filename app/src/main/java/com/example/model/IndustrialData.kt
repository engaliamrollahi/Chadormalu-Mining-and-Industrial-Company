package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppSectionRoute {
  HOME,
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
  val title: String,
  val subtitle: String,
  val badge: String,
  val location: String,
  @DrawableRes val imageRes: Int,
  val description: String,
  val highlights: List<MetricSpec>,
  val subsystems: List<TechnicalSubsystem>,
  val processStages: List<ProcessStage>,
)

object ChadormaluRepository {

  val miningComplexDetail =
    UnitDetailContent(
      title = "مجتمع معدنی چادرملو",
      subtitle = "بزرگ‌ترین مجتمع استخراج و فرآوری سنگ‌آهن در مرکز ایران",
      badge = "استخراج و فرآوری",
      location = "۱۸۰ کیلومتری شمال شرق یزد — شهرستان اردکان",
      imageRes = R.drawable.img_mining_complex,
      description =
        "مجتمع معدنی چادرملو قلب تپنده زنجیره تأمین سنگ‌آهن کشور است که با بهره‌گیری از روش استخراج روباز (پله‌ای) و شش خط پیشرفته تغلیظ و فرآوری، کانسنگ استخراج‌شده را به کنسانتره سنگ‌آهن با عیار بالا و سنگ‌آهن دانه‌بندی‌شده تبدیل می‌کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت کنسانتره", "۱۰.۵", "میلیون تن/سال"),
          MetricSpec("خطوط فرآوری", "۶", "خط تغلیظ"),
          MetricSpec("عیار محصول", "۶۷.۵٪", "آهن خالص"),
          MetricSpec("روش استخراج", "روباز", "پله‌ای مکانیزه"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "extraction",
            tabTitle = "استخراج معدن",
            heading = "عملیات حفاری، آتشباری و بارگیری روباز",
            summary =
              "استخراج توده معدنی با طراحی مهندسی پله‌ها، ناوگان دامپتراک‌های فوق‌سنگین معدنی و سیستم‌های مانیتورینگ دیسپاچینگ هوشمند ناوگان.",
            specs =
              listOf(
                MetricSpec("ارتفاع پله‌های استخراج", "۱۲.۵", "متر"),
                MetricSpec("ناوگان حمل کانسنگ", "۱۰۰ تا ۱۳۶", "تنی معدنی"),
                MetricSpec("پایش زمین‌شناسی", "مدل‌سازی سه‌بعدی", "عیارسنجی برخط"),
              ),
          ),
          TechnicalSubsystem(
            id = "crushing",
            tabTitle = "سنگ‌شکن و آسیاب",
            heading = "واحدهای خردایش اولیه، ثانویه و آسیاب‌کنی",
            summary =
              "خردایش سنگ‌های مگنتیت و هماتیت توسط سنگ‌شکن‌های ژیراتوری اولیه و انتقال با نوارنقاله‌های پرظرفیت به انبار انباشت و برداشت.",
            specs =
              listOf(
                MetricSpec("سنگ‌شکن اولیه", "ژیراتوری سنگین", "خردایش اولیه"),
                MetricSpec("آسیاب‌های اصلی", "SAG و گلوله‌ای", "مدار بسته"),
                MetricSpec("ظرفیت تغذیه کارخانه", "۱٬۶۰۰", "تن بر ساعت/خط"),
              ),
          ),
          TechnicalSubsystem(
            id = "concentrate",
            tabTitle = "تغلیظ و کنسانتره",
            heading = "جداکننده‌های مغناطیسی و فلوتاسیون",
            summary =
              "جداسازی کانی‌های باطله و کاهش ناخالصی فسفر و گوگرد برای تولید کنسانتره مرغوب مورد نیاز کارخانه‌های گندله‌سازی.",
            specs =
              listOf(
                MetricSpec("جداکننده مغناطیسی", "LIMS & WHIMS", "شدت پایین و بالا"),
                MetricSpec("بازیافت آب صنعتی", "سیستم تیکنر", "کاهش مصرف آب"),
                MetricSpec("رطوبت کیک فیلتر", "< ۹٪", "فیلتراسیون خلاء"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "حفاری و آتشباری مهندسی", "آماده‌سازی جبهه‌های کار معدن در پله‌های ۱۲.۵ متری"),
          ProcessStage("۲", "بارگیری و انتقال به سنگ‌شکن", "حمل کانسنگ با دامپتراک به سنگ‌شکن ژیراتوری"),
          ProcessStage("۳", "خردایش و آسیاب نیمه‌خودشکن", "کاهش ابعاد ذرات در آسیاب‌های SAG و بال‌میل"),
          ProcessStage("۴", "جداسازی مغناطیسی و تغلیظ", "تولید کنسانتره سنگ‌آهن و ارسال به واحد گندله‌سازی"),
        ),
    )

  val solarPowerPlantDetail =
    UnitDetailContent(
      title = "نیروگاه خورشیدی چادرملو",
      subtitle = "تولید انرژی پاک و تجدیدپذیر در پهنه آفتابی کویر یزد",
      badge = "انرژی پاک • فتوولتائیک",
      location = "سایت صنعتی اردکان — استان یزد",
      imageRes = R.drawable.img_solar_power_plant,
      description =
        "نیروگاه خورشیدی چادرملو با بهره‌گیری از پتانسیل بالای تابش خورشید در استان یزد و استفاده از پنل‌های فتوولتائیک راندمان بالا، بخشی از برق مورد نیاز مجتمع صنعتی را از منبع پاک و پایدار تأمین کرده و نقشی کلیدی در کاهش آلایندگی زیست‌محیطی دارد.",
      highlights =
        listOf(
          MetricSpec("ظرفیت طرح", "۱۰۰+", "مگاوات توسعه"),
          MetricSpec("ساعات آفتابی", "۳٬۲۰۰", "ساعت در سال"),
          MetricSpec("تکنولوژی پنل", "مونوکریستال", "دوجهته PERC"),
          MetricSpec("کاهش CO₂", "۱۲۰٬۰۰۰", "تن در سال"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "pv_arrays",
            tabTitle = "آرایه‌های خورشیدی",
            heading = "ماژول‌های فتوولتائیک و سازه‌های ردیاب",
            summary =
              "چیدمان استرینگ‌های خورشیدی با زاویه بهینه و سازه‌های ردیاب تک‌محوره جهت جذب حداکثری تابش مستقیم و بازتابی در ساعات اوج مصرف صنعتی.",
            specs =
              listOf(
                MetricSpec("نوع سلول", "Mono-PERC", "راندمان بالا"),
                MetricSpec("سازه‌های نگهدارنده", "تک‌محوره", "ردیاب خورشید"),
                MetricSpec("مقاومت حرارتی", "بهینه‌شده کویر", "دمای بالا"),
              ),
          ),
          TechnicalSubsystem(
            id = "inverters",
            tabTitle = "اینورتر و پست برق",
            heading = "تبدیل جریان مستقیم و تزریق به شبکه مجتمع",
            summary =
              "ایستگاه‌های اینورتر مرکزی و استرینگ به همراه ترانسفورماتورهای افزاینده جهت همگام‌سازی و تزریق پایدار توان به شبکه داخلی مجتمع صنعتی.",
            specs =
              listOf(
                MetricSpec("راندمان اینورتر", "۹۸.۷٪", "راندمان اروپایی"),
                MetricSpec("ولتاژ خروجی پست", "۳۳ / ۱۳۲", "کیلوولت"),
                MetricSpec("سیستم اسکادا", "پایش برخط", "کنترل مرکزی"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "جذب تابش خورشیدی", "تولید جریان مستقیم (DC) در آرایه‌های فتوولتائیک"),
          ProcessStage("۲", "تبدیل در اینورترها", "تبدیل DC به جریان متناوب سینوسی هم‌فاز شبکه"),
          ProcessStage("۳", "افزایش ولتاژ در پست", "انتقال توان پاک به شینه‌های مصرف مجتمع صنعتی"),
        ),
    )

  val combinedCycleDetail =
    UnitDetailContent(
      title = "نیروگاه سیکل ترکیبی چادرملو",
      subtitle = "طراحی و اجرا با مشارکت گروه مپنا — تأمین پایدار برق مجتمع",
      badge = "مشارکت گروه مپنا • ۵۰۰ مگاوات",
      location = "مجتمع صنعتی چادرملو — اردکان یزد",
      imageRes = R.drawable.img_combined_cycle_plant,
      description =
        "نیروگاه سیکل ترکیبی ۵۰۰ مگاواتی چادرملو با مهندسی، ساخت تجهیزات اصلی و اجرای گروه مپنا (MAPNA Group)، شامل دو واحد توربین گاز، دو بویلر بازیاب حرارت (HRSG) و یک واحد توربین بخار است. استفاده از سیستم خنک‌کن خشک (برج هلر) مصرف آب این نیروگاه در اقلیم کویری یزد را به حداقل می‌رساند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت نامی بلوک", "۵۰۰", "مگاوات"),
          MetricSpec("آرایش واحدها", "۲+۲+۱", "گاز + HRSG + بخار"),
          MetricSpec("راندمان سیکل", "۵۲٪+", "پربازده"),
          MetricSpec("سیستم خنک‌کن", "خشک هلر", "صرفه‌جویی آب"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "gas_turbines",
            tabTitle = "توربین‌های گاز",
            heading = "دو واحد توربین گاز MAP2B ساخت گروه مپنا",
            summary =
              "توربین‌های گاز کلاس E با قابلیت اطمینان بالا جهت کارکرد مداوم در بار پایه و تأمین برق پایدار کوره‌های قوس الکتریکی فولادسازی.",
            specs =
              listOf(
                MetricSpec("تعداد واحد گازی", "۲ واحد", "هرکدام ~۱۶۲ MW"),
                MetricSpec("سازنده توربین", "گروه مپنا", "توربین‌سازی پرتو"),
                MetricSpec("سوخت اصلی / پشتیبان", "گاز طبیعی", "دوگانه‌سوز"),
              ),
          ),
          TechnicalSubsystem(
            id = "hrsg",
            tabTitle = "بویلر بازیاب (HRSG)",
            heading = "بازیابی انرژی حرارتی گازهای خروجی اگزوز",
            summary =
              "دو بویلر بازیافت حرارت دوفشاره بدون احتراق کمکی که دمای گازهای خروجی توربین گاز را به بخار فوق‌گرم با فشار بالا تبدیل می‌کنند.",
            specs =
              listOf(
                MetricSpec("نوع بویلر", "دوفشاره", "گردش طبیعی"),
                MetricSpec("دمای گاز ورودی", "~۵۴۰", "درجه سانتی‌گراد"),
                MetricSpec("افزایش راندمان", "+۱۸٪", "بدون مصرف سوخت اضافه"),
              ),
          ),
          TechnicalSubsystem(
            id = "steam_cooling",
            tabTitle = "بخش بخار و برج هلر",
            heading = "توربین بخار و کندانسور خنک‌شونده با هوا",
            summary =
              "توربین بخار ۱۶۰ مگاواتی گروه مپنا متصل به برج خنک‌کن خشک (ACC / Heller) که مصرف آب نیروگاه را در منطقه کویری تا ۹۰٪ کاهش می‌دهد.",
            specs =
              listOf(
                MetricSpec("توان واحد بخار", "~۱۷۶", "مگاوات"),
                MetricSpec("برج خنک‌کن", "خشک هلر", "کم‌مصرف آب"),
                MetricSpec("پست انتقال", "۴۰۰ کیلوولت", "GIS / AIS"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "چرخه برایتون (گازی)", "احتراق گاز و چرخش ۲ توربین گاز مپنا و ژنراتورها"),
          ProcessStage("۲", "بازیابی حرارت در HRSG", "تولید بخار پرفشار از گرمای اگزوز توربین‌های گاز"),
          ProcessStage("۳", "چرخه رانکین (بخار)", "تولید برق اضافه در توربین بخار بدون مصرف سوخت جدید"),
          ProcessStage("۴", "خنک‌کاری خشک هلر", "تقطیر بخار در برج خشک و بازگشت آب به چرخه بسته"),
        ),
    )

  val steelmakingDetail =
    UnitDetailContent(
      title = "کارخانه فولادسازی چادرملو",
      subtitle = "تولید شمش فولادی با فناوری کوره قوس الکتریکی و ریخته‌گری مداوم",
      badge = "ذوب و ریخته‌گری",
      location = "مجتمع صنعتی چادرملو — اردکان یزد",
      imageRes = R.drawable.img_steel_plant,
      description =
        "کارخانه فولادسازی مجتمع صنعتی چادرملو حلقه نهایی تبدیل آهن اسفنجی به شمش‌های فولادی آلیاژی و کربنی با کیفیت صادراتی است. این واحد با بهره‌گیری از کوره قوس الکتریکی پرقدرت، کوره پاتیلی و ماشین ریخته‌گری مداوم ۵ شاخه فعالیت می‌کند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت تولید شمش", "۱.۳", "میلیون تن/سال"),
          MetricSpec("کوره ذوب", "قوس الکتریکی", "EAF پرقدرت"),
          MetricSpec("ماشین ریخته‌گری", "۵ شاخه", "مداوم (CCM)"),
          MetricSpec("محصول نهایی", "بیلت و بلوم", "استاندارد صادراتی"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "eaf",
            tabTitle = "کوره قوس (EAF)",
            heading = "شارژ مداوم آهن اسفنجی و ذوب پرسرعت",
            summary =
              "کوره قوس الکتریکی با سیستم تغذیه مداوم آهن اسفنجی گرم و سرد، لنس اکسیژن و پنل‌های خنک‌شونده با آب در چرخه بسته.",
            specs =
              listOf(
                MetricSpec("ظرفیت پاتیل ذوب", "۱۶۵", "تن مذاب"),
                MetricSpec("زمان هر ذوب", "۴۵ تا ۵۵", "دقیقه"),
                MetricSpec("خوراک اصلی", "آهن اسفنجی", "و قراضه انتخابی"),
              ),
          ),
          TechnicalSubsystem(
            id = "lf_ccm",
            tabTitle = "پالایش و ریخته‌گری",
            heading = "کوره پاتیلی (LF) و ریخته‌گری مداوم",
            summary =
              "تنظیم دقیق ترکیب شیمیایی و دمای فولاد مذاب در کوره پاتیلی و انجماد یکنواخت شمش در قالب‌های مسی ماشین ریخته‌گری.",
            specs =
              listOf(
                MetricSpec("مقاطع تولیدی", "۱۳۰ تا ۲۰۰", "میلی‌متر مربعی"),
                MetricSpec("تعداد شاخه (Strand)", "۵", "شاخه هم‌زمان"),
                MetricSpec("سیستم غبارگیر", "بگ‌فیلتر", "دوستانه با محیط زیست"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "شارژ آهن اسفنجی", "تغذیه پیوسته آهن اسفنجی از واحد احیا مستقیم به EAF"),
          ProcessStage("۲", "ذوب در کوره قوس الکتریکی", "ایجاد قوس الکتریکی و ذوب کامل در دمای ۱۶۰۰ درجه"),
          ProcessStage("۳", "متالورژی ثانویه در LF", "افزودن فروآلیاژها، همگن‌سازی و گوگردزدایی دقیق"),
          ProcessStage("۴", "ریخته‌گری مداوم شمش", "شکل‌دهی و برش اتوماتیک بیلت‌های فولادی"),
        ),
    )

  val pelletizingDriDetail =
    UnitDetailContent(
      title = "گندله‌سازی و احیا مستقیم",
      subtitle = "تبدیل کنسانتره سنگ‌آهن به گندله و آهن اسفنجی",
      badge = "زنجیره میانی فولاد",
      location = "سایت صنعتی اردکان — یزد",
      imageRes = R.drawable.img_mining_complex,
      description =
        "واحدهای گندله‌سازی و احیا مستقیم (DRI) پل ارتباطی میان مجتمع معدنی و کارخانه فولادسازی چادرملو هستند که کنسانتره سنگ‌آهن را به گندله پخته و سپس به آهن اسفنجی با درجه متالیزاسیون بالا تبدیل می‌کنند.",
      highlights =
        listOf(
          MetricSpec("ظرفیت گندله‌سازی", "۳.۴", "میلیون تن/سال"),
          MetricSpec("ظرفیت آهن اسفنجی", "۱.۵۵", "میلیون تن/سال"),
          MetricSpec("فناوری احیا", "میدرکس / پرود", "گازمحور"),
          MetricSpec("درجه فلزشدگی", "۹۳٪+", "کیفیت ممتاز"),
        ),
      subsystems =
        listOf(
          TechnicalSubsystem(
            id = "pellet",
            tabTitle = "کارخانه گندله‌سازی",
            heading = "تولید گندله خام و پخت در کوره دوار",
            summary =
              "مخلوط‌سازی کنسانتره با بنتونیت، گوله‌سازی در دیسک‌های گندله‌ساز و پخت در کوره با بازیابی حرارت جهت استحکام مکانیکی بالا.",
            specs =
              listOf(
                MetricSpec("قطر گندله", "۹ تا ۱۶", "میلی‌متر"),
                MetricSpec("استحکام فشاری", "> ۲۵۰", "کیلوگرم بر گندله"),
                MetricSpec("بازیابی گرما", "مدار بسته", "کاهش مصرف گاز"),
              ),
          ),
          TechnicalSubsystem(
            id = "dri",
            tabTitle = "احیا مستقیم (DRI)",
            heading = "تولید آهن اسفنجی با خلوص بالا",
            summary =
              "اکسیژن‌زدایی از گندله اکسیدی در رآکتور احیا توسط گاز احیاکننده (هیدروژن و مونوکسید کربن) و ارسال مستقیم به فولادسازی.",
            specs =
              listOf(
                MetricSpec("عیار آهن کل", "۹۰٪+", "آهن اسفنجی"),
                MetricSpec("تغذیه", "گرم و سرد", "متصل به فولادسازی"),
                MetricSpec("خلوص", "کم‌گوگرد و کم‌فسفر", "مناسب فولاد آلیاژی"),
              ),
          ),
        ),
      processStages =
        listOf(
          ProcessStage("۱", "دریافت کنسانتره سنگ‌آهن", "انتقال کنسانتره از مجتمع معدنی به سایت اردکان"),
          ProcessStage("۲", "گندله‌سازی و پخت", "تشکیل گندله‌های کروی و سخت‌سازی حرارتی"),
          ProcessStage("۳", "احیا در رآکتور میدرکس", "تولید آهن اسفنجی و تغذیه کارخانه فولادسازی"),
        ),
    )
}
