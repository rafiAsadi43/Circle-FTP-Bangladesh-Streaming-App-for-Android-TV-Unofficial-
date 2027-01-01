package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ReelDeckDarkColorScheme = darkColorScheme(
    primary = CinemaVermilion,
    onPrimary = Color(0xFF0A0B0F),
    primaryContainer = Color(0xFF3A1C16),
    onPrimaryContainer = Color(0xFFFFB4A0),
    secondary = AmberHighlight,
    onSecondary = OnAmber,
    secondaryContainer = AmberHighlight,
    onSecondaryContainer = OnAmber,
    tertiary = MintSignal,
    onTertiary = Color(0xFF062116),
    tertiaryContainer = Color(0xFF113125),
    onTertiaryContainer = MintSignal,
    background = Obsidian,
    onBackground = Alabaster,
    surface = CharcoalSurface,
    onSurface = Alabaster,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = MutedSteel,
    surfaceContainerLowest = Color(0xFF07080B),
    surfaceContainerLow = Color(0xFF101218),
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = SlateSurface,
    surfaceContainerHighest = ElevatedSlate,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1F2330),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = Color(0xFF3B151D),
    onErrorContainer = Color(0xFFFFB3BE)
)

private val ReelDeckShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ReelDeckTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ReelDeckDarkColorScheme,
        typography = ReelDeckTypography,
        shapes = ReelDeckShapes,
        content = content
    )
}
