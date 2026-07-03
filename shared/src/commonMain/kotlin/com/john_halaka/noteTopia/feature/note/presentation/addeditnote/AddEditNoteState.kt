package com.john_halaka.noteTopia.feature.note.presentation.addeditnote

import androidx.compose.foundation.text.input.TextFieldState
import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor

data class AddEditNoteState(
    val noteId: Int? = null,
    val titleTextFieldState: TextFieldState = TextFieldState(),
    val contentTextFieldState: TextFieldState = TextFieldState(),
    val noteColor: Int = 0,
    val tempNoteColor: Int = 0,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val savedColors: List<NoteColor> = emptyList(),
    val isLoading: Boolean = true,
) {
    val isNewNote: Boolean get() = noteId == null
}
