package com.nova.companion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Legacy aliases preserved for backward compatibility
val DarkPurpleBg = NovaColors.Background
val CardSurface = NovaColors.Surface
val PurplePrimary = NovaColors.AccentPrimary
val PurpleAccent = NovaColors.AccentSecondary
val TextPrimary = NovaColors.TextPrimary
val TextMuted = NovaColors.TextMuted

val NovaDarkColorScheme = darkColorScheme(
    primary = NovaColors.AccentPrimary,
    secondary = NovaColors.AccentSecondary,
    tertiary = NovaColors.Success,
    background = NovaColors.Background,
    surface = NovaColors.Surface,
    surfaceVariant = NovaColors.SurfaceElevated,
    outline = NovaColors.BorderSubtle,
    error = NovaColors.Error,
    onPrimary = Color.White,
    onSecondary = NovaColors.Void,
    onBackground = NovaColors.TextPrimary,
    onSurface = NovaColors.TextPrimary,
    onSurfaceVariant = NovaColors.TextSecondary
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NovaDarkColorScheme,
        typography = NovaTypography,
        content = content
    )
}
