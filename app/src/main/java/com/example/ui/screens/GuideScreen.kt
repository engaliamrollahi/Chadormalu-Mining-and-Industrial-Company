package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.LocalAppVisualConfig
import com.example.ui.theme.adaptiveColor
import kotlinx.coroutines.launch

private data class BeginnerGuideStep(
  val number: String,
  val title: String,
  val summary: String,
  val bullets: List<String>,
  val icon: ImageVector,
  val accentColor: Color,
)

private val beginnerZeroToHundredSteps: List<BeginnerGuideStep> =
  listOf(
    BeginnerGuideStep(
      number = "۱",
      title = "شروع کار: ورود پرسنل یا بازدید کننده سازمانی",
      summary = "در اولین اجرای برنامه می‌توانید با اطلاعات پرسنلی یا به‌صورت مهمان وارد شوید.",
      bullets =
        listOf(
          "ورود پرسنل: کد ملی و شماره همراه ثبت‌شده را وارد کنید تا نام، سمت(ها)، جنسیت و دسترسی کامل شما خودکار فعال شود.",
          "ذخیره امن گذرواژه: پس از ورود موفق، اطلاعات در Google Password Manager ذخیره می‌شوند تا در سامانه‌های معتبر چادرملو راحت‌تر وارد شوید.",
          "حالت مهمان (بازدید کننده سازمانی): بدون ورود به بخش‌های معرفی صفحه اصلی و راهنما دسترسی دارید، اما پروفایل، سامانه‌ها، پورتال و ابزارهای تخصصی قفل می‌مانند.",
          "اگر هنگام ورود خطا دیدید، از گزینه «گزارش خطا» برای ارسال پیام به توسعه‌دهنده استفاده کنید.",
        ),
      icon = Icons.Rounded.Lock,
      accentColor = Color(0xFF10B981),
    ),
    BeginnerGuideStep(
      number = "۲",
      title = "شناخت صفحه اصلی و بازشدن کشویی بخش‌ها",
      summary = "صفحه اصلی برای دسترسی سریع و ساده به مجتمع‌های چادرملو طراحی شده است.",
      bullets =
        listOf(
          "بنر خوش‌آمد بالای صفحه پس از چند ثانیه به‌نرمی جمع می‌شود تا فضای نمایش باز بماند.",
          "روی «مجتمع صنعتی» یا «مجتمع معدنی» بزنید تا زیرمجموعه‌ها بدون رفتن به صفحه جدید و به‌صورت کشویی (مثلاً صنعت ← نیروگاه‌ها ← خورشیدی ← ۴ سایت) باز شوند.",
          "در پایین صفحه اصلی، ۴ کارت دسترسی سریع برای ورود فوری به هوش مصنوعی، پیمایش سه‌بعدی، پورتال و سامانه‌ها قرار دارد.",
        ),
      icon = Icons.Rounded.Factory,
      accentColor = Color(0xFF1D5B8C),
    ),
    BeginnerGuideStep(
      number = "۳",
      title = "منوی شیشه‌ای سه‌خطی (۲۸ بخش در یک صفحه بدون اسکرول)",
      summary = "با لمس آیکون سه‌خطی بالا، همه امکانات برنامه در یک شبکه منظم ۴×۷ نمایش داده می‌شود.",
      bullets =
        listOf(
          "آیکون‌های منو بر اساس موضوع در ۷ ردیف مرتب شده‌اند: هسته و حساب، دنیای سه‌بعدی و نقشه‌ها، آموزش و ابزارها، اخبار و آپدیت، راهنما و قوانین، درباره و منابع، و تنظیمات و کنترل‌ها.",
          "بخش‌هایی که نیاز به دانلود دارند (آزمون تخصصی و پیمایش ۳بعدی) تا قبل از نصب، کنار آیکون خود یک علامت دانلود آبی دارند و پس از دانلود از DLC Manager باز می‌شوند.",
          "صفحات «سوالات متداول» و «قوانین» به‌صورت تمام‌صفحه مستقل باز می‌شوند و روی صفحه اصلی قرار نمی‌گیرند.",
        ),
      icon = Icons.Rounded.GridView,
      accentColor = Color(0xFF0EA5E9),
    ),
    BeginnerGuideStep(
      number = "۴",
      title = "دستیار هوش مصنوعی و شمارنده توکن روزانه",
      summary = "پاسخ‌گویی به سوالات فنی، آموزشی و روزمره بر اساس سمت سازمانی شما با گوگل جمنای.",
      bullets =
        listOf(
          "در بالای صفحه هوش مصنوعی، نوار «سهمیه توکن روزانه» مقدار توکن باقی‌مانده، درصد مصرف و تایمر شمارش معکوس تا زمان ریست نیمه‌شب را زنده نشان می‌دهد.",
          "ارتباط هوش مصنوعی با Firebase App Check محافظت می‌شود؛ اگر اینترنت محدود بود می‌توانید از VPN استفاده کنید.",
          "سوالات پیشنهادی به‌صورت خودکار متناسب با سمت اول و دوم شما (یا بازدید کننده سازمانی) ساخته می‌شوند.",
          "در «تنظیمات ← هوش مصنوعی» می‌توانید مدل جمنای، لحن، عمق پاسخ و گوینده آنلاین/آفلاین را شخصی‌سازی کنید.",
        ),
      icon = Icons.Rounded.AutoAwesome,
      accentColor = Color(0xFFA855F7),
    ),
    BeginnerGuideStep(
      number = "۵",
      title = "سامانه‌های رفاهی، سازمانی و بیمه‌ای",
      summary = "اتصال سریع به پرتال‌های رسمی چادرملو، ورزش، تچاد، آسان خرید و بیمه‌ها.",
      bullets =
        listOf(
          "صفحه سامانه‌ها کاملاً تمیز و بدون متن‌های اضافی زیر نوار بازگشت طراحی شده است.",
          "بخش «اخبار» از سامانه‌ها به منوی اصلی برنامه منتقل شده تا سریع‌تر در دسترس باشد.",
          "در «تنظیمات ← زبان و رفتار برنامه» می‌توانید در صورت بروز خطای گواهی SSL، حالت HTTP را برای بازشدن سامانه‌ها فعال کنید.",
        ),
      icon = Icons.Rounded.Business,
      accentColor = Color(0xFF3B82F6),
    ),
    BeginnerGuideStep(
      number = "۶",
      title = "پورتال (درختواره تجهیزات CH/KKS)",
      summary = "مرور ساختاریافته تمام واحدها و تجهیزات صنعتی و معدنی بدون شلوغی اضافی.",
      bullets =
        listOf(
          "در این نسخه همه ابزارهای میانبر بالای پورتال به منوی اصلی منتقل شده‌اند تا تمرکز کامل روی «انتخاب شاخه اصلی» و درختواره تجهیزات باشد.",
          "با انتخاب هر شاخه تا سطح زیرسامانه و تجهیز پایین بروید، مشخصات فنی را بخوانید و در صورت نیاز بارکد QR بسازید یا از دستیار هوشمند سوال بپرسید.",
        ),
      icon = Icons.AutoMirrored.Rounded.MenuBook,
      accentColor = Color(0xFF14B8A6),
    ),
    BeginnerGuideStep(
      number = "۷",
      title = "پیمایش زنده سه‌بعدی و ۳ موتور گرافیکی",
      summary = "گشت‌وگذار در ۵ نقشه واقعی چادرملو با مقیاس کیلومتری گوگل‌مپ و انتخاب موتور گرافیکی.",
      bullets =
        listOf(
          "۳ موتور گرافیکی در برنامه تعریف شده‌اند: OpenGL (پیش‌فرض و نصب‌شده روی برنامه)، Unity (نسخه‌های ۲۰۲۲ تا ۲۰۲۶) و Unreal Engine (نسخه‌های ۴، ۵ و ۶).",
          "پروژه‌های یونیتی هر سال داخل پوشه dlc/graphic_engine/unity/2022/unity_project تا 2026/unity_project قرار دارند و فایل‌های خروجی رندر (glb/png/jpg) در پوشه renders/ همان سال نگهداری می‌شوند.",
          "پس از دانلود نسخه دلخواه از DLC Manager (فقط فایل داده و رسانه ایمن، بدون فایل اجرایی APK یا CS)، تنظیمات رندر (وضوح، سایه، مه، AO، بازتاب و فریم) و مدل‌های .glb آن به‌طور خودکار روی نمای سه‌بعدی اعمال می‌شوند.",
          "داخل نمای سه‌بعدی، دکمه گرد «ابزارها» تمام گزینه‌های دوربین، نور روز/شب، برچسب‌ها، وضعیت اعمال موتور گرافیکی و تنظیمات را جمع نگه می‌دارد تا تصویر باز بماند.",
        ),
      icon = Icons.Rounded.ViewInAr,
      accentColor = Color(0xFFF59E0B),
    ),
    BeginnerGuideStep(
      number = "۸",
      title = "مرکز بسته‌های DLC (گرافیک انجین، آزمون، کتابخانه و صدا)",
      summary = "دانلود انتخابی و بروزرسانی تفاضلی (Delta) فقط فایل‌های تغییرکرده با بررسی SHA-256.",
      bullets =
        listOf(
          "از منوی سه‌خطی یا دکمه «دانلود از DLC Manager» روی صفحه آزمون یا پیمایش ۳بعدی وارد «DLC Manager» شوید.",
          "آزمون تخصصی (تفکیک‌شده به ۴ سطح مبتدی، متوسط، سخت و خیلی سخت) و پیمایش سه‌بعدی فقط در صورت نیاز شما از اینجا دانلود می‌شوند تا حجم برنامه کم بماند.",
          "در پوشه «گرافیک انجین (graphic_engine)» نیز می‌توانید موتور OpenGL، Unity (2022–2026) و Unreal Engine (UE4/UE5/UE6) را انتخاب و دانلود کنید.",
        ),
      icon = Icons.Rounded.AutoAwesomeMotion,
      accentColor = Color(0xFF06B6D4),
    ),
    BeginnerGuideStep(
      number = "۹",
      title = "شخصی‌سازی ظاهر: سبک «شیشه‌ای» و «آبی کوییز»",
      summary = "تنظیمات ۸ بخشی برنامه اکنون منظم‌تر شده تا همه چیز در یک نگاه روشن باشد.",
      bullets =
        listOf(
          "در «تنظیمات ← ظاهر و تم» می‌توانید بین تم روشن/تاریک/سیستم، «حالت کنتراست بالا»، ۱۱ پالت رنگی و سبک کادر تمام صفحات جابه‌جا شوید.",
          "اگر در تم انتخابی متن‌ها کم‌رنگ به‌نظر رسیدند، با روشن کردن «حالت کنتراست بالا» پس‌زمینه‌ها یکدست و متن‌ها کاملاً مشکی یا سفید و خوانا می‌شوند.",
          "سبک پیش‌فرض «شیشه‌ای» همه کادرهای برنامه را هم‌رنگ منوی اصلی می‌کند و با انتخاب «آبی کوییز» تمام کادرهای برنامه به آبی درخشان تغییر رنگ می‌دهند.",
        ),
      icon = Icons.Rounded.Palette,
      accentColor = Color(0xFFEC4899),
    ),
    BeginnerGuideStep(
      number = "۱۰",
      title = "اشتراک‌گذاری و ذخیره برنامه (۳ فرمت APK / XAPK / AAB)",
      summary = "ارسال سریع برنامه برای همکاران یا تهیه نسخه پشتیبان در حافظه داخلی.",
      bullets =
        listOf(
          "در «تنظیمات ← اشتراک و خروجی»، برای هر دو بخش «ارسال مستقیم» و «ذخیره فایل» دقیقاً ۳ فرمت APK، XAPK و AAB آماده شده است.",
          "گزینه‌های تکراری آپدیت از این بخش حذف شده‌اند تا صفحه اشتراک‌گذاری ساده و خلوت بماند.",
        ),
      icon = Icons.Rounded.Share,
      accentColor = Color(0xFF10B981),
    ),
    BeginnerGuideStep(
      number = "۱۱",
      title = "بروزرسانی برنامه و مشاهده تغییرات اخیر",
      summary = "مدیریت متمرکز آپدیت از گوگل‌پلی و گیت‌هاب بدون کادرهای تکراری.",
      bullets =
        listOf(
          "در بخش «آپدیت» فقط دو مسیر رسمی «Google Play» و «GitHub» قرار دارند و دکمه بررسی زنده هر کدام درون همان کارت ادغام شده است.",
          "برای دیدن تغییرات نسخه‌ها، از کاشی «تغییرات اخیر» در منوی اصلی استفاده کنید.",
        ),
      icon = Icons.Rounded.SystemUpdate,
      accentColor = Color(0xFF38BDF8),
    ),
    BeginnerGuideStep(
      number = "۱۲",
      title = "منابع علمی، لینک‌های مستقیم و شروع سریع",
      summary = "تمام منابع پالایش‌شده و لینک‌دار در بخش «منابع» منوی اصلی در دسترس‌اند.",
      bullets =
        listOf(
          "در منوی اصلی ← «منابع» ۲۰ منبع معتبر به‌صورت کوتاه فقط با نام وب‌سایت و لینک مستقیم HTTPS نمایش داده می‌شوند.",
          "هر زمان به مشکل خوردید، از کادر بالای همین صفحه یک سوال از «راهنمای هوشمند برنامه» بپرسید یا از بخش «بازنشانی تنظیمات» ظاهر برنامه را به حالت اولیه برگردانید.",
        ),
      icon = Icons.Rounded.Link,
      accentColor = Color(0xFFF97316),
    ),
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideScreen(
  prefs: UserPreferencesState,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH
  val visual = LocalAppVisualConfig.current
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)

  var quickQuestion by rememberSaveable { mutableStateOf("") }
  var quickAnswer by rememberSaveable { mutableStateOf("") }
  var quickLoading by rememberSaveable { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize().testTag("guide_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SectionCrownHeader(
        title = if (isEn) "0 to 100 Beginner Guide" else "آموزش ۰ تا ۱۰۰ برنامه (مبتدی تا حرفه‌ای)",
        subtitle =
          if (isEn) "Complete step-by-step guide for v${BuildConfig.VERSION_NAME}"
          else "راهنمای کامل و ساده نسخه ${BuildConfig.VERSION_NAME} برای استفاده از تمامی بخش‌ها",
        icon = Icons.Rounded.Settings,
        accentColor = MaterialTheme.colorScheme.primary,
      )

      // Quick overview badges
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        val badges =
          listOf(
            "۱۲ گام ساده" to Color(0xFF0EA5E9),
            "نسخه ${BuildConfig.VERSION_NAME}" to Color(0xFF10B981),
            "۳ موتور گرافیکی" to Color(0xFFF59E0B),
            "منوی ۴×۷" to Color(0xFFA855F7),
          )
        badges.forEach { (text, color) ->
          Surface(
            shape = RoundedCornerShape(50),
            color = color.copy(alpha = if (visual.isDarkTheme) 0.22f else 0.14f),
            border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
          ) {
            Text(
              text = text,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (visual.isDarkTheme) Color.White else lerp(color, Color.Black, 0.35f),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }

      // Compact AI Helper Card
      Elevated3DBevelCard(accentColor = IndustrialCyan, contentPadding = PaddingValues(14.dp)) {
        Text(
          text = if (isEn) "Ask Guide AI" else "سوال فوری از راهنمای هوشمند برنامه",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = titleInk,
        )
        Text(
          text = "اگر جایی برایتان مبهم است، همان‌جا بپرسید تا مرحله‌به‌مرحله راهنمایی شوید.",
          style = MaterialTheme.typography.labelSmall,
          color = subInk,
        )
        OutlinedTextField(
          value = quickQuestion,
          onValueChange = { quickQuestion = it },
          placeholder = {
            Text("مثلاً: چطور موتور گرافیکی Unity 2023 یا سبک آبی کوییز را فعال کنم؟")
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("guide_ai_input"),
        )
        Button(
          onClick = {
            val q =
              quickQuestion.trim().ifEmpty {
                "به‌عنوان راهنمای مبتدی نسخه ${BuildConfig.VERSION_NAME}، مهم‌ترین مراحل استفاده از برنامه و ۳ موتور گرافیکی را کوتاه توضیح بده."
              }
            quickLoading = true
            scope.launch {
              val res =
                DualAiRepository.generateOneShot(
                  prompt =
                    "تو راهنمای مبتدی اپلیکیشن چادرملو نسخه ${BuildConfig.VERSION_NAME} هستی (دارای منوی ۴×۷ شامل ۲۸ بخش، سبک کادر شیشه‌ای و آبی کوییز، شمارنده توکن هوش مصنوعی، ارسال ۳ فرمتی APK/XAPK/AAB، آپدیت فقط گوگل‌پلی و گیت‌هاب، ۲۰ منبع لینک‌دار، و ۳ موتور گرافیکی OpenGL پیش‌فرض، Unity 2022 تا 2026 و Unreal Engine 4/5/6 در DLC Manager). پاسخ ساده، مرحله‌به‌مرحله و کوتاه بده:\n$q",
                  prefs = prefs,
                )
              quickAnswer = res.getOrElse { it.localizedMessage ?: "پاسخ دریافت نشد." }
              quickLoading = false
            }
          },
          enabled = !quickLoading,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("guide_ai_ask_button"),
        ) {
          if (quickLoading) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
          } else {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isEn) "Ask Guide AI" else "دریافت راهنمایی هوشمند")
          }
        }
        if (quickAnswer.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = adaptiveColor(Color.Black.copy(alpha = 0.25f), Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Text(
                text = quickAnswer,
                style = MaterialTheme.typography.bodySmall,
                color = titleInk,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = { CloudTtsEngine.speak(context, quickAnswer, prefs) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = "خواندن صوتی",
                  tint = IndustrialCyan,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // 12-step Beginner Tutorial (0 to 100)
      beginnerZeroToHundredSteps.forEach { step ->
        BeginnerGuideStepCard(step = step)
      }
    }
  }
}

@Composable
private fun BeginnerGuideStepCard(step: BeginnerGuideStep) {
  val visual = LocalAppVisualConfig.current
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val gradStart = lerp(step.accentColor, Color.White, 0.14f)
  val gradEnd = lerp(step.accentColor, Color.Black, 0.22f)

  Elevated3DBevelCard(
    accentColor = step.accentColor,
    contentPadding = PaddingValues(14.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        shadowElevation = 3.dp,
        modifier = Modifier.size(40.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(gradStart, gradEnd))),
        ) {
          Icon(step.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "گام ${step.number} • ${step.title}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = titleInk,
        )
        Text(
          text = step.summary,
          style = MaterialTheme.typography.bodySmall,
          color = subInk,
        )
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      step.bullets.forEach { bullet ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Text(
            text = "•",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = step.accentColor,
          )
          Text(
            text = bullet,
            style = MaterialTheme.typography.bodySmall,
            color = subInk,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
