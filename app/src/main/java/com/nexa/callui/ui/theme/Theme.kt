package com.nexa.callui.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RealmeLightGlassColorScheme = lightColorScheme(
    primary = RealmeBlue,
    onPrimary = Color.White,
    primaryContainer = RealmeBlueSoft,
    onPrimaryContainer = InkPrimary,
    secondary = RealmeGreen,
    onSecondary = Color.White,
    secondaryContainer = RealmeGreenGlass,
    onSecondaryContainer = InkPrimary,
    error = RealmeRed,
    onError = Color.White,
    errorContainer = RealmeRedGlass,
    onErrorContainer = InkPrimary,
    background = PearlMistBg,
    onBackground = InkPrimary,
    surface = GlacialSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftFrostSurface,
    onSurfaceVariant = InkSecondary,
    outline = LightGlassSubtleDivider
)

private val NexaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NexaCallUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RealmeLightGlassColorScheme,
        typography = NexaTypography,
        shapes = NexaShapes,
        content = content
    )
}
