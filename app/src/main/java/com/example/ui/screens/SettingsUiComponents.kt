package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import com.example.ui.theme.LocalAppVisualConfig

internal object SettingsStudioColors {
  private val isDark: Boolean
    @Composable get() = LocalAppVisualConfig.current.isDarkTheme

  val CardBg: Color
    @Composable get() = if (isDark) Color(0xFF0F2136) else Color(0xFFFFFFFF)
  val SubCardBg: Color
    @Composable get() = if (isDark) Color(0xFF132741) else Color(0xFFF1F5F9)
  val ElevatedTileBg: Color
    @Composable get() = if (isDark) Color(0xFF162D4B) else Color(0xFFE2E8F0)
  val CardBorder: Color
    @Composable get() = if (isDark) Color(0xFF23476D) else Color(0xFFCBD5E1)
  val SubBorder: Color
    @Composable get() = if (isDark) Color(0xFF2B537E) else Color(0xFFCBD5E1)
  val TealActive: Color
    @Composable get() = if (isDark) Color(0xFF0E6E66) else Color(0xFF0D9488)
  val TealBorder: Color
    @Composable get() = if (isDark) Color(0xFF14B8A6) else Color(0xFF0F766E)
  val AmberActiveBg: Color
    @Composable get() = if (isDark) Color(0xFF473715) else Color(0xFFFEF3C7)
  val AmberBorder: Color
    @Composable get() = Color(0xFFD97706)
  val SelectedBlueBg: Color
    @Composable get() = if (isDark) Color(0xFF143456) else Color(0xFFE0F2FE)
  val CyanAccent: Color
    @Composable get() = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
  val MutedText: Color
    @Composable get() = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
  val BodyText: Color
    @Composable get() = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
  val TitleText: Color
    @Composable get() = if (isDark) Color.White else Color(0xFF0F172A)
  val BadgeBg: Color
    @Composable get() = if (isDark) Color(0xFF0A1626) else Color(0xFFE2E8F0)
  val SwitchUncheckedTrack: Color
    @Composable get() = if (isDark) Color(0xFF1E293B) else Color(0xFFCBD5E1)
  val SwitchCheckedThumb: Color
    @Composable get() = if (isDark) Color(0xFF082F49) else Color.White
  val SwitchCheckedTrack: Color
    @Composable get() = if (isDark) Color(0xFF93C5FD) else Color(0xFF0284C7)
  val SwitchUncheckedThumb: Color
    @Composable get() = if (isDark) Color(0xFF64748B) else Color(0xFFFFFFFF)
}

@Composable
internal fun StudioAccordionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color = SettingsStudioColors.CyanAccent,
  borderColor: Color = SettingsStudioColors.CardBorder,
  expanded: Boolean,
  onToggle: () -> Unit,
  testTag: String,
  headerSwitchChecked: Boolean? = null,
  onHeaderSwitchChanged: ((Boolean) -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconTint.copy(alpha = 0.16f),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = SettingsStudioColors.TitleText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = SettingsStudioColors.MutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (headerSwitchChecked != null && onHeaderSwitchChanged != null) {
            Switch(
              checked = headerSwitchChecked,
              onCheckedChange = onHeaderSwitchChanged,
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = SettingsStudioColors.SwitchCheckedThumb,
                  checkedTrackColor = SettingsStudioColors.SwitchCheckedTrack,
                  uncheckedThumbColor = SettingsStudioColors.SwitchUncheckedThumb,
                  uncheckedTrackColor = SettingsStudioColors.SwitchUncheckedTrack,
                ),
              modifier = Modifier.testTag("${testTag}_header_switch"),
            )
          }
          Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "بستن" else "باز کردن",
            tint = SettingsStudioColors.MutedText,
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          HorizontalDivider(color = SettingsStudioColors.CardBorder.copy(alpha = 0.65f))
          content()
        }
      }
    }
  }
}

@Composable
internal fun StudioSelectPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  activeBg: Color = SettingsStudioColors.TealActive,
  activeBorder: Color = SettingsStudioColors.TealBorder,
  showCheckIcon: Boolean = false,
  testTag: String? = null,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) activeBg else SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, if (selected) activeBorder else SettingsStudioColors.SubBorder),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .let { if (testTag != null) it.testTag(testTag) else it },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (selected && showCheckIcon) {
        Icon(
          Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = Color(0xFF93C5FD),
          modifier = Modifier.size(15.dp).padding(end = 4.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) Color.White else SettingsStudioColors.BodyText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
internal fun StudioRadioChoiceCard(
  title: String,
  subtitle: String,
  selected: Boolean,
  onClick: () -> Unit,
  badgeTag: String? = null,
  testTag: String? = null,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.SubCardBg,
    border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder),
    modifier =
      Modifier
        .fillMaxWidth()
        .let { if (testTag != null) it.testTag(testTag) else it },
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.TitleText,
          )
          if (!badgeTag.isNullOrBlank()) {
            Surface(shape = RoundedCornerShape(8.dp), color = SettingsStudioColors.BadgeBg) {
              Text(
                text = badgeTag,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = SettingsStudioColors.BodyText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = SettingsStudioColors.MutedText,
        )
      }
      if (selected) {
        Icon(
          Icons.Rounded.CheckCircle,
          contentDescription = "انتخاب شده",
          tint = SettingsStudioColors.CyanAccent,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
internal fun StudioToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  iconTint: Color = Color(0xFF93C5FD),
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f).padding(end = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(21.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = SettingsStudioColors.TitleText,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = SettingsStudioColors.MutedText,
        )
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = SettingsStudioColors.SwitchCheckedThumb,
          checkedTrackColor = SettingsStudioColors.SwitchCheckedTrack,
          uncheckedThumbColor = SettingsStudioColors.SwitchUncheckedThumb,
          uncheckedTrackColor = SettingsStudioColors.SwitchUncheckedTrack,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
internal fun StudioSubLabel(
  icon: ImageVector? = null,
  text: String,
  tint: Color = SettingsStudioColors.CyanAccent,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = SettingsStudioColors.BodyText,
    )
  }
}

@Composable
internal fun RowScope.EqualWeightSpacer() {
  Box(modifier = Modifier.weight(1f))
}
