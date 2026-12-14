package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.util.ConnectedDeviceRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun AboutConnectedDevicesAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  devices: List<ConnectedDeviceRecord>,
  currentDeviceId: String,
  accountLabel: String,
  isCloudSyncActive: Boolean,
  refreshing: Boolean,
  onRefresh: () -> Unit,
  onRemoveDevice: (String) -> Unit,
  onCopyValue: (String, String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0F2136),
    border = BorderStroke(1.dp, Color(0xFF234A6E)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_connected_devices"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmeraldEco.copy(alpha = 0.22f),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Devices,
                contentDescription = "دستگاه های متصل",
                tint = Color(0xFF34D399),
                modifier = Modifier.size(21.dp),
              )
            }
          }
          Column {
            Text(
              text = "دستگاه های متصل",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              text =
                if (expanded) "نشست‌های فعال حساب کاربری و مشخصات سخت‌افزاری"
                else "مشاهده گوشی‌ها و مشخصات دستگاه‌های متصل • لمس کنید",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF94A3B8),
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(shape = RoundedCornerShape(50), color = Color(0xFF1A3550)) {
            Text(
              text = "${devices.size}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF34D399),
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }
          Surface(
            onClick = { if (!refreshing) onRefresh() },
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A3550),
            border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.55f)),
            modifier = Modifier.testTag("connected_devices_refresh_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              if (refreshing) {
                CircularProgressIndicator(
                  modifier = Modifier.size(13.dp),
                  strokeWidth = 2.dp,
                  color = Color(0xFF38BDF8),
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = "بروزرسانی دستگاه های متصل",
                  tint = Color(0xFF38BDF8),
                  modifier = Modifier.size(14.dp),
                )
              }
              Text(
                text = "بروزرسانی",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
          }
          Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = Color(0xFF94A3B8),
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          HorizontalDivider(color = Color(0xFF234A6E).copy(alpha = 0.5f))

          // Account & Multi-Device Sync Status Pill
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF132944),
            border =
              BorderStroke(
                1.dp,
                if (isCloudSyncActive) EmeraldEco.copy(alpha = 0.45f)
                else ChadormaluAmber.copy(alpha = 0.4f),
              ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = if (isCloudSyncActive) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = if (isCloudSyncActive) Color(0xFF34D399) else Color(0xFFFBBF24),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text =
                  if (isCloudSyncActive) {
                    "حساب فعال: $accountLabel • همگام‌سازی ابری چندگوشی فعال است"
                  } else {
                    "حساب فعال: $accountLabel • دستگاه فعلی ثبت شد (برای همگام‌سازی خودکار بین دو گوشی، ورود گوگل در پروفایل را متصل کنید)"
                  },
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }

          devices.forEach { device ->
            val isCurrent = device.deviceId == currentDeviceId
            ConnectedDeviceDetailCard(
              device = device,
              isCurrentDevice = isCurrent,
              onRemove = { onRemoveDevice(device.deviceId) },
              onCopyValue = onCopyValue,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ConnectedDeviceDetailCard(
  device: ConnectedDeviceRecord,
  isCurrentDevice: Boolean,
  onRemove: () -> Unit,
  onCopyValue: (String, String) -> Unit,
) {
  val context = LocalContext.current
  val accent = if (isCurrentDevice) EmeraldEco else Color(0xFF38BDF8)

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color(0xFF111B2B),
    border = BorderStroke(1.2.dp, accent.copy(alpha = if (isCurrentDevice) 0.6f else 0.35f)),
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth().testTag("connected_device_card_${device.deviceId}"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(Color(0xFF16243A), Color(0xFF0E1726))))
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Device Row (Inspired by Samsung One UI About Phone)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF0A1320),
          border = BorderStroke(1.dp, Color(0xFF284768)),
          modifier = Modifier.size(width = 76.dp, height = 96.dp),
        ) {
          SubcomposeAsyncImage(
            model =
              ImageRequest.Builder(context)
                .data(device.deviceImageUrl)
                .crossfade(true)
                .build(),
            contentDescription = device.deviceFullName,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().padding(6.dp).clip(RoundedCornerShape(10.dp)),
            loading = {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = Color(0xFF38BDF8),
                )
              }
            },
            error = {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                  imageVector = Icons.Rounded.Smartphone,
                  contentDescription = device.deviceFullName,
                  tint = Color(0xFF60A5FA),
                  modifier = Modifier.size(40.dp),
                )
              }
            },
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = device.deviceFullName,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (isCurrentDevice) {
              Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldEco.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.85f)),
                modifier = Modifier.testTag("current_device_badge"),
              ) {
                Text(
                  text = "این دستگاه",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF6EE7B7),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFF1A3550),
            ) {
              Text(
                text = device.brandName,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF93C5FD),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(
              text =
                if (isCurrentDevice) "هم‌اکنون فعال"
                else "آخرین ورود: ${formatDeviceTimestamp(device.lastSeenMillis)}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF94A3B8),
            )
          }
        }

        if (!isCurrentDevice) {
          IconButton(
            onClick = onRemove,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("remove_device_btn_${device.deviceId}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "حذف این دستگاه",
              tint = Color(0xFFF87171),
            )
          }
        }
      }

      HorizontalDivider(color = Color(0xFF243B55).copy(alpha = 0.7f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DeviceSpecRow(
          icon = Icons.Rounded.NewReleases,
          iconColor = Color(0xFFF59E0B),
          label = "نسخه برنامه",
          value = device.appVersion,
        )
        DeviceSpecRow(
          icon = Icons.Rounded.Tag,
          iconColor = Color(0xFF38BDF8),
          label = "سریال نامبر",
          value = device.serialNumber,
          onCopy = { onCopyValue("سریال نامبر", device.serialNumber) },
        )
        DeviceSpecRow(
          icon = Icons.Rounded.Smartphone,
          iconColor = Color(0xFF60A5FA),
          label = "مدل نیم گوشی",
          value = device.modelName,
        )
        DeviceSpecRow(
          icon = Icons.Rounded.Android,
          iconColor = Color(0xFF34D399),
          label = "نسخه اندروید",
          value = device.androidVersion,
        )
        DeviceSpecRow(
          icon = Icons.Rounded.LocationOn,
          iconColor = Color(0xFFFB7185),
          label = "لوکیشن دستگاه",
          value = device.deviceLocation,
        )
        DeviceSpecRow(
          icon = Icons.Rounded.Public,
          iconColor = Color(0xFF818CF8),
          label = "ای پی دستگاه",
          value = device.deviceIp,
          onCopy = { onCopyValue("ای پی دستگاه", device.deviceIp) },
        )
        DeviceSpecRow(
          icon = Icons.Rounded.SimCard,
          iconColor = Color(0xFFFBBF24),
          label = "شبکه سیمکارت",
          value = device.simNetwork,
        )
      }
    }
  }
}

@Composable
private fun DeviceSpecRow(
  icon: ImageVector,
  iconColor: Color,
  label: String,
  value: String,
  onCopy: (() -> Unit)? = null,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFF152338).copy(alpha = 0.75f),
    border = BorderStroke(0.8.dp, Color(0xFF233B59)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(9.dp),
        color = iconColor.copy(alpha = 0.16f),
        modifier = Modifier.size(30.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(17.dp),
          )
        }
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = Color(0xFF94A3B8),
        modifier = Modifier.width(96.dp),
      )
      Text(
        text = value.ifBlank { "نامشخص" },
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (onCopy != null) {
        IconButton(
          onClick = onCopy,
          modifier = Modifier.size(28.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "کپی $label",
            tint = Color(0xFF7DD3FC),
            modifier = Modifier.size(15.dp),
          )
        }
      }
    }
  }
}

private fun formatDeviceTimestamp(epochMs: Long): String {
  if (epochMs <= 0L) return "نامشخص"
  return runCatching {
    SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(epochMs))
  }.getOrDefault("ثبت‌شده")
}
