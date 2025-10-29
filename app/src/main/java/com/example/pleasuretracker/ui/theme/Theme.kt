package com.example.pleasuretracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorPalette = darkColorScheme(
    primary = SoftRose,
    onPrimary = MidnightIndigo,
    secondary = SunsetPeach,
    onSecondary = MidnightIndigo,
    background = MidnightIndigo,
    onBackground = SoftRose,
    surface = DeepLilac,
    onSurface = SoftRose,
    tertiary = MintGlow
)

private val LightColorPalette = lightColorScheme(
    primary = VelvetPlum,
    onPrimary = Color.White,
    secondary = MintGlow,
    onSecondary = MidnightIndigo,
    background = Color.White,
    onBackground = MidnightIndigo,
    surface = SoftRose,
    onSurface = MidnightIndigo,
    tertiary = SunsetPeach
)

@Composable
fun PleasureTrackerTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkTheme) DarkColorPalette else LightColorPalette

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
