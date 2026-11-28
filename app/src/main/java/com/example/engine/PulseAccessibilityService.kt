package com.example.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Path
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.accessibility.AccessibilityEvent
import com.example.PulseClickApp
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import com.example.data.model.OverlayPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class PulseAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var executionJob: Job? = null
    private var overlayManager: FloatingOverlayManager? = null
    private var currentPrefs = OverlayPreferences()

    override fun onServiceConnected() {
        super.onServiceConnected()
        OverlayEngineBridge.setServiceConnected(true)

        val app = application as PulseClickApp
        overlayManager = FloatingOverlayManager(
            service = this,
            onToggleRun = { toggleExecution() },
            getPreferences = { currentPrefs }
        )

        serviceScope.launch {
            app.settingsDataStore.preferencesFlow.collectLatest { prefs ->
                currentPrefs = prefs
                overlayManager?.applyPreferences(prefs)
            }
        }

        serviceScope.launch {
            OverlayEngineBridge.commands.collect { command ->
                when (command) {
                    EngineCommand.ShowHud -> showHud()
                    EngineCommand.HideHud -> hideHud()
                    EngineCommand.ToggleRun -> toggleExecution()
                    EngineCommand.StopRun -> stopExecution()
                    EngineCommand.RefreshOverlayMarkers -> overlayManager?.syncMarkers()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Content reading is intentionally disabled (canRetrieveWindowContent = false).
    }

    override fun onInterrupt() {
        stopExecution()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlayManager?.onScreenConfigurationChanged()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        cleanupAll()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cleanupAll()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun cleanupAll() {
        stopExecution()
        overlayManager?.hideHud()
        overlayManager = null
        OverlayEngineBridge.setServiceConnected(false)
    }

    private fun showHud() {
        overlayManager?.showHud()
        OverlayEngineBridge.setHudVisible(true)
        OverlayEngineBridge.setStatusMessage(null)
    }

    private fun hideHud() {
        stopExecution()
        overlayManager?.hideHud()
        OverlayEngineBridge.setHudVisible(false)
    }

    private fun toggleExecution() {
        if (OverlayEngineBridge.isRunning.value) {
            stopExecution()
        } else {
            startExecution()
        }
    }

    private fun startExecution() {
        val stepsSnapshot = OverlayEngineBridge.steps.value
        if (stepsSnapshot.isEmpty()) {
            OverlayEngineBridge.setStatusMessage("Adicione ao menos um ponto antes de iniciar.")
            return
        }

        if (!OverlayEngineBridge.hudVisible.value) {
            showHud()
        }

        performHapticPulse()
        OverlayEngineBridge.setRunning(true)
        OverlayEngineBridge.setStatusMessage(null)
        overlayManager?.setRunningMode(true)

        executionJob?.cancel()
        executionJob = serviceScope.launch {
            val maxCycles = OverlayEngineBridge.targetCycles.value
            while (OverlayEngineBridge.isRunning.value) {
                val activeSteps = OverlayEngineBridge.steps.value
                if (activeSteps.isEmpty()) break

                for (step in activeSteps) {
                    if (!OverlayEngineBridge.isRunning.value) break

                    val dispatched = dispatchSingleStep(step)
                    if (!dispatched) {
                        OverlayEngineBridge.setStatusMessage("Gesto interrompido pelo sistema.")
                        stopExecution()
                        return@launch
                    }

                    val waitMs = step.delayAfterMs.coerceAtLeast(20L)
                    delay(waitMs)
                }

                if (!OverlayEngineBridge.isRunning.value) break
                OverlayEngineBridge.incrementExecutedCycle()
                overlayManager?.refreshOrbTelemetry()

                if (maxCycles > 0 && OverlayEngineBridge.executedCycles.value >= maxCycles) {
                    OverlayEngineBridge.setStatusMessage("Ciclos concluídos ($maxCycles).")
                    stopExecution()
                    return@launch
                }
            }
        }
    }

    private fun stopExecution() {
        executionJob?.cancel()
        executionJob = null
        if (OverlayEngineBridge.isRunning.value) {
            performHapticPulse()
        }
        OverlayEngineBridge.setRunning(false)
        overlayManager?.setRunningMode(false)
    }

    private suspend fun dispatchSingleStep(step: GestureStep): Boolean {
        val manager = overlayManager ?: return false
        val (screenW, screenH) = manager.getScreenSizePx()
        if (screenW <= 0 || screenH <= 0) return false

        val sx = (step.startX * screenW).coerceIn(4f, (screenW - 4).toFloat())
        val sy = (step.startY * screenH).coerceIn(4f, (screenH - 4).toFloat())

        val path = Path().apply {
            moveTo(sx, sy)
            if (step.type == GestureType.SWIPE) {
                val ex = (step.endX * screenW).coerceIn(4f, (screenW - 4).toFloat())
                val ey = (step.endY * screenH).coerceIn(4f, (screenH - 4).toFloat())
                lineTo(ex, ey)
            }
        }

        val duration = when (step.type) {
            GestureType.TAP -> step.durationMs.coerceIn(25L, 2000L)
            GestureType.LONG_PRESS -> step.durationMs.coerceIn(320L, 10000L)
            GestureType.SWIPE -> step.durationMs.coerceIn(60L, 5000L)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, duration))
            .build()

        return suspendCancellableCoroutine { continuation ->
            val accepted = dispatchGesture(
                gesture,
                object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        if (continuation.isActive) continuation.resume(true)
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        if (continuation.isActive) continuation.resume(false)
                    }
                },
                null
            )
            if (!accepted && continuation.isActive) {
                continuation.resume(false)
            }
        }
    }

    private fun performHapticPulse() {
        if (!currentPrefs.vibrationFeedback) return
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(24L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(24L)
            }
        }
    }
}
