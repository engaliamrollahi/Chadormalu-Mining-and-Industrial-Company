package com.example.ai

import android.media.MediaPlayer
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SettingsVoice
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun VoicePackDlcDialog(
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var localStatuses by remember { mutableStateOf(VoicePackDlcManager.readAllLocalStatuses(context)) }
  var remoteManifest by remember { mutableStateOf<VoicePackDlcManager.RemoteVoiceManifest?>(null) }
  var statusText by remember { mutableStateOf("برای بررسی نسخه جدید بسته‌های صوتی روی دکمه «بررسی گیت‌هاب» بزنید.") }
  var isChecking by remember { mutableStateOf(false) }
  var downloadingLocale by remember { mutableStateOf<String?>(null) }
  var downloadProgress by remember { mutableFloatStateOf(0f) }
  var downloadCurrentFile by remember { mutableStateOf("") }

  fun playCueFile(file: File) {
    runCatching {
      val mp = MediaPlayer()
      mp.setDataSource(file.absolutePath)
      mp.setOnCompletionListener { it.release() }
      mp.setOnErrorListener { player, _, _ ->
        player.release()
        true
      }
      mp.prepare()
      mp.start()
    }.onFailure {
      Toast.makeText(context, "خطا در پخش پیش‌نمایش صدا", Toast.LENGTH_SHORT).show()
    }
  }

  LaunchedEffect(Unit) {
    localStatuses = VoicePackDlcManager.readAllLocalStatuses(context)
  }

  val catalog = remoteManifest?.packs?.takeIf { it.isNotEmpty() } ?: VoicePackDlcManager.defaultCatalogSpecs

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0E1B2A),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = IndustrialCyan)
          Column {
            Text("بسته‌های صوتی جداگانه (DLC)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              "مخزن گیت‌هاب • پوشه ${VoicePackDlcManager.SOURCE_FOLDER_NAME}",
              style = MaterialTheme.typography.labelSmall,
              color = IndustrialCyan,
            )
          }
        }
      }
    },
    text = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
          modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF14283D),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                "سازگار با گوگل‌پلی (فقط فایل داده و صوت)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldEco,
              )
              Text(
                "به‌جای فایل اجرایی APK، بسته‌های فارسی و انگلیسی به‌صورت داده صوتی مستقل (JSON/WAV/OGG/MP3) با تأیید SHA-256 از پوشه dlc/voice_packs گیت‌هاب دریافت می‌شوند. نکته مهم: فایل‌های اولیه فعلی فقط متادیتا و یک زنگ تست کوتاه (چند کیلوبایتی) هستند؛ برای خواندن آزاد متن فارسی آفلاین، دکمه نصب صدای سیستم گوشی را بزنید یا فایل‌های صوتی واقعی را در گیت‌هاب آپلود کنید.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                if (isChecking || downloadingLocale != null) return@Button
                isChecking = true
                statusText = "در حال اتصال به مخزن گیت‌هاب..."
                scope.launch {
                  val res = VoicePackDlcManager.checkRemoteManifest()
                  isChecking = false
                  if (res.ok) remoteManifest = res.manifest
                  statusText = res.messageFa
                }
              },
              enabled = !isChecking && downloadingLocale == null,
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = IndustrialCyan, contentColor = Color(0xFF041423)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("voice_dlc_check_btn"),
            ) {
              if (isChecking) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF041423))
              } else {
                Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
              }
              Spacer(Modifier.width(6.dp))
              Text("بررسی گیت‌هاب", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
              onClick = {
                val ok = VoicePackDlcManager.openSystemTtsInstaller(context)
                if (!ok) {
                  Toast.makeText(context, "تنظیمات صدای سیستم در این دستگاه در دسترس نیست", Toast.LENGTH_SHORT).show()
                }
              },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, Color(0xFF475569)),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_dlc_system_tts_btn"),
            ) {
              Icon(Icons.Rounded.SettingsVoice, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("صدای گوشی", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
          }

          Text(statusText, style = MaterialTheme.typography.labelSmall, color = IndustrialCyan)

          if (downloadingLocale != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LinearProgressIndicator(
                progress = { downloadProgress.coerceIn(0f, 1f) },
                color = EmeraldEco,
                trackColor = Color(0xFF1E3A5F),
                modifier = Modifier.fillMaxWidth(),
              )
              Text(
                "در حال دانلود $downloadingLocale • $downloadCurrentFile",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
              )
            }
          }

          catalog.forEach { pack ->
            val st = localStatuses[pack.locale]
            val isInstalled = st?.installed == true
            val hasUpdate = isInstalled && pack.files.isNotEmpty() && pack.version > (st?.installedVersion ?: 0)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF122337),
              border = BorderStroke(1.dp, if (isInstalled) EmeraldEco.copy(alpha = 0.45f) else Color(0xFF284361)),
              modifier = Modifier.fillMaxWidth().testTag("voice_pack_card_${pack.packId}"),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(pack.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                      "${pack.locale} • ${pack.accentLabelFa} • نسخه ${pack.versionLabel}",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF94A3B8),
                    )
                  }
                  if (isInstalled) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "نصب‌شده", tint = EmeraldEco, modifier = Modifier.size(18.dp))
                  }
                }
                Text(pack.descriptionFa, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                val sizeLabel =
                  when {
                    isInstalled -> "نصب‌شده: ${st!!.fileCount} فایل (${VoicePackDlcManager.formatBytes(st.totalBytes)})"
                    pack.totalBytes > 0 -> "حجم دانلود: ${VoicePackDlcManager.formatBytes(pack.totalBytes)}"
                    else -> "برای دریافت فهرست و دانلود، «بررسی گیت‌هاب» را بزنید"
                  }
                Text(sizeLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFF7DD3FC))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Button(
                    onClick = {
                      if (downloadingLocale != null) return@Button
                      if (pack.files.isEmpty()) {
                        Toast.makeText(context, "ابتدا «بررسی گیت‌هاب» را بزنید تا فهرست فایل‌ها دریافت شود.", Toast.LENGTH_SHORT).show()
                        return@Button
                      }
                      downloadingLocale = pack.locale
                      downloadProgress = 0f
                      downloadCurrentFile = ""
                      scope.launch {
                        val res =
                          VoicePackDlcManager.downloadPack(context, pack) { done, total, curName ->
                            downloadProgress = if (total > 0) done.toFloat() / total else 0f
                            downloadCurrentFile = curName
                          }
                        downloadingLocale = null
                        localStatuses = VoicePackDlcManager.readAllLocalStatuses(context)
                        statusText = res.messageFa
                      }
                    },
                    enabled = downloadingLocale == null,
                    shape = RoundedCornerShape(10.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = if (isInstalled && !hasUpdate) Color(0xFF1E3A5F) else EmeraldEco,
                        contentColor = if (isInstalled && !hasUpdate) Color.White else Color(0xFF042217),
                      ),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                  ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                      when {
                        hasUpdate -> "بروزرسانی"
                        isInstalled -> "نصب مجدد"
                        else -> "دانلود DLC"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }

                  val cue = st?.cueFile
                  if (cue != null) {
                    OutlinedButton(
                      onClick = { playCueFile(cue) },
                      shape = RoundedCornerShape(10.dp),
                      border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.5f)),
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش تست", tint = IndustrialCyan, modifier = Modifier.size(16.dp))
                    }
                  }

                  if (isInstalled) {
                    OutlinedButton(
                      onClick = {
                        VoicePackDlcManager.deletePack(context, pack.locale)
                        localStatuses = VoicePackDlcManager.readAllLocalStatuses(context)
                        statusText = "${pack.titleFa} حذف شد."
                      },
                      shape = RoundedCornerShape(10.dp),
                      border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف بسته", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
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
