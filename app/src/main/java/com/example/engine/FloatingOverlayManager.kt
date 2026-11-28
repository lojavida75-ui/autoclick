package com.example.engine

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.OverlayPreferences
import kotlin.math.abs

internal class FloatingOverlayManager(
    private val service: AccessibilityService,
    private val onToggleRun: () -> Unit,
    private val getPreferences: () -> OverlayPreferences
) {

    private val windowManager = service.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val touchSlop = ViewConfiguration.get(service).scaledTouchSlop

    private var hudActive = false

    private var orbView: NeonOrbView? = null
    private var orbParams: WindowManager.LayoutParams? = null
    private var vectorOverlayView: VectorConnectorOverlayView? = null

    private data class MarkerWindowEntry(
        val view: TargetHandleView,
        val params: WindowManager.LayoutParams,
        val stepIndex: Int,
        val isEndHandle: Boolean
    )

    private val markerEntries = mutableListOf<MarkerWindowEntry>()
    private var modalOverlayView: View? = null

    fun getScreenSizePx(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
    }

    fun showHud() {
        if (hudActive) {
            syncMarkers()
            return
        }
        hudActive = true
        attachVectorOverlay()
        syncMarkers()
        attachOrb()
    }

    fun hideHud() {
        hudActive = false
        dismissModalOverlay()
        detachMarkers()
        detachVectorOverlay()
        detachOrb()
    }

    fun applyPreferences(prefs: OverlayPreferences) {
        if (!hudActive) return
        val orb = orbView
        val params = orbParams
        if (orb != null && params != null) {
            val sizePx = service.dp(prefs.orbSizeDp.toFloat())
            params.width = sizePx
            params.height = sizePx
            runCatching { windowManager.updateViewLayout(orb, params) }
        }
        syncMarkers()
    }

    fun setRunningMode(running: Boolean) {
        orbView?.isRunning = running
        orbView?.cycleCount = OverlayEngineBridge.executedCycles.value
        dismissModalOverlay()

        val prefs = getPreferences()
        markerEntries.forEach { entry ->
            entry.params.flags = if (running) {
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            } else {
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            }
            entry.view.alpha = if (running) 0.36f else prefs.targetOpacity
            runCatching { windowManager.updateViewLayout(entry.view, entry.params) }
        }

        vectorOverlayView?.updateState(
            newSteps = OverlayEngineBridge.steps.value,
            trailsEnabled = prefs.showNeonTrails && !OverlayEngineBridge.targetsHidden.value,
            running = running
        )
    }

    fun refreshOrbTelemetry() {
        orbView?.cycleCount = OverlayEngineBridge.executedCycles.value
    }

    fun onScreenConfigurationChanged() {
        if (!hudActive) return
        val (w, h) = getScreenSizePx()
        orbParams?.let { params ->
            params.x = params.x.coerceIn(0, (w - params.width).coerceAtLeast(0))
            params.y = params.y.coerceIn(0, (h - params.height).coerceAtLeast(0))
            orbView?.let { runCatching { windowManager.updateViewLayout(it, params) } }
        }
        syncMarkers()
    }

    fun syncMarkers() {
        if (!hudActive) return
        val prefs = getPreferences()
        val steps = OverlayEngineBridge.steps.value
        val hidden = OverlayEngineBridge.targetsHidden.value
        val running = OverlayEngineBridge.isRunning.value

        detachMarkers()

        if (!hidden) {
            val (screenW, screenH) = getScreenSizePx()
            val handleSizePx = service.dp(48f)
            val half = handleSizePx / 2

            steps.forEachIndexed { index, step ->
                if (step.type == GestureType.SWIPE) {
                    addMarkerHandle(
                        step = step,
                        index = index,
                        isEndHandle = false,
                        label = "${index + 1}A",
                        normX = step.startX,
                        normY = step.startY,
                        screenW = screenW,
                        screenH = screenH,
                        sizePx = handleSizePx,
                        halfPx = half,
                        running = running,
                        opacity = prefs.targetOpacity
                    )
                    addMarkerHandle(
                        step = step,
                        index = index,
                        isEndHandle = true,
                        label = "${index + 1}B",
                        normX = step.endX,
                        normY = step.endY,
                        screenW = screenW,
                        screenH = screenH,
                        sizePx = handleSizePx,
                        halfPx = half,
                        running = running,
                        opacity = prefs.targetOpacity
                    )
                } else {
                    addMarkerHandle(
                        step = step,
                        index = index,
                        isEndHandle = false,
                        label = "${index + 1}",
                        normX = step.startX,
                        normY = step.startY,
                        screenW = screenW,
                        screenH = screenH,
                        sizePx = handleSizePx,
                        halfPx = half,
                        running = running,
                        opacity = prefs.targetOpacity
                    )
                }
            }
        }

        vectorOverlayView?.updateState(
            newSteps = steps,
            trailsEnabled = prefs.showNeonTrails && !hidden,
            running = running
        )
    }

    private fun attachVectorOverlay() {
        if (vectorOverlayView != null) return
        val view = VectorConnectorOverlayView(service)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        runCatching {
            windowManager.addView(view, params)
            vectorOverlayView = view
        }
    }

    private fun detachVectorOverlay() {
        vectorOverlayView?.let { runCatching { windowManager.removeView(it) } }
        vectorOverlayView = null
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOrb() {
        if (orbView != null) return
        val prefs = getPreferences()
        val (_, screenH) = getScreenSizePx()
        val sizePx = service.dp(prefs.orbSizeDp.toFloat())

        val view = NeonOrbView(service).apply {
            isRunning = OverlayEngineBridge.isRunning.value
            cycleCount = OverlayEngineBridge.executedCycles.value
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = service.dp(20f)
            y = (screenH / 3).coerceIn(service.dp(48f), (screenH - sizePx - service.dp(48f)).coerceAtLeast(0))
        }

        var startX = 0
        var startY = 0
        var downRawX = 0f
        var downRawY = 0f
        var dragging = false

        view.setOnTouchListener { _, event ->
            val currentPrefs = getPreferences()
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    dragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    if (!currentPrefs.lockOrbPosition) {
                        val dx = (event.rawX - downRawX).toInt()
                        val dy = (event.rawY - downRawY).toInt()
                        val dragThreshold = touchSlop * 1.5f
                        if (!dragging && (abs(dx) > dragThreshold || abs(dy) > dragThreshold)) {
                            dragging = true
                        }
                        if (dragging) {
                            val (w, h) = getScreenSizePx()
                            params.x = (startX + dx).coerceIn(0, (w - params.width).coerceAtLeast(0))
                            params.y = (startY + dy).coerceIn(0, (h - params.height).coerceAtLeast(0))
                            runCatching { windowManager.updateViewLayout(view, params) }
                        }
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        // Direct 2-in-1 Start / Pause toggle
                        onToggleRun()
                    } else if (currentPrefs.snapOrbToEdge) {
                        val (w, _) = getScreenSizePx()
                        val margin = service.dp(14f)
                        val center = params.x + params.width / 2
                        params.x = if (center < w / 2) margin else (w - params.width - margin).coerceAtLeast(0)
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                    true
                }

                else -> false
            }
        }

        runCatching {
            windowManager.addView(view, params)
            orbView = view
            orbParams = params
        }
    }

    private fun detachOrb() {
        orbView?.let { runCatching { windowManager.removeView(it) } }
        orbView = null
        orbParams = null
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addMarkerHandle(
        step: GestureStep,
        index: Int,
        isEndHandle: Boolean,
        label: String,
        normX: Float,
        normY: Float,
        screenW: Int,
        screenH: Int,
        sizePx: Int,
        halfPx: Int,
        running: Boolean,
        opacity: Float
    ) {
        val view = TargetHandleView(
            context = service,
            stepIndex = index,
            labelText = label,
            isSwipeHandle = step.type == GestureType.SWIPE,
            isLongPress = step.type == GestureType.LONG_PRESS
        ).apply {
            alpha = if (running) 0.36f else opacity
        }

        val flags = if (running) {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ((normX * screenW) - halfPx).toInt().coerceIn(0, (screenW - sizePx).coerceAtLeast(0))
            y = ((normY * screenH) - halfPx).toInt().coerceIn(0, (screenH - sizePx).coerceAtLeast(0))
        }

        var startX = 0
        var startY = 0
        var downRawX = 0f
        var downRawY = 0f
        var dragging = false

        view.setOnTouchListener { _, event ->
            if (OverlayEngineBridge.isRunning.value) return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    dragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (!dragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) {
                        dragging = true
                    }
                    if (dragging) {
                        val (w, h) = getScreenSizePx()
                        params.x = (startX + dx).coerceIn(0, (w - sizePx).coerceAtLeast(0))
                        params.y = (startY + dy).coerceIn(0, (h - sizePx).coerceAtLeast(0))
                        runCatching { windowManager.updateViewLayout(view, params) }

                        val nx = ((params.x + halfPx).toFloat() / w.coerceAtLeast(1)).coerceIn(0.03f, 0.97f)
                        val ny = ((params.y + halfPx).toFloat() / h.coerceAtLeast(1)).coerceIn(0.03f, 0.97f)
                        OverlayEngineBridge.updateStep(index, refreshMarkers = false) { existing ->
                            if (isEndHandle) {
                                existing.copy(endX = nx, endY = ny)
                            } else {
                                existing.copy(startX = nx, startY = ny)
                            }
                        }
                        vectorOverlayView?.updateState(
                            newSteps = OverlayEngineBridge.steps.value,
                            trailsEnabled = getPreferences().showNeonTrails && !OverlayEngineBridge.targetsHidden.value,
                            running = false
                        )
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        showStepQuickEditOverlay(index)
                    }
                    true
                }

                else -> false
            }
        }

        runCatching {
            windowManager.addView(view, params)
            markerEntries += MarkerWindowEntry(view, params, index, isEndHandle)
        }
    }

    private fun detachMarkers() {
        markerEntries.forEach { entry ->
            runCatching { windowManager.removeView(entry.view) }
        }
        markerEntries.clear()
    }

    private fun showStepQuickEditOverlay(stepIndex: Int) {
        dismissModalOverlay()
        val steps = OverlayEngineBridge.steps.value
        val step = steps.getOrNull(stepIndex) ?: return

        val modal = buildStepQuickEditView(
            context = service,
            step = step,
            canDelete = steps.size > 1,
            onUpdate = { updated ->
                OverlayEngineBridge.updateStep(stepIndex, refreshMarkers = false) { updated }
            },
            onDelete = {
                dismissModalOverlay()
                OverlayEngineBridge.removeStepAt(stepIndex)
            },
            onDismiss = {
                dismissModalOverlay()
                syncMarkers()
            }
        )

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        runCatching {
            windowManager.addView(modal, params)
            modalOverlayView = modal
        }
    }

    private fun dismissModalOverlay() {
        modalOverlayView?.let { runCatching { windowManager.removeView(it) } }
        modalOverlayView = null
    }
}
