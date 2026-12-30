package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.util.LoginValidationUtil

@Composable
fun GuestLockedSectionGate(
  sectionTitle: String,
  testTagPrefix: String,
  initialNationalCode: String,
  initialPhoneNumber: String,
  onUnlockAsPersonnel: (nationalCode: String, phoneNumber: String) -> Unit,
  onGoToHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var nationalCode by rememberSaveable { mutableStateOf(initialNationalCode) }
  var phoneNumber by rememberSaveable { mutableStateOf(initialPhoneNumber) }
  var natError by rememberSaveable { mutableStateOf<String?>(null) }
  var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
  var notPersonnelError by rememberSaveable { mutableStateOf<String?>(null) }
  var showErrorReportDialog by rememberSaveable { mutableStateOf(false) }

  if (showErrorReportDialog) {
    PersonnelErrorReportDialog(
      enteredNationalCode = nationalCode,
      enteredPhoneNumber = phoneNumber,
      onDismiss = { showErrorReportDialog = false },
    )
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("${testTagPrefix}_locked_guest_card"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 560.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 20.dp)
          .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Elevated3DBevelCard(
        accentColor = ChadormaluAmber,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = ChadormaluAmber.copy(alpha = 0.18f),
            border = BorderStroke(1.5.dp, ChadormaluAmber.copy(alpha = 0.7f)),
            modifier = Modifier.size(64.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "بخش $sectionTitle قفل است",
                tint = ChadormaluAmber,
                modifier = Modifier.size(32.dp),
              )
            }
          }
          Text(
            text = "بخش $sectionTitle برای مهمان قفل است",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "برای باز شدن دسترسی $sectionTitle، با کد ملی و شماره همراه پرسنلی وارد شوید.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }

        OutlinedTextField(
          value = nationalCode,
          onValueChange = { input ->
            nationalCode = LoginValidationUtil.normalizeDigits(input).take(10)
            natError = null
            notPersonnelError = null
          },
          label = { Text("کد ملی پرسنل (۱۰ رقمی)") },
          leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = IndustrialCyan) },
          isError = natError != null,
          supportingText = natError?.let { err -> { Text(err) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
          modifier =
            Modifier
              .fillMaxWidth()
              .testTag("${testTagPrefix}_unlock_national_code_input"),
        )

        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { input ->
            phoneNumber = LoginValidationUtil.normalizeDigits(input).take(11)
            phoneError = null
            notPersonnelError = null
          },
          label = { Text("شماره همراه پرسنل (۱۱ رقمی)") },
          leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = IndustrialCyan) },
          isError = phoneError != null,
          supportingText = phoneError?.let { err -> { Text(err) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
          modifier =
            Modifier
              .fillMaxWidth()
              .testTag("${testTagPrefix}_unlock_phone_input"),
        )

        notPersonnelError?.let { msg ->
          NotPersonnelErrorBanner(
            message = msg,
            onReportClick = { showErrorReportDialog = true },
            testTagPrefix = testTagPrefix,
          )
        }

        Button(
          onClick = {
            val res = LoginValidationUtil.validatePersonnelCredentials(nationalCode, phoneNumber)
            natError = res.nationalCodeError
            phoneError = res.phoneNumberError
            notPersonnelError = res.notPersonnelMessage
            if (res.isValid) {
              scope.launch {
                com.example.util.AutofillHelper.saveCredentialsToGooglePasswordManager(
                  context = context,
                  phoneNumber = res.normalizedPhoneNumber,
                  nationalCode = res.normalizedNationalCode,
                )
              }
              onUnlockAsPersonnel(res.normalizedNationalCode, res.normalizedPhoneNumber)
            }
          },
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco, contentColor = Color(0xFF062018)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("${testTagPrefix}_unlock_personnel_btn"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("ورود پرسنل و باز کردن دسترسی", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
          onClick = onGoToHome,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("${testTagPrefix}_locked_back_home_btn"),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("بازگشت به صفحه اصلی (خانه)")
        }
      }
    }
  }
}
