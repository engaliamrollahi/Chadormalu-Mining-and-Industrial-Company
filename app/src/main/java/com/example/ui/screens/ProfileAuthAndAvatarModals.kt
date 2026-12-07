package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AvatarCategory
import com.example.data.UserGender
import com.example.data.UserPreferencesState
import com.example.model.AvatarAndAchievementCatalog
import com.example.model.HeroGenre
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.util.JalaliCalendarHelper
import kotlin.random.Random

private val departmentPresets =
  listOf(
    "بخش فنی و مهندسی",
    "مجتمع صنعتی اردکان",
    "مجتمع معدنی چادرملو",
    "واحد نیروگاهی",
    "کارخانه فولادسازی",
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileJalaliDialog(
  prefs: UserPreferencesState,
  onDismiss: () -> Unit,
  onSave: (name: String, department: String, role: String, gender: UserGender, jalaliBirth: String, age: Int) -> Unit,
) {
  var name by rememberSaveable { mutableStateOf(prefs.userName) }
  var department by rememberSaveable { mutableStateOf(prefs.userDepartment) }
  var role by rememberSaveable { mutableStateOf(prefs.userRole) }
  var gender by rememberSaveable { mutableStateOf(prefs.userGender) }

  val parsedExisting = remember(prefs.jalaliBirthDate) { JalaliCalendarHelper.parseJalali(prefs.jalaliBirthDate) }
  var birthEnabled by rememberSaveable { mutableStateOf(parsedExisting != null) }
  var jYear by rememberSaveable { mutableIntStateOf(parsedExisting?.year ?: 1375) }
  var jMonth by rememberSaveable { mutableIntStateOf(parsedExisting?.month ?: 1) }
  var jDay by rememberSaveable { mutableIntStateOf(parsedExisting?.day ?: 1) }

  val maxDay = JalaliCalendarHelper.maxDaysInJalaliMonth(jYear, jMonth)
  if (jDay > maxDay) jDay = maxDay
  val calculatedAge =
    if (birthEnabled) JalaliCalendarHelper.computeAgeFromJalali(jYear, jMonth, jDay) else 0

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("ویرایش پروفایل و تقویم جلالی") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("نام و نام خانوادگی") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
        )
        OutlinedTextField(
          value = department,
          onValueChange = { department = it },
          label = { Text("بخش / واحد سازمانی") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          departmentPresets.forEach { preset ->
            FilterChip(
              selected = department == preset,
              onClick = { department = preset },
              label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        OutlinedTextField(
          value = role,
          onValueChange = { role = it },
          label = { Text("سمت یا عنوان") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Text("جنسیت", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          UserGender.entries.forEach { g ->
            FilterChip(
              selected = gender == g,
              onClick = { gender = g },
              label = { Text(g.titleFa, style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.weight(1f),
            )
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("تاریخ تولد شمسی (جلالی)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
          TextButton(onClick = { birthEnabled = !birthEnabled }) {
            Text(if (birthEnabled) "حذف تاریخ تولد" else "تنظیم تاریخ تولد")
          }
        }

        if (birthEnabled) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "تولد: $jYear/${"%02d".format(jMonth)}/${"%02d".format(jDay)} (${JalaliCalendarHelper.monthNamesFa[jMonth - 1]}) • سن محاسبه‌شده: $calculatedAge سال",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text("سال (${jYear})", style = MaterialTheme.typography.labelSmall)
              Slider(value = jYear.toFloat(), onValueChange = { jYear = it.toInt() }, valueRange = 1325f..1396f)
              Text("ماه (${JalaliCalendarHelper.monthNamesFa[jMonth - 1]})", style = MaterialTheme.typography.labelSmall)
              Slider(value = jMonth.toFloat(), onValueChange = { jMonth = it.toInt() }, valueRange = 1f..12f)
              Text("روز ($jDay)", style = MaterialTheme.typography.labelSmall)
              Slider(value = jDay.toFloat(), onValueChange = { jDay = it.toInt() }, valueRange = 1f..maxDay.toFloat())
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = EmeraldEco.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.35f)),
        ) {
          Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(18.dp))
            Text(
              text = "سن و جنسیت صرفاً جهت تنظیم لحن صمیمی در حالت «فارسی خودمونی» استفاده می‌شوند و در صورت عدم انتخاب، لحن خنثی باقی می‌ماند.",
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val dateStr = if (birthEnabled) "%04d/%02d/%02d".format(jYear, jMonth, jDay) else ""
          onSave(name, department, role, gender, dateStr, calculatedAge)
        },
        modifier = Modifier.testTag("save_profile_button"),
      ) {
        Text("ذخیره")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
  )
}

@Composable
fun ThreePartAvatarPickerDialog(
  prefs: UserPreferencesState,
  onSelectPreset: (AvatarCategory, String) -> Unit,
  onPickGalleryPhoto: (Uri) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedTab by rememberSaveable { mutableStateOf(AvatarCategory.HERO_3D) }
  var selectedGenre by rememberSaveable { mutableStateOf(HeroGenre.ACTION) }
  var heroSearch by rememberSaveable { mutableStateOf("") }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickGalleryPhoto(uri)
        onDismiss()
      }
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("انتخاب آواتار سه‌بخشی (۹۳ قهرمان + مدرن + گالری)") },
    text = {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 470.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AvatarCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedTab == cat,
              onClick = { selectedTab = cat },
              label = { Text(cat.titleFa, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.weight(1f),
            )
          }
        }

        when (selectedTab) {
          AvatarCategory.HERO_3D -> {
            OutlinedTextField(
              value = heroSearch,
              onValueChange = { heroSearch = it },
              placeholder = { Text("جستجو در ۹۳ قهرمان بازی‌ها...") },
              leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              HeroGenre.entries.forEach { g ->
                FilterChip(
                  selected = selectedGenre == g,
                  onClick = { selectedGenre = g },
                  label = { Text("${g.titleFa} (۳۱)", style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
            val filteredHeroes =
              remember(selectedGenre, heroSearch) {
                val q = heroSearch.trim().lowercase()
                AvatarAndAchievementCatalog.gameHeroes93.filter { h ->
                  (q.isNotEmpty() || h.genre == selectedGenre) &&
                    (q.isEmpty() || h.nameFa.contains(q) || h.nameEn.lowercase().contains(q) || h.franchise.lowercase().contains(q))
                }
              }
            LazyVerticalGrid(
              columns = GridCells.Fixed(3),
              modifier = Modifier.fillMaxWidth().height(250.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              contentPadding = PaddingValues(vertical = 4.dp),
            ) {
              items(filteredHeroes, key = { it.id }) { hero ->
                val isSelected = prefs.avatarCategory == AvatarCategory.HERO_3D && prefs.avatarId == hero.id
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (isSelected) Color(hero.primaryHex).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Color(hero.secondaryHex) else Color.Transparent),
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(14.dp))
                      .clickable {
                        onSelectPreset(AvatarCategory.HERO_3D, hero.id)
                        onDismiss()
                      },
                ) {
                  Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                      modifier =
                        Modifier
                          .size(44.dp)
                          .clip(CircleShape)
                          .background(Brush.linearGradient(listOf(Color(hero.primaryHex), Color(hero.secondaryHex))))
                          .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(hero.monogram, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(hero.nameFa, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    Text(hero.franchise, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                }
              }
            }
          }

          AvatarCategory.MODERN_3D -> {
            LazyVerticalGrid(
              columns = GridCells.Fixed(3),
              modifier = Modifier.fillMaxWidth().height(290.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(AvatarAndAchievementCatalog.modern3DAvatars, key = { it.id }) { m ->
                val isSelected = prefs.avatarCategory == AvatarCategory.MODERN_3D && prefs.avatarId == m.id
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (isSelected) Color(m.primaryHex).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Color(m.secondaryHex) else Color.Transparent),
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(14.dp))
                      .clickable {
                        onSelectPreset(AvatarCategory.MODERN_3D, m.id)
                        onDismiss()
                      },
                ) {
                  Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                      modifier =
                        Modifier
                          .size(46.dp)
                          .clip(CircleShape)
                          .background(Brush.linearGradient(listOf(Color(m.primaryHex), Color(m.secondaryHex)))),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(if (m.isFemale) Icons.Rounded.Face3 else Icons.Rounded.Face, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Text(m.labelFa, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                  }
                }
              }
            }
          }

          AvatarCategory.CUSTOM_PHOTO -> {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = MapnaCyan, modifier = Modifier.size(48.dp))
              Text(
                text = "انتخاب مستقیم تصویر از گالری گوشی با Photo Picker امن اندروید (بدون نیاز به دسترسی حافظه).",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
              )
              Button(
                onClick = {
                  photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
              ) {
                Text("انتخاب تصویر از گالری")
              }
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
  )
}

@Composable
fun CustomAccountOtpDialog(
  initialUsername: String,
  initialContact: String,
  onVerifiedSuccess: (username: String, normalizedContact: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var username by rememberSaveable { mutableStateOf(initialUsername) }
  var password by rememberSaveable { mutableStateOf("") }
  var emailInput by rememberSaveable { mutableStateOf(if ("@" in initialContact) initialContact else "") }
  var phoneInput by rememberSaveable { mutableStateOf(if ("@" !in initialContact) initialContact else "") }
  var deliveryChannel by rememberSaveable { mutableStateOf("SMS") }
  var otpStepActive by rememberSaveable { mutableStateOf(false) }
  var generatedOtp by rememberSaveable { mutableStateOf("") }
  var userOtpInput by rememberSaveable { mutableStateOf("") }

  fun normalizeIranPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
      digits.startsWith("98") && digits.length == 12 -> "+$digits"
      digits.startsWith("09") && digits.length == 11 -> "+98${digits.drop(1)}"
      digits.startsWith("9") && digits.length == 10 -> "+98$digits"
      else -> raw.trim()
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (otpStepActive) "تأیید دو مرحله‌ای (کد ۶ رقمی)" else "ورود / ثبت‌نام حساب کاربری اختصاصی") },
    text = {
      Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!otpStepActive) {
          OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("نام کاربری") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("گذرواژه (حداقل ۶ کاراکتر)") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = emailInput,
            onValueChange = { emailInput = it },
            label = { Text("ایمیل (اختیاری در صورت ورود موبایل)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it },
            label = { Text("شماره موبایل (مثلاً 0912...)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Text("روش دریافت کد تأیید ۶ رقمی:", style = MaterialTheme.typography.labelLarge)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = deliveryChannel == "SMS",
              onClick = { deliveryChannel = "SMS" },
              label = { Text("پیامک (+98)") },
              modifier = Modifier.weight(1f),
            )
            FilterChip(
              selected = deliveryChannel == "EMAIL",
              onClick = { deliveryChannel = "EMAIL" },
              label = { Text("ایمیل") },
              modifier = Modifier.weight(1f),
            )
          }
        } else {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "کد تأیید ۶ رقمی ($deliveryChannel) تولید شده برای آزمایش فوری: $generatedOtp",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(12.dp),
            )
          }
          OutlinedTextField(
            value = userOtpInput,
            onValueChange = { if (it.length <= 6) userOtpInput = it.filter { ch -> ch.isDigit() } },
            label = { Text("کد ۶ رقمی تأیید") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (!otpStepActive) {
            val cleanUser = username.trim()
            val normPhone = normalizeIranPhone(phoneInput)
            val cleanEmail = emailInput.trim()
            if (cleanUser.length < 3) {
              Toast.makeText(context, "نام کاربری باید حداقل ۳ کاراکتر باشد", Toast.LENGTH_SHORT).show()
              return@Button
            }
            if (password.length < 6) {
              Toast.makeText(context, "گذرواژه باید حداقل ۶ کاراکتر باشد", Toast.LENGTH_SHORT).show()
              return@Button
            }
            if (cleanEmail.isBlank() && normPhone.isBlank()) {
              Toast.makeText(context, "حداقل یکی از فیلدهای ایمیل یا موبایل را وارد کنید", Toast.LENGTH_SHORT).show()
              return@Button
            }
            generatedOtp = Random.nextInt(100_000, 999_999).toString()
            userOtpInput = ""
            otpStepActive = true
          } else {
            if (userOtpInput == generatedOtp) {
              val contact =
                if (deliveryChannel == "EMAIL" && emailInput.isNotBlank()) emailInput.trim()
                else normalizeIranPhone(phoneInput).ifBlank { emailInput.trim() }
              onVerifiedSuccess(username.trim(), contact)
              onDismiss()
            } else {
              Toast.makeText(context, "کد ۶ رقمی نادرست است", Toast.LENGTH_SHORT).show()
            }
          }
        },
      ) {
        Text(if (otpStepActive) "تأیید و ورود" else "ارسال کد ۶ رقمی")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
  )
}
