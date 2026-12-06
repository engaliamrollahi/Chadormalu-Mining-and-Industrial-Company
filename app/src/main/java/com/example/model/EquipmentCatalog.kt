package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class EquipmentCategory(val label: String) {
  ALL("همه تجهیزات"),
  MINING("مجتمع معدنی"),
  PELLET_DRI("گندله و احیا مستقیم"),
  STEEL("فولادسازی"),
  POWER("نیروگاه"),
}

data class EquipmentItem(
  val code: String,
  val name: String,
  val category: EquipmentCategory,
  val location: String,
  val capacityOrRating: String,
  val manufacturerOrType: String,
  val description: String,
  @DrawableRes val imageRes: Int,
  val imageUrl: String? = null,
)

object EquipmentCatalog {

  val items: List<EquipmentItem> =
    listOf(
      EquipmentItem(
        code = "CH-MIN-101",
        name = "سنگ‌شکن ژیراتوری اولیه معدن",
        category = EquipmentCategory.MINING,
        location = "مجتمع معدنی چادرملو — جبهه خردایش اولیه",
        capacityOrRating = "خردایش کانسنگ تا ۱٬۶۰۰ تن/ساعت",
        manufacturerOrType = "سنگ‌شکن سنگین چرخشی (Gyratory)",
        description =
          "خردایش اولیه سنگ‌آهن استخراج‌شده از پله‌های روباز معدن چادرملو پیش از انتقال توسط نوارنقاله به انبار همگن‌سازی.",
        imageRes = R.drawable.img_eq_mining_mill_1796577613351,
      ),
      EquipmentItem(
        code = "CH-MIN-104",
        name = "آسیاب نیمه‌خودشکن (SAG Mill)",
        category = EquipmentCategory.MINING,
        location = "کارخانه تغلیظ چادرملو — خطوط ۱ تا ۶",
        capacityOrRating = "آسیاب‌کنی کنسانتره بالای ۱۰ میلیون تن/سال",
        manufacturerOrType = "آسیاب نیمه‌خودشکن و گلوله‌ای",
        description =
          "نرم‌سازی کانسنگ سنگ‌آهن تا ابعاد میکرونی جهت آزادسازی ذرات مگنتیت و هماتیت پیش از جداکننده‌های مغناطیسی.",
        imageRes = R.drawable.img_eq_mining_mill_1796577613351,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Principle_of_SAG_Mill_operation.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-MIN-108",
        name = "جداکننده مغناطیسی تر (LIMS / WHIMS)",
        category = EquipmentCategory.MINING,
        location = "واحد تغلیظ — مجتمع معدنی",
        capacityOrRating = "بازیابی کنسانتره و آپاتیت",
        manufacturerOrType = "درام مغناطیسی شدت پایین و بالا",
        description =
          "تفکیک کانی‌های باارزش آهن از باطله سیلیسی و فسفردار برای تولید کنسانتره با عیار استاندارد گندله‌سازی.",
        imageRes = R.drawable.img_mining_complex,
      ),
      EquipmentItem(
        code = "CH-PEL-201",
        name = "دیسک گندله‌ساز اردکان",
        category = EquipmentCategory.PELLET_DRI,
        location = "کارخانه گندله‌سازی اردکان — کیلومتر ۲۵ جاده نائین",
        capacityOrRating = "ظرفیت خط: ۳.۴ میلیون تن گندله/سال",
        manufacturerOrType = "دیسک گندله‌ساز صنعتی",
        description =
          "تبدیل کنسانتره سنگ‌آهن مخلوط با بنتونیت به گندله خام کروی با قطر ۹ تا ۱۶ میلی‌متر پیش از ورود به کوره پخت.",
        imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
      ),
      EquipmentItem(
        code = "CH-DRI-205",
        name = "رآکتور احیا مستقیم مگامدول",
        category = EquipmentCategory.PELLET_DRI,
        location = "واحد احیا مستقیم اردکان",
        capacityOrRating = "۱.۵۵ میلیون تن آهن اسفنجی/سال",
        manufacturerOrType = "رآکتور احیا گازمحور",
        description =
          "اکسیژن‌زدایی از گندله پخته در دمای بالا توسط گاز احیاکننده و تولید آهن اسفنجی با درجه فلزشدگی بالا برای تغذیه فولادسازی.",
        imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
      ),
      EquipmentItem(
        code = "CH-STL-301",
        name = "کوره قوس الکتریکی (EAF)",
        category = EquipmentCategory.STEEL,
        location = "کارخانه فولادسازی اردکان",
        capacityOrRating = "ظرفیت سالانه ۱ میلیون تن شمش فولادی",
        manufacturerOrType = "کوره ذوب قوس الکتریکی با شارژ مداوم",
        description =
          "ذوب آهن اسفنجی و قراضه انتخابی توسط قوس الکتریکی پرقدرت جهت تولید فولاد مذاب با استاندارد صنعتی.",
        imageRes = R.drawable.img_steel_plant,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Elektrolichtbogenofen.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-STL-304",
        name = "ماشین ریخته‌گری مداوم شمش (CCM)",
        category = EquipmentCategory.STEEL,
        location = "سالن ریخته‌گری فولادسازی اردکان",
        capacityOrRating = "تولید شمش بیلت و بلوم",
        manufacturerOrType = "ریخته‌گری مداوم چندشاخه",
        description =
          "شکل‌دهی و انجماد پیوسته فولاد مذاب پالایش‌شده در قالب‌های مسی و برش اتوماتیک شمش‌های بیلت و بلوم.",
        imageRes = R.drawable.img_steel_plant,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/ECSC_Financial_report_1995_Dillinger_H%C3%BCtte_Continuous_casting.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-CCPP-401",
        name = "توربین ژنراتور گازی واحد ۱ و ۲",
        category = EquipmentCategory.POWER,
        location = "نیروگاه سیکل ترکیبی سرو چادرملو",
        capacityOrRating = "۲ × ۱۶۶ مگاوات (مجموع ۳۳۲ MW)",
        manufacturerOrType = "توربین گاز دوگانه‌سوز (گاز طبیعی / گازوئیل)",
        description =
          "واحدهای گازی نیروگاه سیکل ترکیبی سرو جهت تولید برق پایه مجتمع صنعتی و تأمین گاز داغ اگزوز برای بویلرهای HRSG.",
        imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/GE_H_series_Gas_Turbine.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-CCPP-402",
        name = "بویلر بازیاب حرارت (HRSG)",
        category = EquipmentCategory.POWER,
        location = "نیروگاه سیکل ترکیبی سرو چادرملو",
        capacityOrRating = "۲ دستگاه بازیاب حرارت با مشعل اضافی",
        manufacturerOrType = "بویلر بازیاب بخار دوفشاره",
        description =
          "جذب حرارت گازهای خروجی توربین‌های گاز برای تولید بخار فوق‌گرم و تغذیه توربین بخار ۱۶۰ مگاواتی بدون مصرف سوخت اصلی اضافه.",
        imageRes = R.drawable.img_combined_cycle_plant,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/ModularHRSG-Picture.JPG?width=800",
      ),
      EquipmentItem(
        code = "CH-CCPP-403",
        name = "توربین بخار و کندانسور هوایی ACC",
        category = EquipmentCategory.POWER,
        location = "نیروگاه سیکل ترکیبی سرو چادرملو",
        capacityOrRating = "۱۶۰ مگاوات + سیستم خنک‌کن خشک ACC",
        manufacturerOrType = "توربین بخار متراکم‌شونده با کندانسور هوایی",
        description =
          "تکمیل چرخه ۴۹۲ مگاواتی نیروگاه سیکل ترکیبی با خنک‌کاری خشک هوایی متناسب با اقلیم کم‌آب شهرستان اردکان.",
        imageRes = R.drawable.img_eq_steam_acc_1796577654268,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Westinghouse_steam_turbine_03.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-SOL-501",
        name = "آرایه فتوولتائیک Half-Cell (Trina / Jention)",
        category = EquipmentCategory.POWER,
        location = "نیروگاه خورشیدی امید چادرملو — ۲۸٬۶۸۴ پنل در ۲۰۲ لاین",
        capacityOrRating = "۱۰ مگاوات (۳۰ هکتار) • مدل‌های ۳۴۵، ۵۰۵/۵۳۵ و ۵۵۰ وات",
        manufacturerOrType = "سلول تک‌کریستال Half-Cell با ۲۳۴٬۰۰۰ متر کابل HIS Solar DC",
        description =
          "۲۰۲ لاین دومیزی ۷۲ پنلی در ۳ روت و ۵ بلوک با راندمان ~۲۲٪، مجهز به ۴ لقمه نگه‌دارنده در هر پنل، دیود بای‌پس و آرایش موازی در دو جفت کابل ۸تایی به ورودی اینورتر.",
        imageRes = R.drawable.img_solar_power_plant,
      ),
      EquipmentItem(
        code = "CH-SOL-502",
        name = "اینورتر استرینگ KACO Blueplanet 60.0TL3",
        category = EquipmentCategory.POWER,
        location = "سایت خورشیدی امید چادرملو — ۲۰۲ دستگاه اینورتر",
        capacityOrRating = "ولتاژ استارت ۶۷۰V DC • تبدیل DC به AC هم‌فاز",
        manufacturerOrType = "KACO Energy آلمان (۲ چفت قفل T + کلید روتاری + فیوز فشنگی)",
        description =
          "هر ۴ اینورتر به یک ACCB متصل می‌شوند؛ مجهز به کلید روتاری روی درب، فیوز فشنگی محافظ کابل مثبت استرینگ، سوکت شبکه و پایش از اتاق فرمان.",
        imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
      ),
      EquipmentItem(
        code = "CH-SOL-503",
        name = "ردیاب تک‌محوره و موتورهای DC شرکت DEGER (EKS1)",
        category = EquipmentCategory.POWER,
        location = "نیروگاه خورشیدی امید — ۴۰۳ موتور و گیربکس + سازه فلزی",
        capacityOrRating = "مسیر روزانه ۰° تا ۱۰۵° • حالت امن باد ۵۵°",
        manufacturerOrType = "DEGER Energie آلمان (۴۰۳ موتور EKS1 و ۴۰۳ گیربکس)",
        description =
          "چرخش شرق‌به‌غرب پنل‌ها در طول روز، توقف ایمن ۵۵° در باد >۱۲ m/s (تا افت به <۸ m/s)، زاویه ۰° در برف و بازگشت شبانه خودکار به ۰° حدود ۴ ساعت پس از غروب.",
        imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Solar_trackers.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-SOL-504",
        name = "ترانسفورماتور ۲۵۰۰kVA و پست کمپکت ۷ سلولی زنگان‌پارس",
        category = EquipmentCategory.POWER,
        location = "پست‌های کمپکت ۱ تا ۵ نیروگاه خورشیدی امید",
        capacityOrRating = "۵ دستگاه ترانس ۴۰۰V/20kV (۲۵۰۰kVA) + سوئیچ‌گیر ۷ سلولی",
        manufacturerOrType = "ایران‌ترانسفو / زنگان‌پارس با رله بوخهلتز، فشار و دما",
        description =
          "هر پست کمپکت برق ۱۰ کمباینرباکس ACCB را دریافت و به ۲۰ کیلوولت ارتقا می‌دهد؛ مجهز به دژنکتور، کلید LV با فرمان Close Command و دو اهرم ارت بالا/پایین + UPS.",
        imageRes = R.drawable.img_eq_substation_tx_1796577611826,
      ),
      EquipmentItem(
        code = "CH-SOL-505",
        name = "تابلو جمع‌کننده AC کمباینر باکس (BL1 تا BL5 - ACCB)",
        category = EquipmentCategory.POWER,
        location = "فیلد بلوک‌های ۱ تا ۵ — ۵۰ دستگاه کمباینرباکس",
        capacityOrRating = "۵ کلید ACCB اینورتر + ۱ فیوز مینیاتوری ۱۰A ترکر",
        manufacturerOrType = "پارس زنگان (تمام واحدها به جز ACCB-137 و ACCB-202 دارای Spare)",
        description =
          "تجمیع خروجی هر ۴ اینورتر و تأمین تغذیه ردیاب‌ها در روت ۱ (۱–۷۶)، روت ۳ (۷۷–۱۳۲) و روت ۲ (۱۳۳–۲۰۲) با قابلیت قطع ایمن برای عیب‌یابی.",
        imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Electrical_switchgear.JPG?width=800",
      ),
      EquipmentItem(
        code = "CH-SOL-506",
        name = "دستگاه شستشوی پنل خورشیدی سولارواش (Solar Wash)",
        category = EquipmentCategory.POWER,
        location = "سایت نیروگاه خورشیدی امید چادرملو",
        capacityOrRating = "۶ جک هیدرولیک روی تراکتور تبریز ۴۷۵ + آب مقطر پرمیت",
        manufacturerOrType = "سی‌پی‌جی پارس (PLC زیمنس، تاچ HMI، هیدروموتور و سنسور آلتراسونیک)",
        description =
          "شستشوی مکانیزه پنل‌ها بدون آسیب با ریموت بی‌سیم، میکروسوییچ‌ها و کنترل زاویه ۳۵° (تابستان شب) و ۷۵°/۳۵° (زمستان) با حداکثر اختلاف دمای مجاز ۱۰°C.",
        imageRes = R.drawable.img_eq_solar_wash_1796577611245,
      ),
      EquipmentItem(
        code = "CH-SOL-507",
        name = "تابلو کنترلر ترکر EK-S1 و سنسورهای MLD / D100 / زاویه‌سنج",
        category = EquipmentCategory.POWER,
        location = "سایت خورشیدی امید — ۲۰۴ تابلوی کنترل و ۴۰۳ زاویه‌سنج",
        capacityOrRating = "۲۰۴ سنسور نور MLD + ۳ سنسور بادوبرف D100",
        manufacturerOrType = "DEGER Energie آلمان (ردیاب حداکثر نور و حفاظت جوی)",
        description =
          "تشخیص حداکثر نور خورشید و شرایط جوی؛ دارای LED سبز تغذیه، LED قرمز فالت و قابلیت ریست سخت‌افزاری اخطار با اتصال‌کوتاه موقت پایه‌های ۷ و ۸ سوکت.",
        imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
      ),
      EquipmentItem(
        code = "CH-SOL-508",
        name = "ایستگاه هواشناسی Lufft و دیتالاگرهای Meteo Control (IPC)",
        category = EquipmentCategory.POWER,
        location = "بخش ابزار دقیق LV پست‌های کمپکت ۴ و ۵ و سوئیچ‌گیر RTU",
        capacityOrRating = "۱۰ دیتالاگر Meteo Control + ایستگاه آب‌وهوا Lufft + ۲ IPC",
        manufacturerOrType = "Meteo Control و Lufft آلمان + سوییچ شبکه و فیبر نوری",
        description =
          "ثبت پارامترهای جوی و تولید؛ در اختلال مانیتورینگ ابتدا کابل USB آبی ماژول IPC به‌مدت ۱ تا ۵ دقیقه قطع‌ووصل و وضعیت سوییچ فیبر نوری و تابلو RTU بررسی می‌شود.",
        imageRes = R.drawable.img_eq_weather_station_1796577653773,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Thermopile_pyranometer_as_part_of_MeteoStation.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-CCPP-405",
        name = "ترانسفورماتور قدرت (GSU) و پست ۲۳۰/۴۰۰ کیلوولت",
        category = EquipmentCategory.POWER,
        location = "پست فشار قوی نیروگاه سیکل ترکیبی سرو",
        capacityOrRating = "انتقال توان مجموع ۴۹۲ مگاوات نیروگاه",
        manufacturerOrType = "ترانسفورماتور افزاینده ژنراتور و کلیدخانه فشار قوی",
        description =
          "انتقال پایدار برق تولیدی واحدهای گازی و بخار به شبکه سراسری و خطوط تغذیه کارخانه‌های گندله‌سازی، احیا مستقیم و فولادسازی اردکان.",
        imageRes = R.drawable.img_eq_substation_tx_1796577611826,
        imageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Three_Phase_Transformer_001.jpg?width=800",
      ),
      EquipmentItem(
        code = "CH-CCPP-406",
        name = "سیستم هوای ورودی (Air Intake) و پالس جت",
        category = EquipmentCategory.POWER,
        location = "واحدهای گازی نیروگاه سیکل ترکیبی سرو",
        capacityOrRating = "۱۲۰۰ فیلتر کارتریجی + ۳۲ سایلنسر + پالس جت",
        manufacturerOrType = "فیلتراسیون چندمرحله‌ای با درب انفجاری ۱۸۰۰ Pa",
        description =
          "تصفیه هوای ورودی کمپرسور، ضربه هوای ۰.۰۲ ثانیه‌ای هر ۳۵ ثانیه در ΔP=80 mmH₂O و سامانه Anti-Icing جهت پایداری در گردوغبار و سرما.",
        imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
      ),
      EquipmentItem(
        code = "CH-CCPP-407",
        name = "سیستم روغن روانکاری، جکینگ و ترنینگ‌گیر",
        category = EquipmentCategory.POWER,
        location = "واحدهای توربین ژنراتور گازی سرو",
        capacityOrRating = "تانک ۱۳٬۵۰۰ لیتری • جکینگ ۲۶۰/۱۵۰ بار • پمپ DC",
        manufacturerOrType = "روانکاری یاتاقان، Cool-Down ۲۴ ساعته و مد Interval",
        description =
          "تامین فیلم روغن با حداقل دمای ۱۰°C، بالاآوردن روتور در دور پایین (جکینگ) و چرخش آرام شفت پس از شات‌دان برای جلوگیری از خمش حرارتی.",
        imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
      ),
      EquipmentItem(
        code = "CH-CCPP-408",
        name = "سیستم آب خنک‌کننده بسته (CCW) و سرج تانک",
        category = EquipmentCategory.POWER,
        location = "مدار کمکی نیروگاه سیکل ترکیبی سرو",
        capacityOrRating = "فشار ۳–۴ بار • آب دمین و ضدیخ",
        manufacturerOrType = "رادیاتورهای فن‌دار و مبدل جریان مخالف روغن",
        description =
          "خنک‌کاری روغن روانکاری و ژنراتور در مدار بسته با جبران انبساط حرارتی در سرج تانک و راه‌اندازی پله‌ای فن‌ها برای جلوگیری از افت ولتاژ.",
        imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      ),
      EquipmentItem(
        code = "CH-CCPP-409",
        name = "سامانه پایش و حفاظت توربین (TSI / VM600)",
        category = EquipmentCategory.POWER,
        location = "اتاق کنترل و رک‌های CJP03/04 توربین گاز",
        capacityOrRating = "لرزش ABS (14.7 mm/s) / Rel (90 µm) + Humming",
        manufacturerOrType = "کارت‌های VM600 با سنسور CA202، TQ402 و KeyPhasor",
        description =
          "پایش برخط لرزش مطلق و نسبی یاتاقان‌ها، سنسورهای شعله UV/IR با شاتر الکترونیکی، نوسان احتراق (CP104) و سرعت جهت اعمال First Trip ایمن.",
        imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
      ),
      EquipmentItem(
        code = "CH-CCPP-410",
        name = "اسکید سوخت دوگانه گاز طبیعی و گازوئیل (Fuel Skid)",
        category = EquipmentCategory.POWER,
        location = "واحدهای گازی نیروگاه سیکل ترکیبی سرو",
        capacityOrRating = "فشار گاز ۱۴–۲۵ بار • پمپ گازوئیل ۲۰۰ کیلوواتی",
        manufacturerOrType = "اسکرابر، فیلتر کارتریجی و شیرهای قطع اضطراری ESV",
        description =
          "تأمین پایدار سوخت گاز و گازوئیل پشتیبان با اعمال Run Back خودکار در افت فشار زیر ۱۶.۵ بار، کنترل‌ولو برگشت و حفاظت دمایی خط.",
        imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
      ),
      EquipmentItem(
        code = "CH-STL-306",
        name = "ترانسفورماتور کوره قوس (OLTC) و غبارگیر بگ‌هاوس",
        category = EquipmentCategory.STEEL,
        location = "پست برق و سالن ذوب فولادسازی اردکان",
        capacityOrRating = "کلاس ۹۰–۱۵۰ MVA • تپ‌چنجر ۳۳ پله + غبارگیر پالس‌جت",
        manufacturerOrType = "ترانس سنگین EAF با جبران‌ساز راکتیو و Baghouse",
        description =
          "تأمین جریان بسیار بالای قوس الکتریکی با کلیدزنی مکرر OLTC و جمع‌آوری کامل دود و غبار سالن ذوب از طریق کیسه‌های فیلتر PTFE.",
        imageRes = R.drawable.img_eq_substation_tx_1796577611826,
      ),
      EquipmentItem(
        code = "CH-PEL-208",
        name = "ریفرمر کاتالیستی گاز احیا و کمپرسورهای فرآیندی",
        category = EquipmentCategory.PELLET_DRI,
        location = "واحد احیا مستقیم مگامدول اردکان",
        capacityOrRating = "دمای کاری ۹۰۰–۱٬۰۰۰°C • کمپرسور API 617",
        manufacturerOrType = "تیوب‌های کاتالیست نیکل و کمپرسور گاز فرآیندی",
        description =
          "تبدیل متان و دی‌اکسیدکربن به مخلوط داغ هیدروژن و مونوکسیدکربن با نسبت H2/CO حدود ۱.۵ تا ۲ جهت تغذیه مستمر رآکتور احیای مستقیم.",
        imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
      ),
    )

  fun findByCode(code: String): EquipmentItem? {
    val clean = code.trim()
    return items.firstOrNull { it.code.equals(clean, ignoreCase = true) }
  }
}
