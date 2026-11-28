package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsAccessibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.HudBorder
import com.example.ui.theme.MagentaNeon
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SettingsUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onOrbSizeChange: (Int) -> Unit,
    onTargetOpacityChange: (Float) -> Unit,
    onSnapToEdgeChange: (Boolean) -> Unit,
    onLockOrbPositionChange: (Boolean) -> Unit,
    onShowNeonTrailsChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onDefaultTapIntervalChange: (Long) -> Unit,
    onDefaultSwipeDurationChange: (Long) -> Unit,
    onOpenAccessibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = state.preferences

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "PERSONALIZAÇÃO DO FLUTUANTE",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPulse
                    )
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
            }

            // Live Visual Preview of Orb & Target Marker
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = CarbonCard,
                    border = BorderStroke(1.dp, HudBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(prefs.orbSizeDp.dp)
                                    .clip(CircleShape)
                                    .background(SlateDeep)
                                    .border(2.5.dp, CyanPulse, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Prévia do Botão Flutuante",
                                        tint = CyanPulse,
                                        modifier = Modifier.size((prefs.orbSizeDp * 0.36f).dp)
                                    )
                                    Text(
                                        text = "INICIAR",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CyanPulse
                                    )
                                }
                            }
                            Text(
                                text = "Botão 2 em 1 (${prefs.orbSizeDp} dp)",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanPulse
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .alpha(prefs.targetOpacity)
                                    .clip(CircleShape)
                                    .background(SlateDeep)
                                    .border(2.dp, MagentaNeon, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "1",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Alvo (${(prefs.targetOpacity * 100).roundToInt()}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MagentaNeon
                            )
                        }
                    }
                }
            }

            // Overlay Appearance Sliders
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = CarbonCard,
                    border = BorderStroke(1.dp, HudBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Aparência do Flutuante no Tablet",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tamanho do Botão Flutuante", color = TextPrimary)
                                Text("${prefs.orbSizeDp} dp", style = MaterialTheme.typography.labelMedium, color = CyanPulse)
                            }
                            Slider(
                                value = prefs.orbSizeDp.toFloat(),
                                onValueChange = { onOrbSizeChange(it.roundToInt()) },
                                valueRange = 48f..72f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CyanPulse,
                                    activeTrackColor = CyanPulse
                                ),
                                modifier = Modifier.testTag("orb_size_slider")
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Opacidade dos Marcadores", color = TextPrimary)
                                Text("${(prefs.targetOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = MagentaNeon)
                            }
                            Slider(
                                value = prefs.targetOpacity,
                                onValueChange = onTargetOpacityChange,
                                valueRange = 0.35f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MagentaNeon,
                                    activeTrackColor = MagentaNeon
                                ),
                                modifier = Modifier.testTag("target_opacity_slider")
                            )
                        }

                        HorizontalDivider(color = HudBorder.copy(alpha = 0.5f))

                        SettingSwitchRow(
                            title = "Travar Posição do Botão",
                            subtitle = "Mantém o botão 2 em 1 fixo na tela, evitando arrastos acidentais",
                            checked = prefs.lockOrbPosition,
                            onCheckedChange = onLockOrbPositionChange,
                            testTag = "lock_orb_switch"
                        )

                        HorizontalDivider(color = HudBorder.copy(alpha = 0.4f))

                        SettingSwitchRow(
                            title = "Encaixar Botão na Borda",
                            subtitle = "Atrai suavemente o botão flutuante para as laterais do tablet ao soltar",
                            checked = prefs.snapOrbToEdge,
                            onCheckedChange = onSnapToEdgeChange,
                            testTag = "snap_edge_switch"
                        )

                        HorizontalDivider(color = HudBorder.copy(alpha = 0.4f))

                        SettingSwitchRow(
                            title = "Trilhas Vetoriais Neon",
                            subtitle = "Exibe linhas de sequência multiponto e setas de deslize A → B",
                            checked = prefs.showNeonTrails,
                            onCheckedChange = onShowNeonTrailsChange,
                            testTag = "neon_trails_switch"
                        )

                        HorizontalDivider(color = HudBorder.copy(alpha = 0.4f))

                        SettingSwitchRow(
                            title = "Feedback Tátil ao Iniciar/Pausar",
                            subtitle = "Pulso discreto de vibração ao alternar o motor",
                            checked = prefs.vibrationFeedback,
                            onCheckedChange = onVibrationChange,
                            testTag = "vibration_switch"
                        )
                    }
                }
            }

            // Default Timing Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = CarbonCard,
                    border = BorderStroke(1.dp, HudBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Padrões de Temporização",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        TimingStepperRow(
                            label = "Intervalo padrão de novos toques",
                            valueMs = prefs.defaultTapIntervalMs,
                            onChange = { delta ->
                                onDefaultTapIntervalChange((prefs.defaultTapIntervalMs + delta).coerceIn(25L, 10000L))
                            }
                        )
                        TimingStepperRow(
                            label = "Duração padrão de novos deslizes",
                            valueMs = prefs.defaultSwipeDurationMs,
                            onChange = { delta ->
                                onDefaultSwipeDurationChange((prefs.defaultSwipeDurationMs + delta).coerceIn(80L, 4000L))
                            }
                        )
                    }
                }
            }

            // Accessibility & Privacy Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = SlateDeep,
                    border = BorderStroke(1.dp, if (state.serviceConnected) AcidLime.copy(alpha = 0.6f) else CyanPulse.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = CyanPulse)
                            Text(
                                text = "Motor de Acessibilidade & Privacidade",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Status atual: ${if (state.serviceConnected) "Conectado e pronto" else "Aguardando ativação nas configurações do tablet"}. O PulseClick solicita exclusivamente permissão para disparar gestos de toque e deslize configurados por você, com leitura do conteúdo da tela desativada.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = onOpenAccessibility,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanPulse,
                                contentColor = ObsidianBase
                            )
                        ) {
                            Icon(Icons.Filled.SettingsAccessibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Configurações de Acessibilidade")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBase,
                checkedTrackColor = CyanPulse
            )
        )
    }
}

@Composable
private fun TimingStepperRow(
    label: String,
    valueMs: Long,
    onChange: (Long) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = "$valueMs ms", style = MaterialTheme.typography.labelMedium, color = CyanPulse)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onChange(-50L) },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("-50")
            }
            OutlinedButton(
                onClick = { onChange(50L) },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("+50")
            }
        }
    }
}
