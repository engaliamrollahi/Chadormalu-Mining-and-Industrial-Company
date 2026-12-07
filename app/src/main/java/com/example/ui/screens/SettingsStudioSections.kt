package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.ai.GEMINI_AVAILABLE_MODELS
import com.example.ai.OPENAI_AVAILABLE_MODELS
import com.example.audio.BUILT_IN_MUSIC_TRACKS
import com.example.audio.BUILT_IN_SFX_PACKS
import com.example.audio.MusicGenre
import com.example.audio.SfxEventType
import com.example.audio.SoundMusicEngine
import com.example.data.AiPersona
import com.example.data.AiProviderType
import com.example.data.AiResponseStyle
import com.example.data.AiThinkingDepth
import com.example.data.AnimationLevel
import com.example.data.AppColorPalette
import com.example.data.AppFontChoice
import com.example.data.AppLanguage
import com.example.data.AppSpeedPreset
import com.example.data.CardCornerStyle
import com.example.data.FontScaleMode
import com.example.data.GraphicsQuality
import com.example.data.ThemeMode
import com.example.data.TtsLanguageMode
import com.example.data.TtsVoiceGender
import com.example.data.UserPreferencesState
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.parseHexColorOrDefault
import com.example.util.AutofillProviderStatus
import com.example.viewmodel.AppViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiStudioSettingsContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH
  val isSpeaking by CloudTtsEngine.isSpeaking.collectAsStateWithLifecycle()
  val ttsStatus by CloudTtsEngine.statusMessage.collectAsStateWithLifecycle()

  var advisorQuestion by rememberSaveable { mutableStateOf("") }
  var advisorAnswer by rememberSaveable { mutableStateOf("") }
  var advisorLoading by rememberSaveable { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SettingsToggleRow(
      icon = Icons.Rounded.AutoAwesome,
      title = if (isEn) "Enable AI Assistant" else "فعال‌سازی موتور هوش مصنوعی",
      subtitle = if (isEn) "Master switch for dual AI & smart summaries" else "روشن/خاموش کردن کل قابلیت‌های هوشمند برنامه",
      checked = prefs.aiEnabled,
      onCheckedChange = appViewModel::setAiEnabled,
      testTag = "ai_master_switch",
    )

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Text(
      text = if (isEn) "AI Provider" else "سرویس‌دهنده هوش مصنوعی (پشتیبانی دوگانه)",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AiProviderType.entries.forEach { provider ->
        FilterChip(
          selected = prefs.aiProvider == provider,
          onClick = { appViewModel.setAiProvider(provider) },
          label = {
            Text(
              text = if (isEn) provider.titleEn else provider.titleFa,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = MaterialTheme.typography.labelSmall,
            )
          },
          modifier = Modifier.weight(1f).testTag("ai_provider_${provider.name}"),
        )
      }
    }

    Text(
      text = if (isEn) "Active Model" else "انتخاب مدل فعال",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    val modelList =
      if (prefs.aiProvider == AiProviderType.GEMINI) GEMINI_AVAILABLE_MODELS else OPENAI_AVAILABLE_MODELS
    val selectedModel =
      if (prefs.aiProvider == AiProviderType.GEMINI) prefs.geminiModel else prefs.openAiModel

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      modelList.forEach { (id, label) ->
        val selected = selectedModel == id
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                if (prefs.aiProvider == AiProviderType.GEMINI) appViewModel.setGeminiModel(id)
                else appViewModel.setOpenAiModel(id)
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Text(text = if (isEn) "Thinking Depth" else "عمق تفکر مدل", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AiThinkingDepth.entries.forEach { depth ->
        FilterChip(
          selected = prefs.aiThinkingDepth == depth,
          onClick = { appViewModel.setAiThinkingDepth(depth) },
          label = { Text(if (isEn) depth.titleEn else depth.titleFa, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    Text(text = if (isEn) "Response Style" else "سبک پاسخ‌گویی", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AiResponseStyle.entries.forEach { style ->
        FilterChip(
          selected = prefs.aiResponseStyle == style,
          onClick = { appViewModel.setAiResponseStyle(style) },
          label = { Text(if (isEn) style.titleEn else style.titleFa, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(text = if (isEn) "Creativity (Temperature)" else "خلاقیت پاسخ (Temperature)", style = MaterialTheme.typography.labelLarge)
      Text(
        text = String.format("%.2f", prefs.aiTemperature),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
    }
    Slider(
      value = prefs.aiTemperature,
      onValueChange = appViewModel::setAiTemperature,
      valueRange = 0f..1.5f,
    )

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Text(
      text = if (isEn) "AI Persona (7 Personalities)" else "شخصیت‌پردازی هوش مصنوعی (۷ لحن با پیش‌نمایش)",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      AiPersona.entries.forEach { persona ->
        FilterChip(
          selected = prefs.aiPersona == persona,
          onClick = { appViewModel.setAiPersona(persona) },
          label = { Text(if (isEn) persona.titleEn else persona.titleFa, style = MaterialTheme.typography.labelSmall) },
        )
      }
    }
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = "«${prefs.aiPersona.previewFa}»",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(12.dp),
      )
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    // Cloud AI TTS Studio
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = ChadormaluAmber)
      Text(
        text = if (isEn) "Built-in Cloud AI TTS (No device TTS pack needed)" else "گوینده صوتی داخلی (Cloud AI TTS مستقل از گوشی)",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      TtsLanguageMode.entries.forEach { mode ->
        FilterChip(
          selected = prefs.ttsLanguageMode == mode,
          onClick = { appViewModel.setTtsLanguageMode(mode) },
          label = { Text(if (isEn) mode.titleEn else mode.titleFa, style = MaterialTheme.typography.labelSmall) },
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TtsVoiceGender.entries.forEach { gender ->
        val voiceName = CloudTtsEngine.resolveVoiceName(prefs.aiPersona, gender)
        FilterChip(
          selected = prefs.ttsVoiceGender == gender,
          onClick = { appViewModel.setTtsVoiceGender(gender) },
          label = {
            Text(
              text = "${if (isEn) gender.titleEn else gender.titleFa} ($voiceName)",
              style = MaterialTheme.typography.labelSmall,
            )
          },
          modifier = Modifier.weight(1f),
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(text = if (isEn) "Speech Speed" else "سرعت گوینده", style = MaterialTheme.typography.labelLarge)
      Text(
        text = "${String.format("%.2f", prefs.ttsSpeed)}x",
        style = MaterialTheme.typography.labelLarge,
        color = ChadormaluAmber,
        fontWeight = FontWeight.Bold,
      )
    }
    Slider(
      value = prefs.ttsSpeed,
      onValueChange = appViewModel::setTtsSpeed,
      valueRange = 0.60f..1.75f,
    )

    SettingsToggleRow(
      icon = Icons.AutoMirrored.Rounded.VolumeUp,
      title = if (isEn) "Pause Between Lines" else "مکث کوتاه بین خطوط متن‌های طولانی",
      subtitle = if (isEn) "Chunks multi-line answers smoothly without cutting off" else "خواندن ۱۰۰٪ متن‌های بلند به‌صورت قطعه‌ای با پیش‌بارگذاری همزمان",
      checked = prefs.ttsPausePerLine,
      onCheckedChange = appViewModel::setTtsPausePerLine,
      testTag = "tts_pause_switch",
    )
    SettingsToggleRow(
      icon = Icons.Rounded.RecordVoiceOver,
      title = if (isEn) "Auto-Read AI Replies" else "خواندن خودکار پاسخ‌های هوش مصنوعی",
      subtitle = if (isEn) "Speaks responses immediately after completion" else "پخش خودکار صدا بلافاصله پس از تکمیل پاسخ",
      checked = prefs.ttsAutoReadReplies,
      onCheckedChange = appViewModel::setTtsAutoReadReplies,
      testTag = "tts_autoread_switch",
    )
    SettingsToggleRow(
      icon = Icons.Rounded.AutoAwesome,
      title = if (isEn) "Smart Voice Greeting on Launch" else "خوش‌آمدگویی صوتی هوشمند هنگام ورود",
      subtitle = if (isEn) "Converts Google names & titles cleanly to Persian" else "تبدیل نام انگلیسی و القاب به فارسی و خوش‌آمدگویی صوتی",
      checked = prefs.voiceGreetingEnabled,
      onCheckedChange = appViewModel::setVoiceGreetingEnabled,
      testTag = "voice_greeting_switch",
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = {
          CloudTtsEngine.speak(context, prefs.aiPersona.previewFa, prefs)
        },
        modifier = Modifier.weight(1f).testTag("tts_test_button"),
      ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (isEn) "Live Voice Test" else "تست زنده گوینده")
      }
      if (isSpeaking) {
        OutlinedButton(
          onClick = { CloudTtsEngine.stop() },
          modifier = Modifier.testTag("tts_stop_button"),
        ) {
          Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text(if (isEn) "Stop" else "توقف")
        }
      }
    }
    if (ttsStatus.isNotBlank()) {
      Text(text = ttsStatus, style = MaterialTheme.typography.labelSmall, color = MapnaCyan)
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    // Embedded Settings AI Text Advisor
    Text(
      text = if (isEn) "AI Settings Advisor" else "مشاور متنی هوش مصنوعی در تنظیمات",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    OutlinedTextField(
      value = advisorQuestion,
      onValueChange = { advisorQuestion = it },
      label = { Text(if (isEn) "Ask about models, TTS, speed or battery..." else "سؤال درباره مدل، لحن، گوینده یا مصرف باتری...") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    Button(
      onClick = {
        val q = advisorQuestion.trim().ifEmpty { "بهترین تنظیمات مدل و صدا برای گوشی معمولی چیست؟" }
        advisorLoading = true
        scope.launch {
          val res =
            DualAiRepository.generateOneShot(
              prompt = "کاربر داخل صفحه تنظیمات است. وضعیت فعلی: ارائه\u200cدهنده=${prefs.aiProvider.name}، مدل=${if (prefs.aiProvider == AiProviderType.GEMINI) prefs.geminiModel else prefs.openAiModel}، لحن=${prefs.aiPersona.titleFa}، ذخیره باتری=${prefs.batterySaver}. سؤال: $q",
              prefs = prefs,
            )
          advisorAnswer = res.getOrElse { it.localizedMessage ?: "خطا در دریافت مشاوره" }
          advisorLoading = false
        }
      },
      enabled = !advisorLoading,
      modifier = Modifier.fillMaxWidth().testTag("settings_ai_advisor_btn"),
    ) {
      if (advisorLoading) {
        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
      } else {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (isEn) "Ask AI Advisor" else "دریافت راهنمایی هوشمند")
      }
    }
    if (advisorAnswer.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(text = advisorAnswer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
      }
    }
  }
}

@Composable
fun ThemeAndPerformanceSettingsContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
) {
  val context = LocalContext.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  var customPrimaryInput by rememberSaveable(prefs.customPrimaryHex) { mutableStateOf(prefs.customPrimaryHex) }
  var customSecondaryInput by rememberSaveable(prefs.customSecondaryHex) { mutableStateOf(prefs.customSecondaryHex) }

  val fontLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        appViewModel.importCustomFontUri(uri) { name ->
          Toast.makeText(
            context,
            if (name != null) "فونت $name با موفقیت اعمال شد" else "فایل فونت معتبر نیست",
            Toast.LENGTH_SHORT,
          ).show()
        }
      }
    }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(text = if (isEn) "Theme Mode" else "حالت روشنایی پوسته", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ThemeMode.entries.forEach { mode ->
        FilterChip(
          selected = prefs.themeMode == mode,
          onClick = { appViewModel.setThemeMode(mode) },
          label = { Text(if (isEn) mode.labelEn else mode.labelFa, style = MaterialTheme.typography.labelSmall) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
          modifier = Modifier.weight(1f).testTag("theme_mode_${mode.name}"),
        )
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Text(text = if (isEn) "10+1 Color Palettes" else "۱۱ پالت رنگی (۱۰ آماده + رنگ دلخواه Hex)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
      items(AppColorPalette.entries) { palette ->
        val selected = prefs.colorPalette == palette
        val c1 = parseHexColorOrDefault(if (palette == AppColorPalette.CUSTOM) prefs.customPrimaryHex else palette.primaryHex, MaterialTheme.colorScheme.primary)
        val c2 = parseHexColorOrDefault(if (palette == AppColorPalette.CUSTOM) prefs.customSecondaryHex else palette.secondaryHex, MaterialTheme.colorScheme.secondary)
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (selected) c1.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c1 else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
          modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { appViewModel.setColorPalette(palette) },
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(c1).border(1.dp, Color.White, CircleShape))
              Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(c2).border(1.dp, Color.White, CircleShape))
            }
            Text(text = if (isEn) palette.titleEn else palette.titleFa, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
          }
        }
      }
    }

    if (prefs.colorPalette == AppColorPalette.CUSTOM) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = customPrimaryInput,
          onValueChange = { customPrimaryInput = it },
          label = { Text(if (isEn) "Primary Hex" else "رنگ اصلی Hex") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = customSecondaryInput,
          onValueChange = { customSecondaryInput = it },
          label = { Text(if (isEn) "Secondary Hex" else "رنگ فرعی Hex") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      Button(
        onClick = { appViewModel.setCustomHexColors(customPrimaryInput, customSecondaryInput) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(if (isEn) "Apply Custom Hex Palette" else "اعمال کد رنگ دلخواه")
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Text(text = if (isEn) "Bundled & Custom Fonts" else "فونت برنامه (۶ فونت داخلی + سیستم + فونت دلخواه)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      AppFontChoice.entries.forEach { font ->
        val selected = prefs.fontChoice == font
        val label =
          if (font == AppFontChoice.CUSTOM_FILE && prefs.customFontDisplayName.isNotBlank()) {
            "${if (isEn) font.titleEn else font.titleFa} (${prefs.customFontDisplayName})"
          } else {
            if (isEn) font.titleEn else font.titleFa
          }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                if (font == AppFontChoice.CUSTOM_FILE && prefs.customFontPath.isBlank()) {
                  fontLauncher.launch(arrayOf("*/*"))
                } else {
                  appViewModel.setFontChoice(font)
                }
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
          }
        }
      }
    }
    OutlinedButton(
      onClick = { fontLauncher.launch(arrayOf("*/*")) },
      modifier = Modifier.fillMaxWidth().testTag("import_custom_font_button"),
    ) {
      Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
      Text(if (isEn) "Import Custom .ttf / .otf Font" else "وارد کردن فونت دلخواه (.ttf / .otf) از گوشی")
    }

    Text(text = if (isEn) "Text Scale" else "اندازه نوشته‌ها", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      FontScaleMode.entries.forEach { scale ->
        FilterChip(
          selected = prefs.fontScaleMode == scale,
          onClick = { appViewModel.setFontScaleMode(scale) },
          label = { Text(if (isEn) scale.labelEn else scale.label, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f).testTag("font_scale_${scale.name}"),
        )
      }
    }

    Text(text = if (isEn) "Card Corner Shape" else "شکل گوشه کارت‌ها", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      CardCornerStyle.entries.forEach { corner ->
        FilterChip(
          selected = prefs.cardCornerStyle == corner,
          onClick = { appViewModel.setCardCornerStyle(corner) },
          label = { Text(if (isEn) corner.titleEn else corner.titleFa, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Icon(Icons.Rounded.Speed, contentDescription = null, tint = EmeraldEco)
      Text(text = if (isEn) "Performance & Battery" else "سرعت، انیمیشن و ذخیره باتری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }

    Text(text = if (isEn) "App Speed Preset" else "سرعت اجرای برنامه", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AppSpeedPreset.entries.forEach { speed ->
        FilterChip(
          selected = prefs.speedPreset == speed,
          onClick = { appViewModel.setSpeedPreset(speed) },
          label = { Text(if (isEn) speed.titleEn else speed.titleFa, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    Text(text = if (isEn) "Animation Level" else "سطح انیمیشن‌ها", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AnimationLevel.entries.forEach { level ->
        FilterChip(
          selected = prefs.animationLevel == level,
          onClick = { appViewModel.setAnimationLevel(level) },
          label = { Text(if (isEn) level.titleEn else level.titleFa, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    Text(text = if (isEn) "Graphics Quality" else "کیفیت گرافیک پس‌زمینه", style = MaterialTheme.typography.labelLarge)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      GraphicsQuality.entries.forEach { q ->
        FilterChip(
          selected = prefs.graphicsQuality == q,
          onClick = { appViewModel.setGraphicsQuality(q) },
          label = { Text(if (isEn) q.titleEn else q.titleFa, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    SettingsToggleRow(
      icon = Icons.Rounded.BatterySaver,
      title = if (isEn) "Battery Saver Mode" else "حالت ذخیره باتری",
      subtitle = if (isEn) "Disables geometric backdrop and heavy animations" else "حذف بافت پس‌زمینه و کاهش انیمیشن برای شارژدهی بیشتر",
      checked = prefs.batterySaver,
      onCheckedChange = appViewModel::setBatterySaver,
      testTag = "battery_saver_switch",
    )

    SettingsToggleRow(
      icon = Icons.Rounded.Bolt,
      title = if (isEn) "Power Generation Estimator" else "برآوردگر تولید نیروگاهی",
      subtitle = if (isEn) "Show MW calculator on power plant unit pages" else "نمایش ماشین‌حساب برآورد تولید در صفحه نیروگاه‌ها",
      checked = prefs.showPowerEstimator,
      onCheckedChange = appViewModel::setShowPowerEstimator,
      testTag = "estimator_switch",
    )
  }
}

@Composable
fun SoundAndAudioSettingsContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  autofillStatus: AutofillProviderStatus,
  onOpenAutofill: () -> Unit,
) {
  val isEn = prefs.language == AppLanguage.ENGLISH
  var selectedGenre by rememberSaveable { mutableStateOf(MusicGenre.CALM) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SettingsToggleRow(
      icon = Icons.Rounded.MusicNote,
      title = if (isEn) "Background Music (20 Tracks)" else "موسیقی پس‌زمینه (۲۰ قطعه بدون کپی‌رایت)",
      subtitle = if (isEn) "Synthesized built-in audio across 5 genres" else "پخش داخلی آفلاین در ۵ سبک آرام، شاد، راک، پیانو و سنتی",
      checked = prefs.musicEnabled,
      onCheckedChange = appViewModel::setMusicEnabled,
      testTag = "music_switch",
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(MusicGenre.entries) { genre ->
        FilterChip(
          selected = selectedGenre == genre,
          onClick = { selectedGenre = genre },
          label = { Text(if (isEn) genre.titleEn else genre.titleFa, style = MaterialTheme.typography.labelSmall) },
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      BUILT_IN_MUSIC_TRACKS.filter { it.genre == selectedGenre }.forEach { track ->
        val selected = prefs.selectedTrackIndex == track.index
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                appViewModel.setSelectedTrackIndex(track.index)
                appViewModel.setMusicEnabled(true)
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${track.index + 1}. ${if (isEn) track.titleEn else track.titleFa} • ${track.tempoBpm} BPM",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
            if (selected) Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(text = if (isEn) "Music Volume" else "ولوم موسیقی", style = MaterialTheme.typography.labelLarge)
      Text(text = "${(prefs.musicVolume * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
    Slider(value = prefs.musicVolume, onValueChange = appViewModel::setMusicVolume)

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    SettingsToggleRow(
      icon = Icons.AutoMirrored.Rounded.VolumeUp,
      title = if (isEn) "Interactive SFX (8 Packs)" else "جلوه‌های صوتی لمس و موفقیت (۸ پک)",
      subtitle = if (isEn) "Tap buttons below to preview each sound effect" else "پخش افکت لمس، کلیک، شروع، برد و اخطار",
      checked = prefs.sfxEnabled,
      onCheckedChange = appViewModel::setSfxEnabled,
      testTag = "sfx_switch",
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(BUILT_IN_SFX_PACKS) { pack ->
        FilterChip(
          selected = prefs.selectedSfxPackIndex == pack.index,
          onClick = {
            appViewModel.setSelectedSfxPackIndex(pack.index)
            SoundMusicEngine.playSfx(SfxEventType.CLICK, pack.index, true, prefs.sfxVolume)
          },
          label = { Text(if (isEn) pack.titleEn else pack.titleFa, style = MaterialTheme.typography.labelSmall) },
        )
      }
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(SfxEventType.entries) { sfxEvent ->
        OutlinedButton(
          onClick = {
            SoundMusicEngine.playSfx(sfxEvent, prefs.selectedSfxPackIndex, true, prefs.sfxVolume)
          },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(3.dp))
          Text(sfxEvent.labelFa, style = MaterialTheme.typography.labelSmall)
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(text = if (isEn) "SFX Volume" else "ولوم جلوه‌های صوتی", style = MaterialTheme.typography.labelLarge)
      Text(text = "${(prefs.sfxVolume * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
    Slider(value = prefs.sfxVolume, onValueChange = appViewModel::setSfxVolume)

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    SettingsToggleRow(
      icon = Icons.Rounded.Vibration,
      title = if (isEn) "Haptic Feedback" else "بازخورد لمسی (لرزش)",
      subtitle = if (isEn) "Subtle vibration on cards & action buttons" else "لرزش ملایم هنگام لمس کاشی‌ها و دکمه‌ها",
      checked = prefs.hapticsEnabled,
      onCheckedChange = appViewModel::setHapticsEnabled,
      testTag = "haptics_switch",
    )
    SettingsToggleRow(
      icon = Icons.Rounded.Palette,
      title = if (isEn) "Keep Screen On" else "روشن ماندن صفحه نمایش",
      subtitle = if (isEn) "Prevents screen timeout during field inspections" else "جلوگیری از خاموش شدن صفحه هنگام بازدید میدانی نیروگاه",
      checked = prefs.keepScreenOn,
      onCheckedChange = appViewModel::setKeepScreenOn,
      testTag = "keep_screen_switch",
    )
    SettingsToggleRow(
      icon = Icons.Rounded.AutoAwesome,
      title = if (isEn) "Confirm Before Exit" else "تأیید پیش از خروج از برنامه",
      subtitle = if (isEn) "Shows confirmation prompt on back press from Home" else "نمایش پیام تأیید هنگام زدن دکمه بازگشت در صفحه اصلی",
      checked = prefs.confirmBeforeExit,
      onCheckedChange = appViewModel::setConfirmBeforeExit,
      testTag = "confirm_exit_switch",
    )

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable(enabled = autofillStatus.isSupported, onClick = onOpenAutofill)
          .padding(vertical = 6.dp)
          .testTag("settings_autofill_row"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
          imageVector = Icons.Rounded.Key,
          contentDescription = null,
          tint = if (autofillStatus.isEnabled) EmeraldEco else ChadormaluAmber,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = if (isEn) "Password Autofill (Google / Samsung)" else "اتوفیل گذرواژه (گوگل و سامسونگ)",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = autofillStatus.providerLabel,
            style = MaterialTheme.typography.bodySmall,
            color = if (autofillStatus.isEnabled) EmeraldEco else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (autofillStatus.isSupported) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
      }
    }
  }
}

@Composable
fun SettingsToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
