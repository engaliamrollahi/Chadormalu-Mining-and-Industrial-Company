package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ai.CloudTtsEngine
import com.example.data.UserPreferencesState
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import com.example.ui.theme.adaptiveColor

private data class AboutFeatureSpec(
  val number: Int,
  val title: String,
  val desc: String,
  val icon: ImageVector,
  val color: Color,
)

private val chadormaluFeatures =
  listOf(
    AboutFeatureSpec(1, "۱. پوشش کامل زنجیره ارزش چادرملو", "از معدن روباز ساغند، سنگ‌شکن ژیراتوری و کنسانتره ۱۰+ میلیون تنی تا گندله ۳.۴ م.ت، احیا مستقیم ۱.۵۵ م.ت و فولادسازی ۱ م.ت.", Icons.Rounded.Factory, IndustrialCyan),
    AboutFeatureSpec(2, "۲. نیروگاه خورشیدی امید و سولارواش", "۲۸٬۶۸۴ پنل Half-Cell، ۲۰۲ اینورتر KACO، ۵۰ کمباینرباکس ACCB با نقشه، ترکر DEGER، ۱۲ رویه عیب‌یابی و ربات سولارواش ۶ جکه.", Icons.Rounded.WbSunny, SolarSunGold),
    AboutFeatureSpec(3, "۳. نیروگاه سیکل ترکیبی سرو (بلوک ۱ و ۲) و Key SLD", "پوشش کامل بلوک ۱ (G11=11، G12=12، S1=10)، بلوک ۲ (G21=21، G22=22، S2=20) و مشترکات (00)؛ V94.2، بویلر HRSG و ۱۹ تریپ، BFWP، توربین بخار (SGC 01–35، TSE، FM458)، بای‌پس، MAW/MAL و ACC.", Icons.Rounded.ViewCarousel, Color(0xFF38BDF8)),
    AboutFeatureSpec(4, "۴. معرفی و نمودارهای تولید انرژی", "کارت‌های اطلاعاتی مقایسه‌ای نیروگاه‌ها به همراه نمودار ۲۴ ساعته شبانه‌روز، روند ۱۲ ماهه و سهم ظرفیت ۵۰۲ مگاواتی و پست ۲۳۰kV ارفع.", Icons.Rounded.BarChart, EmeraldEco),
    AboutFeatureSpec(5, "۵. پیمایش ۳بعدی با بروزرسانی درون‌برنامه‌ای گیت‌هاب (۱۰ سطح گرافیک)", "موتور OpenGL ES 2.0 با ۱۰ سطح گرافیکی، بنچمارک واقعی GPU، پارسر GLB و بروزرسانی امن درون‌برنامه‌ای (مجزا از گوگل‌پلی) از مسیر dlc/walkthrough_3d/source در مخزن گیت‌هاب با بررسی SHA-256.", Icons.Rounded.PhotoLibrary, ChadormaluAmber),
    AboutFeatureSpec(6, "۶. صفحه اصلی خلوت با بازشدن کشویی درجای صنعت و معدن", "فقط بنر خوش‌آمد محوشونده ۵ ثانیه‌ای (اسم، فامیل و سمت) و دو کارت صنعتی/معدنی بدون اسکرول؛ با لمس هر بخش بدون بازشدن صفحه جدید و به‌صورت کشویی زیرمجموعه‌ها با عکس (تا نیروگاه ← خورشیدی ← ۴ سایت ← مشخصات و گالری تصاویر عمومی) نمایش داده می‌شوند + منوی شیشه‌ای ۳ ستونه بدون اسکرول شامل ۲۰ کاشی هم‌شکل (همراه با DLC Manager و خروج).", Icons.Rounded.AutoStories, Color(0xFFA78BFA)),
    AboutFeatureSpec(7, "۷. اسکنر زنده و بارکدساز صنعتی", "اسکن هم‌زمان بارکد خطی و QR با دوربین (CameraX + ML Kit) و تولید برچسب QR / Code-128 توسط ZXing در بخش جستجوی تجهیزات.", Icons.Rounded.QrCodeScanner, Color(0xFFF472B6)),
    AboutFeatureSpec(8, "۸. استودیوی کامل هوش مصنوعی گوگل (Google Gemini)", "تمام ۱۱ مدل جمنای شامل جمنای ۴ هیدروژن و جمنای ۴ هلیوم با برچسب شفاف (رایگان، پولی • پلاس، پولی • پرو و پولی • اولترا) با Firebase AI Logic + App Check و بدون نیاز به کلید API.", Icons.Rounded.SmartToy, IndustrialCyan),
    AboutFeatureSpec(9, "۹. گوینده دوگانه اصلاح‌شده + بسته‌های صوتی dlc/voice_packs", "گوینده آنلاین پیش‌فرض (جمنای ابری با تلاش مجدد هوشمند و تشخیص خودکار WAV/OGG/MP3/PCM) + موتور آفلاین Android TTS روی ترد اصلی گوشی و لینک نصب صدای فارسی سیستم، همراه با مدیریت بسته‌های داده صوتی از مسیر dlc/voice_packs گیت‌هاب.", Icons.Rounded.RecordVoiceOver, Color(0xFF2DD4BF)),
    AboutFeatureSpec(10, "۱۰. سامانه‌های رفاهی و سازمانی با اتوفیل گذرواژه گوگل", "دسترسی از منوی سه‌خطی (زیر پروفایل، قفل برای مهمان) به سامانه‌های ورزش چادرملو، تچاد، آسان خرید، بیمه معلم/البرز و پرتال سازمانی با پرشدن خودکار فرم ورود در دامنه‌های معتبر چادرملو.", Icons.Rounded.Language, Color(0xFF60A5FA)),
    AboutFeatureSpec(11, "۱۱. احراز هویت پرسنلی، دستگاه‌های متصل و قفل مهمان", "تطبیق دقیق پرسنل، فرم «گزارش خطا»، قفل مهمان روی پروفایل، سامانه‌ها، نمای سه‌بعدی و پورتال، و نمایش قطعی تصویر محلی استاندارد گوشی در «دستگاه های متصل».", Icons.Rounded.EmojiEvents, ChadormaluAmber),
    AboutFeatureSpec(12, "۱۲. تالار ۱۰۰ دستاورد و کارنامه مربی AI", "۱۰۰ دستاورد طبقه‌بندی‌شده با پیگیری پیشرفت، درصد تسلط بر مجتمع‌ها و تحلیل هوشمند کارنامه با پخش صوتی.", Icons.Rounded.EmojiEvents, Color(0xFFFBBF24)),
    AboutFeatureSpec(13, "۱۳. کارت هویت یکپارچه پرسنل با دو سمت، گوگل و پلی‌گیمز", "کارت هویت دیجیتال بازطراحی‌شده با تفکیک رسمی سمت اول و دوم (شامل دو سمت مجزای مالک: مدیر نیروگاه خورشیدی و توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو)، ادغام کامل حساب گوگل، همگام‌سازی ابری، OTP و Google Play Games در یک کارت، تفکیک ۱۷ واحد صنعتی و ۱۳ واحد معدنی و ۸۲ سمت سازمانی.", Icons.Rounded.Face, Color(0xFFFB7185)),
    AboutFeatureSpec(14, "۱۴. موتور موسیقی و افکت صوتی آفلاین", "۲۰ قطعه موسیقی سنتز‌شده بدون کپی‌رایت در ۵ ژانر و ۸ بسته افکت صوتی (SFX) با اسلایدر مجزای صدا و لرزش لمسی.", Icons.Rounded.MusicNote, Color(0xFFC084FC)),
    AboutFeatureSpec(15, "۱۵. تنظیمات ۸ بخشی خلوت و گرافیک ۱۰ سطحی", "۸ کاشی مربعی تنظیمات شامل انتخابگر ۱۰ سطحی گرافیک، گزارش بنچمارک واقعی GPU و بازگشت به سطح پیشنهادی؛ پیش‌فرض‌ها: تم مطابق سیستم، آب‌وهوای زنده خاموش و سرعت توربو.", Icons.Rounded.Palette, EmeraldEco),
    AboutFeatureSpec(16, "۱۶. نسخه ۹۱.۰: درباره توسعه دهنده، منوی ۳×۶ کامل و مرکز آپدیت", "در نسخه ۹۱.۰ عنوان «درباره» به «درباره توسعه دهنده» تغییر یافت؛ قوانین، سوالات متداول، تشکر ویژه، درباره شرکت، منابع، ویژگی‌ها، حریم خصوصی و دستگاه‌های متصل با حفظ آیکون اصلی به منوی سه‌خطی منتقل شدند و کل بخش‌های آپدیت (گیت‌هاب، گوگل‌پلی، فروشگاه‌ها و تاریخچه نسخه‌ها) در صفحه مستقل «آپدیت و بروزرسانی» تجمیع شد.", Icons.Rounded.BarChart, Color(0xFF34D399)),
    AboutFeatureSpec(17, "۱۷. نسخه ۹۲.۰: هوش مصنوعی سمت‌محور، جنسیت خودکار و طراحی یکپارچه", "انتخاب خودکار جنسیت از نام پرسنل هنگام ورود، یکسان‌سازی مهمان با «بازدید کننده سازمانی»، بازطراحی استودیوی هوش مصنوعی با سوالات شخصی‌سازی‌شده بر اساس سمت(ها)، هماهنگی کامل سامانه‌ها (بدون کادر متنی بالا)، پورتال، راهنما و تنظیمات با ظاهر و آیکون‌های گرادیانی رنگی و خلوت‌سازی پیمایش سه‌بعدی با کشوی تاشوی «ابزارها».", Icons.Rounded.SmartToy, Color(0xFF38BDF8)),
    AboutFeatureSpec(18, "۱۸. نسخه ۹۳.۰: مقیاس واقعی پیمایش ۳بعدی بر اساس گوگل‌مپ", "بزرگ‌سازی ۵ دنیای سه‌بعدی به وسعت واقعی کیلومتری (مجتمع چادرملو ۴.۴×۳.۹ km، معدن ۲.۶×۲.۳ km، امید ۱.۵×۱.۳ km، سرو ۱.۲×۱.۱ km و پست ۴۰۰kV حدود ۸۸۰×۸۸۰ m)، جداسازی استاندارد ساختمان‌ها، انتخاب خودکار زوم کاشی ماهواره‌ای z14..z16 و همگام‌سازی کامل مه، دید، رادار مینی‌مپ و سرعت پیمایش.", Icons.Rounded.PhotoLibrary, Color(0xFFF59E0B)),
    AboutFeatureSpec(19, "۱۹. نسخه ۹۴.۰: صفحه اصلی مدرن، دسترسی سریع و هویت سازمانی چادرملو", "بازطراحی صفحه اصلی با پالت پیش‌فرض «هویت سازمانی چادرملو» (#1D5B8C آبی فولادی، #E5A93B طلایی و #2EA8E0 فیروزه‌ای صنعتی)، نوار ظرفیت‌های کلیدی گروه، ۴ کارت دسترسی سریع مدرن با قفل مهمان، انیمیشن‌های فنری پله‌ای و گذار نرم گالری تصاویر.", Icons.Rounded.AutoStories, Color(0xFF1D5B8C)),
    AboutFeatureSpec(20, "۲۰. نسخه ۹۵.۰: منوی فشرده یک‌صفحه بدون اسکرول", "یکسان‌سازی «DLC Manager» و «خروج» با سایر کاشی‌های شیشه‌ای منوی سه‌خطی و کوچک‌سازی پویای کاشی‌ها تا همه آیکون‌ها در یک صفحه بدون اسکرول جا شوند.", Icons.Rounded.ViewCarousel, Color(0xFF0891B2)),
    AboutFeatureSpec(21, "۲۱. نسخه ۹۶.۰: رفع App Check و نمایشگر توکن هوش مصنوعی، سبک کادر «شیشه‌ای» و «آبی کوییز»، منوی ۴×۷ (۲۸ کاشی)", "اصلاح خواندن کلید reCAPTCHA در بیلد نهایی، افزودن شمارنده روزانه توکن‌های هوش مصنوعی و تایمر ریست، یکپارچه‌سازی تمام کادرهای برنامه با سبک «شیشه‌ای» (پیش‌فرض) و «آبی کوییز»، انتقال اخبار، تغییرات اخیر و ابزارهای پورتال به منو، آموزش صفر تا صد مبتدی در راهنما، ارسال مستقیم ۳ فرمتی، ادغام گوگل‌پلی و گیت‌هاب در آپدیت و لینک‌دار کردن ۲۰ منبع.", Icons.Rounded.AutoAwesome, IndustrialCyan),
    AboutFeatureSpec(22, "۲۲. نسخه ۹۷.۰: سه موتور گرافیکی (OpenGL، Unity و Unreal Engine) و پوشه dlc/graphic_engine/", "انتخاب میان OpenGL ES پیش‌فرض (داخلی)، بسته‌های سالانه Unity 2022 تا 2026 و پروفایل‌های Unreal Engine 4 و 5 و 6 در تنظیمات گرافیک با دانلود انتخابی هر نسخه از پوشه «گرافیک انجین» در DLC Manager (فقط فایل داده ایمن JSON/MD با بررسی SHA-256).", Icons.Rounded.PhotoLibrary, ChadormaluAmber),
    AboutFeatureSpec(23, "۲۳. نسخه ۹۸.۰: انتقال unity_project به 2026، نسخه‌های 2022–2025 و اعمال واقعی گرافیک DLC", "پروژه یونیتی در dlc/graphic_engine/unity/2026/unity_project/ مستقر شد و نسخه‌های مجزای 2022 تا 2025 همراه با پوشه renders/ و اسکریپت sync_manifest.py ساخته شدند؛ پس از دانلود هر نسخه از DLC Manager، تنظیمات رندر و مدل‌های .glb آن واقعاً روی نمای سه‌بعدی اعمال می‌شوند.", Icons.Rounded.AutoAwesome, EmeraldEco),
    AboutFeatureSpec(24, "۲۴. نسخه ۹۹.۰: DLC اختیاری آزمون و ۳بعدی، ۴ سطح آزمون، FAQ و قوانین مستقل و کنتراست بالا", "آزمون تخصصی و پیمایش ۳بعدی بدون دانلود پیش‌فرض در دسترس نیستند و با علامت دانلود در منوی مرتب‌شده ۴×۷ مشخص می‌شوند؛ آزمون به ۴ سطح مبتدی تا خیلی سخت تفکیک شده، سوالات متداول و قوانین دو صفحه تمام‌صفحه مستقل هستند و حالت کنتراست بالا خوانایی متن‌ها را در همه تم‌ها تضمین می‌کند.", Icons.Rounded.Verified, Color(0xFFFFD600)),
  )

@Composable
internal fun AboutHeroDeveloperCard(
  onOpenUrl: (String) -> Unit,
  onCopyText: (String, String) -> Unit,
) {
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val bodyInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.2.dp, Color(0xFFE08A00).copy(alpha = 0.55f)),
    shadowElevation = if (visual.tiles3dEnabled && !visual.batterySaver) 4.dp else 1.5.dp,
    modifier = Modifier.fillMaxWidth().testTag("about_hero_developer_card"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Row: App Title + Version Pill Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), modifier = Modifier.size(22.dp))
          Text(
            text = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = titleInk,
          )
        }
        Surface(shape = RoundedCornerShape(50), color = Color(0xFFE08A00)) {
          Text(
            text = "نسخه ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }
      }

      // Real Developer Circular Portrait Photo
      Image(
        painter = painterResource(id = R.drawable.img_dev_ali_amrollahi),
        contentDescription = "تصویر علی امراللهی",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(104.dp)
            .clip(CircleShape)
            .border(2.5.dp, Color(0xFFE08A00), CircleShape),
      )

      // Name + Gold Verified Badge
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "علی امراللهی",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = titleInk,
        )
        Icon(Icons.Rounded.Verified, contentDescription = "تایید شده", tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
      }

      // Developer Title Pill
      Surface(
        shape = RoundedCornerShape(50),
        color = adaptiveColor(Color(0xFF172D47), Color(0xFFE0F2FE)),
        border = BorderStroke(1.dp, adaptiveColor(Color(0xFF2F5682), Color(0xFF7DD3FC))),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Rounded.Code, contentDescription = null, tint = adaptiveColor(Color(0xFF60A5FA), Color(0xFF0284C7)), modifier = Modifier.size(15.dp))
          Text(
            text = "طراح و توسعه‌دهنده اندروید",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = adaptiveColor(Color(0xFF93C5FD), Color(0xFF0369A1)),
          )
        }
      }

      Text(
        text = "این برنامه با عشق به صنعت و مهندسی ایران توسط علی امراللهی طراحی و ساخته شده است تا همراهی جامع، دقیق و هوشمند برای آشنایی با مجتمع معدنی و صنعتی چادرملو باشد.",
        style = MaterialTheme.typography.bodySmall,
        color = bodyInk,
        textAlign = TextAlign.Center,
      )

      // Contact Row 1: Telegram
      HeroContactLinkCard(
        title = "تلگرام سازنده",
        value = "@EngAliAmr",
        icon = Icons.AutoMirrored.Rounded.Send,
        circleColor = Color(0xFF29B6F6),
        onOpen = { onOpenUrl("https://t.me/EngAliAmr") },
        onCopy = { onCopyText("تلگرام", "@EngAliAmr") },
        testTag = "about_telegram_card",
      )

      // Contact Row 2: Official Website
      HeroContactLinkCard(
        title = "وب‌سایت رسمی سازنده",
        value = "engaliamrollahi.github.io",
        icon = Icons.Rounded.Language,
        circleColor = Color(0xFF1E88E5),
        onOpen = { onOpenUrl("https://engaliamrollahi.github.io") },
        onCopy = { onCopyText("وب‌سایت", "https://engaliamrollahi.github.io") },
        testTag = "about_dev_website_card",
      )

      // Support Label
      Text(
        text = "حمایت مالی از توسعه‌دهنده",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = mutedInk,
        modifier = Modifier.fillMaxWidth(),
      )

      // CafeTea Support Card (Play-Creator-compliant)
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = adaptiveColor(Color(0xFF3A2514), Color(0xFFFFFBEB)),
        border = BorderStroke(1.2.dp, adaptiveColor(Color(0xFF925E27), Color(0xFFF59E0B))),
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpenUrl("https://coffeete.ir/EngAliAmrollahi") }
            .testTag("about_cafetea_card"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(shape = CircleShape, color = Color(0xFFD97706), modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Coffee, contentDescription = "کافه‌تی", tint = Color.White, modifier = Modifier.size(20.dp))
            }
          }
          Column {
            Text("کافه‌تی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = adaptiveColor(Color(0xFFFDE6C4), Color(0xFF78350F)))
            Text("حمایت با یک قهوه", style = MaterialTheme.typography.labelSmall, color = adaptiveColor(Color(0xFFD6B588), Color(0xFF92400E)), maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun HeroContactLinkCard(
  title: String,
  value: String,
  icon: ImageVector,
  circleColor: Color,
  onOpen: () -> Unit,
  onCopy: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = adaptiveColor(Color(0xFF14273F), Color(0xFFF1F5F9)),
    border = BorderStroke(1.dp, adaptiveColor(Color(0xFF234264), Color(0xFFCBD5E1))),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(shape = CircleShape, color = circleColor, modifier = Modifier.size(40.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = circleColor, fontWeight = FontWeight.SemiBold)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = adaptiveColor(Color.White, Color(0xFF0F172A)), maxLines = 1, overflow = TextOverflow.Ellipsis)
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SquareActionIconButton(Icons.AutoMirrored.Rounded.OpenInNew, "باز کردن $title", onOpen)
        SquareActionIconButton(Icons.Rounded.ContentCopy, "کپی $title", onCopy)
      }
    }
  }
}

@Composable
internal fun SquareActionIconButton(
  icon: ImageVector,
  desc: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = adaptiveColor(Color(0xFF1A314E), Color.White),
    border = BorderStroke(1.dp, adaptiveColor(Color(0xFF2D4F77), Color(0xFFCBD5E1))),
    modifier = Modifier.size(38.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(icon, contentDescription = desc, tint = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF334155)), modifier = Modifier.size(17.dp))
    }
  }
}

@Composable
internal fun AboutFeaturesAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  aiLoading: Boolean,
  aiSummaryText: String,
  onRunAiSummary: () -> Unit,
  context: Context,
  prefs: UserPreferencesState,
) {
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val bodyInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, visual.resolvedCardBorder(IndustrialCyan)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_features"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(12.dp), color = adaptiveColor(Color(0xFF0E7490).copy(alpha = 0.35f), Color(0xFF0E7490).copy(alpha = 0.14f)), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("ویژگی‌ها و امکانات برنامه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
            Text(if (expanded) "برای بستن لمس کنید" else "برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = mutedInk)
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = adaptiveColor(Color(0xFF1A3550), Color(0xFFE0F2FE))) {
            Text("${chadormaluFeatures.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = adaptiveColor(Color(0xFF93C5FD), Color(0xFF0369A1)), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Surface(
            onClick = onRunAiSummary,
            shape = RoundedCornerShape(50),
            color = adaptiveColor(Color(0xFF1A3550), Color(0xFFE0F2FE)),
            border = BorderStroke(1.dp, adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)).copy(alpha = 0.65f)),
          ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = titleInk)
            }
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = mutedInk)
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = adaptiveColor(Color(0xFF234A6E), Color(0xFFE2E8F0)).copy(alpha = 0.7f))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("خلاصه هوشمند ویژگی‌ها با جمنای:", style = MaterialTheme.typography.labelMedium, color = bodyInk)
            Surface(
              onClick = { if (!aiLoading) onRunAiSummary() },
              shape = RoundedCornerShape(50),
              color = adaptiveColor(Color(0xFF132E4A), Color(0xFFE0F2FE)),
              border = BorderStroke(1.dp, adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)).copy(alpha = 0.65f)),
              modifier = Modifier.testTag("features_ai_summary_btn"),
            ) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)))
                else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), modifier = Modifier.size(14.dp))
                Text("AI • خلاصه ویژگی‌ها", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = titleInk)
              }
            }
          }

          if (aiSummaryText.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = IndustrialCyan.copy(alpha = 0.14f), border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Text(aiSummaryText, style = MaterialTheme.typography.bodySmall, color = titleInk, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, aiSummaryText, prefs) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = IndustrialCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            chadormaluFeatures.forEach { feat ->
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = feat.color.copy(alpha = 0.16f), border = BorderStroke(1.dp, feat.color.copy(alpha = 0.35f)), modifier = Modifier.size(34.dp)) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(feat.icon, contentDescription = null, tint = feat.color, modifier = Modifier.size(18.dp))
                  }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(feat.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = titleInk)
                  Text(feat.desc, style = MaterialTheme.typography.bodySmall, color = mutedInk)
                }
              }
            }
          }
        }
      }
    }
  }
}
