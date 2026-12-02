package com.fitcore.companion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FitCoreDarkColorScheme = darkColorScheme(
    primary = FitCoreCrimson,
    onPrimary = FitCoreTextPrimary,
    primaryContainer = FitCoreCrimsonDark,
    onPrimaryContainer = FitCoreTextPrimary,
    secondary = FitCoreMutedGray,
    onSecondary = FitCoreTextPrimary,
    background = FitCoreCharcoal,
    onBackground = FitCoreTextPrimary,
    surface = FitCoreCard,
    onSurface = FitCoreTextPrimary,
    surfaceVariant = FitCoreElevated,
    onSurfaceVariant = FitCoreMutedGray,
    outline = FitCoreBorder,
    error = FitCoreCrimson,
    onError = FitCoreTextPrimary
)

@Composable
fun FitCoreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FitCoreDarkColorScheme,
        typography = FitCoreTypography,
        content = content
    )
}
