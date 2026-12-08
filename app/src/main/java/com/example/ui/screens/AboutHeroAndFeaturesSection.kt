package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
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
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

private data class AboutFeatureSpec(
  val number: Int,
  val title: String,
  val desc: String,
  val icon: ImageVector,
  val color: Color,
)

private val chadormaluFeatures =
  listOf(
    AboutFeatureSpec(1, "۱. پوشش کامل زنجیره ارزش چادرملو", "از معدن روباز ساغند، سنگ‌شکن ژیراتوری و کنسانتره ۱۰+ میلیون تنی تا گندله ۳.۴ م.ت، احیا مستقیم ۱.۵۵ م.ت و فولادسازی ۱ م.ت.", Icons.Rounded.Factory, MapnaCyan),
    AboutFeatureSpec(2, "۲. نیروگاه خورشیدی امید و سولارواش", "۲۸٬۶۸۴ پنل Half-Cell، ۲۰۲ اینورتر KACO، ۵۰ کمباینرباکس ACCB با نقشه، ترکر DEGER، ۱۲ رویه عیب‌یابی و ربات سولارواش ۶ جکه.", Icons.Rounded.WbSunny, SolarSunGold),
    AboutFeatureSpec(3, "۳. نیروگاه سیکل ترکیبی سرو (۱۸ اسلاید)", "بررسی کامل ۴۹۲ مگاوات ISO، IGV، Premix/Diffusion، بویلر HRSG، کندانسور هوایی ACC، سیستم روغن و پایش لرزش TSI/VM600.", Icons.Rounded.ViewCarousel, Color(0xFF38BDF8)),
    AboutFeatureSpec(4, "۴. معرفی و نمودارهای تولید انرژی", "کارت‌های اطلاعاتی مقایسه‌ای نیروگاه‌ها به همراه نمودار ۲۴ ساعته شبانه‌روز، روند ۱۲ ماهه و سهم ظرفیت ۵۰۲ مگاواتی.", Icons.Rounded.BarChart, EmeraldEco),
    AboutFeatureSpec(5, "۵. گالری ۲۶ تجهیز و دیتاشیت سازندگان", "تصویر اختصاصی برای ۲۶ تجهیز کدگذاری‌شده CH-* همراه با پارامترهای دیتاشیت KACO، DEGER، Trina، Lufft و SGT5.", Icons.Rounded.PhotoLibrary, ChadormaluAmber),
    AboutFeatureSpec(6, "۶. واژه‌نامه ۷۵ اصطلاحی نیروگاهی", "مرجع دوزبانه با تلفظ استاندارد IPA، جستجوی آنی فارسی/انگلیسی و دریافت توضیح تکمیلی از هوش مصنوعی.", Icons.Rounded.AutoStories, Color(0xFFA78BFA)),
    AboutFeatureSpec(7, "۷. اسکنر زنده و بارکدساز صنعتی", "اسکن هم‌زمان بارکد خطی و QR با دوربین (CameraX + ML Kit) و تولید برچسب QR / Code-128 توسط ZXing.", Icons.Rounded.QrCodeScanner, Color(0xFFF472B6)),
    AboutFeatureSpec(8, "۸. استودیوی هوش مصنوعی دوگانه (Gemini + ChatGPT)", "جابه‌جایی زنده بین Google Gemini (App Check) و OpenAI ChatGPT با ۷ لحن اختصاصی، عمق تفکر و دمای خلاقیت.", Icons.Rounded.SmartToy, MapnaCyan),
    AboutFeatureSpec(9, "۹. گوینده ابری داخلی و خوش‌آمد هوشمند", "پخش صوتی تمام خط‌های پاسخ به فارسی (fa-IR) و ۳ لهجه انگلیسی با پیش‌بارگذاری همزمان و تبدیل نام‌های فینگلیش.", Icons.Rounded.RecordVoiceOver, Color(0xFF2DD4BF)),
    AboutFeatureSpec(10, "۱۰. سامانه‌های سازمانی با اتوفیل گوگل و سامسونگ", "کاشی‌های عکس‌دار ورزش چادرملو، تچاد و آسان خرید در مرورگر درون‌برنامه‌ای WebView با پشتیبانی کامل از Autofill.", Icons.Rounded.Language, Color(0xFF60A5FA)),
    AboutFeatureSpec(11, "۱۱. اقتصاد سکه، ویترین روزانه و نوار انرژی ۱۵ تایی", "پاداش بازدید و دستاوردها، ۳ بسته برنز/نقره/طلا تا +۱۰۰ سکه روزانه و نوار انرژی نارنجی با شارژ خودکار.", Icons.Rounded.MonetizationOn, ChadormaluAmber),
    AboutFeatureSpec(12, "۱۲. تالار ۱۰۰ دستاورد و کارنامه مربی AI", "۱۰۰ دستاورد طبقه‌بندی‌شده با پیگیری پیشرفت، درصد تسلط بر مجتمع‌ها و تحلیل هوشمند کارنامه با پخش صوتی.", Icons.Rounded.EmojiEvents, Color(0xFFFBBF24)),
    AboutFeatureSpec(13, "۱۳. ۹۳ قهرمان سه‌بعدی و احراز هویت چندلایه", "ورود گوگل (CredentialManager + Firestore)، حساب با تأیید دو مرحله‌ای ۶ رقمی، تقویم شمسی و Photo Picker.", Icons.Rounded.Face, Color(0xFFFB7185)),
    AboutFeatureSpec(14, "۱۴. موتور موسیقی و افکت صوتی آفلاین", "۲۰ قطعه موسیقی سنتز‌شده بدون کپی‌رایت در ۵ ژانر و ۸ بسته افکت صوتی (SFX) با اسلایدر مجزای صدا و لرزش لمسی.", Icons.Rounded.MusicNote, Color(0xFFC084FC)),
    AboutFeatureSpec(15, "۱۵. ۱۱ پالت ۳بعدی + ۶ فونت + ۳ زبان زنده", "طراحی کاشی فیروزه‌ای و چوب سلطنتی، انتخاب‌گر Hex، وارد کردن فونت دلخواه (.ttf/.otf) و پایشگر زنده وضعیت VPN.", Icons.Rounded.Palette, EmeraldEco),
    AboutFeatureSpec(16, "۱۶. آپدیت تفاضلی گوگل‌پلی و خروجی APK / XAPK / AAB", "تفکیک هوشمند ABI و DPI در بسته‌های AAB با فشرده‌سازی R8 و SDK آپدیت درون‌برنامه‌ای گوگل‌پلی (دریافت پچ کم‌حجم تغییرات).", Icons.Rounded.Share, Color(0xFF34D399)),
  )

@Composable
internal fun AboutHeroDeveloperCard(
  context: Context,
  onOpenCompanyAbout: () -> Unit,
  onOpenCoinShowcase: () -> Unit,
  onOpenUrl: (String) -> Unit,
  onCopyText: (String, String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color(0xFF0E1F34),
    border = BorderStroke(1.2.dp, Color(0xFFE08A00).copy(alpha = 0.55f)),
    shadowElevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("about_hero_developer_card"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(Color(0xFF132944), Color(0xFF0C1A2D))))
          .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Row: App Title + Version Pill Badge (matches screenshot 1)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
          Text(
            text = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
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

      // Real Developer Circular Portrait Photo (cropped directly from screenshot)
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
          color = Color.White,
        )
        Icon(Icons.Rounded.Verified, contentDescription = "تایید شده", tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
      }

      // Developer Title Pill
      Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFF172D47),
        border = BorderStroke(1.dp, Color(0xFF2F5682)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Rounded.Code, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(15.dp))
          Text(
            text = "طراح و توسعه‌دهنده اندروید",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF93C5FD),
          )
        }
      }

      Text(
        text = "این برنامه با عشق به صنعت و مهندسی ایران توسط علی امراللهی طراحی و ساخته شده است تا همراهی جامع، دقیق و هوشمند برای آشنایی با مجتمع معدنی و صنعتی چادرملو باشد.",
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFFCBD5E1),
        textAlign = TextAlign.Center,
      )

      // Contact Row 1: Telegram
      HeroContactLinkCard(
        title = "تلگرام سازنده",
        value = "@EngAliAmr",
        icon = Icons.Rounded.Send,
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
        color = Color(0xFF94A3B8),
        modifier = Modifier.fillMaxWidth(),
      )

      // Side-by-Side CafeTea + Daily Coin Showcase (Play-Creator-compliant)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Right in RTL: CafeTea Support Card
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF3A2514),
          border = BorderStroke(1.2.dp, Color(0xFF925E27)),
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .clickable { onOpenUrl("https://coffeete.ir/EngAliAmrollahi") }
              .testTag("about_cafetea_card"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(shape = CircleShape, color = Color(0xFFD97706), modifier = Modifier.size(38.dp)) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Coffee, contentDescription = "کافه‌تی", tint = Color.White, modifier = Modifier.size(20.dp))
              }
            }
            Column {
              Text("کافه‌تی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFDE6C4))
              Text("حمایت با یک قهوه", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD6B588), maxLines = 1)
            }
          }
        }

        // Left in RTL: Daily Coin Showcase Card (up to +100 coins daily without ad SDKs)
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF152A40),
          border = BorderStroke(1.2.dp, Color(0xFF28607E)),
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .clickable(onClick = onOpenCoinShowcase)
              .testTag("about_coin_showcase_card"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF0F766E).copy(alpha = 0.45f), modifier = Modifier.size(38.dp)) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = "پاداش روزانه", tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
              }
            }
            Column {
              Text("ویترین سکه روزانه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
              Text("روزانه تا +۱۰۰ سکه", style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD), maxLines = 1)
            }
          }
        }
      }

      // Slim Action Row for Share & About Company
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = {
            val shareText = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو (نسخه ${BuildConfig.VERSION_NAME}) — طراحی توسط علی امراللهی"
            val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
            runCatching { context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری برنامه")) }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE08A00), contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_share_button"),
        ) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(5.dp))
          Text("اشتراک برنامه", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onOpenCompanyAbout,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_company_shortcut_button"),
        ) {
          Text("درباره شرکت چادرملو", style = MaterialTheme.typography.labelMedium, color = Color(0xFF93C5FD))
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
    color = Color(0xFF14273F),
    border = BorderStroke(1.dp, Color(0xFF234264)),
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
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    color = Color(0xFF1A314E),
    border = BorderStroke(1.dp, Color(0xFF2D4F77)),
    modifier = Modifier.size(38.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(icon, contentDescription = desc, tint = Color(0xFFE2E8F0), modifier = Modifier.size(17.dp))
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
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0F2136),
    border = BorderStroke(1.dp, Color(0xFF234A6E)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_features"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF0E7490).copy(alpha = 0.35f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("ویژگی‌ها و امکانات برنامه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(if (expanded) "برای بستن لمس کنید" else "برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = Color(0xFF1A3550)) {
            Text("${chadormaluFeatures.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Surface(
            onClick = onRunAiSummary,
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A3550),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
          ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF94A3B8))
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = Color(0xFF234A6E).copy(alpha = 0.5f))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("خلاصه هوشمند ویژگی‌ها با جمنای:", style = MaterialTheme.typography.labelMedium, color = Color(0xFFCBD5E1))
            Surface(
              onClick = { if (!aiLoading) onRunAiSummary() },
              shape = RoundedCornerShape(50),
              color = Color(0xFF132E4A),
              border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
              modifier = Modifier.testTag("features_ai_summary_btn"),
            ) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Color(0xFF38BDF8))
                else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                Text("AI • خلاصه ویژگی‌ها", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
          }

          if (aiSummaryText.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = MapnaCyan.copy(alpha = 0.16f), border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Text(aiSummaryText, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, aiSummaryText, prefs) }, modifier = Modifier.size(30.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = MapnaCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            chadormaluFeatures.forEach { feat ->
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = feat.color.copy(alpha = 0.18f), border = BorderStroke(1.dp, feat.color.copy(alpha = 0.35f)), modifier = Modifier.size(34.dp)) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(feat.icon, contentDescription = null, tint = feat.color, modifier = Modifier.size(18.dp))
                  }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(feat.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                  Text(feat.desc, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
              }
            }
          }
        }
      }
    }
  }
}
