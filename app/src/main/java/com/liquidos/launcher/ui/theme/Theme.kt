package com.liquidos.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LiquidColorScheme = darkColorScheme(
    primary = LiquidColors.ConnectivityBlue,
    secondary = LiquidColors.ActiveGreen,
    tertiary = LiquidColors.TimerOrange,
    error = LiquidColors.BadgeRed,
    background = Color.Transparent,
    surface = Color.Transparent,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun LiquidOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiquidColorScheme,
        typography = AppTypography,
        content = content
    )
}
