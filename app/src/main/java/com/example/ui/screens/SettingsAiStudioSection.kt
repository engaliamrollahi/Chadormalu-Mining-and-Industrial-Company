package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.ai.VoicePackDlcDialog
import com.example.data.AiPersona
import com.example.data.AiResponseStyle
import com.example.data.AiThinkingDepth
import com.example.data.AppLanguage
import com.example.data.TtsEngineMode
import com.example.data.TtsLanguageMode
import com.example.data.TtsVoiceGender
import com.example.data.UserPreferencesState
import com.example.util.VpnMonitorState
import com.example.viewmodel.AppViewModel
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsAdvisorCard(
  prefs: UserPreferencesState,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH
  var question by rememberSaveable { mutableStateOf("") }
  var answer by rememberSaveable { mutableStateOf("") }
  var loading by rememberSaveable { mutableStateOf(false) }

  fun askAdvisor(promptText: String) {
    val q = promptText.trim()
    if (q.isEmpty() || loading) return
    loading = true
    scope.launch {
      val activeModel = prefs.geminiModel.ifBlank { "gemini-4-hydrogen" }
      val res =
        DualAiRepository.generateOneShot(
          prompt =
            "کاربر داخل تنظیمات اپلیکیشن صنعتی چادرملو (نسخه ۹۲.۰ — انتخاب خودکار جنسیت از نام پرسنل، یکسان‌سازی کاربر مهمان با «بازدید کننده سازمانی»، بازطراحی استودیوی هوش مصنوعی با سوالات شخصی‌سازی‌شده بر اساس سمت اول و دوم، بازطراحی یکپارچه و رنگارنگ سامانه‌ها بدون کادر متنی بالا، پورتال، راهنما و تنظیمات هماهنگ با تنظیمات ظاهر، و خلوت‌سازی نمای سه‌بعدی با کشوی تاشوی «ابزارها»، در کنار منوی ۳×۶ «آپدیت و بروزرسانی» و «درباره توسعه دهنده» نسخه ۹۱.۰) است. وضعیت فعلی: گوینده=${prefs.ttsEngineMode.titleFa}، هوش مصنوعی=Google Gemini (۱۱ مدل شامل جمنای ۴ هلیوم)، پیمایش زنده=OpenGL ES 2.0 + ۱۰ سطح گرافیک یکپارچه با Unity 6 LTS (هدف=${prefs.graphicsQualityLevel.tierIndex}/10 ${prefs.graphicsQualityLevel.titleFa}، فعال=${prefs.runtimeActiveQualityLevel.tierIndex}/10، پیشنهادی=${prefs.benchmarkRecommendedLevel.tierIndex}/10، کیفیت تطبیقی=${prefs.adaptiveQualityEnabled}، منبع بنچمارک=${prefs.benchmarkSource}، بنچمارک Unity تکمیل‌شده=${prefs.unityBenchmarkCompleted}). مدل=$activeModel، لحن=${prefs.aiPersona.titleFa}، تم=${prefs.themeMode.name}، آب‌وهوا=${prefs.weatherMode.name}، ذخیره باتری=${prefs.batterySaver}، سرعت=${prefs.speedPreset.titleFa}. لطفاً دقیق، کاربردی و کوتاه پاسخ بده: $q",
          prefs = prefs,
        )
      answer = res.getOrElse { it.localizedMessage ?: "خطا در دریافت راهنمایی" }
      loading = false
    }
  }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.CardBorder),
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth().testTag("settings_ai_advisor_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF0E7490).copy(alpha = 0.25f), modifier = Modifier.size(38.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
          }
        }
        Column {
          Text(
            text = if (isEn) "AI Settings Advisor" else "مشاور هوشمند استودیو تنظیمات",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.TitleText,
          )
          Text(
            text = if (isEn) "Recommends best model, voice, reading font & battery profile" else "پیشنهاد بهترین مدل AI، فونت مطالعه درختواره تجهیزات، سرعت، صدا و ظاهر برنامه",
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
        }
      }

      val quickPrompts =
        if (isEn) {
          listOf("Best settings for me?", "Recommend fast model & battery", "Best font & speed for PDF & KKS study")
        } else {
          listOf("بهترین تنظیمات برای من چیست؟", "پیشنهاد مدل و سرعت مناسب", "بهترین تم برای کاشی‌های مربعی دوتایی آیکون‌دار و بازدید سریع سایت")
        }

      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        quickPrompts.forEach { preset ->
          Surface(
            onClick = {
              question = preset
              askAdvisor(preset)
            },
            shape = RoundedCornerShape(50),
            color = SettingsStudioColors.SubCardBg,
            border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
          ) {
            Text(
              text = preset,
              style = MaterialTheme.typography.labelSmall,
              color = SettingsStudioColors.BodyText,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = question,
          onValueChange = { question = it },
          placeholder = {
            Text(
              text = if (isEn) "Ask anything about settings..." else "سؤال درباره تنظیمات بپرسید...",
              style = MaterialTheme.typography.bodySmall,
              color = SettingsStudioColors.MutedText,
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SettingsStudioColors.SubCardBg,
              unfocusedContainerColor = SettingsStudioColors.SubCardBg,
              focusedBorderColor = SettingsStudioColors.CyanAccent,
              unfocusedBorderColor = SettingsStudioColors.CardBorder,
              focusedTextColor = SettingsStudioColors.TitleText,
              unfocusedTextColor = SettingsStudioColors.TitleText,
            ),
          modifier = Modifier.weight(1f),
        )
        Surface(
          onClick = { askAdvisor(question.ifBlank { quickPrompts.first() }) },
          shape = RoundedCornerShape(14.dp),
          color = SettingsStudioColors.TealActive,
          modifier = Modifier.size(50.dp).testTag("settings_ai_advisor_btn"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            else Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ارسال سؤال", tint = Color.White, modifier = Modifier.size(20.dp))
          }
        }
      }

      if (answer.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = SettingsStudioColors.SelectedBlueBg,
          border = BorderStroke(1.dp, SettingsStudioColors.CyanAccent.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Text(answer, style = MaterialTheme.typography.bodySmall, color = SettingsStudioColors.TitleText, modifier = Modifier.weight(1f))
            IconButton(onClick = { CloudTtsEngine.speak(context, answer, prefs) }, modifier = Modifier.size(30.dp)) {
              Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsAiAccordionContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  vpnState: VpnMonitorState,
  onRefreshVpn: () -> Unit,
) {
  val context = LocalContext.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  val isSpeaking by CloudTtsEngine.isSpeaking.collectAsStateWithLifecycle()
  val ttsStatus by CloudTtsEngine.statusMessage.collectAsStateWithLifecycle()
  var showVoiceDlcDialog by rememberSaveable { mutableStateOf(false) }

  // Live VPN Status Banner inside AI Card (matching Screenshot 1)
  val vpnAccent =
    when {
      !vpnState.hasBaseInternet && !vpnState.isVpnActive -> Color(0xFFEF4444)
      vpnState.isVpnActive -> Color(0xFF10B981)
      else -> Color(0xFFF59E0B)
    }
  val isDark = com.example.ui.theme.LocalAppVisualConfig.current.isDarkTheme
  val vpnBg =
    when {
      !vpnState.hasBaseInternet && !vpnState.isVpnActive -> if (isDark) Color(0xFF33151B) else Color(0xFFFEF2F2)
      vpnState.isVpnActive -> if (isDark) Color(0xFF0D2E2B) else Color(0xFFECFDF5)
      else -> if (isDark) Color(0xFF2D230E) else Color(0xFFFFFBEB)
    }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = vpnBg,
    border = BorderStroke(1.dp, vpnAccent.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("vpn_status_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
          imageVector =
            when {
              !vpnState.hasBaseInternet -> Icons.Rounded.WifiOff
              vpnState.isVpnActive -> Icons.Rounded.VpnLock
              else -> Icons.Rounded.CloudDone
            },
          contentDescription = null,
          tint = vpnAccent,
          modifier = Modifier.size(22.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text =
              if (isEn) {
                "VPN Status: ${if (vpnState.isVpnActive) "Connected ✓" else "Inactive"}"
              } else {
                "وضعیت VPN: ${if (vpnState.isVpnActive) "متصل ✓" else if (vpnState.hasBaseInternet) "خاموش (اینترنت مستقیم)" else "آفلاین"}"
              },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (vpnState.isVpnActive) Color(0xFF34D399) else Color.White,
          )
          Text(
            text =
              if (isEn) {
                "Transport: ${vpnState.transportLabelEn}"
              } else {
                if (vpnState.isVpnActive) "اتصال VPN فعال است — ارتباط با تمام مدل‌های Google Gemini آماده است."
                else "جمنای با Firebase App Check مستقیم متصل است؛ در صورت محدودیت شبکه از VPN استفاده کنید."
              },
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFCBD5E1),
          )
        }
      }
      IconButton(onClick = onRefreshVpn, modifier = Modifier.size(34.dp)) {
        Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی وضعیت شبکه", tint = vpnAccent, modifier = Modifier.size(18.dp))
      }
    }
  }

  // Google Account Subscription Check + Complete Google Gemini Models Catalog (Free / Plus / Pro / Ultra)
  GoogleAiModelsAndSubscriptionSection(
    selectedModelId = prefs.geminiModel,
    isEn = isEn,
    onSelectModel = appViewModel::setGeminiModel,
  )

  // Thinking Depth (3 equal pills)
  StudioSubLabel(icon = Icons.Rounded.Speed, text = "سرعت و عمق پردازش (Thinking / Reasoning):")
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(
      AiThinkingDepth.FAST to "سریع",
      AiThinkingDepth.BALANCED to "متعادل",
      AiThinkingDepth.DEEP to "عمیق و دقیق",
    ).forEach { (depth, label) ->
      StudioSelectPill(
        label = label,
        selected = prefs.aiThinkingDepth == depth,
        onClick = { appViewModel.setAiThinkingDepth(depth) },
        modifier = Modifier.weight(1f),
      )
    }
  }
  Text(
    text =
      when (prefs.aiThinkingDepth) {
        AiThinkingDepth.FAST -> "پاسخ‌دهی فوری با کمترین مکث (مناسب پرسش‌های سریع میدانی)"
        AiThinkingDepth.BALANCED -> "تعادل بین سرعت پاسخ و تحلیل مهندسی دقیق"
        AiThinkingDepth.DEEP -> "بررسی مرحله‌به‌مرحله و استدلال کامل برای پرسش‌های تخصصی"
      },
    style = MaterialTheme.typography.labelSmall,
    color = SettingsStudioColors.MutedText,
  )

  // Response Length (Amber active highlight matching Screenshot 1!)
  StudioSubLabel(text = "طول و ساختار پاسخ‌های جمنای:")
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(
      AiResponseStyle.CONCISE to "خلاصه و کوتاه",
      AiResponseStyle.BALANCED to "متعادل و روان",
      AiResponseStyle.DETAILED to "کامل و تحلیلی",
    ).forEach { (style, label) ->
      StudioSelectPill(
        label = label,
        selected = prefs.aiResponseStyle == style,
        onClick = { appViewModel.setAiResponseStyle(style) },
        activeBg = SettingsStudioColors.AmberActiveBg,
        activeBorder = SettingsStudioColors.AmberBorder,
        modifier = Modifier.weight(1f),
      )
    }
  }

  // 7 Personas + Live Explanation Box
  StudioSubLabel(text = "تنظیمات لحن صحبت جمنای:")
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    AiPersona.entries.forEach { persona ->
      StudioSelectPill(
        label = if (isEn) persona.titleEn else persona.titleFa,
        selected = prefs.aiPersona == persona,
        onClick = { appViewModel.setAiPersona(persona) },
        activeBg = SettingsStudioColors.SelectedBlueBg,
        activeBorder = SettingsStudioColors.CyanAccent,
        showCheckIcon = true,
      )
    }
  }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = prefs.aiPersona.promptInstruction,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = SettingsStudioColors.CyanAccent,
      )
      Text(
        text = "نمونه لحن: «${prefs.aiPersona.previewFa}»",
        style = MaterialTheme.typography.bodySmall,
        color = SettingsStudioColors.BodyText,
      )
    }
  }

  // Creativity / Temperature Slider
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
    Text("درجه خلاقیت (Temperature):", style = MaterialTheme.typography.labelLarge, color = SettingsStudioColors.BodyText)
    Text(
      text = String.format(Locale.US, "%.2f", prefs.aiTemperature),
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = SettingsStudioColors.CyanAccent,
    )
  }
  Slider(
    value = prefs.aiTemperature,
    onValueChange = appViewModel::setAiTemperature,
    valueRange = 0f..1.5f,
    steps = 14,
    colors =
      SliderDefaults.colors(
        thumbColor = Color(0xFF93C5FD),
        activeTrackColor = SettingsStudioColors.TealActive,
        inactiveTrackColor = SettingsStudioColors.SubCardBg,
      ),
  )
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text("دقیق و محافظه‌کار", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
    Text("خلاق و متنوع", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
  }

  // Nested Built-in Cloud AI TTS Card (exact match to Screenshot 1!)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
          imageVector = if (prefs.ttsEngineMode == TtsEngineMode.OFFLINE) Icons.Rounded.WifiOff else Icons.Rounded.CloudDone,
          contentDescription = null,
          tint = SettingsStudioColors.CyanAccent,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = if (isEn) "Voice Engine (Offline / Online)" else "موتور گوینده صوتی (آفلاین و آنلاین)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.CyanAccent,
          )
          Text(
            text =
              if (prefs.ttsEngineMode == TtsEngineMode.OFFLINE) {
                if (isEn) "Offline mode active — works without internet or VPN" else "حالت آفلاین فعال است — بدون نیاز به اینترنت و فیلترشکن"
              } else {
                if (isEn) "Online Gemini TTS active — auto fallback to offline if disconnected" else "حالت آنلاین جمنای فعال است — در نبود اینترنت خودکار به آفلاین می‌رود"
              },
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
        }
      }

      Text(
        text = if (isEn) "TTS Connection Mode:" else "حالت پخش صدا (تغییر آنلاین ↔ آفلاین):",
        style = MaterialTheme.typography.labelMedium,
        color = SettingsStudioColors.BodyText,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TtsEngineMode.entries.forEach { mode ->
          val selected = prefs.ttsEngineMode == mode
          val modeIcon = if (mode == TtsEngineMode.OFFLINE) Icons.Rounded.WifiOff else Icons.Rounded.CloudDone
          Surface(
            onClick = { appViewModel.setTtsEngineMode(mode) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.CardBg,
            border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder),
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag(if (mode == TtsEngineMode.OFFLINE) "tts_mode_offline_btn" else "tts_mode_online_btn"),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                  Icon(modeIcon, contentDescription = null, tint = if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.MutedText, modifier = Modifier.size(16.dp))
                  Text(
                    if (isEn) mode.titleEn else mode.titleFa,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = SettingsStudioColors.TitleText,
                  )
                }
                if (selected) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(16.dp))
                }
              }
              Text(
                if (isEn) mode.descEn else mode.descFa,
                style = MaterialTheme.typography.labelSmall,
                color = SettingsStudioColors.MutedText,
              )
            }
          }
        }
      }

      Text("زبان و لهجه گوینده:", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TtsLanguageMode.entries.forEach { mode ->
          StudioSelectPill(
            label = if (isEn) mode.titleEn else mode.titleFa,
            selected = prefs.ttsLanguageMode == mode,
            onClick = { appViewModel.setTtsLanguageMode(mode) },
            showCheckIcon = true,
          )
        }
      }
      Text("تلفظ اصیل فارسی معیار حتی روی گوشی‌های بدون TTS فارسی", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)

      OutlinedButton(
        onClick = { showVoiceDlcDialog = true },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SettingsStudioColors.CyanAccent.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SettingsStudioColors.SubCardBg, contentColor = SettingsStudioColors.TitleText),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("open_voice_dlc_btn"),
      ) {
        Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          if (isEn) "Manage Voice Pack DLCs (GitHub)" else "مدیریت و دانلود بسته‌های صوتی فارسی/انگلیسی (DLC گیت‌هاب)",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      Text("جنسیت صدای گوینده:", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TtsVoiceGender.entries.forEach { gender ->
          val selected = prefs.ttsVoiceGender == gender
          val voiceName = CloudTtsEngine.resolveVoiceName(prefs.aiPersona, gender)
          val titleLabel = if (gender == TtsVoiceGender.FEMALE) "زن (صدای بانو)" else "مرد (صدای آقا)"
          val subLabel = if (gender == TtsVoiceGender.FEMALE) "گوینده خانم با صدای گرم ($voiceName)" else "گوینده آقا با صدای رسا ($voiceName)"
          Surface(
            onClick = { appViewModel.setTtsVoiceGender(gender) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.CardBg,
            border = BorderStroke(1.dp, if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder),
            modifier = Modifier.weight(1f),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(titleLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SettingsStudioColors.TitleText)
                if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(16.dp))
              }
              Text(subLabel, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
            }
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("سرعت خواندن متن:", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
        Text("${String.format(Locale.US, "%.2f", prefs.ttsSpeed)}x", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SettingsStudioColors.CyanAccent)
      }
      Slider(
        value = prefs.ttsSpeed,
        onValueChange = appViewModel::setTtsSpeed,
        valueRange = 0.60f..1.75f,
        colors =
          SliderDefaults.colors(
            thumbColor = Color(0xFF93C5FD),
            activeTrackColor = SettingsStudioColors.TealActive,
            inactiveTrackColor = SettingsStudioColors.SwitchUncheckedTrack,
          ),
      )

      // 4 Quick Speech Speed Presets (exact match to Screenshot 1)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
          0.75f to "۰.۷۵× آرام",
          1.00f to "۱.۰× عادی",
          1.25f to "۱.۲۵× تند",
          1.50f to "۱.۵× سریع",
        ).forEach { (presetVal, label) ->
          val isPresetSelected = kotlin.math.abs(prefs.ttsSpeed - presetVal) < 0.06f
          StudioSelectPill(
            label = label,
            selected = isPresetSelected,
            onClick = { appViewModel.setTtsSpeed(presetVal) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Reading Line Mode (2 side-by-side tall cards matching Screenshot 1)
      Text("نحوه خواندن خط‌های متن:", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
          Triple(true, "وقفه بعد از هر خط", "بعد از خواندن هر خط مکث کوتاه می‌کند"),
          Triple(false, "پشت سر هم (پیوسته)", "بدون مکث و پشت سر هم می‌خواند"),
        ).forEach { (pauseFlag, title, desc) ->
          val selected = prefs.ttsPausePerLine == pauseFlag
          Surface(
            onClick = { appViewModel.setTtsPausePerLine(pauseFlag) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) SettingsStudioColors.TealActive.copy(alpha = 0.85f) else SettingsStudioColors.CardBg,
            border = BorderStroke(1.dp, if (selected) SettingsStudioColors.TealBorder else SettingsStudioColors.SubBorder),
            modifier = Modifier.weight(1f).testTag(if (pauseFlag) "tts_pause_switch" else "tts_continuous_option"),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (selected) Color.White else SettingsStudioColors.TitleText)
                if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(16.dp))
              }
              Text(desc, style = MaterialTheme.typography.labelSmall, color = if (selected) Color(0xFFE0F2FE) else SettingsStudioColors.MutedText)
            }
          }
        }
      }

      // Wide Test Voice Button
      val activeVoiceLabel = "${prefs.ttsLanguageMode.titleFa} (${if (prefs.ttsVoiceGender == TtsVoiceGender.FEMALE) "زن" else "مرد"})"
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { CloudTtsEngine.speak(context, prefs.aiPersona.previewFa, prefs) },
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.outlinedButtonColors(containerColor = SettingsStudioColors.SubCardBg, contentColor = SettingsStudioColors.TitleText),
          border = BorderStroke(1.dp, SettingsStudioColors.CyanAccent.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("tts_test_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("تست صدای $activeVoiceLabel", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        if (isSpeaking) {
          OutlinedButton(
            onClick = { CloudTtsEngine.stop() },
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("tts_stop_button"),
          ) {
            Icon(Icons.Rounded.Stop, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("توقف", style = MaterialTheme.typography.labelSmall, color = Color(0xFFEF4444))
          }
        }
      }
      if (ttsStatus.isNotBlank()) {
        Text(ttsStatus, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.CyanAccent)
      }

      StudioToggleRow(
        icon = Icons.Rounded.RecordVoiceOver,
        title = "روخوانی خودکار پاسخ‌های جمنای",
        subtitle = "پس از تکمیل هر پاسخ، متن به‌صورت خودکار با گوینده داخلی خوانده شود.",
        checked = prefs.ttsAutoReadReplies,
        onCheckedChange = appViewModel::setTtsAutoReadReplies,
        testTag = "tts_autoread_switch",
      )

      StudioToggleRow(
        icon = Icons.Rounded.AutoAwesome,
        title = "خوش‌آمدگویی صوتی هوشمند هنگام ورود",
        subtitle = "تبدیل نام انگلیسی و القاب به فارسی و خوش‌آمدگویی هنگام باز کردن برنامه",
        checked = prefs.voiceGreetingEnabled,
        onCheckedChange = appViewModel::setVoiceGreetingEnabled,
        testTag = "voice_greeting_switch",
      )
    }
  }

  // Bottom Reset AI Button inside AI Accordion
  OutlinedButton(
    onClick = {
      appViewModel.resetAiSettings()
      Toast.makeText(context, "تنظیمات هوش مصنوعی به حالت پیش‌فرض برگشت", Toast.LENGTH_SHORT).show()
    },
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    contentPadding = PaddingValues(vertical = 10.dp),
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_ai_defaults_btn"),
  ) {
    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(6.dp))
    Text("بازنشانی تنظیمات هوش مصنوعی به پیش‌فرض", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
  }

  if (showVoiceDlcDialog) {
    VoicePackDlcDialog(onDismiss = { showVoiceDlcDialog = false })
  }
}
