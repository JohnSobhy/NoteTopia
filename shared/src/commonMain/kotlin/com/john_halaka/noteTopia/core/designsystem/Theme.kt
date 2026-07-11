package com.john_halaka.noteTopia.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val LightColorScheme = lightColorScheme(
    primary = White,
    onPrimary = Black,
    background = White,
    onBackground = DarkerGray,
    surface = White,
    primaryContainer = BrandGreen,
    onPrimaryContainer = Black,
    secondary = Gray,
    onSecondary = DarkGray,
    onSecondaryContainer = Black,
    onSurface = Black,
    secondaryContainer = BrandGreen,
    onSurfaceVariant = Black,
    onTertiary = DividerShadowLight,
)

val DarkColorScheme = darkColorScheme(
    primary = Black,
    onPrimary = White,
    background = Black,
    onBackground = White,
    surface = Black,
    primaryContainer = BrandGreen,
    onPrimaryContainer = Black,
    secondary = Gray,
    onSecondary = DarkGray,
    onSecondaryContainer = Black,
    onSurface = White,
    secondaryContainer = BrandGreen,
    onSurfaceVariant = BarItemGray,
    onTertiary = DividerShadowDark,
)

@Composable
fun NotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    ApplyPlatformStatusBar(surfaceColor = colorScheme.surface, isLightStatusBars = !darkTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
