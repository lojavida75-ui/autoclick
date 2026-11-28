package com.example.engine

import com.example.data.model.AutomationMode
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

sealed interface EngineCommand {
    data object ShowHud : EngineCommand
    data object HideHud : EngineCommand
    data object ToggleRun : EngineCommand
    data object StopRun : EngineCommand
    data object RefreshOverlayMarkers : EngineCommand
}

object OverlayEngineBridge {

    private val stepIdGenerator = AtomicLong(1000L)
    fun nextLocalStepId(): Long = stepIdGenerator.incrementAndGet()

    private val _serviceConnected = MutableStateFlow(false)
    val serviceConnected: StateFlow<Boolean> = _serviceConnected.asStateFlow()

    private val _hudVisible = MutableStateFlow(false)
    val hudVisible: StateFlow<Boolean> = _hudVisible.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _targetsHidden = MutableStateFlow(false)
    val targetsHidden: StateFlow<Boolean> = _targetsHidden.asStateFlow()

    private val _activeProfileId = MutableStateFlow<Long?>(null)
    val activeProfileId: StateFlow<Long?> = _activeProfileId.asStateFlow()

    private val _activeProfileName = MutableStateFlow("Sessão Rápida")
    val activeProfileName: StateFlow<String> = _activeProfileName.asStateFlow()

    private val _automationMode = MutableStateFlow(AutomationMode.SINGLE_TARGET)
    val automationMode: StateFlow<AutomationMode> = _automationMode.asStateFlow()

    private val _targetCycles = MutableStateFlow(0)
    val targetCycles: StateFlow<Int> = _targetCycles.asStateFlow()

    private val _executedCycles = MutableStateFlow(0)
    val executedCycles: StateFlow<Int> = _executedCycles.asStateFlow()

    private val _steps = MutableStateFlow<List<GestureStep>>(emptyList())
    val steps: StateFlow<List<GestureStep>> = _steps.asStateFlow()

    private val _lastStatusMessage = MutableStateFlow<String?>(null)
    val lastStatusMessage: StateFlow<String?> = _lastStatusMessage.asStateFlow()

    private val _commands = MutableSharedFlow<EngineCommand>(extraBufferCapacity = 32)
    val commands: SharedFlow<EngineCommand> = _commands.asSharedFlow()

    fun initializeDefaults() {
        if (_steps.value.isEmpty()) {
            _steps.value = listOf(
                GestureStep(
                    id = nextLocalStepId(),
                    orderIndex = 0,
                    type = GestureType.TAP,
                    startX = 0.50f,
                    startY = 0.50f,
                    endX = 0.50f,
                    endY = 0.50f,
                    durationMs = 45L,
                    delayAfterMs = 300L,
                    label = "Alvo 1"
                )
            )
        }
    }

    fun setServiceConnected(connected: Boolean) {
        _serviceConnected.value = connected
        if (!connected) {
            _isRunning.value = false
            _hudVisible.value = false
        }
    }

    fun setHudVisible(visible: Boolean) {
        _hudVisible.value = visible
        if (!visible) {
            _isRunning.value = false
        }
    }

    fun setRunning(running: Boolean) {
        _isRunning.value = running
        if (running) {
            _executedCycles.value = 0
        }
    }

    fun setTargetsHidden(hidden: Boolean) {
        _targetsHidden.value = hidden
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun incrementExecutedCycle() {
        _executedCycles.update { it + 1 }
    }

    fun setStatusMessage(message: String?) {
        _lastStatusMessage.value = message
    }

    fun setTargetCycles(cycles: Int) {
        _targetCycles.value = cycles.coerceAtLeast(0)
    }

    fun setAutomationMode(
        mode: AutomationMode,
        defaultIntervalMs: Long = 300L,
        defaultSwipeDurationMs: Long = 380L
    ) {
        _automationMode.value = mode
        val current = _steps.value
        val updated = when (mode) {
            AutomationMode.SINGLE_TARGET -> {
                val first = current.firstOrNull { it.type != GestureType.SWIPE }
                    ?: GestureStep(
                        id = nextLocalStepId(),
                        orderIndex = 0,
                        type = GestureType.TAP,
                        startX = 0.50f,
                        startY = 0.50f,
                        durationMs = 45L,
                        delayAfterMs = defaultIntervalMs,
                        label = "Alvo 1"
                    )
                listOf(first.copy(orderIndex = 0, label = first.label.ifBlank { "Alvo 1" }))
            }

            AutomationMode.MULTI_POINT -> {
                if (current.size >= 2) {
                    current.mapIndexed { idx, s -> s.copy(orderIndex = idx) }
                } else {
                    val first = current.firstOrNull()?.copy(orderIndex = 0)
                        ?: GestureStep(
                            id = nextLocalStepId(),
                            orderIndex = 0,
                            type = GestureType.TAP,
                            startX = 0.36f,
                            startY = 0.45f,
                            durationMs = 45L,
                            delayAfterMs = defaultIntervalMs,
                            label = "Ponto 1"
                        )
                    val second = GestureStep(
                        id = nextLocalStepId(),
                        orderIndex = 1,
                        type = GestureType.TAP,
                        startX = 0.64f,
                        startY = 0.55f,
                        durationMs = 45L,
                        delayAfterMs = defaultIntervalMs,
                        label = "Ponto 2"
                    )
                    listOf(first, second)
                }
            }

            AutomationMode.SWIPE -> {
                val existingSwipe = current.firstOrNull { it.type == GestureType.SWIPE }
                if (existingSwipe != null && current.size == 1) {
                    listOf(existingSwipe.copy(orderIndex = 0))
                } else {
                    listOf(
                        GestureStep(
                            id = nextLocalStepId(),
                            orderIndex = 0,
                            type = GestureType.SWIPE,
                            startX = 0.28f,
                            startY = 0.52f,
                            endX = 0.72f,
                            endY = 0.52f,
                            durationMs = defaultSwipeDurationMs,
                            delayAfterMs = 450L,
                            label = "Deslize A → B"
                        )
                    )
                }
            }
        }
        _steps.value = updated
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun addTapStep(defaultIntervalMs: Long = 300L) {
        val current = _steps.value
        val nextIndex = current.size
        val offset = (nextIndex % 5) * 0.055f
        val newStep = GestureStep(
            id = nextLocalStepId(),
            orderIndex = nextIndex,
            type = GestureType.TAP,
            startX = (0.35f + offset).coerceIn(0.12f, 0.88f),
            startY = (0.38f + offset).coerceIn(0.15f, 0.85f),
            durationMs = 45L,
            delayAfterMs = defaultIntervalMs,
            label = "Ponto ${nextIndex + 1}"
        )
        _steps.value = current + newStep
        if (_steps.value.size > 1 && _automationMode.value == AutomationMode.SINGLE_TARGET) {
            _automationMode.value = AutomationMode.MULTI_POINT
        }
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun addSwipeStep(defaultSwipeDurationMs: Long = 380L) {
        val current = _steps.value
        val nextIndex = current.size
        val shift = (nextIndex % 4) * 0.06f
        val newStep = GestureStep(
            id = nextLocalStepId(),
            orderIndex = nextIndex,
            type = GestureType.SWIPE,
            startX = 0.28f,
            startY = (0.42f + shift).coerceIn(0.18f, 0.82f),
            endX = 0.72f,
            endY = (0.42f + shift).coerceIn(0.18f, 0.82f),
            durationMs = defaultSwipeDurationMs,
            delayAfterMs = 450L,
            label = "Deslize ${nextIndex + 1}"
        )
        _steps.value = current + newStep
        if (_steps.value.size > 1 && _automationMode.value == AutomationMode.SINGLE_TARGET) {
            _automationMode.value = AutomationMode.MULTI_POINT
        }
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun removeLastStep() {
        val current = _steps.value
        if (current.size <= 1) return
        _steps.value = current.dropLast(1).mapIndexed { idx, s -> s.copy(orderIndex = idx) }
        if (_steps.value.size == 1 && _automationMode.value == AutomationMode.MULTI_POINT) {
            val remaining = _steps.value.first()
            _automationMode.value = if (remaining.type == GestureType.SWIPE) {
                AutomationMode.SWIPE
            } else {
                AutomationMode.SINGLE_TARGET
            }
        }
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun removeStepAt(index: Int) {
        val current = _steps.value
        if (current.size <= 1 || index !in current.indices) return
        _steps.value = current.toMutableList().apply { removeAt(index) }
            .mapIndexed { idx, s -> s.copy(orderIndex = idx) }
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun moveStep(fromIndex: Int, toIndex: Int) {
        val current = _steps.value
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val mutable = current.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        _steps.value = mutable.mapIndexed { idx, s -> s.copy(orderIndex = idx) }
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun updateStep(index: Int, refreshMarkers: Boolean = true, transform: (GestureStep) -> GestureStep) {
        val current = _steps.value
        if (index !in current.indices) return
        val mutable = current.toMutableList()
        mutable[index] = transform(mutable[index]).copy(orderIndex = index)
        _steps.value = mutable
        if (refreshMarkers) {
            _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
        }
    }

    fun loadProfile(profile: MacroProfile) {
        _isRunning.value = false
        _activeProfileId.value = profile.id
        _activeProfileName.value = profile.name
        _automationMode.value = profile.mode
        _targetCycles.value = profile.targetCycles
        _executedCycles.value = 0
        _steps.value = profile.steps.ifEmpty {
            listOf(
                GestureStep(
                    id = nextLocalStepId(),
                    orderIndex = 0,
                    type = GestureType.TAP,
                    startX = 0.50f,
                    startY = 0.50f,
                    durationMs = 45L,
                    delayAfterMs = 300L,
                    label = "Alvo 1"
                )
            )
        }.mapIndexed { idx, s ->
            s.copy(
                id = if (s.id == 0L) nextLocalStepId() else s.id,
                orderIndex = idx
            )
        }
        _commands.tryEmit(EngineCommand.RefreshOverlayMarkers)
    }

    fun markSavedProfile(id: Long, name: String) {
        _activeProfileId.value = id
        _activeProfileName.value = name
    }

    fun requestShowHud() {
        _commands.tryEmit(EngineCommand.ShowHud)
    }

    fun requestHideHud() {
        _commands.tryEmit(EngineCommand.HideHud)
    }

    fun requestToggleRun() {
        _commands.tryEmit(EngineCommand.ToggleRun)
    }

    fun requestStopRun() {
        _commands.tryEmit(EngineCommand.StopRun)
    }
}
