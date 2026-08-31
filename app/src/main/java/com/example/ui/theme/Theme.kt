package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FarmGreenContainer,
    onPrimary = Color(0xFF00390B),
    primaryContainer = FarmGreenDark,
    onPrimaryContainer = Color(0xFFC7F0C2),
    secondary = FarmAmberContainer,
    onSecondary = Color(0xFF442B00),
    secondaryContainer = Color(0xFF644000),
    onSecondaryContainer = FarmAmberLight,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    outline = Color(0xFF8C9388)
)

private val LightColorScheme = lightColorScheme(
    primary = FarmGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = FarmGreenLight,
    onPrimaryContainer = Color(0xFF002204),
    secondary = FarmAmber,
    onSecondary = Color.White,
    secondaryContainer = FarmAmberLight,
    onSecondaryContainer = Color(0xFF2B1700),
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    error = FarmRed,
    errorContainer = FarmRedLight,
    onError = Color.White,
    outline = CardBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
