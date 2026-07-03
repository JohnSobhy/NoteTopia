package com.john_halaka.noteTopia.feature.note.presentation.addeditnote

import com.john_halaka.noteTopia.core.presentation.UiText

sealed interface AddEditNoteEvent {
    data object NavigateBack : AddEditNoteEvent
    data class ShowSnackbar(val message: UiText) : AddEditNoteEvent
}
