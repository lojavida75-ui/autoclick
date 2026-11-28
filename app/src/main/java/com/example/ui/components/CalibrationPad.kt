package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.HudBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MagentaNeon
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class DragHandleTarget(
    val stepIndex: Int,
    val isEndHandle: Boolean
)

@Composable
fun TacticalCalibrationPad(
    steps: List<GestureStep>,
    selectedStepIndex: Int,
    simulatingStepIndex: Int?,
    simulatedTapHits: Int,
    showTrails: Boolean,
    onSelectStep: (Int) -> Unit,
    onMoveHandle: (stepIndex: Int, isEndHandle: Boolean, normX: Float, normY: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "simPulse")
    val pulseFraction by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    var activeDrag by remember { mutableStateOf<DragHandleTarget?>(null) }
    var dragIndex by remember { mutableIntStateOf(-1) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tactical_calibration_pad"),
        shape = MaterialTheme.shapes.large,
        color = ObsidianBase,
        border = BorderStroke(1.2.dp, HudBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Arraste os alvos ou toque na prévia para posicionar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (simulatingStepIndex != null) {
                    Surface(
                        color = AcidLime.copy(alpha = 0.16f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, AcidLime)
                    ) {
                        Text(
                            text = "SIMULAÇÃO • $simulatedTapHits",
                            style = MaterialTheme.typography.labelSmall,
                            color = AcidLime,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(steps, selectedStepIndex) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val hitRadius = 38.dp.toPx()

                                // Check if tapped near an existing handle
                                var hitStep = -1
                                steps.forEachIndexed { idx, s ->
                                    val sx = s.startX * w
                                    val sy = s.startY * h
                                    if (hypot(tapOffset.x - sx, tapOffset.y - sy) <= hitRadius) {
                                        hitStep = idx
                                    } else if (s.type == GestureType.SWIPE) {
                                        val ex = s.endX * w
                                        val ey = s.endY * h
                                        if (hypot(tapOffset.x - ex, tapOffset.y - ey) <= hitRadius) {
                                            hitStep = idx
                                        }
                                    }
                                }
                                if (hitStep >= 0) {
                                    onSelectStep(hitStep)
                                } else if (steps.isNotEmpty()) {
                                    val targetIdx = selectedStepIndex.coerceIn(steps.indices)
                                    val nx = (tapOffset.x / w).coerceIn(0.04f, 0.96f)
                                    val ny = (tapOffset.y / h).coerceIn(0.06f, 0.94f)
                                    onMoveHandle(targetIdx, false, nx, ny)
                                }
                            }
                        }
                        .pointerInput(steps) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val hitRadius = 42.dp.toPx()
                                    var bestDist = Float.MAX_VALUE
                                    var found: DragHandleTarget? = null

                                    steps.forEachIndexed { idx, s ->
                                        val ds = hypot(startOffset.x - s.startX * w, startOffset.y - s.startY * h)
                                        if (ds <= hitRadius && ds < bestDist) {
                                            bestDist = ds
                                            found = DragHandleTarget(idx, false)
                                        }
                                        if (s.type == GestureType.SWIPE) {
                                            val de = hypot(startOffset.x - s.endX * w, startOffset.y - s.endY * h)
                                            if (de <= hitRadius && de < bestDist) {
                                                bestDist = de
                                                found = DragHandleTarget(idx, true)
                                            }
                                        }
                                    }
                                    activeDrag = found
                                    found?.let {
                                        dragIndex = it.stepIndex
                                        onSelectStep(it.stepIndex)
                                    }
                                },
                                onDragEnd = {
                                    activeDrag = null
                                    dragIndex = -1
                                },
                                onDragCancel = {
                                    activeDrag = null
                                    dragIndex = -1
                                },
                                onDrag = { change, _ ->
                                    val handle = activeDrag ?: return@detectDragGestures
                                    change.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val nx = (change.position.x / w).coerceIn(0.04f, 0.96f)
                                    val ny = (change.position.y / h).coerceIn(0.06f, 0.94f)
                                    onMoveHandle(handle.stepIndex, handle.isEndHandle, nx, ny)
                                }
                            )
                        }
                ) {
                    // Draw cyber tablet frame & tactical grid
                    drawRect(color = SlateDeep)
                    val cols = 8
                    val rows = 5
                    val gridColor = HudBorder.copy(alpha = 0.55f)
                    for (c in 1 until cols) {
                        val x = size.width * c / cols
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    }
                    for (r in 1 until rows) {
                        val y = size.height * r / rows
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }
                    drawRect(color = HudBorder, style = Stroke(width = 2f))

                    // Draw sequence connectors
                    if (showTrails && steps.size > 1) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                        for (i in 0 until steps.size - 1) {
                            val curr = steps[i]
                            val next = steps[i + 1]
                            val p1 = Offset(
                                (if (curr.type == GestureType.SWIPE) curr.endX else curr.startX) * size.width,
                                (if (curr.type == GestureType.SWIPE) curr.endY else curr.startY) * size.height
                            )
                            val p2 = Offset(next.startX * size.width, next.startY * size.height)
                            drawLine(
                                color = CyanPulse.copy(alpha = 0.55f),
                                start = p1,
                                end = p2,
                                strokeWidth = 2.5f,
                                pathEffect = dash
                            )
                        }
                    }

                    // Draw steps
                    steps.forEachIndexed { index, step ->
                        val isActiveSim = simulatingStepIndex == index
                        val isSelected = selectedStepIndex == index || dragIndex == index

                        if (step.type == GestureType.SWIPE) {
                            val start = Offset(step.startX * size.width, step.startY * size.height)
                            val end = Offset(step.endX * size.width, step.endY * size.height)

                            drawLine(
                                color = MagentaNeon.copy(alpha = 0.25f),
                                start = start,
                                end = end,
                                strokeWidth = 14f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = if (isActiveSim) AcidLime else MagentaNeon,
                                start = start,
                                end = end,
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )

                            // Arrowhead
                            val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
                            val headLen = 16.dp.toPx()
                            val spread = Math.toRadians(28.0)
                            val arrowPath = Path().apply {
                                moveTo(end.x, end.y)
                                lineTo(
                                    end.x - headLen * cos(angle - spread).toFloat(),
                                    end.y - headLen * sin(angle - spread).toFloat()
                                )
                                lineTo(
                                    end.x - headLen * cos(angle + spread).toFloat(),
                                    end.y - headLen * sin(angle + spread).toFloat()
                                )
                                close()
                            }
                            drawPath(arrowPath, color = if (isActiveSim) AcidLime else MagentaNeon)

                            drawTargetNode(
                                center = start,
                                label = "${index + 1}A",
                                accent = if (isActiveSim) AcidLime else MagentaNeon,
                                selected = isSelected,
                                simPulseFraction = if (isActiveSim) pulseFraction else null,
                                textMeasurer = textMeasurer
                            )
                            drawTargetNode(
                                center = end,
                                label = "${index + 1}B",
                                accent = if (isActiveSim) AcidLime else MagentaNeon,
                                selected = isSelected,
                                simPulseFraction = null,
                                textMeasurer = textMeasurer
                            )
                        } else {
                            val center = Offset(step.startX * size.width, step.startY * size.height)
                            val nodeColor = when {
                                isActiveSim -> AcidLime
                                step.type == GestureType.LONG_PRESS -> AcidLime
                                else -> CyanPulse
                            }
                            drawTargetNode(
                                center = center,
                                label = "${index + 1}",
                                accent = nodeColor,
                                selected = isSelected,
                                simPulseFraction = if (isActiveSim) pulseFraction else null,
                                textMeasurer = textMeasurer
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTargetNode(
    center: Offset,
    label: String,
    accent: Color,
    selected: Boolean,
    simPulseFraction: Float?,
    textMeasurer: TextMeasurer
) {
    val radius = if (selected) 21.dp.toPx() else 18.dp.toPx()

    if (simPulseFraction != null) {
        val pulseR = radius + (24.dp.toPx() * simPulseFraction)
        drawCircle(
            color = AcidLime.copy(alpha = (1f - simPulseFraction) * 0.7f),
            radius = pulseR,
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )
    }

    drawCircle(
        color = accent.copy(alpha = 0.25f),
        radius = radius + 6.dp.toPx(),
        center = center
    )
    drawCircle(
        color = CarbonCard,
        radius = radius,
        center = center
    )
    drawCircle(
        color = accent,
        radius = radius,
        center = center,
        style = Stroke(width = if (selected) 3.dp.toPx() else 2.dp.toPx())
    )

    val layoutResult = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFontFamily
        )
    )
    drawText(
        textLayoutResult = layoutResult,
        topLeft = Offset(
            center.x - layoutResult.size.width / 2f,
            center.y - layoutResult.size.height / 2f
        )
    )
}
