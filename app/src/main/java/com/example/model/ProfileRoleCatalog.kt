package com.example.model

enum class ProfileSectorCategory(val titleFa: String, val titleEn: String) {
  MINING("معدنی", "Mining"),
  INDUSTRIAL("صنعتی", "Industrial"),
  ;

  companion object {
    fun fromLabel(raw: String): ProfileSectorCategory? =
      when (raw.trim()) {
        "معدنی", "MINING", "Mining" -> MINING
        "صنعتی", "INDUSTRIAL", "Industrial" -> INDUSTRIAL
        else -> null
      }
  }
}

enum class ProfileRoleGroup(val titleFa: String) {
  ALL("همه"),
  MANAGEMENT("مدیران و رؤسا"),
  ENGINEERING("مهندسان"),
  OPERATIONS("بهره‌برداری و نت"),
  ADMIN("اداری و پشتیبانی"),
  SERVICES("خدمات و حراست"),
}

data class ProfileRoleOption(
  val titleFa: String,
  val group: ProfileRoleGroup,
)

data class ProfileUnitOption(
  val sector: ProfileSectorCategory,
  val titleFa: String,
)

object ProfileRoleCatalog {
  val miningUnits: List<ProfileUnitOption> =
    listOf(
      "استخراج روباز و پله‌کاری",
      "حفاری و آتش‌باری (انفجار)",
      "سنگ‌شکن اولیه و نوارنقاله",
      "تغلیظ و تولید کنسانتره",
      "کارخانه آپاتیت و بازیافت",
      "زمین‌شناسی و اکتشاف",
      "نقشه‌برداری و برنامه‌ریزی معدن",
      "ماشین‌آلات سنگین و ترابری معدن",
      "معادن اقماری - ساغند",
      "آزمایشگاه و کنترل عیار",
      "تأسیسات و برق معدن",
      "ایمنی، بهداشت و محیط زیست معدن (HSE)",
      "مدیریت و ستاد مجتمع معدنی",
    ).map { ProfileUnitOption(ProfileSectorCategory.MINING, it) }

  val industrialUnits: List<ProfileUnitOption> =
    listOf(
      "فولادسازی - چادرملو",
      "فولادسازی - ارفع",
      "فولادسازی - غدیر ایرانیان",
      "فولادسازی - سرمد ابرکوه",
      "گندله‌سازی - اردکان",
      "احیا مستقیم (DRI) - اردکان",
      "نیروگاه - سیکل ترکیبی سرو",
      "نیروگاه - خورشیدی",
      "نیروگاه - خورشیدی امید (ترکردار)",
      "نیروگاه - خورشیدی پرتو",
      "نیروگاه - خورشیدی بهاباد",
      "نیروگاه - خورشیدی خضرآباد",
      "پست و انتقال برق ارفع",
      "آهنگری و سی‌پی‌جی پارس",
      "تعمیرات و نگهداری مرکزی (نت)",
      "انبار، تدارکات و بازرگانی صنعتی",
      "ایمنی، بهداشت و محیط زیست صنعتی (HSE)",
      "دفتر مرکزی / ستادی صنعتی",
    ).map { ProfileUnitOption(ProfileSectorCategory.INDUSTRIAL, it) }

  val allUnits: List<ProfileUnitOption> = industrialUnits + miningUnits

  fun unitsFor(sector: ProfileSectorCategory): List<ProfileUnitOption> =
    when (sector) {
      ProfileSectorCategory.MINING -> miningUnits
      ProfileSectorCategory.INDUSTRIAL -> industrialUnits
    }

  val allRoles: List<ProfileRoleOption> =
    buildList {
      // Managers, Heads & Supervisors
      listOf(
        "مدیرعامل",
        "معاون مدیرعامل",
        "مدیر مجتمع",
        "مدیر کارخانه",
        "مدیر معدن",
        "مدیر نیروگاه خورشیدی",
        "مدیر بهره‌برداری",
        "مدیر تولید",
        "مدیر تعمیرات و نگهداری (نت)",
        "مدیر فنی و مهندسی",
        "مدیر پروژه",
        "مدیر ایمنی و بهداشت (HSE)",
        "مدیر منابع انسانی",
        "مدیر مالی و اداری",
        "مدیر بازرگانی و تدارکات",
        "مدیر فناوری اطلاعات (IT)",
        "رئیس بخش",
        "رئیس واحد",
        "رئیس شیفت",
        "سرپرست بهره‌برداری",
        "سرپرست تعمیرات",
        "سرپرست استخراج",
        "سرپرست فنی",
        "سرپرست انبار",
        "سرپرست حراست",
        "سرپرست خدمات",
      ).forEach { add(ProfileRoleOption(it, ProfileRoleGroup.MANAGEMENT)) }

      // Engineers & Specialists
      listOf(
        "مهندس برق و قدرت",
        "مهندس ابزاردقیق و کنترل (DCS/PLC)",
        "مهندس مکانیک",
        "مهندس متالورژی و مواد",
        "مهندس معدن و استخراج",
        "مهندس زمین‌شناسی و اکتشاف",
        "مهندس فرآوری مواد معدنی",
        "مهندس صنایع و برنامه‌ریزی",
        "مهندس شیمی و سیالات",
        "مهندس عمران و سازه",
        "مهندس نقشه‌برداری",
        "مهندس نیروگاه و توربین",
        "مهندس خورشیدی و فتوولتائیک",
        "مهندس اتوماسیون و شبکه",
        "مهندس فناوری اطلاعات (IT)",
        "برنامه‌نویس و توسعه‌دهنده نرم‌افزار",
        "توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو",
        "مهندس ایمنی و بهداشت (HSE)",
        "مهندس کنترل کیفیت (QC/QA)",
        "مهندس بازرسی فنی",
        "مهندس بهره‌وری و انرژی",
      ).forEach { add(ProfileRoleOption(it, ProfileRoleGroup.ENGINEERING)) }

      // Operations & Maintenance Technicians
      listOf(
        "اپراتور اتاق کنترل (CCR/DCS)",
        "اپراتور توربین و نیروگاه",
        "اپراتور کوره قوس / فولادسازی",
        "اپراتور گندله‌سازی و احیا",
        "اپراتور تغلیظ و سنگ‌شکن",
        "اپراتور پست فشار قوی",
        "تکنسین برق و پست",
        "تکنسین ابزاردقیق و کالیبراسیون",
        "تکنسین مکانیک و هیدرولیک",
        "تکنسین جوشکاری و تراشکاری",
        "تکنسین نگهداری و تعمیرات (نت)",
        "تکنسین آزمایشگاه و نمونه‌گیری",
        "استادکار فنی",
        "تکنسین تأسیسات و تهویه",
        "اپراتور ربات سولارواش",
      ).forEach { add(ProfileRoleOption(it, ProfileRoleGroup.OPERATIONS)) }

      // Admin, Finance & Support
      listOf(
        "کارشناس منابع انسانی و آموزش",
        "کارشناس مالی و حسابداری",
        "کارشناس حقوقی و قراردادها",
        "کارشناس خرید و تدارکات",
        "کارشناس انبار و لجستیک",
        "کارشناس اداری و دبیرخانه",
        "کارشناس روابط عمومی",
        "کارشناس برنامه‌ریزی تولید",
        "کارشناس آمار و گزارش‌دهی",
        "مسئول دفتر",
        "کارآموز / دانشجو",
      ).forEach { add(ProfileRoleOption(it, ProfileRoleGroup.ADMIN)) }

      // Services, Security & Logistics
      listOf(
        "نیروی خدمات و فضای سبز",
        "مسئول تأسیسات عمومی",
        "نگهبان / انتظامات و حراست",
        "آتش‌نشان و امدادگر صنعتی",
        "راننده ماشین‌آلات سنگین",
        "راننده لیفتراک و جرثقیل",
        "راننده سرویس و خودرو سبک",
        "مسئول مهمانسرا و پذیرایی",
        "آشپز و خدمات رفاهی",
        "پیک و نامه‌رسان اداری",
        "بازدیدکننده سازمانی",
      ).forEach { add(ProfileRoleOption(it, ProfileRoleGroup.SERVICES)) }
    }

  fun filterRoles(group: ProfileRoleGroup, query: String): List<ProfileRoleOption> {
    val norm = query.trim().lowercase()
    return allRoles.filter { role ->
      val groupMatch = group == ProfileRoleGroup.ALL || role.group == group
      val textMatch = norm.isEmpty() || role.titleFa.lowercase().contains(norm)
      groupMatch && textMatch
    }
  }

  fun formatDepartmentLabel(sector: String, department: String): String {
    val cleanDept = department.trim()
    val cleanSector = sector.trim()
    return when {
      cleanDept.isEmpty() -> cleanSector
      cleanSector.isEmpty() -> cleanDept
      cleanDept.startsWith(cleanSector) -> cleanDept
      else -> "$cleanSector • $cleanDept"
    }
  }
}
