package com.initio.pricetrackerapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AppAccent,
    background = AppDarkBackground,
    surface = AppDarkSurface,
    surfaceVariant = AppDarkSurfaceAlt,
    outline = AppDarkStroke,
    onPrimary = AppDarkTextPrimary,
    onBackground = AppDarkTextPrimary,
    onSurface = AppDarkTextPrimary,
    onSurfaceVariant = AppDarkTextSecondary,
    secondary = AppPositive,
    error = AppNegative
)

private val LightColorScheme = lightColorScheme(
    primary = AppAccent,
    background = AppLightBackground,
    surface = AppLightSurface,
    surfaceVariant = AppLightSurfaceAlt,
    outline = AppLightStroke,
    onPrimary = Color.White,
    onBackground = AppLightTextPrimary,
    onSurface = AppLightTextPrimary,
    onSurfaceVariant = AppLightTextSecondary,
    secondary = AppPositive,
    error = AppNegative,
)

@Composable
fun PriceTrackerAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
