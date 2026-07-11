package com.john_halaka.noteTopia.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
actual fun ApplyPlatformStatusBar(surfaceColor: Color, isLightStatusBars: Boolean) {
    // No-op — Phase 7 will wire up UIViewController.preferredStatusBarStyle via the Compose
    // interop bridge. Color/iosMain status bar styling is non-trivial and not blocking Phase 6.
}
