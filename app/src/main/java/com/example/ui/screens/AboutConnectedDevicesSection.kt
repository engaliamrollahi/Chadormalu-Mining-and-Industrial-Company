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
import com.example.ui.theme.adaptiveColor
import com.example.util.ConnectedDeviceRecord
import com.example.util.DeviceTelemetryHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DEVICE_IMAGE_UA =
  "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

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
  val cardBg = adaptiveColor(Color(0xFF0F2136), Color.White)
  val cardBorder = adaptiveColor(Color(0xFF234A6E), Color(0xFFCBD5E1))
  val pillBg = adaptiveColor(Color(0xFF1A3550), Color(0xFFE0F2FE))
  val syncBg = adaptiveColor(Color(0xFF132944), Color(0xFFF8FAFC))
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val bodyInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF334155))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val greenInk = adaptiveColor(Color(0xFF34D399), Color(0xFF047857))
  val cyanInk = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7))

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("accordion_connected_devices"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable(onClick = onToggleExpand),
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
            color = adaptiveColor(EmeraldEco.copy(alpha = 0.22f), Color(0xFFD1FAE5)),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Devices,
                contentDescription = "دستگاه های متصل",
                tint = greenInk,
                modifier = Modifier.size(21.dp),
              )
            }
          }
          Column {
            Text(
              text = "دستگاه های متصل",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = titleInk,
            )
            Text(
              text =
                if (expanded) "برای بستن لمس کنید"
                else "برای باز کردن لمس کنید",
              style = MaterialTheme.typography.labelSmall,
              color = mutedInk,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(shape = RoundedCornerShape(50), color = pillBg) {
            Text(
              text = "${devices.size}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = greenInk,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }
          Surface(
            onClick = { if (!refreshing) onRefresh() },
            shape = RoundedCornerShape(50),
            color = pillBg,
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
                  color = cyanInk,
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = "بروزرسانی دستگاه های متصل",
                  tint = cyanInk,
                  modifier = Modifier.size(14.dp),
                )
              }
              Text(
                text = "بروزرسانی",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = titleInk,
              )
            }
          }
          Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "بستن دستگاه های متصل" else "باز کردن دستگاه های متصل",
            tint = mutedInk,
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          HorizontalDivider(color = cardBorder.copy(alpha = 0.5f))

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = syncBg,
            border =
              BorderStroke(
                1.dp,
                if (isCloudSyncActive) EmeraldEco.copy(alpha = 0.45f)
                else ChadormaluAmber.copy(alpha = 0.45f),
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
                tint = if (isCloudSyncActive) greenInk else adaptiveColor(Color(0xFFFBBF24), Color(0xFFB45309)),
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
                color = bodyInk,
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
  var detailsExpanded by rememberSaveable(device.deviceId) { mutableStateOf(false) }

  val candidateUrls =
    remember(device.deviceId, device.deviceImageUrl, device.deviceFullName, device.modelName) {
      DeviceTelemetryHelper.buildImageCandidateUrls(device)
    }
  var candidateIndex by remember(candidateUrls) { mutableIntStateOf(0) }
  val activeImageUrl = candidateUrls.getOrNull(candidateIndex).orEmpty()

  val gradTop = adaptiveColor(Color(0xFF16243A), Color(0xFFF8FAFC))
  val gradBottom = adaptiveColor(Color(0xFF0E1726), Color.White)
  val thumbBg = adaptiveColor(Color(0xFF0A1320), Color(0xFFF1F5F9))
  val thumbBorder = adaptiveColor(Color(0xFF284768), Color(0xFFCBD5E1))
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val hintInk = adaptiveColor(Color(0xFF7DD3FC), Color(0xFF0284C7))
  val brandBg = adaptiveColor(Color(0xFF1A3550), Color(0xFFE0F2FE))
  val brandInk = adaptiveColor(Color(0xFF93C5FD), Color(0xFF0369A1))
  val badgeInk = adaptiveColor(Color(0xFF6EE7B7), Color(0xFF047857))

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = adaptiveColor(Color(0xFF111B2B), Color.White),
    border = BorderStroke(1.2.dp, accent.copy(alpha = if (isCurrentDevice) 0.6f else 0.35f)),
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth().testTag("connected_device_card_${device.deviceId}"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(gradTop, gradBottom))),
    ) {
      // Hero Device Header Row — clickable to toggle specs (collapsed by default)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { detailsExpanded = !detailsExpanded }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = thumbBg,
          border = BorderStroke(1.dp, thumbBorder),
          modifier = Modifier.size(width = 72.dp, height = 90.dp),
        ) {
          if (activeImageUrl.isNotBlank()) {
            val reqBuilder =
              ImageRequest.Builder(context)
                .data(activeImageUrl)
                .crossfade(true)
                .addHeader("User-Agent", DEVICE_IMAGE_UA)
                .addHeader("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
            if ("gsmarena.com" in activeImageUrl) {
              reqBuilder.addHeader("Referer", "https://www.gsmarena.com/")
            }
            SubcomposeAsyncImage(
              model = reqBuilder.build(),
              contentDescription = device.deviceFullName,
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().padding(5.dp).clip(RoundedCornerShape(10.dp)),
              onError = {
                if (candidateIndex < candidateUrls.lastIndex) {
                  candidateIndex += 1
                }
              },
              loading = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = hintInk,
                  )
                }
              },
              error = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  Icon(
                    imageVector = Icons.Rounded.Smartphone,
                    contentDescription = device.deviceFullName,
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.size(38.dp),
                  )
                }
              },
            )
          } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(
                imageVector = Icons.Rounded.Smartphone,
                contentDescription = device.deviceFullName,
                tint = Color(0xFF3B82F6),
                modifier = Modifier.size(38.dp),
              )
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(5.dp),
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
              color = titleInk,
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
                  color = badgeInk,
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
              color = brandBg,
            ) {
              Text(
                text = device.brandName,
                style = MaterialTheme.typography.labelSmall,
                color = brandInk,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(
              text =
                if (isCurrentDevice) "هم‌اکنون فعال"
                else "آخرین ورود: ${formatDeviceTimestamp(device.lastSeenMillis)}",
              style = MaterialTheme.typography.labelSmall,
              color = mutedInk,
            )
          }

          Text(
            text =
              if (detailsExpanded) "بستن مشخصات دستگاه"
              else "برای مشاهده مشخصات دستگاه لمس کنید",
            style = MaterialTheme.typography.labelSmall,
            color = hintInk,
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (!isCurrentDevice) {
            IconButton(
              onClick = onRemove,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("remove_device_btn_${device.deviceId}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "حذف این دستگاه",
                tint = Color(0xFFEF4444),
              )
            }
          }
          Icon(
            imageVector = if (detailsExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (detailsExpanded) "بستن مشخصات" else "باز کردن مشخصات",
            tint = mutedInk,
          )
        }
      }

      AnimatedVisibility(visible = detailsExpanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HorizontalDivider(color = adaptiveColor(Color(0xFF243B55).copy(alpha = 0.7f), Color(0xFFE2E8F0)))
          Spacer(modifier = Modifier.height(2.dp))

          DeviceSpecRow(
            icon = Icons.Rounded.NewReleases,
            iconColor = Color(0xFFF59E0B),
            label = "نسخه برنامه",
            value = device.appVersion,
          )
          DeviceSpecRow(
            icon = Icons.Rounded.Tag,
            iconColor = Color(0xFF0284C7),
            label = "سریال نامبر",
            value = device.serialNumber,
            onCopy = { onCopyValue("سریال نامبر", device.serialNumber) },
          )
          DeviceSpecRow(
            icon = Icons.Rounded.Smartphone,
            iconColor = Color(0xFF3B82F6),
            label = "مدل نیم گوشی",
            value = device.modelName,
          )
          DeviceSpecRow(
            icon = Icons.Rounded.Android,
            iconColor = Color(0xFF10B981),
            label = "نسخه اندروید",
            value = device.androidVersion,
          )
          DeviceSpecRow(
            icon = Icons.Rounded.LocationOn,
            iconColor = Color(0xFFE11D48),
            label = "لوکیشن دستگاه",
            value = device.deviceLocation,
          )
          DeviceSpecRow(
            icon = Icons.Rounded.Public,
            iconColor = Color(0xFF6366F1),
            label = "ای پی دستگاه",
            value = device.deviceIp,
            onCopy = { onCopyValue("ای پی دستگاه", device.deviceIp) },
          )
          DeviceSpecRow(
            icon = Icons.Rounded.SimCard,
            iconColor = Color(0xFFD97706),
            label = "شبکه سیمکارت",
            value = device.simNetwork,
          )
        }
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
    color = adaptiveColor(Color(0xFF152338).copy(alpha = 0.75f), Color(0xFFF8FAFC)),
    border = BorderStroke(0.8.dp, adaptiveColor(Color(0xFF233B59), Color(0xFFCBD5E1))),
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
        color = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569)),
        modifier = Modifier.width(96.dp),
      )
      Text(
        text = value.ifBlank { "نامشخص" },
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = adaptiveColor(Color.White, Color(0xFF0F172A)),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (onCopy != null) {
        IconButton(
          onClick = onCopy,
          modifier = Modifier.minimumInteractiveComponentSize().size(36.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "کپی $label",
            tint = adaptiveColor(Color(0xFF7DD3FC), Color(0xFF0284C7)),
            modifier = Modifier.size(16.dp),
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
