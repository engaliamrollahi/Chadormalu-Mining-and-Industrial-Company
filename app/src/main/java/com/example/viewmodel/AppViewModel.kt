package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FontScaleMode
import com.example.data.ThemeMode
import com.example.data.UserPreferencesRepository
import com.example.data.UserPreferencesState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = UserPreferencesRepository(application.applicationContext)

  val uiState: StateFlow<UserPreferencesState> =
    repository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferencesState(),
    )

  fun updateProfile(
    name: String,
    department: String,
    role: String,
    avatarIndex: Int,
  ) {
    viewModelScope.launch { repository.updateProfile(name, department, role, avatarIndex) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setFontScaleMode(mode: FontScaleMode) {
    viewModelScope.launch { repository.setFontScaleMode(mode) }
  }

  fun setHapticsEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticsEnabled(enabled) }
  }

  fun setShowPowerEstimator(enabled: Boolean) {
    viewModelScope.launch { repository.setShowPowerEstimator(enabled) }
  }

  fun toggleBookmark(unitId: String) {
    viewModelScope.launch { repository.toggleBookmark(unitId) }
  }

  fun markUnitVisited(unitId: String) {
    viewModelScope.launch { repository.markUnitVisited(unitId) }
  }

  fun resetPreferences() {
    viewModelScope.launch { repository.resetPreferences() }
  }
}
