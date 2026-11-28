package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AutomationMode
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import com.example.data.model.ProfileCategory
import com.example.data.repository.ProfileRepository
import com.example.engine.OverlayEngineBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ProfileFilter(val label: String) {
    ALL("Todos"),
    FAVORITES("Favoritos"),
    RPG("RPG"),
    IDLE("Jogos"),
    ACTION("Ação"),
    PRODUCTIVITY("Produtividade"),
    CUSTOM("Personalizado")
}

data class ProfilesUiState(
    val profiles: List<MacroProfile> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: ProfileFilter = ProfileFilter.ALL,
    val activeProfileId: Long? = null
)

class ProfilesViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(ProfileFilter.ALL)

    val uiState: StateFlow<ProfilesUiState> = combine(
        repository.allProfiles,
        searchQuery,
        selectedFilter,
        OverlayEngineBridge.activeProfileId
    ) { all, query, filter, activeId ->
        val filtered = all.filter { profile ->
            val matchesQuery = query.isBlank() ||
                profile.name.contains(query.trim(), ignoreCase = true)
            val matchesFilter = when (filter) {
                ProfileFilter.ALL -> true
                ProfileFilter.FAVORITES -> profile.isFavorite
                ProfileFilter.RPG -> profile.category == ProfileCategory.RPG
                ProfileFilter.IDLE -> profile.category == ProfileCategory.IDLE
                ProfileFilter.ACTION -> profile.category == ProfileCategory.ACTION
                ProfileFilter.PRODUCTIVITY -> profile.category == ProfileCategory.PRODUCTIVITY
                ProfileFilter.CUSTOM -> profile.category == ProfileCategory.CUSTOM
            }
            matchesQuery && matchesFilter
        }
        ProfilesUiState(
            profiles = filtered,
            searchQuery = query,
            selectedFilter = filter,
            activeProfileId = activeId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfilesUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterChange(filter: ProfileFilter) {
        selectedFilter.value = filter
    }

    fun loadProfile(profile: MacroProfile, launchHudIfReady: Boolean) {
        OverlayEngineBridge.loadProfile(profile)
        if (launchHudIfReady && OverlayEngineBridge.serviceConnected.value) {
            OverlayEngineBridge.requestShowHud()
        }
    }

    fun toggleFavorite(profile: MacroProfile) {
        viewModelScope.launch {
            repository.toggleFavorite(profile.id, !profile.isFavorite)
        }
    }

    fun duplicateProfile(profile: MacroProfile) {
        viewModelScope.launch {
            repository.duplicateProfile(profile)
        }
    }

    fun updateFullProfile(updatedProfile: MacroProfile) {
        viewModelScope.launch {
            repository.saveProfile(updatedProfile)
            if (OverlayEngineBridge.activeProfileId.value == updatedProfile.id) {
                OverlayEngineBridge.loadProfile(updatedProfile)
            }
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
        }
    }

    fun createNewProfile(
        name: String,
        category: ProfileCategory,
        mode: AutomationMode,
        intervalMs: Long,
        durationMs: Long,
        isFavorite: Boolean,
        screenWidthPx: Int,
        screenHeightPx: Int
    ) {
        viewModelScope.launch {
            val safeInterval = intervalMs.coerceIn(25L, 60000L)
            val safeDuration = durationMs.coerceIn(if (mode == AutomationMode.SWIPE) 60L else 25L, 10000L)
            val defaultSteps = when (mode) {
                AutomationMode.SINGLE_TARGET -> listOf(
                    GestureStep(
                        orderIndex = 0,
                        type = GestureType.TAP,
                        startX = 0.50f,
                        startY = 0.50f,
                        durationMs = safeDuration,
                        delayAfterMs = safeInterval,
                        label = "Alvo Principal"
                    )
                )

                AutomationMode.MULTI_POINT -> listOf(
                    GestureStep(
                        orderIndex = 0,
                        type = GestureType.TAP,
                        startX = 0.34f,
                        startY = 0.45f,
                        durationMs = safeDuration,
                        delayAfterMs = safeInterval,
                        label = "Ponto 1"
                    ),
                    GestureStep(
                        orderIndex = 1,
                        type = GestureType.TAP,
                        startX = 0.66f,
                        startY = 0.56f,
                        durationMs = safeDuration,
                        delayAfterMs = safeInterval,
                        label = "Ponto 2"
                    )
                )

                AutomationMode.SWIPE -> listOf(
                    GestureStep(
                        orderIndex = 0,
                        type = GestureType.SWIPE,
                        startX = 0.28f,
                        startY = 0.52f,
                        endX = 0.72f,
                        endY = 0.52f,
                        durationMs = safeDuration,
                        delayAfterMs = safeInterval,
                        label = "Deslize A → B"
                    )
                )
            }
            val newProfile = MacroProfile(
                name = name.trim().ifEmpty { "Novo Perfil" },
                category = category,
                mode = mode,
                targetCycles = 0,
                isFavorite = isFavorite,
                screenWidthPx = screenWidthPx,
                screenHeightPx = screenHeightPx,
                steps = defaultSteps
            )
            val savedId = repository.saveProfile(newProfile)
            OverlayEngineBridge.loadProfile(newProfile.copy(id = savedId))
        }
    }

    class Factory(
        private val repository: ProfileRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfilesViewModel(repository) as T
        }
    }
}
