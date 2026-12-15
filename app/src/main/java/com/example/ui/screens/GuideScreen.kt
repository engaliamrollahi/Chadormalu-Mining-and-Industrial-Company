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
import com.example.ui.theme.MapnaCyan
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
          "با ورود پرسنل ثبت‌شده، نام و سمت سازمانی به‌صورت خودکار در پروفایل ثبت شده و کل بخش‌ها باز می‌شوند؛ اگر کد ملی یا شماره همراه اشتباه باشد پیام خطای همان فیلد نمایش داده می‌شود.",
          "اگر هر دو فیلد نادرست باشند پیام «شما جز پرسنل نمی باشید» همراه با لینک «گزارش خطا» ظاهر می‌شود؛ برای مهمان نیز بخش‌های کتابخانه، سامانه‌ها و پروفایل قفل است.",
          "در تب درباره ← دستگاه های متصل (پایین دسترسی و حریم خصوصی)، بخش دستگاه‌ها و کارت هر گوشی به‌صورت پیش‌فرض بسته هستند؛ با لمس هر گوشی، مشخصات کامل (نسخه برنامه، سریال، مدل، اندروید، لوکیشن، IP و سیم‌کارت) به‌همراه عکس گوشی از سایت سازنده یا مرجع گوگل نمایش داده می‌شود.",
        ),
      icon = Icons.Rounded.Lock,
    ),
    GuideStep(
      stepNumber = "۲",
      title = "بخش خانه و کتابخانه (کاشی مقالات تخصصی)",
      summary = "صفحه اصلی ویژه دو مجتمع صنعتی و معدنی است و کاشی ۱۲ مقاله تخصصی مستقیماً در بخش کتابخانه قرار دارد.",
      tips =
        listOf(
          "در بخش مجتمع صنعتی گزینه‌های نیروگاه (خورشیدی امید با راهنمای میدانی ۵۰ ACCB و سولارواش، و سیکل ترکیبی سرو)، فولادسازی و گندله‌سازی و احیا مستقیم در دسترس هستند.",
          "۱۲ مقاله تخصصی پایش روغن و توربین (kordizade)، تولید فولاد ایران (ahanmadan) و فناوری بومی PERED در تب کتابخانه، بخش آموزش و معرفی واحدها قابل مطالعه‌اند.",
        ),
      icon = Icons.Rounded.Factory,
    ),
    GuideStep(
      stepNumber = "۳",
      title = "جستجوی تجهیزات، بارکدخوان و بارکدساز دوگانه (پرسنل)",
      summary = "اسکن زنده و تولید برچسب‌های QR و Code-128 مستقیماً در بخش کتابخانه ← جستجوی تجهیزات قرار گرفته است.",
      tips =
        listOf(
          "بر اساس کدگذاری چادرملو (CH-IND-CCPP-TRB-LUB-PMPDC) یا کد استاندارد زیمنس KKS (11MBV22AP001 برای پمپ DC لوب‌اویل G11؛ یا پیش‌شماره‌های بلوک ۱: 11/12/10 و بلوک ۲: 21/22/20) جستجو کنید.",
          "با کلید دوربین داخل کادر جستجو بارکدخوان زنده را باز کرده یا برچسب QR دوگانه بسازید.",
        ),
      icon = Icons.Rounded.QrCodeScanner,
    ),
    GuideStep(
      stepNumber = "۴",
      title = "استودیوی AI دوگانه، شخصی‌سازی ۳بعدی و گوینده ابری",
      summary = "پرسش تخصصی از Gemini یا ChatGPT همراه با ۷ شخصیت و تغییر ظاهر برنامه در تنظیمات.",
      tips =
        listOf(
          "در تنظیمات می‌توانید مدل هوش مصنوعی، عمق تفکر، ۵ قاب ۳بعدی، ۶ آب‌وهوای زنده، موزیک ۲۰ قطعه‌ای و صدای گوینده خانم/آقا را تنظیم کنید.",
          "روی هر پیام دستیار دکمه بلندگو را لمس کنید تا با گوینده ابری بدون نیاز به بسته TTS گوشی پخش شود.",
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
        title = if (isEn) "Interactive App Guide & Tools" else "راهنمای جامع، آموزش KKS و مبدل‌های هوشمند",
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
          Elevated3DBevelCard(accentColor = MapnaCyan, contentPadding = PaddingValues(14.dp)) {
            Text(
              text = if (isEn) "Ask Guide AI Assistant" else "سؤال فوری از راهنمای هوشمند برنامه",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = ChadormaluAmber,
            )
            OutlinedTextField(
              value = quickQuestion,
              onValueChange = { quickQuestion = it },
              placeholder = { Text(if (isEn) "e.g., How to study KKS training & 20 PDFs?" else "مثلاً: تفاوت پیش‌شماره KKS بلوک ۱ و ۲ چیست یا چطور آموزش KKS را باز کنم؟") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("guide_ai_input"),
            )
            Button(
              onClick = {
                val q = quickQuestion.trim().ifEmpty { "نحوه استفاده از بخش آموزش KKS، ساختار بلوک ۱ و ۲ چادرملو، ۲۰ دوره PDF، ۱۲ مقاله تخصصی و آزمون ۱۰۰۰ سوالی چیست؟" }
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
              Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.22f), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                  Text(quickAnswer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                  IconButton(onClick = { CloudTtsEngine.speak(context, quickAnswer, prefs) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "خواندن صوتی", tint = MapnaCyan, modifier = Modifier.size(18.dp))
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
        "در کتابخانه ← آزمون می‌توانید سوالات را به صورت تستی چهارگزینه‌ای یا تشریحی کلیدواژه‌ای پاسخ دهید.",
        listOf(
          "فیلترهای آبشاری از سطح کلان (صنعتی/معدنی) تا واحد، سامانه، زیرسامانه و بانک مهندس شیفت قابل انتخاب‌اند.",
          "پاسخ به هر سوال تستی و ارزیابی تشریحی بلافاصله با تحلیل مهندسی و ثبت دقت در کارنامه همراه است.",
        ),
        Icons.Rounded.Quiz,
      ),
      GuideStep(
        "📚",
        "۲۰ دوره تمام‌متن PDF، بخش آموزش KKS، ۱۲ مقاله و ۱۳۵ واژه در کتابخانه",
        "تمام فصول کتابچه‌های زیمنس SGT5-2000E، توربین بخار E-Type، مپنا و خورشیدی امید در ۵ شاخه، بخش کامل «آموزش KKS» و کاشی مجزای مقالات پایش روغن، فولاد ایران و PERED در کتابخانه در دسترس‌اند.",
        listOf(
          "در هر فصل جداول پارامتر، گام‌های SGC، نکات بهره‌برداری و دکمه پرش مستقیم به درختواره و هوش مصنوعی قرار دارد.",
          "۱۲ مقاله تخصصی از kordizade.com، ahanmadan.com و گزارش فناوری بومی PERED در تب کتابخانه و معرفی واحدها با جستجو و فیلتر قابل مطالعه‌اند.",
        ),
        Icons.AutoMirrored.Rounded.MenuBook,
      ),
      GuideStep(
        "🏷️",
        "آموزش KKS و ساختار کدگذاری بلوک ۱ و ۲ نیروگاه سرو چادرملو",
        "جزوه کامل KKS توربین گاز (۱۴ صفحه طرح نیام + سیگنال‌های XG01–XG54) و توربین بخار (۴ صفحه + جداول ۱ تا ۳) بدون حذف حتی یک کلمه در بخش کتابخانه و آموزش آورده شده است.",
        listOf(
          "پیش‌شماره واحدها (F0): مشترکات و پست ارفع = 00 • بلوک ۱: واحدهای گازی G11=11، G12=12 و واحد بخار S1=10 • بلوک ۲: واحدهای گازی G21=21، G22=22 و واحد بخار S2=20.",
          "کلیدهای سیستم (F1+F2+F3): توربین گاز MBA/MBM/MBN/MBP/MBV/MBX/MPR/MBR/MBL و توربین بخار MAA/MAC/MAD/MAG/MAJ/MAK/MAL/MAN/MAV/MAW و ژنراتور MK.",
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
      color = Color.Black.copy(alpha = 0.25f),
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
