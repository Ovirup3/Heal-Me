package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MoonlitColorScheme = darkColorScheme(
    primary = MoonlitLavender,
    onPrimary = MidnightIndigo,
    secondary = SoftDuskViolet,
    onSecondary = PureCreamText,
    tertiary = WarmHealingGlow,
    onTertiary = MidnightIndigo,
    background = MidnightIndigo,
    onBackground = PureCreamText,
    surface = DeepSpaceBlue,
    onSurface = PureCreamText,
    surfaceVariant = DeepPurpleGrey,
    onSurfaceVariant = StarLightText,
    outline = SoftDuskViolet,
    error = AlertCrimson
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MoonlitColorScheme,
        typography = Typography,
        content = content
    )
}
