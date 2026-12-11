package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IgiColorScheme = darkColorScheme(
    primary = PhosphorGreen,
    onPrimary = TacticalObsidian,
    primaryContainer = PhosphorGreenDim,
    onPrimaryContainer = TextPrimary,
    secondary = TacticalAmber,
    onSecondary = TacticalObsidian,
    secondaryContainer = BunkerElevated,
    onSecondaryContainer = TacticalAmber,
    tertiary = ArmorCyan,
    onTertiary = TacticalObsidian,
    background = TacticalObsidian,
    onBackground = TextPrimary,
    surface = BunkerSlate,
    onSurface = TextPrimary,
    surfaceVariant = BunkerSurface,
    onSurfaceVariant = TextSecondary,
    outline = TacticalBorder,
    error = KlaxonRed,
    onError = TextPrimary,
    errorContainer = KlaxonRedDim,
    onErrorContainer = TextPrimary,
)

private val IgiShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(10.dp),
)

@Composable
fun ProjectIgiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = IgiColorScheme,
        typography = IgiTypography,
        shapes = IgiShapes,
        content = content,
    )
}
