package com.example.data

enum class CardFrameStyle(
  val titleFa: String,
  val titleEn: String,
  val descFa: String,
) {
  QUIZ_BLUE("آبی کوییز", "Quiz Blue", "کارت آبی درخشان با کنتراست سفید و طلایی"),
  SKY_BLUE("آبی آسمانی", "Sky Blue", "کادر آبی آسمانی شفاف و ملایم"),
  NAVY_GOLD("آبی سرمه‌ای طلایی", "Navy & Gold", "سرمه‌ای عمیق با لبه و قاب طلایی"),
  LIGHT_GLASS("شیشه‌ای روشن", "Light Glass", "شیشه بلوری نیمه‌شفاف با درخشش لبه"),
  THEME_MATCH("هماهنگ با تم", "Theme Match", "هم‌رنگ با پالت رنگی انتخاب‌شده"),
}

enum class WeatherEnvironmentMode(
  val titleFa: String,
  val titleEn: String,
  val subtitleFa: String,
) {
  LEAF_FALL("پاییز و برگ‌ریزان", "Leaf Fall", "پس‌زمینه زنده با رقص ملایم برگ‌ها"),
  SUNSHINE("آفتاب و روز روشن", "Sunshine", "پرتوهای آفتاب گرم و درخشان"),
  RAIN_CLOUDY("بارانی و ابری", "Rain & Clouds", "باران لطیف روی شیشه برنامه"),
  WINTER_SNOW("زمستان و برف", "Winter Snow", "بارش دانه برف‌های آرام"),
  MOONLIGHT_NIGHT("مهتاب و شب", "Moonlight Night", "آسمان شبانه با هلال ماه و ستاره"),
  OFF("خاموش (ساده)", "Off", "نمای ساده برای بیشترین تمرکز و ذخیره باتری"),
}

data class GiftCodeReward(
  val code: String,
  val coins: Int,
  val hearts: Int,
  val coffee: Int,
  val xp: Int,
  val titleFa: String,
)

object GiftCodeCatalog {
  private val validCodes =
    listOf(
      GiftCodeReward("NEW", coins = 120, hearts = 3, coffee = 5, xp = 150, titleFa = "هدیه خوش‌آمدگویی نسخه جدید"),
      GiftCodeReward("SARV38", coins = 200, hearts = 5, coffee = 10, xp = 250, titleFa = "جایزه ویژه نیروگاه سرو ۳۸"),
      GiftCodeReward("OMID10", coins = 150, hearts = 4, coffee = 5, xp = 300, titleFa = "پاداش نیروگاه خورشیدی امید"),
      GiftCodeReward("CHADORMALU", coins = 300, hearts = 5, coffee = 10, xp = 450, titleFa = "بسته افتخار خانواده چادرملو"),
    )

  fun findReward(rawCode: String): GiftCodeReward? {
    val clean = rawCode.trim().uppercase()
    return validCodes.firstOrNull { it.code == clean }
  }

  fun sampleHintText(): String = "کدهای فعال نمونه: new • SARV38 • OMID10"
}

object LevelEconomyHelper {
  const val MAX_COFFEE = 10
  const val MAX_ENERGY_DRINK_EXTRA = 15
  const val XP_PER_LEVEL = 2000

  fun levelForXp(totalXp: Int): Int = (totalXp.coerceAtLeast(0) / XP_PER_LEVEL) + 1

  fun xpProgressInLevel(totalXp: Int): Int = totalXp.coerceAtLeast(0) % XP_PER_LEVEL

  /** Incremental recovery schedule: 1, 3, 5, 7, ..., 19 minutes per bar restored on the current day. */
  fun nextRecoveryMinutes(dailyRecoveriesCount: Int): Int =
    (1 + dailyRecoveriesCount.coerceAtLeast(0) * 2).coerceAtMost(19)
}

sealed interface UiCelebrationEvent {
  data class LevelUp(val newLevel: Int) : UiCelebrationEvent
  data class GiftClaimed(val title: String, val coins: Int, val xp: Int) : UiCelebrationEvent
  data class ExamMilestone(val title: String) : UiCelebrationEvent
}
