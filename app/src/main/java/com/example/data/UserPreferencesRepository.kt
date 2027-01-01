package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.graphics.GraphicsBenchmarkResult
import com.example.graphics.GraphicsEngineCatalog
import com.example.graphics.GraphicsEngineType
import com.example.graphics.GraphicsPresetCatalog
import com.example.graphics.GraphicsQualityLevel
import com.example.util.LoginValidationUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chadormalu_prefs")

enum class ThemeMode(val labelFa: String, val labelEn: String) {
  SYSTEM("مطابق سیستم", "System"),
  LIGHT("روشن", "Light"),
  DARK("تاریک", "Dark"),
}

enum class AppLanguage(val labelFa: String, val labelEn: String, val isRtl: Boolean) {
  PERSIAN_FORMAL("فارسی رسمی", "Persian (Formal)", true),
  PERSIAN_CASUAL("فارسی خودمونی", "Persian (Casual)", true),
  ENGLISH("English", "English", false),
}

enum class AppColorPalette(
  val titleFa: String,
  val titleEn: String,
  val primaryHex: String,
  val secondaryHex: String,
  val accentHex: String,
) {
  CHADORMALU_IDENTITY("هویت سازمانی چادرملو", "Chadormalu Identity", "#1D5B8C", "#E5A93B", "#2EA8E0"),
  ROYAL_TURQUOISE("فیروزه‌ای سلطنتی", "Royal Turquoise", "#0D9488", "#D97706", "#38BDF8"),
  SPRING_EMERALD("زمرد بهاری", "Spring Emerald", "#10B981", "#F59E0B", "#34D399"),
  SAPPHIRE_LAPIS("لاجوردی یاقوت", "Sapphire Lapis", "#2563EB", "#E11D48", "#60A5FA"),
  ROSE_SAFFRON("رز و زعفران", "Rose & Saffron", "#E11D48", "#F59E0B", "#FB7185"),
  NIGHT_AMETHYST("آمیتیست شب", "Night Amethyst", "#8B5CF6", "#EC4899", "#A78BFA"),
  FOREST_OLIVE("زیتونی جنگلی", "Forest Olive", "#65A30D", "#CA8A04", "#84CC16"),
  CORAL_OCEAN("اقیانوسی مرجانی", "Coral Ocean", "#0284C7", "#F97316", "#38BDF8"),
  DESERT_AMBER("کهربای کویر", "Desert Amber", "#D97706", "#B45309", "#FBBF24"),
  MIDNIGHT_CYBER("سایبر نیمه‌شب", "Midnight Cyber", "#06B6D4", "#D946EF", "#22D3EE"),
  CRIMSON_VELVET("مخمل زرشکی", "Crimson Velvet", "#BE123C", "#FBBF24", "#FB7185"),
  CUSTOM("رنگ دلخواه", "Custom Hex", "#0F766E", "#E5A93B", "#2EA8E0"),
}

enum class AppFontChoice(val titleFa: String, val titleEn: String) {
  VAZIRMATN("وزیرمتن (Vazirmatn)", "Vazirmatn"),
  LALEZAR("لاله‌زار (Lalezar)", "Lalezar"),
  READEX_PRO("ریدکس پرو (Readex Pro)", "Readex Pro"),
  RUBIK("روبیک (Rubik)", "Rubik"),
  NOTO_NASKH("نوتو نسخ (Noto Naskh)", "Noto Naskh"),
  AMIRI("امیری (Amiri)", "Amiri"),
  SYSTEM("فونت پیش‌فرض سیستم", "System Font"),
  CUSTOM_FILE("فونت دلخواه فایل", "Custom Font File"),
}

enum class FontScaleMode(val label: String, val labelEn: String, val scale: Float) {
  SMALL("کوچک", "Small", 0.90f),
  NORMAL("استاندارد", "Normal", 1.0f),
  LARGE("بزرگ", "Large", 1.12f),
  XLARGE("خیلی بزرگ", "Extra Large", 1.22f),
}

enum class CardCornerStyle(val titleFa: String, val titleEn: String, val cornerDp: Int) {
  SHARP("تیز", "Sharp", 8),
  STANDARD("استاندارد", "Standard", 18),
  EXTRA_ROUNDED("خیلی گرد", "Rounded+", 28),
}

enum class AppSpeedPreset(val titleFa: String, val titleEn: String, val durationScale: Float) {
  NORMAL("عادی", "Normal", 1.0f),
  FAST("سریع", "Fast", 0.58f),
  TURBO("توربو", "Turbo", 0.25f),
}

enum class AnimationLevel(val titleFa: String, val titleEn: String) {
  FULL("کامل", "Full"),
  REDUCED("کاهش‌یافته", "Reduced"),
  OFF("خاموش", "Off"),
}

enum class GraphicsQuality(val titleFa: String, val titleEn: String) {
  HIGH("بالا", "High"),
  BALANCED("متعادل", "Balanced"),
  LOW("کم", "Low"),
}

enum class AiProviderType(val titleFa: String, val titleEn: String) {
  GEMINI("Google Gemini (App Check)", "Google Gemini"),
}

enum class AiThinkingDepth(val titleFa: String, val titleEn: String) {
  FAST("سریع", "Fast"),
  BALANCED("متعادل", "Balanced"),
  DEEP("عمیق", "Deep"),
}

enum class AiResponseStyle(val titleFa: String, val titleEn: String) {
  BALANCED("متعادل", "Balanced"),
  CONCISE("کوتاه", "Concise"),
  DETAILED("دقیق و کامل", "Detailed"),
}

enum class AiPersona(
  val titleFa: String,
  val titleEn: String,
  val previewFa: String,
  val promptInstruction: String,
) {
  FORMAL(
    "رسمی",
    "Formal",
    "سلام همکار گرامی؛ گزارش فنی تجهیزات با دقت مهندسی آماده ارائه است.",
    "لحن پاسخ کاملاً رسمی، مهندسی، محترمانه و استاندارد باشد.",
  ),
  CREATIVE(
    "خلاقانه",
    "Creative",
    "بیایید پشت صحنه نیروگاه را مثل یک سمفونی دقیق از بخار، نور خورشید و فولاد ببینیم!",
    "لحن پاسخ خلاقانه، الهام‌بخش، با تشبیهات صنعتی دقیق و جذاب باشد.",
  ),
  EDUCATIONAL(
    "آموزنده",
    "Educational",
    "گام اول: ابتدا عملکرد سیستم را ساده بشناسیم، سپس سراغ پارامترهای کلیدی برویم.",
    "لحن پاسخ آموزشی، ساختاریافته و گام‌به‌گام برای یادگیری سریع باشد.",
  ),
  FUNNY(
    "خنده‌دار",
    "Funny",
    "این توربین گاز از صبح که روشن شده حتی از کتری چای هم پرانرژی‌تر می‌چرخد!",
    "لحن پاسخ با نمک، شوخ‌طبعانه و لبخندآور باشد، بدون کاهش دقت علمی و فنی.",
  ),
  LITTLE_GIRL(
    "دختر کوچولو",
    "Sweet & Playful",
    "سلامم! ببین پنل‌های خورشیدی چقدر ناز آفتابو می‌خورن و برق خوشگل می‌سازن!",
    "لحن پاسخ بسیار شیرین، لطیف، کودکانه-دوستانه، پرانرژی و صمیمی باشد.",
  ),
  LATI(
    "لاتی (مشتی)",
    "Dash Mashti",
    "چاکریم داش مهندس! هر چی از معدن و توربین بخوای با مرام برات ردیف می‌کنم.",
    "لحن پاسخ مشتی، باصفا، خودمونی تهرانی-کلاسیک و رفاقتی باشد همراه با اطلاعات دقیق.",
  ),
  GEN_Z(
    "دهه هشتادی",
    "Gen-Z",
    "وایب نیروگاه خورشیدی امشب خیلی خفنه! دیتاشیتش واقعاً گاده، بریم تو کارش.",
    "لحن پاسخ امروزی و دهه هشتادی با اصطلاحات رایج جوانان و انرژی بالا باشد.",
  ),
}

enum class TtsLanguageMode(val titleFa: String, val titleEn: String, val bcp47: String) {
  AUTO("تشخیص خودکار زبان", "Auto-Detect", "fa-IR"),
  FA_IR("فارسی (fa-IR)", "Persian (fa-IR)", "fa-IR"),
  EN_US("انگلیسی آمریکایی (en-US)", "English (US)", "en-US"),
  EN_GB("انگلیسی بریتانیایی (en-GB)", "English (UK)", "en-GB"),
  EN_IN("انگلیسی هندی (en-IN)", "English (IN)", "en-IN"),
}

enum class TtsEngineMode(
  val titleFa: String,
  val titleEn: String,
  val descFa: String,
  val descEn: String,
) {
  OFFLINE(
    "آفلاین (بدون اینترنت)",
    "Offline (Device TTS)",
    "اجرای محلی با موتور TTS گوشی، بدون نیاز به اینترنت و فیلترشکن",
    "Runs locally on device without internet or VPN",
  ),
  ONLINE(
    "آنلاین (جمنای ابری)",
    "Online (Gemini Cloud)",
    "صدای طبیعی ابری گوگل جمنای (نیازمند اینترنت، با پشتیبان خودکار آفلاین)",
    "Natural cloud Gemini voice (requires internet, auto offline fallback)",
  ),
}

enum class TtsVoiceGender(val titleFa: String, val titleEn: String) {
  FEMALE("صدای خانم", "Female Voice"),
  MALE("صدای آقا", "Male Voice"),
}

enum class UserGender(val titleFa: String, val titleEn: String) {
  UNSPECIFIED("نامشخص", "Unspecified"),
  MALE("آقا", "Male"),
  FEMALE("خانم", "Female"),
}

enum class AvatarCategory(val titleFa: String, val titleEn: String) {
  HERO_3D("قهرمانان سه‌بعدی", "3D Game Heroes"),
  MODERN_3D("آواتارهای مدرن سه‌بعدی", "Modern 3D"),
  CUSTOM_PHOTO("تصویر گالری", "Gallery Photo"),
}

data class UserPreferencesState(
  // Profile & Identity
  val userName: String = "بازدید کننده سازمانی",
  val userSector: String = "",
  val userDepartment: String = "بخش فنی و مهندسی",
  val userRole: String = "بازدید کننده سازمانی",
  val userSecondarySector: String = "",
  val userSecondaryDepartment: String = "",
  val userSecondaryRole: String = "",
  val userGender: UserGender = UserGender.UNSPECIFIED,
  val jalaliBirthDate: String = "",
  val computedAge: Int = 0,
  val avatarCategory: AvatarCategory = AvatarCategory.HERO_3D,
  val avatarId: String = "hero_act_01",
  val customAvatarPath: String = "",
  val avatarIndex: Int = 0,
  val localAccountUsername: String = "",
  val localAccountContact: String = "",
  val isLocalAccountVerified: Boolean = false,
  val playGamesLinked: Boolean = false,
  val prefsLoaded: Boolean = false,
  val loginCompleted: Boolean = false,
  val isGuestMode: Boolean = false,
  val personnelNationalCode: String = "",
  val personnelPhoneNumber: String = "",
  val connectedDevicesJson: String = "",

  // Economy & Progress
  val coins: Int = 120,
  val energy: Int = 15,
  val hearts: Int = 5,
  val coffeeEnergy: Int = 10,
  val energyDrinkExtra: Int = 0,
  val lastCoffeeRecoveryMs: Long = 0L,
  val dailyCoffeeRecoveryDay: String = "",
  val dailyCoffeeRecoveryCount: Int = 0,
  val totalXp: Int = 1650,
  val lastEnergyDayKey: String = "",
  val dailyClaimedCoinDay: String = "",
  val dailyClaimedCoinTiers: Set<String> = emptySet(),
  val claimedGiftCodes: Set<String> = emptySet(),
  val examsAnswered: Int = 0,
  val examsCorrect: Int = 0,
  val dailyChallengeDay: String = "",
  val aiQueriesCount: Int = 0,
  val bookmarkedUnits: Set<String> = emptySet(),
  val visitedUnits: Set<String> = emptySet(),
  val unlockedAchievements: Set<String> = setOf("ach_001", "ach_002"),

  // Appearance & Theme Engine
  val language: AppLanguage = AppLanguage.PERSIAN_FORMAL,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val colorPalette: AppColorPalette = AppColorPalette.CHADORMALU_IDENTITY,
  val customPrimaryHex: String = "#1D5B8C",
  val customSecondaryHex: String = "#E5A93B",
  val fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
  val customFontPath: String = "",
  val customFontDisplayName: String = "",
  val fontScaleMode: FontScaleMode = FontScaleMode.NORMAL,
  val cardCornerStyle: CardCornerStyle = CardCornerStyle.STANDARD,
  val cardFrameStyle: CardFrameStyle = CardFrameStyle.LIGHT_GLASS,
  val highContrastMode: Boolean = false,
  val weatherMode: WeatherEnvironmentMode = WeatherEnvironmentMode.OFF,
  val tiles3dEnabled: Boolean = true,

  // Performance & Battery
  val speedPreset: AppSpeedPreset = AppSpeedPreset.TURBO,
  val animationLevel: AnimationLevel = AnimationLevel.FULL,
  val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
  val graphicsQualityLevel: GraphicsQualityLevel = GraphicsQualityLevel.HIGH,
  val runtimeActiveQualityLevel: GraphicsQualityLevel = GraphicsQualityLevel.HIGH,
  val graphicsEngineType: GraphicsEngineType = GraphicsEngineType.OPENGL,
  val graphicsEngineVariantId: String = GraphicsEngineCatalog.DEFAULT_VARIANT_ID,
  val graphicsManualOverride: Boolean = false,
  val adaptiveQualityEnabled: Boolean = true,
  val benchmarkCompleted: Boolean = false,
  val benchmarkSchemaVersion: Int = 0,
  val unityBenchmarkCompleted: Boolean = false,
  val unityBenchmarkSchemaVersion: Int = 0,
  val benchmarkSource: String = "ANDROID_GLES_DIAGNOSTIC",
  val benchmarkTimestampMs: Long = 0L,
  val benchmarkDurationMs: Long = 0L,
  val benchmarkAvgFps: Float = 0f,
  val benchmarkMedianFrameMs: Float = 0f,
  val benchmarkP95FrameMs: Float = 0f,
  val benchmarkP99FrameMs: Float = 0f,
  val benchmarkFrameVarianceMs: Float = 0f,
  val benchmarkSustainedPacingScore: Float = 0f,
  val benchmarkCpuFrameMs: Float = -1f,
  val benchmarkCpuTimingSource: String = "UNAVAILABLE",
  val benchmarkGpuFrameMs: Float = -1f,
  val benchmarkGpuTimingSource: String = "UNAVAILABLE",
  val benchmarkUsedMemoryMb: Float = 0f,
  val benchmarkSystemRamMb: Int = 0,
  val benchmarkDeviceSummary: String = "",
  val benchmarkRefreshRateHz: Float = 0f,
  val benchmarkPowerSaveMode: Boolean = false,
  val benchmarkRecommendedLevel: GraphicsQualityLevel = GraphicsQualityLevel.MEDIUM,
  val benchmarkThermalStatus: Int = -1,
  val benchmarkGlRenderer: String = "",
  val benchmarkReasonFa: String = "",
  val benchmarkReasonEn: String = "",
  val batterySaver: Boolean = false,

  // Google Gemini AI Studio & Cloud TTS
  val aiEnabled: Boolean = true,
  val aiProvider: AiProviderType = AiProviderType.GEMINI,
  val geminiModel: String = "gemini-4-hydrogen",
  val aiThinkingDepth: AiThinkingDepth = AiThinkingDepth.FAST,
  val aiResponseStyle: AiResponseStyle = AiResponseStyle.BALANCED,
  val aiTemperature: Float = 0.65f,
  val aiPersona: AiPersona = AiPersona.FORMAL,
  val ttsEngineMode: TtsEngineMode = TtsEngineMode.ONLINE,
  val ttsLanguageMode: TtsLanguageMode = TtsLanguageMode.AUTO,
  val ttsVoiceGender: TtsVoiceGender = TtsVoiceGender.FEMALE,
  val ttsSpeed: Float = 1.0f,
  val ttsPausePerLine: Boolean = true,
  val ttsAutoReadReplies: Boolean = false,
  val voiceGreetingEnabled: Boolean = true,

  // Sound, Music & Behavior
  val musicEnabled: Boolean = false,
  val selectedTrackIndex: Int = 0,
  val musicVolume: Float = 0.45f,
  val sfxEnabled: Boolean = true,
  val selectedSfxPackIndex: Int = 0,
  val sfxVolume: Float = 0.70f,
  val hapticsEnabled: Boolean = true,
  val keepScreenOn: Boolean = false,
  val confirmBeforeExit: Boolean = true,
  val showPowerEstimator: Boolean = true,
  val preferHttpForPortals: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val USER_NAME = stringPreferencesKey("user_name")
    val USER_SECTOR = stringPreferencesKey("user_sector")
    val USER_DEPARTMENT = stringPreferencesKey("user_department")
    val USER_ROLE = stringPreferencesKey("user_role")
    val USER_SECONDARY_SECTOR = stringPreferencesKey("user_secondary_sector")
    val USER_SECONDARY_DEPARTMENT = stringPreferencesKey("user_secondary_department")
    val USER_SECONDARY_ROLE = stringPreferencesKey("user_secondary_role")
    val USER_GENDER = stringPreferencesKey("user_gender")
    val JALALI_BIRTH = stringPreferencesKey("jalali_birth")
    val COMPUTED_AGE = intPreferencesKey("computed_age")
    val AVATAR_CATEGORY = stringPreferencesKey("avatar_category")
    val AVATAR_ID = stringPreferencesKey("avatar_id")
    val CUSTOM_AVATAR_PATH = stringPreferencesKey("custom_avatar_path")
    val AVATAR_INDEX = intPreferencesKey("avatar_index")
    val LOCAL_USERNAME = stringPreferencesKey("local_username")
    val LOCAL_CONTACT = stringPreferencesKey("local_contact")
    val LOCAL_VERIFIED = booleanPreferencesKey("local_verified")
    val PLAY_GAMES_LINKED = booleanPreferencesKey("play_games_linked")
    val LOGIN_COMPLETED = booleanPreferencesKey("login_completed")
    val IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
    val PERSONNEL_NATIONAL_CODE = stringPreferencesKey("personnel_national_code")
    val PERSONNEL_PHONE_NUMBER = stringPreferencesKey("personnel_phone_number")
    val CONNECTED_DEVICES_JSON = stringPreferencesKey("connected_devices_json")

    val COINS = intPreferencesKey("coins")
    val ENERGY = intPreferencesKey("energy")
    val HEARTS = intPreferencesKey("hearts")
    val COFFEE_ENERGY = intPreferencesKey("coffee_energy")
    val ENERGY_DRINK_EXTRA = intPreferencesKey("energy_drink_extra")
    val LAST_COFFEE_RECOVERY_MS = longPreferencesKey("last_coffee_recovery_ms")
    val DAILY_COFFEE_DAY = stringPreferencesKey("daily_coffee_day")
    val DAILY_COFFEE_COUNT = intPreferencesKey("daily_coffee_count")
    val TOTAL_XP = intPreferencesKey("total_xp")
    val LAST_ENERGY_DAY = stringPreferencesKey("last_energy_day")
    val DAILY_COIN_DAY = stringPreferencesKey("daily_coin_day")
    val DAILY_COIN_TIERS = stringSetPreferencesKey("daily_coin_tiers")
    val CLAIMED_GIFT_CODES = stringSetPreferencesKey("claimed_gift_codes")
    val EXAMS_ANSWERED = intPreferencesKey("exams_answered")
    val EXAMS_CORRECT = intPreferencesKey("exams_correct")
    val DAILY_CHALLENGE_DAY = stringPreferencesKey("daily_challenge_day")
    val AI_QUERIES_COUNT = intPreferencesKey("ai_queries_count")
    val BOOKMARKED_UNITS = stringSetPreferencesKey("bookmarked_units")
    val VISITED_UNITS = stringSetPreferencesKey("visited_units")
    val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("unlocked_achievements")

    val LANGUAGE = stringPreferencesKey("app_language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val COLOR_PALETTE = stringPreferencesKey("color_palette")
    val CUSTOM_PRIMARY_HEX = stringPreferencesKey("custom_primary_hex")
    val CUSTOM_SECONDARY_HEX = stringPreferencesKey("custom_secondary_hex")
    val FONT_CHOICE = stringPreferencesKey("font_choice")
    val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
    val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
    val FONT_SCALE = stringPreferencesKey("font_scale")
    val CORNER_STYLE = stringPreferencesKey("corner_style")
    val CARD_FRAME_STYLE = stringPreferencesKey("card_frame_style")
    val HIGH_CONTRAST_MODE = booleanPreferencesKey("high_contrast_mode")
    val WEATHER_MODE = stringPreferencesKey("weather_mode")
    val TILES_3D_ENABLED = booleanPreferencesKey("tiles_3d_enabled")

    val SPEED_PRESET = stringPreferencesKey("speed_preset")
    val ANIMATION_LEVEL = stringPreferencesKey("animation_level")
    val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
    val GRAPHICS_QUALITY_LEVEL = stringPreferencesKey("graphics_quality_level")
    val RUNTIME_ACTIVE_QUALITY_LEVEL = stringPreferencesKey("runtime_active_quality_level")
    val GRAPHICS_ENGINE_TYPE = stringPreferencesKey("graphics_engine_type")
    val GRAPHICS_ENGINE_VARIANT_ID = stringPreferencesKey("graphics_engine_variant_id")
    val GRAPHICS_MANUAL_OVERRIDE = booleanPreferencesKey("graphics_manual_override")
    val ADAPTIVE_QUALITY_ENABLED = booleanPreferencesKey("adaptive_quality_enabled")
    val BENCHMARK_COMPLETED = booleanPreferencesKey("benchmark_completed")
    val BENCHMARK_SCHEMA_VERSION = intPreferencesKey("benchmark_schema_version")
    val UNITY_BENCHMARK_COMPLETED = booleanPreferencesKey("unity_benchmark_completed")
    val UNITY_BENCHMARK_SCHEMA_VERSION = intPreferencesKey("unity_benchmark_schema_version")
    val BENCHMARK_SOURCE = stringPreferencesKey("benchmark_source")
    val BENCHMARK_TIMESTAMP_MS = longPreferencesKey("benchmark_timestamp_ms")
    val BENCHMARK_DURATION_MS = longPreferencesKey("benchmark_duration_ms")
    val BENCHMARK_AVG_FPS = floatPreferencesKey("benchmark_avg_fps")
    val BENCHMARK_MEDIAN_MS = floatPreferencesKey("benchmark_median_ms")
    val BENCHMARK_P95_MS = floatPreferencesKey("benchmark_p95_ms")
    val BENCHMARK_P99_MS = floatPreferencesKey("benchmark_p99_ms")
    val BENCHMARK_VARIANCE_MS = floatPreferencesKey("benchmark_variance_ms")
    val BENCHMARK_PACING_SCORE = floatPreferencesKey("benchmark_pacing_score")
    val BENCHMARK_CPU_FRAME_MS = floatPreferencesKey("benchmark_cpu_frame_ms")
    val BENCHMARK_CPU_TIMING_SOURCE = stringPreferencesKey("benchmark_cpu_timing_source")
    val BENCHMARK_GPU_FRAME_MS = floatPreferencesKey("benchmark_gpu_frame_ms")
    val BENCHMARK_GPU_TIMING_SOURCE = stringPreferencesKey("benchmark_gpu_timing_source")
    val BENCHMARK_USED_MEM_MB = floatPreferencesKey("benchmark_used_mem_mb")
    val BENCHMARK_SYSTEM_RAM_MB = intPreferencesKey("benchmark_system_ram_mb")
    val BENCHMARK_DEVICE_SUMMARY = stringPreferencesKey("benchmark_device_summary")
    val BENCHMARK_REFRESH_RATE_HZ = floatPreferencesKey("benchmark_refresh_rate_hz")
    val BENCHMARK_POWER_SAVE_MODE = booleanPreferencesKey("benchmark_power_save_mode")
    val BENCHMARK_RECOMMENDED_LEVEL = stringPreferencesKey("benchmark_recommended_level")
    val BENCHMARK_THERMAL_STATUS = intPreferencesKey("benchmark_thermal_status")
    val BENCHMARK_GL_RENDERER = stringPreferencesKey("benchmark_gl_renderer")
    val BENCHMARK_REASON_FA = stringPreferencesKey("benchmark_reason_fa")
    val BENCHMARK_REASON_EN = stringPreferencesKey("benchmark_reason_en")
    val BATTERY_SAVER = booleanPreferencesKey("battery_saver")

    val AI_ENABLED = booleanPreferencesKey("ai_enabled")
    val AI_PROVIDER = stringPreferencesKey("ai_provider")
    val GEMINI_MODEL = stringPreferencesKey("gemini_model")
    val OPENAI_MODEL = stringPreferencesKey("openai_model")
    val AI_THINKING = stringPreferencesKey("ai_thinking")
    val AI_STYLE = stringPreferencesKey("ai_style")
    val AI_TEMPERATURE = floatPreferencesKey("ai_temperature")
    val AI_PERSONA = stringPreferencesKey("ai_persona")
    val TTS_ENGINE_MODE = stringPreferencesKey("tts_engine_mode")
    val TTS_LANG = stringPreferencesKey("tts_lang")
    val TTS_VOICE_GENDER = stringPreferencesKey("tts_voice_gender")
    val TTS_SPEED = floatPreferencesKey("tts_speed")
    val TTS_PAUSE_LINE = booleanPreferencesKey("tts_pause_line")
    val TTS_AUTO_READ = booleanPreferencesKey("tts_auto_read")
    val VOICE_GREETING = booleanPreferencesKey("voice_greeting")

    val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
    val MUSIC_TRACK = intPreferencesKey("music_track")
    val MUSIC_VOLUME = floatPreferencesKey("music_volume")
    val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
    val SFX_PACK = intPreferencesKey("sfx_pack")
    val SFX_VOLUME = floatPreferencesKey("sfx_volume")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val CONFIRM_EXIT = booleanPreferencesKey("confirm_exit")
    val SHOW_POWER_ESTIMATOR = booleanPreferencesKey("show_power_estimator")
    val PREFER_HTTP_PORTALS = booleanPreferencesKey("prefer_http_portals")
  }

  val preferencesFlow: Flow<UserPreferencesState> =
    context.dataStore.data.map { prefs ->
        val legacyQuality = enumOrDefault(prefs[Keys.GRAPHICS_QUALITY], GraphicsQuality.HIGH)
        val resolvedLevel =
          prefs[Keys.GRAPHICS_QUALITY_LEVEL]?.let { raw ->
            GraphicsQualityLevel.fromStorageName(raw, GraphicsQualityLevel.fromLegacyGraphicsQuality(legacyQuality))
          } ?: GraphicsQualityLevel.fromLegacyGraphicsQuality(legacyQuality)
        val rawNat = prefs[Keys.PERSONNEL_NATIONAL_CODE] ?: ""
        val rawPhone = prefs[Keys.PERSONNEL_PHONE_NUMBER] ?: ""
        val rawRole = prefs[Keys.USER_ROLE] ?: "بازدیدکننده سازمانی"
        val rawDept = prefs[Keys.USER_DEPARTMENT] ?: "بخش فنی و مهندسی"
        val rawSector = prefs[Keys.USER_SECTOR] ?: ""
        val rawSecSector = prefs[Keys.USER_SECONDARY_SECTOR] ?: ""
        val rawSecDept = prefs[Keys.USER_SECONDARY_DEPARTMENT] ?: ""
        val rawSecRole = prefs[Keys.USER_SECONDARY_ROLE] ?: ""
        val verifiedMatch =
          if (rawNat.isNotBlank() && rawPhone.isNotBlank()) {
            LoginValidationUtil.findVerifiedPersonnel(rawNat, rawPhone)
          } else null
        val isLegacyCombinedOwnerRole =
          verifiedMatch != null &&
            rawSecRole.isBlank() &&
            (rawRole.contains("توسعه دهنده") && rawRole.contains("مدیر نیروگاه خورشیدی"))
        val resolvedSector = if (isLegacyCombinedOwnerRole) verifiedMatch.sector else rawSector
        val resolvedDept = if (isLegacyCombinedOwnerRole) verifiedMatch.department else rawDept
        val resolvedRole = if (isLegacyCombinedOwnerRole) verifiedMatch.role else rawRole
        val resolvedSecSector = if (isLegacyCombinedOwnerRole) verifiedMatch.secondarySector else rawSecSector
        val resolvedSecDept = if (isLegacyCombinedOwnerRole) verifiedMatch.secondaryDepartment else rawSecDept
        val resolvedSecRole = if (isLegacyCombinedOwnerRole) verifiedMatch.secondaryRole else rawSecRole

        UserPreferencesState(
          userName = prefs[Keys.USER_NAME] ?: "کاربر مهمان",
          userSector = resolvedSector,
          userDepartment = resolvedDept,
          userRole = resolvedRole,
          userSecondarySector = resolvedSecSector,
          userSecondaryDepartment = resolvedSecDept,
          userSecondaryRole = resolvedSecRole,
          userGender = enumOrDefault(prefs[Keys.USER_GENDER], UserGender.UNSPECIFIED),
          jalaliBirthDate = prefs[Keys.JALALI_BIRTH] ?: "",
          computedAge = prefs[Keys.COMPUTED_AGE] ?: 0,
          avatarCategory = enumOrDefault(prefs[Keys.AVATAR_CATEGORY], AvatarCategory.HERO_3D),
          avatarId = prefs[Keys.AVATAR_ID] ?: "hero_act_01",
          customAvatarPath = prefs[Keys.CUSTOM_AVATAR_PATH] ?: "",
          avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
          localAccountUsername = prefs[Keys.LOCAL_USERNAME] ?: "",
          localAccountContact = prefs[Keys.LOCAL_CONTACT] ?: "",
          isLocalAccountVerified = prefs[Keys.LOCAL_VERIFIED] ?: false,
          playGamesLinked = prefs[Keys.PLAY_GAMES_LINKED] ?: false,
          prefsLoaded = true,
          loginCompleted = prefs[Keys.LOGIN_COMPLETED] ?: false,
          isGuestMode = prefs[Keys.IS_GUEST_MODE] ?: false,
          personnelNationalCode = prefs[Keys.PERSONNEL_NATIONAL_CODE] ?: "",
          personnelPhoneNumber = prefs[Keys.PERSONNEL_PHONE_NUMBER] ?: "",
          connectedDevicesJson = prefs[Keys.CONNECTED_DEVICES_JSON] ?: "",
          coins = prefs[Keys.COINS] ?: 120,
          energy = (prefs[Keys.ENERGY] ?: 15).coerceIn(0, 15),
          hearts = (prefs[Keys.HEARTS] ?: 5).coerceIn(0, 99),
          coffeeEnergy = (prefs[Keys.COFFEE_ENERGY] ?: 10).coerceIn(0, LevelEconomyHelper.MAX_COFFEE),
          energyDrinkExtra = (prefs[Keys.ENERGY_DRINK_EXTRA] ?: 0).coerceIn(0, LevelEconomyHelper.MAX_ENERGY_DRINK_EXTRA),
          lastCoffeeRecoveryMs = prefs[Keys.LAST_COFFEE_RECOVERY_MS] ?: 0L,
          dailyCoffeeRecoveryDay = prefs[Keys.DAILY_COFFEE_DAY] ?: "",
          dailyCoffeeRecoveryCount = prefs[Keys.DAILY_COFFEE_COUNT] ?: 0,
          totalXp = (prefs[Keys.TOTAL_XP] ?: 1650).coerceAtLeast(0),
          lastEnergyDayKey = prefs[Keys.LAST_ENERGY_DAY] ?: "",
          dailyClaimedCoinDay = prefs[Keys.DAILY_COIN_DAY] ?: "",
          dailyClaimedCoinTiers = prefs[Keys.DAILY_COIN_TIERS] ?: emptySet(),
          claimedGiftCodes = prefs[Keys.CLAIMED_GIFT_CODES] ?: emptySet(),
          examsAnswered = prefs[Keys.EXAMS_ANSWERED] ?: 0,
          examsCorrect = prefs[Keys.EXAMS_CORRECT] ?: 0,
          dailyChallengeDay = prefs[Keys.DAILY_CHALLENGE_DAY] ?: "",
          aiQueriesCount = prefs[Keys.AI_QUERIES_COUNT] ?: 0,
          bookmarkedUnits = prefs[Keys.BOOKMARKED_UNITS] ?: emptySet(),
          visitedUnits = prefs[Keys.VISITED_UNITS] ?: emptySet(),
          unlockedAchievements = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: setOf("ach_001", "ach_002"),
          language = enumOrDefault(prefs[Keys.LANGUAGE], AppLanguage.PERSIAN_FORMAL),
          themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.SYSTEM),
          colorPalette = enumOrDefault(prefs[Keys.COLOR_PALETTE], AppColorPalette.CHADORMALU_IDENTITY),
          customPrimaryHex = prefs[Keys.CUSTOM_PRIMARY_HEX] ?: "#1D5B8C",
          customSecondaryHex = prefs[Keys.CUSTOM_SECONDARY_HEX] ?: "#E5A93B",
          fontChoice = enumOrDefault(prefs[Keys.FONT_CHOICE], AppFontChoice.VAZIRMATN),
          customFontPath = prefs[Keys.CUSTOM_FONT_PATH] ?: "",
          customFontDisplayName = prefs[Keys.CUSTOM_FONT_NAME] ?: "",
          fontScaleMode = enumOrDefault(prefs[Keys.FONT_SCALE], FontScaleMode.NORMAL),
          cardCornerStyle = enumOrDefault(prefs[Keys.CORNER_STYLE], CardCornerStyle.STANDARD),
          cardFrameStyle = enumOrDefault(prefs[Keys.CARD_FRAME_STYLE], CardFrameStyle.LIGHT_GLASS),
          highContrastMode = prefs[Keys.HIGH_CONTRAST_MODE] ?: false,
          weatherMode = enumOrDefault(prefs[Keys.WEATHER_MODE], WeatherEnvironmentMode.OFF),
          tiles3dEnabled = prefs[Keys.TILES_3D_ENABLED] ?: true,
          speedPreset = enumOrDefault(prefs[Keys.SPEED_PRESET], AppSpeedPreset.TURBO),
          animationLevel = enumOrDefault(prefs[Keys.ANIMATION_LEVEL], AnimationLevel.FULL),
          graphicsQuality = resolvedLevel.toLegacyGraphicsQuality(),
          graphicsQualityLevel = resolvedLevel,
          runtimeActiveQualityLevel = GraphicsQualityLevel.fromStorageName(
            prefs[Keys.RUNTIME_ACTIVE_QUALITY_LEVEL],
            resolvedLevel,
          ),
          graphicsEngineType = GraphicsEngineType.fromStorageName(prefs[Keys.GRAPHICS_ENGINE_TYPE]),
          graphicsEngineVariantId =
            GraphicsEngineCatalog.findVariant(prefs[Keys.GRAPHICS_ENGINE_VARIANT_ID]).variantId,
          graphicsManualOverride = prefs[Keys.GRAPHICS_MANUAL_OVERRIDE] ?: false,
          adaptiveQualityEnabled = prefs[Keys.ADAPTIVE_QUALITY_ENABLED] ?: true,
          benchmarkCompleted = prefs[Keys.BENCHMARK_COMPLETED] ?: false,
          benchmarkSchemaVersion = prefs[Keys.BENCHMARK_SCHEMA_VERSION] ?: 0,
          unityBenchmarkCompleted = prefs[Keys.UNITY_BENCHMARK_COMPLETED] ?: false,
          unityBenchmarkSchemaVersion = prefs[Keys.UNITY_BENCHMARK_SCHEMA_VERSION] ?: 0,
          benchmarkSource = prefs[Keys.BENCHMARK_SOURCE] ?: "ANDROID_GLES_DIAGNOSTIC",
          benchmarkTimestampMs = prefs[Keys.BENCHMARK_TIMESTAMP_MS] ?: 0L,
          benchmarkDurationMs = prefs[Keys.BENCHMARK_DURATION_MS] ?: 0L,
          benchmarkAvgFps = prefs[Keys.BENCHMARK_AVG_FPS] ?: 0f,
          benchmarkMedianFrameMs = prefs[Keys.BENCHMARK_MEDIAN_MS] ?: 0f,
          benchmarkP95FrameMs = prefs[Keys.BENCHMARK_P95_MS] ?: 0f,
          benchmarkP99FrameMs = prefs[Keys.BENCHMARK_P99_MS] ?: 0f,
          benchmarkFrameVarianceMs = prefs[Keys.BENCHMARK_VARIANCE_MS] ?: 0f,
          benchmarkSustainedPacingScore = prefs[Keys.BENCHMARK_PACING_SCORE] ?: 0f,
          benchmarkCpuFrameMs = prefs[Keys.BENCHMARK_CPU_FRAME_MS] ?: -1f,
          benchmarkCpuTimingSource = prefs[Keys.BENCHMARK_CPU_TIMING_SOURCE] ?: "UNAVAILABLE",
          benchmarkGpuFrameMs = prefs[Keys.BENCHMARK_GPU_FRAME_MS] ?: -1f,
          benchmarkGpuTimingSource = prefs[Keys.BENCHMARK_GPU_TIMING_SOURCE] ?: "UNAVAILABLE",
          benchmarkUsedMemoryMb = prefs[Keys.BENCHMARK_USED_MEM_MB] ?: 0f,
          benchmarkSystemRamMb = prefs[Keys.BENCHMARK_SYSTEM_RAM_MB] ?: 0,
          benchmarkDeviceSummary = prefs[Keys.BENCHMARK_DEVICE_SUMMARY] ?: "",
          benchmarkRefreshRateHz = prefs[Keys.BENCHMARK_REFRESH_RATE_HZ] ?: 0f,
          benchmarkPowerSaveMode = prefs[Keys.BENCHMARK_POWER_SAVE_MODE] ?: false,
          benchmarkRecommendedLevel = GraphicsQualityLevel.fromStorageName(
            prefs[Keys.BENCHMARK_RECOMMENDED_LEVEL],
            GraphicsQualityLevel.MEDIUM,
          ),
          benchmarkThermalStatus = prefs[Keys.BENCHMARK_THERMAL_STATUS] ?: -1,
          benchmarkGlRenderer = prefs[Keys.BENCHMARK_GL_RENDERER] ?: "",
          benchmarkReasonFa = prefs[Keys.BENCHMARK_REASON_FA] ?: "",
          benchmarkReasonEn = prefs[Keys.BENCHMARK_REASON_EN] ?: "",
          batterySaver = prefs[Keys.BATTERY_SAVER] ?: false,
        aiEnabled = prefs[Keys.AI_ENABLED] ?: true,
        aiProvider = enumOrDefault(prefs[Keys.AI_PROVIDER], AiProviderType.GEMINI),
        geminiModel = prefs[Keys.GEMINI_MODEL] ?: "gemini-4-hydrogen",
        aiThinkingDepth = enumOrDefault(prefs[Keys.AI_THINKING], AiThinkingDepth.FAST),
        aiResponseStyle = enumOrDefault(prefs[Keys.AI_STYLE], AiResponseStyle.BALANCED),
        aiTemperature = (prefs[Keys.AI_TEMPERATURE] ?: 0.65f).coerceIn(0f, 1.5f),
        aiPersona = enumOrDefault(prefs[Keys.AI_PERSONA], AiPersona.FORMAL),
        ttsEngineMode = enumOrDefault(prefs[Keys.TTS_ENGINE_MODE], TtsEngineMode.ONLINE),
        ttsLanguageMode = enumOrDefault(prefs[Keys.TTS_LANG], TtsLanguageMode.AUTO),
        ttsVoiceGender = enumOrDefault(prefs[Keys.TTS_VOICE_GENDER], TtsVoiceGender.FEMALE),
        ttsSpeed = (prefs[Keys.TTS_SPEED] ?: 1.0f).coerceIn(0.6f, 1.75f),
        ttsPausePerLine = prefs[Keys.TTS_PAUSE_LINE] ?: true,
        ttsAutoReadReplies = prefs[Keys.TTS_AUTO_READ] ?: false,
        voiceGreetingEnabled = prefs[Keys.VOICE_GREETING] ?: true,
        musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: false,
        selectedTrackIndex = (prefs[Keys.MUSIC_TRACK] ?: 0).coerceIn(0, 19),
        musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
        sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
        selectedSfxPackIndex = (prefs[Keys.SFX_PACK] ?: 0).coerceIn(0, 7),
        sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.70f).coerceIn(0f, 1f),
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
        confirmBeforeExit = prefs[Keys.CONFIRM_EXIT] ?: true,
        showPowerEstimator = prefs[Keys.SHOW_POWER_ESTIMATOR] ?: true,
        preferHttpForPortals = prefs[Keys.PREFER_HTTP_PORTALS] ?: false,
      )
    }

  private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

  suspend fun updateProfile(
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
    val trimmedName = name.trim().ifEmpty { "بازدید کننده سازمانی" }
    val resolvedGender =
      if (gender != UserGender.UNSPECIFIED) gender
      else com.example.util.PersianNameGenderDetector.inferGender(trimmedName)
    context.dataStore.edit { prefs ->
      prefs[Keys.USER_NAME] = trimmedName
      prefs[Keys.USER_SECTOR] = sector.trim()
      prefs[Keys.USER_DEPARTMENT] = department.trim().ifEmpty { "بخش فنی و مهندسی" }
      prefs[Keys.USER_ROLE] = role.trim().ifEmpty { "بازدید کننده سازمانی" }
      prefs[Keys.USER_SECONDARY_SECTOR] = secondarySector.trim()
      prefs[Keys.USER_SECONDARY_DEPARTMENT] = secondaryDepartment.trim()
      prefs[Keys.USER_SECONDARY_ROLE] = secondaryRole.trim()
      prefs[Keys.AVATAR_INDEX] = avatarIndex.coerceIn(0, 5)
      prefs[Keys.USER_GENDER] = resolvedGender.name
      prefs[Keys.JALALI_BIRTH] = jalaliBirthDate
      prefs[Keys.COMPUTED_AGE] = computedAge.coerceIn(0, 120)
    }
  }

  suspend fun updateAvatar(category: AvatarCategory, avatarId: String, customPhotoPath: String = "") {
    context.dataStore.edit { prefs ->
      prefs[Keys.AVATAR_CATEGORY] = category.name
      prefs[Keys.AVATAR_ID] = avatarId
      if (customPhotoPath.isNotBlank()) {
        prefs[Keys.CUSTOM_AVATAR_PATH] = customPhotoPath
      }
      val unlocked = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
      prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlocked + "ach_005"
    }
  }

  suspend fun saveLocalAccount(username: String, contact: String, verified: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LOCAL_USERNAME] = username.trim()
      prefs[Keys.LOCAL_CONTACT] = contact.trim()
      prefs[Keys.LOCAL_VERIFIED] = verified
      if (prefs[Keys.USER_NAME].isNullOrBlank() || prefs[Keys.USER_NAME] == "کاربر مهمان") {
        prefs[Keys.USER_NAME] = username.trim()
      }
      val unlocked = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
      prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlocked + "ach_003"
    }
  }

  suspend fun setPlayGamesLinked(linked: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.PLAY_GAMES_LINKED] = linked
      if (linked) {
        val unlocked = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
        prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlocked + "ach_012"
      }
    }
  }

  suspend fun loginAsPersonnel(nationalCode: String, phoneNumber: String) {
    val normNat = LoginValidationUtil.normalizeDigits(nationalCode)
    val normPhone = LoginValidationUtil.normalizeDigits(phoneNumber)
    val verified = LoginValidationUtil.findVerifiedPersonnel(normNat, normPhone)
    context.dataStore.edit { prefs ->
      prefs[Keys.LOGIN_COMPLETED] = true
      prefs[Keys.IS_GUEST_MODE] = false
      prefs[Keys.PERSONNEL_NATIONAL_CODE] = normNat
      prefs[Keys.PERSONNEL_PHONE_NUMBER] = normPhone
      if (verified != null) {
        prefs[Keys.USER_NAME] = verified.fullName
        prefs[Keys.USER_SECTOR] = verified.sector
        prefs[Keys.USER_ROLE] = verified.role
        prefs[Keys.USER_DEPARTMENT] = verified.department
        prefs[Keys.USER_SECONDARY_SECTOR] = verified.secondarySector
        prefs[Keys.USER_SECONDARY_ROLE] = verified.secondaryRole
        prefs[Keys.USER_SECONDARY_DEPARTMENT] = verified.secondaryDepartment
        val autoGender =
          if (verified.gender != UserGender.UNSPECIFIED) verified.gender
          else com.example.util.PersianNameGenderDetector.inferGender(verified.fullName)
        if (autoGender != UserGender.UNSPECIFIED) {
          prefs[Keys.USER_GENDER] = autoGender.name
        }
      } else {
        prefs[Keys.USER_ROLE] = "پرسنل چادرملو (دسترسی کامل)"
        val currentName = prefs[Keys.USER_NAME]
        if (currentName.isNullOrBlank() || currentName == "کاربر مهمان" || currentName == "بازدید کننده سازمانی") {
          prefs[Keys.USER_NAME] = "همکار پرسنل چادرملو"
        } else {
          val autoGender = com.example.util.PersianNameGenderDetector.inferGender(currentName)
          if (autoGender != UserGender.UNSPECIFIED) {
            prefs[Keys.USER_GENDER] = autoGender.name
          }
        }
      }
    }
  }

  suspend fun loginAsGuest() {
    context.dataStore.edit { prefs ->
      prefs[Keys.LOGIN_COMPLETED] = true
      prefs[Keys.IS_GUEST_MODE] = true
      prefs[Keys.USER_ROLE] = "بازدید کننده سازمانی"
      prefs[Keys.USER_SECTOR] = ""
      prefs[Keys.USER_SECONDARY_SECTOR] = ""
      prefs[Keys.USER_SECONDARY_DEPARTMENT] = ""
      prefs[Keys.USER_SECONDARY_ROLE] = ""
      val currentName = prefs[Keys.USER_NAME]
      if (
        currentName.isNullOrBlank() ||
        currentName == "کاربر مهمان" ||
        currentName == "همکار پرسنل چادرملو" ||
        currentName == "مهندس علی امراللهی"
      ) {
        prefs[Keys.USER_NAME] = "بازدید کننده سازمانی"
        prefs[Keys.USER_DEPARTMENT] = "بازدید کننده سازمانی"
      }
    }
  }

  suspend fun logoutLoginGate() {
    context.dataStore.edit { prefs ->
      prefs[Keys.LOGIN_COMPLETED] = false
    }
  }

  suspend fun saveConnectedDevicesJson(json: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.CONNECTED_DEVICES_JSON] = json
    }
  }

  suspend fun refreshDailyEnergyIfNeeded(dayKey: String) {
    context.dataStore.edit { prefs ->
      val lastDay = prefs[Keys.LAST_ENERGY_DAY] ?: ""
      if (lastDay != dayKey) {
        prefs[Keys.LAST_ENERGY_DAY] = dayKey
        val currentEnergy = prefs[Keys.ENERGY] ?: 15
        prefs[Keys.ENERGY] = (currentEnergy + 5).coerceAtMost(15)
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + 25
      }
    }
  }

  suspend fun consumeEnergyForAi(): Boolean {
    var allowed = true
    context.dataStore.edit { prefs ->
      val currentEnergy = prefs[Keys.ENERGY] ?: 15
      if (currentEnergy > 0) {
        prefs[Keys.ENERGY] = currentEnergy - 1
      } else {
        val currentCoins = prefs[Keys.COINS] ?: 0
        if (currentCoins >= 10) {
          prefs[Keys.COINS] = currentCoins - 10
        } else {
          allowed = true // Keep accessible, award bonus on exploration
        }
      }
      val queries = (prefs[Keys.AI_QUERIES_COUNT] ?: 0) + 1
      prefs[Keys.AI_QUERIES_COUNT] = queries
      val unlocked = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
      if (queries >= 1) prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlocked + "ach_020"
      if (queries >= 5) prefs[Keys.UNLOCKED_ACHIEVEMENTS] = (prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: unlocked) + "ach_021"
    }
    return allowed
  }

  suspend fun buyEnergyRefillWithCoins(): Boolean {
    var purchased = false
    context.dataStore.edit { prefs ->
      val coins = prefs[Keys.COINS] ?: 0
      val energy = prefs[Keys.ENERGY] ?: 15
      if (coins >= 30 && energy < 15) {
        prefs[Keys.COINS] = coins - 30
        prefs[Keys.ENERGY] = (energy + 5).coerceAtMost(15)
        purchased = true
      }
    }
    return purchased
  }

  suspend fun claimDailyCoinPack(tierKey: String, amount: Int, dayKey: String): Boolean {
    var claimed = false
    context.dataStore.edit { prefs ->
      val savedDay = prefs[Keys.DAILY_COIN_DAY] ?: ""
      val currentTiers =
        if (savedDay == dayKey) (prefs[Keys.DAILY_COIN_TIERS] ?: emptySet())
        else emptySet()
      if (tierKey !in currentTiers) {
        prefs[Keys.DAILY_COIN_DAY] = dayKey
        prefs[Keys.DAILY_COIN_TIERS] = currentTiers + tierKey
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + amount
        claimed = true
      }
    }
    return claimed
  }

  suspend fun unlockAchievement(id: String, rewardCoins: Int = 15) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
      if (id !in current) {
        prefs[Keys.UNLOCKED_ACHIEVEMENTS] = current + id
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + rewardCoins
      }
    }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setColorPalette(palette: AppColorPalette) {
    context.dataStore.edit { it[Keys.COLOR_PALETTE] = palette.name }
  }

  suspend fun setCustomHexColors(primaryHex: String, secondaryHex: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.COLOR_PALETTE] = AppColorPalette.CUSTOM.name
      prefs[Keys.CUSTOM_PRIMARY_HEX] = primaryHex
      prefs[Keys.CUSTOM_SECONDARY_HEX] = secondaryHex
    }
  }

  suspend fun setFontChoice(choice: AppFontChoice) {
    context.dataStore.edit { it[Keys.FONT_CHOICE] = choice.name }
  }

  suspend fun setCustomFontFile(path: String, displayName: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.CUSTOM_FONT_PATH] = path
      prefs[Keys.CUSTOM_FONT_NAME] = displayName
      prefs[Keys.FONT_CHOICE] = AppFontChoice.CUSTOM_FILE.name
    }
  }

  suspend fun setFontScaleMode(mode: FontScaleMode) {
    context.dataStore.edit { it[Keys.FONT_SCALE] = mode.name }
  }

  suspend fun tickCoffeeRecovery(nowMs: Long, dayKey: String) {
    context.dataStore.edit { prefs ->
      val savedDay = prefs[Keys.DAILY_COFFEE_DAY] ?: ""
      var recCount = if (savedDay == dayKey) (prefs[Keys.DAILY_COFFEE_COUNT] ?: 0) else 0
      if (savedDay != dayKey) {
        prefs[Keys.DAILY_COFFEE_DAY] = dayKey
        prefs[Keys.DAILY_COFFEE_COUNT] = 0
      }

      var coffee = (prefs[Keys.COFFEE_ENERGY] ?: LevelEconomyHelper.MAX_COFFEE).coerceIn(0, LevelEconomyHelper.MAX_COFFEE)
      if (coffee >= LevelEconomyHelper.MAX_COFFEE) {
        prefs[Keys.LAST_COFFEE_RECOVERY_MS] = 0L
        return@edit
      }

      var lastMs = prefs[Keys.LAST_COFFEE_RECOVERY_MS] ?: 0L
      if (lastMs <= 0L) {
        prefs[Keys.LAST_COFFEE_RECOVERY_MS] = nowMs
        return@edit
      }

      while (coffee < LevelEconomyHelper.MAX_COFFEE) {
        val waitMs = LevelEconomyHelper.nextRecoveryMinutes(recCount) * 60_000L
        if (nowMs - lastMs >= waitMs) {
          lastMs += waitMs
          coffee++
          recCount++
        } else {
          break
        }
      }
      prefs[Keys.COFFEE_ENERGY] = coffee
      prefs[Keys.DAILY_COFFEE_COUNT] = recCount
      prefs[Keys.LAST_COFFEE_RECOVERY_MS] = if (coffee >= LevelEconomyHelper.MAX_COFFEE) 0L else lastMs
      prefs[Keys.ENERGY] = (coffee + (prefs[Keys.ENERGY_DRINK_EXTRA] ?: 0)).coerceIn(0, 15)
    }
  }

  suspend fun buyCoffeeBarWithCoins(nowMs: Long): Boolean {
    var ok = false
    context.dataStore.edit { prefs ->
      val coins = prefs[Keys.COINS] ?: 120
      val coffee = (prefs[Keys.COFFEE_ENERGY] ?: LevelEconomyHelper.MAX_COFFEE).coerceIn(0, LevelEconomyHelper.MAX_COFFEE)
      if (coins >= 10 && coffee < LevelEconomyHelper.MAX_COFFEE) {
        prefs[Keys.COINS] = coins - 10
        val nextCoffee = coffee + 1
        prefs[Keys.COFFEE_ENERGY] = nextCoffee
        prefs[Keys.LAST_COFFEE_RECOVERY_MS] = if (nextCoffee >= LevelEconomyHelper.MAX_COFFEE) 0L else nowMs
        prefs[Keys.ENERGY] = (nextCoffee + (prefs[Keys.ENERGY_DRINK_EXTRA] ?: 0)).coerceIn(0, 15)
        ok = true
      }
    }
    return ok
  }

  suspend fun buyEnergyDrinkWithCoins(): Boolean {
    var ok = false
    context.dataStore.edit { prefs ->
      val coins = prefs[Keys.COINS] ?: 120
      val extra = (prefs[Keys.ENERGY_DRINK_EXTRA] ?: 0).coerceIn(0, LevelEconomyHelper.MAX_ENERGY_DRINK_EXTRA)
      if (coins >= 100 && extra < LevelEconomyHelper.MAX_ENERGY_DRINK_EXTRA) {
        prefs[Keys.COINS] = coins - 100
        val nextExtra = (extra + 15).coerceAtMost(LevelEconomyHelper.MAX_ENERGY_DRINK_EXTRA)
        prefs[Keys.ENERGY_DRINK_EXTRA] = nextExtra
        val coffee = (prefs[Keys.COFFEE_ENERGY] ?: LevelEconomyHelper.MAX_COFFEE).coerceIn(0, LevelEconomyHelper.MAX_COFFEE)
        prefs[Keys.ENERGY] = (coffee + nextExtra).coerceIn(0, 15)
        ok = true
      }
    }
    return ok
  }

  suspend fun buyHeartsWithCoins(heartsCount: Int, coinCost: Int): Boolean {
    var ok = false
    context.dataStore.edit { prefs ->
      val coins = prefs[Keys.COINS] ?: 120
      if (coins >= coinCost) {
        prefs[Keys.COINS] = coins - coinCost
        prefs[Keys.HEARTS] = ((prefs[Keys.HEARTS] ?: 5) + heartsCount).coerceAtMost(99)
        ok = true
      }
    }
    return ok
  }

  /** Awards XP (and optional coins), returning the new level if the user leveled up (and auto-refilling Coffee to 10). */
  suspend fun awardXpAndCoins(xpDelta: Int, coinsDelta: Int): Int? {
    var leveledUpTo: Int? = null
    context.dataStore.edit { prefs ->
      val oldXp = (prefs[Keys.TOTAL_XP] ?: 1650).coerceAtLeast(0)
      val newXp = oldXp + xpDelta.coerceAtLeast(0)
      val oldLevel = LevelEconomyHelper.levelForXp(oldXp)
      val newLevel = LevelEconomyHelper.levelForXp(newXp)
      prefs[Keys.TOTAL_XP] = newXp
      if (coinsDelta != 0) {
        prefs[Keys.COINS] = ((prefs[Keys.COINS] ?: 120) + coinsDelta).coerceAtLeast(0)
      }
      if (newLevel > oldLevel) {
        prefs[Keys.COFFEE_ENERGY] = LevelEconomyHelper.MAX_COFFEE
        prefs[Keys.LAST_COFFEE_RECOVERY_MS] = 0L
        prefs[Keys.ENERGY] = (LevelEconomyHelper.MAX_COFFEE + (prefs[Keys.ENERGY_DRINK_EXTRA] ?: 0)).coerceIn(0, 15)
        leveledUpTo = newLevel
      }
    }
    return leveledUpTo
  }

  suspend fun recordExamAnswer(correct: Boolean, dayKey: String): Int? {
    var leveledUpTo: Int? = null
    context.dataStore.edit { prefs ->
      val answered = (prefs[Keys.EXAMS_ANSWERED] ?: 0) + 1
      val correctCount = (prefs[Keys.EXAMS_CORRECT] ?: 0) + if (correct) 1 else 0
      prefs[Keys.EXAMS_ANSWERED] = answered
      prefs[Keys.EXAMS_CORRECT] = correctCount
      if (correct && (prefs[Keys.DAILY_CHALLENGE_DAY] ?: "") != dayKey) {
        prefs[Keys.DAILY_CHALLENGE_DAY] = dayKey
      }
      val xpGain = if (correct) 45 else 15
      val coinGain = if (correct) 10 else 2
      val oldXp = (prefs[Keys.TOTAL_XP] ?: 1650).coerceAtLeast(0)
      val newXp = oldXp + xpGain
      val oldLevel = LevelEconomyHelper.levelForXp(oldXp)
      val newLevel = LevelEconomyHelper.levelForXp(newXp)
      prefs[Keys.TOTAL_XP] = newXp
      prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + coinGain
      if (newLevel > oldLevel) {
        prefs[Keys.COFFEE_ENERGY] = LevelEconomyHelper.MAX_COFFEE
        prefs[Keys.LAST_COFFEE_RECOVERY_MS] = 0L
        prefs[Keys.ENERGY] = (LevelEconomyHelper.MAX_COFFEE + (prefs[Keys.ENERGY_DRINK_EXTRA] ?: 0)).coerceIn(0, 15)
        leveledUpTo = newLevel
      }
    }
    return leveledUpTo
  }

  suspend fun consumeHeart(): Boolean {
    var ok = false
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.HEARTS] ?: 5
      if (current > 0) {
        prefs[Keys.HEARTS] = current - 1
        ok = true
      }
    }
    return ok
  }

  suspend fun redeemGiftCode(rawCode: String): Pair<GiftCodeReward?, String> {
    val reward = GiftCodeCatalog.findReward(rawCode)
      ?: return null to "کد جایزه نامعتبر است. کد نمونه: new یا SARV38"
    var statusMsg = ""
    var claimedReward: GiftCodeReward? = null
    context.dataStore.edit { prefs ->
      val used = prefs[Keys.CLAIMED_GIFT_CODES] ?: emptySet()
      if (reward.code in used) {
        statusMsg = "این کد جایزه قبلاً روی این دستگاه فعال شده است."
      } else {
        prefs[Keys.CLAIMED_GIFT_CODES] = used + reward.code
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + reward.coins
        prefs[Keys.HEARTS] = ((prefs[Keys.HEARTS] ?: 5) + reward.hearts).coerceAtMost(99)
        val nextCoffee = ((prefs[Keys.COFFEE_ENERGY] ?: 10) + reward.coffee).coerceAtMost(LevelEconomyHelper.MAX_COFFEE)
        prefs[Keys.COFFEE_ENERGY] = nextCoffee
        val oldXp = (prefs[Keys.TOTAL_XP] ?: 1650).coerceAtLeast(0)
        prefs[Keys.TOTAL_XP] = oldXp + reward.xp
        claimedReward = reward
        statusMsg = "${reward.titleFa} با موفقیت فعال شد!"
      }
    }
    return claimedReward to statusMsg
  }

  suspend fun setCardCornerStyle(style: CardCornerStyle) {
    context.dataStore.edit { it[Keys.CORNER_STYLE] = style.name }
  }

  suspend fun setCardFrameStyle(style: CardFrameStyle) {
    context.dataStore.edit { it[Keys.CARD_FRAME_STYLE] = style.name }
  }

  suspend fun setHighContrastMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HIGH_CONTRAST_MODE] = enabled }
  }

  suspend fun setWeatherMode(mode: WeatherEnvironmentMode) {
    context.dataStore.edit { it[Keys.WEATHER_MODE] = mode.name }
  }

  suspend fun setTiles3dEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.TILES_3D_ENABLED] = enabled }
  }

  suspend fun setSpeedPreset(preset: AppSpeedPreset) {
    context.dataStore.edit { it[Keys.SPEED_PRESET] = preset.name }
  }

  suspend fun setAnimationLevel(level: AnimationLevel) {
    context.dataStore.edit { it[Keys.ANIMATION_LEVEL] = level.name }
  }

  suspend fun setGraphicsQuality(quality: GraphicsQuality) {
    val mapped = GraphicsQualityLevel.fromLegacyGraphicsQuality(quality)
    setGraphicsQualityLevel(mapped, isManualOverride = true)
  }

  suspend fun setGraphicsQualityLevel(
    level: GraphicsQualityLevel,
    isManualOverride: Boolean = true,
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.GRAPHICS_QUALITY_LEVEL] = level.name
      prefs[Keys.RUNTIME_ACTIVE_QUALITY_LEVEL] = level.name
      prefs[Keys.GRAPHICS_QUALITY] = level.toLegacyGraphicsQuality().name
      prefs[Keys.GRAPHICS_MANUAL_OVERRIDE] = isManualOverride
    }
  }

  suspend fun setRuntimeActiveQualityLevel(level: GraphicsQualityLevel) {
    context.dataStore.edit { prefs ->
      prefs[Keys.RUNTIME_ACTIVE_QUALITY_LEVEL] = level.name
    }
  }

  suspend fun setGraphicsEngine(engineType: GraphicsEngineType, variantId: String) {
    val safeVariant = GraphicsEngineCatalog.findVariant(variantId)
    val resolvedType = if (safeVariant.engineType == engineType) engineType else safeVariant.engineType
    context.dataStore.edit { prefs ->
      prefs[Keys.GRAPHICS_ENGINE_TYPE] = resolvedType.name
      prefs[Keys.GRAPHICS_ENGINE_VARIANT_ID] = safeVariant.variantId
    }
  }

  suspend fun setAdaptiveQualityEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ADAPTIVE_QUALITY_ENABLED] = enabled
    }
  }

  suspend fun saveBenchmarkResult(
    result: GraphicsBenchmarkResult,
    applyRecommendedIfNoOverride: Boolean = true,
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.BENCHMARK_COMPLETED] = true
      prefs[Keys.BENCHMARK_SCHEMA_VERSION] = result.schemaVersion
      if (result.benchmarkSource == com.example.graphics.BenchmarkSource.UNITY_SCENE && !result.cancelled && !result.failed) {
        prefs[Keys.UNITY_BENCHMARK_COMPLETED] = true
        prefs[Keys.UNITY_BENCHMARK_SCHEMA_VERSION] = com.example.graphics.GraphicsPresetCatalog.UNITY_BENCHMARK_SCHEMA_VERSION
      }
      prefs[Keys.BENCHMARK_SOURCE] = result.benchmarkSource.name
      prefs[Keys.BENCHMARK_TIMESTAMP_MS] = result.timestampMs
      prefs[Keys.BENCHMARK_DURATION_MS] = result.durationMs
      prefs[Keys.BENCHMARK_AVG_FPS] = result.avgFps
      prefs[Keys.BENCHMARK_MEDIAN_MS] = result.medianFrameMs
      prefs[Keys.BENCHMARK_P95_MS] = result.p95FrameMs
      prefs[Keys.BENCHMARK_P99_MS] = result.p99FrameMs
      prefs[Keys.BENCHMARK_VARIANCE_MS] = result.frameVarianceMs
      prefs[Keys.BENCHMARK_PACING_SCORE] = result.sustainedPacingScore
      prefs[Keys.BENCHMARK_CPU_FRAME_MS] = result.cpuFrameMs
      prefs[Keys.BENCHMARK_CPU_TIMING_SOURCE] = result.cpuTimingSource.name
      prefs[Keys.BENCHMARK_GPU_FRAME_MS] = result.gpuFrameMs
      prefs[Keys.BENCHMARK_GPU_TIMING_SOURCE] = result.gpuTimingSource.name
      prefs[Keys.BENCHMARK_USED_MEM_MB] = result.usedMemoryMb
      prefs[Keys.BENCHMARK_SYSTEM_RAM_MB] = result.systemRamMb
      val devSummary = listOf(result.deviceModel, result.androidVersion)
        .filter { it.isNotBlank() }
        .joinToString(" • ")
      prefs[Keys.BENCHMARK_DEVICE_SUMMARY] = devSummary.take(140)
      prefs[Keys.BENCHMARK_REFRESH_RATE_HZ] = result.refreshRateHz
      prefs[Keys.BENCHMARK_POWER_SAVE_MODE] = result.isPowerSaveMode
      prefs[Keys.BENCHMARK_RECOMMENDED_LEVEL] = result.recommendedLevel.name
      prefs[Keys.BENCHMARK_THERMAL_STATUS] = result.thermalStatus
      prefs[Keys.BENCHMARK_GL_RENDERER] = result.glRenderer.take(120)
      prefs[Keys.BENCHMARK_REASON_FA] = result.reasonFa.take(220)
      prefs[Keys.BENCHMARK_REASON_EN] = result.reasonEn.take(220)

      val hasManualOverride = prefs[Keys.GRAPHICS_MANUAL_OVERRIDE] ?: false
      if (applyRecommendedIfNoOverride && !hasManualOverride) {
        prefs[Keys.GRAPHICS_QUALITY_LEVEL] = result.recommendedLevel.name
        prefs[Keys.RUNTIME_ACTIVE_QUALITY_LEVEL] = result.recommendedLevel.name
        prefs[Keys.GRAPHICS_QUALITY] = result.recommendedLevel.toLegacyGraphicsQuality().name
      }
    }
  }

  suspend fun restoreRecommendedGraphics() {
    context.dataStore.edit { prefs ->
      val rec = GraphicsQualityLevel.fromStorageName(
        prefs[Keys.BENCHMARK_RECOMMENDED_LEVEL],
        GraphicsQualityLevel.MEDIUM,
      )
      prefs[Keys.GRAPHICS_QUALITY_LEVEL] = rec.name
      prefs[Keys.RUNTIME_ACTIVE_QUALITY_LEVEL] = rec.name
      prefs[Keys.GRAPHICS_QUALITY] = rec.toLegacyGraphicsQuality().name
      prefs[Keys.GRAPHICS_MANUAL_OVERRIDE] = false
    }
  }

  suspend fun markBenchmarkSkippedForVersion() {
    context.dataStore.edit { prefs ->
      prefs[Keys.BENCHMARK_COMPLETED] = true
      prefs[Keys.BENCHMARK_SCHEMA_VERSION] = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION
      prefs[Keys.BENCHMARK_SOURCE] = com.example.graphics.BenchmarkSource.FALLBACK_UNAVAILABLE.name
      prefs[Keys.BENCHMARK_TIMESTAMP_MS] = System.currentTimeMillis()
      prefs[Keys.BENCHMARK_REASON_FA] = "توسط کاربر رد شد (قابل اجرا از تنظیمات)"
      prefs[Keys.BENCHMARK_REASON_EN] = "Skipped by user (can be re-run in Settings)"
    }
  }

  suspend fun setBatterySaver(enabled: Boolean) {
    context.dataStore.edit { it[Keys.BATTERY_SAVER] = enabled }
  }

  suspend fun setAiEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AI_ENABLED] = enabled }
  }

  suspend fun setAiProvider(provider: AiProviderType) {
    context.dataStore.edit { it[Keys.AI_PROVIDER] = provider.name }
  }

  suspend fun setGeminiModel(model: String) {
    context.dataStore.edit { it[Keys.GEMINI_MODEL] = model }
  }

  suspend fun setAiThinkingDepth(depth: AiThinkingDepth) {
    context.dataStore.edit { it[Keys.AI_THINKING] = depth.name }
  }

  suspend fun setAiResponseStyle(style: AiResponseStyle) {
    context.dataStore.edit { it[Keys.AI_STYLE] = style.name }
  }

  suspend fun setAiTemperature(temp: Float) {
    context.dataStore.edit { it[Keys.AI_TEMPERATURE] = temp.coerceIn(0f, 1.5f) }
  }

  suspend fun setAiPersona(persona: AiPersona) {
    context.dataStore.edit { it[Keys.AI_PERSONA] = persona.name }
  }

  suspend fun setTtsEngineMode(mode: TtsEngineMode) {
    context.dataStore.edit { it[Keys.TTS_ENGINE_MODE] = mode.name }
  }

  suspend fun setTtsLanguageMode(mode: TtsLanguageMode) {
    context.dataStore.edit { it[Keys.TTS_LANG] = mode.name }
  }

  suspend fun setTtsVoiceGender(gender: TtsVoiceGender) {
    context.dataStore.edit { it[Keys.TTS_VOICE_GENDER] = gender.name }
  }

  suspend fun setTtsSpeed(speed: Float) {
    context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.6f, 1.75f) }
  }

  suspend fun setTtsPausePerLine(pause: Boolean) {
    context.dataStore.edit { it[Keys.TTS_PAUSE_LINE] = pause }
  }

  suspend fun setTtsAutoReadReplies(autoRead: Boolean) {
    context.dataStore.edit { it[Keys.TTS_AUTO_READ] = autoRead }
  }

  suspend fun setVoiceGreetingEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.VOICE_GREETING] = enabled }
  }

  suspend fun setMusicEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
  }

  suspend fun setSelectedTrackIndex(index: Int) {
    context.dataStore.edit { it[Keys.MUSIC_TRACK] = index.coerceIn(0, 19) }
  }

  suspend fun setMusicVolume(volume: Float) {
    context.dataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
  }

  suspend fun setSfxEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SFX_ENABLED] = enabled }
  }

  suspend fun setSelectedSfxPackIndex(index: Int) {
    context.dataStore.edit { it[Keys.SFX_PACK] = index.coerceIn(0, 7) }
  }

  suspend fun setSfxVolume(volume: Float) {
    context.dataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun setConfirmBeforeExit(enabled: Boolean) {
    context.dataStore.edit { it[Keys.CONFIRM_EXIT] = enabled }
  }

  suspend fun setShowPowerEstimator(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_POWER_ESTIMATOR] = enabled }
  }

  suspend fun setPreferHttpForPortals(enabled: Boolean) {
    context.dataStore.edit { it[Keys.PREFER_HTTP_PORTALS] = enabled }
  }

  suspend fun toggleBookmark(unitId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKED_UNITS] ?: emptySet()
      val adding = unitId !in current
      prefs[Keys.BOOKMARKED_UNITS] = if (adding) current + unitId else current - unitId
      if (adding) {
        val unlocked = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
        prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlocked + "ach_015"
      }
    }
  }

  suspend fun markUnitVisited(unitId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.VISITED_UNITS] ?: emptySet()
      if (unitId !in current) {
        val updated = current + unitId
        prefs[Keys.VISITED_UNITS] = updated
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 120) + 15
        val unlocked = (prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()).toMutableSet()
        if (updated.isNotEmpty()) unlocked.add("ach_010")
        if (updated.size >= 3) unlocked.add("ach_011")
        if (updated.size >= 5) unlocked.add("ach_014")
        prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlocked
      }
    }
  }

  suspend fun resetAiSettings() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.AI_ENABLED)
      prefs.remove(Keys.AI_PROVIDER)
      prefs.remove(Keys.GEMINI_MODEL)
      prefs.remove(Keys.OPENAI_MODEL)
      prefs.remove(Keys.AI_THINKING)
      prefs.remove(Keys.AI_STYLE)
      prefs.remove(Keys.AI_TEMPERATURE)
      prefs.remove(Keys.AI_PERSONA)
      prefs.remove(Keys.TTS_ENGINE_MODE)
      prefs.remove(Keys.TTS_LANG)
      prefs.remove(Keys.TTS_VOICE_GENDER)
      prefs.remove(Keys.TTS_SPEED)
      prefs.remove(Keys.TTS_PAUSE_LINE)
      prefs.remove(Keys.TTS_AUTO_READ)
      prefs.remove(Keys.VOICE_GREETING)
    }
  }

  suspend fun resetAppearanceAndSound() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.LANGUAGE)
      prefs.remove(Keys.THEME_MODE)
      prefs.remove(Keys.COLOR_PALETTE)
      prefs.remove(Keys.CUSTOM_PRIMARY_HEX)
      prefs.remove(Keys.CUSTOM_SECONDARY_HEX)
      prefs.remove(Keys.FONT_CHOICE)
      prefs.remove(Keys.CUSTOM_FONT_PATH)
      prefs.remove(Keys.CUSTOM_FONT_NAME)
      prefs.remove(Keys.FONT_SCALE)
      prefs.remove(Keys.CORNER_STYLE)
      prefs.remove(Keys.CARD_FRAME_STYLE)
      prefs.remove(Keys.WEATHER_MODE)
      prefs.remove(Keys.TILES_3D_ENABLED)
      prefs.remove(Keys.SPEED_PRESET)
      prefs.remove(Keys.ANIMATION_LEVEL)
      prefs.remove(Keys.GRAPHICS_QUALITY)
      prefs.remove(Keys.GRAPHICS_QUALITY_LEVEL)
      prefs.remove(Keys.GRAPHICS_ENGINE_TYPE)
      prefs.remove(Keys.GRAPHICS_ENGINE_VARIANT_ID)
      prefs.remove(Keys.GRAPHICS_MANUAL_OVERRIDE)
      prefs.remove(Keys.BATTERY_SAVER)
      prefs.remove(Keys.MUSIC_ENABLED)
      prefs.remove(Keys.MUSIC_TRACK)
      prefs.remove(Keys.MUSIC_VOLUME)
      prefs.remove(Keys.SFX_ENABLED)
      prefs.remove(Keys.SFX_PACK)
      prefs.remove(Keys.SFX_VOLUME)
      prefs.remove(Keys.HAPTICS_ENABLED)
      prefs.remove(Keys.KEEP_SCREEN_ON)
      prefs.remove(Keys.CONFIRM_EXIT)
      prefs.remove(Keys.PREFER_HTTP_PORTALS)
    }
  }

  suspend fun resetStatsAndReportCard() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.COINS)
      prefs.remove(Keys.ENERGY)
      prefs.remove(Keys.HEARTS)
      prefs.remove(Keys.COFFEE_ENERGY)
      prefs.remove(Keys.ENERGY_DRINK_EXTRA)
      prefs.remove(Keys.TOTAL_XP)
      prefs.remove(Keys.EXAMS_ANSWERED)
      prefs.remove(Keys.EXAMS_CORRECT)
      prefs.remove(Keys.CLAIMED_GIFT_CODES)
      prefs.remove(Keys.AI_QUERIES_COUNT)
      prefs.remove(Keys.BOOKMARKED_UNITS)
      prefs.remove(Keys.VISITED_UNITS)
      prefs.remove(Keys.UNLOCKED_ACHIEVEMENTS)
    }
  }

  suspend fun resetPreferences() {
    context.dataStore.edit { prefs -> prefs.clear() }
  }
}
