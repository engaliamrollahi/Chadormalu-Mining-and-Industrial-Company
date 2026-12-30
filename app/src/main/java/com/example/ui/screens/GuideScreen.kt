package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalAppVisualConfig
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.adaptiveColor
import com.example.util.TextConvertersUtil
import kotlinx.coroutines.launch

private data class GuideStep(
  val stepNumber: String,
  val title: String,
  val summary: String,
  val tips: List<String>,
  val icon: ImageVector,
)

private val guideUsageSteps =
  listOf(
    GuideStep(
      stepNumber = "۱",
      title = "ورود پرسنل تاییدشده، مهمان و گزارش خطا",
      summary = "در ابتدای برنامه می‌توانید به عنوان پرسنل یا مهمان وارد شوید.",
      tips =
        listOf(
          "با ورود پرسنل ثبت‌شده، نام و سمت سازمانی به‌صورت خودکار در پروفایل ثبت شده و شماره همراه و کد ملی در Google Password Manager ذخیره می‌شوند تا در سامانه‌های معتبر چادرملو خودکار پر شوند.",
          "اگر هر دو فیلد نادرست باشند پیام «شما جز پرسنل نمی باشید» همراه با لینک «گزارش خطا» ظاهر می‌شود؛ در حالت مهمان بخش‌های «پروفایل»، «سامانه‌ها»، «نمای سه‌بعدی» و «پورتال» قفل هستند.",
          "در صفحه درباره ← دستگاه های متصل (پایین دسترسی و حریم خصوصی)، بخش دستگاه‌ها و کارت هر گوشی به‌صورت پیش‌فرض بسته هستند؛ از نسخه ۶۹.۰ به‌جای جستجوی وب نامرتبط، همیشه تصویر محلی استاندارد گوشی هوشمند نمایش داده می‌شود.",
        ),
      icon = Icons.Rounded.Lock,
    ),
    GuideStep(
      stepNumber = "۲",
      title = "صفحه اصلی خلوت و بازشدن کشویی درجای صنعت و معدن (نسخه ۸۵.۰)",
      summary = "تمام بخش‌ها از کادر جمنای تا پایین حذف شده‌اند؛ صفحه اصلی فقط بنر خوش‌آمد محوشونده ۵ ثانیه‌ای و دو کارت بزرگ «مجتمع صنعتی» و «مجتمع معدنی» را بدون اسکرول نمایش می‌دهد.",
      tips =
        listOf(
          "با لمس «مجتمع صنعتی» یا «مجتمع معدنی»، بدون بازشدن صفحه جدید و به‌صورت کشویی زیرمجموعه‌ها با عکس ظاهر می‌شوند (مثال: صنعت ← نیروگاه‌ها ← نیروگاه‌های خورشیدی ← ۴ سایت ← انتخاب امید چادرملو برای دیدن مشخصات و گالری تصاویر عمومی).",
          "در بالای نمای کشویی نوار مسیر (Breadcrumb) قرار دارد و دکمه بازگشت گوشی نیز پله‌به‌پله به سطح قبلی برمی‌گردد؛ بخش‌های تخصصی دیگر از منوی سه‌خطی ۳×۳ در دسترس هستند و در حالت مهمان قفل‌اند.",
        ),
      icon = Icons.Rounded.Factory,
    ),
    GuideStep(
      stepNumber = "۳",
      title = "کارت هویت یکپارچه پرسنل با دو سمت، گوگل و پلی‌گیمز (نسخه ۸۱.۰)",
      summary = "ادغام کامل حساب گوگل، همگام‌سازی ابری، ورود OTP و Google Play Games در همان کارت پرسنل همراه با نمایش مرتب و تمام‌عرض سمت اول و سمت دوم زیر هم.",
      tips =
        listOf(
          "برای پرسنل دُوسمتی (از جمله مالک سامانه: سمت اول «مدیر نیروگاه خورشیدی» و سمت دوم «توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو»)، دو کادر مجزا با شماره ۰۱ و ۰۲ بدون بریدگی متن نمایش داده می‌شود.",
          "در ویرایش پروفایل می‌توانید بین «سمت اول» و «سمت دوم» جابه‌جا شوید، حوزه (معدنی یا صنعتی) و واحد را انتخاب کنید و سمت را جستجو یا دستی وارد نمایید؛ اتصال گوگل، OTP و پلی‌گیمز همگی مستقیماً درون کارت هویت در دسترس‌اند.",
        ),
      icon = Icons.Rounded.Person,
    ),
    GuideStep(
      stepNumber = "۴",
      title = "گوینده دوگانه آفلاین/آنلاین و ۱۱ مدل هوش مصنوعی جمنای",
      summary = "در بخش تنظیمات ← هوش مصنوعی می‌توانید موتور صدا را بین «آفلاین (بدون اینترنت و فیلترشکن)» و «آنلاین (جمنای ابری)» جابه‌جا کنید.",
      tips =
        listOf(
          "حالت آفلاین مستقیماً از بسته‌های صوتی دانلودشده (DLC) یا موتور TTS داخلی گوشی بدون نیاز به اینترنت و فیلترشکن استفاده می‌کند.",
          "برای دریافت بسته‌های صوتی جداگانه فارسی و لهجه‌های انگلیسی (fa-IR، en-US، en-GB، en-IN) از پوشه Voice Packs گیت‌هاب یا باز کردن نصب‌کننده صدای سیستم گوشی، به «تنظیمات ← هوش مصنوعی ← مدیریت و دانلود بسته‌های صوتی» بروید.",
          "برای دریافت سریع‌تر مدل‌های سه‌بعدی (GLB)، بافت‌ها و نقشه‌ها بدون آپدیت گوگل‌پلی، از بخش «نمای سه‌بعدی ← تنظیمات موتور» یا «تنظیمات ← سرعت و باتری / اشتراک و خروجی» گزینه «بروزرسانی درون‌برنامه‌ای محتوای ۳D (پوشه 3D View Source گیت‌هاب)» را بزنید.",
          "در نسخه ۸۸.۰ همه بسته‌های داده قابل‌بروزرسانی (آزمون، کتابخانه فنی، فولدر سورس سه‌بعدی و بسته‌های صوتی) در «تنظیمات ← سرعت و باتری / اشتراک و خروجی ← مرکز یکپارچه بسته‌های DLC» یکجا قرار دارند و با بررسی هش SHA-256 فقط فایل‌های تغییریافته دوباره دانلود می‌شوند (فقط داده بدون APK، سازگار با گوگل‌پلی).",
          "از نسخه ۸۶.۰ تمامی منابع بخش آموزش و «درباره ← منابع» صرفاً از وب‌سایت‌ها، استانداردها و مقالات عمومی فارسی و بین‌المللی (مانند siemens-energy.com، isa.org، vgbe.energy، civilica.com و sid.ir) انتخاب شده‌اند.",
        ),
      icon = Icons.Rounded.AutoAwesome,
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
  var activeTab by rememberSaveable { mutableIntStateOf(0) }
  var quickQuestion by rememberSaveable { mutableStateOf("") }
  var quickAnswer by rememberSaveable { mutableStateOf("") }
  var quickLoading by rememberSaveable { mutableStateOf(false) }

  val tabLabels =
    if (isEn) listOf("Usage", "Exams & Units", "Converters")
    else listOf("روش استفاده", "آزمون و بخش‌ها", "مبدل‌های هوشمند")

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SectionCrownHeader(
        title = if (isEn) "Interactive App Guide & Tools" else "راهنمای جامع، درختواره تجهیزات و مبدل‌های هوشمند",
        subtitle = if (isEn) "Usage tips, KKS standard, exams, PDF library & converters" else "آشنایی با بخش‌ها، استاندارد KKS بلوک ۱ و ۲، دوره‌ها، آزمون‌ها و ابزارهای تبدیل متن",
        icon = Icons.Rounded.Settings,
        accentColor = MaterialTheme.colorScheme.primary,
      )

      // 4-Tab Pill Switcher
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().testTag("guide_tabs_row"),
      ) {
        tabLabels.forEachIndexed { idx, label ->
          val selected = activeTab == idx
          Surface(
            onClick = { activeTab = idx },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) Color(0xFF103774) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.2.dp, if (selected) Color(0xFFFBBF24) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("guide_tab_$idx"),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
          }
        }
      }

      when (activeTab) {
        0 -> {
          // Embedded Interactive Guide AI Q&A + Core Usage Steps
          Elevated3DBevelCard(accentColor = IndustrialCyan, contentPadding = PaddingValues(14.dp)) {
            Text(
              text = if (isEn) "Ask Guide AI Assistant" else "سؤال فوری از راهنمای هوشمند برنامه",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = ChadormaluAmber,
            )
            OutlinedTextField(
              value = quickQuestion,
              onValueChange = { quickQuestion = it },
              placeholder = { Text(if (isEn) "e.g., How to navigate Home menu & organized Settings?" else "مثلاً: چطور از منوی صفحه اصلی، تنظیمات ۸ بخشی و درختواره تجهیزات استفاده کنم؟") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("guide_ai_input"),
            )
            Button(
              onClick = {
                val q = quickQuestion.trim().ifEmpty { "نحوه دسترسی به پروفایل، پیمایش زنده ۳بعدی، سامانه‌های با اتوفیل و پورتال چیست؟" }
                quickLoading = true
                scope.launch {
                  val res = DualAiRepository.generateOneShot("به عنوان راهنمای اپلیکیشن چادرملو نسخه ${BuildConfig.VERSION_NAME}، پاسخ دقیق و کوتاه بده:\n$q", prefs)
                  quickAnswer = res.getOrElse { it.localizedMessage ?: "پاسخ دریافت نشد" }
                  quickLoading = false
                }
              },
              enabled = !quickLoading,
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("guide_ai_ask_button"),
            ) {
              if (quickLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
              else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isEn) "Ask Guide AI" else "دریافت راهنمایی با هوش مصنوعی")
              }
            }
            if (quickAnswer.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = adaptiveColor(Color.Black.copy(alpha = 0.25f), Color(0xFFF1F5F9)),
                border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                  Text(quickAnswer, style = MaterialTheme.typography.bodySmall, color = adaptiveColor(Color.White, Color(0xFF0F172A)), modifier = Modifier.weight(1f))
                  IconButton(onClick = { CloudTtsEngine.speak(context, quickAnswer, prefs) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "خواندن صوتی", tint = IndustrialCyan, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }

          guideUsageSteps.forEach { step ->
            GuideInfoCard(step = step)
          }
        }

        1 -> GuideExamsAndUnitsTabContent()
        else -> GuideConvertersTabContent(context = context)
      }
    }
  }
}

@Composable
private fun GuideInfoCard(step: GuideStep) {
  val visual = LocalAppVisualConfig.current
  val subtext = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  Elevated3DBevelCard(accentColor = MaterialTheme.colorScheme.primary, contentPadding = PaddingValues(14.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Surface(shape = RoundedCornerShape(10.dp), color = ChadormaluAmber) {
        Text(
          text = step.stepNumber,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Icon(step.icon, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(20.dp))
      Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
    Text(step.summary, style = MaterialTheme.typography.bodyMedium)
    step.tips.forEach { tip ->
      Text("• $tip", style = MaterialTheme.typography.bodySmall, color = subtext)
    }
  }
}

@Composable
private fun GuideExamsAndUnitsTabContent() {
  val items =
    listOf(
      GuideStep(
        "📝",
        "آزمون‌های تستی و تشریحی با فیلتر ۵ سطحی",
        "در پورتال ← آزمون می‌توانید سوالات را به صورت تستی چهارگزینه‌ای یا تشریحی کلیدواژه‌ای پاسخ دهید.",
        listOf(
          "فیلترهای آبشاری از سطح کلان (صنعتی/معدنی) تا واحد، سامانه، زیرسامانه و بانک مهندس شیفت قابل انتخاب‌اند.",
          "پاسخ به هر سوال تستی و ارزیابی تشریحی بلافاصله با تحلیل مهندسی و ثبت دقت در کارنامه همراه است.",
        ),
        Icons.Rounded.Quiz,
      ),
      GuideStep(
        "🌳",
        "درختواره تجهیزات مستقیم در پورتال (منوی سه‌خطی)",
        "پورتال (کتابخانه فنی) در ردیف دوم منوی سه‌خطی (زیر پروفایل و قفل برای مهمان) قرار دارد و بلافاصله درختواره تجهیزات با کدگذاری دوگانه CH/KKS را نمایش می‌دهد.",
        listOf(
          "با لمس هر شاخه (صنعت IND / معدن MIN) تا سطح زیرسامانه و تجهیز نهایی پیش بروید و برای هر تجهیز، بارکد QR بسازید یا از دستیار AI سوال بپرسید.",
          "از ابزارهای بالای پورتال می‌توانید مستقیم وارد «نمای سه بعدی»، «نقشه‌های ۳بعدی»، «آزمون تخصصی»، «جستجو و بارکد» یا «دستیار AI» شوید.",
        ),
        Icons.AutoMirrored.Rounded.MenuBook,
      ),
      GuideStep(
        "📍",
        "صفحه اول واحدها: فقط معرفی و لوکیشن پایین صفحه",
        "در تمامی واحدهای معدنی، صنعتی، فولادسازی، گندله‌سازی و نیروگاهی، صفحه اول هر بخش به شکل مینیمال تنها کارت «معرفی» و کارت موقعیت گوگل‌مپ در پایین صفحه را نمایش می‌دهد.",
        listOf(
          "با لمس کارت لوکیشن در پایین صفحه، موقعیت دقیق هر سایت در Google Maps باز می‌شود.",
          "پیش‌شماره‌های استاندارد تجهیزات در درختواره و جستجو: مشترکات و پست ارفع = 00 • بلوک ۱: G11=11، G12=12، S1=10 • بلوک ۲: G21=21، G22=22، S2=20.",
        ),
        Icons.Rounded.QrCodeScanner,
      ),
    )
  items.forEach { GuideInfoCard(it) }
}

private enum class ConverterKind(val title: String, val icon: ImageVector) {
  MIRROR("وارونه‌ساز متن", Icons.Rounded.SwapHoriz),
  FINGLISH("فینگلیش ⇄ فارسی", Icons.Rounded.Transform),
  KEYBOARD("کیبورد فارسی ⇄ انگلیسی", Icons.Rounded.Keyboard),
}

@Composable
private fun GuideConvertersTabContent(context: Context) {
  var kindIdx by rememberSaveable { mutableIntStateOf(0) }
  var reverseDirection by rememberSaveable { mutableStateOf(false) }
  var inputText by rememberSaveable { mutableStateOf("") }

  val kind = ConverterKind.entries.getOrElse(kindIdx) { ConverterKind.MIRROR }
  val outputText =
    when (kind) {
      ConverterKind.MIRROR -> TextConvertersUtil.mirrorText(inputText)
      ConverterKind.FINGLISH ->
        if (!reverseDirection) TextConvertersUtil.finglishToPersian(inputText)
        else TextConvertersUtil.persianToFinglish(inputText)
      ConverterKind.KEYBOARD ->
        if (!reverseDirection) TextConvertersUtil.fixKeyboardEnToFa(inputText)
        else TextConvertersUtil.fixKeyboardFaToEn(inputText)
    }

  Elevated3DBevelCard(
    accentColor = EmeraldEco,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.testTag("guide_converters_card"),
  ) {
    Text(
      text = "مبدل‌های هوشمند متن و کیبورد",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = ChadormaluAmber,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      ConverterKind.entries.forEachIndexed { idx, item ->
        FilterChip(
          selected = kindIdx == idx,
          onClick = { kindIdx = idx },
          label = { Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          modifier = Modifier.weight(1f).testTag("converter_kind_$idx"),
        )
      }
    }

    if (kind != ConverterKind.MIRROR) {
      val dirLabel =
        when (kind) {
          ConverterKind.FINGLISH -> if (!reverseDirection) "جهت فعلی: فینگلیش ← فارسی" else "جهت فعلی: فارسی ← فینگلیش"
          ConverterKind.KEYBOARD -> if (!reverseDirection) "جهت فعلی: حروف انگلیسی تایپ‌شده ← فارسی (sghl ← سلام)" else "جهت فعلی: حروف فارسی تایپ‌شده ← انگلیسی"
          ConverterKind.MIRROR -> ""
        }
      OutlinedButton(
        onClick = { reverseDirection = !reverseDirection },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("converter_direction_toggle"),
      ) {
        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(dirLabel, style = MaterialTheme.typography.labelMedium)
      }
    }

    OutlinedTextField(
      value = inputText,
      onValueChange = { inputText = it },
      label = { Text("متن ورودی را اینجا بنویسید یا پیست کنید", style = MaterialTheme.typography.labelSmall) },
      minLines = 3,
      modifier = Modifier.fillMaxWidth().testTag("converter_input"),
    )

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = adaptiveColor(Color.Black.copy(alpha = 0.25f), Color(0xFFF8FAFC)),
      border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "خروجی تبدیل‌شده:",
          style = MaterialTheme.typography.labelSmall,
          color = EmeraldEco,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = outputText.ifBlank { "نتیجه بلافاصله اینجا نمایش داده می‌شود..." },
          style = MaterialTheme.typography.bodyMedium,
          color = adaptiveColor(Color.White, Color(0xFF0F172A)),
          modifier = Modifier.testTag("converter_output"),
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = {
          if (outputText.isNotBlank()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Converted Text", outputText))
            Toast.makeText(context, "خروجی در کلیپ‌بورد کپی شد", Toast.LENGTH_SHORT).show()
          }
        },
        enabled = outputText.isNotBlank(),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("converter_copy_button"),
      ) {
        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("کپی نتیجه")
      }
      OutlinedButton(
        onClick = { inputText = "" },
        modifier = Modifier.minimumInteractiveComponentSize().testTag("converter_clear_button"),
      ) {
        Text("پاک‌کردن")
      }
    }
  }
}
