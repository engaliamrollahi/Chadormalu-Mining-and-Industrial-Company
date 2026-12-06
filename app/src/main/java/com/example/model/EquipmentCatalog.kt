package com.example.model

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
      ),
      EquipmentItem(
        code = "CH-SOL-501",
        name = "آرایه فتوولتائیک و پنل سیلیکونی",
        category = EquipmentCategory.POWER,
        location = "سایت نیروگاه خورشیدی اردکان",
        capacityOrRating = "واحد ۱۰ مگاواتی • Voc ≈ ۰.۷V هر سلول",
        manufacturerOrType = "ماژول سیلیکونی ناخالصی بور/فسفر (بازده زیر ۳۰٪)",
        description =
          "تبدیل مستقیم فوتون‌های نور خورشید به جریان DC در رشته‌های سری-موازی با ساختار اطمینان بالا و دیود بای‌پس جهت کاهش تلفات سایه‌افتادگی.",
      ),
      EquipmentItem(
        code = "CH-SOL-502",
        name = "اینورتر مرکزی و استرینگ خورشیدی (DC/AC)",
        category = EquipmentCategory.POWER,
        location = "سایت‌های خورشیدی اردکان، خضرآباد و بهاباد",
        capacityOrRating = "تبدیل باس DC به باس AC هم‌فاز شبکه",
        manufacturerOrType = "اینورتر صنعتی مجهز به ردیاب نقطه توان بیشینه (MPPT)",
        description =
          "تبدیل جریان مستقیم خروجی پنل‌ها به برق متناوب استاندارد شبکه، همراه با مدیریت تزریق متصل به شبکه (On-Grid) و پایش تلفات حرارتی.",
      ),
      EquipmentItem(
        code = "CH-SOL-503",
        name = "سازه نگهدارنده و ردیاب خورشیدی (Tracker)",
        category = EquipmentCategory.POWER,
        location = "مزارع فتوولتائیک چادرملو",
        capacityOrRating = "ثابت با زاویه بهینه / تک‌محوره / دومحوره",
        manufacturerOrType = "سازه گالوانیزه مقاوم در برابر باد و طوفان شن",
        description =
          "نگهداری مکانیکی پنل‌ها و تنظیم زاویه تابش (ثابت در زاویه جغرافیایی یا ردیاب روزانه/فصلی؛ توان دومحوره بیشترین مقدار اما کمتر از دو برابر تک‌محوره).",
      ),
      EquipmentItem(
        code = "CH-SOL-504",
        name = "ترانسفورماتور افزاینده و پست ۲۰/۳۳ کیلوولت خورشیدی",
        category = EquipmentCategory.POWER,
        location = "پست خروجی نیروگاه‌های خورشیدی چادرملو",
        capacityOrRating = "ارتقای ولتاژ AC اینورتر به ۲۰/۳۳ کیلوولت",
        manufacturerOrType = "ترانسفورماتور قدرت روغنی/خشک و بریکر فشار متوسط",
        description =
          "افزایش سطح ولتاژ برق تولیدی اینورترها جهت تزریق کم‌تلفات از طریق کنتور و تجهیزات حفاظتی به شبکه سراسری و مجتمع صنعتی.",
      ),
      EquipmentItem(
        code = "CH-SOL-505",
        name = "تابلو کمباینر DC، دیود بای‌پس و حفاظت SPD",
        category = EquipmentCategory.POWER,
        location = "فیلد مزارع پنل خورشیدی",
        capacityOrRating = "تجمع رشته‌های سری و حفاظت اضافه ولتاژ",
        manufacturerOrType = "تابلو DC استاندارد با فیوز و برق‌گیر سرج",
        description =
          "تجمیع جریان رشته‌های موازی‌شده، ایزوله‌سازی ایمن جهت سرویس شستشو و جلوگیری از افت شدید توان یا نقطه داغ در زمان سایه‌افتادگی.",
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
      ),
      EquipmentItem(
        code = "CH-CCPP-410",
        name = "اسکید سوخت گاز و گازوئیل با کنترل‌ولو برگشت",
        category = EquipmentCategory.POWER,
        location = "اسکید سوخت واحدهای گازی سرو",
        capacityOrRating = "فشار گاز ۱۴–۲۵ بار • پمپ Injection اسکرو ۲۰۰ kW",
        manufacturerOrType = "اسکرابر و فیلتر کارتریجی گاز + سیستم پرج و ESV",
        description =
          "تامین و کنترل سوخت اصلی گاز و پشتیبان گازوئیل؛ حفظ فشار خط رفت جهت اتمیزاسیون مناسب، پایش Run Back زیر ۱۶.۵ بار و تعویض خودکار سوخت.",
      ),
      EquipmentItem(
        code = "CH-STL-306",
        name = "ترانسفورماتور کوره قوس (EAF) و سامانه غبارگیر",
        category = EquipmentCategory.STEEL,
        location = "کارخانه فولادسازی چادرملو — اردکان",
        capacityOrRating = "تغذیه جریان بسیار بالا + تپ‌چنجر زیر بار",
        manufacturerOrType = "ترانس ویژه کوره قوس به همراه بگ‌هاوس تصفیه دود",
        description =
          "تأمین جریان قوس الکترودهای گرافیتی در ذوب آهن اسفنجی و جمع‌آوری غبار اکسیدی سالن ذوب از طریق سیستم فیلتر کیسه‌ای و آب گردشی.",
      ),
      EquipmentItem(
        code = "CH-PEL-208",
        name = "واحد ریفرمر و کمپرسورهای گاز احیای مستقیم",
        category = EquipmentCategory.PELLET_DRI,
        location = "واحد مگامدول احیا مستقیم اردکان",
        capacityOrRating = "پشتیبانی تولید ۱.۵۵ میلیون تن آهن اسفنجی/سال",
        manufacturerOrType = "ریفرمر کاتالیستی گاز طبیعی و کمپرسور فرآیندی",
        description =
          "تبدیل گاز طبیعی به مخلوط داغ H₂ و CO جهت احیای گندله‌های پخته در کوره شفت مگامدول به همراه بازیافت حرارت و کنترل ایمنی گاز.",
      ),
    )

  fun findByCode(code: String): EquipmentItem? {
    val normalized = code.trim().uppercase()
    return items.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
      ?: items.firstOrNull { normalized.contains(it.code) }
  }
}
