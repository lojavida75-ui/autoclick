package com.example.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

internal object OverlayPalette {
    val Obsidian = Color.parseColor("#07090F")
    val Slate = Color.parseColor("#EE0E131F")
    val Card = Color.parseColor("#FF161F33")
    val Border = Color.parseColor("#FF2A3B5E")
    val Cyan = Color.parseColor("#00F0FF")
    val CyanGlow = Color.parseColor("#5500F0FF")
    val Magenta = Color.parseColor("#FF2E93")
    val MagentaGlow = Color.parseColor("#55FF2E93")
    val Lime = Color.parseColor("#39FF14")
    val LimeGlow = Color.parseColor("#5539FF14")
    val Crimson = Color.parseColor("#FF3B5C")
    val TextPrimary = Color.parseColor("#F2F6FF")
    val TextSecondary = Color.parseColor("#94A3C4")
}

internal fun Context.dp(value: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

internal fun makeRoundedBg(
    fillColor: Int,
    strokeColor: Int,
    radiusPx: Float,
    strokeWidthPx: Int
): GradientDrawable {
    return GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = radiusPx
        setColor(fillColor)
        setStroke(strokeWidthPx, strokeColor)
    }
}

internal class NeonOrbView(context: Context) : View(context) {

    var isRunning: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    var cycleCount: Int = 0
        set(value) {
            field = value
            invalidate()
        }

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.Slate
        style = Paint.Style.FILL
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dp(6f).toFloat()
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dp(2.5f).toFloat()
    }

    private val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val actionLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private val playPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = (minOf(width, height) / 2f) - context.dp(6f)

        val accent = if (isRunning) OverlayPalette.Lime else OverlayPalette.Cyan
        val glow = if (isRunning) OverlayPalette.LimeGlow else OverlayPalette.CyanGlow

        glowPaint.color = glow
        canvas.drawCircle(cx, cy, radius, glowPaint)

        canvas.drawCircle(cx, cy, radius, corePaint)

        ringPaint.color = accent
        canvas.drawCircle(cx, cy, radius, ringPaint)

        symbolPaint.color = accent
        val iconCy = cy - radius * 0.18f
        if (isRunning) {
            val barW = radius * 0.18f
            val barH = radius * 0.50f
            val gap = radius * 0.13f
            canvas.drawRoundRect(
                cx - gap - barW,
                iconCy - barH / 2f,
                cx - gap,
                iconCy + barH / 2f,
                4f,
                4f,
                symbolPaint
            )
            canvas.drawRoundRect(
                cx + gap,
                iconCy - barH / 2f,
                cx + gap + barW,
                iconCy + barH / 2f,
                4f,
                4f,
                symbolPaint
            )
        } else {
            val s = radius * 0.34f
            playPath.reset()
            playPath.moveTo(cx - s * 0.55f, iconCy - s * 0.85f)
            playPath.lineTo(cx + s * 0.95f, iconCy)
            playPath.lineTo(cx - s * 0.55f, iconCy + s * 0.85f)
            playPath.close()
            canvas.drawPath(playPath, symbolPaint)
        }

        actionLabelPaint.color = accent
        actionLabelPaint.textSize = (radius * 0.31f).coerceAtLeast(context.dp(8f).toFloat())
        val label = if (isRunning) "PAUSAR" else "INICIAR"
        canvas.drawText(label, cx, cy + radius * 0.58f, actionLabelPaint)
    }
}

internal class TargetHandleView(
    context: Context,
    val stepIndex: Int,
    val labelText: String,
    val isSwipeHandle: Boolean,
    val isLongPress: Boolean
) : View(context) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.Slate
        style = Paint.Style.FILL
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSwipeHandle) OverlayPalette.MagentaGlow else OverlayPalette.CyanGlow
        style = Paint.Style.STROKE
        strokeWidth = context.dp(5f).toFloat()
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSwipeHandle) OverlayPalette.Magenta else OverlayPalette.Cyan
        style = Paint.Style.STROKE
        strokeWidth = context.dp(2.2f).toFloat()
    }

    private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSwipeHandle) OverlayPalette.Magenta else OverlayPalette.Cyan
        style = Paint.Style.STROKE
        strokeWidth = context.dp(1.5f).toFloat()
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.TextPrimary
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = context.dp(13f).toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = (minOf(width, height) / 2f) - context.dp(5f)

        canvas.drawCircle(cx, cy, r, glowPaint)
        canvas.drawCircle(cx, cy, r, bgPaint)
        canvas.drawCircle(cx, cy, r, borderPaint)

        // Subtle outer crosshair ticks
        val tick = context.dp(4f).toFloat()
        canvas.drawLine(cx - r - tick, cy, cx - r + tick, cy, crosshairPaint)
        canvas.drawLine(cx + r - tick, cy, cx + r + tick, cy, crosshairPaint)
        canvas.drawLine(cx, cy - r - tick, cx, cy - r + tick, crosshairPaint)
        canvas.drawLine(cx, cy + r - tick, cx, cy + r + tick, crosshairPaint)

        if (isLongPress && !isSwipeHandle) {
            borderPaint.color = OverlayPalette.Lime
            canvas.drawCircle(cx, cy, r * 0.78f, crosshairPaint)
        }

        val yOffset = (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(labelText, cx, cy - yOffset, textPaint)
    }
}

internal class VectorConnectorOverlayView(context: Context) : View(context) {

    private var steps: List<GestureStep> = emptyList()
    private var showTrails: Boolean = true
    private var isRunning: Boolean = false

    private val swipeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.MagentaGlow
        style = Paint.Style.STROKE
        strokeWidth = context.dp(8f).toFloat()
        strokeCap = Paint.Cap.ROUND
    }

    private val swipePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.Magenta
        style = Paint.Style.STROKE
        strokeWidth = context.dp(2.5f).toFloat()
        strokeCap = Paint.Cap.ROUND
    }

    private val arrowFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.Magenta
        style = Paint.Style.FILL
    }

    private val sequencePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OverlayPalette.Cyan
        style = Paint.Style.STROKE
        strokeWidth = context.dp(1.8f).toFloat()
        pathEffect = DashPathEffect(floatArrayOf(context.dp(8f).toFloat(), context.dp(6f).toFloat()), 0f)
    }

    private val arrowPath = Path()

    fun updateState(newSteps: List<GestureStep>, trailsEnabled: Boolean, running: Boolean) {
        steps = newSteps
        showTrails = trailsEnabled
        isRunning = running
        alpha = if (running) 0.35f else 0.95f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!showTrails || width <= 0 || height <= 0 || steps.isEmpty()) return

        // Draw multi-point sequence trail lines
        if (steps.size > 1) {
            for (i in 0 until steps.size - 1) {
                val curr = steps[i]
                val next = steps[i + 1]
                val x1 = (if (curr.type == GestureType.SWIPE) curr.endX else curr.startX) * width
                val y1 = (if (curr.type == GestureType.SWIPE) curr.endY else curr.startY) * height
                val x2 = next.startX * width
                val y2 = next.startY * height
                canvas.drawLine(x1, y1, x2, y2, sequencePaint)
            }
        }

        // Draw swipe directional vector arrows
        for (step in steps) {
            if (step.type == GestureType.SWIPE) {
                val sx = step.startX * width
                val sy = step.startY * height
                val ex = step.endX * width
                val ey = step.endY * height
                canvas.drawLine(sx, sy, ex, ey, swipeGlowPaint)
                canvas.drawLine(sx, sy, ex, ey, swipePaint)

                val angle = atan2((ey - sy).toDouble(), (ex - sx).toDouble())
                val headLen = context.dp(13f).toFloat()
                val spread = Math.toRadians(28.0)

                val ax1 = ex - headLen * cos(angle - spread).toFloat()
                val ay1 = ey - headLen * sin(angle - spread).toFloat()
                val ax2 = ex - headLen * cos(angle + spread).toFloat()
                val ay2 = ey - headLen * sin(angle + spread).toFloat()

                arrowPath.reset()
                arrowPath.moveTo(ex, ey)
                arrowPath.lineTo(ax1, ay1)
                arrowPath.lineTo(ax2, ay2)
                arrowPath.close()
                canvas.drawPath(arrowPath, arrowFillPaint)
            }
        }
    }
}

internal fun buildExpandableMenuView(
    context: Context,
    profileName: String,
    isRunning: Boolean,
    targetsHidden: Boolean,
    executedCycles: Int,
    targetCycles: Int,
    stepCount: Int,
    onToggleRun: () -> Unit,
    onAddTap: () -> Unit,
    onAddSwipe: () -> Unit,
    onRemoveLast: () -> Unit,
    onToggleTargets: () -> Unit,
    onPickProfile: () -> Unit,
    onOpenApp: () -> Unit,
    onCloseHud: () -> Unit
): LinearLayout {
    val pad = context.dp(12f)
    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(pad, pad, pad, pad)
        background = makeRoundedBg(
            fillColor = OverlayPalette.Slate,
            strokeColor = if (isRunning) OverlayPalette.Lime else OverlayPalette.Cyan,
            radiusPx = context.dp(18f).toFloat(),
            strokeWidthPx = context.dp(1.5f)
        )
    }

    val header = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(context.dp(4f), 0, context.dp(4f), context.dp(8f))
    }
    val titleView = TextView(context).apply {
        text = profileName
        setTextColor(OverlayPalette.TextPrimary)
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        maxLines = 1
    }
    val cycleLabel = if (targetCycles == 0) "$executedCycles / ∞" else "$executedCycles / $targetCycles"
    val telemetryView = TextView(context).apply {
        text = "$stepCount ponto(s) • Ciclos: $cycleLabel"
        setTextColor(if (isRunning) OverlayPalette.Lime else OverlayPalette.TextSecondary)
        textSize = 11f
        typeface = Typeface.MONOSPACE
    }
    header.addView(titleView)
    header.addView(telemetryView)
    root.addView(header)

    fun addActionButton(
        label: String,
        accentColor: Int,
        fillColor: Int = OverlayPalette.Card,
        onClick: () -> Unit
    ) {
        val btn = TextView(context).apply {
            text = label
            setTextColor(accentColor)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            minHeight = context.dp(44f)
            setPadding(context.dp(14f), context.dp(8f), context.dp(14f), context.dp(8f))
            background = makeRoundedBg(
                fillColor = fillColor,
                strokeColor = accentColor,
                radiusPx = context.dp(11f).toFloat(),
                strokeWidthPx = context.dp(1f)
            )
            setOnClickListener { onClick() }
        }
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = context.dp(6f)
        }
        root.addView(btn, lp)
    }

    addActionButton(
        label = if (isRunning) "❚❚ Pausar Execução" else "▶ Iniciar Cliques",
        accentColor = if (isRunning) OverlayPalette.Crimson else OverlayPalette.Lime,
        onClick = onToggleRun
    )

    // Quick row for + Tap / + Swipe
    val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val rowLp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = context.dp(6f) }

    fun makeSmallChip(text: String, color: Int, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(color)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            minHeight = context.dp(44f)
            setPadding(context.dp(10f), context.dp(6f), context.dp(10f), context.dp(6f))
            background = makeRoundedBg(
                fillColor = OverlayPalette.Card,
                strokeColor = color,
                radiusPx = context.dp(10f).toFloat(),
                strokeWidthPx = context.dp(1f)
            )
            setOnClickListener { onClick() }
        }
    }

    val chipLp1 = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
        marginEnd = context.dp(4f)
    }
    val chipLp2 = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
        marginStart = context.dp(4f)
    }
    row.addView(makeSmallChip("+ Toque", OverlayPalette.Cyan, onAddTap), chipLp1)
    row.addView(makeSmallChip("+ Deslize", OverlayPalette.Magenta, onAddSwipe), chipLp2)
    root.addView(row, rowLp)

    addActionButton(
        label = "－ Remover Último",
        accentColor = OverlayPalette.TextSecondary,
        onClick = onRemoveLast
    )
    addActionButton(
        label = if (targetsHidden) "◉ Mostrar Alvos" else "◎ Ocultar Alvos",
        accentColor = OverlayPalette.Cyan,
        onClick = onToggleTargets
    )
    addActionButton(
        label = "▤ Trocar Perfil",
        accentColor = OverlayPalette.TextPrimary,
        onClick = onPickProfile
    )
    addActionButton(
        label = "⊞ Abrir PulseClick",
        accentColor = OverlayPalette.TextSecondary,
        onClick = onOpenApp
    )
    addActionButton(
        label = "✕ Fechar Botão Flutuante",
        accentColor = OverlayPalette.Crimson,
        onClick = onCloseHud
    )

    return root
}

internal fun buildStepQuickEditView(
    context: Context,
    step: GestureStep,
    canDelete: Boolean,
    onUpdate: (GestureStep) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
): FrameLayout {
    var working = step

    val backdrop = FrameLayout(context).apply {
        setBackgroundColor(Color.parseColor("#88000000"))
        setOnClickListener { onDismiss() }
    }

    val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val p = context.dp(18f)
        setPadding(p, p, p, p)
        background = makeRoundedBg(
            fillColor = OverlayPalette.Slate,
            strokeColor = if (step.type == GestureType.SWIPE) OverlayPalette.Magenta else OverlayPalette.Cyan,
            radiusPx = context.dp(20f).toFloat(),
            strokeWidthPx = context.dp(1.5f)
        )
        setOnClickListener { /* consume */ }
    }

    val title = TextView(context).apply {
        text = "Ponto #${step.orderIndex + 1} — ${step.type.displayName}"
        setTextColor(OverlayPalette.TextPrimary)
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
    }
    card.addView(title)

    val delayValueView = TextView(context).apply {
        setTextColor(OverlayPalette.Cyan)
        textSize = 14f
        typeface = Typeface.MONOSPACE
        setPadding(0, context.dp(12f), 0, context.dp(6f))
    }
    val durationValueView = TextView(context).apply {
        setTextColor(OverlayPalette.Magenta)
        textSize = 14f
        typeface = Typeface.MONOSPACE
        setPadding(0, context.dp(12f), 0, context.dp(6f))
    }

    fun refreshLabels() {
        delayValueView.text = "Intervalo após gesto: ${working.delayAfterMs} ms"
        durationValueView.text = if (working.type == GestureType.SWIPE) {
            "Duração do deslize: ${working.durationMs} ms"
        } else {
            "Duração do toque: ${working.durationMs} ms"
        }
    }
    refreshLabels()

    fun makeStepperRow(deltas: List<Long>, onDelta: (Long) -> Unit): LinearLayout {
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        deltas.forEachIndexed { idx, delta ->
            val label = if (delta > 0) "+$delta" else "$delta"
            val btn = TextView(context).apply {
                text = label
                setTextColor(OverlayPalette.TextPrimary)
                textSize = 12f
                typeface = Typeface.MONOSPACE
                gravity = Gravity.CENTER
                minHeight = context.dp(42f)
                background = makeRoundedBg(
                    fillColor = OverlayPalette.Card,
                    strokeColor = OverlayPalette.Border,
                    radiusPx = context.dp(8f).toFloat(),
                    strokeWidthPx = context.dp(1f)
                )
                setOnClickListener { onDelta(delta) }
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (idx > 0) marginStart = context.dp(6f)
            }
            row.addView(btn, lp)
        }
        return row
    }

    card.addView(delayValueView)
    card.addView(makeStepperRow(listOf(-100L, -25L, 25L, 100L)) { d ->
        working = working.copy(delayAfterMs = (working.delayAfterMs + d).coerceIn(25L, 60000L))
        refreshLabels()
        onUpdate(working)
    })

    card.addView(durationValueView)
    card.addView(makeStepperRow(listOf(-100L, -20L, 20L, 100L)) { d ->
        val minDur = if (working.type == GestureType.SWIPE) 60L else 25L
        working = working.copy(durationMs = (working.durationMs + d).coerceIn(minDur, 10000L))
        refreshLabels()
        onUpdate(working)
    })

    if (step.type != GestureType.SWIPE) {
        val modeBtn = TextView(context).apply {
            text = if (working.type == GestureType.LONG_PRESS) {
                "Modo: Toque Longo (toque para alternar)"
            } else {
                "Modo: Toque Rápido (toque para alternar)"
            }
            setTextColor(OverlayPalette.Lime)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            minHeight = context.dp(44f)
            setPadding(context.dp(10f), context.dp(8f), context.dp(10f), context.dp(8f))
            background = makeRoundedBg(
                fillColor = OverlayPalette.Card,
                strokeColor = OverlayPalette.Lime,
                radiusPx = context.dp(10f).toFloat(),
                strokeWidthPx = context.dp(1f)
            )
            setOnClickListener {
                working = if (working.type == GestureType.TAP) {
                    working.copy(type = GestureType.LONG_PRESS, durationMs = maxOf(working.durationMs, 450L))
                } else {
                    working.copy(type = GestureType.TAP, durationMs = 45L)
                }
                text = if (working.type == GestureType.LONG_PRESS) {
                    "Modo: Toque Longo (toque para alternar)"
                } else {
                    "Modo: Toque Rápido (toque para alternar)"
                }
                refreshLabels()
                onUpdate(working)
            }
        }
        card.addView(modeBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = context.dp(12f) })
    }

    val footer = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
    val footerLp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = context.dp(14f) }

    if (canDelete) {
        val delBtn = TextView(context).apply {
            text = "Excluir"
            setTextColor(OverlayPalette.Crimson)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            minHeight = context.dp(44f)
            background = makeRoundedBg(
                fillColor = OverlayPalette.Card,
                strokeColor = OverlayPalette.Crimson,
                radiusPx = context.dp(10f).toFloat(),
                strokeWidthPx = context.dp(1f)
            )
            setOnClickListener { onDelete() }
        }
        footer.addView(delBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginEnd = context.dp(6f)
        })
    }

    val doneBtn = TextView(context).apply {
        text = "Concluir"
        setTextColor(OverlayPalette.Obsidian)
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        minHeight = context.dp(44f)
        background = makeRoundedBg(
            fillColor = OverlayPalette.Cyan,
            strokeColor = OverlayPalette.Cyan,
            radiusPx = context.dp(10f).toFloat(),
            strokeWidthPx = context.dp(1f)
        )
        setOnClickListener { onDismiss() }
    }
    footer.addView(doneBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
    card.addView(footer, footerLp)

    val cardLp = FrameLayout.LayoutParams(
        context.dp(340f),
        FrameLayout.LayoutParams.WRAP_CONTENT,
        Gravity.CENTER
    )
    backdrop.addView(card, cardLp)
    return backdrop
}

internal fun buildFloatingProfilePickerView(
    context: Context,
    profiles: List<MacroProfile>,
    onSelect: (MacroProfile) -> Unit,
    onDismiss: () -> Unit
): FrameLayout {
    val backdrop = FrameLayout(context).apply {
        setBackgroundColor(Color.parseColor("#88000000"))
        setOnClickListener { onDismiss() }
    }

    val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val p = context.dp(18f)
        setPadding(p, p, p, p)
        background = makeRoundedBg(
            fillColor = OverlayPalette.Slate,
            strokeColor = OverlayPalette.Cyan,
            radiusPx = context.dp(20f).toFloat(),
            strokeWidthPx = context.dp(1.5f)
        )
        setOnClickListener { /* consume */ }
    }

    val title = TextView(context).apply {
        text = "Carregar Perfil Salvo"
        setTextColor(OverlayPalette.TextPrimary)
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
    }
    card.addView(title)

    val scroll = ScrollView(context)
    val listContainer = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, context.dp(10f), 0, context.dp(10f))
    }

    if (profiles.isEmpty()) {
        val empty = TextView(context).apply {
            text = "Nenhum perfil salvo ainda. Salve uma configuração dentro do aplicativo PulseClick."
            setTextColor(OverlayPalette.TextSecondary)
            textSize = 13f
            setPadding(0, context.dp(12f), 0, context.dp(12f))
        }
        listContainer.addView(empty)
    } else {
        profiles.forEach { profile ->
            val item = TextView(context).apply {
                text = "${profile.name}  •  ${profile.mode.displayName} (${profile.steps.size} pts)"
                setTextColor(OverlayPalette.TextPrimary)
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER_VERTICAL
                minHeight = context.dp(46f)
                setPadding(context.dp(12f), context.dp(8f), context.dp(12f), context.dp(8f))
                background = makeRoundedBg(
                    fillColor = OverlayPalette.Card,
                    strokeColor = OverlayPalette.Border,
                    radiusPx = context.dp(10f).toFloat(),
                    strokeWidthPx = context.dp(1f)
                )
                setOnClickListener { onSelect(profile) }
            }
            listContainer.addView(item, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = context.dp(8f) })
        }
    }

    scroll.addView(listContainer)
    card.addView(scroll, LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        context.dp(240f)
    ))

    val closeBtn = TextView(context).apply {
        text = "Fechar"
        setTextColor(OverlayPalette.Cyan)
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        minHeight = context.dp(44f)
        background = makeRoundedBg(
            fillColor = OverlayPalette.Card,
            strokeColor = OverlayPalette.Cyan,
            radiusPx = context.dp(10f).toFloat(),
            strokeWidthPx = context.dp(1f)
        )
        setOnClickListener { onDismiss() }
    }
    card.addView(closeBtn)

    backdrop.addView(card, FrameLayout.LayoutParams(
        context.dp(360f),
        FrameLayout.LayoutParams.WRAP_CONTENT,
        Gravity.CENTER
    ))
    return backdrop
}
