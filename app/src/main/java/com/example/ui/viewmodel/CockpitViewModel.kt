package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AutomationMode
import com.example.data.model.GestureStep
import com.example.data.model.MacroProfile
import com.example.data.model.OverlayPreferences
import com.example.data.model.ProfileCategory
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.ProfileRepository
import com.example.engine.OverlayEngineBridge
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CockpitUiState(
    val serviceConnected: Boolean = false,
    val hudVisible: Boolean = false,
    val isRunning: Boolean = false,
    val targetsHidden: Boolean = false,
    val activeProfileId: Long? = null,
    val activeProfileName: String = "Sessão Rápida",
    val automationMode: AutomationMode = AutomationMode.SINGLE_TARGET,
    val targetCycles: Int = 0,
    val executedCycles: Int = 0,
    val steps: List<GestureStep> = emptyList(),
    val statusMessage: String? = null,
    val preferences: OverlayPreferences = OverlayPreferences(),
    val isSimulating: Boolean = false,
    val simulatingStepIndex: Int? = null,
    val simulatedTapHits: Int = 0,
    val saveBannerMessage: String? = null,
    val favoriteProfiles: List<MacroProfile> = emptyList()
)

private data class EngineSnapshot(
    val serviceConnected: Boolean,
    val hudVisible: Boolean,
    val isRunning: Boolean,
    val targetsHidden: Boolean,
    val activeProfileId: Long?,
    val activeProfileName: String,
    val automationMode: AutomationMode,
    val targetCycles: Int,
    val executedCycles: Int,
    val steps: List<GestureStep>,
    val statusMessage: String?
)

private data class SimState(
    val isSimulating: Boolean = false,
    val stepIndex: Int? = null,
    val tapHits: Int = 0,
    val saveMessage: String? = null
)

class CockpitViewModel(
    private val repository: ProfileRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val simState = MutableStateFlow(SimState())
    private var simJob: Job? = null

    private val engineFlow = combine(
        OverlayEngineBridge.serviceConnected,
        OverlayEngineBridge.hudVisible,
        OverlayEngineBridge.isRunning,
        OverlayEngineBridge.targetsHidden,
        OverlayEngineBridge.activeProfileId,
        OverlayEngineBridge.activeProfileName,
        OverlayEngineBridge.automationMode,
        OverlayEngineBridge.targetCycles,
        OverlayEngineBridge.executedCycles,
        OverlayEngineBridge.steps,
        OverlayEngineBridge.lastStatusMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        EngineSnapshot(
            serviceConnected = values[0] as Boolean,
            hudVisible = values[1] as Boolean,
            isRunning = values[2] as Boolean,
            targetsHidden = values[3] as Boolean,
            activeProfileId = values[4] as Long?,
            activeProfileName = values[5] as String,
            automationMode = values[6] as AutomationMode,
            targetCycles = values[7] as Int,
            executedCycles = values[8] as Int,
            steps = values[9] as List<GestureStep>,
            statusMessage = values[10] as String?
        )
    }

    val uiState: StateFlow<CockpitUiState> = combine(
        engineFlow,
        settingsDataStore.preferencesFlow,
        simState,
        repository.allProfiles
    ) { engine, prefs, sim, allProfiles ->
        CockpitUiState(
            serviceConnected = engine.serviceConnected,
            hudVisible = engine.hudVisible,
            isRunning = engine.isRunning,
            targetsHidden = engine.targetsHidden,
            activeProfileId = engine.activeProfileId,
            activeProfileName = engine.activeProfileName,
            automationMode = engine.automationMode,
            targetCycles = engine.targetCycles,
            executedCycles = engine.executedCycles,
            steps = engine.steps,
            statusMessage = engine.statusMessage,
            preferences = prefs,
            isSimulating = sim.isSimulating,
            simulatingStepIndex = sim.stepIndex,
            simulatedTapHits = sim.tapHits,
            saveBannerMessage = sim.saveMessage,
            favoriteProfiles = allProfiles.filter { it.isFavorite }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CockpitUiState()
    )

    fun selectMode(mode: AutomationMode) {
        stopSimulation()
        val prefs = uiState.value.preferences
        OverlayEngineBridge.setAutomationMode(
            mode = mode,
            defaultIntervalMs = prefs.defaultTapIntervalMs,
            defaultSwipeDurationMs = prefs.defaultSwipeDurationMs
        )
    }

    fun setTargetCycles(cycles: Int) {
        OverlayEngineBridge.setTargetCycles(cycles)
    }

    fun addTapStep() {
        val prefs = uiState.value.preferences
        OverlayEngineBridge.addTapStep(prefs.defaultTapIntervalMs)
    }

    fun addSwipeStep() {
        val prefs = uiState.value.preferences
        OverlayEngineBridge.addSwipeStep(prefs.defaultSwipeDurationMs)
    }

    fun removeStepAt(index: Int) {
        OverlayEngineBridge.removeStepAt(index)
    }

    fun moveStep(from: Int, to: Int) {
        OverlayEngineBridge.moveStep(from, to)
    }

    fun updateStep(index: Int, refreshOverlay: Boolean = true, transform: (GestureStep) -> GestureStep) {
        OverlayEngineBridge.updateStep(index, refreshOverlay, transform)
    }

    fun toggleHud() {
        if (uiState.value.hudVisible) {
            OverlayEngineBridge.requestHideHud()
        } else {
            OverlayEngineBridge.requestShowHud()
        }
    }

    fun toggleRun() {
        OverlayEngineBridge.requestToggleRun()
    }

    fun toggleTargetsVisibility() {
        OverlayEngineBridge.setTargetsHidden(!uiState.value.targetsHidden)
    }

    fun toggleSimulation() {
        if (simState.value.isSimulating) {
            stopSimulation()
            return
        }
        val steps = uiState.value.steps
        if (steps.isEmpty()) return

        simJob?.cancel()
        simState.value = SimState(isSimulating = true, stepIndex = 0, tapHits = 0)
        simJob = viewModelScope.launch {
            var hits = 0
            while (simState.value.isSimulating) {
                val liveSteps = uiState.value.steps
                if (liveSteps.isEmpty()) break
                for ((idx, step) in liveSteps.withIndex()) {
                    if (!simState.value.isSimulating) break
                    hits += 1
                    simState.value = simState.value.copy(stepIndex = idx, tapHits = hits)
                    delay(step.durationMs.coerceIn(60L, 1200L))
                    delay(step.delayAfterMs.coerceIn(40L, 4000L))
                }
            }
        }
    }

    fun stopSimulation() {
        simJob?.cancel()
        simJob = null
        simState.value = simState.value.copy(isSimulating = false, stepIndex = null)
    }

    fun loadFavoriteProfile(profile: MacroProfile) {
        stopSimulation()
        OverlayEngineBridge.loadProfile(profile)
        simState.value = simState.value.copy(saveMessage = "Favorito \"${profile.name}\" aberto!")
    }

    fun saveCurrentProfile(
        name: String,
        category: ProfileCategory,
        isFavorite: Boolean,
        overwriteCurrent: Boolean,
        screenWidthPx: Int,
        screenHeightPx: Int
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val targetId = if (overwriteCurrent) (state.activeProfileId ?: 0L) else 0L
            val profile = MacroProfile(
                id = targetId,
                name = name.trim().ifEmpty { "Perfil Tablet" },
                category = category,
                mode = state.automationMode,
                targetCycles = state.targetCycles,
                isFavorite = isFavorite,
                screenWidthPx = screenWidthPx,
                screenHeightPx = screenHeightPx,
                steps = state.steps
            )
            val savedId = repository.saveProfile(profile)
            OverlayEngineBridge.markSavedProfile(savedId, profile.name)
            simState.value = simState.value.copy(saveMessage = "Perfil \"${profile.name}\" salvo!")
        }
    }

    fun clearSaveBanner() {
        simState.value = simState.value.copy(saveMessage = null)
    }

    class Factory(
        private val repository: ProfileRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CockpitViewModel(repository, settingsDataStore) as T
        }
    }
}
