package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.dlc.DlcHubManager
import com.example.graphics.BenchmarkSource
import com.example.graphics.GraphicsEngineCatalog
import com.example.graphics.GraphicsEngineType
import com.example.graphics.GraphicsQualityLevel
import com.example.graphics.MetricMeasurementSource
import com.example.ui.theme.adaptiveColor
import com.example.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SettingsGraphicsSection(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  onOpenDlcHub: () -> Unit = {},
) {
  val context = LocalContext.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  val activeLevel = prefs.graphicsQualityLevel
  val activeCfg = activeLevel.config()
  val sourceEnum = remember(prefs.benchmarkSource) { BenchmarkSource.fromStorageName(prefs.benchmarkSource) }
  val gpuSourceEnum = remember(prefs.benchmarkGpuTimingSource) { MetricMeasurementSource.fromStorageName(prefs.benchmarkGpuTimingSource) }
  var lastRerunClickMs by remember { mutableLongStateOf(0L) }

  // 3-Engine Selector: OpenGL (default) / Unity (2022–2026 DLC) / Unreal Engine (4/5/6 DLC)
  StudioSubLabel(
    icon = Icons.Rounded.ViewInAr,
    text = if (isEn) "Graphics Engine (3 Engines):" else "موتور گرافیکی برنامه (۳ موتور):",
    tint = Color(0xFF38BDF8),
  )
  val selectedEngine = prefs.graphicsEngineType
  val selectedVariant = GraphicsEngineCatalog.findVariant(prefs.graphicsEngineVariantId)
  val isVariantInstalled = remember(selectedVariant.variantId) {
    DlcHubManager.isEngineVariantInstalled(context, selectedVariant.variantId)
  }
  val appliedProfile = remember(selectedVariant.variantId, isVariantInstalled) {
    com.example.graphics.GraphicsProfileApplier.loadDownloadedProfile(context, selectedVariant.variantId)
  }
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    GraphicsEngineType.entries.forEach { engine ->
      val selected = selectedEngine == engine
      StudioSelectPill(
        label = if (isEn) engine.titleEn else engine.titleFa,
        selected = selected,
        onClick = {
          val defaultVar = GraphicsEngineCatalog.defaultVariantFor(engine)
          appViewModel.setGraphicsEngine(engine, defaultVar.variantId)
        },
        modifier = Modifier.weight(1f),
        testTag = "graphics_engine_type_${engine.id}",
      )
    }
  }
  val engineVariants = GraphicsEngineCatalog.variantsFor(selectedEngine)
  if (engineVariants.size > 1) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      engineVariants.forEach { variant ->
        val varSelected = selectedVariant.variantId == variant.variantId
        StudioSelectPill(
          label = variant.versionLabel,
          selected = varSelected,
          onClick = { appViewModel.setGraphicsEngine(selectedEngine, variant.variantId) },
          modifier = Modifier.weight(1f),
          testTag = "graphics_engine_variant_${variant.variantId}",
        )
      }
    }
  }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, if (isVariantInstalled) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFFF59E0B).copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth().testTag("graphics_engine_status_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "${selectedVariant.titleFa} • ${selectedVariant.pipelineLabel}",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = SettingsStudioColors.TitleText,
      )
      Text(
        text = selectedVariant.subtitleFa,
        style = MaterialTheme.typography.labelSmall,
        color = SettingsStudioColors.MutedText,
      )
      Text(
        text =
          if (selectedVariant.engineType == GraphicsEngineType.UNITY) {
            "مسیر پروژه و رندرها: dlc/${selectedVariant.dlcFolderRelative}/unity_project/ و renders/"
          } else {
            "مسیر پروفایل و رندرها: dlc/${selectedVariant.dlcFolderRelative}/"
          },
        style = MaterialTheme.typography.labelSmall,
        color = SettingsStudioColors.CyanAccent,
      )
      Text(
        text =
          if (selectedVariant.isBuiltIn) {
            "وضعیت: فعال به‌صورت پیش‌فرض (${appliedProfile.summaryFa})"
          } else if (appliedProfile.isLoadedFromDlc) {
            "وضعیت: دانلود و روی نمای ۳بعدی اعمال شد — ${appliedProfile.summaryFa}"
          } else if (isVariantInstalled) {
            "وضعیت: پروفایل داده از DLC Manager دانلود شده است."
          } else {
            "وضعیت: هنوز دانلود نشده است — برای دانلود و اعمال گرافیک از پوشه graphic_engine در DLC Manager اقدام کنید."
          },
        style = MaterialTheme.typography.labelSmall,
        color = if (isVariantInstalled) Color(0xFF10B981) else Color(0xFFF59E0B),
      )
      if (!selectedVariant.isBuiltIn) {
        OutlinedButton(
          onClick = onOpenDlcHub,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, SettingsStudioColors.CyanAccent.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("graphics_engine_open_dlc_btn"),
        ) {
          Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (isVariantInstalled) "مدیریت / بروزرسانی ${selectedVariant.titleFa} در DLC" else "دانلود ${selectedVariant.titleFa} از DLC Manager",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.TitleText,
          )
        }
      }
    }
  }

  // Header & active mode pill
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    StudioSubLabel(
      icon = Icons.Rounded.Tune,
      text = if (isEn) "Graphics Quality (10 Presets):" else "کیفیت گرافیک سراسری (۱۰ سطح):",
      tint = Color(0xFFFBBF24),
    )
    val badgeColor = if (prefs.graphicsManualOverride) Color(0xFF38BDF8) else Color(0xFF34D399)
    val badgeText =
      when {
        prefs.graphicsManualOverride -> if (isEn) "Manual Override" else "انتخاب دستی"
        prefs.benchmarkCompleted -> if (isEn) "Auto Recommended" else "پیشنهاد بنچمارک"
        else -> if (isEn) "Default" else "پیش‌فرض"
      }
    Surface(
      shape = RoundedCornerShape(50),
      color = badgeColor.copy(alpha = 0.18f),
      border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
    ) {
      Text(
        text = badgeText,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = badgeColor,
        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      )
    }
  }

  // Distinct status line: Recommended vs Manual Target vs Runtime Active (Adaptive)
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth().testTag("graphics_level_distinction_bar"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GraphicsStateChip(
        label = if (isEn) "Recommended" else "پیشنهاد بنچمارک",
        value = if (prefs.benchmarkCompleted) prefs.benchmarkRecommendedLevel.label(isEn) else (if (isEn) "Pending" else "در انتظار"),
        color = Color(0xFF34D399),
        modifier = Modifier.weight(1f),
      )
      GraphicsStateChip(
        label = if (isEn) "Selected Target" else "هدف انتخابی",
        value = activeLevel.label(isEn),
        color = Color(0xFF38BDF8),
        modifier = Modifier.weight(1f),
      )
      GraphicsStateChip(
        label = if (isEn) "Active Runtime" else "سطح فعال فعلی",
        value = prefs.runtimeActiveQualityLevel.label(isEn),
        color = if (prefs.runtimeActiveQualityLevel != activeLevel) Color(0xFFFBBF24) else Color(0xFFA78BFA),
        modifier = Modifier.weight(1f),
      )
    }
  }

  // Clean 2-column grid covering all 10 GraphicsQualityLevel tiers
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    GraphicsQualityLevel.entries.chunked(2).forEach { pair ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { level ->
          val cfg = level.config()
          val selected = level == activeLevel
          val accent = tierAccentColor(level.tierIndex)
          Surface(
            onClick = { appViewModel.setGraphicsQualityLevel(level, isManualOverride = true) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) accent.copy(alpha = 0.22f) else SettingsStudioColors.SubCardBg,
            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else SettingsStudioColors.SubBorder),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("graphics_level_${level.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = if (selected) accent else SettingsStudioColors.CardBg,
                modifier = Modifier.size(24.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${level.tierIndex}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color(0xFF0F172A) else SettingsStudioColors.BodyText,
                  )
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = level.label(isEn),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                  color = SettingsStudioColors.TitleText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${(cfg.renderResolutionScale * 100).toInt()}% • ${cfg.antiAliasingLabel} • ${cfg.targetFps}fps",
                  style = MaterialTheme.typography.labelSmall,
                  fontSize = 10.sp,
                  color = SettingsStudioColors.MutedText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = accent,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }
    }
  }

  // Active Preset Technical Specs Card (exact mirror of UnityGraphicsPresets.cs)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth().testTag("graphics_active_specs_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = activeLevel.summary(isEn),
        style = MaterialTheme.typography.bodySmall,
        color = SettingsStudioColors.BodyText,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GraphicsSpecTile(
          label = if (isEn) "Scale / AA" else "مقیاس / AA",
          value = "${(activeCfg.renderResolutionScale * 100).toInt()}% • ${activeCfg.antiAliasingLabel}",
          accent = Color(0xFF38BDF8),
          modifier = Modifier.weight(1f),
        )
        GraphicsSpecTile(
          label = if (isEn) "Shadows" else "سایه URP",
          value = "${activeCfg.unityShadowResolution}px • ${activeCfg.unityShadowDistanceM.toInt()}m",
          accent = Color(0xFFFBBF24),
          modifier = Modifier.weight(1f),
        )
        GraphicsSpecTile(
          label = if (isEn) "Reflections" else "بازتاب",
          value = activeCfg.unityReflectionLabel,
          accent = Color(0xFF34D399),
          modifier = Modifier.weight(1f),
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GraphicsSpecTile(
          label = if (isEn) "Draw / LOD" else "دید / LOD",
          value = "${activeCfg.unityDrawDistanceM.toInt()}m • ${String.format(Locale.US, "%.2fx", activeCfg.lodDistanceMultiplier)}",
          accent = Color(0xFFA78BFA),
          modifier = Modifier.weight(1f),
        )
        GraphicsSpecTile(
          label = if (isEn) "Dust / Tex" else "ذرات / بافت",
          value = "${activeCfg.unityMaxDustParticles} • ${activeCfg.textureMaxSize}px",
          accent = Color(0xFF60A5FA),
          modifier = Modifier.weight(1f),
        )
        GraphicsSpecTile(
          label = if (isEn) "Target / MinRAM" else "هدف / رم",
          value = "${activeCfg.targetFps}fps • ${activeCfg.minRecommendedRamMb / 1024f}GB",
          accent = Color(0xFFFB7185),
          modifier = Modifier.weight(1f),
        )
      }
      Text(
        text = if (isEn) {
          "Ambient Occlusion (SSAO): ${if (activeCfg.ssaoRequested) "Requested (off unless URP feature verified on device)" else "Off"}"
        } else {
          "انسداد محیطی (SSAO): ${if (activeCfg.ssaoRequested) "درخواستی (غیرفعال تا تأیید پروفایل روی گوشی)" else "خاموش"}"
        },
        style = MaterialTheme.typography.labelSmall,
        fontSize = 10.sp,
        color = SettingsStudioColors.MutedText,
      )
    }
  }

  // Optional Adaptive Runtime Quality Toggle (hysteresis & cooldowns)
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth().testTag("graphics_adaptive_toggle_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(20.dp))
        Column {
          Text(
            text = if (isEn) "Adaptive Runtime Quality" else "تنظیم تطبیقی خودکار حین اجرا",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.TitleText,
          )
          Text(
            text = if (isEn) {
              "Uses 3-window downgrade / 6-window upgrade hysteresis with 8s/15s cooldowns; ignores single spikes."
            } else {
              "با هیسترزیس (۳ پنجره افت / ۶ پنجره ارتقا) و تاخیر ۸/۱۵ ثانیه‌ای؛ تک‌لگ لحظه‌ای را نادیده می‌گیرد."
            },
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = SettingsStudioColors.MutedText,
          )
        }
      }
      Switch(
        checked = prefs.adaptiveQualityEnabled,
        onCheckedChange = { appViewModel.setAdaptiveQualityEnabled(it) },
        modifier = Modifier.testTag("graphics_adaptive_switch"),
      )
    }
  }

  // Evidence-Based Hardware Benchmark Status & Actions Card
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = adaptiveColor(Color(0xFF0E2238), Color(0xFFF8FAFC)),
    border = BorderStroke(1.2.dp, (if (prefs.benchmarkCompleted) Color(0xFF10B981) else Color(0xFFF59E0B)).copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("graphics_benchmark_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Icon(
            imageVector = Icons.Rounded.AutoGraph,
            contentDescription = null,
            tint = if (prefs.benchmarkCompleted) Color(0xFF34D399) else Color(0xFFFBBF24),
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              text = if (isEn) "Hardware Benchmark (${sourceEnum.labelEn})" else "بنچمارک سخت‌افزار (${sourceEnum.labelFa})",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = SettingsStudioColors.TitleText,
            )
            Text(
              text =
                if (prefs.benchmarkCompleted) {
                  if (isEn) "Recommended: ${prefs.benchmarkRecommendedLevel.titleEn} • Unity calibrated: ${if (prefs.unityBenchmarkCompleted) "Yes" else "Pending :unityLibrary"}"
                  else "پیشنهادی: ${prefs.benchmarkRecommendedLevel.titleFa} • کالیبراسیون Unity: ${if (prefs.unityBenchmarkCompleted) "انجام‌شده" else "در انتظار اتصال unityLibrary"}"
                } else {
                  if (isEn) "Not run yet on this device" else "هنوز روی این دستگاه اجرا نشده است"
                },
              style = MaterialTheme.typography.labelSmall,
              color = SettingsStudioColors.MutedText,
            )
          }
        }
      }

      if (prefs.benchmarkCompleted && prefs.benchmarkAvgFps > 0f) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          GraphicsSpecTile(
            label = if (isEn) "Avg FPS" else "میانگین FPS",
            value = "${prefs.benchmarkAvgFps.toInt()}",
            accent = if (prefs.benchmarkAvgFps >= 45f) Color(0xFF34D399) else Color(0xFFFBBF24),
            modifier = Modifier.weight(1f),
          )
          GraphicsSpecTile(
            label = if (isEn) "Median p50" else "میانه p50",
            value = String.format(Locale.US, "%.1fms", prefs.benchmarkMedianFrameMs),
            accent = Color(0xFF38BDF8),
            modifier = Modifier.weight(1f),
          )
          GraphicsSpecTile(
            label = if (isEn) "p95 / p99" else "صدک ۹۵/۹۹",
            value = String.format(Locale.US, "%.1f/%.1f", prefs.benchmarkP95FrameMs, prefs.benchmarkP99FrameMs),
            accent = Color(0xFFA78BFA),
            modifier = Modifier.weight(1f),
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          GraphicsSpecTile(
            label = if (isEn) "Pacing Score" else "پایداری ریتم",
            value = "${prefs.benchmarkSustainedPacingScore.toInt()}/100",
            accent = if (prefs.benchmarkSustainedPacingScore >= 72f) Color(0xFF34D399) else Color(0xFFFBBF24),
            modifier = Modifier.weight(1f),
          )
          GraphicsSpecTile(
            label = if (isEn) "GPU Timing" else "تایمر GPU",
            value = if (gpuSourceEnum == MetricMeasurementSource.DIRECTLY_MEASURED && prefs.benchmarkGpuFrameMs > 0f) {
              String.format(Locale.US, "%.1fms", prefs.benchmarkGpuFrameMs)
            } else {
              if (isEn) "Unavailable" else "ناموجود"
            },
            accent = if (gpuSourceEnum == MetricMeasurementSource.DIRECTLY_MEASURED) Color(0xFF2DD4BF) else Color(0xFF94A3B8),
            modifier = Modifier.weight(1f),
          )
          GraphicsSpecTile(
            label = if (isEn) "RAM Used/Tot" else "حافظه مصرفی",
            value = "${prefs.benchmarkUsedMemoryMb.toInt()}M / ${prefs.benchmarkSystemRamMb / 1024}G",
            accent = Color(0xFF60A5FA),
            modifier = Modifier.weight(1f),
          )
        }

        val thermalLabel = thermalStatusLabel(prefs.benchmarkThermalStatus, isEn)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(14.dp))
            Text(thermalLabel, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText, fontSize = 10.sp)
          }
          if (prefs.benchmarkPowerSaveMode) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Icon(Icons.Rounded.BatterySaver, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(14.dp))
              Text(if (isEn) "Power Saver" else "ذخیره باتری", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFB7185), fontSize = 10.sp)
            }
          }
          if (prefs.benchmarkGlRenderer.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.Memory, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
              Text(
                prefs.benchmarkGlRenderer,
                style = MaterialTheme.typography.labelSmall,
                color = SettingsStudioColors.MutedText,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        if (prefs.benchmarkDeviceSummary.isNotBlank() || prefs.benchmarkRefreshRateHz > 0f) {
          Text(
            text = "${prefs.benchmarkDeviceSummary}${if (prefs.benchmarkRefreshRateHz > 0f) " • ${prefs.benchmarkRefreshRateHz.toInt()}Hz" else ""}",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = SettingsStudioColors.MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      val reason = if (isEn) prefs.benchmarkReasonEn else prefs.benchmarkReasonFa
      if (reason.isNotBlank()) {
        Text(reason, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.BodyText)
      }
      if (prefs.benchmarkTimestampMs > 0L) {
        val dateText = remember(prefs.benchmarkTimestampMs) {
          SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(prefs.benchmarkTimestampMs))
        }
        Text(
          text = if (isEn) "Last run: $dateText" else "آخرین اجرا: $dateText",
          style = MaterialTheme.typography.labelSmall,
          fontSize = 10.sp,
          color = SettingsStudioColors.MutedText,
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = {
            val now = System.currentTimeMillis()
            if (now - lastRerunClickMs > 900L) {
              lastRerunClickMs = now
              appViewModel.requestBenchmarkRerun()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = SettingsStudioColors.TealActive, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("graphics_rerun_benchmark_btn"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(5.dp))
          Text(
            text = if (isEn) "Run Benchmark" else "اجرای مجدد بنچمارک",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }
        if (prefs.benchmarkCompleted && prefs.graphicsManualOverride) {
          OutlinedButton(
            onClick = { appViewModel.restoreRecommendedGraphics() },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.7f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("graphics_restore_recommended_btn"),
          ) {
            Icon(Icons.Rounded.Restore, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = if (isEn) "Recommended" else "بازگشت به پیشنهادی",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF34D399),
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GraphicsStateChip(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontSize = 9.sp,
      color = SettingsStudioColors.MutedText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun GraphicsSpecTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontSize = 9.sp,
        color = SettingsStudioColors.MutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private fun tierAccentColor(tierIndex: Int): Color =
  when {
    tierIndex <= 2 -> Color(0xFF94A3B8)
    tierIndex <= 4 -> Color(0xFF38BDF8)
    tierIndex <= 6 -> Color(0xFF34D399)
    tierIndex <= 8 -> Color(0xFFFBBF24)
    else -> Color(0xFFFB7185)
  }

private fun thermalStatusLabel(status: Int, isEn: Boolean): String =
  when (status) {
    0 -> if (isEn) "Thermal: Normal" else "دما: عادی"
    1 -> if (isEn) "Thermal: Light" else "دما: خفیف"
    2 -> if (isEn) "Thermal: Moderate" else "دما: متوسط"
    3 -> if (isEn) "Thermal: Severe" else "دما: بالا (محدودیت)"
    4, 5, 6 -> if (isEn) "Thermal: Critical" else "دما: بحرانی"
    else -> if (isEn) "Thermal: N/A" else "دما: ناموجود"
  }
