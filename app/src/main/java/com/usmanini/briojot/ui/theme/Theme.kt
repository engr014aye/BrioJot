package com.usmanini.briojot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioLightColorScheme = lightColorScheme(
    primary = BrioColors.AccentTeal,
    onPrimary = Color.White,
    primaryContainer = BrioColors.AccentTealLight,
    onPrimaryContainer = BrioColors.AccentTeal,
    secondary = BrioColors.AccentTeal,
    onSecondary = Color.White,
    secondaryContainer = BrioColors.AccentTealSubtle,
    onSecondaryContainer = BrioColors.AccentTeal,
    background = BrioColors.Background,
    onBackground = BrioColors.TextPrimary,
    surface = BrioColors.Surface,
    onSurface = BrioColors.TextPrimary,
    surfaceVariant = BrioColors.SurfaceSubtle,
    onSurfaceVariant = BrioColors.TextSecondary,
    outline = BrioColors.HairlineBorder,
    outlineVariant = BrioColors.HairlineBorder,
    error = BrioColors.DangerRed,
    onError = Color.White,
    errorContainer = BrioColors.DangerRedBg,
    onErrorContainer = BrioColors.DangerRed
)

@Composable
fun BrioJotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioLightColorScheme,
        typography = BrioTypography,
        content = content
    )
}
