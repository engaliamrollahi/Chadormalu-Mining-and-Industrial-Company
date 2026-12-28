package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.ai.SmartGreetingHelper
import com.example.data.AppLanguage
import com.example.data.FirebaseSyncRepository
import com.example.data.UserGender
import com.example.data.UserPreferencesState
import com.example.model.AppSectionRoute
import com.example.model.ChadormaluRepository
import com.example.model.UnitDetailContent
import com.example.ui.components.GuestLockedSectionGate
import com.example.ui.components.MiniSquareMenuTile
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.adaptiveColor
import com.example.util.LoginValidationUtil
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  onNavigateToUnit: (AppSectionRoute) -> Unit,
  onOpenAchievementsHall: () -> Unit,
  onOpenLiveWalkthrough: () -> Unit = {},
  onOpenSystems: () -> Unit = {},
  onOpenLibrary: () -> Unit = {},
  isGuestLocked: Boolean = false,
  initialNationalCode: String = "",
  initialPhoneNumber: String = "",
  onUnlockAsPersonnel: (nationalCode: String, phoneNumber: String) -> Unit = { _, _ -> },
  onGoToHome: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (isGuestLocked) {
    GuestLockedSectionGate(
      sectionTitle = "پروفایل",
      testTagPrefix = "profile",
      initialNationalCode = initialNationalCode,
      initialPhoneNumber = initialPhoneNumber,
      onUnlockAsPersonnel = onUnlockAsPersonnel,
      onGoToHome = onGoToHome,
      modifier = modifier,
    )
    return
  }

  val context = LocalContext.current
  val activity = context as? Activity
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH
  val scrollState = rememberScrollState()

  var showEditDialog by remember { mutableStateOf(false) }
  var showOtpDialog by remember { mutableStateOf(false) }
  var showAccountSection by rememberSaveable { mutableStateOf(false) }
  var showBookmarksSection by rememberSaveable { mutableStateOf(false) }
  var googleProfile by remember { mutableStateOf(FirebaseSyncRepository.extractProfileFromCurrentUser()) }
  var authBusy by remember { mutableStateOf(false) }

  var aiCoachLoading by rememberSaveable { mutableStateOf(false) }
  var aiCoachText by rememberSaveable { mutableStateOf("") }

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
  val examAccuracy =
    if (prefs.examsAnswered > 0) ((prefs.examsCorrect.toFloat() / prefs.examsAnswered.toFloat()) * 100f).toInt()
    else 0
  val progressRatio = if (totalUnits > 0) visitedCount.toFloat() / totalUnits else 0f

  val cardBg = adaptiveColor(Color(0xFF0E1F34), Color.White)
  val cardBorder = adaptiveColor(Color(0xFF23456B), Color(0xFFDCE4EE))
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))

  Box(modifier = modifier.fillMaxSize().testTag("profile_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 840.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Clean Unified Identity Card (Identity + Verified Status + Quick Icon Actions)
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.2.dp, cardBorder),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth().testTag("profile_header_card"),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = prefs.userName,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = titleInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Surface(
                  shape = RoundedCornerShape(50),
                  color = (if (prefs.isGuestMode) ChadormaluAmber else EmeraldEco).copy(alpha = 0.16f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(
                      imageVector = if (prefs.isGuestMode) Icons.Rounded.Lock else Icons.Rounded.VerifiedUser,
                      contentDescription = null,
                      tint = if (prefs.isGuestMode) ChadormaluAmber else EmeraldEco,
                      modifier = Modifier.size(12.dp),
                    )
                    Text(
                      text = if (prefs.isGuestMode) "مهمان" else "پرسنل",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (prefs.isGuestMode) ChadormaluAmber else EmeraldEco,
                    )
                  }
                }
              }
              Text(
                text = "${prefs.userDepartment} • ${prefs.userRole}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (!prefs.isGuestMode) {
                Text(
                  text =
                    buildString {
                      append("کد ملی: ${LoginValidationUtil.maskNationalCode(prefs.personnelNationalCode)}")
                      append("  •  همراه: ${LoginValidationUtil.maskPhoneNumber(prefs.personnelPhoneNumber)}")
                      if (prefs.userGender != UserGender.UNSPECIFIED) append("  •  ${prefs.userGender.titleFa}")
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = mutedInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            IconButton(
              onClick = { showEditDialog = true },
              modifier = Modifier.testTag("edit_profile_button"),
            ) {
              Icon(Icons.Rounded.Edit, contentDescription = "ویرایش مشخصات", tint = MaterialTheme.colorScheme.primary)
            }
          }

          // Clean 2-pill action row (Voice Greeting + Switch Account/Logout)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                SmartGreetingHelper.speakGreeting(context, prefs.copy(voiceGreetingEnabled = true))
                appViewModel.unlockAchievement("ach_009", 15)
              },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, cardBorder),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("replay_voice_greeting_button"),
            ) {
              Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (isEn) "Greeting" else "خوش‌آمد صوتی", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
              onClick = { appViewModel.logoutLoginGate() },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.55f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = adaptiveColor(Color(0xFFFCD34D), Color(0xFFB45309))),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("logout_login_gate_button"),
            ) {
              Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (isEn) "Switch / Exit" else "خروج / تغییر کاربر", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
          }
        }
      }

      // 2. Primary Hub Tools (3 crystal-clear square tiles, no cluttered banner above!)
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MiniSquareMenuTile(
          title = if (isEn) "Portal" else "پورتال",
          subtitle = if (isEn) "Library & CAD" else "کتابخانه و CAD",
          icon = Icons.Rounded.AutoStories,
          accentColor = Color(0xFFF59E0B),
          testTag = "profile_open_portal",
          onClick = onOpenLibrary,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        MiniSquareMenuTile(
          title = if (isEn) "3D Walk" else "پیمایش ۳بعدی",
          subtitle = if (isEn) "Open-World 3D" else "دنیای ۳بعدی",
          icon = Icons.Rounded.ViewInAr,
          accentColor = Color(0xFF10B981),
          testTag = "profile_open_live_walkthrough",
          onClick = onOpenLiveWalkthrough,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        MiniSquareMenuTile(
          title = if (isEn) "Systems" else "سامانه‌ها",
          subtitle = if (isEn) "Auto-fill" else "اتوفیل امن",
          icon = Icons.Rounded.Language,
          accentColor = Color(0xFF0EA5E9),
          testTag = "profile_open_systems",
          onClick = onOpenSystems,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }

      // 3. Clean Compact Performance Summary Card (2x2 balanced grid + thin progress bar + 2 buttons)
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = if (isEn) "Performance Summary" else "خلاصه عملکرد",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = titleInk,
            )
            Text(
              text = "${(progressRatio * 100).toInt()}٪ پیشرفت",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldEco,
              fontWeight = FontWeight.Bold,
            )
          }

          LinearProgressIndicator(
            progress = { progressRatio },
            color = EmeraldEco,
            trackColor = adaptiveColor(Color(0xFF1E3A5F), Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CleanProfileStatTile(Icons.Rounded.Explore, MapnaCyan, "$visitedCount/$totalUnits", "واحدهای بررسی‌شده", Modifier.weight(1f))
            CleanProfileStatTile(Icons.Rounded.Quiz, Color(0xFF38BDF8), "$examAccuracy٪ (${prefs.examsAnswered})", "دقت آزمون", Modifier.weight(1f))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CleanProfileStatTile(Icons.Rounded.AutoAwesome, EmeraldEco, "${prefs.aiQueriesCount}", "پرسش‌های AI", Modifier.weight(1f))
            CleanProfileStatTile(Icons.Rounded.EmojiEvents, ChadormaluAmber, "${prefs.unlockedAchievements.size}/100", "دستاوردها", Modifier.weight(1f))
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                aiCoachLoading = true
                scope.launch {
                  val prompt = "یک تحلیل کوتاه مربیگری برای ${prefs.userName} بنویس: واحدها=$visitedCount/$totalUnits، آزمون=${prefs.examsAnswered} (دقت $examAccuracy٪)، پرسش AI=${prefs.aiQueriesCount}، دستاورد=${prefs.unlockedAchievements.size}/100. دو پیشنهاد گام بعدی بده."
                  val res = DualAiRepository.generateOneShot(prompt, prefs)
                  aiCoachText = res.getOrElse { it.localizedMessage ?: "تحلیل در دسترس نیست" }
                  aiCoachLoading = false
                }
              },
              enabled = !aiCoachLoading,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_coach_analyze_button"),
            ) {
              if (aiCoachLoading) CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = Color.White)
              else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("تحلیل مربی AI", style = MaterialTheme.typography.labelSmall, maxLines = 1)
              }
            }
            OutlinedButton(
              onClick = onOpenAchievementsHall,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.55f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("open_achievements_hall_button"),
            ) {
              Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("تالار دستاوردها", style = MaterialTheme.typography.labelSmall, color = titleInk, maxLines = 1)
            }
          }

          AnimatedVisibility(visible = aiCoachText.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = adaptiveColor(Color(0xFF132944), Color(0xFFF1F5F9)),
              border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(aiCoachText, style = MaterialTheme.typography.bodySmall, color = titleInk, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, aiCoachText, prefs) }, modifier = Modifier.size(32.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = MapnaCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
      }

      // 4. Collapsible Account & Cloud Sync Accordion (closed by default for a calm uncluttered page!)
      ProfileAccordionCard(
        title = if (isEn) "Account & Cloud Sync" else "حساب گوگل و همگام‌سازی ابری",
        subtitle = if (googleProfile != null) "متصل به ${googleProfile?.email}" else "مدیریت ورود گوگل، OTP و Play Games",
        icon = if (googleProfile != null) Icons.Rounded.CloudDone else Icons.Rounded.AccountCircle,
        accent = if (googleProfile != null) EmeraldEco else MapnaCyan,
        expanded = showAccountSection,
        onToggle = { showAccountSection = !showAccountSection },
        testTag = "profile_account_accordion",
      ) {
        key(googleProfile?.uid ?: "signed_out") {
          val gp = googleProfile
          if (gp != null) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              if (gp.photoUrl.isNotBlank()) {
                Image(
                  painter = rememberAsyncImagePainter(gp.photoUrl),
                  contentDescription = gp.displayName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(40.dp).clip(CircleShape),
                )
              } else {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(40.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(gp.displayName.ifBlank { "حساب گوگل متصل" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
                Text(gp.email, style = MaterialTheme.typography.labelSmall, color = mutedInk)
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
              Text("همگام‌سازی با فضای ابری")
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
              if (authBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
              else {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("ورود با حساب گوگل")
              }
            }
          }
        }

        HorizontalDivider(color = cardBorder.copy(alpha = 0.6f))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { showOtpDialog = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("custom_otp_auth_button"),
          ) {
            Text(
              text = if (prefs.isLocalAccountVerified) "OTP فعال ✓" else "تأیید دو مرحله‌ای",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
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
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("play_games_link_button"),
          ) {
            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = if (prefs.playGamesLinked) "Play Games ✓" else "Play Games",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
            )
          }
        }
      }

      // 5. Collapsible Bookmarks Accordion
      ProfileAccordionCard(
        title = if (isEn) "Bookmarked Units" else "واحدهای نشان‌شده",
        subtitle = if (bookmarkedUnits.isEmpty()) "هنوز واحدی نشان‌گذاری نشده" else "${bookmarkedUnits.size} واحد ذخیره‌شده",
        icon = if (bookmarkedUnits.isEmpty()) Icons.Rounded.BookmarkBorder else Icons.Rounded.Bookmark,
        accent = ChadormaluAmber,
        expanded = showBookmarksSection,
        onToggle = { showBookmarksSection = !showBookmarksSection },
        testTag = "profile_bookmarks_accordion",
      ) {
        if (bookmarkedUnits.isEmpty()) {
          Text(
            text = "از داخل صفحه هر واحد می‌توانید آن را برای دسترسی سریع نشان‌گذاری کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = mutedInk,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            bookmarkedUnits.forEach { unit ->
              BookmarkedUnitItem(unit = unit, onClick = { onNavigateToUnit(unit.route) })
            }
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
private fun CleanProfileStatTile(
  icon: ImageVector,
  accent: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = adaptiveColor(Color(0xFF132944), Color(0xFFF4F7FB)),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(shape = RoundedCornerShape(10.dp), color = accent.copy(alpha = 0.16f), modifier = Modifier.size(34.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = adaptiveColor(Color.White, Color(0xFF0F172A)), maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569)), maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
private fun ProfileAccordionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  expanded: Boolean,
  onToggle: () -> Unit,
  testTag: String,
  content: @Composable () -> Unit,
) {
  val cardBg = adaptiveColor(Color(0xFF0E1F34), Color.White)
  val cardBorder = adaptiveColor(Color(0xFF23456B), Color(0xFFDCE4EE))
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(shape = RoundedCornerShape(11.dp), color = accent.copy(alpha = 0.16f), modifier = Modifier.size(38.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(subtitle, style = MaterialTheme.typography.labelSmall, color = mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
          if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = mutedInk,
        )
      }
      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(color = cardBorder.copy(alpha = 0.6f))
          content()
        }
      }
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
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = adaptiveColor(Color(0xFF132944), Color(0xFFF4F7FB))),
    border = BorderStroke(1.dp, adaptiveColor(Color(0xFF284D76), Color(0xFFDCE4EE))),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Image(
        painter = painterResource(id = unit.imageRes),
        contentDescription = unit.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(text = unit.title, style = MaterialTheme.typography.titleSmall, color = adaptiveColor(Color.White, Color(0xFF0F172A)), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = unit.badge, style = MaterialTheme.typography.labelSmall, color = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569)))
      }
      Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
  }
}
