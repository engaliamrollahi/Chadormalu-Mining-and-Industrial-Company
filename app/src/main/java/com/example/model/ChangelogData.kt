package com.example.model

import com.example.BuildConfig
import com.example.util.JalaliCalendarHelper
import java.util.Calendar
import java.util.Locale

data class ChangelogReleaseEntry(
  val versionNumber: Int,
  val versionLabel: String,
  val jalaliDate: String,
  val gregorianDate: String,
  val headlineFa: String,
  val headlineEn: String,
  val highlightsFa: List<String>,
)

data class ChangelogGroupSummary(
  val groupIndex: Int,
  val rangeTitleFa: String,
  val rangeTitleEn: String,
  val shortSummaryFa: String,
  val entries: List<ChangelogReleaseEntry>,
)

object ChangelogRepository {

  private fun toPersianDigits(raw: String): String {
    val faDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
      if (ch in '0'..'9') sb.append(faDigits[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
  }

  private fun buildAutoCurrentRelease(
    versionCode: Int,
    versionName: String,
  ): ChangelogReleaseEntry {
    val cal = Calendar.getInstance()
    val gregorian =
      String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
      )
    val jalali = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted())
    val faVer = toPersianDigits(versionName)
    val courseCount = toPersianDigits(TrainingPdfCoursesRepository.courses.size.toString())
    val glossaryCount = toPersianDigits(PowerPlantGlossary.terms.size.toString())
    return ChangelogReleaseEntry(
      versionNumber = versionCode,
      versionLabel = versionName,
      jalaliDate = jalali,
      gregorianDate = gregorian,
      headlineFa = "انتشار رسمی نسخه $faVer سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو",
      headlineEn = "Official Release $versionName of Chadormalu Super App",
      highlightsFa =
        listOf(
          "سیستم سراسری ۱۰ سطح گرافیکی (بسیار پایین تا حداکثر) همگام با موتور OpenGL ES 3D و افکت‌های برنامه شامل مقیاس‌دهی واقعی وضوح رندر EGL، اندازه بافت، فیلتر ناهمسانگرد، تراکم شبکه زمین، AO، بازتاب آسمان و فاصله مه",
          "بنچمارک واقعی گرافیک در اولین اجرا با رندر صحنه سه‌بعدی کنترل‌شده (گرم‌کردن ۱۲ فریم + نمونه‌برداری تا ۵۴ فریم، محاسبه avg FPS/p95/SD)، محافظت حافظه کم و دما (Thermal)، لغوپذیری و ذخیره نتیجه در DataStore",
          "ارتقای کیفیت مدل‌های رویه‌ای مهندس HSE (مفاصل استوانه‌ای/کروی، کلاه ایمنی چراغ‌دار، کمربند ابزار و جلیقه شب‌نما)، خودروی گشت ۴×۴ (فندر، پله رکاب، رینگ پره‌دار و فنربندی) و ساختمان‌ها/پنل‌های خورشیدی دوگانه",
          "ایجاد پروژه مستقل Unity 6 LTS (6000.0.45f1) + URP در پوشه unity_project/ با صحنه واقعی سه‌بعدی PoC (زمین، ۶ پنل خورشیدی، ۱ ساختمان صنعتی، کاراکتر مهندس، دوربین سوم‌شخص، نور خورشید و سایه لحظه‌ای)",
          "پیاده‌سازی پل ارتباطی ایزوله اندروید (WalkthroughBridgeModels، UnityBridgeCallback، UnityRuntimeBridge، WalkthroughLauncher و UnityWalkthroughActivity در پردازش :unity) بدون تغییر در ناوبری فعلی و با گزارش صادقانه وضعیت نبود unityLibrary",
          "تولید خط لوله ماژولار نیروگاه خورشیدی (۱۰ مدل glTF 2.0 .glb معتبر + ۱۸ بافت PBR با مجوز CC0-1.0 خارج از APK) به همراه اسکریپت‌های چیدمان Unity URP، تنظیمات ASTC موبایل، فهرست صادقانه منشأ دارایی‌ها و تست واحد GlbGltfLoader",
          "پیاده‌سازی کنترل سوم‌شخص لمسی، دوربین ضدبرخورد با حساسیت قابل تنظیم، چارچوب تعامل IInteractable با تجهیزات (داده آزمایشی DEMO DATA)، خودروی خدماتی با خروج امن، گسترش سازگار پل JSON نسخه ۱ و گزارش تست پذیرش در نسخه ۷۳.۰",
          "بازسازی بافت‌های PBR بیابانی و آسفالت، کالیبراسیون ۱۴ ماده فیزیکی URP، کنترل انتخابی نور/سایه/IBL/ACES/AA/گردوغبار و ابزار ثبت ۴ زاویه ثابت قبل/بعد به همراه گزارش صادقانه نبود اسکرین‌شات Unity در نسخه ۷۴.۰",
          "بنچمارک مبتنی بر شواهد صحنه واقعی Unity (`UnitySceneBenchmarkRunner`)، یکسان‌سازی ۱۰ سطح گرافیک (`UnityGraphicsPresets` ↔ `GraphicsPresetCatalog`)، کنترلر تطبیقی با هیسترزیس/تاخیر، برچسب صادقانه تایمر GPU (`UNAVAILABLE` در صورت عدم پشتیبانی) و تفکیک کامل سطح پیشنهادی، انتخابی و فعال در نسخه ۷۵.۰",
          "ممیزی انتشار و کنترل کیفیت مستقل نسخه ۷۶.۰: رفع خطای بحرانی دسترسی همزمان DataStore بین پردازش `:unity` و پردازش اصلی (انتقال نتیجه بنچمارک و سطح فعال با Intent extras)، ارسال مدت‌زمان/تعداد فریم واقعی بنچمارک، اتصال `QualityTierApplier`/`AdaptiveQualityGovernor`/`UnitySceneBenchmarkRunner` در صحنه نیروگاه، رفع فراخوانی تکراری `pause`، پاک‌سازی `&amp;` و انتشار گزارش مستند `RELEASE_QA_REPORT_v76.md`",
          "فاز ۸ — ممیزی بحرانی یکپارچه‌سازی Unity (نسخه ۷۷.۰): افزودن `com.unity.cloud.gltfast: 6.14.1` به `Packages/manifest.json`، حذف fallback خاموش به مکعب‌های اولیه در حالت تولید، ذخیره‌سازی پایدار `TerrainData`، اتصال کامل تمام رویدادهای `AndroidBridgeReceiver` در `SolarPlantGameplayBootstrap`، جلوگیری از تزریق خودکار `PocBootstrap` روی صحنه نیروگاه، تغییر خروجی `BuildAndroidExport.cs` به `ChadormaluSolarPlant.unity` همراه با اعتبارسنجی پیش از ساخت، سازگاری `UnityRuntimeBridge` با `UnityPlayerForActivityOrService` یونیتی ۶ و گزارش کامل `PHASE8_UNITY_AUDIT_REPORT_v77.md`",
          "بازطراحی پروفایل دیجیتال و منوی شیشه‌ای سه‌خطی ۳×۳ (نسخه ۷۸.۰): انتقال «سامانه‌ها»، «نمای سه‌بعدی» و «پورتال» به ردیف دوم منوی سه‌خطی دقیقاً زیر «پروفایل» با قفل مهمان واقعی، اندازه‌بندی خودکار `BoxWithConstraints` برای جاشدن کامل هر ۹ کادر مربعی در یک صفحه بدون اسکرول با حفظ ظاهر و تم فعلی، بازطراحی صفحه پروفایل (کارت هویت گرادیانی با مونوگرام، حلقه پیشرفت انیمیشنی، شبکه KPI ۲×۲ و آکاردئون‌های پیش‌فرض‌بسته)، رفع خطای اندازه هدف لمسی دکمه TTS و ثبت صادقانه نبود Unity Editor/Android Build Support/NDK در این محیط برای فاز ۹",
          "رفع خطای بحرانی کرش بنچمارک گرافیک در نسخه ۷۹.۰: انتقال فراخوانی‌های `onProgress` و `onFinished` از ترد پس‌زمینه `GLThread` به ترد اصلی اندروید (`Handler(Looper.getMainLooper())`) همراه با محافظت `rememberUpdatedState` و `AtomicBoolean` در `GraphicsBenchmarkOverlay` و اجرای ایمن `Toast` داخل `runOnUiThread` در `MainActivity`",
          "ارتقای تخصصی پروفایل کاربر در نسخه ۸۰.۰: تفکیک کامل حوزه «معدنی» و «صنعتی» (شامل فولادسازی ارفع/چادرملو/غدیر/سرمد، گندله‌سازی، احیا مستقیم، نیروگاه سیکل ترکیبی سرو، خورشیدی امید/پرتو/بهاباد/خضرآباد و بخش‌های معدن)، افزودن ۸۲ عنوان سمت در ۵ گروه (مدیران، مهندسان، بهره‌برداری و نت، اداری، خدمات و حراست) با جستجوی فوری و نمایش دو کادر مجزای «سمت اول» و «سمت دوم» زیر هم کنار نام کاربر",
          "بازطراحی یکپارچه کارت هویت پرسنل در نسخه ۸۱.۰: تفکیک رسمی دو سمت سازمانی مهندس علی امراللهی (سمت اول: «مدیر نیروگاه خورشیدی» در «نیروگاه - خورشیدی»، سمت دوم: «توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو» با مهاجرت خودکار نشست‌های قبلی)، طراحی شکیل و تمام‌عرض کادرهای سمت، و ادغام کامل حساب گوگل، همگام‌سازی ابری، OTP و Google Play Games درون همان کارت هویت پرسنل",
          "بازطراحی جذاب و بدون فضای خالی صفحه اول در نسخه ۸۲.۰: بنر خوش‌آمدگویی مدیریتی با نشان چادرملو، نام و سمت‌های کاربر و نوار ۴ ستونه ظرفیت تولید (۱۰+ م.ت کنسانتره، ۳.۴ م.ت گندله، ۱ م.ت فولاد، ۵۰۲+ MW انرژی)، کارت‌های عریض مجتمع صنعتی و معدنی، شبکه متقارن ۲×۲ عکس‌محور واحدهای شاخص (سیکل ترکیبی سرو، خورشیدی، گندله/احیا، فولادسازی)، بنر هوش مصنوعی جمنای، شبکه ۲×۲ دسترسی سریع (با قفل مهمان واقعی) و نوار ۳ ستونه راهنما/تنظیمات/درباره",
          "صفحه اصلی کاملاً بدون اسکرول + بنر خوش‌آمد محوشونده + موتور TTS آفلاین/آنلاین (نسخه ۸۳.۰): چیدمان وزنی تمام‌صفحه بدون هیچ اسکرول و کادر خالی، نمایش بنر خوش‌آمد فقط با اسم و فامیل و سمت پرسنل که پس از ۵ ثانیه به‌نرمی محو می‌شود، خواندن نام کامل و سمت(ها) در پیام صوتی خوش‌آمد، و افزودن موتور گوینده آفلاین اندروید (بدون اینترنت و فیلترشکن) همراه با کلید تغییر آنلاین ↔ آفلاین در تنظیمات",
          "پوشه `3D View Source` و بروزرسانی درون‌برنامه‌ای محتوای ۳D از گیت‌هاب (نسخه ۸۴.۰): ایجاد پوشه مرتب `3D View Source` در ریشه مخزن شامل ۱۰ مدل GLB، ۱۸ بافت PBR، نقشه `worlds_index.json`، مستندات و `manifest.json` با هش SHA-256، به همراه سیستم امن بروزرسانی درون‌برنامه‌ای (مجزا از گوگل‌پلی، صرفاً داده‌های ۳D بدون کد اجرایی) با دسترسی از تنظیمات و نمای سه‌بعدی",
          "بازطراحی کشویی و پاک‌سازی صفحه اصلی (نسخه ۸۵.۰): حذف کامل بخش‌ها از کادر استودیو جمنای تا پایین، حفظ فقط بنر خوش‌آمد محوشونده و دو کارت صنعتی/معدنی بدون اسکرول، و پیاده‌سازی بازشدن کشویی درجا (صنعت ← نیروگاه‌ها ← خورشیدی ← ۴ سایت ← مشخصات و گالری تصاویر عمومی / معدن ← ۴ بخش) با نوار مسیر و دکمه بازگشت",
          "اصلاح کامل منابع و ارجاعات علمی در نسخه ۸۶.۰: حذف تمامی نام‌ها، کدهای اسناد و کتابچه‌های اختصاصی شرکت‌های ثالث از کل برنامه، دوره‌های آموزشی، داده‌های JSON و شناسه‌های کد، و جایگزینی منابع با وب‌سایت‌ها و مقالات عمومی فارسی و بین‌المللی (siemens-energy.com، isa.org، vgbe.energy، civilica.com، sid.ir، kordizade.com و ahanmadan.com)",
          "بسته‌های صوتی جداگانه (DLC) فارسی و انگلیسی از گیت‌هاب (نسخه ۸۷.۰): ایجاد پوشه `Voice Packs/` در ریشه مخزن شامل ساختار ۴ لهجه (`fa-IR`، `en-US`، `en-GB`، `en-IN`)، `manifest.json` با هش SHA-256 و راهنمای آپلود، همراه با مدیر دانلود درون‌برنامه‌ای امن (داده صوتی بدون فایل اجرایی APK، سازگار با گوگل‌پلی) و دکمه نصب صدای سیستم گوشی",
          "مرکز یکپارچه بسته‌های DLC با همگام‌سازی تفاضلی (نسخه ۸۸.۰): ایجاد پوشه `dlc/` در ریشه مخزن شامل ۴ ماژول داده (`exam`، `library`، `walkthrough_3d/source` و `voice_packs` — مجموعاً ۶۶ فایل با هش SHA-256) همراه با `DlcHubManager` و `DlcHubDialog` در تنظیمات؛ کاملاً بدون فایل اجرایی APK مطابق سیاست DCL گوگل‌پلی",
          "اصلاح کامل گوینده آنلاین/آفلاین + ارتقای منوی سه‌خطی + مرتب‌سازی پوشه‌های گیت‌هاب (نسخه ۸۹.۰): افزودن دکمه‌های `DLC Manager` و `خروج` به منوی سه‌خطی، انتقال کامل `3D View Source` و `Voice Packs` به داخل `dlc/` و گزارش‌های ممیزی به `docs/reports/`، نوشتن راهنمای ۰ تا ۱۰۰ `Readme.MD` داخل تمام پوشه‌ها، بازگرداندن پیش‌فرض گوینده آنلاین با تلاش مجدد بدون `languageCode` و تشخیص خودکار WAV/OGG/MP3/PCM و رفع باگ اجرای آفلاین `TextToSpeech` روی ترد اصلی اندروید",
          "نمودارهای تعاملی تولید سالانه، تور مجازی پانوراما و اخبار آنلاین چادرملو (نسخه ۹۰.۰): افزودن صفحه نمودارهای تعاملی تولید ۱۳۹۸ تا ۱۴۰۴ (ستونی با خط ظرفیت اسمی، روند چندسری و حلقه سهم زنجیره معدن تا فولاد)، گالری تور مجازی پانوراما با حرکت خودکار/Pinch-Zoom و نقاط تعاملی تجهیزات (تصویرسازی مفهومی شفاف)، و بخش اخبار و اطلاعیه‌های آنلاین متصل به `dlc/news/news_feed.json` با کش آفلاین، بدون تغییر در صفحه اصلی بدون اسکرول",
          "تغییر نام «درباره» به «درباره توسعه دهنده» + انتقال بخش‌ها و ایجاد بخش «آپدیت» در منوی سه‌خطی (نسخه ۹۱.۰): انتقال ۹ بخش (قوانین و مقررات، سوالات متداول، تشکر ویژه، درباره شرکت، منابع، ویژگی‌ها، دسترسی‌ها و حریم خصوصی، دستگاه‌های متصل و مرکز آپدیت و بروزرسانی) به شبکه متقارن ۳×۶ در منوی سه‌خطی با حفظ دقیق آیکون اصلی هر بخش، تمرکز کامل آپدیت گیت‌هاب/گوگل‌پلی/فروشگاه‌ها/تاریخچه تغییرات در `AppUpdatesScreen` و خلوت‌سازی صفحه «درباره توسعه دهنده»",
          "تشخیص خودکار جنسیت از نام پرسنل، بازطراحی استودیوی هوش مصنوعی مبتنی بر سمت و یکپارچه‌سازی رنگارنگ صفحات سامانه/پورتال/راهنما/تنظیمات + خلوت‌سازی نمای سه‌بعدی (نسخه ۹۲.۰): تشخیص خودکار جنسیت هنگام ورود و ویرایش نام، یکسان‌سازی کاربر مهمان با «بازدید کننده سازمانی»، شخصی‌سازی سوالات هوش مصنوعی بر اساس سمت اول و دوم، حذف کادر متنی بالای سامانه‌ها، هماهنگی تمام کارت‌ها با تنظیمات ظاهر و آیکون‌های گرادیانی رنگی و جمع‌کردن ابزارهای نمای سه‌بعدی در کشوی تاشوی «ابزارها»",
          "مقیاس واقعی پیمایش سه‌بعدی بر اساس گوگل‌مپ (نسخه ۹۳.۰): بزرگ‌سازی هوشمند ۵ نقشه سه‌بعدی به مقیاس واقعی کیلومتری (کل مجتمع ۴.۴×۳.۹ km، معدن ۲.۶×۲.۳ km، خورشیدی امید ۱.۵×۱.۳ km، سرو ۱.۲×۱.۱ km و پست ۴۰۰kV حدود ۸۸۰×۸۸۰ m) با افزایش ۲.۱ تا ۲.۶ برابری فاصله بین ساختمان‌ها، تنظیم خودکار زوم کاشی ماهواره‌ای Web Mercator (z14 تا z16)، همگام‌سازی برد دید/مه/دوربین هوایی/مینی‌مپ رادار و سرعت حرکت خودرو و پرسنل",
          "بازطراحی صفحه اصلی با کارت‌های دسترسی سریع مدرن، انیمیشن‌های فنری نرم و پالت هویت سازمانی چادرملو (نسخه ۹۴.۰): افزودن پالت پیش‌فرض CHADORMALU_IDENTITY (#1D5B8C / #E5A93B / #2EA8E0)، نوار ظرفیت‌های کلیدی گروه و ۴ کارت دسترسی سریع مدرن با قفل واقعی برای «بازدید کننده سازمانی»",
          "یکسان‌سازی و فشرده‌سازی منوی سه‌خطی یک‌صفحه بدون اسکرول (نسخه ۹۵.۰): تبدیل «DLC Manager» و «خروج» به کاشی‌های شیشه‌ای هم‌شکل داخل شبکه ۳ ستونه (۲۰ کاشی در ۷ ردیف) و اندازه‌بندی پویا با BoxWithConstraints تا تمام آیکون‌ها در یک صفحه بدون نیاز به اسکرول جا شوند",
          "اصلاح App Check هوش مصنوعی و افزودن نمایشگر توکن + تایمر ریست، سبک کادر سراسری «شیشه‌ای» و «آبی کوییز»، منوی ۴×۷ (۲۸ کاشی)، آموزش صفر تا صد مبتدی، ارسال مستقیم ۳ فرمتی، ادغام آپدیت گوگل‌پلی و گیت‌هاب و لینک‌دار کردن ۲۰ منبع (نسخه ۹۶.۰)",
          "افزودن ۳ موتور گرافیکی (OpenGL پیش‌فرض، Unity 2022–2026 و Unreal Engine 4/5/6) همراه با پوشه داده dlc/graphic_engine/ در DLC Manager برای دانلود انتخابی هر نسخه و رفع خطای انتشار Play Console با ارتقای versionCode به ۹۷ (نسخه ۹۷.۰)",
          "انتقال unity_project/ به dlc/graphic_engine/unity/2026/، ساخت نسخه‌های منطبق یونیتی برای 2022 تا 2025، افزودن پوشه renders/ و اسکریپت sync_manifest.py و اعمال واقعی پروفایل‌های دانلودشده گرافیک روی موتور OpenGL ES نمای سه‌بعدی (نسخه ۹۸.۰)",
          "دریافت اختیاری آزمون و پیمایش ۳بعدی از DLC با نشانگر دانلود روی آیکون‌های منو، سطح‌بندی ۴گانه آزمون (مبتدی تا خیلی سخت)، صفحات تمام‌صفحه سوالات متداول و قوانین، گروه‌بندی منظم منوی ۴×۷، افزودن حالت کنتراست بالا و اصلاح خوانایی متن‌ها در تمام تم‌ها (نسخه ۹۹.۰)",
        ),
    )
  }

  private val staticReleases: List<ChangelogReleaseEntry> =
    listOf(
      ChangelogReleaseEntry(
        versionNumber = 99,
        versionLabel = "99.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2027-01-01",
        headlineFa = "دریافت اختیاری آزمون و ۳بعدی از DLC، ۴ سطح آزمون، صفحات مستقل FAQ و قوانین، منوی مرتب‌شده و کنتراست بالا",
        headlineEn = "DLC-Gated Exam & 3D, 4-Level Exam Tiers, Dedicated FAQ/Rules Screens, Grouped Menu & High Contrast Mode",
        highlightsFa =
          listOf(
            "مسدودسازی دسترسی پیش‌فرض به **آزمون تخصصی** و **پیمایش زنده ۳بعدی** تا زمان دانلود از **DLC Manager** (`DlcRequiredGateCard`) و درج نشانگر دانلود روی آیکون‌های نیازمند دانلود در منوی اصلی",
            "تقسیم کامل بانک ۱۰۰۰ سوالی آزمون (تستی و تشریحی) به **۴ سطح مشخص**: **مبتدی**، **متوسط**، **سخت** و **خیلی سخت** با شمارش زنده سوالات هر سطح",
            "بازطراحی کامل **سوالات متداول** و **قوانین** به‌صورت دو صفحه مستقل تمام‌صفحه (`AppRoute.Faq` و `AppRoute.Rules`) با جستجو، فیلتر دسته‌بندی و بدون افتادن روی صفحه اصلی",
            "مرتب‌سازی و دسته‌بندی موضوعی تمام ۲۸ آیکون منوی ۴×۷ بدون اسکرول، افزودن **حالت کنتراست بالا** در تنظیمات و ارتقای خوانایی متن‌ها در تمام تم‌ها و سبک‌های کادر",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 98,
        versionLabel = "98.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2027-01-01",
        headlineFa = "انتقال unity_project به dlc/graphic_engine/unity/2026، تبدیل برای 2022–2025 و اعمال واقعی پروفایل‌های DLC",
        headlineEn = "Moved unity_project to dlc/graphic_engine/unity/2026, Converted 2022–2025 Variants & Applied Live DLC Profiles",
        highlightsFa =
          listOf(
            "انتقال کامل پوشه `unity_project/` از ریشه مخزن به **`dlc/graphic_engine/unity/2026/unity_project/`** (`6000.3.0f1` / URP `17.3.0`) و به‌روزرسانی `unity_project.zip`",
            "تولید و سازگار کردن پروژه‌های مجزای یونیتی برای تمام سال‌های **2022** (`2022.1.24f1` / URP `13.1.9`)، **2023** (`2023.2.20f1` / URP `16.0.6`)، **2024** (`6000.0.45f1` / URP `17.0.3`) و **2025** (`6000.1.0f1` / URP `17.1.0`) داخل پوشه سال خودشان",
            "ایجاد پوشه **`renders/`** و `renders_index.json` داخل تمام پوشه‌های Unity و Unreal به همراه اسکریپت `dlc/graphic_engine/sync_manifest.py` برای به‌روزرسانی سریع هش‌های `SHA-256` (۵۴ فایل داده ایمن در `dlc/manifest.json`، بدون نمایه کردن فایل‌های اجرایی یا `.cs`)",
            "افزودن **`GraphicsProfileApplier`** برای اعمال واقعی پارامترهای رندر (وضوح، سایه، مه، AO، فیلتر ناهمسانگرد، بازتاب، نرخ فریم) و بارگذاری خودکار مدل‌های `.glb` داخل پوشه `renders/` پس از دانلود کاربر از `DLC Manager`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 97,
        versionLabel = "97.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2027-01-01",
        headlineFa = "افزودن ۳ موتور گرافیکی (OpenGL، Unity 2022–2026 و Unreal Engine 4/5/6) و پوشه graphic_engine در DLC Manager",
        headlineEn = "Added 3 Graphics Engines (OpenGL, Unity 2022–2026 & Unreal Engine 4/5/6) with DLC graphic_engine Folder",
        highlightsFa =
          listOf(
            "افزودن انتخابگر ۳ موتور گرافیکی در تنظیمات گرافیک: **OpenGL ES** (پیش‌فرض و بومی داخل برنامه)، **Unity** (نسخه‌های سالانه **۲۰۲۲ تا ۲۰۲۶**) و **Unreal Engine** (**UE 4**، **UE 5** و **UE 6** مشتق‌شده از پروفایل‌های یونیتی)",
            "ایجاد پوشه امن و منطبق با سیاست گوگل‌پلی **`dlc/graphic_engine/`** شامل **۳۶ فایل پروفایل داده (JSON/MD)** با هش `SHA-256` و ثبت در `dlc/manifest.json` (بدون فایل اجرایی APK/DEX/SO)",
            "ارتقای **`DLC Manager`** با پوشه بازشونده **گرافیک انجین** و دکمه‌های مستقل دانلود، بروزرسانی و حذف برای هر موتور و هر سال/نسخه، به‌علاوه نمایشگر موتور فعال در HUD نمای سه‌بعدی",
            "ارتقای `versionCode` به **97** (بزرگ‌تر از 93) برای رفع خطای انتشار Play Console با حفظ کامل شناسه بسته و تنظیمات امضا",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 96,
        versionLabel = "96.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2027-01-01",
        headlineFa = "رفع App Check و شمارنده توکن AI، سبک‌های شیشه‌ای/آبی کوییز، منوی ۲۸ کاشی، راهنمای مبتدی و پاک‌سازی آپدیت و منابع",
        headlineEn = "AI App Check Fix & Token Quota, Glass/Quiz Blue Styles, 28-Tile Menu, Beginner Guide & Updates/Sources Cleanup",
        highlightsFa =
          listOf(
            "رفع خطای App Check هوش مصنوعی در بیلد انتشار (`proguard-rules.pro` و خواندن مستقیم `recaptcha_site_key`) و نمایش زنده **توکن باقی‌مانده روزانه** و **تایمر ریست نیمه‌شب** در صفحه دستیار هوشمند",
            "افزودن دو سبک کادر سراسری **«شیشه‌ای»** (پیش‌فرض هم‌رنگ منو) و **«آبی کوییز»** در تنظیمات و حذف متون زیر کادر بازگشت در فهرست‌های سامانه‌ها",
            "حذف «(کتابخانه)» از نام **پورتال**، انتقال ابزارهای بالای پورتال، **اخبار** و **تغییرات اخیر** به منوی فشرده **۴×۷ (۲۸ کاشی)** بدون اسکرول",
            "بازنویسی کامل **راهنما** به‌صورت آموزش گام‌به‌گام صفر تا صد برای مبتدی‌ها (حذف مبدل هوشمند و آزمون از راهنما)، مدرن‌سازی تنظیمات با ۳ فرمت **APK/XAPK/AAB** برای ارسال مستقیم، حذف مایکت/کافه‌بازار/DLC از صفحه آپدیت و ادغام کارت‌های گوگل‌پلی و گیت‌هاب، و بازشماره‌گذاری ۲۰ منبع لینک‌دار",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 95,
        versionLabel = "95.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2027-01-01",
        headlineFa = "یکسان‌سازی کاشی‌های DLC Manager و خروج و کوچک‌سازی منوی ۳ ستونه بدون اسکرول",
        headlineEn = "Unified DLC Manager & Exit Menu Tiles with Compact Non-Scrolling 3-Column Grid",
        highlightsFa =
          listOf(
            "تبدیل **«DLC Manager»** و **«خروج»** به کاشی‌های شیشه‌ای مربعی هم‌شکل با سایر دکمه‌های منو در ردیف هفتم شبکه ۳ ستونه و حذف نوار پایینی مجزا",
            "بازتنظیم و کوچک‌سازی پویای تمام **۲۰ کاشی منوی سه‌خطی** در همان چیدمان ۳ ستونه (۷ ردیف) بر اساس `BoxWithConstraints` تا همه آیکون‌ها بدون هیچ اسکرولی در یک صفحه جا شوند",
            "بهینه‌سازی خودکار فاصله، اندازه آیکون و قلم برچسب‌ها برای نمایشگرهای کوچک، استاندارد و تبلت همراه با حفظ حداقل هدف لمسی دسترس‌پذیری",
            "رفع خطاهای قدیمی شمارش ویژگی‌ها، هدف لمسی دکمه پخش صوتی در «درباره ویژگی‌ها» و همگام‌سازی کامل توضیحات تب‌های درباره، تنظیمات، راهنما و `Readme.MD`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 94,
        versionLabel = "94.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2027-01-01",
        headlineFa = "بازطراحی صفحه اصلی با کارت‌های دسترسی سریع مدرن، انیمیشن‌های نرم و پوسته هویت سازمانی چادرملو",
        headlineEn = "Redesigned Home Screen with Modern Quick-Access Cards, Spring Animations & Chadormalu Corporate Palette",
        highlightsFa =
          listOf(
            "افزودن پالت رنگی پیش‌فرض **«هویت سازمانی چادرملو»** (`CHADORMALU_IDENTITY` شامل آبی فولادی `#1D5B8C`، طلایی کهربایی `#E5A93B` و فیروزه‌ای صنعتی `#2EA8E0`) در تنظیمات ظاهر",
            "بازطراحی صفحه اصلی با **نوار شاخص‌های کلیدی گروه** (`۱۰+ م.ت کنسانتره`، `۳.۴ م.ت گندله`، `۱ م.ت فولاد`، `۵۰۲+ MW انرژی`) و **کارت‌های دسترسی سریع مدرن ۴گانه** (هوش مصنوعی جمنای، پیمایش ۳بعدی، پورتال و کتابخانه، سامانه‌ها و اخبار) با قفل واقعی برای «بازدید کننده سازمانی»",
            "افزودن **انیمیشن‌های فنری و پله‌ای نرم** (`spring`، `AnimatedVisibility` و `AnimatedContent` crossfade در گالری عکس‌ها) هماهنگ با تنظیمات سرعت و صرفه‌جویی باتری، همراه با سازگاری کامل کارت‌ها با `LocalAppVisualConfig`",
            "حفظ کامل پیمایش کشویی درجای مجتمع صنعتی/معدنی و نوار مسیر (Breadcrumb) همراه با بهینه‌سازی چیدمان برای نمایشگرهای کوچک، تاشو و تبلت",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 93,
        versionLabel = "93.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "مقیاس واقعی پیمایش سه‌بعدی بر اساس گوگل‌مپ و فاصله‌گذاری استاندارد ساختمان‌ها",
        headlineEn = "Real Google Maps Metric Scale for 3D Walkthrough Worlds & Expanded Building Spacing",
        highlightsFa =
          listOf(
            "مقیاس‌دهی واقعی هر ۵ دنیای سه‌بعدی (`withRealGoogleMapsScale`) بر اساس مختصات WGS84 و گوگل‌مپ: مجتمع صنعتی چادرملو **`4.4×3.9 km`**، معدن **`2.6×2.3 km`**، خورشیدی امید **`1.5×1.3 km`**، سیکل ترکیبی سرو **`1.2×1.1 km`** و پست ۴۰۰kV **`877×877 m`**",
            "افزایش **۲.۱ تا ۲.۶ برابری** فاصله بین ساختمان‌ها، بلوارها و محوطه‌ها برای رفع چسبیدگی سازه‌ها همراه با حفظ تناسب ارتفاع و عرض راه‌ها",
            "انتخاب خودکار زوم کاشی‌های ماهواره‌ای Web Mercator (**`z14` تا `z16`**) متناسب با وسعت واقعی هر سایت (`recommendedSatelliteZoom`) جهت حذف کشیدگی تصویر",
            "همگام‌سازی فاصله دید و مه OpenGL ES، دوربین هوایی، مقیاس پویای رادار مینی‌مپ، شعاع تشخیص POI، نمایش ابعاد واقعی روی برچسب تله‌متری و سرعت پیمایش خودرو/پرسنل",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 92,
        versionLabel = "92.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "انتخاب خودکار جنسیت، بازطراحی هوش مصنوعی سمت‌محور، یکپارچه‌سازی صفحات و خلوت‌سازی نمای سه‌بعدی",
        headlineEn = "Auto Gender Detection, Role-Personalized AI Studio, Unified Settings-Driven UI & Decluttered 3D HUD",
        highlightsFa =
          listOf(
            "تشخیص خودکار جنسیت از روی نام و فامیل فارسی/انگلیسی پرسنل هنگام ورود و ویرایش پروفایل (`PersianNameGenderDetector`) و یکسان‌سازی عنوان کاربر مهمان در کل برنامه با **«بازدید کننده سازمانی»**",
            "بازطراحی جذاب استودیوی هوش مصنوعی در منو با کارت‌های هماهنگ با تنظیمات ظاهر، نشان‌های گرادیانی و **شخصی‌سازی کامل سوالات پیشنهادی بر اساس سمت اول و دوم کاربر** (`RoleBasedAiPrompts`)",
            "حذف کادر متنی بالای صفحه سامانه‌ها و بازطراحی یکپارچه صفحات **سامانه‌ها، پورتال، راهنما و تنظیمات** با کارت‌های منطبق بر `LocalAppVisualConfig` و آیکون‌های گرادیانی رنگی",
            "خلوت‌سازی رابط کاربری **پیمایش زنده سه‌بعدی** با تک‌ردیف فوقانی، مینی‌مپ و جوی‌استیک فشرده و انتقال دکمه‌های کنترل به کشوی تاشوی **«ابزارها»** (بسته در حالت پیش‌فرض)",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 91,
        versionLabel = "91.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "تغییر نام «درباره توسعه دهنده»، انتقال بخش‌ها به منوی سه‌خطی و ایجاد بخش متمرکز آپدیت",
        headlineEn = "About Developer Rename, 3-Line Menu 3x6 Expansion & Dedicated Updates Hub",
        highlightsFa =
          listOf(
            "تغییر نام تب و عنوان «درباره» به **«درباره توسعه دهنده»** و تمرکز آن بر کارت معرفی علی امراللهی، راه‌های ارتباطی و حمایت مالی",
            "انتقال تمام بخش‌های میانی صفحه درباره (**قوانین و مقررات، سوالات متداول، تشکر ویژه، درباره شرکت، منابع، ویژگی‌ها، دسترسی‌ها و حریم خصوصی، و دستگاه‌های متصل**) به **منوی سه‌خطی** در یک شبکه متقارن ۳×۶ با حفظ دقیق آیکون اصلی و الگوی شیشه‌ای منو",
            "ایجاد صفحه متمرکز **`AppUpdatesScreen` («آپدیت و بروزرسانی»)** در منوی سه‌خطی شامل تمام قسمت‌های آپدیت (بررسی زنده گیت‌هاب، آپدیت درون‌برنامه‌ای گوگل‌پلی، لینک فروشگاه‌ها، تاریخچه کامل نسخه‌ها با خلاصه هوش مصنوعی و میانبر `DLC Manager`)",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 90,
        versionLabel = "90.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "نمودارهای تعاملی تولید سالانه، تور مجازی پانوراما و اخبار آنلاین چادرملو",
        headlineEn = "Interactive Annual Production Charts, Panorama Virtual Tour & Live Company News Feed",
        highlightsFa =
          listOf(
            "افزودن صفحه **نمودارهای تعاملی آمار تولید سالانه** (`ProductionStatsScreen`) با موتور بومی Jetpack Compose `Canvas` (نمودار ستونی انیمیشنی با خط‌چین ظرفیت اسمی، منحنی روند چندمحصولی و نمودار دونات سهم زنجیره ارزش معدن تا فولاد برای ۱۳۹۸ تا ۱۴۰۴ همراه با برچسب شفافیت داده و لینک رسمی کدال) در «مجتمع صنعتی» و «پورتال»",
            "افزودن صفحه **تور مجازی و گالری پانوراما** (`VirtualTourScreen`) شامل ۴ تصویرسازی پانورامای مفهومی ۱۶:۹ از معدن روباز، کارخانه کنسانتره‌سازی، گندله/احیا مستقیم و فولادسازی اردکان با پیمایش کشیدنی، بزرگ‌نمایی چندلمسی، حرکت خودکار، قطب‌نمای زاویه دید، نمای تمام‌صفحه و نقاط تعاملی تجهیزات",
            "افزودن بخش **آخرین اخبار و اطلاعیه‌های چادرملو** (`CompanyNewsScreen`) متصل به فید قابل‌ویرایش `dlc/news/news_feed.json` در گیت‌هاب از طریق `OkHttp` (HTTPS)، همراه با کش محلی آفلاین، فیلتر موضوعی، جستجو، وضعیت شفاف آنلاین/آفلاین و دکمه ایمن مشاهده منبع در «سامانه‌ها» و «پورتال» (صفحه اصلی همچنان کاملاً بدون اسکرول باقی ماند)",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 89,
        versionLabel = "89.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "رفع کامل ایراد TTS آنلاین و آفلاین، دکمه‌های DLC Manager و خروج در منوی سه‌خطی و مرتب‌سازی کامل گیت‌هاب",
        headlineEn = "TTS Online/Offline Fix, 3-Line Menu DLC Manager & Exit, Unified dlc/ Repo Layout & Folder Readmes",
        highlightsFa =
          listOf(
            "رفع کامل باگ‌های گوینده دوگانه (`CloudTtsEngine`): مقداردهی اولیه و بازاستفاده از `TextToSpeech` آفلاین روی ترد اصلی (`Dispatchers.Main`)، بازگرداندن حالت پیش‌فرض به «آنلاین (جمنای ابری)» با پشتیبان خودکار آفلاین، تلاش مجدد خودکار بدون `languageCode`، تشخیص فرمت از بایت‌های ابتدایی (`RIFF/OggS/ID3/fLaC/PCM`)، انتظار تخلیه کامل بافر `AudioTrack` و جلوگیری از پخش زنگ تست `cue_ready.wav` به‌جای صدای واقعی",
            "افزودن دو دکمه واضح **`DLC Manager`** (بازکردن مستقیم مرکز یکپارچه بسته‌های DLC) و **`خروج`** (با دیالوگ تأیید خروج) به پایین شبکه ۳×۳ در منوی شیشه‌ای سه‌خطی",
            "مرتب‌سازی نهایی مخزن گیت‌هاب: حذف پوشه‌های تکراری `3D View Source` و `Voice Packs` از صفحه اصلی و تجمیع کامل داخل `dlc/` (مجموعاً ۶۸ فایل تأییدشده با SHA-256)، انتقال گزارش‌های ممیزی به `docs/reports/`، نوشتن فایل `Readme.MD` آموزشی ۰ تا ۱۰۰ در تمام پوشه‌ها و افزودن بخش «توضیح مخصوص برنامه‌نویس» به انتهای `Readme.MD` اصلی",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 88,
        versionLabel = "88.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "مرکز یکپارچه بسته‌های DLC در پوشه dlc/ گیت‌هاب با همگام‌سازی تفاضلی (SHA-256)",
        headlineEn = "Unified GitHub dlc/ Hub with SHA-256 Delta Sync (Play-Compliant Data-Only)",
        highlightsFa =
          listOf(
            "ایجاد پوشه واحد `dlc/` در ریشه مخزن گیت‌هاب شامل ۴ ماژول داده: `exam/` (کاتالوگ ۵۰۰ سوال تستی + ۵۰۰ تشریحی)، `library/` (۱۷ فایل JSON دوره‌های آموزشی و واژه‌نامه)، `walkthrough_3d/source/` (مدل‌های GLB، بافت‌های PBR و نقشه worlds_index) و `voice_packs/` (۴ بسته صوتی) همراه با `manifest.json` دارای هش SHA-256 و راهنمای فارسی `dlc/README.md`",
            "پیاده‌سازی `DlcHubManager` و دیالوگ `DlcHubDialog` در تنظیمات («سرعت و باتری» و «اشتراک و خروجی») با بررسی تفاضلی SHA-256 تا کاربرانی که یک‌بار دانلود کرده‌اند فقط فایل‌های تغییریافته را دوباره دریافت کنند",
            "رعایت کامل سیاست DCL گوگل‌پلی: هیچ فایل `.apk`، `.dex` یا `.so` از گیت‌هاب دانلود یا نصب نمی‌شود؛ برای جداسازی کد اجرایی در گوگل‌پلی می‌توان در آینده از Google Play Feature Delivery (در قالب AAB) استفاده کرد",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 87,
        versionLabel = "87.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "بسته‌های صوتی جداگانه (DLC) فارسی و انگلیسی با اتصال مستقیم به گیت‌هاب",
        headlineEn = "On-Demand GitHub Voice Pack DLC Manager (fa-IR, en-US, en-GB, en-IN)",
        highlightsFa =
          listOf(
            "ایجاد پوشه مرتب `Voice Packs/` در ریشه مخزن گیت‌هاب شامل ۴ بسته جداگانه (`fa-IR`، `en-US`، `en-GB`، `en-IN`)، فایل‌های `pack_info.json`، `phrases.json`، صدای تأیید کوتاه `cue_ready.wav`، `manifest.json` با هش SHA-256 و راهنمای فارسی آپلود دستی",
            "پیاده‌سازی `VoicePackDlcManager` و دیالوگ `VoicePackDlcDialog` (دانلود، بروزرسانی، پیش‌نمایش و حذف هر بسته جداگانه) صرفاً با فایل‌های داده صوتی (`.json`, `.wav`, `.ogg`, `.mp3`, `.m4a`, `.flac`) بدون فایل اجرایی APK — کاملاً سازگار با سیاست گوگل‌پلی",
            "اتصال مستقیم به `CloudTtsEngine` برای پخش آفلاین کلیپ‌های صوتی دانلودشده + دکمه بازکردن مستقیم نصب‌کننده صدای سیستم اندروید (`ACTION_INSTALL_TTS_DATA`) در بخش «تنظیمات ← هوش مصنوعی»",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 86,
        versionLabel = "86.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-30",
        headlineFa = "پاک‌سازی کامل ارجاعات شرکت‌های ثالث و جایگزینی منابع با سایت‌ها و مقالات علمی",
        headlineEn = "Clean Brand Compliance & Public Persian/International Web References",
        highlightsFa =
          listOf(
            "حذف کامل تمام نام‌ها، کدهای مدرک، سربرگ‌ها و ارجاعات اختصاصی شرکت‌های ثالث از کل سورس‌کد، دوره‌های آموزشی، فایل‌های JSON داخلی، کاتالوگ‌ها و تاریخچه تغییرات",
            "تغییر نام فایل داخلی واژه‌نامه به `pdf_powerplant_glossary.json` و تغییر نام شناسه‌های رنگ به `IndustrialCyan` و `IndustrialDeepBlue` بدون تغییر در ظاهر برنامه",
            "جایگزینی کتابچه‌های حذف‌شده در بخش «درباره ← منابع» با مراجع عمومی و معتبر فارسی و بین‌المللی شامل `siemens-energy.com`، `isa.org`، `vgbe.energy` (استاندارد KKS/RDS-PP)، `civilica.com` و `sid.ir` همراه با افزودن تست خودکار بازرسی",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 85,
        versionLabel = "85.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "صفحه اصلی خلوت با بازشدن کشویی درجای صنعت و معدن تا مشخصات و تصاویر",
        headlineEn = "Clean Home Screen with In-Place Sliding Drill-Down Hierarchy",
        highlightsFa =
          listOf(
            "حذف کامل تمام بخش‌های پایین صفحه اصلی از کادر استودیو جمنای به پایین (حذف بنر جمنای، ماتریس دسترسی سریع ۲×۲ و نوار ۳ ستونه)؛ باقی‌ماندن فقط بنر خوش‌آمد محوشونده ۵ ثانیه‌ای و دو کارت بزرگ صنعتی و معدنی بدون اسکرول",
            "پیاده‌سازی کاتالوگ سلسله‌مراتبی واقعی `HomeHierarchyCatalog`: مجتمع صنعتی ← ۸ واحد (از جمله نیروگاه‌ها ← خورشیدی و سیکل ترکیبی سرو ← ۴ سایت خورشیدی امید، پرتو، فروزان بهاباد و خضرآباد)، و مجتمع معدنی ← ۴ بخش (معدن روباز ساغند، سنگ‌شکن، کنسانتره و آپاتیت)",
            "بازشدن کشویی و نرم بدون تغییر صفحه (`AnimatedContent` + `HomeBreadcrumbBar` + `BackHandler`) و نمایش گالری تصاویر عمومی واقعی، جدول مشخصات فنی و دکمه اختیاری ورود به صفحه مهندسی کامل هنگام انتخاب هر سایت مانند خورشیدی امید چادرملو",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 84,
        versionLabel = "84.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "بروزرسانی درون‌برنامه‌ای محتوای ۳D از پوشه 3D View Source گیت‌هاب",
        headlineEn = "In-App GitHub 3D View Source Content Updater",
        highlightsFa =
          listOf(
            "ایجاد پوشه مرتب `3D View Source/` در ریشه مخزن شامل ۳۱ فایل واقعی (`models/` با ۱۰ مدل GLB، `textures/` با ۱۸ بافت PBR، `maps/worlds_index.json`، `docs/` و `manifest.json` دارای هش SHA-256 و راهنمای فارسی آپلود دستی)",
            "پیاده‌سازی `Walkthrough3dContentUpdater` با اتصال HTTPS به `raw.githubusercontent.com` و پشتیبان GitHub Contents API، لیست مجاز پسوندهای داده (`.glb`, `.gltf`, `.json`, `.png`, `.jpg`, `.webp`, `.md`, `.txt`) بدون هیچ کد اجرایی و منطبق با قوانین گوگل‌پلی",
            "افزودن دیالوگ `Walkthrough3dUpdaterDialog` با دکمه بررسی/دانلود/پاک‌سازی کش محلی و بارگذاری فوری مدل‌های GLB دریافت‌شده درون نمایشگر ۳D از داخل «نمای سه‌بعدی ← تنظیمات موتور» و صفحه «تنظیمات ← سرعت و باتری / اشتراک و خروجی»",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 83,
        versionLabel = "83.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "صفحه اصلی بدون اسکرول، خوش‌آمد محوشونده و TTS آفلاین/آنلاین",
        headlineEn = "Non-Scrolling Home, Auto-Hiding Greeting & Offline/Online TTS",
        highlightsFa =
          listOf(
            "حذف کامل اسکرول در صفحه اصلی (`HomeScreen.kt`) با چیدمان وزنی `BoxWithConstraints` به‌طوری‌که تمام کارت‌های صنعتی/معدنی، واحدهای ۲×۲، بنر هوش مصنوعی جمنای، دسترسی سریع ۲×۲ و نوار ۳ ستونه پایین دقیقاً در یک صفحه بدون کادر خالی جا می‌شوند",
            "نمایش بنر خوش‌آمدگویی فقط با نام و فامیل و سمت(های) پرسنل همراه با نوار تایمر که پس از حدود ۵ ثانیه به‌نرمی محو می‌شود و داشبورد کل فضا را پر می‌کند؛ پیام صوتی خوش‌آمد نیز دقیقاً نام کامل و سمت(ها) را می‌خواند",
            "پیاده‌سازی واقعی موتور گوینده آفلاین (`TextToSpeech` اندروید بدون نیاز به اینترنت و فیلترشکن) در کنار حالت آنلاین جمنای با پشتیبانی خودکار پشتیبان آفلاین، به همراه سوئیچ تغییر «آنلاین ↔ آفلاین» در تنظیمات ← هوش مصنوعی و ذخیره در DataStore",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 82,
        versionLabel = "82.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "بازطراحی کامل، جذاب و بدون فضای خالی صفحه اصلی",
        headlineEn = "Balanced, Zero-Empty-Space Home Screen Redesign",
        highlightsFa =
          listOf(
            "افزودن بنر خوش‌آمدگویی مدیریتی با نشان رسمی چادرملو، نام و سمت اول/دوم کاربر، هاله نوری محیطی و نوار ۴ ستونه ظرفیت واقعی مجتمع (۱۰+ م.ت کنسانتره، ۳.۴ م.ت گندله، ۱ م.ت فولاد و ۵۰۲+ MW انرژی)",
            "حفظ و ارتقای دو کارت مجتمع صنعتی و معدنی در کنار شبکه متقارن ۲×۲ عکس‌محور واحدهای شاخص (نیروگاه سیکل ترکیبی سرو، نیروگاه‌های خورشیدی، گندله و احیا مستقیم، فولادسازی چادرملو)",
            "افزودن بنر ویژه استودیوی هوش مصنوعی جمنای (۱۱ مدل شامل جمنای ۴ هلیوم)، شبکه ۲×۲ دسترسی سریع (نمای سه‌بعدی، پورتال فنی و سامانه‌ها با نشان قفل برای مهمان + نمودارهای انرژی) و نوار ۳ ستونه راهنما/تنظیمات/درباره بدون هیچ کادر خالی یا فضای پرت",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 81,
        versionLabel = "81.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "بازطراحی کارت هویت پرسنل، ادغام گوگل/پلی‌گیمز و تفکیک دو سمت مالک",
        headlineEn = "Unified Personnel Card, Merged Google/Play Games & Split Owner Dual Roles",
        highlightsFa =
          listOf(
            "تفکیک رسمی دو سمت مهندس علی امراللهی در سوابق تاییدشده و مهاجرت خودکار DataStore برای نشست‌های قبلی: سمت اول «مدیر نیروگاه خورشیدی» (نیروگاه - خورشیدی) و سمت دوم «توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو» (دفتر مرکزی / ستادی صنعتی)",
            "طراحی مجدد و منظم کارت هویت دیجیتال پرسنل (`ProfileIdentityCard.kt`) با نوار بالایی متالیک، آواتار ۶۴dp (عکس گوگل یا مونوگرام)، چیپ‌های کد ملی/تلفن/جنسیت و کادرهای تمام‌عرض «۰۱ • سمت اول» و «۰۲ • سمت دوم» بدون بریدگی متن",
            "ادغام کامل بخش حساب گوگل، همگام‌سازی ابری، ورود با OTP و پیوند Google Play Games درون کارت هویت پرسنل و حذف کارت آکاردئون جداگانه گوگل برای خلوتی و جذابیت بیشتر پروفایل",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 80,
        versionLabel = "80.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "تفکیک بخش معدنی/صنعتی، ۸۲ سمت سازمانی و پشتیبانی از دو سمت",
        headlineEn = "Mining/Industrial Separation, 82 Roles Catalog & Dual-Role Profile",
        highlightsFa =
          listOf(
            "ایجاد کاتالوگ `ProfileRoleCatalog` با تفکیک دقیق بخش‌های «معدنی» (۱۳ واحد) و «صنعتی» (۱۷ واحد شامل فولادسازی ارفع، چادرملو، غدیر، سرمد، گندله‌سازی، احیا، نیروگاه سیکل ترکیبی سرو و ۴ نیروگاه خورشیدی)",
            "افزودن ۸۲ سمت سازمانی در ۵ دسته (مدیران و رؤسا، مهندسان، بهره‌برداری و نت، اداری و پشتیبانی، خدمات و حراست) با قابلیت جستجو و ورود عنوان دلخواه",
            "افزودن دو کادر مجزای «سمت اول» و «سمت دوم» (سمت دوم دقیقاً زیر سمت اول) کنار نام کاربر در کارت هویت پروفایل همراه با ذخیره در DataStore",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 79,
        versionLabel = "79.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "رفع کرش GLThread هنگام نمایش اعلان پایان بنچمارک گرافیک",
        headlineEn = "Fix GLThread Toast Crash on Graphics Benchmark Completion",
        highlightsFa =
          listOf(
            "انتقال امن تمام به‌روزرسانی‌های پیشرفت و نتیجه بنچمارک (`onProgress` / `onFinished`) از ترد `GLThread` به ترد اصلی اندروید با `Handler(Looper.getMainLooper())` در `GraphicsBenchmarkOverlay.kt`",
            "افزودن محافظت `rememberUpdatedState`، `AtomicBoolean` و پاک‌سازی صف `mainHandler.removeCallbacksAndMessages(null)` هنگام بسته‌شدن دیالوگ برای جلوگیری از فراخوانی پس از `onDispose` یا اجرای تکراری",
            "اجرای `Toast.makeText` درون `runOnUiThread` در `MainActivity.kt` برای حذف کامل خطای `Can't toast on a thread that has not called Looper.prepare()`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 78,
        versionLabel = "78.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-29",
        headlineFa = "بازطراحی پروفایل، منوی شیشه‌ای ۳×۳ بدون اسکرول و قفل مهمان",
        headlineEn = "Profile Redesign, Non-Scrolling 3x3 Glass Menu & Guest Locks",
        highlightsFa =
          listOf(
            "انتقال بخش‌های «سامانه‌ها»، «نمای سه‌بعدی» و «پورتال» به ردیف دوم منوی سه‌خطی دقیقاً زیر «پروفایل» با قفل مهمان (نمایش نشان قفل در منو و مسدودسازی واقعی مسیرها توسط `GuestLockedSectionGate`)",
            "اندازه‌بندی واکنش‌گرای شبکه ۳×۳ در `GlobalMenuOverlay` با `BoxWithConstraints` برای جاشدن هر ۹ کاشی مربعی در یک صفحه بدون نیاز به اسکرول و با حفظ کامل ظاهر و تم شیشه‌ای",
            "بازطراحی کامل `ProfileScreen`: کارت هویت دیجیتال گرادیانی با خطوط هندسی ظریف و مونوگرام، حلقه پیشرفت انیمیشنی، شبکه ۲×۲ شاخص عملکرد، رفع محدودیت لمسی `IconButton` صوتی مربی AI و حفظ آکاردئون‌های حساب گوگل و نشان‌شده‌ها",
            "پاسخ شفاف فاز ۹: در این محیط ابری Unity Editor (`6000.0.45f1`)، ماژول Android Build Support، Android NDK، CMake و دستگاه متصل موجود نیستند",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 77,
        versionLabel = "77.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "فاز ۸: ممیزی بحرانی یکپارچه‌سازی Unity 6 و رفع بلوکرهای صحنه تولید",
        headlineEn = "Phase 8: Critical Unity 6 Integration Audit & Production Scene Hardening",
        highlightsFa =
          listOf(
            "افزودن پکیج سازگار `com.unity.cloud.gltfast` نسخه `6.14.1` به `unity_project/Packages/manifest.json` و غیرفعال‌سازی fallback خاموش به هندسه جایگزین در `SolarPlantAssembler.cs` / `SolarPlantEnvironmentBuilder.cs`",
            "ذخیره‌سازی پایدار دارایی `TerrainData` روی دیسک، ثبت `ChadormaluSolarPlant.unity` در `EditorBuildSettings.asset` (با حذف GUID جعلی قدیمی)، اصلاح خطای YAML فیلد `m_GameObject` در `ChadormaluPoc.unity` بدون جعل GUID و مهار تزریق خودکار `PocBootstrap`",
            "تغییر `BuildAndroidExport.cs` برای خروجی‌گرفتن از صحنه واقعی `ChadormaluSolarPlant.unity` با اعتبارسنجی سخت‌گیرانه اسکریپت‌ها/کامپوننت‌ها/TerrainData و اتصال تمام دستورات `AndroidBridgeReceiver` در `SolarPlantGameplayBootstrap.cs`",
            "ارتقای `UnityRuntimeBridge.kt` برای پشتیبانی همزمان از `UnityPlayerForActivityOrService` (Unity 6) و `getFrameLayout()`/`getView()` به همراه گزارش صادقانه بلوکرهای باقی‌مانده در `PHASE8_UNITY_AUDIT_REPORT_v77.md`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 76,
        versionLabel = "76.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "ممیزی انتشار، رفع خطای چندپردازشی DataStore و گزارش QA",
        headlineEn = "Release QA Audit, Cross-Process DataStore Fix & Release Report",
        highlightsFa =
          listOf(
            "رفع خطای بحرانی دسترسی چندپردازشی DataStore از پردازش `:unity` در `UnityWalkthroughActivity` و بازگرداندن امن نتیجه بنچمارک و سطح فعال به پردازش اصلی از طریق `StartActivityForResult` در `LiveWalkthroughScreen`",
            "افزودن فیلدهای واقعی `benchmarkDurationMs` و `benchmarkSampleFrames` به `BridgeEventEnvelope` (Kotlin و C#) و جلوگیری از فراخوانی تکراری `pause` هنگام `onPause`/`onStop`",
            "اتصال `QualityTierApplier`، `AdaptiveQualityGovernor` و `UnitySceneBenchmarkRunner` در `SolarPlantEnvironmentBuilder.cs` و پاک‌سازی کاراکترهای `&amp;` در کامنت‌های XML سه اسکریپت گرافیکی",
            "ثبت نتایج واقعی ابزارهای ساخت (JDK 21 / Gradle 9.3.1 / AGP 9.1.1 / Kotlin 2.4.21)، تست‌های JVM/Robolectric، خروجی‌های APK/AAB و فهرست صادقانه موارد تأییدنشده Unity/سخت‌افزار در `RELEASE_QA_REPORT_v76.md`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 75,
        versionLabel = "75.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "بنچمارک مبتنی بر شواهد، ۱۰ سطح یکپارچه Unity و کیفیت تطبیقی",
        headlineEn = "Evidence-Based Unity Benchmark, 10 Unified Presets & Adaptive Quality",
        highlightsFa =
          listOf(
            "یکسان‌سازی منبع حقیقت ۱۰ سطح کیفیت گرافیک (`UnityGraphicsPresets.cs` ↔ `GraphicsPresetCatalog`) با مقیاس رندر، میپ‌مپ، سایه/فاصله/آبشار، FXAA/SMAA، بازتاب، LOD، ذرات و رم پیشنهادی صعودی",
            "پیاده‌سازی `UnitySceneBenchmarkRunner.cs` با گرم‌کردن ۲۴ فریم، پیمایش ۴ زاویه واقعی، محاسبه میانه `p50`/`p95`/`p99` و امتیاز پایداری، کاوش صادقانه `FrameTimingManager` (برچسب `UNAVAILABLE` در صورت نبود تایمر GPU) و لغو ایمن",
            "پیاده‌سازی کنترلر کیفیت تطبیقی اختیاری (`AdaptiveQualityGovernor.cs` و `AdaptiveQualityPolicy.kt`) با هیسترزیس ۳/۶ پنجره و تاخیر ۸/۱۵ ثانیه‌ای (مقاوم در برابر تک‌لگ) و محدودیت‌های دمایی و رم",
            "تفکیک کامل وضعیت پیشنهادی، انتخاب دستی و سطح فعال حین اجرا در DataStore، بازآرایی بخش گرافیک تنظیمات و نگارش `BENCHMARK_AND_ADAPTIVE_QUALITY_REPORT.md`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 74,
        versionLabel = "74.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "کالیبراسیون بصری URP، بافت‌های اصلاح‌شده و ابزار مقایسه ۴ زاویه",
        headlineEn = "URP Visual Calibration, Upgraded Desert/Asphalt PBR & Validation Tool",
        highlightsFa =
          listOf(
            "بازسازی `tex_desert_gravel_*` (حذف لبه‌های باینری سنگ‌ریزه با smoothstep و موج باد) و `tex_asphalt_road_*` (غبار طبیعی حاشیه جاده بیابانی) و بازتولید ۱۰ مدل GLB (`2,153,988` بایت خارج از APK)",
            "ایجاد `SolarPlantMaterialLibrary.cs` با ۱۴ ماده فیزیکی متوازن (شیشه PV ضدانعکاس، فولاد گالوانیزه، پوشش رنگ‌شده، بتن، آسفالت، لاستیک، جلیقه ایمنی مات و شیشه شفاف محدود به پنجره‌ها)",
            "ایجاد `SolarPlantVisualQualityController.cs` با فعال‌سازی انتخابی ویژگی‌های URP در سطوح ۱ تا ۱۰ (بایاس سایه، `ReflectionProbe`، HDR/ACES، FXAA/SMAA، مه خطی و ذرات گردوغبار محدودشده؛ SSAO غیرفعال پیش‌فرض)",
            "تنظیم FOV و نسبت عمق دوربین (`0.18/420m`) برای جلوگیری از Z-fighting، افزودن ابزار ثبت ۴ زاویه ثابت قبل/بعد (`VisualValidationCaptureTool.cs`) و گزارش صادقانه `VISUAL_QUALITY_AND_PROFILING_REPORT.md`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 73,
        versionLabel = "73.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "کنترل سوم‌شخص لمسی، تعامل با تجهیزات و خودروی خدماتی (Unity)",
        headlineEn = "Third-Person Exploration, Equipment Interactions & Service Vehicle",
        highlightsFa =
          listOf(
            "افزودن MobileTouchInput، PlayerMovementMath، PlayerMotor (SphereCast grounded، شیب، coyote/jump buffer)، CharacterAnimationDriver (پرچم صادقانه پروکسی بدون ریگ) و ThirdPersonCameraController ضدبرخورد",
            "ساخت چارچوب تعامل IInteractable، EquipmentInteractable (PV/اینورتر/ترانس/تابلو با برچسب DEMO DATA خیالی)، InteractionScanner (OverlapSphereNonAlloc) و InteractionPanelUI همراه اسلایدر حساسیت دوربین",
            "پیاده‌سازی ServiceVehicleController (حرکت، فرمان، هم‌ترازی با زمین، بررسی برخورد و خروج امن CheckCapsule، گزارش صادقانه HasRiggedWheels=false) و اولویت دکمه بازگشت در SolarPlantGameplayBootstrap",
            "گسترش سازگار قرارداد JSON نسخه ۱ (`SET_CAMERA_SENSITIVITY`، `ON_EQUIPMENT_INTERACTION`، `ON_VEHICLE_STATE`)، اصلاح همزمانی Pause/Focus در `AndroidBridgeReceiver`، افزودن `GameplayLogicTests.cs` و گزارش `GAMEPLAY_ACCEPTANCE_REPORT.md`",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 72,
        versionLabel = "72.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "محیط ماژولار نیروگاه خورشیدی و خط لوله دارایی‌های GLB / PBR",
        headlineEn = "Modular Solar Plant Environment & GLB/PBR Asset Pipeline",
        highlightsFa =
          listOf(
            "تولید تکرارپذیر ۱۰ مدل باینری معتبر glTF 2.0 (.glb، ۷٬۵۹۶ رأس و ۳٬۳۸۴ مثلث خارج از APK اندروید) و ۱۸ بافت یکپارچه PBR (albedo/normal/mr) با generate_solar_plant_assets.py",
            "شامل میز خورشیدی LOD0/LOD1 (کاهش ۸۹.۷٪ رأس در LOD1)، اینورتر، ترانسفورماتور، تابلو برق، ساختمان کنترل O&M، حصار، جاده/ترنچ کابل و ۲ پروکسی استاتیک بدون ریگ (خودرو و مهندس HSE)",
            "افزودن SolarPlantAssetPostprocessor (ASTC 4x4/6x6)، SolarPlantLayoutConfig (REPRESENTATIVE_LAYOUT_NOT_SURVEYED)، SolarPlantAssembler (LODGroup، GPU Instancing، Static GI) و SolarPlantEnvironmentBuilder",
            "تدوین فهرست منشأ دارایی‌ها و محدودیت‌های صادقانه (ASSETS_INVENTORY.md)، افزودن تست اعتبارسنجی SolarPlantAssetsValidationTest و به‌روزرسانی Readme.MD، درباره، تنظیمات و راهنما به ۷۲.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 71,
        versionLabel = "71.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "پروتوتایپ مستقل Unity 6 LTS (URP) و پل ارتباطی ایزوله اندروید",
        headlineEn = "Isolated Unity 6 LTS (URP) PoC Project & Versioned Android Bridge",
        highlightsFa =
          listOf(
            "ساخت پروژه مستقل unity_project/ (URP 17.0.3، IL2CPP، ARM64، Vulkan/GLES3) همراه با اسکریپت ساخت صحنه PoC، کنترل کاراکتر و لمس، دوربین سوم‌شخص، نگاشت ۱۰ سطح گرافیک و اسکریپت Export",
            "افزودن قرارداد JSON نسخه ۱، گیرنده استاتیک JNI (`UnityBridgeCallback`)، پل reflection-safe (`UnityRuntimeBridge`)، لانچر ایزوله و `UnityWalkthroughActivity` در پردازش جداگانه `:unity` با مدیریت کامل lifecycle و دکمه بازگشت",
            "افزودن قوانین R8 و محافظت پردازش ثانویه در `ChadormaluApp`؛ نمایش صفحه تشخیصی صادقانه هنگام نبود `:unityLibrary` (بدون هیچ صحنه جعلی)",
            "افزودن تست‌های واحد قرارداد ارتباطی (`WalkthroughBridgeContractTest`) و به‌روزرسانی Readme.MD، درباره، تنظیمات و راهنما به ۷۱.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 70,
        versionLabel = "70.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "ممیزی کامل مخزن و سند معماری ادغام Unity (URP / IL2CPP)",
        headlineEn = "Repository Audit & Unity Integration Architecture Document (URP / IL2CPP)",
        highlightsFa =
          listOf(
            "ممیزی کامل فایل‌های ساخت، کاتالوگ وابستگی‌ها، Manifest، ناوبری، چرخه حیات، Firebase Auth/CredentialManager، موتور OpenGL ES 2.0، پارسر GlbGltfLoader و سیستم بنچمارک گرافیک",
            "تدوین سند معماری docs/UNITY_INTEGRATION_ARCHITECTURE.md شامل مقایسه فنی گزینه‌های A/B/C، قرارداد JSON نسخه ۱، مرزهای ماژول، راهبرد Asset/PAD، ریسک‌های AGP 9/ABI/16KB و دستورالعمل ساخت خارجی",
            "عدم افزودن موتور دوم، کد C++/NDK یا وابستگی جدید در این فاز (به دلیل نبود Unity Editor، NDK و CMake در محیط ساخت فعلی) و حفظ کامل مسیر OpenGL ES 2.0 به‌عنوان fallback امن",
            "به‌روزرسانی Readme.MD، تب‌های درباره، تنظیمات، راهنما و تست واحد تاریخچه نسخه به ۷۰.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 69,
        versionLabel = "69.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "سیستم ۱۰ سطح گرافیکی، بنچمارک واقعی OpenGL ES، ارتقای مدل‌های ۳D و رفع باگ تصویر دستگاه‌های متصل",
        headlineEn = "10-Tier Graphics System, Real OpenGL ES Benchmark, Upgraded 3D Assets & Connected Devices Image Fix",
        highlightsFa =
          listOf(
            "گرافیک ۱۰ سطحی سراسری (بسیار پایین تا حداکثر): کنترل واقعی وضوح EGL (`setFixedSize`)، سایه‌ها و فاصله سایه، اندازه بافت (`128..512`)، فیلتر ناهمسانگرد (`1x..16x`)، تراکم شبکه زمین (`20..64`)، ضریب LOD، فاصله دید و مه، AO، بازتاب آسمان و پس‌پردازش",
            "بنچمارک واقعی اولین اجرا: اجرای یک صحنه کنترل‌شده OpenGL ES روی GPU واقعی دستگاه، حذف ۱۲ فریم گرم‌کردن، ثبت زمان فریم‌ها با `System.nanoTime`، محاسبه میانگین FPS، صدک ۹۵ و انحراف معیار، محافظت دمایی/رم کم و قابلیت لغو یا اجرای مجدد در تنظیمات",
            "ارتقای ظاهری و هندسی صحنه ۳D: مهندس HSE با مفاصل استوانه‌ای/کروی، عینک ایمنی، چراغ پیشانی، کمربند ابزار و رادیو؛ خودروی ۴×۴ با گلگیر، رکاب، رول‌بار، آینه بغل، رینگ پره‌دار و فنربندی؛ سازه‌های صنعتی با پیشانی سقف و آرایه‌های PV دوگانه",
            "رفع قطعی باگ عکس نامرتبط در «دستگاه های متصل»: حذف کامل اسکرپینگ گوگل/بینگ/ویکی‌پدیا/GSMArena، پاک‌سازی URLهای کش‌شده قبلی در مخزن و نمایش قطعی تصویر محلی استاندارد گوشی هوشمند در نسخه ۶۹.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 68,
        versionLabel = "68.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-28",
        headlineFa = "ممیزی مهندسی موتور ۳D: تطبیق دقیق UV ماهواره‌ای، سخت‌سازی Shader/GPU، سلسله‌مراتب GLB، پرش، چرخش چرخ و دوربین Pitch",
        headlineEn = "3D Engine Audit & Upgrade: Mercator UV Alignment, Hardened GLSL/GPU Lifecycle, GLB Nodes & Textures, Jump/Wheel Spin & Camera Collision",
        highlightsFa =
          listOf(
            "مختصات جغرافیایی و رفع فرورفتگی سایه: محاسبه دقیق زیرمستطیل UV برای موزاییک ۳×۳ Web Mercator، رفع افتادن سایه مهندس/خودرو زیر جاده آسفالتی و سکوی بتنی با sampleWalkableSurfaceY و شفاف‌سازی تقریبی‌بودن ارتفاع زمین (نه SRTM خام)",
            "Shader و مدیریت منابع GPU: بررسی GL_COMPILE_STATUS و GL_LINK_STATUS، حذف Shader پس از Link، محافظت از سرریز FP16 GGX (roughness ≥ 0.14)، سایه تماس زیر ساختمان‌ها/مخازن با کلید خاموش/روشن و آزادسازی کامل VBO/Texture/Program هنگام خروج",
            "تکمیل پارسر GLB/glTF 2.0: پشتیبانی از سلسله‌مراتب nodes و ماتریس‌های TRS، استخراج بافت‌های baseColorTexture داخلی (bufferView / data URI) و نمایش هشدارهای واقعی برای skins/animations/Draco بدون ادعای نادرست",
            "فیزیک حرکت، دوربین و HUD: افزودن انیمیشن و فیزیک پرش/فرود، دکمه مجزای پرش، چرخش واقعی چرخ‌های SUV همگام با سرعت خطی همراه با پره قابل‌مشاهده، کنترل عمودی دوربین (Pitch)، جلوگیری از عبور دوربین از دیوار/زمین و تنظیمات فاصله/حساسیت/سایه در نسخه ۶۸.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 67,
        versionLabel = "67.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-27",
        headlineFa = "نورپردازی فیزیکی PBR، پارسر GLB/glTF 2.0، زمین ماهواره‌ای DEM، مدیریت LOD/VRAM و انیمیشن اسکلتی",
        headlineEn = "Cook-Torrance PBR, GLB/glTF 2.0 Loader, Geo-Satellite DEM Terrain, LOD Streaming & Skeletal Rig",
        highlightsFa =
          listOf(
            "موتور گرافیکی و ارزیابی Filament: پیاده‌سازی Cook-Torrance Microfacet PBR (GGX + Schlick Fresnel + Smith G) با نگاشت ACES و سایه جهت‌دار خورشیدی، به همراه ماتریس ارزیابی فنی Google Filament 1.82.0 (تأیید‌شده در گوگل‌پلی)",
            "مدل‌های سه‌بعدی GLB/glTF 2.0: پیاده‌سازی پارسر مستقل و سبک با پشتیبانی از POSITION/NORMAL/TEXCOORD_0 و PBR Metallic-Roughness و امکان واردکردن فایل .glb دلخواه از طریق SAF بدون مجوز حافظه",
            "زمین واقعی و ارتفاع DEM: تطبیق مختصات Web Mercator برای هر ۵ دنیای چادرملو، دانلود و کش محلی موزاییک ماهواره‌ای ۳×۳ با بازگشت ایمن آفلاین و نمونه‌برداری ارتفاع یکپارچه برای قرارگیری دقیق ساختمان‌ها و شخصیت‌ها",
            "عملکرد و حرکت شخصیت: بارگذاری تدریجی دومرحله‌ای، سیستم LOD سه‌سطحی خودکار/بالا/توربو با پایش زنده FPS/VRAM/Draw Calls، انیمیشن اسکلتی مفصل‌دار (لگن، زانو، آرنج، چرخش سر و تنه)، برخورد سرشی با دیوار و دوربین تعقیبی فنری نرم در نسخه ۶۷.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 66,
        versionLabel = "66.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-27",
        headlineFa = "موتور واقعی OpenGL ES 3D در پیمایش زنده، بافت‌های رویه‌ای میپ‌مپ‌شده و بازطراحی ساده صفحه پروفایل",
        headlineEn = "Real Hardware-Accelerated OpenGL ES 2.0 3D Walkthrough Engine & Clean Profile Hub Redesign",
        highlightsFa =
          listOf(
            "حذف کامل تصویر هوایی تخت از زیر نقشه و پیاده‌سازی موتور سه‌بعدی واقعی OpenGL ES 2.0 شامل ۱۵ بافت رویه‌ای باکیفیت (تا ۵۱۲×۵۱۲ با Mipmap)، کویر و کوهستان‌های سه‌بعدی یزد، آسمان‌نمای روز/غروب/شب، مه افق و سایه‌روشن Blinn-Phong",
            "ساخت سه‌بعدی واقعی بلوارها، درختان سرو سه‌طبقه، سالن‌های توربین و بویلر HRSG با دودکش‌های راه‌راه و دود زنده، مخازن سفید، تیکنرها، پنل‌های خورشیدی مایل، دکل‌های فشار قوی، آدمک مفصل‌دار HSE و خودروی گشت ۴×۴ با چراغ‌گردان",
            "بازطراحی خلوت و خوانای صفحه پروفایل: کارت هویت یکپارچه با ۲ دکمه کوتاه، ۳ کاشی اصلی (پورتال، پیمایش ۳بعدی، سامانه‌ها) بدون شلوغی، کارت خلاصه عملکرد ۲×۲ و آکاردئون‌های پیش‌فرض‌بسته برای «حساب گوگل و همگام‌سازی» و «واحدهای نشان‌شده»",
            "جایگزینی حالت‌های دوربین با «نمای تعقیبی ۳D» و «نمای هوایی ۳D» واقعی، هماهنگی حرکت جوی‌استیک با دوربین چرخان و به‌روزرسانی کامل درباره، تنظیمات، راهنما، تست‌ها و Readme.MD در نسخه ۶۶.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 65,
        versionLabel = "65.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-27",
        headlineFa = "بازسازی گرافیک پیمایش زنده ۳بعدی با رندر هوایی واقعی، رفع تداخل رادار و برچسب‌ها و افزودن سرعت‌سنج زنده",
        headlineEn = "Photorealistic 3D Aerial Live Walkthrough, Fixed HUD/Label Overlaps & Live KM/H Speedometer",
        highlightsFa =
          listOf(
            "فعال‌سازی پیش‌فرض رندر هوایی واقعی ۳بعدی با کیفیت ۱۰۰٪ شفاف (تمام‌صفحه بدون قاب کرم‌رنگ) روی تمام ۵ نقشه: کل مجتمع (گندله‌سازی و احیا)، سیکل ترکیبی سرو، خورشیدی امید، پست ۴۰۰kV و معدن",
            "رفع کامل باگ تداخل رادار مینی‌مپ با عنوان مجتمع و دکمه بازگشت (جداسازی کامل خوشه بالا-چپ و رادار بالا-راست همراه با مختصات زیر رادار)",
            "پیاده‌سازی الگوریتم هوشمند حذف تداخل برچسب‌ها (Collision Culling) با خط راهنمای باریک و رعایت کامل نواحی امن HUD تا هیچ نامی روی دیگری یا روی دکمه‌ها نیفتد",
            "افزودن سرعت‌سنج دایره‌ای زنده (KM/H)، نشانگر قطب‌نمای چرخان N روی رادار، فلش‌های جهتی جوی‌استیک و به‌روزرسانی کامل درباره، تنظیمات، راهنما، تست‌ها و Readme.MD در نسخه ۶۵.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 64,
        versionLabel = "64.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "افزودن گالری اسکرین‌شات بخش‌های اصلی و رندرهای ۳بعدی در Readme.MD",
        headlineEn = "Added Main Screen Screenshots & 3D Renders Gallery to Readme.MD",
        highlightsFa =
          listOf(
            "افزودن گالری تصویری ۶ اسکرین‌شات از بخش‌های اصلی برنامه (صفحه اصلی، منوی شیشه‌ای، پیمایش زنده ۳بعدی، پروفایل و پورتال، تنظیمات ۸ مربعی و استودیوی ۱۱ مدل گوگل جمنای) به Readme.MD",
            "افزودن گالری رندرهای سه‌بعدی هوایی و نقشه‌های ایزومتریک CAD 3D نیروگاه‌های سرو و خورشیدی امید در مستندات گیت‌هاب",
            "ذخیره تصاویر مستندات خارج از منابع APK (در پوشه docs/screenshots) برای حفظ حجم کم و سرعت بالای نصب برنامه",
            "به‌روزرسانی کامل بخش‌های درباره، تنظیمات، راهنما، تست‌های واحد و Readme.MD همگام با نسخه ۶۴.۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 63,
        versionLabel = "63.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "خلوت‌سازی صفحه اصلی و تنظیمات، افزودن جمنای ۴ هلیوم و پیش‌فرض‌های جدید",
        headlineEn = "Minimal Home & Settings Grids, Gemini 4 Helium Added & New Optimal Defaults",
        highlightsFa =
          listOf(
            "حذف ردیف کاشی‌های مربعی پروفایل، راهنما، تنظیمات و درباره از بالای صفحه اصلی (همه در منوی سه‌خطی موجودند)",
            "حذف کادر بالای «استودیو تنظیمات» و تیتر «بخش‌های تنظیمات» برای نمایش مستقیم فقط ۸ کاشی مربعی تنظیمات",
            "افزودن مدل «جمنای ۴ هلیوم» (gemini-4-helium • فوق‌سریع و سبک، رایگان) به استودیوی هوش مصنوعی گوگل",
            "تغییر تنظیمات پیش‌فرض به تم مطابق سیستم، آب‌وهوای زنده خاموش و سرعت اجرای توربو همراه با به‌روزرسانی درباره، راهنما، تست‌های واحد و Readme.MD",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 62,
        versionLabel = "62.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "اصلاح کامل تم روشن و تاریک، ساده سازی منوی سه‌خطی، عنوان جدید خانه و حذف آواتار",
        headlineEn = "Full Light/Dark Theme Fix, Simplified 3-Line Menu, New Home Title & Avatar Removal",
        highlightsFa =
          listOf(
            "هماهنگی کامل تم روشن و تاریک روی تمام ۵ استایل کادر، منوی شیشه‌ای، جستجو، تنظیمات، درباره، راهنما، دیالوگ‌ها و آیکون‌های نوار وضعیت/ناوبری",
            "حذف بخش‌های اضافی کادردارشده: کپسول نسخه و نشان داخل منوی سه‌خطی، ردیف ۳ دکمه پایین منو و هدر بالای کارت‌های صفحه اصلی",
            "نمایش عنوان «سوپر اپلیکیشن چادرملو» کنار نشان شرکت در نوار بالای صفحه اصلی",
            "حذف دکمه و پنجره آواتار از پروفایل کاربری و به‌روزرسانی کامل درباره، تنظیمات، راهنما، تست‌های واحد و Readme.MD",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 61,
        versionLabel = "61.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "نوار بالای جدید با جستجوی سراسری، تغییر سریع تم و منوی شیشه‌ای سه‌خطی",
        headlineEn = "New Glassmorphic 3-Line Menu Overlay, Global Search & Quick Theme Toggle",
        highlightsFa =
          listOf(
            "افزودن آیکون‌های جستجو، تغییر فوری تم روشن/تاریک و منوی سه‌خطی به نوار بالای تمام صفحات (همراه با نشان چادرملو و برچسب نسخه روی صفحه اصلی)",
            "طراحی منوی تمام‌صفحه شیشه‌ای ۲×۳ (صفحه اصلی، پروفایل، راهنما، دستیار جمنای، تنظیمات، درباره ما) و نوار کپسولی پایین (روشن/تیره، EN/فا و اعلانات)",
            "افزودن صفحه جستجوی سراسری فوری با فیلتر بخش‌ها، نیروگاه‌ها، شرکت‌ها و سایت‌های سه‌بعدی",
            "به‌روزرسانی کامل درباره، تنظیمات، راهنما، تست‌های واحد و Readme.MD همگام با نسخه ۶۱",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 60,
        versionLabel = "60.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "انتقال پورتال (کتابخانه فنی) به داخل پروفایل و صفحه اصلی کاملاً متمرکز",
        headlineEn = "Moved Portal (Library) into Profile Hub & Streamlined Home Screen",
        highlightsFa =
          listOf(
            "انتقال کارت «پورتال (کتابخانه)» از صفحه خانه به داخل بخش «پروفایل» در ردیف سه کاشی مربعی کنار پیمایش ۳بعدی و سامانه‌ها",
            "نمایش خلوت و سریع صفحه اصلی با ۴ دکمه بالای صفحه (پروفایل با نشان قفل مهمان، راهنما، تنظیمات، درباره) و دو کارت مجتمع صنعتی و مجتمع معدنی",
            "به‌روزرسانی متن‌های وضعیت ورود مهمان، درباره، تنظیمات، راهنما، تست‌های واحد و Readme.MD همگام با نسخه ۶۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 59,
        versionLabel = "59.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "پورتال، منوی بالای خانه، انتقال پیمایش ۳بعدی و سامانه‌ها به پروفایل، اتوفیل گذرواژه گوگل و حذف گالری زنده",
        headlineEn = "Portal Rename, Top Home Menu, Profile Hub (3D Walkthrough & Systems), Google Password Autofill & Gallery Removal",
        highlightsFa =
          listOf(
            "تغییر نام «کتابخانه» به «پورتال» در سراسر برنامه و آزادسازی دسترسی مهمان به پورتال",
            "انتقال «پیمایش زنده ۳بعدی» و «سامانه‌های چادرملو» به داخل بخش «پروفایل» و حذف قفل مهمان از سامانه‌ها (قفل فقط روی پروفایل)",
            "انتقال دکمه‌های مربعی پروفایل، راهنما، تنظیمات و درباره به بالای صفحه اصلی و جایگزینی تیتر «بخش‌های اصلی شرکت» با «سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو»",
            "ذخیره ایمن شماره همراه و کد ملی کاربر در Google Password Manager و پرکردن خودکار فیلدهای ورود درون سامانه‌های مجاز چادرملو (ورزش چادرملو، تچاد و...)",
            "حذف کامل بخش «گالری زنده تصاویر» و همگام‌سازی کامل درباره، تنظیمات، راهنما، تست‌های واحد و Readme.MD در نسخه ۵۹",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 58,
        versionLabel = "58.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-25",
        headlineFa = "پیمایش زنده تمام‌صفحه با گرافیک حرفه‌ای ۳بعدی و بازسازی ۵ نقشه دقیق از روی گوگل‌مپ چادرملو",
        headlineEn = "True Full-Screen Live Walkthrough, Upgraded 3D Models & 5 Real Google Maps Layouts",
        highlightsFa =
          listOf(
            "تمام‌صفحه‌شدن واقعی «پیمایش زنده» لبه-به-لبه با حذف نوار بالای اپلیکیشن و پرکردن کل تصویر با بافت پیوسته کویر یزد و HUD شیشه‌ای شناور",
            "بازسازی کامل گرافیک ۳بعدی آدمک مهندس (جلیقه HSE، شبرنگ، کلاه ایمنی زرد، دست‌وپای متحرک)، خودروی گشت SUV، درختان سرو، استخرهای تبخیر، برج‌ها، کلیدخانه‌ها، سقف‌های شیروانی و برچسب‌های فارسی/انگلیسی روی ساختمان‌ها",
            "بازسازی ۵ دنیای واقعی مطابق تصاویر ارسالی گوگل‌مپ: مجتمع صنعتی چادرملو، سیکل ترکیبی سرو، نیروگاه خورشیدی امید ۱ و ۲ (زاویه واقعی ردیف‌ها و حوضچه تبخیر)، پست ۴۰۰/۲۳۰/۶۳kV سرو و معدن و تغلیظ چادرملو",
            "به‌روزرسانی کامل درباره، تنظیمات، راهنما، تست‌های واحد و Readme.MD همگام با نسخه ۵۸",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 57,
        versionLabel = "57.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-24",
        headlineFa = "افزودن بخش «پیمایش زنده (جهان‌باز ۳بعدی)» با آدمک متحرک، خودروی گشت و نقشه ماهواره‌ای واقعی",
        headlineEn = "Added Live Open-World Walkthrough (GTA/Jahanbaz style) with Animated Engineer, Drivable Vehicle & Live Satellite Mode",
        highlightsFa =
          listOf(
            "افزودن بنر ویژه «پیمایش زنده» در منوی اصلی صفحه خانه با انتخاب ۴ سایت: سیکل ترکیبی سرو، خورشیدی امید، معدن چادرملو و فولاد و پست ارفع",
            "موتور ۳بعدی ایزومتریک ۶۰ فریم با مرتب‌سازی عمق (عبور آدمک از پشت و جلوی ساختمان‌ها و مخازن)، برخورد فیزیکی، جوی‌استیک، دویدن سریع، چرخه روز/غروب/شب، رادار مینی‌مپ و لایه هوایی واقعی گوگل",
            "امکان سوارشدن به خودروی گشت بهره‌برداری/سولارواش در محوطه، بازرسی فنی و کد KKS هر بخش و پرش سریع بین ایستگاه‌ها",
            "افزودن حالت «ماهواره زنده گوگل» برای حرکت مستقیم روی نقشه ماهواره‌ای زوم بالا و به‌روزرسانی درباره، تنظیمات، راهنما و Readme.MD در نسخه ۵۷",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 56,
        versionLabel = "56.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-24",
        headlineFa = "تبدیل نوارهای افقی کتابخانه، مسیر درختواره و تب‌های تجهیز به کاشی‌های مربعی جذاب و بدون بریدگی",
        headlineEn = "Converted Library Tools, Breadcrumb Path & Equipment Detail Tabs into Compact 3D Square Menu Tiles",
        highlightsFa =
          listOf(
            "افزودن کامپوننت مشترک MiniSquareMenuTile با لبه‌های ۳بعدی، آیکون رنگی و حالت فعال واضح",
            "تبدیل میانبرهای بالای کتابخانه به شبکه مربعی ۳+۲ که به‌همراه صفحه اسکرول می‌شود و فضای مطالعه را بازتر می‌کند",
            "تبدیل نوار مسیر درختواره (CH / IND / CCPP / ...) به کاشی‌های مربعی ۳‌ستونه با برچسب سطح",
            "تبدیل تب‌های جزئیات تجهیز (معرفی، دیتاشیت، بهره‌برداری، نقشه P&ID/SLD و CAD 3D) به شبکه مربعی ۳+۲ و به‌روزرسانی درباره، تنظیمات، راهنما و Readme.MD در نسخه ۵۶",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 55,
        versionLabel = "55.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-24",
        headlineFa = "رفع خطای Google Earth، حذف پین‌های اشتباه نقشه گوگل و بازسازی ۳بعدی دقیق سرو و امید از روی نقشه ماهواره‌ای",
        headlineEn = "Fixed Google Earth Error, Cleaned Satellite Markers & Rebuilt Exact 3D Renders for Sarv CCPP & Omid Solar",
        highlightsFa =
          listOf(
            "جایگزینی WebView خطادار Google Earth (ERR_UNKNOWN_URL_SCHEME) با «مدار ۳بعدی زنده» با شیب (۰° تا ۶۲°) و چرخش افقی ۳۶۰° روی تصاویر ماهواره‌ای واقعی گوگل",
            "حذف نشانگرهای تخمینی اشتباه روی درب ورودی و زمین خاکی در نقشه زنده گوگل‌مپ و نمایش شفاف تنها مرکز ثبت‌شده هر سایت",
            "تولید ۲ رندر سه‌بعدی هوایی دقیق بر اساس نقشه ماهواره‌ای واقعی گوگل‌مپ برای نیروگاه سیکل ترکیبی سرو و نیروگاه خورشیدی امید با دکمه روشن/خاموش‌کردن نشانگرهای واقعی",
            "رفع بریدگی متن دکمه Google Earth، افزودن برچسب شفاف «نمای مفهومی تیپ» برای سایر سایت‌ها و به‌روزرسانی درباره، تنظیمات، راهنما و Readme.MD در نسخه ۵۵",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 54,
        versionLabel = "54.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-23",
        headlineFa = "بخش «نمای سه بعدی» در کتابخانه با گوگل‌مپ (زوم تا ساختمان)، Google Earth 3D و رندر هوایی ۸× برای هر ۱۳ مجتمع",
        headlineEn = "3D Site View Section in Library Covering All 13 Chadormalu Sites (Google Maps z=21, Google Earth 3D & 8x Aerial Renders)",
        highlightsFa =
          listOf(
            "پوشش هر ۱۳ زیرمجموعه چادرملو با فیلتر دسته‌ای (نیروگاه‌ها، صنعتی و فولاد، معدن) و مختصات واقعی GPS",
            "حالت ماهواره زنده گوگل‌مپ (ترکیبی / ماهواره / Esri پشتیبان) با زوم نزدیک ساختمان (z=21)، تغییر زاویه مایل سه‌بعدی و پرواز مستقیم به ساختمان‌های شماره‌دار",
            "حالت رندر سه‌بعدی هوایی آفلاین با بزرگ‌نمایی چندلمسی ۱× تا ۸×، نمایش تمام‌صفحه و پین‌های تعاملی + حالت Google Earth 3D با زاویه ۶۰° و لینک باز کردن مستقیم در اپ‌های گوگل",
            "به‌روزرسانی کامل بخش‌های درباره، تنظیمات، راهنما، تست‌های واحد و مستندات Readme.MD همگام با نسخه ۵۴",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 53,
        versionLabel = "53.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-23",
        headlineFa = "تولید ۱۲ نقشه سه‌بعدی ایزومتریک (CAD 3D) برای تمام بخش‌های نیروگاه سیکل ترکیبی و خورشیدی",
        headlineEn = "Generated 12 3D Isometric CAD Blueprints for All Combined Cycle & Solar Power Plant Sections",
        highlightsFa =
          listOf(
            "سیکل ترکیبی سرو (۸ نقشه): اسکید لوب‌اویل (MBV/MKV)، هیدرولیک ۱۶۰ بار (MBX)، دوگانه‌سوز گاز/گازوئیل (MBP/MBN)، هوای ورودی و ضدسرج (MBL/MBA)، توربین V94.2 + CCW + پروپان (MBA/MPR/MBQ)، بویلر HRSG + BFWP (HAD/LAC)، توربین بخار + بای‌پس + ACC (MAC/MAN/MAW/MAG) و کلیدخانه ۴۰۰kV/GSU (BAT/BBE)",
            "نیروگاه‌های خورشیدی چادرملو (۴ نقشه): آرایه PV Half-Cell و اینورتر KACO (50PVS/50BRU)، ردیاب تک‌محوره DEGER EKS1 (50PVT)، تابلو ACCB و پست کمپکت ۲۵۰۰kVA (50BFA/50BAT) و سولارواش ۶ جکه + هواشناسی Lufft/IPC (50PWS/50CYA)",
            "پیاده‌سازی نمایشگر تعاملی با خطوط راهنما، پین‌های شماره‌دار، بزرگ‌نمایی تمام‌صفحه و راهنمای فنی مستخرج از PDFهای ارسالی و منابع استاندارد اینترنتی",
            "افزودن میانبر «نقشه‌های سه‌بعدی» به کتابخانه و تب «۵. نقشه سه‌بعدی (CAD)» داخل صفحه جزئیات هر تجهیز همراه با به‌روزرسانی درباره، تنظیمات، راهنما و Readme.MD",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 52,
        versionLabel = "52.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-23",
        headlineFa = "حذف موقت ChatGPT، افزودن تمام مدل‌های گوگل جمنای با برچسب رایگان/پولی و بررسی اشتراک حساب گوگل",
        headlineEn = "Removed ChatGPT, Added Full Google Gemini Model Catalog with Tier Badges & Google Plan Check",
        highlightsFa =
          listOf(
            "حذف کامل ارائه‌دهنده OpenAI / ChatGPT و کلید OPENAI_API_KEY و تمرکز یکپارچه بر هوش مصنوعی گوگل با Firebase AI Logic + App Check",
            "افزودن تمام ۱۰ مدل فعال هوش مصنوعی گوگل با برچسب شفاف کنار هر مدل: رایگان (Hydrogen، Flash Lite، Flash، TTS)، پولی • پلاس (Nano Banana 2 Lite)، پولی • پرو (Argon، Neon، Nano Banana 2.1، Nano Banana Pro) و پولی • اولترا (Carbon)",
            "افزودن کارت بررسی اشتراک گوگل در تنظیمات هوش مصنوعی با امکان ورود واقعی گوگل، بازخوانی مجوز ثبت‌شده روی سرور، نمایش شفاف محدودیت API گوگل وان و لینک مشاهده طرح‌های گوگل",
            "به‌روزرسانی کامل بخش‌های درباره، تنظیمات، راهنما، تست‌های واحد و مستندات Readme.MD همگام با نسخه ۵۲",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 51,
        versionLabel = "51.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-23",
        headlineFa = "حذف نوار تب‌ها، منوی یکپارچه در صفحه اصلی و دسته‌بندی اختصاصی ۸ بخش تنظیمات",
        headlineEn = "Tab-Free Home Hub Menu & Organized 8-Section Settings Architecture",
        highlightsFa =
          listOf(
            "حذف کامل نوار تب پایین و NavigationRail و تجمیع ورود به کتابخانه، سامانه‌ها، پروفایل، راهنما، تنظیمات و درباره در صفحه اصلی (خانه)",
            "بازطراحی صفحه تنظیمات به صورت منوی مربعی دوتایی با ۸ بخش مجزا و مستقل تا هر تنظیم بدون تکرار در صفحه اختصاصی خودش قرار گیرد",
            "حفظ قفل دسترسی مهمان روی کاشی‌های کتابخانه، سامانه‌ها و پروفایل با نشان قفل طلایی و بازگشت آسان به صفحه اصلی",
            "به‌روزرسانی کامل بخش‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۵۱",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 50,
        versionLabel = "50.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-19",
        headlineFa = "بهینه‌سازی سرعت بارگذاری با کاشی‌های مربعی دوتایی آیکون و عنوان در تمامی صفحات داخلی",
        headlineEn = "Faster Loading with 2-Column Compact Square Icon Tiles Across All Sub-Pages",
        highlightsFa =
          listOf(
            "حفظ کارت‌های عکس‌دار فقط در صفحه اول (خانه) و تبدیل تمامی صفحات دیگر به کاشی‌های مربعی کوچک‌تر با آیکون و عنوان بخش",
            "چیدمان دوتایی (دو مربع کنار هم) در تمامی اندازه‌های صفحه نمایش برای مجتمع صنعتی، نیروگاه‌ها، نیروگاه‌های خورشیدی، نمودارهای تولید، سامانه‌ها و درختواره تجهیزات",
            "جایگزینی بنر عکس سنگین بالای صفحه معرفی واحدها و جزئیات تجهیزات با کارت هدر سبک آیکون‌دار",
            "به‌روزرسانی کامل تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۵۰",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 49,
        versionLabel = "49.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-19",
        headlineFa = "ساده‌سازی صفحه اول بخش‌ها (فقط معرفی و لوکیشن پایین صفحه) و انتقال درختواره تجهیزات به صفحه اول کتابخانه",
        headlineEn = "Simplified Unit Pages (Intro + Bottom Location) & Equipment Tree Directly on Library Home",
        highlightsFa =
          listOf(
            "نمایش تنها کارت معرفی و موقعیت مکانی گوگل‌مپ در پایین صفحه اول تمام بخش‌ها و واحدهای صنعتی، معدنی و نیروگاهی با حذف تمامی کاشی‌ها و بلوک‌های اضافی",
            "حذف مقالات تخصصی، آموزش KKS و آموزش تخصصی از کتابخانه و انتقال مستقیم بخش «درختواره تجهیزات» به صفحه اول کتابخانه",
            "حفظ دسترسی سریع به آزمون تخصصی، جستجوی دوگانه/بارکد و دستیار هوش مصنوعی از نوار ابزار فشرده بالای صفحه کتابخانه",
            "بهبود پایداری رابط کاربری در چرخش صفحه و صفحه نمایش‌های کوچک با BoxWithConstraints و نگهداری بهینه مسیر درختواره",
            "به‌روزرسانی کامل تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۴۹",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 48,
        versionLabel = "48.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-15",
        headlineFa = "بخش جامع «آموزش KKS» (بدون حذف حتی یک کلمه از جزوه‌ها) و اصلاح کامل KKS بلوک ۱ و ۲ نیروگاه چادرملو",
        headlineEn = "Dedicated KKS Training Section & Full Block 1/Block 2 KKS Standardization",
        highlightsFa =
          listOf(
            "ایجاد بخش اختصاصی «آموزش KKS» در کتابخانه و تب آموزش با پوشش خط‌به‌خط ۱۴ صفحه KKS توربین گاز (طرح نیام)، ۴ صفحه KKS توربین بخار و جداول کامل F0/F1/F2/F3/F11/A1+A2/An و سیگنال‌های DCS",
            "استانداردسازی کل کدهای KKS مجموعه مطابق بلوک‌بندی سرو چادرملو: بلوک ۱ (واحدهای گازی G11=11 و G12=12، واحد بخار S1=10)، بلوک ۲ (G21=21، G22=22، S2=20) و مشترکات/پست ارفع (00)",
            "تصحیح کامل کدهای سیستم خنک‌کاری بسته (MPR)، اگزوز/دایورتر (MBR)، کلیدخانه‌های ۶.۶kV و ۴۰۰V (BBE/BFE/BFA/BFB)، باتری‌ها (11BUB/12BUB/10BUB) و بریکرهای ژنراتور (11BAC01/12BAC01/10BAC01)",
            "رفع خطاهای متنی (Closed Cooling Water، «واحد ۵۱» در پیش‌نمایش فونت تنظیمات، شمارنده دوره‌ها و تگ‌های KKS راهنما) و افزودن تست‌های واحد KKS",
            "به‌روزرسانی کامل تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۴۸",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 47,
        versionLabel = "47.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-14",
        headlineFa = "تصویر چندمنبعی گوشی (سازنده + مرجع گوگل) و کارت‌های بازشوی پیش‌فرض بسته در دستگاه‌های متصل",
        headlineEn = "Multi-Source Phone Photos (Manufacturer + Google CDN) & Collapsible Connected Device Cards",
        highlightsFa =
          listOf(
            "بارگذاری چندمنبعی عکس گوشی از سایت رسمی سازنده (مانند سامسونگ)، مرجع گوگل (بدون نیاز به فیلترشکن در صورت محدودیت سایت سازنده)، ویکی‌پدیا و CDN پشتیبان با تلاش خودکار متوالی",
            "پیش‌فرض بسته‌شدن بخش «دستگاه های متصل» هم‌شکل سایر آکاردئون‌های تب درباره",
            "ایجاد کادر بازشوی مجزا و پیش‌فرض بسته برای هر دستگاه متصل به‌طوری که با لمس هر گوشی مشخصات کامل (نسخه برنامه، سریال، مدل، اندروید، لوکیشن، IP و شبکه سیم‌کارت) نمایش داده شود",
            "به‌روزرسانی کامل تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۴۷",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 46,
        versionLabel = "46.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-14",
        headlineFa = "بخش «دستگاه های متصل» در درباره با نمایش مشخصات کامل گوشی، عکس اینترنتی و همگام‌سازی ابری",
        headlineEn = "Connected Devices Section in About with Live Telemetry, Online Phone Photo & Multi-Device Sync",
        highlightsFa =
          listOf(
            "افزودن بخش «دستگاه های متصل» پایین دسترسی‌ها و حریم خصوصی در تب درباره، با نمایش دستگاه فعلی به‌صورت پیش‌فرض و نشان «این دستگاه»",
            "نمایش مشخصات کامل هر گوشی متصل با آیکون اختصاصی: نام کامل و برند همراه با عکس گوشی از اینترنت، نسخه برنامه نصب‌شده، سریال نامبر، مدل نیم گوشی، نسخه اندروید، لوکیشن، IP و شبکه سیم‌کارت (همراه اول، ایرانسل و...)",
            "پشتیبانی از همگام‌سازی چنددستگاهی بین گوشی‌های واردشده به یک حساب پرسنلی همراه با قوانین امنیتی ابری",
            "به‌روزرسانی کامل تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۴۶",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 45,
        versionLabel = "45.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-14",
        headlineFa = "قفل دسترسی مهمان برای تب پروفایل (همگام با کتابخانه و سامانه‌ها)",
        headlineEn = "Guest Access Lock Added to Profile Tab Alongside Library & Systems",
        highlightsFa =
          listOf(
            "افزودن قفل دسترسی مهمان روی تب پروفایل همراه با نمایش فرم ورود فوری پرسنل و آیکون قفل روی نوار پایین و ریل ناوبری",
            "بازگشایی یکپارچه پروفایل، کتابخانه و سامانه‌ها بلافاصله پس از احراز هویت پرسنلی از درون هر یک از تب‌های قفل‌شده",
            "به‌روزرسانی کامل محتوای تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD مطابق نسخه ۴۵",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 43,
        versionLabel = "43.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-14",
        headlineFa = "احراز هویت دقیق پرسنل، پروفایل خودکار و فرم «گزارش خطا» با ارسال به توسعه‌دهنده",
        headlineEn = "Verified Personnel Authentication, Auto Profile Binding & Developer Error Reporting",
        highlightsFa =
          listOf(
            "ثبت و تطبیق دقیق اطلاعات پرسنلی با درج خودکار نام و سمت سازمانی در پروفایل کاربری بلافاصله پس از ورود",
            "نمایش پیام مجزا برای خطاهای ورود: «شماره همراه اشتباه است.»، «کد ملی اشتباه است.» و در صورت اشتباه بودن هر دو پیام «شما جز پرسنل نمی باشید»",
            "افزودن لینک کوچک «گزارش خطا» زیر پیام عدم احراز با پرکردن خودکار کد ملی و شماره همراه واردشده، کادر توضیحات و دکمه «ارسال به توسعه‌ دهنده»",
            "به‌روزرسانی کامل بخش‌های درباره، تنظیمات، راهنما و مستندات Readme.MD مطابق نسخه ۴۳",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 42,
        versionLabel = "42.0",
        jalaliDate = toPersianDigits(JalaliCalendarHelper.todayJalali().formatted()),
        gregorianDate = "2026-12-14",
        headlineFa = "انتقال مقالات تخصصی به کتابخانه، قفل کتابخانه و سامانه‌ها برای مهمان و ساده‌سازی صفحه ورود",
        headlineEn = "Technical Articles Moved to Library, Guest Lock on Library & Systems, Minimal Login Gate",
        highlightsFa =
          listOf(
            "انتقال کادر مقالات تخصصی از صفحه اصلی به داخل تب کتابخانه با کاشی اختصاصی ۱۲ مقاله (پایش روغن و توربین، تولید فولاد ایران و فناوری PERED)",
            "قفل شدن بخش سامانه‌ها علاوه بر بخش کتابخانه برای دسترسی مهمان، با قرارگیری فرم ورود پرسنل در هر دو بخش قفل‌شده برای باز کردن فوری دسترسی",
            "ساده‌سازی کادر ورود ابتدای برنامه و حذف متن‌های توضیحی جزیی دسترسی‌های پرسنل و مهمان",
            "به‌روزرسانی محتوای تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۴۲",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 41,
        versionLabel = "41.0",
        jalaliDate = "۱۴۰۵/۰۹/۲۴",
        gregorianDate = "2026-12-14",
        headlineFa = "ورود اجباری پرسنل/مهمان، قفل کتابخانه مهمان، ۱۲ مقاله تخصصی (روغن، فولاد ایران و PERED) و پاکسازی نوار بالا",
        headlineEn = "Mandatory Personnel/Guest Login Gate, Guest Library Lock, 12 Technical Articles & Clean HUD",
        highlightsFa =
          listOf(
            "حذف کامل شاخص‌های قلب، سکه، انرژی، سطح (XP/Lv) و باکس خوش‌آمدگویی کاربر مهمان از صفحه اصلی و نوار بالا",
            "پیاده‌سازی صفحه ورود اجباری با انتخاب پرسنل (کد ملی ۱۰ رقمی + شماره همراه + دکمه ورود) و مهمان؛ دسترسی کامل پرسنل و قفل بودن بخش کتابخانه برای مهمان",
            "افزودن ۱۲ مقاله تخصصی در بخش‌های آموزش و معرفی: پایش وضعیت و آنالیز روغن توربین، وارنیش، ESD، ISO 4406، ویسکوزیته، فیلتر، فیلتراسیون هوا و برنر V94.2، ارتعاشات ISO 10816، روش‌های تولید فولاد ایران و فناوری بومی احیای مستقیم PERED",
            "به‌روزرسانی کامل محتوای تب‌های درباره، تنظیمات، راهنما و مستندات Readme.MD همگام با نسخه ۴۱",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 35,
        versionLabel = "35.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۹",
        gregorianDate = "2026-04-18",
        headlineFa = "همگام‌سازی خودکار نسخه فعلی و آتی در تغییرات اخیر، تکمیل ۱۹ دوره PDF و عکس‌های میان‌متنی زیربخش‌ها",
        headlineEn = "Auto-Synced Version Changelog (v35+), Full 19-Course Training Academy & Inline Story Photos",
        highlightsFa =
          listOf(
            "اضافه‌شدن همگام‌سازی هوشمند BuildConfig به بخش «تغییرات اخیر» تا نسخه فعلی (۳۵) و تمامی نسخه‌های آینده بلافاصله پس از انتشار در تاریخچه و دسته‌بندی ۱۰ تایی نمایش داده شوند",
            "تثبیت و دسترسی کامل به ۱۹ دوره آموزشی PDF (از جمله جزوه ۲۶۸ صفحه‌ای، کتاب ۵۸۹ صفحه‌ای توربین بخار E-Type و مرجع جامع توربین گاز SGT5-2000E) به همراه واژه‌نامه ۱۳۵ اصطلاحی و ۲۲ منبع در بخش درباره",
            "بهبود نمایش متون، کاهش فاصله اضافی جملات و افزودن بنرهای تصویری مرتبط در بخش معرفی، روند فرآیند و نکات بهره‌برداری نیروگاه سیکل ترکیبی سرو و سایر واحدها",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 34,
        versionLabel = "34.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۸",
        gregorianDate = "2026-04-17",
        headlineFa = "انتقال کامل ۳ کتاب مرجع جدید به آموزش (۱۹ دوره PDF / ۱٬۲۲۶ صفحه جدید)، واژه‌نامه ۱۳۵ اصطلاحی و عکس‌های میان‌متنی زیربخش‌ها",
        headlineEn = "3 New Complete Engineering PDF Books (19 Courses), 135-Term Glossary & Inline Story Photos in Unit Details",
        highlightsFa =
          listOf(
            "افزودن ۳ دوره جامع جدید بر اساس سه فایل مرجع ارسالی (مجموع ۱۹ دوره PDF و ۲۲ مستند): جزوه ۲۶۸ صفحه‌ای بهره‌برداری نیروگاه سیکل ترکیبی (KKS، لوب‌اویل، SFC، FUM، AVR/PSS و CBM)، کتاب ۵۸۹ صفحه‌ای بهره‌برداری توربین بخار زیمنس E-Type (۱۹ فصل کامل شامل دایورتر دمپر، ACS/MCS، ATT و بویلر کمکی پکمن) و مرجع جامع توربین گاز SGT5-2000E (۱۶ فصل + پیوست اختصارات)",
            "افزودن ۱۰ اصطلاح تخصصی جدید از کتابچه‌های مرجع به واژه‌نامه طبقه‌بندی‌شده (ارتقا از ۱۲۵ به ۱۳۵ اصطلاح)",
            "بهبود خوانایی، فشرده‌سازی اصولی فاصله جملات و افزودن بنرهای عکس مرتبط میان مراحل فرآیند و نکات بهره‌برداری در زیربخش‌های صفحه اصلی به‌ویژه نیروگاه سیکل ترکیبی سرو",
            "به‌روزرسانی فهرست منابع در بخش درباره، راهنما و مستندات برنامه مطابق نسخه ۳۴",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 33,
        versionLabel = "33.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۶",
        gregorianDate = "2026-04-15",
        headlineFa = "انتقال کامل ۱۴ کتابچه جدید به آموزش (۱۶ دوره PDF)، واژه‌نامه ۱۲۵ اصطلاحی و درختواره کامل بخار، بویلر، ACC و Key SLD",
        headlineEn = "Full Integration of All 14 New Engineering PDFs (16 Courses), 125-Term Glossary & Steam/HRSG/ACC/SLD Tree",
        highlightsFa =
          listOf(
            "افزودن ۱۱ دوره جامع جدید به کتابخانه آموزش (مجموع ۱۶ دوره PDF) با جستجو و فیلتر تخصصی: نقشه‌های Key SLD، نقشه‌خوانی P&ID ISA S5.1، کندانسور ACC (۷۹ص)، بای‌پس HP/LP (۳۴ص)، آب‌بند MAW (۲۶ص)، درین MAL (۲۵ص)، بویلر HRSG (۷۵ص)، BFWP (۲۰ص)، SGC استارت و Hood Spray (۹۱ص)، کنترل تنش TSE (۳۰ص) و کنترلر STC FM458 (۳۹ص)",
            "گسترش درختواره کاشی تجهیزات با گره‌های کامل SGC 01–35، چهار حفاظت اصلی توربین بخار، معیارهای X1–X10 و Z1–Z5، پمپ ۵ طبقه CEP، مخزن VDT/CRT، اجکتورهای Hogging/Holding، ۱۱ خط درین MAL، ۱۹ تریپ HRSG، ۱۲ تریپ BFWP و تابلوهای برق 00BCC تا 12BBE",
            "ارتقای واژه‌نامه طبقه‌بندی‌شده از ۹۸ به ۱۲۵ اصطلاح تخصصی با تلفظ IPA و توضیح هوش مصنوعی",
            "به‌روزرسانی کامل بخش‌های راهنما، درباره، تنظیمات و مستندات Readme.MD مطابق نسخه ۳۳",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 32,
        versionLabel = "32.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۵",
        gregorianDate = "2026-04-14",
        headlineFa = "ارتقا به سوپر اپلیکیشن چادرملو، بخش جامع آموزش با درختواره کاشی، کدگذاری دوگانه CH/زیمنس KKS و ادغام بارکد در جستجو",
        headlineEn = "Chadormalu Super App Rebrand, Hierarchical Training Hub, Dual CH/Siemens KKS Coding & Unified Search",
        highlightsFa =
          listOf(
            "به‌روزرسانی عنوان درون‌برنامه‌ای به «سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو» با حفظ نام اصلی برنامه در صفحه اپ‌های اندروید",
            "افزودن بخش جامع «آموزش» در کتابخانه شامل درختواره کاشی تعاملی (صنعت/معدن -> واحد -> سامانه -> تجهیز) به همراه معرفی، دیتاشیت، نکات بهره‌برداری و نقشه‌های P&ID، الکتریک SLD و ابزاردقیق",
            "انتقال و طبقه‌بندی کامل دوره‌های آموزشی ۵ کتابچه PDF فنی (توربین گاز SGT5، روغن، ترنینگ‌گیر، خورشیدی امید و سولارواش) داخل بخش آموزش",
            "پیاده‌سازی سیستم کدگذاری دوگانه تجهیزات (کد چادرملو CH-IND/MIN-* و کد استاندارد زیمنس KKS) با پشتیبانی جستجو بر اساس هر دو کد و کدهای قبلی",
            "دسته‌بندی تخصصی واژه‌نامه ۹۸ اصطلاحی در ۶ گروه (نیروگاه سیکل ترکیبی، خورشیدی، معدن، گندله‌سازی، احیا و فولادسازی، برق و ابزاردقیق)",
            "ادغام کامل بارکدخوان دوربین و بارکدساز صنعتی داخل بخش جستجوی تجهیزات و ساده‌سازی باکس‌های صفحه اصلی و وضعیت بسته پیش‌فرض جزئیات تاریخچه",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 31,
        versionLabel = "31.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۴",
        gregorianDate = "2026-04-13",
        headlineFa = "آپدیت کم‌حجم و تفاضلی گوگل‌پلی (AAB ABI/DPI Splits + R8 + Play In-App Updates)",
        headlineEn = "Google Play Differential Delta Updates (AAB Splits, R8 & Play In-App Updates)",
        highlightsFa =
          listOf(
            "فعال‌سازی تفکیک هوشمند معماری CPU (ABI) و تراکم نمایشگر (DPI) در بسته‌های Android App Bundle همراه با فشرده‌سازی R8",
            "ادغام Google Play App Update SDK و کارت وضعیت آپدیت تفاضلی در بخش درباره تا هنگام انتشار نسخه جدید فقط حجم تغییرات دانلود شود",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 30,
        versionLabel = "30.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۳",
        gregorianDate = "2026-04-12",
        headlineFa = "افزودن پست ۲۳۰ کیلوولت ارفع، اصلاح لوگوی سامانه‌ها و ساده‌سازی صفحه اصلی",
        headlineEn = "230kV Arfa Substation Integration, Real Systems Logos & Home Screen Cleanup",
        highlightsFa =
          listOf(
            "افزودن اطلاعات کامل فنی و موقعیت گوگل‌مپ پست ۲۳۰ کیلوولت ارفع کنار نیروگاه سرو در زیرمجموعه مجتمع صنعتی",
            "اصلاح تصویر و لوگوی اختصاصی سامانه‌های سه‌گانه (تچاد، ورزش چادرملو و آسان خرید) مطابق وب‌سایت رسمی",
            "حذف کادرهای اضافه خوش‌آمدگویی، دسترسی سریع واحدها و باکس محاسبات صفحه اصلی برای تمرکز بر مجتمع‌ها",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 29,
        versionLabel = "29.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۲",
        gregorianDate = "2026-04-11",
        headlineFa = "همگام‌سازی نسخه انتشار گوگل‌پلی و بهبود پایداری پیکربندی",
        headlineEn = "Google Play Release Versioning & Build Stability Update",
        highlightsFa = listOf("تنظیم versionCode جدید برای انتشار در کنسول گوگل‌پلی و تثبیت ساختار صفحه اصلی"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 28,
        versionLabel = "28.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۱",
        gregorianDate = "2026-04-10",
        headlineFa = "تفکیک ۴ نیروگاه خورشیدی چادرملو و جداسازی کامل شرکت‌های صنعتی و فولادی با گوگل‌مپ",
        headlineEn = "Separation of 4 Solar Power Plants & Industrial/Steel Companies with Google Maps",
        highlightsFa =
          listOf(
            "تفکیک ۴ نیروگاه خورشیدی چادرملو (۱۰MW امید ترکردار، خورشیدی ثابت پرتو/امید ۲، نیروگاه خورشیدی بهاباد و ۱۰۰MW خضرآباد) هر یک در بخش مجزا همراه با لینک گوگل‌مپ و تصاویر",
            "جداسازی کامل شرکت‌های مجتمع صنعتی و زنجیره فولاد (کچاد، ارفع، غدیر ایرانیان، سی‌پی‌جی پارس و سرمد ابرکوه) با موقعیت مکانی و جزئیات",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 27,
        versionLabel = "27.0",
        jalaliDate = "۱۴۰۴/۰۱/۲۰",
        gregorianDate = "2026-04-09",
        headlineFa = "تحول بزرگ استودیوی ۳بعدی، هوش مصنوعی دوگانه (Gemini + ChatGPT)، Cloud TTS، ۹۳ قهرمان و ۱۰۰ دستاورد",
        headlineEn = "3D Theme Engine, Dual AI + Cloud TTS, 93 Heroes, 100 Achievements & Settings Studio",
        highlightsFa =
          listOf(
            "معماری Navigation Compose Type-Safe + ناوبری تطبیقی Rail/Bar و انیمیشن‌های با مقیاس سرعت پویا (عادی، سریع، توربو)",
            "سیستم سه‌زبانه زنده (فارسی رسمی، فارسی خودمونی هوشمند متناسب با سن/جنسیت، انگلیسی) با تغییر خودکار RTL/LTR",
            "۱۰+۱ پالت رنگی سه‌بعدی (کاشی فیروزه‌ای و چوب سلطنتی) + انتخاب‌گر زنده رنگ Hex + ۶ فونت باندل‌شده و ورود فونت دلخواه",
            "استودیوی هوش مصنوعی دوگانه: Google Gemini (Firebase AI + App Check) و OpenAI ChatGPT همراه با ۷ شخصیت و عمق تفکر",
            "گوینده صوتی ابری داخلی (Cloud AI TTS) بدون نیاز به بسته TTS فارسی گوشی، با خواندن قطعه‌ای متن‌های طولانی و خوش‌آمدگویی هوشمند",
            "پایشگر زنده وضعیت VPN (NetworkCallback دوگانه)، موتور موسیقی ۲۰ قطعه‌ای و ۸ پک صدا، تقویم جلالی، احراز هویت گوگل/OTP و اشتراک APK/XAPK/AAB",
          ),
      ),
      ChangelogReleaseEntry(
        versionNumber = 26,
        versionLabel = "26.0",
        jalaliDate = "۱۴۰۴/۰۱/۱۰",
        gregorianDate = "2026-03-30",
        headlineFa = "تبدیل بخش سامانه‌ها به کاشی‌های عکس‌دار هماهنگ با طراحی کل برنامه",
        headlineEn = "Systems Hub Upgraded to Photo Tile Cards",
        highlightsFa = listOf("تبدیل سامانه‌های ورزش چادرملو، تچاد و آسان خرید به کاشی‌های عکس‌دار"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 25,
        versionLabel = "25.0",
        jalaliDate = "۱۴۰۴/۰۱/۰۵",
        gregorianDate = "2026-03-25",
        headlineFa = "حذف کامل نوارهای تب افقی و تبدیل همه زیرمجموعه‌ها به کاشی‌های عکس‌دار",
        headlineEn = "Unified Photo-Tile Grid Architecture Across All Divisions",
        highlightsFa = listOf("یکپارچه‌سازی دسترسی سریع صفحه اصلی، کتابخانه، تجهیزات و ۱۸ بخش سیکل ترکیبی به کاشی‌های عکس‌دار"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 24,
        versionLabel = "24.0",
        jalaliDate = "۱۴۰۳/۱۲/۲۵",
        gregorianDate = "2026-03-15",
        headlineFa = "کاشی‌سازی زیرمجموعه‌های واحدها (معرفی، تجهیزات، نکات بهره‌بردار و سولارواش/HSE)",
        headlineEn = "Photo-Tile Navigation Inside Unit Details",
        highlightsFa = listOf("ناوبری مرحله‌ای با بازگشت مستقیم و نمایش منظم اسلایدها"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 23,
        versionLabel = "23.0",
        jalaliDate = "۱۴۰۳/۱۲/۲۰",
        gregorianDate = "2026-03-10",
        headlineFa = "بهینه‌سازی سرعت ۸ برابری تصاویر و تفکیک ۱۸ اسلاید مجزا برای سیکل ترکیبی سرو",
        headlineEn = "8x Asset Optimization & 18 Combined-Cycle Slides",
        highlightsFa = listOf("بهینه‌سازی حجم تصاویر، بارگذاری Coil و تفکیک بخش‌های ۱ تا ۳ توربین و بویلر"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 22,
        versionLabel = "22.0",
        jalaliDate = "۱۴۰۳/۱۲/۱۵",
        gregorianDate = "2026-03-05",
        headlineFa = "تصویر اختصاصی برای ۲۶ تجهیز صنعتی و بخش کامل دیتاشیت‌های سازندگان",
        headlineEn = "Dedicated Photos for 26 Equipment + Manufacturer Datasheets",
        highlightsFa = listOf("دیتاشیت تجهیزات KACO، DEGER، Trina، Lufft، SGT5-2000E، VM600 و MIDREX"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 21,
        versionLabel = "21.0",
        jalaliDate = "۱۴۰۳/۱۲/۱۰",
        gregorianDate = "2026-02-28",
        headlineFa = "بازطراحی صفحه اصلی و جداسازی ساختار معدن و مجتمع صنعتی",
        headlineEn = "Home Screen Restructuring & Clean Complex Hub",
        highlightsFa = listOf("ایجاد ساختار شفاف معرفی -> تجهیزات -> نکات بهره‌بردار"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 20,
        versionLabel = "20.0",
        jalaliDate = "۱۴۰۳/۱۲/۰۵",
        gregorianDate = "2026-02-23",
        headlineFa = "افزودن کتابچه‌های نیروگاه خورشیدی امید و ربات شستشوی سولارواش",
        headlineEn = "Solar Plant O&M Manuals & 6-Jack Solar Wash Integration",
        highlightsFa = listOf("افزودن ۵۰ ACCB، ۱۲ رویه عیب‌یابی میدانی و سولارواش سی‌پی‌جی پارس"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 19,
        versionLabel = "19.0",
        jalaliDate = "۱۴۰۳/۱۱/۲۵",
        gregorianDate = "2026-02-13",
        headlineFa = "افزودن سیستم اتوفیل گوگل/سامسونگ، رفع سایت ورزش و انیمیشن‌های روان",
        headlineEn = "Google/Samsung Autofill, WebView Cookie Fix & Motion Polish",
        highlightsFa = listOf("پشتیبانی از Autofill گذرواژه و اصلاح تنظیمات بازنشانی"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 18,
        versionLabel = "18.0",
        jalaliDate = "۱۴۰۳/۱۱/۱۵",
        gregorianDate = "2026-02-03",
        headlineFa = "مستندسازی جامع مخزن و تثبیت پایداری نسخه ۱۸",
        headlineEn = "Comprehensive Repository Documentation",
        highlightsFa = listOf("به‌روزرسانی مستندات فنی و ساختار معماری"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 17,
        versionLabel = "17.0",
        jalaliDate = "۱۴۰۳/۱۱/۰۵",
        gregorianDate = "2026-01-24",
        headlineFa = "واژه‌نامه ۶۳ اصطلاحی نیروگاهی و تشریح تخصصی توربین گاز",
        headlineEn = "Power Plant Glossary & Gas Turbine Deep Dive",
        highlightsFa = listOf("تشریح IGV، Premix/Diffusion، ترنینگ‌گیر و پایش TSI/VM600"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 16,
        versionLabel = "16.0",
        jalaliDate = "۱۴۰۳/۱۰/۲۵",
        gregorianDate = "2026-01-14",
        headlineFa = "توسعه مهندسی نیروگاه خورشیدی و تکمیل مشخصات معدن تا فولاد",
        headlineEn = "Solar Engineering & Full Mining-to-Steel Coverage",
        highlightsFa = listOf("پیکربندی On-Grid/Off-Grid و داده‌های گندله‌سازی و احیا"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 13,
        versionLabel = "13.0–15.0",
        jalaliDate = "۱۴۰۳/۱۰/۱۰",
        gregorianDate = "2025-12-30",
        headlineFa = "افزودن تب سامانه‌ها با مرورگر درون‌برنامه‌ای امن",
        headlineEn = "In-App Enterprise Systems Web Hub",
        highlightsFa = listOf("دسترسی یکپارچه به تچاد، ورزش و آسان خرید"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 10,
        versionLabel = "10.0–12.0",
        jalaliDate = "۱۴۰۳/۰۹/۲۰",
        gregorianDate = "2025-12-10",
        headlineFa = "بازطراحی نوار ناوبری و جداسازی صفحه درباره سازنده و شرکت",
        headlineEn = "Adaptive Navigation Rail & Separate About Screens",
        highlightsFa = listOf("انطباق با استانداردهای انتشار گوگل پلی"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 8,
        versionLabel = "8.0–9.0",
        jalaliDate = "۱۴۰۳/۰۹/۰۱",
        gregorianDate = "2025-11-21",
        headlineFa = "کتابخانه تجهیزات، بارکدخوان ML Kit، بارکدساز ZXing و دستیار AI",
        headlineEn = "Equipment Library, ML Kit Scanner & Gemini Assistant",
        highlightsFa = listOf("اسکن رمزینه QR و تولید برچسب تجهیزات چادرملو"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 6,
        versionLabel = "6.0–7.0",
        jalaliDate = "۱۴۰۳/۰۸/۱۵",
        gregorianDate = "2025-11-05",
        headlineFa = "پروفایل کاربری و ذخیره تنظیمات با DataStore",
        headlineEn = "User Profile & Jetpack DataStore Persistence",
        highlightsFa = listOf("نشان‌گذاری واحدها و تغییر اندازه قلم"),
      ),
      ChangelogReleaseEntry(
        versionNumber = 1,
        versionLabel = "1.0–5.0",
        jalaliDate = "۱۴۰۳/۰۸/۰۱",
        gregorianDate = "2025-10-22",
        headlineFa = "نسخه‌های پایه معرفی مجتمع معدنی و صنعتی چادرملو",
        headlineEn = "Foundation Releases of Chadormalu Complex Companion",
        highlightsFa = listOf("معرفی واحدهای اولیه معدن، اردکان و طراحی نشان رسمی"),
      ),
    )

  val allReleases: List<ChangelogReleaseEntry> by lazy {
    val activeCode = BuildConfig.VERSION_CODE
    val activeName = BuildConfig.VERSION_NAME.ifBlank { "$activeCode.0" }
    val hasActive = staticReleases.any { it.versionNumber == activeCode }
    if (hasActive || activeCode <= 0) {
      staticReleases
    } else {
      (listOf(buildAutoCurrentRelease(activeCode, activeName)) + staticReleases)
        .sortedByDescending { it.versionNumber }
    }
  }

  val groupedTenByTen: List<ChangelogGroupSummary> by lazy {
    val maxVersion = allReleases.maxOfOrNull { it.versionNumber } ?: 35
    val maxGroupIdx = ((maxVersion - 1).coerceAtLeast(0)) / 10
    val dynamicFutureGroups =
      (maxGroupIdx downTo 4).mapNotNull { gIdx ->
        val start = gIdx * 10 + 1
        val end = (gIdx + 1) * 10
        val groupEntries = allReleases.filter { it.versionNumber in start..end }
        if (groupEntries.isEmpty()) {
          null
        } else {
          val actualMax = groupEntries.maxOf { it.versionNumber }
          ChangelogGroupSummary(
            groupIndex = gIdx,
            rangeTitleFa = "نسخه‌های ${toPersianDigits(start.toString())} تا ${toPersianDigits(actualMax.toString())} (انتشارهای تازه سوپر اپلیکیشن)",
            rangeTitleEn = "Versions $start–$actualMax (Latest Releases)",
            shortSummaryFa = groupEntries.first().headlineFa,
            entries = groupEntries,
          )
        }
      }

    val group3Entries = allReleases.filter { it.versionNumber in 31..40 }
    val topInGroup3 = group3Entries.maxOfOrNull { it.versionNumber } ?: 35

    dynamicFutureGroups +
      listOf(
        ChangelogGroupSummary(
          groupIndex = 3,
          rangeTitleFa = "نسخه‌های ۳۱ تا ${toPersianDigits(topInGroup3.toString())} (دوره ۳بعدی، آب‌وهوای زنده، ۲۰ PDF و آزمون ۱۰۰۰ سوالی)",
          rangeTitleEn = "Versions 31–$topInGroup3 (3D UI, Live Weather, 20 PDFs & 1000-Q Exam Bank)",
          shortSummaryFa = "تحول UI/UX سه‌بعدی با ۵ سبک کادر و ۶ آب‌وهوای زنده، ۲۰ دوره تمام‌متن PDF در ۵ شاخه، بانک آزمون ۱۰۰۰ سوالی تستی/تشریحی و مبدل‌های متن.",
          entries = group3Entries,
        ),
        ChangelogGroupSummary(
          groupIndex = 2,
          rangeTitleFa = "نسخه‌های ۲۱ تا ۳۰ (دوره خورشیدی، ۳بعدی و هوش مصنوعی دوگانه)",
          rangeTitleEn = "Versions 21–30 (Solar, AI & 3D Tile Era)",
          shortSummaryFa = "تفکیک ۴ نیروگاه خورشیدی و شرکت‌های صنعتی + پست ارفع، تحول رابط ۳بعدی سه‌زبانه، AI دوگانه و Cloud TTS، ۹۳ قهرمان و کاشی‌سازی کل واحدها.",
          entries = allReleases.filter { it.versionNumber in 21..30 },
        ),
        ChangelogGroupSummary(
          groupIndex = 1,
          rangeTitleFa = "نسخه‌های ۱۱ تا ۲۰ (دوره مهندسی نیروگاه و اتوفیل)",
          rangeTitleEn = "Versions 11–20 (Plant Engineering Era)",
          shortSummaryFa = "افزودن دستورالعمل‌های نیروگاه خورشیدی و سولارواش، واژه‌نامه ۷۵ اصطلاحی، تشریح توربین گاز، تب سامانه‌ها و اتوفیل گوگل/سامسونگ.",
          entries = allReleases.filter { it.versionNumber in 11..20 },
        ),
        ChangelogGroupSummary(
          groupIndex = 0,
          rangeTitleFa = "نسخه‌های ۱ تا ۱۰ (دوره هسته و کتابخانه فنی)",
          rangeTitleEn = "Versions 1–10 (Core & Library Era)",
          shortSummaryFa = "ساختار پایه معدن و صنعت، کتابخانه تجهیزات، بارکدخوان و بارکدساز، دستیار هوشمند، پروفایل و ذخیره‌سازی DataStore.",
          entries = allReleases.filter { it.versionNumber in 1..10 },
        ),
      )
  }
}
