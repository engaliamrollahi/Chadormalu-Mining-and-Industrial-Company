package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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
          "در زبانه «واژه‌نامه نیروگاه» معانی اصطلاحاتی مانند ACC، ACCB، MLD، Solar Wash، SCADA و Trip را بیابید.",
        ),
      icon = Icons.Rounded.MenuBook,
    ),
    GuideStep(
      stepNumber = "۳",
      title = "بارکدخوان و بارکدساز تجهیزات",
      summary = "تولید و خواندن برچسب‌های QR و Code-128 برای شناسایی سریع تجهیزات.",
      tips =
        listOf(
          "در زبانه «بارکدخوان» پس از اجازه دوربین، بارکد یا رمزینه QR را اسکن کنید یا کد را دستی استعلام بگیرید.",
          "در زبانه «بارکد ساز» می‌توانید برای هر تجهیز یا کد دلخواه برچسب QR یا بارکد خطی بسازید.",
        ),
      icon = Icons.Rounded.QrCodeScanner,
    ),
    GuideStep(
      stepNumber = "۴",
      title = "دستیار هوش مصنوعی چادرملو",
      summary = "پاسخگویی هوشمند به پرسش‌های فنی درباره واحدها، ظرفیت‌ها و تجهیزات شرکت.",
      tips =
        listOf(
          "می‌توانید از پرسش‌های آماده شروع کنید یا سؤال فنی خود را تایپ نمایید.",
          "در صورت نیاز با گزینه «گفتگوی جدید» تاریخچه مکالمه را پاک کنید.",
        ),
      icon = Icons.Rounded.AutoAwesome,
    ),
    GuideStep(
      stepNumber = "۵",
      title = "پروفایل و تنظیمات برنامه",
      summary = "شخصی‌سازی ظاهر برنامه، اندازه قلم، نشان‌گذاری واحدها و دسترسی به راهنما و درباره.",
      tips =
        listOf(
          "از نوار بالا می‌توانید واحدهای مهم را نشان‌گذاری کرده و در بخش پروفایل مشاهده کنید.",
          "در تنظیمات حالت تاریک/روشن، اندازه نوشته‌ها و برآوردگر نیروگاهی را کنترل کنید.",
        ),
      icon = Icons.Rounded.Person,
    ),
  )

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.fillMaxSize().testTag("guide_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(26.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "راهنمای جامع استفاده از برنامه",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "آشنایی سریع با بخش‌های خانه، کتابخانه، بارکد، هوش مصنوعی و تنظیمات",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            )
          }
        }
      }

      guideSteps.forEach { step ->
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary,
              ) {
                Text(
                  text = step.stepNumber,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Icon(
                imageVector = step.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = step.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = step.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            step.tips.forEach { tip ->
              Text(
                text = "• $tip",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}
