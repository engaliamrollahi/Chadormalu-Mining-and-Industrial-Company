package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.ai.SmartGreetingHelper
import com.example.data.AppLanguage
import com.example.data.FirebaseSyncRepository
import com.example.data.LevelEconomyHelper
import com.example.data.UserGender
import com.example.data.UserPreferencesState
import com.example.model.AppSectionRoute
import com.example.model.AvatarPortraitBadge
import com.example.model.ChadormaluRepository
import com.example.model.UnitDetailContent
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  onNavigateToUnit: (AppSectionRoute) -> Unit,
  onOpenAchievementsHall: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val activity = context as? Activity
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH
  val scrollState = rememberScrollState()

  var showEditDialog by remember { mutableStateOf(false) }
  var showAvatarDialog by remember { mutableStateOf(false) }
  var showOtpDialog by remember { mutableStateOf(false) }
  var googleProfile by remember { mutableStateOf(FirebaseSyncRepository.extractProfileFromCurrentUser()) }
  var authBusy by remember { mutableStateOf(false) }

  var aiCoachLoading by rememberSaveable { mutableStateOf(false) }
  var aiCoachText by rememberSaveable { mutableStateOf("") }

  // Safe silent auto sign-in for authorized Google users only
  LaunchedEffect(Unit) {
    if (activity != null && googleProfile == null) {
      FirebaseSyncRepository.attemptAutoSignIn(activity).onSuccess { found ->
        if (found != null) googleProfile = found
      }
    }
  }

  val bookmarkedUnits = prefs.bookmarkedUnits.mapNotNull { ChadormaluRepository.findUnitById(it) }
  val totalUnits = ChadormaluRepository.allUnits.size
  val visitedCount = prefs.visitedUnits.size.coerceAtMost(totalUnits)

  Box(modifier = modifier.fillMaxSize().testTag("profile_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Compact Profile Card with Pencil Edit & 3-part Avatar Picker
      Elevated3DBevelCard(accentColor = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("profile_header_card")) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.clip(CircleShape).clickable { showAvatarDialog = true }) {
            AvatarPortraitBadge(prefs = prefs, size = 72.dp)
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = prefs.userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(text = prefs.userDepartment, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Text(
              text =
                buildString {
                  append(prefs.userRole)
                  if (prefs.userGender != UserGender.UNSPECIFIED) append(" • ${prefs.userGender.titleFa}")
                  if (prefs.computedAge > 0) append(" • ${prefs.computedAge} سال")
                },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_button")) {
            Icon(Icons.Rounded.Edit, contentDescription = "ویرایش پروفایل", tint = MaterialTheme.colorScheme.primary)
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { showAvatarDialog = true },
            modifier = Modifier.weight(1f).testTag("open_avatar_picker_button"),
          ) {
            Icon(Icons.Rounded.Face, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (isEn) "93 Heroes & Gallery" else "آواتار (۹۳ قهرمان + گالری)", style = MaterialTheme.typography.labelSmall)
          }

          OutlinedButton(
            onClick = {
              SmartGreetingHelper.speakGreeting(context, prefs.copy(voiceGreetingEnabled = true))
              appViewModel.unlockAchievement("ach_009", 15)
            },
            modifier = Modifier.weight(1f).testTag("replay_voice_greeting_button"),
          ) {
            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (isEn) "Voice Greeting" else "بازپخش خوش‌آمد صوتی", style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      // Coins, Level XP, Hearts & Coffee/Energy Bar
      val currentLevel = LevelEconomyHelper.levelForXp(prefs.totalXp)
      val xpInLevel = LevelEconomyHelper.xpProgressInLevel(prefs.totalXp)
      val xpRatio = (xpInLevel.toFloat() / LevelEconomyHelper.XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)

      Elevated3DBevelCard(accentColor = Color(0xFFF97316), contentPadding = PaddingValues(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = ChadormaluAmber)
            Text(text = "${prefs.coins} سکه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ChadormaluAmber)
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(17.dp))
              Text(text = "${prefs.hearts}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFFFB7185))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.LocalCafe, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(17.dp))
              Text(text = "${prefs.coffeeEnergy}/10", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
            }
            if (prefs.energyDrinkExtra > 0) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(17.dp))
                Text(text = "+${prefs.energyDrinkExtra}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFFF97316))
              }
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
            Text(text = "سطح $currentLevel (Lv.$currentLevel)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          }
          Text(text = "$xpInLevel / ${LevelEconomyHelper.XP_PER_LEVEL} XP", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFDE68A))
        }
        LinearProgressIndicator(
          progress = { xpRatio },
          color = Color(0xFFFBBF24),
          trackColor = Color.Black.copy(alpha = 0.25f),
          modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
        )

        // 10-slot Coffee + 15-slot Orange Energy Drink bar
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
          repeat(10) { idx ->
            val hasDrinkOverlay = idx < prefs.energyDrinkExtra
            val filledCoffee = idx < prefs.coffeeEnergy
            val slotColor =
              when {
                hasDrinkOverlay -> Color(0xFFF97316)
                filledCoffee -> Color(0xFF38BDF8)
                else -> MaterialTheme.colorScheme.surfaceVariant
              }
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .height(9.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(slotColor),
            )
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "شارژ افزایشی قهوه + پرشدن خودکار به ۱۰ در زمان لول‌آپ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
          OutlinedButton(
            onClick = {
              appViewModel.buyCoffeeBar { ok ->
                Toast.makeText(
                  context,
                  if (ok) "+۱ قهوه با ۱۰ سکه اضافه شد" else "قهوه پر است یا سکه کمتر از ۱۰ است",
                  Toast.LENGTH_SHORT,
                ).show()
              }
            },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text("+۱ قهوه (۱۰ 🪙)", style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      // Multi-layer Auth & Cloud Sync (Google CredentialManager + Play Games Status + Custom Account OTP)
      SectionCrownHeader(
        title = if (isEn) "Account & Cloud Sync" else "حساب کاربری، ورود گوگل و همگام‌سازی",
        icon = Icons.Rounded.VerifiedUser,
        accentColor = MapnaCyan,
      )
      Elevated3DBevelCard(accentColor = MapnaCyan, contentPadding = PaddingValues(14.dp)) {
        key(googleProfile?.uid ?: "signed_out") {
          val gp = googleProfile
          if (gp != null) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              if (gp.photoUrl.isNotBlank()) {
                Image(
                  painter = rememberAsyncImagePainter(gp.photoUrl),
                  contentDescription = gp.displayName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(44.dp).clip(CircleShape),
                )
              } else {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(44.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(gp.displayName.ifBlank { "حساب گوگل متصل" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(gp.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              IconButton(
                onClick = {
                  scope.launch {
                    FirebaseSyncRepository.signOut(context)
                    googleProfile = null
                    Toast.makeText(context, "خروج از حساب گوگل انجام شد", Toast.LENGTH_SHORT).show()
                  }
                },
              ) {
                Icon(Icons.Rounded.Logout, contentDescription = "خروج از گوگل", tint = MaterialTheme.colorScheme.error)
              }
            }
            Button(
              onClick = {
                scope.launch {
                  authBusy = true
                  val res = FirebaseSyncRepository.syncUserProfileToCloud(context, prefs)
                  authBusy = false
                  Toast.makeText(
                    context,
                    if (res.isSuccess) "اطلاعات با فضای ابری همگام‌سازی شد" else res.exceptionOrNull()?.localizedMessage ?: "خطای همگام‌سازی",
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
              enabled = !authBusy,
              modifier = Modifier.fillMaxWidth().testTag("cloud_sync_now_button"),
            ) {
              Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (isEn) "Sync Progress & Achievements to Cloud" else "همگام‌سازی پروفایل و دستاوردها با ابر")
            }
          } else {
            Button(
              onClick = {
                if (activity != null && !authBusy) {
                  authBusy = true
                  scope.launch {
                    val res = FirebaseSyncRepository.signInWithGoogle(activity)
                    authBusy = false
                    res.onSuccess { p ->
                      googleProfile = p
                      appViewModel.unlockAchievement("ach_004", 40)
                      val faName = SmartGreetingHelper.toNaturalPersianName(p.displayName)
                      if (prefs.userName == "کاربر مهمان" && p.displayName.isNotBlank()) {
                        appViewModel.updateProfile(faName, prefs.userDepartment, prefs.userRole, prefs.avatarIndex, prefs.userGender, prefs.jalaliBirthDate, prefs.computedAge)
                      }
                      if (prefs.voiceGreetingEnabled) {
                        SmartGreetingHelper.speakGreeting(context, prefs.copy(userName = faName))
                      }
                    }.onFailure { e ->
                      Toast.makeText(context, e.localizedMessage ?: "ورود گوگل انجام نشد", Toast.LENGTH_SHORT).show()
                    }
                  }
                }
              },
              enabled = !authBusy,
              modifier = Modifier.fillMaxWidth().testTag("google_sign_in_button"),
            ) {
              if (authBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
              else {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isEn) "Sign in with Google (Credential Manager)" else "ورود هوشمند با حساب گوگل")
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { showOtpDialog = true },
            modifier = Modifier.weight(1f).testTag("custom_otp_auth_button"),
          ) {
            Text(
              text = if (prefs.isLocalAccountVerified) "حساب: ${prefs.localAccountUsername} ✓" else "ثبت‌نام / OTP دو مرحله‌ای",
              style = MaterialTheme.typography.labelSmall,
            )
          }
          OutlinedButton(
            onClick = {
              appViewModel.setPlayGamesLinked(!prefs.playGamesLinked)
              Toast.makeText(
                context,
                if (!prefs.playGamesLinked) "وضعیت Play Games متصل شد" else "اتصال Play Games لغو شد",
                Toast.LENGTH_SHORT,
              ).show()
            },
            modifier = Modifier.weight(1f).testTag("play_games_link_button"),
          ) {
            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = if (prefs.playGamesLinked) "Play Games ✓" else "اتصال Play Games",
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }

      // Pro Report Card + AI Coach + 100 Achievements Entry
      SectionCrownHeader(
        title = if (isEn) "Pro Report Card & AI Coach" else "کارنامه حرفه‌ای، مربی AI و تالار ۱۰۰ دستاورد",
        icon = Icons.Rounded.EmojiEvents,
        accentColor = ChadormaluAmber,
        badgeText = "${prefs.unlockedAchievements.size}/100",
      )

      val examAccuracy =
        if (prefs.examsAnswered > 0) ((prefs.examsCorrect.toFloat() / prefs.examsAnswered.toFloat()) * 100f).toInt()
        else 0

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ProfileStatCard(Icons.Rounded.Explore, MapnaCyan, "$visitedCount / $totalUnits", "واحدهای بررسی‌شده", Modifier.weight(1f))
        ProfileStatCard(Icons.Rounded.Bookmark, ChadormaluAmber, "${bookmarkedUnits.size}", "واحدهای نشان‌شده", Modifier.weight(1f))
        ProfileStatCard(Icons.Rounded.AutoAwesome, EmeraldEco, "${prefs.aiQueriesCount}", "پرسش‌های AI", Modifier.weight(1f))
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ProfileStatCard(Icons.Rounded.Quiz, Color(0xFF38BDF8), "${prefs.examsAnswered}", "سوالات آزمون پاسخ‌داده", Modifier.weight(1f))
        ProfileStatCard(Icons.Rounded.Star, Color(0xFFFBBF24), "$examAccuracy٪ (${prefs.examsCorrect})", "دقت پاسخ‌های آزمون", Modifier.weight(1f))
      }

      Elevated3DBevelCard(accentColor = EmeraldEco, contentPadding = PaddingValues(14.dp)) {
        val ratio = if (totalUnits > 0) visitedCount.toFloat() / totalUnits else 0f
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("پیشرفت کلی آشنایی با مجتمع‌های چادرملو", style = MaterialTheme.typography.titleSmall)
          Text("${(ratio * 100).toInt()}٪", style = MaterialTheme.typography.labelLarge, color = EmeraldEco, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { ratio }, color = EmeraldEco, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              aiCoachLoading = true
              scope.launch {
                val prompt = "یک تحلیل کارنامه مربیگری برای کاربر ${prefs.userName} بنویس: سطح=$currentLevel، XP کل=${prefs.totalXp}، واحدهای بازدیدشده=$visitedCount از $totalUnits، سوالات آزمون=${prefs.examsAnswered} (دقت $examAccuracy٪)، سکه=${prefs.coins}، پرسش AI=${prefs.aiQueriesCount}، دستاوردها=${prefs.unlockedAchievements.size}/100. دو پیشنهاد گام بعدی بده."
                val res = DualAiRepository.generateOneShot(prompt, prefs)
                aiCoachText = res.getOrElse { it.localizedMessage ?: "تحلیل در دسترس نیست" }
                aiCoachLoading = false
              }
            },
            enabled = !aiCoachLoading,
            modifier = Modifier.weight(1f).testTag("ai_coach_analyze_button"),
          ) {
            if (aiCoachLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            else {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(Modifier.width(5.dp))
              Text("تحلیل مربی AI", style = MaterialTheme.typography.labelMedium)
            }
          }
          OutlinedButton(onClick = onOpenAchievementsHall, modifier = Modifier.weight(1f).testTag("open_achievements_hall_button")) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(5.dp))
            Text("تالار ۱۰۰ دستاورد", style = MaterialTheme.typography.labelMedium)
          }
        }

        if (aiCoachText.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("پیشنهاد مربی هوشمند:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = EmeraldEco)
                IconButton(onClick = { CloudTtsEngine.speak(context, aiCoachText, prefs) }, modifier = Modifier.size(28.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "خواندن صوتی تحلیل", tint = MapnaCyan, modifier = Modifier.size(18.dp))
                }
              }
              Text(aiCoachText, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      // Bookmarked Units
      SectionCrownHeader(title = "واحدهای نشان‌شده", icon = Icons.Rounded.Bookmark, accentColor = ChadormaluAmber)
      if (bookmarkedUnits.isEmpty()) {
        Elevated3DBevelCard(accentColor = MaterialTheme.colorScheme.outline) {
          Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
            Text("هنوز واحدی نشان‌گذاری نشده است", style = MaterialTheme.typography.titleSmall)
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          bookmarkedUnits.forEach { unit ->
            BookmarkedUnitItem(unit = unit, onClick = { onNavigateToUnit(unit.route) })
          }
        }
      }
    }
  }

  if (showEditDialog) {
    EditProfileJalaliDialog(
      prefs = prefs,
      onDismiss = { showEditDialog = false },
      onSave = { n, d, r, g, jb, age ->
        appViewModel.updateProfile(n, d, r, prefs.avatarIndex, g, jb, age)
        if (jb.isNotBlank()) appViewModel.unlockAchievement("ach_006", 20)
        showEditDialog = false
      },
    )
  }

  if (showAvatarDialog) {
    ThreePartAvatarPickerDialog(
      prefs = prefs,
      onSelectPreset = { cat, id -> appViewModel.updateAvatar(cat, id) },
      onPickGalleryPhoto = { uri ->
        appViewModel.importGalleryAvatar(uri) { ok ->
          Toast.makeText(context, if (ok) "تصویر اختصاصی اعمال شد" else "خطا در بارگذاری تصویر", Toast.LENGTH_SHORT).show()
        }
      },
      onDismiss = { showAvatarDialog = false },
    )
  }

  if (showOtpDialog) {
    CustomAccountOtpDialog(
      initialUsername = prefs.localAccountUsername,
      initialContact = prefs.localAccountContact,
      onVerifiedSuccess = { u, contact ->
        appViewModel.saveLocalAccount(u, contact, true)
        Toast.makeText(context, "حساب کاربری $u با کد تأیید ۶ رقمی ثبت شد", Toast.LENGTH_SHORT).show()
      },
      onDismiss = { showOtpDialog = false },
    )
  }
}

@Composable
private fun ProfileStatCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconColor: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, iconColor.copy(alpha = 0.35f)),
    tonalElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
      Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun BookmarkedUnitItem(
  unit: UnitDetailContent,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = unit.imageRes),
        contentDescription = unit.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(text = unit.title, style = MaterialTheme.typography.titleSmall)
        Text(text = unit.badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
  }
}
