package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AutomationMode
import com.example.data.model.GestureStep
import com.example.data.model.MacroProfile
import com.example.data.model.ProfileCategory
import com.example.ui.components.SaveProfileDialog
import com.example.ui.components.ServiceStatusBanner
import com.example.ui.components.StepEditorDialog
import com.example.ui.components.StepTimelineCard
import com.example.ui.components.TacticalCalibrationPad
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.HudBorder
import com.example.ui.theme.MagentaNeon
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CockpitUiState
import kotlinx.coroutines.delay

@Composable
fun CockpitScreen(
    state: CockpitUiState,
    onOpenAccessibility: () -> Unit,
    onSelectMode: (AutomationMode) -> Unit,
    onSetTargetCycles: (Int) -> Unit,
    onAddTap: () -> Unit,
    onAddSwipe: () -> Unit,
    onMoveStep: (Int, Int) -> Unit,
    onDeleteStep: (Int) -> Unit,
    onUpdateStep: (Int, Boolean, (GestureStep) -> GestureStep) -> Unit,
    onToggleHud: () -> Unit,
    onToggleRun: () -> Unit,
    onToggleTargetsVisibility: () -> Unit,
    onToggleSimulation: () -> Unit,
    onLoadFavorite: (MacroProfile) -> Unit,
    onNavigateToProfiles: () -> Unit,
    onSaveProfile: (String, ProfileCategory, Boolean, Boolean, Int, Int) -> Unit,
    onClearSaveBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rootView = LocalView.current
    var selectedStepIndex by remember { mutableIntStateOf(0) }
    var editingStepIndex by remember { mutableStateOf<Int?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.steps.size) {
        if (selectedStepIndex >= state.steps.size) {
            selectedStepIndex = (state.steps.size - 1).coerceAtLeast(0)
        }
    }

    LaunchedEffect(state.saveBannerMessage) {
        if (state.saveBannerMessage != null) {
            delay(2600L)
            onClearSaveBanner()
        }
    }

    val safeSelectedIdx = selectedStepIndex.coerceIn(0, (state.steps.size - 1).coerceAtLeast(0))
    val selectedStep = state.steps.getOrNull(safeSelectedIdx)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoPaneTablet = maxWidth >= 840.dp

        if (isTwoPaneTablet) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TopCommandHeader(
                    state = state,
                    onOpenAccessibility = onOpenAccessibility,
                    onOpenFavorite = onLoadFavorite,
                    onNavigateToProfiles = onNavigateToProfiles,
                    onOpenSaveDialog = { showSaveDialog = true }
                )

                if (!state.serviceConnected) {
                    ServiceStatusBanner(
                        isConnected = false,
                        hudVisible = state.hudVisible,
                        isRunning = state.isRunning,
                        onOpenAccessibility = onOpenAccessibility
                    )
                }

                StatusAlertBar(message = state.saveBannerMessage ?: state.statusMessage)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Left Pane: Most-Used Core Controls in one cohesive glass card
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HeroControlCard(
                            state = state,
                            selectedStepIndex = safeSelectedIdx,
                            selectedStep = selectedStep,
                            onSelectMode = onSelectMode,
                            onQuickAdjustDelay = { delta ->
                                selectedStep?.let { step ->
                                    onUpdateStep(safeSelectedIdx, true) { s ->
                                        s.copy(delayAfterMs = (s.delayAfterMs + delta).coerceIn(25L, 60000L))
                                    }
                                }
                            },
                            onOpenStepEditor = {
                                if (selectedStep != null) editingStepIndex = safeSelectedIdx
                            },
                            onSetTargetCycles = onSetTargetCycles,
                            onOpenAccessibility = onOpenAccessibility,
                            onToggleHud = onToggleHud,
                            onToggleRun = onToggleRun,
                            onToggleTargetsVisibility = onToggleTargetsVisibility
                        )

                        if (state.favoriteProfiles.size > 1) {
                            FavoriteSwitcherStrip(
                                favorites = state.favoriteProfiles,
                                activeProfileId = state.activeProfileId,
                                onOpenFavorite = onLoadFavorite
                            )
                        }
                    }

                    // Right Pane: Visual Tablet Preview + Clean Step List
                    LazyColumn(
                        modifier = Modifier.weight(0.55f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        item {
                            CalibrationSectionHeader(
                                isSimulating = state.isSimulating,
                                onToggleSimulation = onToggleSimulation
                            )
                        }
                        item {
                            TacticalCalibrationPad(
                                steps = state.steps,
                                selectedStepIndex = safeSelectedIdx,
                                simulatingStepIndex = state.simulatingStepIndex,
                                simulatedTapHits = state.simulatedTapHits,
                                showTrails = state.preferences.showNeonTrails,
                                onSelectStep = { selectedStepIndex = it },
                                onMoveHandle = { stepIdx, isEnd, nx, ny ->
                                    onUpdateStep(stepIdx, true) { s ->
                                        if (isEnd) s.copy(endX = nx, endY = ny) else s.copy(startX = nx, startY = ny)
                                    }
                                }
                            )
                        }
                        item {
                            SequenceToolbar(
                                stepCount = state.steps.size,
                                onAddTap = onAddTap,
                                onAddSwipe = onAddSwipe
                            )
                        }
                        itemsIndexed(state.steps, key = { idx, item -> "${item.id}_$idx" }) { index, step ->
                            StepTimelineCard(
                                index = index,
                                step = step,
                                totalSteps = state.steps.size,
                                isHighlighted = state.simulatingStepIndex == index,
                                isSelectedInPad = safeSelectedIdx == index,
                                onSelect = { selectedStepIndex = index },
                                onEdit = { editingStepIndex = index },
                                onMoveUp = { onMoveStep(index, index - 1) },
                                onMoveDown = { onMoveStep(index, index + 1) },
                                onDelete = { onDeleteStep(index) }
                            )
                        }
                    }
                }
            }
        } else {
            // Compact / Portrait Tablet Mode
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    TopCommandHeader(
                        state = state,
                        onOpenAccessibility = onOpenAccessibility,
                        onOpenFavorite = onLoadFavorite,
                        onNavigateToProfiles = onNavigateToProfiles,
                        onOpenSaveDialog = { showSaveDialog = true }
                    )
                }
                if (!state.serviceConnected) {
                    item {
                        ServiceStatusBanner(
                            isConnected = false,
                            hudVisible = state.hudVisible,
                            isRunning = state.isRunning,
                            onOpenAccessibility = onOpenAccessibility
                        )
                    }
                }
                item { StatusAlertBar(message = state.saveBannerMessage ?: state.statusMessage) }
                item {
                    HeroControlCard(
                        state = state,
                        selectedStepIndex = safeSelectedIdx,
                        selectedStep = selectedStep,
                        onSelectMode = onSelectMode,
                        onQuickAdjustDelay = { delta ->
                            selectedStep?.let {
                                onUpdateStep(safeSelectedIdx, true) { s ->
                                    s.copy(delayAfterMs = (s.delayAfterMs + delta).coerceIn(25L, 60000L))
                                }
                            }
                        },
                        onOpenStepEditor = {
                            if (selectedStep != null) editingStepIndex = safeSelectedIdx
                        },
                        onSetTargetCycles = onSetTargetCycles,
                        onOpenAccessibility = onOpenAccessibility,
                        onToggleHud = onToggleHud,
                        onToggleRun = onToggleRun,
                        onToggleTargetsVisibility = onToggleTargetsVisibility
                    )
                }
                if (state.favoriteProfiles.size > 1) {
                    item {
                        FavoriteSwitcherStrip(
                            favorites = state.favoriteProfiles,
                            activeProfileId = state.activeProfileId,
                            onOpenFavorite = onLoadFavorite
                        )
                    }
                }
                item {
                    CalibrationSectionHeader(
                        isSimulating = state.isSimulating,
                        onToggleSimulation = onToggleSimulation
                    )
                }
                item {
                    TacticalCalibrationPad(
                        steps = state.steps,
                        selectedStepIndex = safeSelectedIdx,
                        simulatingStepIndex = state.simulatingStepIndex,
                        simulatedTapHits = state.simulatedTapHits,
                        showTrails = state.preferences.showNeonTrails,
                        onSelectStep = { selectedStepIndex = it },
                        onMoveHandle = { stepIdx, isEnd, nx, ny ->
                            onUpdateStep(stepIdx, true) { s ->
                                if (isEnd) s.copy(endX = nx, endY = ny) else s.copy(startX = nx, startY = ny)
                            }
                        }
                    )
                }
                item {
                    SequenceToolbar(
                        stepCount = state.steps.size,
                        onAddTap = onAddTap,
                        onAddSwipe = onAddSwipe
                    )
                }
                itemsIndexed(state.steps, key = { idx, item -> "${item.id}_$idx" }) { index, step ->
                    StepTimelineCard(
                        index = index,
                        step = step,
                        totalSteps = state.steps.size,
                        isHighlighted = state.simulatingStepIndex == index,
                        isSelectedInPad = safeSelectedIdx == index,
                        onSelect = { selectedStepIndex = index },
                        onEdit = { editingStepIndex = index },
                        onMoveUp = { onMoveStep(index, index - 1) },
                        onMoveDown = { onMoveStep(index, index + 1) },
                        onDelete = { onDeleteStep(index) }
                    )
                }
            }
        }
    }

    editingStepIndex?.let { idx ->
        val step = state.steps.getOrNull(idx)
        if (step != null) {
            StepEditorDialog(
                index = idx,
                step = step,
                onDismiss = { editingStepIndex = null },
                onSave = { updated ->
                    onUpdateStep(idx, true) { updated }
                    editingStepIndex = null
                }
            )
        }
    }

    if (showSaveDialog) {
        SaveProfileDialog(
            initialName = state.activeProfileName,
            hasActiveProfile = state.activeProfileId != null,
            onDismiss = { showSaveDialog = false },
            onConfirm = { name, category, isFavorite, overwrite ->
                val w = rootView.width.coerceAtLeast(1200)
                val h = rootView.height.coerceAtLeast(800)
                onSaveProfile(name, category, isFavorite, overwrite, w, h)
                showSaveDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopCommandHeader(
    state: CockpitUiState,
    onOpenAccessibility: () -> Unit,
    onOpenFavorite: (MacroProfile) -> Unit,
    onNavigateToProfiles: () -> Unit,
    onOpenSaveDialog: () -> Unit
) {
    val primaryFavorite = state.favoriteProfiles.firstOrNull()
    val statusColor = when {
        state.isRunning -> AcidLime
        state.serviceConnected -> CyanPulse
        else -> AmberWarn
    }
    val statusText = when {
        state.isRunning -> "EXECUTANDO (${state.executedCycles})"
        state.serviceConnected -> "MOTOR ATIVO"
        else -> "ATIVAR ACESSIBILIDADE"
    }

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.padding(end = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = state.activeProfileName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { if (!state.serviceConnected) onOpenAccessibility() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                    }
                }
            }
            Text(
                text = "${state.steps.size} ponto(s) • ${state.automationMode.displayName}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (primaryFavorite != null) {
                Button(
                    onClick = { onOpenFavorite(primaryFavorite) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("open_favorite_profile_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberWarn,
                        contentColor = ObsidianBase
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = primaryFavorite.name,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onNavigateToProfiles,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("go_to_favorites_button"),
                    border = BorderStroke(1.dp, AmberWarn.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarn),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Favorito", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedButton(
                onClick = onOpenSaveDialog,
                modifier = Modifier
                    .defaultMinSize(minHeight = 46.dp)
                    .testTag("save_profile_button"),
                border = BorderStroke(1.2.dp, MagentaNeon),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MagentaNeon),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_save_profile), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroControlCard(
    state: CockpitUiState,
    selectedStepIndex: Int,
    selectedStep: GestureStep?,
    onSelectMode: (AutomationMode) -> Unit,
    onQuickAdjustDelay: (Long) -> Unit,
    onOpenStepEditor: () -> Unit,
    onSetTargetCycles: (Int) -> Unit,
    onOpenAccessibility: () -> Unit,
    onToggleHud: () -> Unit,
    onToggleRun: () -> Unit,
    onToggleTargetsVisibility: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = SlateDeep,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (state.hudVisible) CyanPulse.copy(alpha = 0.7f) else HudBorder
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(CarbonElevated.copy(alpha = 0.55f), SlateDeep)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Segmented Mode Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MODO DE TOQUE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(ObsidianBase)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AutomationMode.entries.forEach { mode ->
                        val selected = state.automationMode == mode
                        val accent = when (mode) {
                            AutomationMode.SINGLE_TARGET -> CyanPulse
                            AutomationMode.MULTI_POINT -> AcidLime
                            AutomationMode.SWIPE -> MagentaNeon
                        }
                        val icon: ImageVector = when (mode) {
                            AutomationMode.SINGLE_TARGET -> Icons.Filled.GpsFixed
                            AutomationMode.MULTI_POINT -> Icons.Filled.Layers
                            AutomationMode.SWIPE -> Icons.Filled.Gesture
                        }
                        val bg by animateColorAsState(
                            targetValue = if (selected) accent.copy(alpha = 0.18f) else ObsidianBase,
                            label = "segBg"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onSelectMode(mode) }
                                .testTag("mode_${mode.shortCode.lowercase()}_card"),
                            shape = MaterialTheme.shapes.small,
                            color = bg,
                            border = if (selected) BorderStroke(1.dp, accent) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.displayName,
                                    tint = if (selected) accent else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = mode.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) accent else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = HudBorder.copy(alpha = 0.6f))

            // 2. Quick Speed (ms) for Selected Point
            if (selectedStep != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VELOCIDADE • PONTO #${selectedStepIndex + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Duração: ${selectedStep.durationMs} ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = MagentaNeon
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onQuickAdjustDelay(-50L) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            border = BorderStroke(1.dp, HudBorder),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Text("-50 ms", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(onClick = onOpenStepEditor)
                                .testTag("quick_ms_edit_pill"),
                            shape = MaterialTheme.shapes.medium,
                            color = CarbonCard,
                            border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedStep.delayAfterMs} ms",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CyanPulse
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Digitar ms",
                                    tint = CyanPulse,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onQuickAdjustDelay(50L) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            border = BorderStroke(1.dp, HudBorder),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Text("+50 ms", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
            }

            // 3. Compact Cycle Limit Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REPETIÇÕES",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = if (state.targetCycles == 0) "${state.executedCycles} / ∞" else "${state.executedCycles} / ${state.targetCycles}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AcidLime
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "Infinito", 10 to "10x", 50 to "50x", 100 to "100x", 500 to "500x").forEach { (value, label) ->
                        FilterChip(
                            selected = state.targetCycles == value,
                            onClick = { onSetTargetCycles(value) },
                            label = { Text(label) },
                            modifier = Modifier.defaultMinSize(minHeight = 38.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPulse.copy(alpha = 0.20f),
                                selectedLabelColor = CyanPulse
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = HudBorder.copy(alpha = 0.6f))

            // 4. Primary Hero CTA (Floating 2-in-1 Button)
            Button(
                onClick = {
                    if (state.serviceConnected) onToggleHud() else onOpenAccessibility()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("activate_hud_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.hudVisible) CrimsonAlert else CyanPulse,
                    contentColor = if (state.hudVisible) TextPrimary else ObsidianBase
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = if (state.hudVisible) Icons.Filled.Stop else Icons.Filled.Layers,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.hudVisible) {
                        stringResource(R.string.btn_deactivate_hud)
                    } else {
                        "Ativar Botão Flutuante (2 em 1)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state.hudVisible) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleRun,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("toggle_run_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isRunning) CrimsonAlert else AcidLime,
                            contentColor = ObsidianBase
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = if (state.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isRunning) "Pausar" else "Iniciar",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleTargetsVisibility,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("toggle_targets_button"),
                        border = BorderStroke(1.dp, HudBorder),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = if (state.targetsHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            tint = CyanPulse
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.targetsHidden) "Ver Alvos" else "Ocultar",
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteSwitcherStrip(
    favorites: List<MacroProfile>,
    activeProfileId: Long?,
    onOpenFavorite: (MacroProfile) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CarbonCard,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, AmberWarn.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "OUTROS FAVORITOS",
                style = MaterialTheme.typography.labelSmall,
                color = AmberWarn
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(favorites, key = { it.id }) { fav ->
                    FilterChip(
                        selected = activeProfileId == fav.id,
                        onClick = { onOpenFavorite(fav) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AmberWarn,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        label = { Text(fav.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberWarn.copy(alpha = 0.22f),
                            selectedLabelColor = AmberWarn
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusAlertBar(message: String?) {
    AnimatedVisibility(visible = !message.isNullOrBlank()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CyanPulse.copy(alpha = 0.14f),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, CyanPulse)
        ) {
            Text(
                text = message.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = CyanPulse,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun CalibrationSectionHeader(
    isSimulating: Boolean,
    onToggleSimulation: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "PRÉVIA DA TELA & SEQUÊNCIA",
            style = MaterialTheme.typography.labelMedium,
            color = CyanPulse
        )
        OutlinedButton(
            onClick = onToggleSimulation,
            modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .testTag("simulate_flow_button"),
            border = BorderStroke(1.dp, if (isSimulating) CrimsonAlert else AcidLime),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (isSimulating) CrimsonAlert else AcidLime
            ),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(
                imageVector = if (isSimulating) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isSimulating) {
                    stringResource(R.string.btn_stop_simulation)
                } else {
                    stringResource(R.string.btn_test_sequence)
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SequenceToolbar(
    stepCount: Int,
    onAddTap: () -> Unit,
    onAddSwipe: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Pontos ($stepCount)",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onAddTap,
                modifier = Modifier
                    .defaultMinSize(minHeight = 42.dp)
                    .testTag("add_tap_button"),
                border = BorderStroke(1.dp, CyanPulse),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanPulse),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Toque", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onAddSwipe,
                modifier = Modifier
                    .defaultMinSize(minHeight = 42.dp)
                    .testTag("add_swipe_button"),
                border = BorderStroke(1.dp, MagentaNeon),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MagentaNeon),
                shape = MaterialTheme.shapes.small
            ) {
                Icon(Icons.Filled.Gesture, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Deslize", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
