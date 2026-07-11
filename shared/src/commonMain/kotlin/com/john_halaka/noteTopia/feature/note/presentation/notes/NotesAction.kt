package com.john_halaka.noteTopia.feature.note.presentation.notes

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType

sealed interface NotesAction {
    data class OnOrderChange(val noteOrder: NoteOrder) : NotesAction
    data object OnToggleOrderSection : NotesAction
    data class OnViewTypeChange(val viewType: ViewType) : NotesAction

    data class OnFavoriteToggle(val note: Note) : NotesAction
    data class OnPinToggle(val note: Note) : NotesAction
    data class OnLockToggle(val note: Note) : NotesAction
    data class OnTrashToggle(val note: Note) : NotesAction

    data class OnDeletePermanently(val note: Note) : NotesAction
    data object OnUndoDeletePermanently : NotesAction

    data class OnNoteClick(val note: Note) : NotesAction
    data class OnBiometricSuccess(val note: Note, val intent: BiometricIntent) : NotesAction
}
