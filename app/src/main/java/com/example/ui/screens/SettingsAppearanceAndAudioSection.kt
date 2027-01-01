package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.BUILT_IN_MUSIC_TRACKS
import com.example.audio.BUILT_IN_SFX_PACKS
import com.example.audio.MusicGenre
import com.example.audio.SfxEventType
import com.example.audio.SoundMusicEngine
import com.example.data.AppColorPalette
import com.example.data.AppFontChoice
import com.example.data.AppLanguage
import com.example.data.CardCornerStyle
import com.example.data.FontScaleMode
import com.example.data.ThemeMode
import com.example.data.UserPreferencesState
import com.example.ui.theme.adaptiveColor
import com.example.ui.theme.parseHexColorOrDefault
import com.example.ui.theme.resolveFontFamily
import com.example.viewmodel.AppViewModel
import kotlin.math.roundToInt

@Composable
internal fun SettingsThemePaletteContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
) {
  val isEn = prefs.language == AppLanguage.ENGLISH
  var customPrimaryInput by rememberSaveable(prefs.customPrimaryHex) { mutableStateOf(prefs.customPrimaryHex) }
  var customSecondaryInput by rememberSaveable(prefs.customSecondaryHex) { mutableStateOf(prefs.customSecondaryHex) }

  StudioSubLabel(text = if (isEn) "Page Brightness Mode:" else "حالت روشنایی صفحه:")
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    ThemeMode.entries.forEach { mode ->
      StudioSelectPill(
        label = if (isEn) mode.labelEn else mode.labelFa,
        selected = prefs.themeMode == mode,
        onClick = { appViewModel.setThemeMode(mode) },
        modifier = Modifier.weight(1f),
        testTag = "theme_mode_${mode.name}",
      )
    }
  }

  StudioToggleRow(
    icon = Icons.Rounded.Contrast,
    title = if (isEn) "High Contrast Mode" else "حالت کنتراست بالا (خوانایی حداکثری)",
    subtitle =
      if (isEn) "Solid high-contrast backgrounds, vivid borders, and crisp black/white text across all themes"
      else "پس‌زمینه کاملاً واضح، کادر پررنگ و متن سفید/مشکی با حداکثر خوانایی در تمام تم‌ها",
    checked = prefs.highContrastMode,
    onCheckedChange = appViewModel::setHighContrastMode,
    testTag = "high_contrast_toggle",
  )

  StudioSubLabel(text = if (isEn) "Color Palettes (11 Presets + Custom Hex):" else "پالت رنگی برنامه (۱۱ تم متنوع شامل هویت سازمانی چادرملو + رنگ دلخواه):")
  val presetPalettes = AppColorPalette.entries.filter { it != AppColorPalette.CUSTOM }
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    presetPalettes.chunked(2).forEach { pair ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { palette ->
          PaletteChoicePill(
            palette = palette,
            selected = prefs.colorPalette == palette,
            customPrimaryHex = prefs.customPrimaryHex,
            customSecondaryHex = prefs.customSecondaryHex,
            isEn = isEn,
            onClick = { appViewModel.setColorPalette(palette) },
            modifier = Modifier.weight(1f),
          )
        }
        if (pair.size == 1) EqualWeightSpacer()
      }
    }
    // Centered full-width Custom Color pill (exact match to Screenshot 1!)
    PaletteChoicePill(
      palette = AppColorPalette.CUSTOM,
      selected = prefs.colorPalette == AppColorPalette.CUSTOM,
      customPrimaryHex = prefs.customPrimaryHex,
      customSecondaryHex = prefs.customSecondaryHex,
      isEn = isEn,
      onClick = { appViewModel.setColorPalette(AppColorPalette.CUSTOM) },
      modifier = Modifier.fillMaxWidth(),
    )
  }

  if (prefs.colorPalette == AppColorPalette.CUSTOM) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = customPrimaryInput,
        onValueChange = { customPrimaryInput = it },
        label = { Text(if (isEn) "Primary Hex" else "کد رنگ اصلی", style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = SettingsStudioColors.TitleText,
            unfocusedTextColor = SettingsStudioColors.TitleText,
            focusedBorderColor = SettingsStudioColors.CyanAccent,
            unfocusedBorderColor = SettingsStudioColors.SubBorder,
          ),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = customSecondaryInput,
        onValueChange = { customSecondaryInput = it },
        label = { Text(if (isEn) "Secondary Hex" else "کد رنگ فرعی", style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = SettingsStudioColors.TitleText,
            unfocusedTextColor = SettingsStudioColors.TitleText,
            focusedBorderColor = SettingsStudioColors.CyanAccent,
            unfocusedBorderColor = SettingsStudioColors.SubBorder,
          ),
        modifier = Modifier.weight(1f),
      )
    }
    Button(
      onClick = { appViewModel.setCustomHexColors(customPrimaryInput, customSecondaryInput) },
      colors = ButtonDefaults.buttonColors(containerColor = SettingsStudioColors.TealActive, contentColor = Color.White),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
    ) {
      Text(if (isEn) "Apply Custom Hex Colors" else "اعمال رنگ دلخواه Hex", fontWeight = FontWeight.Bold)
    }
  }

  StudioSubLabel(icon = Icons.Rounded.RoundedCorner, text = if (isEn) "Card & Button Corner Style:" else "فرم گوشه کارت‌ها و دکمه‌ها:")
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(
      CardCornerStyle.SHARP to (if (isEn) "Sharp" else "تیز و رسمی"),
      CardCornerStyle.STANDARD to (if (isEn) "Standard" else "استاندارد"),
      CardCornerStyle.EXTRA_ROUNDED to (if (isEn) "Soft & Round" else "نرم و گرد"),
    ).forEach { (style, label) ->
      StudioSelectPill(
        label = label,
        selected = prefs.cardCornerStyle == style,
        onClick = { appViewModel.setCardCornerStyle(style) },
        modifier = Modifier.weight(1f),
      )
    }
  }

  SettingsFrameStylePicker(
    selectedStyle = prefs.cardFrameStyle,
    isEn = isEn,
    onSelect = appViewModel::setCardFrameStyle,
  )

  SettingsWeatherEnvironmentPicker(
    selectedWeather = prefs.weatherMode,
    isEn = isEn,
    onSelect = appViewModel::setWeatherMode,
  )
}

@Composable
private fun PaletteChoicePill(
  palette: AppColorPalette,
  selected: Boolean,
  customPrimaryHex: String,
  customSecondaryHex: String,
  isEn: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val c1 = parseHexColorOrDefault(if (palette == AppColorPalette.CUSTOM) customPrimaryHex else palette.primaryHex, Color(0xFF0D9488))
  val c2 = parseHexColorOrDefault(if (palette == AppColorPalette.CUSTOM) customSecondaryHex else palette.secondaryHex, Color(0xFFD97706))

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.SubCardBg,
    border = BorderStroke(if (selected) 1.3.dp else 1.dp, if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
        Box(modifier = Modifier.width(26.dp)) {
          Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(c1).border(1.dp, Color.White, CircleShape))
          Box(modifier = Modifier.offset(x = 10.dp).size(16.dp).clip(CircleShape).background(c2).border(1.dp, Color.White, CircleShape))
        }
        Text(
          text = if (isEn) palette.titleEn else palette.titleFa,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color = SettingsStudioColors.TitleText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (selected) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
internal fun SettingsFontsAndScaleContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
) {
  val context = LocalContext.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  val activeFontFamily = remember(prefs.fontChoice, prefs.customFontPath) {
    resolveFontFamily(prefs.fontChoice, prefs.customFontPath)
  }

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

  // Live Font Preview Card (exact match to Screenshot 1!)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Text(
        text = if (isEn) "Live Font Preview:" else "پیشنمایش زنده فونت انتخابی:",
        style = MaterialTheme.typography.labelSmall,
        color = SettingsStudioColors.MutedText,
      )
      Text(
        text = if (isEn) "Chadormalu CCPP — 492 MW • Block 1 & Block 2" else "نیروگاه سیکل ترکیبی چادرملو — ۴۹۲ مگاوات • بلوک ۱ و ۲ (G11/G12/S1 و G21/G22/S2)",
        fontFamily = activeFontFamily,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = SettingsStudioColors.CyanAccent,
        textAlign = TextAlign.Center,
      )
    }
  }

  StudioSubLabel(text = if (isEn) "Built-in App Fonts:" else "فونت‌های آماده برنامه:")
  val bundledFontSpecs =
    listOf(
      Triple(AppFontChoice.VAZIRMATN, "وزیرمتن", "مدرن، خوانا و رسمی"),
      Triple(AppFontChoice.LALEZAR, "لاله‌زار", "ضخیم، پرانرژی و تیترمحور"),
      Triple(AppFontChoice.READEX_PRO, "ریدکس پرو", "هندسی، مدرن و تمیز"),
      Triple(AppFontChoice.RUBIK, "روبیک", "گرد، نرم و اسپرت"),
      Triple(AppFontChoice.NOTO_NASKH, "نسخ فارسی", "کلاسیک، کتابی و اصیل"),
      Triple(AppFontChoice.AMIRI, "امیری تحریری", "خوشنویسی کلاسیک ایرانی"),
    )

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    bundledFontSpecs.chunked(2).forEach { pair ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { (choice, title, desc) ->
          val selected = prefs.fontChoice == choice
          val itemFont = remember(choice) { resolveFontFamily(choice, "") }
          FontGridCard(
            title = if (isEn) choice.titleEn else title,
            subtitle = desc,
            fontFamily = itemFont,
            selected = selected,
            onClick = { appViewModel.setFontChoice(choice) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Full-width System Font Card (exact match to Screenshot 1!)
    FontGridCard(
      title = if (isEn) "System Default Font" else "فونت گوشی",
      subtitle = "فونت پیش‌فرض سیستم‌عامل",
      fontFamily = FontFamily.Default,
      selected = prefs.fontChoice == AppFontChoice.SYSTEM,
      onClick = { appViewModel.setFontChoice(AppFontChoice.SYSTEM) },
      modifier = Modifier.fillMaxWidth(),
      centerContent = true,
    )

    if (prefs.customFontPath.isNotBlank()) {
      FontGridCard(
        title = prefs.customFontDisplayName.ifBlank { "فونت انتخابی فایل" },
        subtitle = "فونت واردشده از حافظه گوشی",
        fontFamily = resolveFontFamily(AppFontChoice.CUSTOM_FILE, prefs.customFontPath),
        selected = prefs.fontChoice == AppFontChoice.CUSTOM_FILE,
        onClick = { appViewModel.setFontChoice(AppFontChoice.CUSTOM_FILE) },
        modifier = Modifier.fillMaxWidth(),
        centerContent = true,
      )
    }
  }

  StudioSubLabel(text = if (isEn) "Custom Font from Storage:" else "فونت دلخواه از فایل‌منیجر گوشی:")
  Button(
    onClick = { fontLauncher.launch(arrayOf("*/*")) },
    colors = ButtonDefaults.buttonColors(containerColor = SettingsStudioColors.TealActive, contentColor = Color.White),
    border = BorderStroke(1.2.dp, SettingsStudioColors.CyanAccent),
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(vertical = 12.dp),
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("import_custom_font_button"),
  ) {
    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(19.dp))
    Spacer(Modifier.width(8.dp))
    Text(
      text = if (isEn) "Import Custom Font (.ttf / .otf)" else "انتخاب فونت از فایل‌منیجر (.ttf / .otf)",
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
    )
  }
  Text(
    text = "فایل‌های TTF و OTF مستقیماً از حافظه گوشی بدون نیاز به دسترسی اضافه وارد برنامه می‌شوند.",
    style = MaterialTheme.typography.labelSmall,
    color = SettingsStudioColors.MutedText,
  )

  StudioSubLabel(icon = Icons.Rounded.FormatSize, text = if (isEn) "Text Size:" else "اندازه نوشته‌ها:")
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    listOf(
      FontScaleMode.SMALL to "کوچک",
      FontScaleMode.NORMAL to "عادی",
      FontScaleMode.LARGE to "بزرگ",
      FontScaleMode.XLARGE to "خیلی بزرگ",
    ).forEach { (mode, label) ->
      StudioSelectPill(
        label = if (isEn) mode.labelEn else label,
        selected = prefs.fontScaleMode == mode,
        onClick = { appViewModel.setFontScaleMode(mode) },
        modifier = Modifier.weight(1f),
        testTag = "font_scale_${mode.name}",
      )
    }
  }
}

@Composable
private fun FontGridCard(
  title: String,
  subtitle: String,
  fontFamily: FontFamily,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  centerContent: Boolean = false,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.SubCardBg,
    border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalAlignment = if (centerContent) Alignment.CenterHorizontally else Alignment.Start,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = title,
          fontFamily = fontFamily,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = SettingsStudioColors.TitleText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (selected) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(16.dp))
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = SettingsStudioColors.MutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsAudioAndHapticsContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
) {
  val isEn = prefs.language == AppLanguage.ENGLISH
  var selectedGenreFilter by rememberSaveable { mutableStateOf<MusicGenre?>(null) }

  val currentTrack = BUILT_IN_MUSIC_TRACKS.getOrNull(prefs.selectedTrackIndex)
  val currentSfxPack = BUILT_IN_SFX_PACKS.getOrNull(prefs.selectedSfxPackIndex)

  StudioToggleRow(
    icon = Icons.Rounded.MusicNote,
    title = if (isEn) "Background Music" else "آهنگ پس‌زمینه",
    subtitle =
      if (prefs.musicEnabled) "فعال • ${if (isEn) currentTrack?.titleEn else currentTrack?.titleFa}"
      else "موسیقی پس‌زمینه خاموش است",
    checked = prefs.musicEnabled,
    onCheckedChange = appViewModel::setMusicEnabled,
    testTag = "music_switch",
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("بلندی صدای موزیک:", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      val musicMuted = !prefs.musicEnabled || prefs.musicVolume <= 0.01f
      Surface(
        onClick = {
          if (musicMuted) {
            appViewModel.setMusicEnabled(true)
            if (prefs.musicVolume <= 0.01f) appViewModel.setMusicVolume(0.45f)
          } else {
            appViewModel.setMusicEnabled(false)
          }
        },
        shape = RoundedCornerShape(50),
        color = if (musicMuted) adaptiveColor(Color(0xFF281620), Color(0xFFFEF2F2)) else adaptiveColor(Color(0xFF0E2D2C), Color(0xFFECFDF5)),
        border = BorderStroke(1.dp, if (musicMuted) Color(0xFFF87171) else Color(0xFF34D399)),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("music_mute_pill"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (musicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = if (musicMuted) "باصدا" else "بی‌صدا",
            tint = if (musicMuted) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = if (musicMuted) "بی‌صدا" else "باصدا",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (musicMuted) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
          )
        }
      }
      Text(
        text = "${(prefs.musicVolume * 100).roundToInt()}٪",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = SettingsStudioColors.CyanAccent,
      )
    }
  }
  Slider(
    value = prefs.musicVolume,
    onValueChange = appViewModel::setMusicVolume,
    colors =
      SliderDefaults.colors(
        thumbColor = Color(0xFF93C5FD),
        activeTrackColor = SettingsStudioColors.TealActive,
        inactiveTrackColor = SettingsStudioColors.SubCardBg,
      ),
  )

  // Genre Pills (matching Screenshot 2: "همه (۲۰)", "ملایم و آرام", ...)
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    StudioSelectPill(
      label = if (isEn) "All (20)" else "همه (${BUILT_IN_MUSIC_TRACKS.size})",
      selected = selectedGenreFilter == null,
      onClick = { selectedGenreFilter = null },
    )
    MusicGenre.entries.forEach { genre ->
      StudioSelectPill(
        label = if (isEn) genre.titleEn else genre.titleFa,
        selected = selectedGenreFilter == genre,
        onClick = { selectedGenreFilter = genre },
      )
    }
  }

  // Track List Box (bounded scrollable cards matching Screenshot 2)
  val displayedTracks =
    if (selectedGenreFilter == null) BUILT_IN_MUSIC_TRACKS
    else BUILT_IN_MUSIC_TRACKS.filter { it.genre == selectedGenreFilter }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.CardBorder),
    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
  ) {
    LazyColumn(
      contentPadding = PaddingValues(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(displayedTracks, key = { it.index }) { track ->
        val isSelected = prefs.selectedTrackIndex == track.index
        Surface(
          onClick = {
            appViewModel.setSelectedTrackIndex(track.index)
            appViewModel.setMusicEnabled(true)
          },
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.CardBg,
          border = BorderStroke(1.dp, if (isSelected) SettingsStudioColors.CyanAccent else SettingsStudioColors.CardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = if (isEn) track.titleEn else track.titleFa,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SettingsStudioColors.TitleText,
              )
              Text(
                text = "${if (isEn) track.genre.titleEn else track.genre.titleFa} • ${track.tempoBpm} BPM",
                style = MaterialTheme.typography.labelSmall,
                color = SettingsStudioColors.MutedText,
              )
            }
            Icon(
              imageVector = if (isSelected && prefs.musicEnabled) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
              contentDescription = "پخش قطعه",
              tint = if (isSelected) SettingsStudioColors.CyanAccent else SettingsStudioColors.MutedText,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }

  // SFX Toggle + Slider + 8 Packs + Quick Preview Chips (exact match to Screenshot 3!)
  StudioToggleRow(
    icon = Icons.AutoMirrored.Rounded.VolumeUp,
    title = if (isEn) "Sound Effects" else "افکت‌های صوتی",
    subtitle = if (prefs.sfxEnabled) "${if (isEn) currentSfxPack?.titleEn else currentSfxPack?.titleFa}" else "افکت‌های صوتی بی‌صدا هستند",
    checked = prefs.sfxEnabled,
    onCheckedChange = appViewModel::setSfxEnabled,
    testTag = "sfx_switch",
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("بلندی افکت‌های صوتی:", style = MaterialTheme.typography.labelMedium, color = SettingsStudioColors.BodyText)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      val sfxMuted = !prefs.sfxEnabled || prefs.sfxVolume <= 0.01f
      Surface(
        onClick = {
          if (sfxMuted) {
            appViewModel.setSfxEnabled(true)
            if (prefs.sfxVolume <= 0.01f) appViewModel.setSfxVolume(0.70f)
          } else {
            appViewModel.setSfxEnabled(false)
          }
        },
        shape = RoundedCornerShape(50),
        color = if (sfxMuted) adaptiveColor(Color(0xFF281620), Color(0xFFFEF2F2)) else adaptiveColor(Color(0xFF0E2D2C), Color(0xFFECFDF5)),
        border = BorderStroke(1.dp, if (sfxMuted) Color(0xFFF87171) else Color(0xFF34D399)),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("sfx_mute_pill"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (sfxMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = if (sfxMuted) "باصدا" else "بی‌صدا",
            tint = if (sfxMuted) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = if (sfxMuted) "بی‌صدا" else "باصدا",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (sfxMuted) Color(0xFFFCA5A5) else Color(0xFF6EE7B7),
          )
        }
      }
      Text(
        text = "${(prefs.sfxVolume * 100).roundToInt()}٪",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = SettingsStudioColors.CyanAccent,
      )
    }
  }
  Slider(
    value = prefs.sfxVolume,
    onValueChange = appViewModel::setSfxVolume,
    colors =
      SliderDefaults.colors(
        thumbColor = Color(0xFF93C5FD),
        activeTrackColor = SettingsStudioColors.TealActive,
        inactiveTrackColor = SettingsStudioColors.SubCardBg,
      ),
  )

  StudioSubLabel(icon = Icons.Rounded.GraphicEq, text = "بسته افکت‌های صوتی:")
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    BUILT_IN_SFX_PACKS.forEach { pack ->
      StudioSelectPill(
        label = if (isEn) pack.titleEn else pack.titleFa,
        selected = prefs.selectedSfxPackIndex == pack.index,
        onClick = {
          appViewModel.setSelectedSfxPackIndex(pack.index)
          SoundMusicEngine.playSfx(SfxEventType.CLICK, pack.index, true, prefs.sfxVolume)
        },
      )
    }
  }

  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SfxEventType.entries.forEach { sfxEvent ->
      OutlinedButton(
        onClick = { SoundMusicEngine.playSfx(sfxEvent, prefs.selectedSfxPackIndex, true, prefs.sfxVolume) },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SettingsStudioColors.SubCardBg, contentColor = SettingsStudioColors.TitleText),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(sfxEvent.labelFa, style = MaterialTheme.typography.labelSmall)
      }
    }
  }

  StudioToggleRow(
    icon = Icons.Rounded.Vibration,
    title = "بازخورد لمسی (ویبره دکمه‌ها)",
    subtitle = "لرزش ملایم هنگام لمس کاشی‌ها و کنش‌های مهم",
    checked = prefs.hapticsEnabled,
    onCheckedChange = appViewModel::setHapticsEnabled,
    testTag = "haptics_switch",
  )
}
