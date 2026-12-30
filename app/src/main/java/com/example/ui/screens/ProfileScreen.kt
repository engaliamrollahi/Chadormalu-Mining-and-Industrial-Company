package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.ai.SmartGreetingHelper
import com.example.data.AppLanguage
import com.example.data.FirebaseSyncRepository
import com.example.data.UserPreferencesState
import com.example.model.AppSectionRoute
import com.example.model.ChadormaluRepository
import com.example.model.UnitDetailContent
import com.example.ui.components.GuestLockedSectionGate
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.adaptiveColor
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  onNavigateToUnit: (AppSectionRoute) -> Unit,
  onOpenAchievementsHall: () -> Unit,
  @Suppress("UNUSED_PARAMETER") onOpenLiveWalkthrough: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") onOpenSystems: () -> Unit = {},
  @Suppress("UNUSED_PARAMETER") onOpenLibrary: () -> Unit = {},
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
  var editFocusSecondRole by remember { mutableStateOf(false) }
  var showOtpDialog by remember { mutableStateOf(false) }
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
  val progressRatio = if (totalUnits > 0) (visitedCount.toFloat() / totalUnits).coerceIn(0f, 1f) else 0f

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Unified Digital Personnel Card (Identity + Dual Roles + Google Account + Cloud Sync + OTP + Play Games)
      UnifiedPersonnelIdentityCard(
        prefs = prefs,
        isEn = isEn,
        googleProfile = googleProfile,
        authBusy = authBusy,
        onEditClick = {
          editFocusSecondRole = false
          showEditDialog = true
        },
        onAddOrEditSecondRole = {
          editFocusSecondRole = true
          showEditDialog = true
        },
        onGoogleSignIn = {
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
                  appViewModel.updateProfile(
                    name = faName,
                    department = prefs.userDepartment,
                    role = prefs.userRole,
                    avatarIndex = prefs.avatarIndex,
                    gender = prefs.userGender,
                    jalaliBirthDate = prefs.jalaliBirthDate,
                    computedAge = prefs.computedAge,
                    sector = prefs.userSector,
                    secondarySector = prefs.userSecondarySector,
                    secondaryDepartment = prefs.userSecondaryDepartment,
                    secondaryRole = prefs.userSecondaryRole,
                  )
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
        onGoogleSignOut = {
          scope.launch {
            FirebaseSyncRepository.signOut(context)
            googleProfile = null
            Toast.makeText(context, "خروج از حساب گوگل انجام شد", Toast.LENGTH_SHORT).show()
          }
        },
        onCloudSyncNow = {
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
        onOpenOtpDialog = { showOtpDialog = true },
        onTogglePlayGames = {
          appViewModel.setPlayGamesLinked(!prefs.playGamesLinked)
          Toast.makeText(
            context,
            if (!prefs.playGamesLinked) "وضعیت Play Games متصل شد" else "اتصال Play Games لغو شد",
            Toast.LENGTH_SHORT,
          ).show()
        },
        onReplayGreeting = {
          SmartGreetingHelper.speakGreeting(context, prefs.copy(voiceGreetingEnabled = true))
          appViewModel.unlockAchievement("ach_009", 15)
        },
        onLogoutClick = { appViewModel.logoutLoginGate() },
      )

      // 2. Executive Mastery Ring + 2×2 KPI Grid + AI Coach Strip
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            MasteryProgressRing(progress = progressRatio)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = if (isEn) "Performance & Mastery" else "خلاصه عملکرد و تسلط",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (isEn) "$visitedCount of $totalUnits units explored"
                  else "$visitedCount از $totalUnits واحد بررسی‌شده",
                style = MaterialTheme.typography.bodySmall,
                color = mutedInk,
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldEco.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.35f)),
              ) {
                Text(
                  text =
                    when {
                      progressRatio >= 0.8f -> if (isEn) "Expert Tier" else "سطح متخصص"
                      progressRatio >= 0.4f -> if (isEn) "Active Progress" else "در مسیر پیشرفت"
                      else -> if (isEn) "Starter Tier" else "سطح آغازین"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldEco,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileKpiTile(Icons.Rounded.Explore, IndustrialCyan, "$visitedCount/$totalUnits", if (isEn) "Units" else "واحدها", Modifier.weight(1f))
            ProfileKpiTile(Icons.Rounded.Quiz, Color(0xFF38BDF8), "$examAccuracy٪ (${prefs.examsAnswered})", if (isEn) "Accuracy" else "دقت آزمون", Modifier.weight(1f))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileKpiTile(Icons.Rounded.AutoAwesome, EmeraldEco, "${prefs.aiQueriesCount}", if (isEn) "AI Queries" else "پرسش‌های AI", Modifier.weight(1f))
            ProfileKpiTile(Icons.Rounded.EmojiEvents, ChadormaluAmber, "${prefs.unlockedAchievements.size}/100", if (isEn) "Badges" else "دستاوردها", Modifier.weight(1f))
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = {
                aiCoachLoading = true
                scope.launch {
                  val prompt =
                    "یک تحلیل کوتاه مربیگری برای ${prefs.userName} بنویس: واحدها=$visitedCount/$totalUnits، آزمون=${prefs.examsAnswered} (دقت $examAccuracy٪)، پرسش AI=${prefs.aiQueriesCount}، دستاورد=${prefs.unlockedAchievements.size}/100. دو پیشنهاد گام بعدی بده."
                  val res = DualAiRepository.generateOneShot(prompt, prefs)
                  aiCoachText = res.getOrElse { it.localizedMessage ?: "تحلیل در دسترس نیست" }
                  aiCoachLoading = false
                }
              },
              enabled = !aiCoachLoading,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_coach_analyze_button"),
            ) {
              if (aiCoachLoading) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
              } else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isEn) "AI Coach" else "تحلیل مربی AI", style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
            }
            OutlinedButton(
              onClick = onOpenAchievementsHall,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.6f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("open_achievements_hall_button"),
            ) {
              Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(17.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (isEn) "Achievements" else "تالار دستاوردها", style = MaterialTheme.typography.labelMedium, color = titleInk, maxLines = 1)
            }
          }

          AnimatedVisibility(visible = aiCoachText.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = adaptiveColor(Color(0xFF132944), Color(0xFFF1F5F9)),
              border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = aiCoachText,
                  style = MaterialTheme.typography.bodySmall,
                  color = titleInk,
                  modifier = Modifier.weight(1f).padding(top = 6.dp, bottom = 4.dp),
                )
                IconButton(
                  onClick = { CloudTtsEngine.speak(context, aiCoachText, prefs) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "پخش صوتی",
                    tint = IndustrialCyan,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }

      // 3. Collapsible Bookmarks Accordion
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
      initialFocusSecondRole = editFocusSecondRole,
      onDismiss = { showEditDialog = false },
      onSave = { n, d, r, g, jb, age, sec, secSec, secDept, secRole ->
        appViewModel.updateProfile(
          name = n,
          department = d,
          role = r,
          avatarIndex = prefs.avatarIndex,
          gender = g,
          jalaliBirthDate = jb,
          computedAge = age,
          sector = sec,
          secondarySector = secSec,
          secondaryDepartment = secDept,
          secondaryRole = secRole,
        )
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
private fun MasteryProgressRing(progress: Float) {
  val animatedSweep by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f) * 360f,
    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
    label = "mastery_sweep",
  )
  val trackColor = adaptiveColor(Color(0xFF1E3A5F), Color(0xFFE2E8F0))
  val inkColor = adaptiveColor(Color.White, Color(0xFF0F172A))

  Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 7.dp.toPx()
      val inset = strokeWidth / 2f
      val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
      val topLeft = Offset(inset, inset)
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
      drawArc(
        brush = Brush.sweepGradient(listOf(EmeraldEco, IndustrialCyan, EmeraldEco)),
        startAngle = -90f,
        sweepAngle = animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
    }
    Text(
      text = "${(progress * 100).toInt()}٪",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.ExtraBold,
      color = inkColor,
    )
  }
}

@Composable
private fun ProfileKpiTile(
  icon: ImageVector,
  accent: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = adaptiveColor(Color(0xFF132944), Color(0xFFF4F7FB)),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
      Surface(shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = 0.16f), modifier = Modifier.size(38.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          value,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.ExtraBold,
          color = adaptiveColor(Color.White, Color(0xFF0F172A)),
          maxLines = 1,
        )
        Text(
          label,
          style = MaterialTheme.typography.labelSmall,
          color = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569)),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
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
    shape = RoundedCornerShape(22.dp),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = 0.16f), modifier = Modifier.size(40.dp)) {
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
