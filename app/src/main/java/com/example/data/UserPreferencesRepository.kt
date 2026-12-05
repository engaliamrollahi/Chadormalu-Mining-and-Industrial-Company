package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chadormalu_prefs")

enum class ThemeMode(val label: String) {
  SYSTEM("هماهنگ با سیستم"),
  LIGHT("پوسته روشن"),
  DARK("پوسته تاریک"),
}

enum class FontScaleMode(val label: String, val scale: Float) {
  SMALL("کوچک", 0.92f),
  NORMAL("استاندارد", 1.0f),
  LARGE("بزرگ", 1.12f),
}

data class UserPreferencesState(
  val userName: String = "کاربر مهمان",
  val userDepartment: String = "بخش فنی و مهندسی",
  val userRole: String = "بازدیدکننده سازمانی",
  val avatarIndex: Int = 0,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val fontScaleMode: FontScaleMode = FontScaleMode.NORMAL,
  val hapticsEnabled: Boolean = true,
  val showPowerEstimator: Boolean = true,
  val bookmarkedUnits: Set<String> = emptySet(),
  val visitedUnits: Set<String> = emptySet(),
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val USER_NAME = stringPreferencesKey("user_name")
    val USER_DEPARTMENT = stringPreferencesKey("user_department")
    val USER_ROLE = stringPreferencesKey("user_role")
    val AVATAR_INDEX = intPreferencesKey("avatar_index")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val FONT_SCALE = stringPreferencesKey("font_scale")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val SHOW_POWER_ESTIMATOR = booleanPreferencesKey("show_power_estimator")
    val BOOKMARKED_UNITS = stringSetPreferencesKey("bookmarked_units")
    val VISITED_UNITS = stringSetPreferencesKey("visited_units")
  }

  val preferencesFlow: Flow<UserPreferencesState> =
    context.dataStore.data.map { prefs ->
      UserPreferencesState(
        userName = prefs[Keys.USER_NAME] ?: "کاربر مهمان",
        userDepartment = prefs[Keys.USER_DEPARTMENT] ?: "بخش فنی و مهندسی",
        userRole = prefs[Keys.USER_ROLE] ?: "بازدیدکننده سازمانی",
        avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
        themeMode =
          runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM),
        fontScaleMode =
          runCatching { FontScaleMode.valueOf(prefs[Keys.FONT_SCALE] ?: FontScaleMode.NORMAL.name) }
            .getOrDefault(FontScaleMode.NORMAL),
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        showPowerEstimator = prefs[Keys.SHOW_POWER_ESTIMATOR] ?: true,
        bookmarkedUnits = prefs[Keys.BOOKMARKED_UNITS] ?: emptySet(),
        visitedUnits = prefs[Keys.VISITED_UNITS] ?: emptySet(),
      )
    }

  suspend fun updateProfile(
    name: String,
    department: String,
    role: String,
    avatarIndex: Int,
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.USER_NAME] = name.trim().ifEmpty { "کاربر مهمان" }
      prefs[Keys.USER_DEPARTMENT] = department.trim().ifEmpty { "بخش فنی و مهندسی" }
      prefs[Keys.USER_ROLE] = role.trim().ifEmpty { "بازدیدکننده سازمانی" }
      prefs[Keys.AVATAR_INDEX] = avatarIndex.coerceIn(0, 5)
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setFontScaleMode(mode: FontScaleMode) {
    context.dataStore.edit { prefs -> prefs[Keys.FONT_SCALE] = mode.name }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setShowPowerEstimator(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.SHOW_POWER_ESTIMATOR] = enabled }
  }

  suspend fun toggleBookmark(unitId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKED_UNITS] ?: emptySet()
      prefs[Keys.BOOKMARKED_UNITS] = if (unitId in current) current - unitId else current + unitId
    }
  }

  suspend fun markUnitVisited(unitId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.VISITED_UNITS] ?: emptySet()
      if (unitId !in current) {
        prefs[Keys.VISITED_UNITS] = current + unitId
      }
    }
  }

  suspend fun resetPreferences() {
    context.dataStore.edit { prefs -> prefs.clear() }
  }
}
