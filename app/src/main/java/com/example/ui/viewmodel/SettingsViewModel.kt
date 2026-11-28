package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.OverlayPreferences
import com.example.data.preferences.SettingsDataStore
import com.example.engine.OverlayEngineBridge
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: OverlayPreferences = OverlayPreferences(),
    val serviceConnected: Boolean = false,
    val hudVisible: Boolean = false
)

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsDataStore.preferencesFlow,
        OverlayEngineBridge.serviceConnected,
        OverlayEngineBridge.hudVisible
    ) { prefs, connected, hud ->
        SettingsUiState(
            preferences = prefs,
            serviceConnected = connected,
            hudVisible = hud
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun setOrbSize(dp: Int) = viewModelScope.launch {
        settingsDataStore.updateOrbSize(dp)
    }

    fun setTargetOpacity(opacity: Float) = viewModelScope.launch {
        settingsDataStore.updateTargetOpacity(opacity)
    }

    fun setSnapToEdge(enabled: Boolean) = viewModelScope.launch {
        settingsDataStore.updateSnapToEdge(enabled)
    }

    fun setLockOrbPosition(enabled: Boolean) = viewModelScope.launch {
        settingsDataStore.updateLockOrbPosition(enabled)
    }

    fun setShowNeonTrails(enabled: Boolean) = viewModelScope.launch {
        settingsDataStore.updateShowNeonTrails(enabled)
    }

    fun setVibrationFeedback(enabled: Boolean) = viewModelScope.launch {
        settingsDataStore.updateVibrationFeedback(enabled)
    }

    fun setDefaultTapInterval(ms: Long) = viewModelScope.launch {
        settingsDataStore.updateDefaultTapInterval(ms)
    }

    fun setDefaultSwipeDuration(ms: Long) = viewModelScope.launch {
        settingsDataStore.updateDefaultSwipeDuration(ms)
    }

    class Factory(
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsDataStore) as T
        }
    }
}
