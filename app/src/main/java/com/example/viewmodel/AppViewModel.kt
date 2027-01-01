package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.AvatarCategory
import com.example.data.CardCornerStyle
import com.example.data.CardFrameStyle
import com.example.data.ConnectedDevicesRepository
import com.example.data.FontScaleMode
import com.example.data.GiftCodeReward
import com.example.data.GraphicsQuality
import com.example.data.ThemeMode
import com.example.data.TtsEngineMode
import com.example.data.TtsLanguageMode
import com.example.data.TtsVoiceGender
import com.example.data.UiCelebrationEvent
import com.example.data.UserGender
import com.example.data.UserPreferencesRepository
import com.example.data.UserPreferencesState
import com.example.data.WeatherEnvironmentMode
import com.example.graphics.GraphicsBenchmarkResult
import com.example.graphics.GraphicsEngineCatalog
import com.example.graphics.GraphicsEngineType
import com.example.graphics.GraphicsQualityLevel
import com.example.util.DeviceTelemetryHelper
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = UserPreferencesRepository(application.applicationContext)

  val uiState: StateFlow<UserPreferencesState> =
    repository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferencesState(),
    )

  private val _celebrations = MutableSharedFlow<UiCelebrationEvent>(extraBufferCapacity = 4)
  val celebrations: SharedFlow<UiCelebrationEvent> = _celebrations.asSharedFlow()

  private val _manualBenchmarkRequest = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val manualBenchmarkRequest: SharedFlow<Unit> = _manualBenchmarkRequest.asSharedFlow()

  init {
    viewModelScope.launch {
      val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
      repository.refreshDailyEnergyIfNeeded(dayKey)
      repository.tickCoffeeRecovery(System.currentTimeMillis(), dayKey)
    }
    viewModelScope.launch {
      while (isActive) {
        delay(15_000L)
        val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        repository.tickCoffeeRecovery(System.currentTimeMillis(), dayKey)
      }
    }
  }

  fun updateProfile(
    name: String,
    department: String,
    role: String,
    avatarIndex: Int,
    gender: UserGender = UserGender.UNSPECIFIED,
    jalaliBirthDate: String = "",
    computedAge: Int = 0,
    sector: String = "",
    secondarySector: String = "",
    secondaryDepartment: String = "",
    secondaryRole: String = "",
  ) {
    viewModelScope.launch {
      repository.updateProfile(
        name = name,
        department = department,
        role = role,
        avatarIndex = avatarIndex,
        gender = gender,
        jalaliBirthDate = jalaliBirthDate,
        computedAge = computedAge,
        sector = sector,
        secondarySector = secondarySector,
        secondaryDepartment = secondaryDepartment,
        secondaryRole = secondaryRole,
      )
    }
  }

  fun updateAvatar(category: AvatarCategory, avatarId: String, customPhotoPath: String = "") {
    viewModelScope.launch { repository.updateAvatar(category, avatarId, customPhotoPath) }
  }

  fun importGalleryAvatar(uri: Uri, onComplete: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val savedPath =
        withContext(Dispatchers.IO) {
          runCatching {
            val ctx = getApplication<Application>()
            val dir = File(ctx.filesDir, "avatars").apply { mkdirs() }
            val dest = File(dir, "avatar_custom_${System.currentTimeMillis()}.jpg")
            ctx.contentResolver.openInputStream(uri)?.use { input ->
              FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 0) dest.absolutePath else ""
          }.getOrDefault("")
        }
      if (savedPath.isNotEmpty()) {
        repository.updateAvatar(AvatarCategory.CUSTOM_PHOTO, "custom_gallery", savedPath)
        onComplete(true)
      } else {
        onComplete(false)
      }
    }
  }

  fun importCustomFontUri(uri: Uri, onComplete: (String?) -> Unit = {}) {
    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          runCatching {
            val ctx = getApplication<Application>()
            val displayName = resolveUriDisplayName(uri) ?: "CustomFont.ttf"
            val ext = if (displayName.lowercase().endsWith(".otf")) "otf" else "ttf"
            val fontsDir = File(ctx.filesDir, "custom_fonts").apply { mkdirs() }
            val dest = File(fontsDir, "imported_font_${System.currentTimeMillis()}.$ext")
            ctx.contentResolver.openInputStream(uri)?.use { input ->
              FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 100) dest.absolutePath to displayName else null
          }.getOrNull()
        }
      if (result != null) {
        repository.setCustomFontFile(result.first, result.second)
        onComplete(result.second)
      } else {
        onComplete(null)
      }
    }
  }

  private fun resolveUriDisplayName(uri: Uri): String? {
    val ctx = getApplication<Application>()
    return runCatching {
      ctx.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
      }
    }.getOrNull()
  }

  fun saveLocalAccount(username: String, contact: String, verified: Boolean) {
    viewModelScope.launch { repository.saveLocalAccount(username, contact, verified) }
  }

  fun setPlayGamesLinked(linked: Boolean) {
    viewModelScope.launch { repository.setPlayGamesLinked(linked) }
  }

  fun loginAsPersonnel(nationalCode: String, phoneNumber: String) {
    viewModelScope.launch {
      repository.loginAsPersonnel(nationalCode, phoneNumber)
      refreshConnectedDevices()
    }
  }

  fun loginAsGuest() {
    viewModelScope.launch {
      repository.loginAsGuest()
      refreshConnectedDevices()
    }
  }

  fun logoutLoginGate() {
    viewModelScope.launch { repository.logoutLoginGate() }
  }

  fun refreshConnectedDevices(onComplete: (String?) -> Unit = {}) {
    viewModelScope.launch {
      val ctx = getApplication<Application>().applicationContext
      val state = uiState.value
      val accountKey =
        if (state.isGuestMode || state.personnelNationalCode.isBlank()) "guest"
        else state.personnelNationalCode
      val accountLabel =
        if (state.isGuestMode) "کاربر مهمان"
        else state.userName.ifBlank { "پرسنل چادرملو" }

      val localCached = ConnectedDevicesRepository.decodeList(state.connectedDevicesJson)
      val existingSelf =
        localCached.firstOrNull {
          it.deviceId == DeviceTelemetryHelper.resolveSafeDeviceIdAndSerial(ctx).first
        }
      val baseline =
        DeviceTelemetryHelper.collectLocalSnapshot(
          context = ctx,
          accountKey = accountKey,
          accountLabel = accountLabel,
          cachedPublicIp = existingSelf?.deviceIp.orEmpty(),
          cachedLocation = existingSelf?.deviceLocation.orEmpty(),
        )
      val initialMerged =
        ConnectedDevicesRepository.mergeDevices(
          localCached = localCached,
          cloudDevices = emptyList(),
          currentDevice = baseline,
          activeAccountKey = accountKey,
        )
      repository.saveConnectedDevicesJson(ConnectedDevicesRepository.encodeList(initialMerged))

      val enriched = DeviceTelemetryHelper.enrichOnlineTelemetry(ctx, baseline)
      val cloudRes = ConnectedDevicesRepository.syncCurrentDeviceWithCloud(ctx, enriched)
      val cloudList = cloudRes.getOrDefault(emptyList())
      val finalMerged =
        ConnectedDevicesRepository.mergeDevices(
          localCached = ConnectedDevicesRepository.decodeList(uiState.value.connectedDevicesJson),
          cloudDevices = cloudList,
          currentDevice = enriched,
          activeAccountKey = accountKey,
        )
      repository.saveConnectedDevicesJson(ConnectedDevicesRepository.encodeList(finalMerged))
      onComplete(cloudRes.exceptionOrNull()?.localizedMessage)
    }
  }

  fun removeConnectedDevice(deviceId: String) {
    viewModelScope.launch {
      val ctx = getApplication<Application>().applicationContext
      val selfId = DeviceTelemetryHelper.resolveSafeDeviceIdAndSerial(ctx).first
      if (deviceId == selfId) return@launch
      val remaining =
        ConnectedDevicesRepository.decodeList(uiState.value.connectedDevicesJson)
          .filterNot { it.deviceId == deviceId }
      repository.saveConnectedDevicesJson(ConnectedDevicesRepository.encodeList(remaining))
      ConnectedDevicesRepository.deleteCloudDevice(ctx, deviceId)
    }
  }

  fun consumeEnergyForAi() {
    viewModelScope.launch { repository.consumeEnergyForAi() }
  }

  fun buyEnergyRefillWithCoins(onResult: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val ok = repository.buyEnergyRefillWithCoins()
      onResult(ok)
    }
  }

  fun claimDailyCoinPack(tierKey: String, amount: Int, onResult: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
      val ok = repository.claimDailyCoinPack(tierKey, amount, dayKey)
      onResult(ok)
    }
  }

  fun unlockAchievement(id: String, rewardCoins: Int = 15) {
    viewModelScope.launch { repository.unlockAchievement(id, rewardCoins) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setColorPalette(palette: AppColorPalette) {
    viewModelScope.launch { repository.setColorPalette(palette) }
  }

  fun setCustomHexColors(primaryHex: String, secondaryHex: String) {
    viewModelScope.launch { repository.setCustomHexColors(primaryHex, secondaryHex) }
  }

  fun setFontChoice(choice: AppFontChoice) {
    viewModelScope.launch { repository.setFontChoice(choice) }
  }

  fun setFontScaleMode(mode: FontScaleMode) {
    viewModelScope.launch { repository.setFontScaleMode(mode) }
  }

  fun setCardCornerStyle(style: CardCornerStyle) {
    viewModelScope.launch { repository.setCardCornerStyle(style) }
  }

  fun setCardFrameStyle(style: CardFrameStyle) {
    viewModelScope.launch { repository.setCardFrameStyle(style) }
  }

  fun setHighContrastMode(enabled: Boolean) {
    viewModelScope.launch { repository.setHighContrastMode(enabled) }
  }

  fun setWeatherMode(mode: WeatherEnvironmentMode) {
    viewModelScope.launch { repository.setWeatherMode(mode) }
  }

  fun setTiles3dEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setTiles3dEnabled(enabled) }
  }

  fun buyCoffeeBar(onResult: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val ok = repository.buyCoffeeBarWithCoins(System.currentTimeMillis())
      onResult(ok)
    }
  }

  fun buyEnergyDrink(onResult: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val ok = repository.buyEnergyDrinkWithCoins()
      onResult(ok)
    }
  }

  fun buyHearts(count: Int, coinCost: Int, onResult: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val ok = repository.buyHeartsWithCoins(count, coinCost)
      onResult(ok)
    }
  }

  fun recordExamAnswer(correct: Boolean) {
    viewModelScope.launch {
      val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
      repository.recordExamAnswer(correct, dayKey)
    }
  }

  fun triggerExamCelebration(title: String) {
    _celebrations.tryEmit(UiCelebrationEvent.ExamMilestone(title))
  }

  fun redeemGiftCode(rawCode: String, onResult: (GiftCodeReward?, String) -> Unit) {
    viewModelScope.launch {
      val (reward, msg) = repository.redeemGiftCode(rawCode)
      if (reward != null) {
        _celebrations.tryEmit(UiCelebrationEvent.GiftClaimed(reward.titleFa, reward.coins, reward.xp))
      }
      onResult(reward, msg)
    }
  }

  fun setSpeedPreset(preset: AppSpeedPreset) {
    viewModelScope.launch { repository.setSpeedPreset(preset) }
  }

  fun setAnimationLevel(level: AnimationLevel) {
    viewModelScope.launch { repository.setAnimationLevel(level) }
  }

  fun setGraphicsQuality(quality: GraphicsQuality) {
    viewModelScope.launch { repository.setGraphicsQuality(quality) }
  }

  fun setGraphicsQualityLevel(level: GraphicsQualityLevel, isManualOverride: Boolean = true) {
    viewModelScope.launch { repository.setGraphicsQualityLevel(level, isManualOverride) }
  }

  fun setGraphicsEngine(engineType: GraphicsEngineType, variantId: String = GraphicsEngineCatalog.defaultVariantFor(engineType).variantId) {
    viewModelScope.launch { repository.setGraphicsEngine(engineType, variantId) }
  }

  fun setRuntimeActiveQualityLevel(level: GraphicsQualityLevel) {
    viewModelScope.launch { repository.setRuntimeActiveQualityLevel(level) }
  }

  fun setAdaptiveQualityEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setAdaptiveQualityEnabled(enabled) }
  }

  fun saveBenchmarkResult(result: GraphicsBenchmarkResult, applyRecommendedIfNoOverride: Boolean = true) {
    viewModelScope.launch { repository.saveBenchmarkResult(result, applyRecommendedIfNoOverride) }
  }

  fun skipFirstLaunchBenchmark() {
    viewModelScope.launch { repository.markBenchmarkSkippedForVersion() }
  }

  fun restoreRecommendedGraphics() {
    viewModelScope.launch { repository.restoreRecommendedGraphics() }
  }

  fun requestBenchmarkRerun() {
    _manualBenchmarkRequest.tryEmit(Unit)
  }

  fun setBatterySaver(enabled: Boolean) {
    viewModelScope.launch { repository.setBatterySaver(enabled) }
  }

  fun setAiEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setAiEnabled(enabled) }
  }

  fun setAiProvider(provider: AiProviderType) {
    viewModelScope.launch { repository.setAiProvider(provider) }
  }

  fun setGeminiModel(model: String) {
    viewModelScope.launch { repository.setGeminiModel(model) }
  }

  fun setAiThinkingDepth(depth: AiThinkingDepth) {
    viewModelScope.launch { repository.setAiThinkingDepth(depth) }
  }

  fun setAiResponseStyle(style: AiResponseStyle) {
    viewModelScope.launch { repository.setAiResponseStyle(style) }
  }

  fun setAiTemperature(temp: Float) {
    viewModelScope.launch { repository.setAiTemperature(temp) }
  }

  fun setAiPersona(persona: AiPersona) {
    viewModelScope.launch { repository.setAiPersona(persona) }
  }

  fun setTtsEngineMode(mode: TtsEngineMode) {
    viewModelScope.launch { repository.setTtsEngineMode(mode) }
  }

  fun setTtsLanguageMode(mode: TtsLanguageMode) {
    viewModelScope.launch { repository.setTtsLanguageMode(mode) }
  }

  fun setTtsVoiceGender(gender: TtsVoiceGender) {
    viewModelScope.launch { repository.setTtsVoiceGender(gender) }
  }

  fun setTtsSpeed(speed: Float) {
    viewModelScope.launch { repository.setTtsSpeed(speed) }
  }

  fun setTtsPausePerLine(pause: Boolean) {
    viewModelScope.launch { repository.setTtsPausePerLine(pause) }
  }

  fun setTtsAutoReadReplies(autoRead: Boolean) {
    viewModelScope.launch { repository.setTtsAutoReadReplies(autoRead) }
  }

  fun setVoiceGreetingEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setVoiceGreetingEnabled(enabled) }
  }

  fun setMusicEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setMusicEnabled(enabled) }
  }

  fun setSelectedTrackIndex(index: Int) {
    viewModelScope.launch { repository.setSelectedTrackIndex(index) }
  }

  fun setMusicVolume(volume: Float) {
    viewModelScope.launch { repository.setMusicVolume(volume) }
  }

  fun setSfxEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setSfxEnabled(enabled) }
  }

  fun setSelectedSfxPackIndex(index: Int) {
    viewModelScope.launch { repository.setSelectedSfxPackIndex(index) }
  }

  fun setSfxVolume(volume: Float) {
    viewModelScope.launch { repository.setSfxVolume(volume) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticsEnabled(enabled) }
  }

  fun setKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenOn(enabled) }
  }

  fun setConfirmBeforeExit(enabled: Boolean) {
    viewModelScope.launch { repository.setConfirmBeforeExit(enabled) }
  }

  fun setShowPowerEstimator(enabled: Boolean) {
    viewModelScope.launch { repository.setShowPowerEstimator(enabled) }
  }

  fun setPreferHttpForPortals(enabled: Boolean) {
    viewModelScope.launch { repository.setPreferHttpForPortals(enabled) }
  }

  fun toggleBookmark(unitId: String) {
    viewModelScope.launch { repository.toggleBookmark(unitId) }
  }

  fun markUnitVisited(unitId: String) {
    viewModelScope.launch { repository.markUnitVisited(unitId) }
  }

  fun resetAiSettings() {
    viewModelScope.launch { repository.resetAiSettings() }
  }

  fun resetAppearanceAndSound() {
    viewModelScope.launch { repository.resetAppearanceAndSound() }
  }

  fun resetStatsAndReportCard() {
    viewModelScope.launch { repository.resetStatsAndReportCard() }
  }

  fun resetPreferences() {
    viewModelScope.launch { repository.resetPreferences() }
  }

  override fun onCleared() {
    super.onCleared()
    SoundMusicEngine.stopMusic()
  }
}
