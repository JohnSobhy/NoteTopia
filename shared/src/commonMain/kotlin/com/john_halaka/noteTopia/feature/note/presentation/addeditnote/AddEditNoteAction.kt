package com.john_halaka.noteTopia.feature.note.presentation.addeditnote

import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor

sealed interface AddEditNoteAction {
    data class OnColorPickerTempChange(val color: Int) : AddEditNoteAction
    data object OnColorPickerDone : AddEditNoteAction
    data object OnColorPickerCancel : AddEditNoteAction

    data object OnFavoriteToggle : AddEditNoteAction
    data object OnPinToggle : AddEditNoteAction
    data object OnLockToggle : AddEditNoteAction

    data class OnPickSavedColor(val argb: Int) : AddEditNoteAction
    data class OnAddSavedColor(val argb: Int) : AddEditNoteAction
    data class OnDeleteSavedColor(val color: NoteColor) : AddEditNoteAction
    data object OnDeleteAllSavedColors : AddEditNoteAction

    data object OnSaveClick : AddEditNoteAction
    data object OnBackClick : AddEditNoteAction
    data object OnDeleteClick : AddEditNoteAction
}
