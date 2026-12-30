package com.example.ai

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.UserPreferencesState

data class RoleAiPromptSuggestion(
  val id: String,
  val title: String,
  val prompt: String,
  val roleTag: String,
  val icon: ImageVector,
  val accentColor: Color,
)

data class PersonalizedAiPromptSet(
  val activeRoleBadges: List<String>,
  val greetingTitle: String,
  val greetingSubtitle: String,
  val isVisitor: Boolean,
  val suggestions: List<RoleAiPromptSuggestion>,
)

object RoleBasedAiPrompts {

  const val GUEST_ROLE_LABEL = "بازدید کننده سازمانی"

  fun buildForUser(prefs: UserPreferencesState): PersonalizedAiPromptSet {
    if (prefs.isGuestMode) {
      return PersonalizedAiPromptSet(
        activeRoleBadges = listOf(GUEST_ROLE_LABEL),
        greetingTitle = "خوش آمدید، $GUEST_ROLE_LABEL",
        greetingSubtitle = "سوالات پیشنهادی برای آشنایی جامع با زنجیره معدن، فولاد، انرژی و پروژه‌های چادرملو آماده شده است.",
        isVisitor = true,
        suggestions = visitorPrompts(),
      )
    }

    val role1 = prefs.userRole.trim()
    val role2 = prefs.userSecondaryRole.trim()
    val dept1 = prefs.userDepartment.trim()
    val dept2 = prefs.userSecondaryDepartment.trim()

    val badges = buildList {
      if (role1.isNotBlank()) add(role1)
      if (role2.isNotBlank()) add(role2)
      if (isEmpty() && dept1.isNotBlank()) add(dept1)
      if (isEmpty()) add("همکار چادرملو")
    }

    val collected = mutableListOf<RoleAiPromptSuggestion>()
    val seenIds = mutableSetOf<String>()

    fun addUnique(items: List<RoleAiPromptSuggestion>, limit: Int) {
      for (item in items) {
        if (collected.count { it.roleTag == item.roleTag } >= limit) break
        if (seenIds.add(item.id)) collected.add(item)
      }
    }

    // Pull tailored prompts for primary role (up to 4 if dual role, else 6)
    val perRoleLimit = if (role2.isNotBlank() || dept2.isNotBlank()) 3 else 6
    if (role1.isNotBlank() || dept1.isNotBlank()) {
      addUnique(matchRolePrompts(role1, dept1, "سمت اول"), perRoleLimit)
    }
    if (role2.isNotBlank() || dept2.isNotBlank()) {
      addUnique(matchRolePrompts(role2, dept2, "سمت دوم"), perRoleLimit)
    }

    // Guarantee a rich, balanced set of 6 prompts
    if (collected.size < 6) {
      for (fallback in generalPersonnelPrompts()) {
        if (collected.size >= 6) break
        if (seenIds.add(fallback.id)) collected.add(fallback)
      }
    }

    val displayName = prefs.userName.trim().ifBlank { "همکار گرامی" }
    val subtitle =
      if (badges.size >= 2) {
        "پیشنهادها دقیقاً بر اساس دو سمت «${badges[0]}» و «${badges[1]}» شخصی‌سازی شده‌اند."
      } else {
        "پیشنهادها بر اساس سمت «${badges.first()}» برای شما شخصی‌سازی شده‌اند."
      }

    return PersonalizedAiPromptSet(
      activeRoleBadges = badges,
      greetingTitle = "سلام $displayName",
      greetingSubtitle = subtitle,
      isVisitor = false,
      suggestions = collected.take(6),
    )
  }

  private fun matchRolePrompts(role: String, dept: String, slotLabel: String): List<RoleAiPromptSuggestion> {
    val combined = "$role $dept".lowercase()
    return when {
      combined.contains("خورشید") || combined.contains("solar") || combined.contains("فتوولت") || combined.contains("pv") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "solar_temp_$slotLabel",
            title = "اثر دما و گردوغبار بر راندمان پنل",
            prompt = "به‌عنوان $role، اثر افزایش دما، گردوغبار بیابان و برنامه بهینه شستشو روی راندمان نیروگاه خورشیدی امید و پرتو چادرملو را تحلیل کن.",
            roleTag = role.ifBlank { "نیروگاه خورشیدی" },
            icon = Icons.Rounded.SolarPower,
            accentColor = Color(0xFFF59E0B),
          ),
          RoleAiPromptSuggestion(
            id = "solar_inv_$slotLabel",
            title = "پایش اینورتر، MPPT و تلفات DC/AC",
            prompt = "روش‌های عیب‌یابی سریع افت تولید استرینگ‌ها، تنظیم MPPT و مقایسه تلفات DC به AC در نیروگاه‌های خورشیدی متصل به شبکه چیست؟",
            roleTag = role.ifBlank { "نیروگاه خورشیدی" },
            icon = Icons.Rounded.Bolt,
            accentColor = Color(0xFF0EA5E9),
          ),
          RoleAiPromptSuggestion(
            id = "solar_pr_$slotLabel",
            title = "شاخص PR و گزارش‌دهی بهره‌برداری",
            prompt = "فرمول محاسبه Performance Ratio (PR) و چک‌لیست هفتگی بهره‌برداری و نت نیروگاه‌های خورشیدی چادرملو را ارائه بده.",
            roleTag = role.ifBlank { "نیروگاه خورشیدی" },
            icon = Icons.Rounded.QueryStats,
            accentColor = Color(0xFF10B981),
          ),
          RoleAiPromptSuggestion(
            id = "solar_grid_$slotLabel",
            title = "هماهنگی اتصال به شبکه و پست برق",
            prompt = "الزامات کیفیت توان، کنترل توان راکتیو و حفاظ‌های اصلی هنگام اتصال نیروگاه خورشیدی ۱۰۰ مگاواتی به شبکه سراسری چیست؟",
            roleTag = role.ifBlank { "نیروگاه خورشیدی" },
            icon = Icons.Rounded.Factory,
            accentColor = Color(0xFF6366F1),
          ),
        )

      combined.contains("برنامه") || combined.contains("توسعه") || combined.contains("نرم‌افزار") || combined.contains("نرم افزار") || combined.contains("فناوری اطلاعات") || combined.contains("it") || combined.contains("developer") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "dev_arch_$slotLabel",
            title = "بهینه‌سازی معماری اندروید و Compose",
            prompt = "به‌عنوان $role، بهترین راهکارهای کاهش Recomposition در Jetpack Compose، مدیریت حافظه DataStore و بهینه‌سازی سرعت سوپر اپلیکیشن چادرملو چیست؟",
            roleTag = role.ifBlank { "توسعه نرم‌افزار" },
            icon = Icons.Rounded.Code,
            accentColor = Color(0xFF8B5CF6),
          ),
          RoleAiPromptSuggestion(
            id = "dev_ai_$slotLabel",
            title = "اتصال پایدار Gemini و کش آفلاین",
            prompt = "الگوی مهندسی مطمئن برای مدیریت خطاهای شبکه، Streaming پاسخ هوش مصنوعی، کش آفلاین و امنیت داده‌ها در اپلیکیشن‌های سازمانی چیست؟",
            roleTag = role.ifBlank { "توسعه نرم‌افزار" },
            icon = Icons.Rounded.Memory,
            accentColor = Color(0xFF06B6D4),
          ),
          RoleAiPromptSuggestion(
            id = "dev_3d_$slotLabel",
            title = "پرفورمنس رندر OpenGL ES و GLB",
            prompt = "برای اجرای روان مدل‌های سه‌بعدی صنعتی در گوشی‌های میان‌رده، چه تنظیماتی برای LOD، فشرده‌سازی بافت و مدیریت VRAM پیشنهاد می‌کنی؟",
            roleTag = role.ifBlank { "توسعه نرم‌افزار" },
            icon = Icons.Rounded.PrecisionManufacturing,
            accentColor = Color(0xFF14B8A6),
          ),
          RoleAiPromptSuggestion(
            id = "dev_sec_$slotLabel",
            title = "امنیت کد، CI/CD و تست واحد",
            prompt = "چک‌لیست امنیتی کلیدی برای اپلیکیشن سازمانی اندروید (مدیریت نشست، احراز هویت، تست Robolectric و سیاست‌های انتشار) را فهرست کن.",
            roleTag = role.ifBlank { "توسعه نرم‌افزار" },
            icon = Icons.Rounded.Security,
            accentColor = Color(0xFFF43F5E),
          ),
        )

      combined.contains("سیکل") || combined.contains("نیروگاه") || combined.contains("توربین") || combined.contains("بویلر") || combined.contains("hrsg") || combined.contains("سرو") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "ccpp_comb_$slotLabel",
            title = "مد احتراق Premix/Diffusion و IGV",
            prompt = "تفاوت مد احتراق Premix و Diffusion، نقش IGV و برنامه شستشوی کمپرسور Offline/Online در توربین گاز کلاس E نیروگاه سرو چیست؟",
            roleTag = role.ifBlank { "نیروگاه سیکل ترکیبی" },
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Color(0xFFF97316),
          ),
          RoleAiPromptSuggestion(
            id = "ccpp_acc_$slotLabel",
            title = "کندانسور هوایی ACC و سیکل CCW",
            prompt = "اصول بهره‌برداری از کندانسور هوایی ACC در دمای بالای اردکان، کنترل خلأ و جلوگیری از مشکلات سیستم آب خنک‌کاری بسته CCW چیست؟",
            roleTag = role.ifBlank { "نیروگاه سیکل ترکیبی" },
            icon = Icons.Rounded.Bolt,
            accentColor = Color(0xFF0EA5E9),
          ),
          RoleAiPromptSuggestion(
            id = "ccpp_tg_$slotLabel",
            title = "جکینگ، ترنینگ‌گیر و پایش لرزش TSI",
            prompt = "چرا Cool-Down با سیستم ترنینگ‌گیر، پمپ‌های جکینگ و مانیتورینگ لرزش محور TSI پس از توقف توربین حیاتی است؟",
            roleTag = role.ifBlank { "نیروگاه سیکل ترکیبی" },
            icon = Icons.Rounded.PrecisionManufacturing,
            accentColor = Color(0xFF10B981),
          ),
        )

      combined.contains("معدن") || combined.contains("کنسانتره") || combined.contains("زمین") || combined.contains("حفاری") || combined.contains("تغلیظ") || combined.contains("mining") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "mine_conc_$slotLabel",
            title = "فرآیند تولید کنسانتره و آسیاب‌ها",
            prompt = "زنجیره خردایش، آسیاب‌های گلوله‌ای/SAG و جداکننده‌های مغناطیسی در تولید کنسانتره سنگ‌آهن مجتمع معدنی چادرملو را توضیح بده.",
            roleTag = role.ifBlank { "مجتمع معدنی" },
            icon = Icons.Rounded.Landscape,
            accentColor = Color(0xFFD97706),
          ),
          RoleAiPromptSuggestion(
            id = "mine_fleet_$slotLabel",
            title = "بهره‌وری ناوگان دامپتراک و شاول",
            prompt = "روش‌های بهینه‌سازی چرخه بارگیری و حمل (Cycle Time) و نگهداری پیشگیرانه ناوگان سنگین در معادن روباز سنگ‌آهن چیست؟",
            roleTag = role.ifBlank { "مجتمع معدنی" },
            icon = Icons.Rounded.Construction,
            accentColor = Color(0xFF0EA5E9),
          ),
          RoleAiPromptSuggestion(
            id = "mine_grade_$slotLabel",
            title = "کنترل عیار، آپاتیت و باطله‌برداری",
            prompt = "روش‌های کنترل عیار آهن و فسفر در خوراک کارخانه کنسانتره و اهمیت بازیافت آپاتیت در معدن چادرملو چیست؟",
            roleTag = role.ifBlank { "مجتمع معدنی" },
            icon = Icons.Rounded.QueryStats,
            accentColor = Color(0xFF10B981),
          ),
        )

      combined.contains("فولاد") || combined.contains("گندله") || combined.contains("احیا") || combined.contains("dri") || combined.contains("کوره") || combined.contains("eaf") || combined.contains("ذوب") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "steel_eaf_$slotLabel",
            title = "بهینه‌سازی مصرف انرژی در کوره EAF",
            prompt = "چه راهکارهایی برای کاهش مصرف الکترود گرافیتی، برق و نسوز در کوره قوس الکتریکی (EAF) فولادسازی چادرملو مؤثر است؟",
            roleTag = role.ifBlank { "فولادسازی و گندله" },
            icon = Icons.Rounded.Factory,
            accentColor = Color(0xFFEF4444),
          ),
          RoleAiPromptSuggestion(
            id = "steel_dri_$slotLabel",
            title = "کیفیت گندله و متالیزاسیون DRI",
            prompt = "پارامترهای کلیدی استحکام سرد گندله، درجه متالیزاسیون آهن اسفنجی (MIDREX) و تأثیر آن‌ها بر راندمان ذوب چیست؟",
            roleTag = role.ifBlank { "فولادسازی و گندله" },
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Color(0xFFF59E0B),
          ),
          RoleAiPromptSuggestion(
            id = "steel_ccm_$slotLabel",
            title = "ریخته‌گری مداوم CCM و کنترل عیوب شمش",
            prompt = "مهم‌ترین عیوب سطحی و درونی شمش بیلت/بلوم در ریخته‌گری مداوم و راه‌های پیشگیری در خط فولادسازی چیست؟",
            roleTag = role.ifBlank { "فولادسازی و گندله" },
            icon = Icons.Rounded.PrecisionManufacturing,
            accentColor = Color(0xFF3B82F6),
          ),
        )

      combined.contains("ایمنی") || combined.contains("بهداشت") || combined.contains("محیط") || combined.contains("hse") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "hse_loto_$slotLabel",
            title = "چک‌لیست ایمنی LOTO و کار در ارتفاع",
            prompt = "اصول اجرای دقیق Lockout/Tagout (LOTO) و مجوزهای کار (PTW) در تعمیرات تجهیزات برقی و مکانیکی مجتمع چادرملو را شرح بده.",
            roleTag = role.ifBlank { "ایمنی و HSE" },
            icon = Icons.Rounded.HealthAndSafety,
            accentColor = Color(0xFF10B981),
          ),
          RoleAiPromptSuggestion(
            id = "hse_risk_$slotLabel",
            title = "ارزیابی ریسک HIRA در سایت عملیاتی",
            prompt = "مراحل اجرای ارزیابی ریسک شغلی و زیست‌محیطی (HIRA) برای فعالیت‌های پرخطر در معدن و فولادسازی را توضیح بده.",
            roleTag = role.ifBlank { "ایمنی و HSE" },
            icon = Icons.Rounded.Security,
            accentColor = Color(0xFFF59E0B),
          ),
        )

      combined.contains("مدیر") || combined.contains("رئیس") || combined.contains("سرپرست") || combined.contains("ستاد") || combined.contains("مالی") || combined.contains("اداری") || combined.contains("منابع") ->
        listOf(
          RoleAiPromptSuggestion(
            id = "mgmt_kpi_$slotLabel",
            title = "شاخص‌های کلیدی عملکرد (KPI) زنجیره ارزش",
            prompt = "مهم‌ترین شاخص‌های KPI مدیریتی برای پایش بهره‌وری، هزینه تمام‌شده و دسترس‌پذیری از معدن تا فولاد و نیروگاه چادرملو چیست؟",
            roleTag = role.ifBlank { "مدیریت و ستاد" },
            icon = Icons.Rounded.QueryStats,
            accentColor = Color(0xFF0EA5E9),
          ),
          RoleAiPromptSuggestion(
            id = "mgmt_esg_$slotLabel",
            title = "انرژی پاک و کاهش کربن در صنایع فولاد",
            prompt = "نقش توسعه نیروگاه‌های خورشیدی در کنار فولادسازی برای کاهش ردپای کربن، مدیریت اوج بار و پایداری تولید چادرملو را تحلیل کن.",
            roleTag = role.ifBlank { "مدیریت و ستاد" },
            icon = Icons.Rounded.Business,
            accentColor = Color(0xFF10B981),
          ),
        )

      else -> generalPersonnelPrompts().mapIndexed { i, p ->
        p.copy(id = "role_gen_${i}_$slotLabel", roleTag = role.ifBlank { "همکار چادرملو" })
      }
    }
  }

  private fun visitorPrompts(): List<RoleAiPromptSuggestion> =
    listOf(
      RoleAiPromptSuggestion(
        id = "vis_overview",
        title = "معرفی جامع شرکت معدنی و صنعتی چادرملو",
        prompt = "به عنوان راهنمای بازدید کننده سازمانی، یک معرفی جامع و جذاب از تاریخچه، جایگاه کچاد در صنعت کشور و زنجیره کامل معدن تا فولاد و انرژی ارائه بده.",
        roleTag = GUEST_ROLE_LABEL,
        icon = Icons.Rounded.Business,
        accentColor = Color(0xFF0EA5E9),
      ),
      RoleAiPromptSuggestion(
        id = "vis_chain",
        title = "زنجیره ارزش: از سنگ‌آهن تا شمش فولادی",
        prompt = "مسیر تبدیل سنگ‌آهن معدن چادرملو به کنسانتره، گندله، آهن اسفنجی (DRI) و شمش فولادی در مجتمع اردکان را به زبان ساده توضیح بده.",
        roleTag = GUEST_ROLE_LABEL,
        icon = Icons.Rounded.Factory,
        accentColor = Color(0xFFF59E0B),
      ),
      RoleAiPromptSuggestion(
        id = "vis_energy",
        title = "نیروگاه‌های خورشیدی و سیکل ترکیبی سرو",
        prompt = "نقش ۴ نیروگاه خورشیدی (۱۳۰ مگاوات) و نیروگاه سیکل ترکیبی سرو (۴۹۲ مگاوات) در تأمین برق پایدار و سبز چادرملو چیست؟",
        roleTag = GUEST_ROLE_LABEL,
        icon = Icons.Rounded.SolarPower,
        accentColor = Color(0xFF10B981),
      ),
      RoleAiPromptSuggestion(
        id = "vis_mining",
        title = "مجتمع معدنی چادرملو کجاست و چه تولید می‌کند؟",
        prompt = "موقعیت جغرافیایی، ویژگی‌های فنی، ظرفیت تولید کنسانتره و آپاتیت در مجتمع معدنی چادرملو (استان یزد) را معرفی کن.",
        roleTag = GUEST_ROLE_LABEL,
        icon = Icons.Rounded.Landscape,
        accentColor = Color(0xFFD97706),
      ),
      RoleAiPromptSuggestion(
        id = "vis_app",
        title = "امکانات عمومی اپلیکیشن چادرملو",
        prompt = "به‌عنوان بازدید کننده سازمانی، به چه بخش‌هایی در سوپر اپلیکیشن چادرملو (مجتمع صنعتی و معدنی، راهنما، دستیار هوش مصنوعی و معرفی شرکت) دسترسی دارم؟",
        roleTag = GUEST_ROLE_LABEL,
        icon = Icons.Rounded.Public,
        accentColor = Color(0xFF8B5CF6),
      ),
      RoleAiPromptSuggestion(
        id = "vis_env",
        title = "مسئولیت اجتماعی و حفاظت از محیط‌زیست",
        prompt = "اقدامات شاخص چادرملو در مدیریت آب، انرژی‌های تجدیدپذیر، بازچرخانی و توسعه پایدار در منطقه کویری یزد و اردکان کدامند؟",
        roleTag = GUEST_ROLE_LABEL,
        icon = Icons.Rounded.HealthAndSafety,
        accentColor = Color(0xFF14B8A6),
      ),
    )

  private fun generalPersonnelPrompts(): List<RoleAiPromptSuggestion> =
    listOf(
      RoleAiPromptSuggestion(
        id = "gen_chain",
        title = "زنجیره گندله‌سازی تا فولادسازی اردکان",
        prompt = "زنجیره تولید کنسانتره تا گندله‌سازی، احیا مستقیم (DRI) و کوره قوس الکتریکی (EAF) چادرملو را همراه با نکات فنی کلیدی توضیح بده.",
        roleTag = "فنی و مهندسی",
        icon = Icons.Rounded.Factory,
        accentColor = Color(0xFF0EA5E9),
      ),
      RoleAiPromptSuggestion(
        id = "gen_kks",
        title = "اصول کدگذاری تجهیزات KKS و CH",
        prompt = "ساختار کدگذاری دوگانه CH/KKS در نیروگاه‌ها و واحدهای صنعتی چادرملو را با یک مثال عملی از تجهیزات شرح بده.",
        roleTag = "فنی و مهندسی",
        icon = Icons.Rounded.PrecisionManufacturing,
        accentColor = Color(0xFF8B5CF6),
      ),
      RoleAiPromptSuggestion(
        id = "gen_terms",
        title = "واژگان SCADA، Lockout، Trip و Turning Gear",
        prompt = "معنی و کاربرد عملی اصطلاحات Turning Gear، Lockout، Trip و SCADA در بهره‌برداری صنعتی را با مثال روشن کن.",
        roleTag = "بهره‌برداری",
        icon = Icons.Rounded.AutoAwesome,
        accentColor = Color(0xFFF59E0B),
      ),
      RoleAiPromptSuggestion(
        id = "gen_support",
        title = "راهنمای سامانه‌های رفاهی و سازمانی",
        prompt = "سامانه‌های رفاهی و سازمانی موجود در اپلیکیشن چادرملو کدامند و چگونه می‌توانم از قابلیت اتوفیل و پورتال استفاده کنم؟",
        roleTag = "خدمات پرسنلی",
        icon = Icons.Rounded.SupportAgent,
        accentColor = Color(0xFF10B981),
      ),
    )
}
