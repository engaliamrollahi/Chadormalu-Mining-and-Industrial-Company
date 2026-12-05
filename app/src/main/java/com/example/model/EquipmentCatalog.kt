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
        name = "آرایه فتوولتائیک و اینورتر خورشیدی",
        category = EquipmentCategory.POWER,
        location = "سایت نیروگاه خورشیدی اردکان",
        capacityOrRating = "واحد ۱۰ مگاواتی انرژی پاک",
        manufacturerOrType = "پنل فتوولتائیک راندمان بالا و اینورتر صنعتی",
        description =
          "تبدیل مستقیم تابش خورشید به انرژی الکتریکی در راستای کاهش انتشار کربن و توسعه فولاد سبز چادرملو.",
      ),
    )

  fun findByCode(code: String): EquipmentItem? {
    val normalized = code.trim().uppercase()
    return items.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
      ?: items.firstOrNull { normalized.contains(it.code) }
  }
}
