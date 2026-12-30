package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.NotPersonnelErrorBanner
import com.example.ui.components.PersonnelErrorReportDialog
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.util.LoginValidationUtil

private enum class LoginAccessType {
  PERSONNEL,
  GUEST,
}

@Composable
fun LoginScreen(
  initialNationalCode: String = "",
  initialPhoneNumber: String = "",
  onPersonnelLogin: (nationalCode: String, phoneNumber: String) -> Unit,
  onGuestLogin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var selectedMode by rememberSaveable { mutableStateOf(LoginAccessType.PERSONNEL) }
  var nationalCode by rememberSaveable { mutableStateOf(initialNationalCode) }
  var phoneNumber by rememberSaveable { mutableStateOf(initialPhoneNumber) }
  var nationalCodeError by rememberSaveable { mutableStateOf<String?>(null) }
  var phoneNumberError by rememberSaveable { mutableStateOf<String?>(null) }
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
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFF0A192F),
              Color(0xFF0F2744),
              Color(0xFF081426),
            ),
          ),
        )
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("mandatory_login_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 540.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Chadormalu Official Emblem & Header
      Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(2.5.dp, ChadormaluAmber),
        shadowElevation = 8.dp,
        modifier = Modifier.size(92.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
          contentDescription = "نشان رسمی شرکت معدنی و صنعتی چادرملو",
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().padding(8.dp).clip(CircleShape),
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "ورود به سوپر اپلیکیشن چادرملو",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "نسخه ${BuildConfig.VERSION_NAME}",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF93C5FD),
          textAlign = TextAlign.Center,
        )
      }

      // Two-Mode Selector (Personnel vs Guest)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LoginModeCardButton(
          title = "پرسنل",
          icon = Icons.Rounded.VerifiedUser,
          selected = selectedMode == LoginAccessType.PERSONNEL,
          accentColor = EmeraldEco,
          onClick = { selectedMode = LoginAccessType.PERSONNEL },
          modifier = Modifier.weight(1f),
          testTag = "login_mode_personnel_btn",
        )
        LoginModeCardButton(
          title = "مهمان",
          icon = Icons.Rounded.PersonOutline,
          selected = selectedMode == LoginAccessType.GUEST,
          accentColor = ChadormaluAmber,
          onClick = { selectedMode = LoginAccessType.GUEST },
          modifier = Modifier.weight(1f),
          testTag = "login_mode_guest_btn",
        )
      }

      Elevated3DBevelCard(
        accentColor = if (selectedMode == LoginAccessType.PERSONNEL) EmeraldEco else ChadormaluAmber,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        AnimatedContent(
          targetState = selectedMode,
          transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
          label = "login_mode_content",
        ) { mode ->
          if (mode == LoginAccessType.PERSONNEL) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(22.dp))
                Text(
                  text = "ورود پرسنل",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }

              OutlinedTextField(
                value = nationalCode,
                onValueChange = { input ->
                  val filtered = LoginValidationUtil.normalizeDigits(input).take(10)
                  nationalCode = filtered
                  nationalCodeError = null
                  notPersonnelError = null
                },
                label = { Text("کد ملی (۱۰ رقمی)") },
                placeholder = { Text("۱۰ رقمی") },
                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = IndustrialCyan) },
                isError = nationalCodeError != null,
                supportingText = nationalCodeError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = EmeraldEco,
                    unfocusedBorderColor = Color(0xFF335B85),
                    focusedLabelColor = EmeraldEco,
                    unfocusedLabelColor = Color(0xFF93C5FD),
                  ),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .testTag("login_national_code_input"),
              )

              OutlinedTextField(
                value = phoneNumber,
                onValueChange = { input ->
                  val filtered = LoginValidationUtil.normalizeDigits(input).take(11)
                  phoneNumber = filtered
                  phoneNumberError = null
                  notPersonnelError = null
                },
                label = { Text("شماره همراه (۱۱ رقمی)") },
                placeholder = { Text("۱۱ رقمی با ۰۹") },
                leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = IndustrialCyan) },
                isError = phoneNumberError != null,
                supportingText = phoneNumberError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = EmeraldEco,
                    unfocusedBorderColor = Color(0xFF335B85),
                    focusedLabelColor = EmeraldEco,
                    unfocusedLabelColor = Color(0xFF93C5FD),
                  ),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .testTag("login_phone_input"),
              )

              notPersonnelError?.let { msg ->
                NotPersonnelErrorBanner(
                  message = msg,
                  onReportClick = { showErrorReportDialog = true },
                  testTagPrefix = "login",
                )
              }

              Button(
                onClick = {
                  val res = LoginValidationUtil.validatePersonnelCredentials(nationalCode, phoneNumber)
                  nationalCodeError = res.nationalCodeError
                  phoneNumberError = res.phoneNumberError
                  notPersonnelError = res.notPersonnelMessage
                  if (res.isValid) {
                    scope.launch {
                      com.example.util.AutofillHelper.saveCredentialsToGooglePasswordManager(
                        context = context,
                        phoneNumber = res.normalizedPhoneNumber,
                        nationalCode = res.normalizedNationalCode,
                      )
                    }
                    onPersonnelLogin(res.normalizedNationalCode, res.normalizedPhoneNumber)
                  }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco, contentColor = Color(0xFF062018)),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("login_personnel_submit_btn"),
              ) {
                Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("ورود", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.PersonOutline, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(22.dp))
                Text(
                  text = "ورود مهمان",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }

              Button(
                onClick = onGuestLogin,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ChadormaluAmber, contentColor = Color(0xFF1F1302)),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("login_guest_submit_btn"),
              ) {
                Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("ورود به عنوان مهمان", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }

              OutlinedButton(
                onClick = { selectedMode = LoginAccessType.PERSONNEL },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Text("ورود پرسنل با کد ملی و شماره همراه", color = Color(0xFF6EE7B7), style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}

@Composable
private fun LoginModeCardButton(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = if (selected) accentColor.copy(alpha = 0.22f) else Color(0xFF12253E),
    border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) accentColor else Color(0xFF28466B)),
    shadowElevation = if (selected) 5.dp else 1.dp,
    modifier = modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = if (selected) accentColor else Color(0xFF94A3B8),
        modifier = Modifier.size(22.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
