package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TvDarkColorScheme = darkColorScheme(
    primary = TvCyan,
    onPrimary = Color.Black,
    primaryContainer = TvSurfaceElevated,
    onPrimaryContainer = TvCyan,
    secondary = TvNeonBlue,
    onSecondary = Color.White,
    secondaryContainer = TvSurfaceBorder,
    onSecondaryContainer = Color.White,
    tertiary = TvAmber,
    onTertiary = Color.Black,
    background = TvBackground,
    onBackground = TvTextPrimary,
    surface = TvSurface,
    onSurface = TvTextPrimary,
    surfaceVariant = TvSurfaceElevated,
    onSurfaceVariant = TvTextSecondary,
    outline = TvSurfaceBorder,
    error = TvRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to rich cinematic dark for TV
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TvDarkColorScheme,
        typography = Typography,
        content = content
    )
}
