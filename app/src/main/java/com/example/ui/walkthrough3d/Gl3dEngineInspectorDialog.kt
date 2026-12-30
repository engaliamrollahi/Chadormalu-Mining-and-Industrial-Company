package com.example.ui.walkthrough3d

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import com.example.graphics.GraphicsQualityLevel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbShade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import java.util.Locale

@Composable
fun Gl3dEngineInspectorDialog(
  stats: Gl3dPerformanceStats,
  elevationMeters: Int,
  graphicsLevel: GraphicsQualityLevel,
  satelliteEnabled: Boolean,
  satelliteStatus: Gl3dTerrainGeoProvider.SatelliteLoadStatus,
  satelliteAttribution: String,
  shadowsEnabled: Boolean,
  cameraDistanceScale: Float,
  lookSensitivity: Float,
  loadedGlbName: String?,
  glbStatusMessage: String?,
  glbWarnings: List<String>,
  onSelectGraphicsLevel: (GraphicsQualityLevel) -> Unit,
  onToggleSatellite: (Boolean) -> Unit,
  onToggleShadows: (Boolean) -> Unit,
  onCameraDistanceChanged: (Float) -> Unit,
  onLookSensitivityChanged: (Float) -> Unit,
  onImportGlb: () -> Unit,
  onClearGlb: () -> Unit,
  onOpen3dContentUpdater: (() -> Unit)? = null,
  onLaunchUnityPoc: (() -> Unit)? = null,
  onDismiss: () -> Unit,
) {
  val activeCfg = graphicsLevel.config()
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0A1B2E),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Tune, contentDescription = null, tint = IndustrialCyan)
          Column {
            Text("موتور ۳D، دوربین و دارایی‌های GLB", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("OpenGL ES 2.0 • Cook-Torrance PBR • ACES • LOD", style = MaterialTheme.typography.labelSmall, color = IndustrialCyan)
          }
        }
      }
    },
    text = {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
          modifier = Modifier.heightIn(max = 450.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // 1. Live GPU & Performance Telemetry Grid
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatPill("FPS تخمینی", "${stats.fps}", if (stats.fps >= 45) EmeraldEco else ChadormaluAmber, Modifier.weight(1f))
            StatPill("LOD", stats.activeLod.labelFa, IndustrialCyan, Modifier.weight(1f))
            StatPill("VRAM برآورد", String.format(Locale.US, "%.1fMB", stats.estimatedVramMb), Color(0xFFA78BFA), Modifier.weight(1f))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatPill("رئوس", "${stats.totalVertices / 1000}K", Color(0xFF38BDF8), Modifier.weight(1f))
            StatPill("Draw Calls", "${stats.drawCalls}", Color(0xFFFBBF24), Modifier.weight(1f))
            StatPill("ارتفاع تقریبی", "${elevationMeters}m", EmeraldEco, Modifier.weight(1f))
          }

          HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

          // 2. Centralized 10-Tier Quality / LOD Preset Selector
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "سطح گرافیک (۱۰ مرحله‌ای):",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              "${graphicsLevel.tierIndex}/10 • ${graphicsLevel.titleFa}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = IndustrialCyan,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            GraphicsQualityLevel.entries.forEach { level ->
              val sel = level == graphicsLevel
              Surface(
                onClick = { onSelectGraphicsLevel(level) },
                shape = RoundedCornerShape(12.dp),
                color = if (sel) IndustrialCyan.copy(alpha = 0.28f) else Color(0xFF132A45),
                border = BorderStroke(1.2.dp, if (sel) IndustrialCyan else Color(0xFF284D76)),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("gl3d_quality_${level.name.lowercase()}"),
              ) {
                Text(
                  text = "${level.tierIndex}. ${level.titleFa}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                )
              }
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatPill("وضوح", "${(activeCfg.renderResolutionScale * 100).toInt()}%", IndustrialCyan, Modifier.weight(1f))
            StatPill("فیلتر بافت", "${stats.anisotropyApplied.toInt()}x", Color(0xFF38BDF8), Modifier.weight(1f))
            StatPill("شبکه زمین", "${activeCfg.terrainGridSize}×${activeCfg.terrainGridSize}", EmeraldEco, Modifier.weight(1f))
          }

          // 3. Shadows Toggle
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF12263E),
            border = BorderStroke(1.dp, if (shadowsEnabled) ChadormaluAmber.copy(alpha = 0.6f) else Color(0xFF284D76)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.WbShade, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(20.dp))
                Column {
                  Text("سایه‌های تماس و خورشیدی", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                  Text("خاموش کردن روی گوشی‌های ضعیف‌تر سرعت را بالا می‌برد", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
              }
              Switch(
                checked = shadowsEnabled,
                onCheckedChange = onToggleShadows,
                colors = SwitchDefaults.colors(checkedTrackColor = ChadormaluAmber),
                modifier = Modifier.testTag("gl3d_shadows_toggle"),
              )
            }
          }

          // 4. Camera Distance & Look Sensitivity Sliders
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF12263E),
            border = BorderStroke(1.dp, Color(0xFF284D76)),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("فاصله دوربین تعقیبی", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Text(String.format(Locale.US, "%.2fx", cameraDistanceScale), style = MaterialTheme.typography.labelSmall, color = IndustrialCyan, fontWeight = FontWeight.Bold)
              }
              Slider(
                value = cameraDistanceScale,
                onValueChange = onCameraDistanceChanged,
                valueRange = 0.65f..1.55f,
                colors = SliderDefaults.colors(thumbColor = IndustrialCyan, activeTrackColor = IndustrialCyan),
                modifier = Modifier.testTag("gl3d_cam_distance_slider"),
              )
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("حساسیت چرخش دوربین", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Text(String.format(Locale.US, "%.1fx", lookSensitivity), style = MaterialTheme.typography.labelSmall, color = EmeraldEco, fontWeight = FontWeight.Bold)
              }
              Slider(
                value = lookSensitivity,
                onValueChange = onLookSensitivityChanged,
                valueRange = 0.5f..2.0f,
                colors = SliderDefaults.colors(thumbColor = EmeraldEco, activeTrackColor = EmeraldEco),
                modifier = Modifier.testTag("gl3d_look_sensitivity_slider"),
              )
            }
          }

          // 5. Real Geo-Referenced Satellite Terrain Overlay Toggle + Status & Attribution
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF12263E),
            border = BorderStroke(1.dp, if (satelliteEnabled) EmeraldEco.copy(alpha = 0.65f) else Color(0xFF284D76)),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Rounded.SatelliteAlt, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(20.dp))
                  Column {
                    Text("بافت ماهواره‌ای زمین واقعی", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(satelliteStatus.labelFa, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontSize = 10.sp)
                  }
                }
                Switch(
                  checked = satelliteEnabled,
                  onCheckedChange = onToggleSatellite,
                  colors = SwitchDefaults.colors(checkedTrackColor = EmeraldEco),
                  modifier = Modifier.testTag("gl3d_satellite_toggle"),
                )
              }
              if (satelliteAttribution.isNotBlank()) {
                Text("منبع: $satelliteAttribution", style = MaterialTheme.typography.labelSmall, color = Color(0xFF7DD3FC), fontSize = 9.5.sp)
              }
              Text(
                "توجه: ارتفاع زمین برآورد منطقه‌ای فلات یزد/اردکان + رینگ کوهستان رویه‌ای است (نه فایل DEM ماهواره‌ای SRTM خام).",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                fontSize = 9.5.sp,
                lineHeight = 14.sp,
              )
            }
          }

          // 6. Standard glTF 2.0 / GLB Asset Importer (zero-permission SAF)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF12263E),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(18.dp))
                Text("بارگذاری مدل استاندارد GLB / glTF 2.0", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
              }
              Text(
                loadedGlbName?.let { "مدل فعال در صحنه: $it (پشتیبانی از nodes، TRS و بافت‌های embedded)" }
                  ?: "می‌توانید فایل .glb دلخواه (تا ۲۴ مگابایت) را بدون مجوز حافظه وارد صحنه کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
              )
              if (!glbStatusMessage.isNullOrBlank()) {
                Text(glbStatusMessage, style = MaterialTheme.typography.labelSmall, color = EmeraldEco)
              }
              glbWarnings.forEach { w ->
                Text("⚠ $w", style = MaterialTheme.typography.labelSmall, color = ChadormaluAmber, fontSize = 10.sp)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = onImportGlb,
                  colors = ButtonDefaults.buttonColors(containerColor = ChadormaluAmber, contentColor = Color(0xFF0F172A)),
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("gl3d_import_glb_button"),
                ) {
                  Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("انتخاب GLB", fontWeight = FontWeight.Bold)
                }
                if (loadedGlbName != null) {
                  OutlinedButton(onClick = onClearGlb, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Rounded.Close, contentDescription = "حذف مدل", tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                  }
                }
              }
            }
          }

          // 7. Honest Architecture & Filament Evaluation Card
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0F253D),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.4f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(17.dp))
                Text("وضعیت موتور و محدودیت‌های فعلی", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Memory, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(14.dp))
                Text("Google Filament 1.82.0: تأییدشده (حدود ۱۰MB/ABI) — فعال‌نشده", style = MaterialTheme.typography.labelSmall, color = EmeraldEco)
              }
              Text(
                "• آدمک فعلی با مفاصل استوانه‌ای/کروی رویه‌ای FK (با کلاه ایمنی چراغ‌دار، جلیقه شب‌نما و ابزار کمربند) ساخته شده است و هنوز مش پوسته‌دار glTF همراه برنامه نیست.\n• سیستم ۱۰ سطح گرافیکی سراسری (بسیار پایین تا حداکثر) وضوح رندر EGL، اندازه بافت، فیلتر ناهمسانگرد، تراکم شبکه زمین، AO، بازتاب آسمان و فاصله مه را هم‌زمان کنترل می‌کند.\n• داده ارتفاعی خام SRTM و انیمیشن keyframe داخل GLB در فهرست ارتقای بعدی قرار دارند.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
                lineHeight = 18.sp,
              )
            }
          }

          // 7b. In-App 3D Content Updater (GitHub 3D View Source, data-only)
          if (onOpen3dContentUpdater != null) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF0E2640),
              border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.48f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = "بروزرسانی درون‌برنامه‌ای محتوای ۳D (گیت‌هاب)",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = "دریافت مدل‌های GLB، بافت‌های PBR و نقشه‌های جدید از پوشه dlc/walkthrough_3d/source بدون نیاز به آپدیت گوگل‌پلی",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFCBD5E1),
                )
                Button(
                  onClick = onOpen3dContentUpdater,
                  colors = ButtonDefaults.buttonColors(containerColor = IndustrialCyan, contentColor = Color(0xFF041423)),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gl3d_open_content_updater_btn"),
                ) {
                  Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("بررسی و دانلود آپدیت ۳D", fontWeight = FontWeight.Bold)
                }
              }
            }
          }

          // 8. Isolated Unity 6 LTS URP Proof-of-Concept Launcher (honest linkage check)
          if (onLaunchUnityPoc != null) {
            val unityReport = androidx.compose.runtime.remember { com.example.walkthrough.DefaultWalkthroughLauncher.checkUnityAvailability() }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF0D2134),
              border = BorderStroke(1.dp, if (unityReport.status.isLaunchable) EmeraldEco.copy(alpha = 0.6f) else ChadormaluAmber.copy(alpha = 0.55f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = "پروتوتایپ Unity 6 LTS (URP) — ماژول مستقل",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = unityReport.status.labelFa,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (unityReport.status.isLaunchable) EmeraldEco else ChadormaluAmber,
                )
                OutlinedButton(
                  onClick = onLaunchUnityPoc,
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gl3d_launch_unity_poc_button"),
                  border = BorderStroke(1.dp, if (unityReport.status.isLaunchable) EmeraldEco else ChadormaluAmber),
                ) {
                  Text(
                    text = if (unityReport.status.isLaunchable) "باز کردن صحنه Unity PoC" else "مشاهده وضعیت اتصال Unity",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("gl3d_inspector_close")) {
        Text("بستن", color = IndustrialCyan, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun StatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFF132A45),
    border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
      Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontSize = 9.sp, maxLines = 1)
    }
  }
}
