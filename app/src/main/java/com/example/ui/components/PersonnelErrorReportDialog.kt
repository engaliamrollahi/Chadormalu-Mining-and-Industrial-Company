package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReportProblem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.adaptiveColor
import com.example.util.LoginValidationUtil

@Composable
fun NotPersonnelErrorBanner(
  message: String,
  onReportClick: () -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = adaptiveColor(Color(0xFF3F1D2B), Color(0xFFFEF2F2)),
    border = BorderStroke(1.2.dp, adaptiveColor(Color(0xFFF87171).copy(alpha = 0.75f), Color(0xFFDC2626).copy(alpha = 0.5f))),
    modifier = modifier.fillMaxWidth().testTag("${testTagPrefix}_not_personnel_error_box"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.ReportProblem,
          contentDescription = null,
          tint = adaptiveColor(Color(0xFFFCA5A5), Color(0xFFDC2626)),
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = message,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = adaptiveColor(Color(0xFFFEE2E2), Color(0xFF991B1B)),
          modifier = Modifier.testTag("${testTagPrefix}_not_personnel_message"),
        )
      }
      TextButton(
        onClick = onReportClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
        modifier = Modifier.testTag("${testTagPrefix}_report_error_link"),
      ) {
        Text(
          text = "گزارش خطا",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = adaptiveColor(Color(0xFFFDE68A), Color(0xFFB45309)),
        )
      }
    }
  }
}

@Composable
fun PersonnelErrorReportDialog(
  enteredNationalCode: String,
  enteredPhoneNumber: String,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var nationalCode by rememberSaveable(enteredNationalCode) { mutableStateOf(enteredNationalCode) }
  var phoneNumber by rememberSaveable(enteredPhoneNumber) { mutableStateOf(enteredPhoneNumber) }
  var description by rememberSaveable { mutableStateOf("") }

  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val bodyInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val borderInk = visual.resolvedCardBorder(IndustrialCyan)
  val labelInk = adaptiveColor(Color(0xFF93C5FD), Color(0xFF475569))

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface),
    titleContentColor = titleInk,
    textContentColor = bodyInk,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = ChadormaluAmber)
        Text("گزارش خطا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = nationalCode,
          onValueChange = { nationalCode = LoginValidationUtil.normalizeDigits(it).take(10) },
          label = { Text("کد ملی وارد شده") },
          leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = IndustrialCyan) },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = titleInk,
              unfocusedTextColor = titleInk,
              focusedBorderColor = IndustrialCyan,
              unfocusedBorderColor = borderInk,
              focusedLabelColor = IndustrialCyan,
              unfocusedLabelColor = labelInk,
            ),
          modifier = Modifier.fillMaxWidth().testTag("report_error_national_code_input"),
        )

        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { phoneNumber = LoginValidationUtil.normalizeDigits(it).take(11) },
          label = { Text("شماره همراه وارد شده") },
          leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = IndustrialCyan) },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = titleInk,
              unfocusedTextColor = titleInk,
              focusedBorderColor = IndustrialCyan,
              unfocusedBorderColor = borderInk,
              focusedLabelColor = IndustrialCyan,
              unfocusedLabelColor = labelInk,
            ),
          modifier = Modifier.fillMaxWidth().testTag("report_error_phone_input"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("توضیحات") },
          placeholder = { Text("توضیح خطا یا درخواست ثبت اطلاعات پرسنلی را بنویسید...") },
          leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null, tint = ChadormaluAmber) },
          minLines = 3,
          maxLines = 5,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = titleInk,
              unfocusedTextColor = titleInk,
              focusedBorderColor = ChadormaluAmber,
              unfocusedBorderColor = borderInk,
              focusedLabelColor = ChadormaluAmber,
              unfocusedLabelColor = labelInk,
            ),
          modifier = Modifier.fillMaxWidth().testTag("report_error_description_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val reportText =
            LoginValidationUtil.buildDeveloperErrorReport(
              nationalCode = nationalCode,
              phoneNumber = phoneNumber,
              description = description,
              versionName = BuildConfig.VERSION_NAME,
            )
          sendErrorReportToDeveloper(context, reportText)
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco, contentColor = Color(0xFF062018)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("report_error_send_btn"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text("ارسال به توسعه‌ دهنده", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("report_error_cancel_btn"),
      ) {
        Text("بستن", color = labelInk)
      }
    },
  )
}

private fun sendErrorReportToDeveloper(context: Context, reportText: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("Chadormalu Personnel Error Report", reportText))

  val emailIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "message/rfc822"
      putExtra(Intent.EXTRA_EMAIL, arrayOf("aliamrollahi76@gmail.com"))
      putExtra(Intent.EXTRA_SUBJECT, "گزارش خطای ورود پرسنل - سوپر اپلیکیشن چادرملو")
      putExtra(Intent.EXTRA_TEXT, reportText)
    }

  val shareIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "گزارش خطای ورود پرسنل - سوپر اپلیکیشن چادرملو")
      putExtra(Intent.EXTRA_TEXT, reportText)
    }

  val launched =
    runCatching {
      context.startActivity(Intent.createChooser(emailIntent, "ارسال گزارش به توسعه‌دهنده"))
      true
    }.getOrElse {
      runCatching {
        context.startActivity(Intent.createChooser(shareIntent, "ارسال گزارش به توسعه‌دهنده"))
        true
      }.getOrElse {
        runCatching {
          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/EngAliAmr")))
          true
        }.getOrDefault(false)
      }
    }

  val toastMsg =
    if (launched) "متن گزارش کپی شد و پنجره ارسال به توسعه‌دهنده باز گردید."
    else "متن گزارش کپی شد؛ می‌توانید مستقیماً برای @EngAliAmr ارسال کنید."
  Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
}
