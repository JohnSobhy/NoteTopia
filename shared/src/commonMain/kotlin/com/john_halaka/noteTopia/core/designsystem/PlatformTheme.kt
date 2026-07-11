package com.john_halaka.noteTopia.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Status bar styling hook. On Android, sets the status bar background to [surfaceColor] and
 * flips the icon appearance (light/dark) per [isLightStatusBars]. On iOS, this is a no-op until
 * Phase 7 wires up the UIViewController `preferredStatusBarStyle` path.
 */
@Composable
expect fun ApplyPlatformStatusBar(surfaceColor: Color, isLightStatusBars: Boolean)
