package com.example.dlc

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.graphics.GraphicsEngineCatalog
import com.example.graphics.GraphicsEngineType
import com.example.graphics.GraphicsEngineVariant
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalAppVisualConfig
import kotlinx.coroutines.launch

@Composable
fun DlcHubDialog(
  onDismiss: () -> Unit,
  initialExpandGraphicEngine: Boolean = false,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val accent = visual.resolvedActionColor(visual.primaryAccent)
  val border = visual.resolvedCardBorder(accent)

  var localStatuses by remember { mutableStateOf(DlcHubManager.readAllLocalStatuses(context)) }
  var engineStatuses by remember { mutableStateOf(DlcHubManager.readAllEngineVariantStatuses(context)) }
  var checkResult by remember { mutableStateOf<DlcHubManager.CheckResult?>(null) }
  var statusText by remember { mutableStateOf("برای بررسی آپدیت تفاضلی (Delta) ماژول‌ها، «بررسی گیت‌هاب» را بزنید.") }
  var isChecking by remember { mutableStateOf(false) }
  var syncingId by remember { mutableStateOf<String?>(null) }
  var syncProgress by remember { mutableFloatStateOf(0f) }
  var syncCurrentFile by remember { mutableStateOf("") }
  var graphicEngineExpanded by rememberSaveable { mutableStateOf(initialExpandGraphicEngine) }

  val catalog =
    checkResult?.manifest?.modules?.takeIf { it.isNotEmpty() }
      ?: DlcHubManager.defaultModuleSummaries

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = cardBg,
    titleContentColor = titleInk,
    textContentColor = subInk,
    title = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.AutoAwesomeMotion, contentDescription = null, tint = accent)
          Column {
            Text("مرکز یکپارچه بسته‌های DLC", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = titleInk)
            Text("مخزن گیت‌هاب • پوشه ${DlcHubManager.DLC_FOLDER_NAME}/", style = MaterialTheme.typography.labelSmall, color = accent)
          }
        }
      }
    },
    text = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
          modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ChadormaluAmber.copy(alpha = if (visual.isDarkTheme) 0.14f else 0.12f),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                "سازگار با گوگل‌پلی (فقط داده بدون APK)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (visual.isDarkTheme) ChadormaluAmber else Color(0xFF92400E),
              )
              Text(
                "بسته‌های گرافیک انجین، آزمون، کتابخانه و صدا صرفاً فایل داده/پروفایل (JSON/GLB/PNG/WAV) با تأیید SHA-256 هستند و هیچ فایل اجرایی APK/DEX/SO دانلود نمی‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = subInk,
              )
            }
          }

          Button(
            onClick = {
              if (isChecking || syncingId != null) return@Button
              isChecking = true
              statusText = "در حال بررسی پوشه dlc/ روی شاخه main گیت‌هاب..."
              scope.launch {
                val res = DlcHubManager.checkForDeltaUpdates(context)
                isChecking = false
                checkResult = res
                statusText = res.messageFa
              }
            },
            enabled = !isChecking && syncingId == null,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("dlc_hub_check_btn"),
          ) {
            if (isChecking) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
              Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text("بررسی آپدیت تفاضلی از گیت‌هاب", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          }

          Text(statusText, style = MaterialTheme.typography.labelSmall, color = accent)

          if (syncingId != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              LinearProgressIndicator(
                progress = { syncProgress.coerceIn(0f, 1f) },
                color = EmeraldEco,
                trackColor = accent.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth(),
              )
              Text("در حال همگام‌سازی $syncingId • $syncCurrentFile", style = MaterialTheme.typography.labelSmall, color = subInk)
            }
          }

          catalog.forEach { mod ->
            val st = localStatuses[mod.moduleId]
            val isInstalled = st?.installed == true
            val pendingList = checkResult?.pendingFilesByModule?.get(mod.moduleId)
            val pendingCount = pendingList?.size ?: 0
            val pendingBytes = pendingList?.sumOf { it.sizeBytes.coerceAtLeast(0L) } ?: 0L
            val isGraphicEngine = mod.moduleId == GraphicsEngineCatalog.MODULE_ID

            if (isGraphicEngine) {
              GraphicEngineFolderCard(
                module = mod,
                expanded = graphicEngineExpanded,
                onToggleExpand = { graphicEngineExpanded = !graphicEngineExpanded },
                engineStatuses = engineStatuses,
                pendingModuleFiles = pendingList,
                syncingId = syncingId,
                accent = accent,
                border = border,
                titleInk = titleInk,
                subInk = subInk,
                isDark = visual.isDarkTheme,
                onSyncVariant = { variant ->
                  if (syncingId != null) return@GraphicEngineFolderCard
                  val variantFiles = DlcHubManager.filesForEngineVariant(mod, variant.variantId)
                  if (variantFiles.isEmpty()) {
                    Toast.makeText(context, "ابتدا «بررسی آپدیت تفاضلی از گیت‌هاب» را بزنید.", Toast.LENGTH_SHORT).show()
                    return@GraphicEngineFolderCard
                  }
                  syncingId = variant.variantId
                  syncProgress = 0f
                  syncCurrentFile = ""
                  scope.launch {
                    val res =
                      DlcHubManager.syncEngineVariant(context, mod, variant.variantId, pendingList) { done, total, curName ->
                        syncProgress = if (total > 0) done.toFloat() / total else 0f
                        syncCurrentFile = curName
                      }
                    syncingId = null
                    engineStatuses = DlcHubManager.readAllEngineVariantStatuses(context)
                    localStatuses = DlcHubManager.readAllLocalStatuses(context)
                    statusText = res.messageFa
                  }
                },
                onClearVariant = { variant ->
                  DlcHubManager.clearEngineVariantCache(context, variant.variantId)
                  engineStatuses = DlcHubManager.readAllEngineVariantStatuses(context)
                  localStatuses = DlcHubManager.readAllLocalStatuses(context)
                  statusText = "کش محلی ${variant.titleFa} پاک شد."
                },
                onSyncAll = {
                  if (syncingId != null) return@GraphicEngineFolderCard
                  if (mod.files.isEmpty()) {
                    Toast.makeText(context, "ابتدا «بررسی آپدیت تفاضلی از گیت‌هاب» را بزنید.", Toast.LENGTH_SHORT).show()
                    return@GraphicEngineFolderCard
                  }
                  syncingId = mod.moduleId
                  syncProgress = 0f
                  syncCurrentFile = ""
                  scope.launch {
                    val res =
                      DlcHubManager.syncModule(context, mod, pendingList) { done, total, curName ->
                        syncProgress = if (total > 0) done.toFloat() / total else 0f
                        syncCurrentFile = curName
                      }
                    syncingId = null
                    engineStatuses = DlcHubManager.readAllEngineVariantStatuses(context)
                    localStatuses = DlcHubManager.readAllLocalStatuses(context)
                    statusText = res.messageFa
                  }
                },
              )
            } else {
              val icon =
                when (mod.moduleId) {
                  "exam" -> Icons.Rounded.Quiz
                  "library" -> Icons.Rounded.MenuBook
                  "walkthrough_3d" -> Icons.Rounded.ViewInAr
                  else -> Icons.Rounded.RecordVoiceOver
                }

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (visual.isDarkTheme) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.03f),
                border = BorderStroke(1.dp, if (isInstalled && pendingCount == 0) EmeraldEco.copy(alpha = 0.5f) else border),
                modifier = Modifier.fillMaxWidth().testTag("dlc_module_card_${mod.moduleId}"),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                      Column {
                        Text(mod.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = titleInk)
                        Text(
                          "نسخه ${mod.versionLabel} • ${mod.fileCount} فایل (${DlcHubManager.formatBytes(mod.totalBytes)})",
                          style = MaterialTheme.typography.labelSmall,
                          color = subInk,
                        )
                      }
                    }
                    if (isInstalled && pendingCount == 0) {
                      Icon(Icons.Rounded.CheckCircle, contentDescription = "به‌روز", tint = EmeraldEco, modifier = Modifier.size(18.dp))
                    }
                  }
                  Text(mod.descriptionFa, style = MaterialTheme.typography.labelSmall, color = subInk)
                  val stateInfo =
                    when {
                      pendingList != null && pendingCount == 0 -> "کاملاً به‌روز (${st?.fileCount ?: 0} فایل در کش محلی)"
                      pendingList != null && pendingCount > 0 -> "$pendingCount فایل تغییرکرده/جدید آماده دانلود (${DlcHubManager.formatBytes(pendingBytes)})"
                      isInstalled -> "نصب‌شده: ${st?.fileCount ?: 0} فایل (${DlcHubManager.formatBytes(st?.totalBytes ?: 0L)})"
                      else -> "برای بررسی تغییرات «بررسی آپدیت تفاضلی» را بزنید"
                    }
                  Text(stateInfo, style = MaterialTheme.typography.labelSmall, color = accent)

                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                      onClick = {
                        if (syncingId != null) return@Button
                        if (mod.files.isEmpty()) {
                          Toast.makeText(context, "ابتدا بررسی آپدیت تفاضلی از گیت‌هاب را بزنید.", Toast.LENGTH_SHORT).show()
                          return@Button
                        }
                        syncingId = mod.moduleId
                        syncProgress = 0f
                        syncCurrentFile = ""
                        scope.launch {
                          val res =
                            DlcHubManager.syncModule(context, mod, pendingList) { done, total, curName ->
                              syncProgress = if (total > 0) done.toFloat() / total else 0f
                              syncCurrentFile = curName
                            }
                          syncingId = null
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
                      enabled = syncingId == null,
                      shape = RoundedCornerShape(10.dp),
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor = if (pendingCount == 0 && isInstalled) accent.copy(alpha = 0.25f) else EmeraldEco,
                          contentColor = if (pendingCount == 0 && isInstalled) titleInk else Color(0xFF042217),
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
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("بستن", color = accent, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun GraphicEngineFolderCard(
  module: DlcHubManager.DlcModuleDescriptor,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  engineStatuses: Map<String, DlcHubManager.LocalModuleStatus>,
  pendingModuleFiles: List<DlcHubManager.DlcFileEntry>?,
  syncingId: String?,
  accent: Color,
  border: Color,
  titleInk: Color,
  subInk: Color,
  isDark: Boolean,
  onSyncVariant: (GraphicsEngineVariant) -> Unit,
  onClearVariant: (GraphicsEngineVariant) -> Unit,
  onSyncAll: () -> Unit,
) {
  val installedCount = engineStatuses.values.count { it.installed }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f),
    border = BorderStroke(1.2.dp, ChadormaluAmber.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth().testTag("dlc_module_card_graphic_engine"),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleExpand)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Icon(Icons.Rounded.Folder, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(22.dp))
          Column {
            Text(
              text = "پوشه گرافیک انجین (graphic_engine/)",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = titleInk,
            )
            Text(
              text = "۳ موتور: OpenGL • Unity (2022–2026) • Unreal (4/5/6) • $installedCount/${GraphicsEngineCatalog.allVariants.size} آماده",
              style = MaterialTheme.typography.labelSmall,
              color = subInk,
            )
          }
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = subInk,
        )
      }

      Text(
        text = "فایل‌های Unity (نسخه‌های سالانه 2022 تا 2026) و Unreal Engine (4، 5، 6) پیش‌فرض داخل برنامه نیستند و اینجا به‌صورت جداگانه دانلود می‌شوند.",
        style = MaterialTheme.typography.labelSmall,
        color = subInk,
      )

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HorizontalDivider(color = border.copy(alpha = 0.6f))
          GraphicsEngineType.entries.forEach { engineType ->
            val variants = GraphicsEngineCatalog.variantsFor(engineType)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Memory, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(
                  text = "${engineType.titleFa} • ${engineType.badgeFa}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = titleInk,
                )
              }
              variants.forEach { variant ->
                val st = engineStatuses[variant.variantId]
                val files = DlcHubManager.filesForEngineVariant(module, variant.variantId)
                val variantBytes = files.sumOf { it.sizeBytes.coerceAtLeast(0L) }
                val pendingCount =
                  pendingModuleFiles?.count { f ->
                    f.path.replace('\\', '/').lowercase().startsWith(variant.dlcFolderRelative.lowercase() + "/")
                  } ?: 0
                val cachedFiles = st?.fileCount ?: 0
                val installed = variant.isBuiltIn || cachedFiles > 0

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (isDark) Color.Black.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.72f),
                  border = BorderStroke(1.dp, if (installed && pendingCount == 0) EmeraldEco.copy(alpha = 0.45f) else border),
                  modifier = Modifier.fillMaxWidth().testTag("dlc_engine_variant_${variant.variantId}"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                      Text(
                        text = variant.titleFa,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = titleInk,
                      )
                      Text(
                        text =
                          "${variant.dlcFolderRelative}/ • " +
                            when {
                              cachedFiles > 0 -> "نصب‌شده ($cachedFiles فایل)"
                              variant.isBuiltIn -> "داخلی (فعال)"
                              variantBytes > 0L -> DlcHubManager.formatBytes(variantBytes)
                              else -> "آماده بررسی"
                            },
                        style = MaterialTheme.typography.labelSmall,
                        color = subInk,
                      )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                      Button(
                        onClick = { onSyncVariant(variant) },
                        enabled = syncingId == null,
                        shape = RoundedCornerShape(8.dp),
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = if (installed && pendingCount == 0) accent.copy(alpha = 0.25f) else EmeraldEco,
                            contentColor = if (installed && pendingCount == 0) titleInk else Color(0xFF042217),
                          ),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("dlc_download_${variant.variantId}"),
                      ) {
                        Text(
                          text =
                            when {
                              pendingCount > 0 && cachedFiles > 0 -> "بروزرسانی"
                              cachedFiles > 0 -> "تأیید"
                              variant.isBuiltIn -> "پروفایل"
                              else -> "دانلود"
                            },
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                      if (cachedFiles > 0) {
                        OutlinedButton(
                          onClick = { onClearVariant(variant) },
                          shape = RoundedCornerShape(8.dp),
                          border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                          modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                          Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف ${variant.titleFa}", tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          Button(
            onClick = onSyncAll,
            enabled = syncingId == null,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("dlc_download_all_engines_btn"),
          ) {
            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("دانلود / بروزرسانی کل پوشه گرافیک انجین", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
