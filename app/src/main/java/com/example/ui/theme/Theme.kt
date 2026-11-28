package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PulseDarkColorScheme = darkColorScheme(
    primary = CyanPulse,
    onPrimary = ObsidianBase,
    primaryContainer = CyanDim,
    onPrimaryContainer = CyanPulse,
    secondary = MagentaNeon,
    onSecondary = TextPrimary,
    secondaryContainer = MagentaDim,
    onSecondaryContainer = MagentaNeon,
    tertiary = AcidLime,
    onTertiary = ObsidianBase,
    tertiaryContainer = AcidLimeDim,
    onTertiaryContainer = AcidLime,
    background = ObsidianBase,
    onBackground = TextPrimary,
    surface = SlateDeep,
    onSurface = TextPrimary,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBase,
    surfaceContainerLow = SlateDeep,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = CarbonElevated,
    outline = HudBorder,
    outlineVariant = TextMuted,
    error = CrimsonAlert,
    onError = TextPrimary
)

val PulseShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PulseClickTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PulseDarkColorScheme,
        typography = PulseTypography,
        shapes = PulseShapes,
        content = content
    )
}
