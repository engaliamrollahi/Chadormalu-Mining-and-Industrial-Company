package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.MapnaCyan
import kotlinx.coroutines.launch

private data class GuideStep(
  val stepNumber: String,
  val title: String,
  val summary: String,
  val tips: List<String>,
  val icon: ImageVector,
)

private val guideSteps =
  listOf(
    GuideStep(
      stepNumber = "۱",
      title = "بخش خانه: مجتمع صنعتی و مجتمع معدنی",
      summary = "از صفحه اصلی می‌توانید بین مجتمع صنعتی اردکان و مجتمع معدنی چادرملو جابه‌جا شوید.",
      tips =
        listOf(
          "در بخش مجتمع صنعتی گزینه‌های نیروگاه (خورشیدی امید با راهنمای میدانی ۵۰ ACCB، ۱۲ رویه عیب‌یابی و سولارواش، و سیکل ترکیبی سرو)، فولادسازی و گندله‌سازی و احیا مستقیم در دسترس هستند.",
          "در هر واحد می‌توانید مشخصات فنی، مراحل فرآیند و برآوردگر تولید نیروگاهی را مشاهده کنید.",
        ),
      icon = Icons.Rounded.Factory,
    ),
    GuideStep(
      stepNumber = "۲",
      title = "کتابخانه: تجهیزات و واژه‌نامه نیروگاه",
      summary = "در کتابخانه علاوه بر جستجو و فیلتر تجهیزات صنعتی، ۷۵ اصطلاح تخصصی نیروگاهی همراه با معادل انگلیسی و تلفظ نیز در دسترس است.",
      tips =
        listOf(
          "بر اساس نام یا کد تجهیز (مانند CH-MIN-101، CH-CCPP-406 یا CH-SOL-506) جستجو کنید و به بارکدساز یا AI بفرستید.",
          "در کاشی «واژه‌نامه نیروگاه» معانی اصطلاحاتی مانند ACC، ACCB، MLD، Solar Wash، SCADA و Trip را بیابید.",
        ),
      icon = Icons.Rounded.MenuBook,
    ),
    GuideStep(
      stepNumber = "۳",
      title = "بارکدخوان و بارکدساز تجهیزات",
      summary = "تولید و خواندن برچسب‌های QR و Code-128 برای شناسایی سریع تجهیزات.",
      tips =
        listOf(
          "در بخش «بارکدخوان» پس از اجازه دوربین، بارکد یا رمزینه QR را اسکن کنید یا کد را دستی استعلام بگیرید.",
          "در بخش «بارکد ساز» می‌توانید برای هر تجهیز یا کد دلخواه برچسب QR یا بارکد خطی بسازید.",
        ),
      icon = Icons.Rounded.QrCodeScanner,
    ),
    GuideStep(
      stepNumber = "۴",
      title = "استودیوی هوش مصنوعی دوگانه و گوینده ابری (Cloud TTS)",
      summary = "پرسش تخصصی از Gemini یا OpenAI همراه با ۷ شخصیت و خواندن صوتی ۱۰۰٪ متن‌های بلند.",
      tips =
        listOf(
          "در تنظیمات می‌توانید مدل هوش مصنوعی، عمق تفکر، لحن (رسمی، خلاقانه، لاتی، دهه هشتادی...) و صدای گوینده خانم/آقا را تنظیم کنید.",
          "روی هر پیام دستیار می‌توانید دکمه بلندگو را لمس کنید تا با گوینده ابری بدون نیاز به بسته TTS گوشی پخش شود.",
        ),
      icon = Icons.Rounded.AutoAwesome,
    ),
    GuideStep(
      stepNumber = "۵",
      title = "پروفایل جلالی، ۹۳ قهرمان و ۱۰۰ دستاورد",
      summary = "ثبت تاریخ تولد شمسی، ورود با گوگل یا OTP، انتخاب آواتار و کارنامه حرفه‌ای با سکه و انرژی.",
      tips =
        listOf(
          "در پروفایل تاریخ تولد جلالی و جنسیت را برای تطبیق هوشمند لحن «فارسی خودمونی» تنظیم کنید.",
          "با بازدید واحدها و گفتگو با هوش مصنوعی سکه و دستاوردهای تالار افتخارات را باز کنید.",
        ),
      icon = Icons.Rounded.Person,
    ),
  )

@Composable
fun GuideScreen(
  prefs: UserPreferencesState,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH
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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SectionCrownHeader(
        title = if (isEn) "Interactive Application Guide" else "راهنمای جامع و تعاملی سامانه",
        subtitle = if (isEn) "Explore units, AI Studio, Audio Engine & Cloud Profile" else "آشنایی سریع با خانه، کتابخانه، بارکد، استودیو AI و پروفایل",
        icon = Icons.Rounded.Settings,
        accentColor = MaterialTheme.colorScheme.primary,
      )

      // Embedded Interactive Guide AI Q&A
      Elevated3DBevelCard(accentColor = MapnaCyan, contentPadding = PaddingValues(14.dp)) {
        Text(
          text = if (isEn) "Ask Guide AI Assistant" else "سؤال فوری از راهنمای هوشمند برنامه",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MapnaCyan,
        )
        OutlinedTextField(
          value = quickQuestion,
          onValueChange = { quickQuestion = it },
          placeholder = { Text(if (isEn) "e.g., How to export APK or switch to OpenAI?" else "مثلاً: چطور فونت دلخواه اضافه کنم یا برنامه را اشتراک بگذارم؟") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("guide_ai_input"),
        )
        Button(
          onClick = {
            val q = quickQuestion.trim().ifEmpty { "نحوه استفاده از استودیوی AI و بارکدخوان کتابخانه چیست؟" }
            quickLoading = true
            scope.launch {
              val res = DualAiRepository.generateOneShot("به عنوان راهنمای اپلیکیشن چادرملو نسخه ۲۷، پاسخ دقیق و کوتاه بده:\n$q", prefs)
              quickAnswer = res.getOrElse { it.localizedMessage ?: "پاسخ دریافت نشد" }
              quickLoading = false
            }
          },
          enabled = !quickLoading,
          modifier = Modifier.fillMaxWidth().testTag("guide_ai_ask_button"),
        ) {
          if (quickLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
          else {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isEn) "Ask Guide AI" else "دریافت راهنمایی با هوش مصنوعی")
          }
        }
        if (quickAnswer.isNotBlank()) {
          Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
              Text(quickAnswer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
              IconButton(onClick = { CloudTtsEngine.speak(context, quickAnswer, prefs) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "خواندن صوتی", tint = MapnaCyan, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }

      guideSteps.forEach { step ->
        Elevated3DBevelCard(accentColor = MaterialTheme.colorScheme.primary, contentPadding = PaddingValues(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary) {
              Text(
                text = step.stepNumber,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Icon(step.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          }
          Text(step.summary, style = MaterialTheme.typography.bodyMedium)
          step.tips.forEach { tip ->
            Text("• $tip", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }
}
