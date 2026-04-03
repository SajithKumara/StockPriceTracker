package com.initio.pricetrackerapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AppAccent,
    background = AppBackground,
    surface = AppSurface,
    surfaceVariant = AppSurfaceAlt,
    outline = AppStroke,
    onPrimary = AppTextPrimary,
    onBackground = AppTextPrimary,
    onSurface = AppTextPrimary,
    onSurfaceVariant = AppTextSecondary,
    secondary = AppPositive,
    error = AppNegative
)

@Composable
fun PriceTrackerAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
