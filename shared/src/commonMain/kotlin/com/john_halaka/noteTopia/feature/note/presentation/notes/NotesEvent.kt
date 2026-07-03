package com.john_halaka.noteTopia.feature.note.presentation.notes

import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.note.domain.model.Note

sealed interface NotesEvent {
    data class ShowSnackbar(val message: UiText) : NotesEvent
    data class NavigateToNoteDetail(val noteId: Int, val noteColor: Int) : NotesEvent
    data class RequestBiometricUnlock(val note: Note) : NotesEvent
}
