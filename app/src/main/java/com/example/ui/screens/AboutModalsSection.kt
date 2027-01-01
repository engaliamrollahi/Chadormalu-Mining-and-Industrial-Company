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
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(visual.cornerRadius),
    color = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.2.dp, visual.resolvedCardBorder(accent)),
    shadowElevation = if (visual.tiles3dEnabled && !visual.batterySaver) 4.dp else 1.5.dp,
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
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val rules =
    listOf(
      "۱. محتوای مهندسی و آموزشی داخل برنامه (درختواره کد CH/KKS، نقشه‌های ۳بعدی، آمار تولید و ۱۰۰۰ سوال آزمون) صرفاً جهت آموزش، مرور فنی و ارتقای مهارت پرسنل و علاقه‌مندان است.",
      "۲. ورود پرسنل با تطبیق کد ملی و شماره همراه ثبت‌شده انجام شده و در Google Password Manager ذخیره می‌شود؛ در حالت مهمان بخش‌های پروفایل، پورتال، پیمایش زنده ۳بعدی و سامانه‌های چادرملو قفل هستند و مجتمع‌های صنعتی و معدنی روی خانه باز هستند.",
      "۳. در بخش سامانه‌های سازمانی، رفاهی و بیمه‌ای، اتصال مستقیماً به درگاه رسمی همان سازمان برقرار می‌شود؛ پرکردن خودکار کد ملی و شماره همراه تنها در دامنه‌های معتبر چادرملو انجام شده و دکمه ورود هیچ‌گاه به‌صورت خودکار فشرده نمی‌شود.",
      "۴. برای احترام به حریم خصوصی، برنامه تنها مجوزهای ضروری (دوربین برای اسکن بارکد و اینترنت برای AI و بروزرسانی) را استفاده می‌کند و هیچ SDK تبلیغاتی ندارد.",
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    titleContentColor = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface),
    textContentColor = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant),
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

  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    titleContentColor = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface),
    textContentColor = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant),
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
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val faqs =
    listOf(
      "تفاوت دسترسی پرسنل و مهمان چیست؟" to
        "پرسنل تاییدشده با وارد کردن کد ملی و شماره همراه ثبت‌شده به کل بخش‌ها دسترسی دارند؛ در حالت مهمان بخش‌های پروفایل، پورتال، پیمایش زنده ۳بعدی، سامانه‌ها و ابزارهای تخصصی منو قفل هستند.",
      "منوی ۴ ستونه و ۲۸ آیکون چه امکاناتی دارد؟" to
        "در نسخه ۹۸.۰، تمام ۲۸ بخش برنامه (شامل اخبار، تغییرات اخیر، نمای ۳بعدی، نقشه‌های سه‌بعدی، تور مجازی، آمار تولید، آزمون تخصصی، جستجو و بارکد، DLC Manager و خروج) در یک صفحه فشرده ۴×۷ بدون اسکرول قرار دارند.",
      "تفاوت سبک کادر «شیشه‌ای» و «آبی کوییز» چیست؟" to
        "در تنظیمات ← ظاهر و تم می‌توانید سبک تمام کادرهای برنامه را یکجا تغییر دهید. سبک پیش‌فرض «شیشه‌ای» کاملاً هماهنگ با کادرهای منو است و با انتخاب «آبی کوییز» تمام کادرهای برنامه به آبی درخشان تغییر رنگ می‌دهند.",
      "سه موتور گرافیکی (OpenGL، Unity و Unreal Engine) چطور کار می‌کنند؟" to
        "موتور پیش‌فرض برنامه OpenGL ES است که داخل برنامه قرار دارد. پروژه کامل یونیتی داخل پوشه‌های dlc/graphic_engine/unity/2022 تا 2026 قرار گرفته است (مناسب هر نسخه سال با URP منطبق). با قرار دادن خروجی رندرها در پوشه renders/ و دانلود بسته از DLC Manager، تنظیمات رندر و مدل‌های .glb آن واقعاً روی نمای سه‌بعدی اعمال می‌شوند (تمام فایل‌های دانلودی صرفاً داده و رسانه ایمن بدون کد اجرایی هستند).",
      "سهمیه و شمارنده توکن‌های هوش مصنوعی چگونه کار می‌کند؟" to
        "در بالای صفحه دستیار هوش مصنوعی، میزان توکن باقی‌مانده روزانه و شمارش معکوس دقیق تا زمان ریست خودکار در نیمه‌شب نمایش داده می‌شود. اتصال هوش مصنوعی از طریق Firebase AI Logic و App Check محافظت می‌شود.",
      "چطور برنامه را بروزرسانی کنیم یا برای همکاران بفرستیم؟" to
        "بروزرسانی برنامه از طریق گوگل‌پلی و گیت‌هاب در بخش «آپدیت» متمرکز شده است. برای ارسال برنامه در تنظیمات ← اشتراک و خروجی می‌توانید در هر دو حالت «ارسال مستقیم» و «ذخیره فایل» یکی از ۳ فرمت APK، XAPK یا AAB را انتخاب کنید.",
      "آیا می‌توانم برنامه را از ابتدا یاد بگیرم؟" to
        "بله! بخش «راهنما» برای نسخه ۹۸.۰ به‌صورت کامل برای مبتدی‌ها و از صفر تا صد بازنویسی شده است.",
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    titleContentColor = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface),
    textContentColor = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant),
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
