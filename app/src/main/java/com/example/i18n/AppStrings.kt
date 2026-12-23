package com.example.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.data.AppLanguage
import com.example.data.UserGender

data class AppLocaleContext(
  val language: AppLanguage = AppLanguage.PERSIAN_FORMAL,
  val gender: UserGender = UserGender.UNSPECIFIED,
  val age: Int = 0,
)

val LocalAppLocale = compositionLocalOf { AppLocaleContext() }

/**
 * Resolves trilingual UI copy:
 * 1) Persian Formal
 * 2) Persian Casual (adapts dynamically to user's gender & age when specified; unchanged when UNSPECIFIED or age == 0)
 * 3) English
 */
fun tr(
  ctx: AppLocaleContext,
  formal: String,
  casualNeutral: String = formal,
  en: String = formal,
  casualYoungMale: String? = null,
  casualYoungFemale: String? = null,
  casualAdultMale: String? = null,
  casualAdultFemale: String? = null,
): String =
  when (ctx.language) {
    AppLanguage.PERSIAN_FORMAL -> formal
    AppLanguage.ENGLISH -> en
    AppLanguage.PERSIAN_CASUAL -> {
      val hasGender = ctx.gender != UserGender.UNSPECIFIED
      val hasAge = ctx.age > 0
      if (!hasGender && !hasAge) {
        casualNeutral
      } else {
        val isYoung = hasAge && ctx.age < 30
        when (ctx.gender) {
          UserGender.MALE ->
            if (isYoung) casualYoungMale ?: casualAdultMale ?: casualNeutral
            else casualAdultMale ?: casualNeutral
          UserGender.FEMALE ->
            if (isYoung) casualYoungFemale ?: casualAdultFemale ?: casualNeutral
            else casualAdultFemale ?: casualNeutral
          UserGender.UNSPECIFIED -> casualNeutral
        }
      }
    }
  }

object UiText {
  fun tabHome(c: AppLocaleContext) = tr(c, "خانه", "خونه", "Home")
  fun tabLibrary(c: AppLocaleContext) = tr(c, "کتابخانه", "مرجع فنی", "Library")
  fun tabSystems(c: AppLocaleContext) = tr(c, "سامانه‌ها", "سامانه‌ها", "Systems")
  fun tabProfile(c: AppLocaleContext) = tr(c, "پروفایل", "پروفایلم", "Profile")
  fun tabGuide(c: AppLocaleContext) = tr(c, "راهنما", "راهنمایی", "Guide")
  fun tabSettings(c: AppLocaleContext) = tr(c, "تنظیمات", "دم‌دست تنظیمات", "Settings")
  fun tabAbout(c: AppLocaleContext) = tr(c, "درباره", "درباره‌مون", "About")

  fun welcomeBanner(c: AppLocaleContext, name: String): String {
    val clean = name.ifBlank { if (c.language == AppLanguage.ENGLISH) "Guest" else "دوست عزیز" }
    return tr(
      c,
      formal = "خوش آمدید $clean • مجتمع معدنی و صنعتی چادرملو",
      casualNeutral = "سلام $clean! چه خبر؟ بریم سراغ چادرملو و نیروگاه‌ها!",
      casualYoungMale = "چطوری $clean جان! پایه گشت‌وگذار تو نیروگاه و معدن هستی؟",
      casualYoungFemale = "سلام $clean عزیز! خوش اومدی، بریم بخش‌های خفن چادرملو رو ببینیم!",
      casualAdultMale = "ارادت مهندس $clean! همه‌چیز ردیفه، هر بخش رو بخوای بزن بریم.",
      casualAdultFemale = "سلام خانم مهندس $clean! خوش آمدید، همه‌چیز آماده استفاده شماست.",
      en = "Welcome, $clean • Chadormalu Industrial Complex",
    )
  }

  fun homeSectionsTitle(c: AppLocaleContext) =
    tr(
      c,
      formal = "بخش‌های اصلی شرکت",
      casualNeutral = "اینجا قلب چادرملوئه، کجا رو بگردیم؟",
      casualYoungMale = "داش گلم بزن بریم تو دل مجتمع‌های اصلی!",
      casualYoungFemale = "ببین کدوم بخش اصلی رو دوست داری اول ببینی!",
      en = "Core Company Divisions",
    )

  fun homeSectionsSubtitle(c: AppLocaleContext) =
    tr(
      c,
      formal = "برای مشاهده جزئیات هر مجموعه لمس کنید",
      casualNeutral = "روی هر کارت بزنی کل اطلاعات و تجهیزاتش باز می‌شه",
      en = "Tap any card to explore specifications and subsystems",
    )

  fun settingsTitle(c: AppLocaleContext) =
    tr(c, "استودیوی تنظیمات حرفه‌ای", "استودیو شخصی‌سازی خفن", "Settings Studio")

  fun settingsSubtitle(c: AppLocaleContext) =
    tr(c, "پوسته، هوش مصنوعی، صدا، زبان و اشتراک‌گذاری", "هر چی دوست داری همین‌جا تنظیم کن", "Theme, AI, Audio, Language & Sharing")

  fun aiStudioTitle(c: AppLocaleContext) =
    tr(c, "استودیوی هوش مصنوعی چادرملو", "دستیار باهوش چادرملو", "Chadormalu AI Studio")

  fun aiStudioSubtitle(c: AppLocaleContext) =
    tr(c, "دستیار هوشمند Google Gemini با تمام مدل‌ها و گوینده صوتی", "هر چی درباره تجهیزات و نیروگاه بپرسی هستم!", "Google Gemini Assistant (All Models) with Cloud TTS")

  fun superAppTitle(c: AppLocaleContext) =
    tr(
      c,
      formal = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو",
      casualNeutral = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو",
      en = "Chadormalu Mining & Industrial Super App",
    )
}
