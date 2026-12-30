package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.data.GoogleJwtProfile
import com.example.data.UserGender
import com.example.data.UserPreferencesState
import com.example.model.ProfileRoleCatalog
import com.example.model.ProfileSectorCategory
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.adaptiveColor
import com.example.util.LoginValidationUtil

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UnifiedPersonnelIdentityCard(
  prefs: UserPreferencesState,
  isEn: Boolean,
  googleProfile: GoogleJwtProfile?,
  authBusy: Boolean,
  onEditClick: () -> Unit,
  onAddOrEditSecondRole: () -> Unit,
  onGoogleSignIn: () -> Unit,
  onGoogleSignOut: () -> Unit,
  onCloudSyncNow: () -> Unit,
  onOpenOtpDialog: () -> Unit,
  onTogglePlayGames: () -> Unit,
  onReplayGreeting: () -> Unit,
  onLogoutClick: () -> Unit,
) {
  val heroBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          adaptiveColor(Color(0xFF0B2542), Color(0xFFFFFFFF)),
          adaptiveColor(Color(0xFF0F2D4E), Color(0xFFF3F8FF)),
          adaptiveColor(Color(0xFF091B30), Color(0xFFE9F2FC)),
        ),
    )
  val borderColor = adaptiveColor(IndustrialCyan.copy(alpha = 0.36f), Color(0xFFC5D7EB))
  val dividerColor = adaptiveColor(Color.White.copy(alpha = 0.11f), Color(0xFFD6E3F1))
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val subInk = adaptiveColor(Color(0xFFBAE6FD), Color(0xFF0369A1))
  val mutedInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF475569))
  val statusColor = if (prefs.isGuestMode) ChadormaluAmber else EmeraldEco
  val stripeColor = adaptiveColor(Color.White.copy(alpha = 0.035f), IndustrialCyan.copy(alpha = 0.055f))
  val orbColor = adaptiveColor(IndustrialCyan.copy(alpha = 0.14f), IndustrialCyan.copy(alpha = 0.09f))

  val initials =
    remember(prefs.userName) {
      val parts = prefs.userName.trim().split(" ").filter { it.isNotBlank() }
      when {
        parts.isEmpty() -> "چ"
        parts.size == 1 -> parts.first().take(1)
        else -> "${parts.first().take(1)}${parts.last().take(1)}"
      }
    }

  val hasSecondaryRole =
    prefs.userSecondaryRole.isNotBlank() || prefs.userSecondaryDepartment.isNotBlank()

  val primarySectorEnum =
    ProfileSectorCategory.fromLabel(prefs.userSector)
      ?: ProfileRoleCatalog.allUnits.firstOrNull { it.titleFa == prefs.userDepartment }?.sector
  val secondarySectorEnum =
    ProfileSectorCategory.fromLabel(prefs.userSecondarySector)
      ?: ProfileRoleCatalog.allUnits.firstOrNull { it.titleFa == prefs.userSecondaryDepartment }?.sector

  Surface(
    shape = RoundedCornerShape(26.dp),
    color = Color.Transparent,
    border = BorderStroke(1.2.dp, borderColor),
    shadowElevation = 7.dp,
    modifier = Modifier.fillMaxWidth().testTag("profile_header_card"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(heroBrush)
          .drawBehind {
            drawCircle(
              color = orbColor,
              radius = size.minDimension * 0.55f,
              center = Offset(size.width * 0.08f, size.height * 0.08f),
            )
            drawLine(
              color = stripeColor,
              start = Offset(size.width * 0.65f, 0f),
              end = Offset(size.width * 0.98f, size.height * 0.65f),
              strokeWidth = 30f,
            )
            drawLine(
              color = stripeColor,
              start = Offset(size.width * 0.80f, 0f),
              end = Offset(size.width * 1.05f, size.height * 0.50f),
              strokeWidth = 14f,
            )
          },
    ) {
      // Top Metallic Brand Accent Bar
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(Brush.horizontalGradient(listOf(IndustrialCyan, EmeraldEco, ChadormaluAmber))),
      )

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // 1. Header Strip: Card Title + Verified Badge + Edit Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Badge,
              contentDescription = null,
              tint = subInk,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (isEn) "Digital Personnel ID" else "کارت هویت دیجیتال پرسنل",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = subInk,
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = statusColor.copy(alpha = 0.16f),
              border = BorderStroke(0.9.dp, statusColor.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = if (prefs.isGuestMode) Icons.Rounded.Lock else Icons.Rounded.VerifiedUser,
                  contentDescription = null,
                  tint = statusColor,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text =
                    if (prefs.isGuestMode) {
                      if (isEn) "Organizational Visitor" else "بازدید کننده سازمانی"
                    } else {
                      if (isEn) "Verified" else "تأییدشده"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = statusColor,
                )
              }
            }
          }

          IconButton(
            onClick = onEditClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_profile_button"),
          ) {
            Surface(
              shape = CircleShape,
              color = adaptiveColor(Color.White.copy(alpha = 0.10f), Color.White),
              border = BorderStroke(1.dp, borderColor),
              modifier = Modifier.size(36.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  Icons.Rounded.Edit,
                  contentDescription = "ویرایش مشخصات",
                  tint = subInk,
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
        }

        // 2. Crisp Avatar + Full Name + Structured Personnel Credentials
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(modifier = Modifier.size(66.dp)) {
            Surface(
              shape = CircleShape,
              color = statusColor.copy(alpha = 0.16f),
              border = BorderStroke(2.2.dp, statusColor),
              modifier = Modifier.size(64.dp).align(Alignment.Center),
            ) {
              if (!googleProfile?.photoUrl.isNullOrBlank()) {
                Image(
                  painter = rememberAsyncImagePainter(googleProfile!!.photoUrl),
                  contentDescription = prefs.userName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(64.dp).clip(CircleShape),
                )
              } else {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = initials,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleInk,
                  )
                }
              }
            }
            if (!prefs.isGuestMode) {
              Surface(
                shape = CircleShape,
                color = EmeraldEco,
                border = BorderStroke(2.dp, adaptiveColor(Color(0xFF0D2847), Color.White)),
                modifier = Modifier.size(20.dp).align(Alignment.BottomEnd),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                  )
                }
              }
            }
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = prefs.userName,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = titleInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )

            if (!prefs.isGuestMode) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                PersonnelInfoChip(
                  icon = Icons.Rounded.Badge,
                  text = LoginValidationUtil.maskNationalCode(prefs.personnelNationalCode),
                  label = if (isEn) "ID" else "ملی",
                  textColor = mutedInk,
                )
                PersonnelInfoChip(
                  icon = Icons.Rounded.PhoneAndroid,
                  text = LoginValidationUtil.maskPhoneNumber(prefs.personnelPhoneNumber),
                  label = "",
                  textColor = mutedInk,
                )
                if (prefs.userGender != UserGender.UNSPECIFIED) {
                  PersonnelInfoChip(
                    icon = Icons.Rounded.Person,
                    text = prefs.userGender.titleFa,
                    label = "",
                    textColor = mutedInk,
                  )
                }
              }
            }
          }
        }

        // 3. Full-Width Stacked Dual Role Boxes (Role 1 on top, Role 2 directly below)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          ExecutiveRoleBox(
            indexBadge = "۰۱",
            slotLabel = if (isEn) "Primary Role" else "سمت اول",
            sector = primarySectorEnum,
            roleText = prefs.userRole,
            departmentText = prefs.userDepartment,
            accent = IndustrialCyan,
            onClick = onEditClick,
            testTag = "profile_primary_role_box",
          )

          if (hasSecondaryRole) {
            ExecutiveRoleBox(
              indexBadge = "۰۲",
              slotLabel = if (isEn) "Secondary Role" else "سمت دوم",
              sector = secondarySectorEnum,
              roleText = prefs.userSecondaryRole.ifBlank { prefs.userSecondaryDepartment },
              departmentText = if (prefs.userSecondaryRole.isNotBlank()) prefs.userSecondaryDepartment else "",
              accent = EmeraldEco,
              onClick = onAddOrEditSecondRole,
              testTag = "profile_secondary_role_box",
            )
          } else {
            Surface(
              onClick = onAddOrEditSecondRole,
              shape = RoundedCornerShape(14.dp),
              color = adaptiveColor(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.72f)),
              border = BorderStroke(1.dp, borderColor.copy(alpha = 0.65f)),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("profile_secondary_role_box"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = subInk, modifier = Modifier.size(16.dp))
                Text(
                  text = if (isEn) "Add second role (optional)" else "افزودن سمت دوم (اختیاری)",
                  style = MaterialTheme.typography.labelMedium,
                  color = mutedInk,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }

        // 4. Merged Connected Accounts Section (Google Account + Cloud Sync + OTP + Play Games)
        HorizontalDivider(color = dividerColor)

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = if (googleProfile != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
              contentDescription = null,
              tint = if (googleProfile != null) EmeraldEco else mutedInk,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (isEn) "Connected Accounts & Sync" else "حساب گوگل، همگام‌سازی و بازی",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = titleInk,
            )
          }
          Text(
            text = if (googleProfile != null) (if (isEn) "Connected" else "متصل") else (if (isEn) "Not linked" else "متصل نشده"),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (googleProfile != null) EmeraldEco else mutedInk,
          )
        }

        key(googleProfile?.uid ?: "signed_out") {
          if (googleProfile != null) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = adaptiveColor(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.88f)),
              border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.38f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  if (googleProfile.photoUrl.isNotBlank()) {
                    Image(
                      painter = rememberAsyncImagePainter(googleProfile.photoUrl),
                      contentDescription = googleProfile.displayName,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.size(38.dp).clip(CircleShape),
                    )
                  } else {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(38.dp))
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      googleProfile.displayName.ifBlank { "حساب گوگل متصل" },
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.Bold,
                      color = titleInk,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      googleProfile.email,
                      style = MaterialTheme.typography.labelSmall,
                      color = mutedInk,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(
                    onClick = onGoogleSignOut,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      Icons.Rounded.Logout,
                      contentDescription = "خروج از گوگل",
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Button(
                  onClick = onCloudSyncNow,
                  enabled = !authBusy,
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp),
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("cloud_sync_now_button"),
                ) {
                  if (authBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                  } else {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEn) "Sync to Cloud" else "همگام‌سازی ابری اکنون", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          } else {
            Button(
              onClick = onGoogleSignIn,
              enabled = !authBusy,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = adaptiveColor(Color(0xFF0E7490), Color(0xFF0F4C81)),
                  contentColor = Color.White,
                ),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("google_sign_in_button"),
            ) {
              if (authBusy) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
              } else {
                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isEn) "Sign in with Google" else "ورود / اتصال حساب گوگل", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }

        // OTP & Play Games Compact Merged Pills
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val otpActive = prefs.isLocalAccountVerified
          Surface(
            onClick = onOpenOtpDialog,
            shape = RoundedCornerShape(12.dp),
            color =
              if (otpActive) EmeraldEco.copy(alpha = 0.16f)
              else adaptiveColor(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.85f)),
            border = BorderStroke(1.dp, if (otpActive) EmeraldEco.copy(alpha = 0.5f) else dividerColor),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("custom_otp_auth_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = if (otpActive) EmeraldEco else subInk,
                modifier = Modifier.size(15.dp),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                text = if (otpActive) "OTP فعال ✓" else (if (isEn) "2-Step OTP" else "تأیید دو مرحله‌ای"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (otpActive) EmeraldEco else titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          val pgLinked = prefs.playGamesLinked
          Surface(
            onClick = onTogglePlayGames,
            shape = RoundedCornerShape(12.dp),
            color =
              if (pgLinked) ChadormaluAmber.copy(alpha = 0.16f)
              else adaptiveColor(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.85f)),
            border = BorderStroke(1.dp, if (pgLinked) ChadormaluAmber.copy(alpha = 0.55f) else dividerColor),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("play_games_link_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.SportsEsports,
                contentDescription = null,
                tint = if (pgLinked) ChadormaluAmber else subInk,
                modifier = Modifier.size(15.dp),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                text = if (pgLinked) "Play Games ✓" else "Play Games",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (pgLinked) adaptiveColor(Color(0xFFFCD34D), Color(0xFFB45309)) else titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // 5. Action Footer (Voice Greeting + Switch/Logout)
        HorizontalDivider(color = dividerColor)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = onReplayGreeting,
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.dp, borderColor),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = adaptiveColor(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.72f)),
                contentColor = titleInk,
              ),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("replay_voice_greeting_button"),
          ) {
            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isEn) "Greeting" else "خوش‌آمد صوتی", style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
          OutlinedButton(
            onClick = onLogoutClick,
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.6f)),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = ChadormaluAmber.copy(alpha = 0.11f),
                contentColor = adaptiveColor(Color(0xFFFCD34D), Color(0xFFB45309)),
              ),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("logout_login_gate_button"),
          ) {
            Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isEn) "Switch / Exit" else "خروج / تغییر کاربر", style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun ExecutiveRoleBox(
  indexBadge: String,
  slotLabel: String,
  sector: ProfileSectorCategory?,
  roleText: String,
  departmentText: String,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val mutedInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF475569))
  val sectorColor =
    when (sector) {
      ProfileSectorCategory.MINING -> ChadormaluAmber
      ProfileSectorCategory.INDUSTRIAL -> IndustrialCyan
      null -> accent
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(15.dp),
    color = adaptiveColor(accent.copy(alpha = 0.10f), Color.White.copy(alpha = 0.92f)),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(accent))
      Column(
        modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(shape = RoundedCornerShape(6.dp), color = accent.copy(alpha = 0.20f)) {
            Text(
              text = indexBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.ExtraBold,
              color = accent,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            )
          }
          Icon(
            imageVector = Icons.Rounded.WorkOutline,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = slotLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
          )
          Spacer(Modifier.weight(1f))
          if (sector != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = sectorColor.copy(alpha = 0.17f),
              border = BorderStroke(0.7.dp, sectorColor.copy(alpha = 0.45f)),
            ) {
              Text(
                text = sector.titleFa,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = sectorColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                maxLines = 1,
              )
            }
          }
        }
        Text(
          text = roleText.ifBlank { "انتخاب نشده" },
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color = titleInk,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (departmentText.isNotBlank()) {
          Text(
            text = departmentText,
            style = MaterialTheme.typography.labelSmall,
            color = mutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun PersonnelInfoChip(
  icon: ImageVector,
  text: String,
  label: String,
  textColor: Color,
) {
  Surface(
    shape = RoundedCornerShape(9.dp),
    color = adaptiveColor(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.85f)),
    border = BorderStroke(0.8.dp, adaptiveColor(Color.White.copy(alpha = 0.12f), Color(0xFFD5E2F0))),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(12.dp))
      Text(
        text = if (label.isNotBlank()) "$label: $text" else text,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        maxLines = 1,
      )
    }
  }
}
