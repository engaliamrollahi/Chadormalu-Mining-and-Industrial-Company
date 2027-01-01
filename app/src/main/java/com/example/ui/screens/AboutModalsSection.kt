package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpCenter
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GiftCodeCatalog
import com.example.data.GiftCodeReward
import com.example.data.UserPreferencesState
import com.example.ui.theme.adaptiveColor

@Composable
internal fun AboutQuickActionRow(
  onOpenRules: () -> Unit,
  onOpenFaq: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().testTag("about_quick_actions_row"),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    QuizBlue3DQuickButton(
      title = "قوانین و مقررات",
      icon = Icons.Rounded.Gavel,
      accent = Color(0xFF60A5FA),
      onClick = onOpenRules,
      modifier = Modifier.weight(1f),
      testTag = "about_rules_button",
    )
    QuizBlue3DQuickButton(
      title = "سوالات متداول",
      icon = Icons.AutoMirrored.Rounded.HelpCenter,
      accent = Color(0xFF34D399),
      onClick = onOpenFaq,
      modifier = Modifier.weight(1f),
      testTag = "about_faq_button",
    )
  }
}

@Composable
private fun QuizBlue3DQuickButton(
  title: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = adaptiveColor(Color(0xFF103774), Color.White),
    border = BorderStroke(1.3.dp, adaptiveColor(Color(0xFF3B82F6).copy(alpha = 0.85f), Color(0xFF2563EB).copy(alpha = 0.4f))),
    shadowElevation = 6.dp,
    modifier = modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .drawBehind {
            drawLine(
              color = Color.White.copy(alpha = 0.25f),
              start = Offset(10.dp.toPx(), 1.5.dp.toPx()),
              end = Offset(size.width - 10.dp.toPx(), 1.5.dp.toPx()),
              strokeWidth = 1.6.dp.toPx(),
            )
            drawLine(
              color = Color(0xFF2563EB).copy(alpha = 0.25f),
              start = Offset(8.dp.toPx(), size.height - 2.dp.toPx()),
              end = Offset(size.width - 8.dp.toPx(), size.height - 2.dp.toPx()),
              strokeWidth = 4.dp.toPx(),
            )
          }
          .padding(horizontal = 6.dp, vertical = 11.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = accent,
        modifier = Modifier.size(21.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = adaptiveColor(Color.White, Color(0xFF0F172A)),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun AboutRulesDialog(onDismiss: () -> Unit) {
  val rules =
    listOf(
      "۱. محتوای مهندسی و آموزشی داخل برنامه (۲۰ دوره تمام‌متن PDF، ۱۲ مقاله تخصصی، درختواره کد CH/KKS و ۱۰۰۰ سوال آزمون) صرفاً جهت آموزش، مرور فنی و ارتقای مهارت پرسنل و علاقه‌مندان است.",
      "۲. ورود پرسنل با تطبیق کد ملی و شماره همراه ثبت‌شده انجام شده و در Google Password Manager ذخیره می‌شود؛ در حالت مهمان بخش «پروفایل» (شامل پورتال/کتابخانه فنی، پیمایش زنده ۳بعدی و سامانه‌های چادرملو) قفل است و مجتمع‌های صنعتی و معدنی روی خانه باز هستند.",
      "۳. در بخش سامانه‌های سازمانی، رفاهی و بیمه‌ای، اتصال مستقیماً به درگاه رسمی همان سازمان برقرار می‌شود؛ پرکردن خودکار کد ملی و شماره همراه تنها در دامنه‌های معتبر چادرملو انجام شده و دکمه ورود هیچ‌گاه به‌صورت خودکار فشرده نمی‌شود.",
      "۴. برای احترام به حریم خصوصی، برنامه تنها مجوزهای ضروری (دوربین برای اسکن بارکد و اینترنت برای AI و بروزرسانی) را استفاده می‌کند و هیچ SDK تبلیغاتی ندارد.",
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = adaptiveColor(Color(0xFF0F2136), Color.White),
    titleContentColor = adaptiveColor(Color.White, Color(0xFF0F172A)),
    textContentColor = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B)),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = adaptiveColor(Color(0xFF60A5FA), Color(0xFF2563EB)))
        Text("قوانین و مقررات استفاده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(
        modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rules.forEach { rule ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = adaptiveColor(Color(0xFF142B47), Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, adaptiveColor(Color(0xFF284D76), Color(0xFFCBD5E1))),
          ) {
            Text(
              text = rule,
              style = MaterialTheme.typography.bodySmall,
              color = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B)),
              modifier = Modifier.padding(11.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("rules_dialog_close")) {
        Text("متوجه شدم", color = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
internal fun AboutGiftCodeDialog(
  prefs: UserPreferencesState,
  onRedeem: (String, (GiftCodeReward?, String) -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  var codeInput by rememberSaveable { mutableStateOf("") }
  var feedbackMsg by rememberSaveable { mutableStateOf("") }
  var isSuccess by rememberSaveable { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = adaptiveColor(Color(0xFF0F2136), Color.White),
    titleContentColor = adaptiveColor(Color.White, Color(0xFF0F172A)),
    textContentColor = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B)),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFFF59E0B))
        Text("دریافت جایزه با کد هدیه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "کد هدیه خود را وارد کنید تا سکه، قلب، انرژی قهوه و XP فوری دریافت کنید.",
          style = MaterialTheme.typography.bodySmall,
          color = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF475569)),
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = adaptiveColor(Color(0xFF1A2E47), Color(0xFFFFFBEB)),
          border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.55f)),
        ) {
          Text(
            text = GiftCodeCatalog.sampleHintText(),
            style = MaterialTheme.typography.labelSmall,
            color = adaptiveColor(Color(0xFFFDE68A), Color(0xFF92400E)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
          )
        }
        OutlinedTextField(
          value = codeInput,
          onValueChange = { codeInput = it },
          label = { Text("کد هدیه (مثلاً SARV38)", style = MaterialTheme.typography.labelSmall) },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = adaptiveColor(Color.White, Color(0xFF0F172A)),
              unfocusedTextColor = adaptiveColor(Color.White, Color(0xFF0F172A)),
              focusedBorderColor = Color(0xFFF59E0B),
              unfocusedBorderColor = adaptiveColor(Color(0xFF335B85), Color(0xFFCBD5E1)),
            ),
          modifier = Modifier.fillMaxWidth().testTag("gift_code_input"),
        )
        Button(
          onClick = {
            onRedeem(codeInput) { reward, msg ->
              isSuccess = reward != null
              feedbackMsg = msg
              if (reward != null) codeInput = ""
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24), contentColor = Color(0xFF0F172A)),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(vertical = 11.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gift_code_redeem_button"),
        ) {
          Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("اعمال کد جایزه", fontWeight = FontWeight.Bold)
        }
        if (feedbackMsg.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isSuccess) Color(0xFF064E3B) else Color(0xFF3F1D2B),
            border = BorderStroke(1.dp, if (isSuccess) Color(0xFF34D399) else Color(0xFFF87171)),
          ) {
            Text(
              text = feedbackMsg,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.fillMaxWidth().padding(9.dp),
            )
          }
        }
        if (prefs.claimedGiftCodes.isNotEmpty()) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(15.dp))
            Text(
              text = "کدهای ثبت‌شده: ${prefs.claimedGiftCodes.joinToString(" • ")}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF94A3B8),
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("gift_dialog_close")) {
        Text("بستن", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
fun AboutFaqDialog(onDismiss: () -> Unit) {
  val faqs =
    listOf(
      "تفاوت دسترسی پرسنل و مهمان و بخش «دستگاه های متصل» چیست؟" to
        "پرسنل تاییدشده با وارد کردن کد ملی و شماره همراه ثبت‌شده به کل بخش‌ها دسترسی دارند؛ در حالت مهمان تنها کاشی «پروفایل» (که پورتال/کتابخانه، پیمایش زنده ۳بعدی و سامانه‌ها داخل آن هستند) نشان قفل دارد. در صفحه درباره ← دستگاه های متصل، این بخش و کارت هر گوشی به‌صورت پیش‌فرض بسته است.",
      "منوی سه‌خطی، جستجوی سراسری و تم روشن/تاریک چطور کار می‌کنند؟" to
        "در نسخه ۹۵.۰، تمام ۲۰ بخش منوی شیشه‌ای سه‌خطی (شامل «DLC Manager» و «خروج» با ظاهری کاملاً هم‌شکل با سایر دکمه‌ها) در همان چیدمان ۳ ستونه به‌صورت فشرده و پویا اندازه‌بندی شده‌اند تا همه آیکون‌ها در یک صفحه بدون اسکرول جا شوند. تم پیش‌فرض «مطابق سیستم» با پالت «هویت سازمانی چادرملو» است.",
      "پورتال (کتابخانه فنی) و کاشی‌های داخلی کجا هستند؟" to
        "بخش پورتال (نام جدید کتابخانه) در ردیف دوم منوی سه‌خطی (زیر پروفایل، قفل برای «بازدید کننده سازمانی») قرار دارد. ابزارهای بالای پورتال (نمای سه بعدی، نقشه‌ها، تور مجازی، نمودار تولید، اخبار، آزمون، جستجو و AI)، مسیر درختواره تجهیزات و بخش‌های جزئیات هر تجهیز همگی منظم و هماهنگ با تنظیمات ظاهر طراحی شده‌اند.",
      "«پیمایش زنده (جهان‌باز ۳بعدی)» و «سامانه‌ها» کجا هستند؟" to
        "هر دو بخش همراه «پورتال» در ردیف دوم منوی سه‌خطی قرار دارند. ۵ دنیای پیمایش زنده سه‌بعدی از مقیاس واقعی کیلومتری گوگل‌مپ (تا ۴.۴×۳.۹ km در مجتمع صنعتی چادرملو)، زوم ماهواره‌ای خودکار z14..z16، کشوی تاشوی «ابزارها»، نورپردازی Cook-Torrance PBR، ۱۰ سطح گرافیک و بروزرسانی داده ۳D از گیت‌هاب بهره می‌برند.",
      "تفاوت مدل‌های رایگان و پولی جمنای و بررسی اشتراک گوگل چگونه است؟" to
        "ChatGPT فعلاً حذف شده و برنامه به‌طور کامل از هوش مصنوعی گوگل (Firebase AI Logic + App Check) با ۱۱ مدل شامل «جمنای ۴ هیدروژن» و «جمنای ۴ هلیوم» (رایگان) استفاده می‌کند. کنار هر مدل وضعیت رایگان یا پولی (پلاس، پرو، اولترا) درج شده است.",
      "تنظیمات پیش‌فرض برنامه و نحوه تغییر ظاهر و آب‌وهوا چگونه است؟" to
        "صفحه تنظیمات فقط شامل ۸ کاشی مربعی دسته‌بندی است. تنظیمات پیش‌فرض: تم مطابق سیستم، پالت «هویت سازمانی چادرملو»، آب‌وهوای زنده خاموش و سرعت اجرای توربو. برای تغییر رنگ، قاب ۳بعدی و آب‌وهوا به «ظاهر و تم» و برای سرعت به «سرعت و باتری» مراجعه کنید.",
      "آیا می‌توانم برنامه را برای همکارانم ارسال کنم؟" to
        "بله، در تنظیمات ← اشتراک و خروجی می‌توانید فایل نصبی را مستقیم با Quick Share / تلگرام بفرستید یا در پوشه Download ذخیره کنید؛ همچنین مستندات و پیش‌نمایش بخش‌های اصلی برنامه در Readme.MD (نسخه ۹۵.۰) درج شده است.",
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = adaptiveColor(Color(0xFF0F2136), Color.White),
    titleContentColor = adaptiveColor(Color.White, Color(0xFF0F172A)),
    textContentColor = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B)),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.AutoMirrored.Rounded.HelpCenter, contentDescription = null, tint = Color(0xFF10B981))
        Text("سوالات متداول", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(
        modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        faqs.forEach { (q, a) ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = adaptiveColor(Color(0xFF142B47), Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, adaptiveColor(Color(0xFF284D76), Color(0xFFCBD5E1))),
          ) {
            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(q, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = adaptiveColor(Color(0xFF7DD3FC), Color(0xFF0369A1)))
              Text(a, style = MaterialTheme.typography.bodySmall, color = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B)))
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("faq_dialog_close")) {
        Text("بستن", color = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), fontWeight = FontWeight.Bold)
      }
    },
  )
}
