package com.example.dlc

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import kotlinx.coroutines.launch

@Composable
fun DlcHubDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var localStatuses by remember { mutableStateOf(DlcHubManager.readAllLocalStatuses(context)) }
  var checkResult by remember { mutableStateOf<DlcHubManager.CheckResult?>(null) }
  var statusText by remember { mutableStateOf("برای بررسی آپدیت تفاضلی (Delta) ماژول‌ها، «بررسی گیت‌هاب» را بزنید.") }
  var isChecking by remember { mutableStateOf(false) }
  var syncingModuleId by remember { mutableStateOf<String?>(null) }
  var syncProgress by remember { mutableFloatStateOf(0f) }
  var syncCurrentFile by remember { mutableStateOf("") }

  val catalog =
    checkResult?.manifest?.modules?.takeIf { it.isNotEmpty() }
      ?: DlcHubManager.defaultModuleSummaries

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0E1B2A),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.AutoAwesomeMotion, contentDescription = null, tint = IndustrialCyan)
          Column {
            Text("مرکز یکپارچه بسته‌های DLC", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("مخزن گیت‌هاب • پوشه ${DlcHubManager.DLC_FOLDER_NAME}/", style = MaterialTheme.typography.labelSmall, color = IndustrialCyan)
          }
        }
      }
    },
    text = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
          modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF14283D),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                "سازگار با گوگل‌پلی (بروزرسانی تفاضلی داده بدون APK)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ChadormaluAmber,
              )
              Text(
                "دانلود فایل‌های APK/DEX/SO از گیت‌هاب طبق سیاست گوگل‌پلی ممنوع است؛ این مرکز فقط محتوا و منابع داده را با بررسی SHA-256 دریافت می‌کند تا پس از یک‌بار دانلود، فقط تغییرات بروز شوند.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }

          Button(
            onClick = {
              if (isChecking || syncingModuleId != null) return@Button
              isChecking = true
              statusText = "در حال بررسی پوشه dlc/ روی شاخه main گیت‌هاب..."
              scope.launch {
                val res = DlcHubManager.checkForDeltaUpdates(context)
                isChecking = false
                checkResult = res
                statusText = res.messageFa
              }
            },
            enabled = !isChecking && syncingModuleId == null,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IndustrialCyan, contentColor = Color(0xFF041423)),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("dlc_hub_check_btn"),
          ) {
            if (isChecking) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF041423))
            } else {
              Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text("بررسی آپدیت تفاضلی از گیت‌هاب", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          }

          Text(statusText, style = MaterialTheme.typography.labelSmall, color = IndustrialCyan)

          if (syncingModuleId != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LinearProgressIndicator(
                progress = { syncProgress.coerceIn(0f, 1f) },
                color = EmeraldEco,
                trackColor = Color(0xFF1E3A5F),
                modifier = Modifier.fillMaxWidth(),
              )
              Text("در حال همگام‌سازی $syncingModuleId • $syncCurrentFile", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
            }
          }

          catalog.forEach { mod ->
            val st = localStatuses[mod.moduleId]
            val isInstalled = st?.installed == true
            val pendingList = checkResult?.pendingFilesByModule?.get(mod.moduleId)
            val pendingCount = pendingList?.size ?: 0
            val pendingBytes = pendingList?.sumOf { it.sizeBytes.coerceAtLeast(0L) } ?: 0L
            val icon =
              when (mod.moduleId) {
                "exam" -> Icons.Rounded.Quiz
                "library" -> Icons.Rounded.MenuBook
                "walkthrough_3d" -> Icons.Rounded.ViewInAr
                else -> Icons.Rounded.RecordVoiceOver
              }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF122337),
              border = BorderStroke(1.dp, if (isInstalled && pendingCount == 0) EmeraldEco.copy(alpha = 0.45f) else Color(0xFF284361)),
              modifier = Modifier.fillMaxWidth().testTag("dlc_module_card_${mod.moduleId}"),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(20.dp))
                    Column {
                      Text(mod.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                      Text(
                        "نسخه ${mod.versionLabel} • ${mod.fileCount} فایل (${DlcHubManager.formatBytes(mod.totalBytes)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                      )
                    }
                  }
                  if (isInstalled && pendingCount == 0) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "به‌روز", tint = EmeraldEco, modifier = Modifier.size(18.dp))
                  }
                }
                Text(mod.descriptionFa, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                val stateInfo =
                  when {
                    pendingList != null && pendingCount == 0 -> "کاملاً به‌روز (${st?.fileCount ?: 0} فایل در کش محلی)"
                    pendingList != null && pendingCount > 0 -> "$pendingCount فایل تغییرکرده/جدید آماده دانلود (${DlcHubManager.formatBytes(pendingBytes)})"
                    isInstalled -> "نصب‌شده: ${st?.fileCount ?: 0} فایل (${DlcHubManager.formatBytes(st?.totalBytes ?: 0L)})"
                    else -> "برای بررسی تغییرات «بررسی آپدیت تفاضلی» را بزنید"
                  }
                Text(stateInfo, style = MaterialTheme.typography.labelSmall, color = Color(0xFF7DD3FC))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Button(
                    onClick = {
                      if (syncingModuleId != null) return@Button
                      if (mod.files.isEmpty()) {
                        Toast.makeText(context, "ابتدا بررسی آپدیت تفاضلی از گیت‌هاب را بزنید.", Toast.LENGTH_SHORT).show()
                        return@Button
                      }
                      syncingModuleId = mod.moduleId
                      syncProgress = 0f
                      syncCurrentFile = ""
                      scope.launch {
                        val res =
                          DlcHubManager.syncModule(context, mod, pendingList) { done, total, curName ->
                            syncProgress = if (total > 0) done.toFloat() / total else 0f
                            syncCurrentFile = curName
                          }
                        syncingModuleId = null
                        localStatuses = DlcHubManager.readAllLocalStatuses(context)
                        statusText = res.messageFa
                        if (res.ok) {
                          checkResult =
                            checkResult?.copy(
                              pendingFilesByModule = checkResult!!.pendingFilesByModule + (mod.moduleId to emptyList()),
                            )
                        }
                      }
                    },
                    enabled = syncingModuleId == null,
                    shape = RoundedCornerShape(10.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = if (pendingCount == 0 && isInstalled) Color(0xFF1E3A5F) else EmeraldEco,
                        contentColor = if (pendingCount == 0 && isInstalled) Color.White else Color(0xFF042217),
                      ),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                  ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                      when {
                        pendingCount > 0 && isInstalled -> "بروزرسانی تغییرات"
                        pendingCount > 0 -> "دانلود ماژول"
                        isInstalled -> "بررسی/تأیید"
                        else -> "دریافت DLC"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }

                  if (isInstalled) {
                    OutlinedButton(
                      onClick = {
                        DlcHubManager.clearModuleCache(context, mod.moduleId)
                        localStatuses = DlcHubManager.readAllLocalStatuses(context)
                        statusText = "کش محلی ${mod.titleFa} پاک شد."
                      },
                      shape = RoundedCornerShape(10.dp),
                      border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.Rounded.DeleteOutline, contentDescription = "پاک‌سازی کش", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    }
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("بستن", color = IndustrialCyan, fontWeight = FontWeight.Bold)
      }
    },
  )
}
