package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AutomationMode
import com.example.data.model.GestureType
import com.example.data.model.MacroProfile
import com.example.data.model.ProfileCategory
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.HudBorder
import com.example.ui.theme.MagentaNeon
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ProfileFilter
import com.example.ui.viewmodel.ProfilesUiState

@Composable
fun ProfilesScreen(
    state: ProfilesUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ProfileFilter) -> Unit,
    onLoadProfile: (MacroProfile) -> Unit,
    onToggleFavorite: (MacroProfile) -> Unit,
    onDuplicateProfile: (MacroProfile) -> Unit,
    onUpdateFullProfile: (MacroProfile) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onCreateProfile: (String, ProfileCategory, AutomationMode, Long, Long, Boolean, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rootView = LocalView.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<MacroProfile?>(null) }
    var deletingProfile by remember { mutableStateOf<MacroProfile?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ARQUIVO LOCAL (SEM INTERNET)",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanPulse
                )
                Text(
                    text = stringResource(R.string.profiles_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("new_profile_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPulse,
                    contentColor = ObsidianBase
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Novo Perfil", style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(stringResource(R.string.profiles_search_hint)) },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = CyanPulse)
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_search_input")
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ProfileFilter.entries) { filter ->
                FilterChip(
                    selected = state.selectedFilter == filter,
                    onClick = { onFilterChange(filter) },
                    label = { Text(filter.label) },
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPulse.copy(alpha = 0.2f),
                        selectedLabelColor = CyanPulse
                    )
                )
            }
        }

        if (state.profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = CarbonCard,
                    border = BorderStroke(1.dp, HudBorder),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CyanPulse.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmarks,
                                contentDescription = null,
                                tint = CyanPulse,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.profiles_empty_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.profiles_empty_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        OutlinedButton(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            border = BorderStroke(1.dp, CyanPulse)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = CyanPulse)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Criar Primeiro Perfil", color = CyanPulse)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.profiles, key = { it.id }) { profile ->
                    ProfileCard(
                        profile = profile,
                        isActive = state.activeProfileId == profile.id,
                        onLoad = { onLoadProfile(profile) },
                        onToggleFavorite = { onToggleFavorite(profile) },
                        onDuplicate = { onDuplicateProfile(profile) },
                        onEdit = { editingProfile = profile },
                        onDelete = { deletingProfile = profile }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateProfileDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, category, mode, intervalMs, durationMs, isFavorite ->
                val w = rootView.width.coerceAtLeast(1200)
                val h = rootView.height.coerceAtLeast(800)
                onCreateProfile(name, category, mode, intervalMs, durationMs, isFavorite, w, h)
                showCreateDialog = false
            }
        )
    }

    editingProfile?.let { target ->
        EditSavedProfileDialog(
            profile = target,
            onDismiss = { editingProfile = null },
            onConfirm = { updated ->
                onUpdateFullProfile(updated)
                editingProfile = null
            }
        )
    }

    deletingProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProfile = null },
            containerColor = SlateDeep,
            title = { Text("Excluir Perfil?", color = TextPrimary) },
            text = {
                Text(
                    "O perfil \"${target.name}\" e seus ${target.steps.size} pontos salvos serão removidos deste tablet.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProfile(target.id)
                        deletingProfile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                ) {
                    Text("Excluir", color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProfile = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileCard(
    profile: MacroProfile,
    isActive: Boolean,
    onLoad: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDuplicate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val modeAccent = when (profile.mode) {
        AutomationMode.SINGLE_TARGET -> CyanPulse
        AutomationMode.MULTI_POINT -> AcidLime
        AutomationMode.SWIPE -> MagentaNeon
    }

    val borderColor = when {
        isActive -> CyanPulse
        profile.isFavorite -> AmberWarn.copy(alpha = 0.55f)
        else -> HudBorder
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = CarbonCard,
        border = BorderStroke(
            width = if (isActive || profile.isFavorite) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = modeAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = profile.mode.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = modeAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = SlateDeep,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = profile.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("favorite_profile_${profile.id}_button")
                ) {
                    Icon(
                        imageVector = if (profile.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favoritar",
                        tint = if (profile.isFavorite) AmberWarn else TextSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val cycleInfo = if (profile.targetCycles == 0) "Ciclos ∞" else "${profile.targetCycles} ciclos"
                Text(
                    text = "${profile.steps.size} ponto(s) • $cycleInfo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                val firstStep = profile.steps.firstOrNull()
                if (firstStep != null) {
                    Surface(
                        color = SlateDeep,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onEdit)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${firstStep.delayAfterMs} ms • Dur. ${firstStep.durationMs} ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanPulse
                            )
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = CyanPulse,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onLoad,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("load_profile_${profile.id}_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) AcidLime else CyanPulse,
                        contentColor = ObsidianBase
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isActive) "Ativo no Painel" else "Carregar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("edit_profile_${profile.id}_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar perfil e ms", tint = CyanPulse, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDuplicate, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicar", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Excluir", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateProfileDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, ProfileCategory, AutomationMode, Long, Long, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ProfileCategory.CUSTOM) }
    var mode by remember { mutableStateOf(AutomationMode.MULTI_POINT) }
    var intervalText by remember { mutableStateOf("300") }
    var durationText by remember { mutableStateOf("45") }
    var isFavorite by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateDeep,
        title = { Text("Criar Novo Perfil", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do perfil") },
                    placeholder = { Text("Ex: Arena Tablet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Categoria", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPulse.copy(alpha = 0.2f),
                                selectedLabelColor = CyanPulse
                            )
                        )
                    }
                }
                Text("Modo inicial", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AutomationMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = {
                                mode = m
                                if (m == AutomationMode.SWIPE && (durationText.toLongOrNull() ?: 0L) < 100L) {
                                    durationText = "380"
                                } else if (m != AutomationMode.SWIPE && durationText == "380") {
                                    durationText = "45"
                                }
                            },
                            label = { Text(m.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MagentaNeon.copy(alpha = 0.2f),
                                selectedLabelColor = MagentaNeon
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = intervalText,
                        onValueChange = { intervalText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Intervalo (ms)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Duração (ms)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Definir como favorito", color = TextPrimary)
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBase,
                            checkedTrackColor = AmberWarn
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val intervalMs = intervalText.toLongOrNull() ?: 300L
                    val durationMs = durationText.toLongOrNull() ?: 45L
                    onConfirm(name.ifBlank { "Perfil Tablet" }, category, mode, intervalMs, durationMs, isFavorite)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPulse, contentColor = ObsidianBase)
            ) {
                Text("Criar")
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
private fun EditSavedProfileDialog(
    profile: MacroProfile,
    onDismiss: () -> Unit,
    onConfirm: (MacroProfile) -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var category by remember(profile) { mutableStateOf(profile.category) }
    var isFavorite by remember(profile) { mutableStateOf(profile.isFavorite) }
    var cyclesText by remember(profile) { mutableStateOf(profile.targetCycles.toString()) }

    var stepDelays by remember(profile) {
        mutableStateOf(profile.steps.map { it.delayAfterMs.toString() })
    }
    var stepDurations by remember(profile) {
        mutableStateOf(profile.steps.map { it.durationMs.toString() })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateDeep,
        title = {
            Text(
                text = "Editar Perfil e Milissegundos (ms)",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do perfil") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Categoria", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPulse.copy(alpha = 0.2f),
                                selectedLabelColor = CyanPulse
                            )
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = cyclesText,
                        onValueChange = { cyclesText = it.filter(Char::isDigit).take(5) },
                        label = { Text("Ciclos (0 = ∞)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Favorito", style = MaterialTheme.typography.labelSmall, color = AmberWarn)
                        Switch(
                            checked = isFavorite,
                            onCheckedChange = { isFavorite = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBase,
                                checkedTrackColor = AmberWarn
                            )
                        )
                    }
                }

                Text(
                    text = "Tempos dos Pontos (ms)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanPulse
                )

                profile.steps.forEachIndexed { idx, step ->
                    val delayStr = stepDelays.getOrElse(idx) { step.delayAfterMs.toString() }
                    val durStr = stepDurations.getOrElse(idx) { step.durationMs.toString() }
                    val minDur = if (step.type == GestureType.SWIPE) 60L else 25L

                    Surface(
                        color = CarbonCard,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, HudBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "#${idx + 1} • ${step.label.ifBlank { step.type.displayName }} (${step.type.displayName})",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = delayStr,
                                    onValueChange = { input ->
                                        val clean = input.filter(Char::isDigit).take(6)
                                        stepDelays = stepDelays.toMutableList().apply { set(idx, clean) }
                                    },
                                    label = { Text("Intervalo (ms)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("edit_profile_step_${idx + 1}_delay_input")
                                )
                                OutlinedTextField(
                                    value = durStr,
                                    onValueChange = { input ->
                                        val clean = input.filter(Char::isDigit).take(5)
                                        stepDurations = stepDurations.toMutableList().apply { set(idx, clean) }
                                    },
                                    label = { Text("Duração (ms)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("edit_profile_step_${idx + 1}_duration_input")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(-50L, 50L).forEach { delta ->
                                    OutlinedButton(
                                        onClick = {
                                            val curr = (delayStr.toLongOrNull() ?: step.delayAfterMs)
                                            val next = (curr + delta).coerceIn(25L, 60000L)
                                            stepDelays = stepDelays.toMutableList().apply { set(idx, next.toString()) }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 36.dp)
                                    ) {
                                        Text(
                                            text = "Interv. ${if (delta > 0) "+$delta" else "$delta"}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                listOf(-25L, 25L).forEach { delta ->
                                    OutlinedButton(
                                        onClick = {
                                            val curr = (durStr.toLongOrNull() ?: step.durationMs)
                                            val next = (curr + delta).coerceIn(minDur, 10000L)
                                            stepDurations = stepDurations.toMutableList().apply { set(idx, next.toString()) }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 36.dp)
                                    ) {
                                        Text(
                                            text = "Dur. ${if (delta > 0) "+$delta" else "$delta"}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updatedSteps = profile.steps.mapIndexed { idx, step ->
                        val minDur = if (step.type == GestureType.SWIPE) 60L else 25L
                        val newDelay = (stepDelays.getOrNull(idx)?.toLongOrNull() ?: step.delayAfterMs)
                            .coerceIn(25L, 60000L)
                        val newDur = (stepDurations.getOrNull(idx)?.toLongOrNull() ?: step.durationMs)
                            .coerceIn(minDur, 10000L)
                        step.copy(delayAfterMs = newDelay, durationMs = newDur)
                    }
                    val newCycles = (cyclesText.toIntOrNull() ?: profile.targetCycles).coerceAtLeast(0)
                    onConfirm(
                        profile.copy(
                            name = name.trim().ifEmpty { profile.name },
                            category = category,
                            isFavorite = isFavorite,
                            targetCycles = newCycles,
                            steps = updatedSteps
                        )
                    )
                },
                modifier = Modifier.testTag("save_edited_profile_ms_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyanPulse, contentColor = ObsidianBase)
            ) {
                Text("Salvar Alterações")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
