package com.example.walkthrough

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun Walkthrough3dUpdaterDialog(
  onLoadLocalGlb: ((File) -> Unit)? = null,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var localSummary by remember { mutableStateOf(Walkthrough3dContentUpdater.readLocalCacheSummary(context)) }
  var checkResult by remember { mutableStateOf<Walkthrough3dContentUpdater.UpdateCheckResult?>(null) }
  var isChecking by remember { mutableStateOf(false) }
  var isDownloading by remember { mutableStateOf(false) }
  var progressDone by remember { mutableIntStateOf(0) }
  var progressTotal by remember { mutableIntStateOf(0) }
  var progressLabel by remember { mutableStateOf("") }
  var statusMessage by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = { if (!isDownloading) onDismiss() },
    containerColor = Color(0xFF0A1B2E),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = IndustrialCyan)
          Column {
            Text("بروزرسانی درون‌برنامه‌ای ۳D", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("مخزن گیت‌هاب • پوشه ${Walkthrough3dContentUpdater.SOURCE_FOLDER_NAME}", style = MaterialTheme.typography.labelSmall, color = IndustrialCyan)
          }
        }
      }
    },
    text = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
          modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Repository & Security Notice
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF102843),
            border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(18.dp))
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  "منبع امن داده‌های ۳بعدی (مجزا از گوگل‌پلی)",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldEco,
                )
                Text(
                  "فقط مدل‌های GLB/GLTF، بافت‌های تصویری و نقشه‌های JSON دریافت و با SHA-256 بررسی می‌شوند؛ هیچ کد اجرایی دانلود نمی‌شود.",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFCBD5E1),
                )
              }
            }
          }

          // Local Cache Status Row
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF132A45),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("نسخه محلی ۳D:", style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
                Text(localSummary.versionLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("فایل‌های ذخیره‌شده:", style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
                Text(
                  "${localSummary.fileCount} فایل • ${Walkthrough3dContentUpdater.formatBytes(localSummary.totalBytes)}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = IndustrialCyan,
                )
              }
            }
          }

          // Primary Check Button
          Button(
            onClick = {
              if (isChecking || isDownloading) return@Button
              isChecking = true
              statusMessage = "در حال اتصال به مخزن گیت‌هاب..."
              scope.launch {
                val res = Walkthrough3dContentUpdater.checkForUpdates(context)
                checkResult = res
                statusMessage = res.messageFa
                isChecking = false
              }
            },
            enabled = !isChecking && !isDownloading,
            colors = ButtonDefaults.buttonColors(containerColor = IndustrialCyan, contentColor = Color(0xFF041423)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("updater_3d_check_btn"),
          ) {
            if (isChecking) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF041423))
            } else {
              Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text(if (isChecking) "در حال بررسی..." else "بررسی بروزرسانی از گیت‌هاب", fontWeight = FontWeight.Bold)
          }

          // Status Message
          if (statusMessage.isNotBlank()) {
            Text(
              text = statusMessage,
              style = MaterialTheme.typography.labelSmall,
              color = if (checkResult?.ok == false) ChadormaluAmber else EmeraldEco,
            )
          }

          // Download Progress
          if (isDownloading && progressTotal > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LinearProgressIndicator(
                progress = { (progressDone.toFloat() / progressTotal.toFloat()).coerceIn(0f, 1f) },
                color = EmeraldEco,
                trackColor = Color(0xFF1E3A5F),
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                "دانلود $progressDone از $progressTotal: $progressLabel",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF93C5FD),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // Download Action when Updates Found
          val currentCheck = checkResult
          if (currentCheck != null && currentCheck.hasUpdates) {
            Button(
              onClick = {
                if (isDownloading) return@Button
                isDownloading = true
                progressDone = 0
                progressTotal = currentCheck.changedFiles.size
                scope.launch {
                  val res =
                    Walkthrough3dContentUpdater.downloadUpdates(
                      context = context,
                      checkResult = currentCheck,
                      onProgress = { done, total, name ->
                        progressDone = done
                        progressTotal = total
                        progressLabel = name
                      },
                    )
                  isDownloading = false
                  localSummary = Walkthrough3dContentUpdater.readLocalCacheSummary(context)
                  statusMessage = res.messageFa
                  if (res.ok) {
                    checkResult = Walkthrough3dContentUpdater.checkForUpdates(context)
                    Toast.makeText(context, res.messageFa, Toast.LENGTH_LONG).show()
                  }
                }
              },
              enabled = !isDownloading,
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco, contentColor = Color(0xFF041A12)),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("updater_3d_download_btn"),
            ) {
              Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                "دانلود ${currentCheck.changedFiles.size} فایل (${Walkthrough3dContentUpdater.formatBytes(currentCheck.totalDownloadBytes)})",
                fontWeight = FontWeight.Bold,
              )
            }
          }

          // Downloaded GLB Models Quick-Load List
          if (localSummary.glbFiles.isNotEmpty()) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Text(
              "مدل‌های GLB آماده روی گوشی (${localSummary.glbFiles.size}):",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            localSummary.glbFiles.take(12).forEach { file ->
              Surface(
                onClick = {
                  onLoadLocalGlb?.invoke(file)
                  if (onLoadLocalGlb != null) onDismiss()
                },
                enabled = onLoadLocalGlb != null,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF102238),
                border = BorderStroke(0.8.dp, IndustrialCyan.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(18.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(file.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(Walkthrough3dContentUpdater.formatBytes(file.length()), style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                  }
                  if (onLoadLocalGlb != null) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "بارگذاری در نمایشگر", tint = EmeraldEco, modifier = Modifier.size(16.dp))
                  } else {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "ذخیره‌شده", tint = EmeraldEco, modifier = Modifier.size(16.dp))
                  }
                }
              }
            }
          }

          // Clear Local Cache Button
          if (localSummary.fileCount > 0) {
            OutlinedButton(
              onClick = {
                Walkthrough3dContentUpdater.clearLocalCache(context)
                localSummary = Walkthrough3dContentUpdater.readLocalCacheSummary(context)
                checkResult = null
                statusMessage = "کش محلی فایل‌های سه‌بعدی پاک‌سازی شد."
              },
              enabled = !isDownloading,
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.55f)),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("updater_3d_clear_btn"),
            ) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("پاک‌سازی کش محلی ۳D", color = ChadormaluAmber, style = MaterialTheme.typography.labelMedium)
            }
          }

          // Path hint for manual uploads
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0C1C30),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.FolderZip, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
              Text(
                "${Walkthrough3dContentUpdater.REPO_OWNER}/${Walkthrough3dContentUpdater.REPO_NAME} → ${Walkthrough3dContentUpdater.SOURCE_FOLDER_NAME}/",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        enabled = !isDownloading,
        modifier = Modifier.testTag("updater_3d_close_btn"),
      ) {
        Text("بستن", color = IndustrialCyan, fontWeight = FontWeight.Bold)
      }
    },
  )
}
