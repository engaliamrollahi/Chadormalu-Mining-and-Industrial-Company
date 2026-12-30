package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class PanoramaCategory(val labelFa: String) {
  ALL("همه نماها"),
  MINING("معدن روباز"),
  PROCESSING("فراوری و کنسانتره"),
  PELLETIZING_DRI("گندله و احیا"),
  STEELMAKING("فولادسازی"),
}

/**
 * نقطه تعاملی روی تصویر پانوراما با مختصات نرمال‌شده (0f..1f)
 */
data class PanoramaHotspot(
  val id: String,
  val titleFa: String,
  val specBadgeFa: String,
  val summaryFa: String,
  val xFraction: Float,
  val yFraction: Float,
)

/**
 * صحنه تور مجازی پانوراما برای گالری تعاملی معدن تا فولادسازی چادرملو
 */
data class PanoramaScene(
  val id: String,
  val titleFa: String,
  val subtitleFa: String,
  val category: PanoramaCategory,
  @DrawableRes val imageRes: Int,
  val locationFa: String,
  val coordinatesFa: String,
  val altitudeFa: String,
  val descriptionFa: String,
  val hotspots: List<PanoramaHotspot>,
  val isConceptualIllustration: Boolean = true,
)

object VirtualTourCatalog {

  const val HONEST_MEDIA_NOTE_FA =
    "تصاویر این گالری، تصویرسازی پانورامای مفهومی (Illustrative Panorama) جهت آموزش بصری فرآیند معدن تا فولاد هستند و عکس رسمی یا هوایی شرکت محسوب نمی‌شوند."

  val scenes: List<PanoramaScene> =
    listOf(
      PanoramaScene(
        id = "pano_open_pit_mine",
        titleFa = "معدن روباز سنگ‌آهن چادرملو",
        subtitleFa = "پله‌های استخراج، شاول‌ها و مسیر دامپتراک‌های غول‌پیکر",
        category = PanoramaCategory.MINING,
        imageRes = R.drawable.img_panorama_open_pit_mine_1798647970488,
        locationFa = "۱۸۰ کیلومتری شمال شرقی یزد (منطقه ساغند)",
        coordinatesFa = "۳۲.۳۲۵° N ، ۵۵.۵۰۲° E",
        altitudeFa = "حدود ۱,۴۱۰ متر از سطح دریا",
        descriptionFa =
          "نمای پانورامای پله‌های استخراج روباز سنگ‌آهن مگنتیت و هماتیت؛ شامل مسیرهای رفت‌وبرگشت دامپتراک، سکوهای بارگیری شاول و بخش سنگ‌شکن اولیه.",
        hotspots =
          listOf(
            PanoramaHotspot(
              id = "mine_benches",
              titleFa = "پله‌های استخراج روباز",
              specBadgeFa = "ارتفاع پله ۱۲ تا ۱۵ متر",
              summaryFa = "طراحی هندسی پله‌ها جهت پایداری شیب دیواره و حرکت ایمن ماشین‌آلات حفاری و انفجار.",
              xFraction = 0.28f,
              yFraction = 0.42f,
            ),
            PanoramaHotspot(
              id = "mine_haul_trucks",
              titleFa = "ناوگان حمل دامپتراک",
              specBadgeFa = "ظرفیت بالا (معدنی)",
              summaryFa = "انتقال مداوم سنگ‌آهن از سینه کار استخراج به دهانه سنگ‌شکن‌های اولیه و دپوی کم‌عیار.",
              xFraction = 0.56f,
              yFraction = 0.64f,
            ),
            PanoramaHotspot(
              id = "mine_crusher",
              titleFa = "سنگ‌شکن اولیه و نوار نقاله",
              specBadgeFa = "تغذیه خطوط فراوری",
              summaryFa = "خردایش اولیه سنگ‌های استخراج‌شده و ارسال پیوسته توسط نوار نقاله‌های طولی به کارخانه کنسانتره‌سازی.",
              xFraction = 0.78f,
              yFraction = 0.36f,
            ),
          ),
      ),
      PanoramaScene(
        id = "pano_concentrator_plant",
        titleFa = "کارخانه کنسانتره‌سازی و فراوری",
        subtitleFa = "خطوط آسیاب، جداکننده‌های مغناطیسی و تیکنرهای بازیابی آب",
        category = PanoramaCategory.PROCESSING,
        imageRes = R.drawable.img_panorama_concentrator_plant_1798647970323,
        locationFa = "مجتمع معدنی چادرملو — واحد فراوری",
        coordinatesFa = "۳۲.۳۲۷° N ، ۵۵.۵۱۲° E",
        altitudeFa = "حدود ۱,۴۳۵ متر از سطح دریا",
        descriptionFa =
          "نمای پانورامای ۵ خط کارخانه کنسانتره‌سازی با هدف ارتقای عیار سنگ‌آهن، فیلتراسیون کنسانتره، بازیابی آب در تیکنرها و بارگیری ریلی.",
        hotspots =
          listOf(
            PanoramaHotspot(
              id = "conc_mills",
              titleFa = "سالن آسیاب‌های نیمه‌خودشکن و گلوله‌ای",
              specBadgeFa = "۵ خط تولید فعال",
              summaryFa = "نرم‌کردن سنگ‌آهن خردشده تا اندازه مش موردنیاز جهت آزادسازی کامل کانی‌های آهن‌دار.",
              xFraction = 0.24f,
              yFraction = 0.44f,
            ),
            PanoramaHotspot(
              id = "conc_thickeners",
              titleFa = "تیکنرها و حوضچه بازچرخانی آب",
              specBadgeFa = "کاهش مصرف آب کویری",
              summaryFa = "ته‌نشینی باطله و بازگرداندن بخش عمده آب فرآیندی به چرخه فراوری برای پایداری محیطی در اقلیم خشک یزد.",
              xFraction = 0.54f,
              yFraction = 0.60f,
            ),
            PanoramaHotspot(
              id = "conc_conveyor",
              titleFa = "گالری نوار نقاله و بارگیری ریلی",
              specBadgeFa = "حمل به اردکان",
              summaryFa = "ذخیره‌سازی و ارسال کنسانتره خشک‌شده توسط واگن‌های راه‌آهن به مجتمع صنعتی اردکان و فولادسازی‌های کشور.",
              xFraction = 0.79f,
              yFraction = 0.40f,
            ),
          ),
      ),
      PanoramaScene(
        id = "pano_pelletizing_dri",
        titleFa = "مجتمع گندله‌سازی و احیا مستقیم (اردکان)",
        subtitleFa = "تبدیل کنسانتره به گندله پخته و برج احیا مستقیم میدریکس",
        category = PanoramaCategory.PELLETIZING_DRI,
        imageRes = R.drawable.img_panorama_pelletizing_dri_1798647969723,
        locationFa = "مجتمع صنعتی چادرملو — کیلومتر ۲۵ جاده اردکان به نائین",
        coordinatesFa = "۳۲.۳۸۶° N ، ۵۳.۸۸۵° E",
        altitudeFa = "حدود ۱,۰۵۰ متر از سطح دریا",
        descriptionFa =
          "پانورامای واحدهای گندله‌سازی (ظرفیت اسمی ۳.۴ میلیون تن) در کنار برج احیا مستقیم (DRI) و سیلوهای نگهداری آهن اسفنجی.",
        hotspots =
          listOf(
            PanoramaHotspot(
              id = "dri_tower",
              titleFa = "برج کوره احیا مستقیم (Midrex)",
              specBadgeFa = "۱.۵۵ میلیون تن/سال",
              summaryFa = "حذف اکسیژن از گندله سنگ‌آهن با گاز احیایی در دمای کنترل‌شده جهت تولید آهن اسفنجی با عیار متالیزاسیون بالا.",
              xFraction = 0.34f,
              yFraction = 0.30f,
            ),
            PanoramaHotspot(
              id = "pellet_kiln",
              titleFa = "کوره پخت گندله و فیلتراسیون غبار",
              specBadgeFa = "۳.۴ میلیون تن/سال",
              summaryFa = "پخت حرارتی گندله خام برای کسب استحکام فشاری مناسب و کنترل آلاینده‌های خروجی با بگ‌فیلتر و الکتروفیلتر.",
              xFraction = 0.62f,
              yFraction = 0.48f,
            ),
            PanoramaHotspot(
              id = "dri_silos",
              titleFa = "سیلوها و مسیر انتقال به فولادسازی",
              specBadgeFa = "تغذیه مستقیم",
              summaryFa = "ذخیره‌سازی ایمن آهن اسفنجی و انتقال سریع به سبد کوره قوس الکتریکی برای کاهش اتلاف حرارتی و مصرف انرژی.",
              xFraction = 0.80f,
              yFraction = 0.60f,
            ),
          ),
      ),
      PanoramaScene(
        id = "pano_eaf_steelmaking",
        titleFa = "کارخانه فولادسازی اردکان",
        subtitleFa = "کوره قوس الکتریکی (EAF)، ریخته‌گری مداوم و پست برق فشارقوی",
        category = PanoramaCategory.STEELMAKING,
        imageRes = R.drawable.img_panorama_eaf_steelmaking_1798647971317,
        locationFa = "مجتمع صنعتی چادرملو — واحد فولادسازی ارفع/سرمد/چادرملو (اردکان)",
        coordinatesFa = "۳۲.۳۸۹° N ، ۵۳.۸۸۹° E",
        altitudeFa = "حدود ۱,۰۵۵ متر از سطح دریا",
        descriptionFa =
          "نمای پانورامای سالن اصلی ذوب قوس الکتریکی، بخش تصفیه ثانویه (LF)، ریخته‌گری مداوم شمش (CCM) و زیرساخت تأمین برق مجتمع.",
        hotspots =
          listOf(
            PanoramaHotspot(
              id = "eaf_furnace",
              titleFa = "سالن کوره قوس الکتریکی (EAF)",
              specBadgeFa = "ذوب ۱ میلیون تن شمش",
              summaryFa = "ذوب آهن اسفنجی و قراضه با قوس الکتریکی قدرتمند و کنترل خودکار افزودنی‌ها و اکسیژن‌دهی.",
              xFraction = 0.30f,
              yFraction = 0.45f,
            ),
            PanoramaHotspot(
              id = "eaf_substation",
              titleFa = "پست برق و ترانسفورماتورهای کوره",
              specBadgeFa = "تغذیه از سیکل ترکیبی",
              summaryFa = "تأمین برق پایدار از شبکه مجتمع نیروگاهی جهت کاهش نوسان ولتاژ و بهینه‌سازی مصرف انرژی در اوج بار.",
              xFraction = 0.57f,
              yFraction = 0.54f,
            ),
            PanoramaHotspot(
              id = "eaf_ccm",
              titleFa = "ریخته‌گری مداوم و محوطه شمش (CCM)",
              specBadgeFa = "تولید بیلت و بلوم",
              summaryFa = "تبدیل فولاد مذاب به شمش‌های استاندارد ساختمانی و صنعتی با برش دقیق و نشانه‌گذاری دسته‌ای.",
              xFraction = 0.80f,
              yFraction = 0.62f,
            ),
          ),
      ),
    )

  fun findById(id: String): PanoramaScene =
    scenes.firstOrNull { it.id == id } ?: scenes.first()

  fun filterByCategory(category: PanoramaCategory): List<PanoramaScene> =
    if (category == PanoramaCategory.ALL) scenes
    else scenes.filter { it.category == category }
}
