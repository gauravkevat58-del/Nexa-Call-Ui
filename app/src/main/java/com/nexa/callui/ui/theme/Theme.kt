package com.nexa.callui.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NexaDarkColorScheme = darkColorScheme(
    primary = IceCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = IceCyanGlow,
    onPrimaryContainer = TextPrimary,
    secondary = MintEmerald,
    onSecondary = ObsidianVoid,
    secondaryContainer = MintEmeraldGlass,
    onSecondaryContainer = TextPrimary,
    error = CrimsonRose,
    onError = TextPrimary,
    errorContainer = CrimsonRoseGlass,
    onErrorContainer = TextPrimary,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderSubtle
)

private val NexaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun NexaCallUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexaDarkColorScheme,
        typography = NexaTypography,
        shapes = NexaShapes,
        content = content
    )
}
