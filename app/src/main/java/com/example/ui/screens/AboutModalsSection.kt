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
    color = Color(0xFF103774),
    border = BorderStroke(1.3.dp, Color(0xFF3B82F6).copy(alpha = 0.85f)),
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
              color = Color(0xFF071F48),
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
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
internal fun AboutRulesDialog(onDismiss: () -> Unit) {
  val rules =
    listOf(
      "۱. محتوای مهندسی و آموزشی داخل برنامه (۲۰ دوره تمام‌متن PDF، ۱۲ مقاله تخصصی، درختواره کد CH/KKS و ۱۰۰۰ سوال آزمون) صرفاً جهت آموزش، مرور فنی و ارتقای مهارت پرسنل و علاقه‌مندان است.",
      "۲. ورود پرسنل با تطبیق کد ملی و شماره همراه ثبت‌شده انجام شده و نام و سمت سازمانی به‌صورت خودکار در پروفایل تنظیم می‌شود؛ در حالت مهمان بخش‌های کتابخانه، سامانه‌ها و پروفایل قفل هستند و لیست «دستگاه های متصل» در بخش درباره نمایش داده می‌شود.",
      "۳. در بخش سامانه‌های سازمانی، رفاهی و بیمه‌ای، اتصال مستقیماً به درگاه رسمی همان سازمان برقرار می‌شود و برنامه هیچ رمز یا اطلاعات بانکی شما را ذخیره نمی‌کند.",
      "۴. برای احترام به حریم خصوصی، برنامه تنها مجوزهای ضروری (دوربین برای اسکن بارکد و اینترنت برای AI و بروزرسانی) را استفاده می‌کند و هیچ SDK تبلیغاتی ندارد.",
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0F2136),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Color(0xFF60A5FA))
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
            color = Color(0xFF142B47),
            border = BorderStroke(1.dp, Color(0xFF284D76)),
          ) {
            Text(
              text = rule,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFE2E8F0),
              modifier = Modifier.padding(11.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("rules_dialog_close")) {
        Text("متوجه شدم", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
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
    containerColor = Color(0xFF0F2136),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFFFBBF24))
        Text("دریافت جایزه با کد هدیه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "کد هدیه خود را وارد کنید تا سکه، قلب، انرژی قهوه و XP فوری دریافت کنید.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFCBD5E1),
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFF1A2E47),
          border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f)),
        ) {
          Text(
            text = GiftCodeCatalog.sampleHintText(),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFDE68A),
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
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedBorderColor = Color(0xFFFBBF24),
              unfocusedBorderColor = Color(0xFF335B85),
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
internal fun AboutFaqDialog(onDismiss: () -> Unit) {
  val faqs =
    listOf(
      "تفاوت دسترسی پرسنل و مهمان و بخش «دستگاه های متصل» چیست؟" to
        "پرسنل تاییدشده با وارد کردن کد ملی و شماره همراه ثبت‌شده به کل بخش‌ها دسترسی دارند؛ در حالت مهمان کاشی‌های کتابخانه، سامانه‌ها و پروفایل در صفحه اصلی نشان قفل دارند. همچنین در صفحه درباره ← دستگاه های متصل، این بخش و کارت هر گوشی به‌صورت پیش‌فرض بسته بوده و با لمس هر دستگاه، مشخصات کامل آن همراه با تصویر گوشی نمایش داده می‌شود.",
      "بخش تب‌ها کجا رفته و چطور بین صفحات جابه‌جا شوم؟" to
        "نوار تب پایین حذف شده است و تمام بخش‌های اصلی (کتابخانه، سامانه‌ها، پروفایل، راهنما، تنظیمات و درباره) مستقیماً در صفحه اصلی به‌صورت منوی مربعی دوتایی قرار دارند؛ با دکمه بازگشت بالای صفحه نیز به خانه برمی‌گردید.",
      "صفحه اول هر واحد صنعتی یا نیروگاهی و کاشی‌های داخلی چگونه نمایش داده می‌شوند؟" to
        "برای دسترسی راحت‌تر و بدون اسکرول افقی، منوهای خانه، ابزارهای بالای کتابخانه (نمای سه بعدی، نقشه‌ها، آزمون، جستجو و AI)، مسیر درختواره تجهیزات و بخش‌های ۵‌گانه جزئیات هر تجهیز همگی به‌صورت کاشی‌های مربعی آیکون‌دار منظم طراحی شده‌اند. صفحه اول هر واحد نیز فقط شامل معرفی و لوکیشن گوگل‌مپ پایین صفحه است.",
      "بخش «پیمایش زنده (جهان‌باز ۳بعدی)» و «نمای سه بعدی» کجا هستند؟" to
        "در صفحه اصلی روی کارت «پیمایش زنده» بزنید تا با آدمک مهندس و جوی‌استیک در نیروگاه سرو، خورشیدی امید، معدن و فولاد قدم بزنید، سوار خودروی گشت شوید، چرخه روز/شب را عوض کنید یا روی «ماهواره زنده گوگل» پیمایش کنید. بخش «نمای سه بعدی» (۱۳ سایت) و ۱۲ نقشه خطی CAD 3D نیز در کتابخانه قرار دارند.",
      "تفاوت مدل‌های رایگان و پولی جمنای و بررسی اشتراک گوگل چگونه است؟" to
        "ChatGPT فعلاً حذف شده و برنامه به‌طور کامل از هوش مصنوعی گوگل (Firebase AI Logic + App Check) استفاده می‌کند. کنار هر مدل وضعیت رایگان یا پولی (پلاس، پرو، اولترا) درج شده است؛ مدل‌های رایگان همیشه فعال‌اند و با ورود با حساب گوگل می‌توانید سطح اشتراک ثبت‌شده روی سرور خود را بررسی کنید.",
      "چطور ظاهر کارت‌ها، فونت و آب‌وهوای پس‌زمینه را عوض کنم؟" to
        "در صفحه تنظیمات هر بخش در صفحه اختصاصی خودش قرار دارد: برای رنگ، قاب ۳بعدی و آب‌وهوا به «ظاهر و تم» و برای فونت و اندازه متن به «فونت و اندازه متن» مراجعه کنید.",
      "آیا می‌توانم برنامه را برای همکارانم ارسال کنم؟" to
        "بله، در تنظیمات ← اشتراک و خروجی می‌توانید فایل نصبی را مستقیم با Quick Share / تلگرام بفرستید یا در پوشه Download ذخیره کنید.",
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0F2136),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.AutoMirrored.Rounded.HelpCenter, contentDescription = null, tint = Color(0xFF34D399))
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
            color = Color(0xFF142B47),
            border = BorderStroke(1.dp, Color(0xFF284D76)),
          ) {
            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(q, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF7DD3FC))
              Text(a, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("faq_dialog_close")) {
        Text("بستن", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
      }
    },
  )
}
