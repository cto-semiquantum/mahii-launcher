package com.mahii.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MahiiDarkColorScheme = darkColorScheme(
    primary = NeonViolet,
    onPrimary = MidnightBlack,
    primaryContainer = DeepPurpleAccent,
    onPrimaryContainer = PaleLilac,
    secondary = SoftLavender,
    onSecondary = MidnightBlack,
    secondaryContainer = ElevatedPlum,
    onSecondaryContainer = TextPrimary,
    background = MidnightBlack,
    onBackground = TextPrimary,
    surface = DeepObsidian,
    onSurface = TextPrimary,
    surfaceVariant = DarkPlumSurface,
    onSurfaceVariant = TextSecondary,
    outline = OutlinePurple
)

@Composable
fun MahiiLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MahiiDarkColorScheme,
        typography = MahiiTypography,
        content = content
    )
}
