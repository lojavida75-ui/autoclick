package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsAccessibility
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GestureStep
import com.example.data.model.GestureType
import com.example.data.model.ProfileCategory
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.HudBorder
import com.example.ui.theme.MagentaNeon
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ServiceStatusBanner(
    isConnected: Boolean,
    hudVisible: Boolean,
    isRunning: Boolean,
    onOpenAccessibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        isRunning -> AcidLime
        isConnected -> CyanPulse
        else -> AmberWarn
    }
    val statusLabel = when {
        isRunning -> "EXECUTANDO EM TEMPO REAL"
        isConnected -> stringResource(R.string.status_service_active)
        else -> stringResource(R.string.status_service_inactive)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SlateDeep,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.12f), SlateDeep)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                    contentDescription = statusLabel,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (hudVisible) {
                        Text(
                            text = "• FLUTUANTE VISÍVEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPulse
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isConnected) {
                        stringResource(R.string.accessibility_ready_subtitle)
                    } else {
                        stringResource(R.string.accessibility_card_body)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (!isConnected) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = CyanPulse,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Privacidade: leitura de tela desativada",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPulse
                        )
                    }
                }
            }

            if (!isConnected) {
                Button(
                    onClick = onOpenAccessibility,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("accessibility_action_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberWarn,
                        contentColor = ObsidianBase
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Filled.SettingsAccessibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_open_accessibility),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun StepTimelineCard(
    index: Int,
    step: GestureStep,
    totalSteps: Int,
    isHighlighted: Boolean,
    isSelectedInPad: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        isHighlighted -> AcidLime
        step.type == GestureType.SWIPE -> MagentaNeon
        step.type == GestureType.LONG_PRESS -> AcidLime
        else -> CyanPulse
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onSelect)
            .testTag("step_card_${index + 1}"),
        shape = MaterialTheme.shapes.medium,
        color = if (isHighlighted || isSelectedInPad) CarbonElevated else CarbonCard,
        border = BorderStroke(
            width = if (isHighlighted || isSelectedInPad) 1.5.dp else 1.dp,
            color = if (isHighlighted || isSelectedInPad) accent else HudBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.5.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = step.label.ifBlank { step.type.displayName },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = step.type.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = SlateDeep,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onEdit)
                    ) {
                        Text(
                            text = "${step.delayAfterMs} ms • Dur. ${step.durationMs} ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    val coordText = if (step.type == GestureType.SWIPE) {
                        "A→B"
                    } else {
                        "${(step.startX * 100).toInt()}%, ${(step.startY * 100).toInt()}%"
                    }
                    Text(
                        text = coordText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (totalSteps > 1) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = index > 0,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowUpward,
                            contentDescription = "Mover para cima",
                            tint = if (index > 0) TextSecondary else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = index < totalSteps - 1,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDownward,
                            contentDescription = "Mover para baixo",
                            tint = if (index < totalSteps - 1) TextSecondary else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("edit_step_${index + 1}_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Editar ponto",
                        tint = CyanPulse,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (totalSteps > 1) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Excluir ponto",
                            tint = MagentaNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StepEditorDialog(
    index: Int,
    step: GestureStep,
    onDismiss: () -> Unit,
    onSave: (GestureStep) -> Unit
) {
    var label by remember(step) { mutableStateOf(step.label.ifBlank { "Ponto ${index + 1}" }) }
    var gestureType by remember(step) { mutableStateOf(step.type) }
    var delayText by remember(step) { mutableStateOf(step.delayAfterMs.toString()) }
    var durationText by remember(step) { mutableStateOf(step.durationMs.toString()) }

    val minDuration = if (gestureType == GestureType.SWIPE) 60L else 25L
    val parsedDelay = (delayText.toLongOrNull() ?: step.delayAfterMs).coerceIn(25L, 60000L)
    val parsedDuration = (durationText.toLongOrNull() ?: step.durationMs).coerceIn(minDuration, 10000L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateDeep,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Configurar Ponto #${index + 1}",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Nome do ponto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (step.type != GestureType.SWIPE) {
                    Text(
                        text = "Tipo de toque",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(GestureType.TAP, GestureType.LONG_PRESS).forEach { typeOption ->
                            FilterChip(
                                selected = gestureType == typeOption,
                                onClick = {
                                    gestureType = typeOption
                                    val currDur = durationText.toLongOrNull() ?: 45L
                                    if (typeOption == GestureType.LONG_PRESS && currDur < 350L) {
                                        durationText = "500"
                                    } else if (typeOption == GestureType.TAP && currDur > 200L) {
                                        durationText = "45"
                                    }
                                },
                                label = { Text(typeOption.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanPulse.copy(alpha = 0.2f),
                                    selectedLabelColor = CyanPulse
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = delayText,
                    onValueChange = { input ->
                        delayText = input.filter { it.isDigit() }.take(6)
                    },
                    label = { Text("Intervalo após o gesto (ms)") },
                    suffix = { Text("ms", color = CyanPulse) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("step_delay_ms_input")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-200L, -50L, 50L, 200L, 500L).forEach { delta ->
                        OutlinedButton(
                            onClick = {
                                val next = (parsedDelay + delta).coerceIn(25L, 60000L)
                                delayText = next.toString()
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text(if (delta > 0) "+$delta" else "$delta", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { input ->
                        durationText = input.filter { it.isDigit() }.take(5)
                    },
                    label = {
                        Text(
                            if (gestureType == GestureType.SWIPE) {
                                "Duração do deslize (ms)"
                            } else {
                                "Duração pressionada (ms)"
                            }
                        )
                    },
                    suffix = { Text("ms", color = MagentaNeon) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("step_duration_ms_input")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-100L, -25L, 25L, 100L, 250L).forEach { delta ->
                        OutlinedButton(
                            onClick = {
                                val next = (parsedDuration + delta).coerceIn(minDuration, 10000L)
                                durationText = next.toString()
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text(if (delta > 0) "+$delta" else "$delta", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        step.copy(
                            label = label.trim().ifEmpty { "Ponto ${index + 1}" },
                            type = gestureType,
                            delayAfterMs = parsedDelay,
                            durationMs = parsedDuration
                        )
                    )
                },
                modifier = Modifier.testTag("apply_step_ms_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPulse,
                    contentColor = ObsidianBase
                )
            ) {
                Icon(Icons.Filled.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Aplicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaveProfileDialog(
    initialName: String,
    hasActiveProfile: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: ProfileCategory, isFavorite: Boolean, overwriteCurrent: Boolean) -> Unit
) {
    var name by remember { mutableStateOf(if (initialName == "Sessão Rápida") "" else initialName) }
    var category by remember { mutableStateOf(ProfileCategory.CUSTOM) }
    var isFavorite by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateDeep,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.btn_save_profile),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do perfil") },
                    placeholder = { Text("Ex: Farm RPG Tablet") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_name_input")
                )

                Text(
                    text = "Categoria",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPulse.copy(alpha = 0.2f),
                                selectedLabelColor = CyanPulse
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = com.example.ui.theme.AmberWarn,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Definir como favorito",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBase,
                            checkedTrackColor = com.example.ui.theme.AmberWarn
                        )
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasActiveProfile) {
                    OutlinedButton(
                        onClick = {
                            onConfirm(name.ifBlank { initialName }, category, isFavorite, true)
                        }
                    ) {
                        Text("Atualizar")
                    }
                }
                Button(
                    onClick = {
                        onConfirm(name.ifBlank { "Perfil Tablet" }, category, isFavorite, false)
                    },
                    modifier = Modifier.testTag("confirm_save_profile_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPulse,
                        contentColor = ObsidianBase
                    )
                ) {
                    Text("Salvar Novo")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
