package com.john_halaka.noteTopia

import androidx.compose.runtime.Composable
import com.john_halaka.noteTopia.core.designsystem.NotesTheme
import com.john_halaka.noteTopia.navigation.AppScaffold

@Composable
fun App() {
    NotesTheme {
        AppScaffold()
    }
}

