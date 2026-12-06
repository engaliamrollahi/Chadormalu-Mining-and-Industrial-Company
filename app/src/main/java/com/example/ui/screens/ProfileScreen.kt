package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferencesState
import com.example.model.AppSectionRoute
import com.example.model.ChadormaluRepository
import com.example.model.UnitDetailContent
import com.example.ui.components.PulsingBeacon
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.animatedAuroraGlow
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

private data class AvatarOption(
  val icon: ImageVector,
  val color: Color,
)

private val avatarOptions =
  listOf(
    AvatarOption(Icons.Rounded.Person, CobaltAccent),
    AvatarOption(Icons.Rounded.Engineering, ChadormaluAmber),
    AvatarOption(Icons.Rounded.Factory, MapnaCyan),
    AvatarOption(Icons.Rounded.Landscape, IronTerracotta),
    AvatarOption(Icons.Rounded.Bolt, EmeraldEco),
    AvatarOption(Icons.Rounded.WbSunny, SolarSunGold),
  )

private val departmentPresets =
  listOf(
    "بخش فنی و مهندسی",
    "مجتمع صنعتی اردکان",
    "مجتمع معدنی چادرملو",
    "واحد نیروگاهی",
    "کارخانه فولادسازی",
  )

@Composable
fun ProfileScreen(
  prefs: UserPreferencesState,
  onUpdateProfile: (name: String, department: String, role: String, avatarIndex: Int) -> Unit,
  onNavigateToUnit: (AppSectionRoute) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  var showEditDialog by remember { mutableStateOf(false) }

  val currentAvatar = avatarOptions[prefs.avatarIndex.coerceIn(0, avatarOptions.lastIndex)]
  val bookmarkedUnits =
    prefs.bookmarkedUnits.mapNotNull { id -> ChadormaluRepository.findUnitById(id) }
  val totalUnits = ChadormaluRepository.allUnits.size
  val visitedCount = prefs.visitedUnits.size.coerceAtMost(totalUnits)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Main User Profile Card
      StaggeredEntrance(index = 0) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          tonalElevation = 3.dp,
          modifier = Modifier.fillMaxWidth().testTag("profile_header_card"),
        ) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .animatedAuroraGlow(
                  primaryColor = currentAvatar.color,
                  secondaryColor = MapnaCyan,
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              PulsingBeacon(minScale = 0.96f, maxScale = 1.04f) {
                Box(
                  modifier =
                    Modifier.size(68.dp)
                      .clip(CircleShape)
                      .background(
                        Brush.linearGradient(
                          listOf(currentAvatar.color, currentAvatar.color.copy(alpha = 0.72f)),
                        ),
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = currentAvatar.icon,
                    contentDescription = prefs.userName,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                  )
                }
              }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = prefs.userName,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = prefs.userDepartment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = prefs.userRole,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          OutlinedButton(
            onClick = { showEditDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("edit_profile_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "ویرایش پروفایل و بخش سازمانی",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
      }

      // Stats Row: Visited Units & Bookmarked Units
      StaggeredEntrance(index = 1) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ProfileStatCard(
            icon = Icons.Rounded.Explore,
            iconColor = MapnaCyan,
            value = "$visitedCount / $totalUnits",
            label = "واحدهای بررسی‌شده",
            modifier = Modifier.weight(1f),
          )
          ProfileStatCard(
            icon = Icons.Rounded.Bookmark,
            iconColor = ChadormaluAmber,
            value = "${bookmarkedUnits.size}",
            label = "واحدهای نشان‌شده",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Exploration Progress Card
      val targetProgress = if (totalUnits > 0) visitedCount.toFloat() / totalUnits else 0f
      val animatedProgress by
        animateFloatAsState(
          targetValue = targetProgress,
          animationSpec = spring(stiffness = Spring.StiffnessLow),
          label = "profile_progress",
        )
      val animatedPercent by
        animateIntAsState(
          targetValue = ((targetProgress) * 100).toInt(),
          animationSpec = spring(stiffness = Spring.StiffnessLow),
          label = "profile_percent",
        )

      StaggeredEntrance(index = 2) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "پیشرفت آشنایی با واحدهای چادرملو",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${animatedPercent}٪",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
            LinearProgressIndicator(
              progress = { animatedProgress },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
              color = EmeraldEco,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
          }
        }
      }

      // Bookmarked Units Section
      StaggeredEntrance(index = 3) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "واحدهای نشان‌شده",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )

      if (bookmarkedUnits.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.BookmarkBorder,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "هنوز واحدی نشان‌گذاری نشده است",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "در صفحه جزئیات هر مجتمع یا نیروگاه می‌توانید آیکون نشان‌گذاری را برای دسترسی سریع لمس کنید.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          bookmarkedUnits.forEach { unit ->
            BookmarkedUnitItem(
              unit = unit,
              onClick = { onNavigateToUnit(unit.route) },
            )
          }
        }
      }
        }
      }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      initialName = prefs.userName,
      initialDepartment = prefs.userDepartment,
      initialRole = prefs.userRole,
      initialAvatarIndex = prefs.avatarIndex,
      onDismiss = { showEditDialog = false },
      onSave = { name, department, role, avatarIndex ->
        onUpdateProfile(name, department, role, avatarIndex)
        showEditDialog = false
      },
    )
  }
}

@Composable
private fun ProfileStatCard(
  icon: ImageVector,
  iconColor: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconColor,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun BookmarkedUnitItem(
  unit: UnitDetailContent,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth().springPressScale(interactionSource),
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
        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = unit.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = unit.badge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
  initialName: String,
  initialDepartment: String,
  initialRole: String,
  initialAvatarIndex: Int,
  onDismiss: () -> Unit,
  onSave: (name: String, department: String, role: String, avatarIndex: Int) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var department by remember { mutableStateOf(initialDepartment) }
  var role by remember { mutableStateOf(initialRole) }
  var avatarIndex by remember { mutableIntStateOf(initialAvatarIndex) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("ویرایش پروفایل کاربری") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "انتخاب آواتار",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          avatarOptions.forEachIndexed { index, option ->
            val selected = index == avatarIndex
            Box(
              modifier =
                Modifier.size(42.dp)
                  .clip(CircleShape)
                  .background(option.color.copy(alpha = if (selected) 1f else 0.3f))
                  .then(
                    if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    else Modifier,
                  )
                  .clickable { avatarIndex = index },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = option.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }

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

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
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
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, department, role, avatarIndex) },
        modifier = Modifier.testTag("save_profile_button"),
      ) {
        Text("ذخیره")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("انصراف")
      }
    },
  )
}
