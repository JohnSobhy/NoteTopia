package com.john_halaka.noteTopia.feature.note.presentation.notes

import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.note.domain.model.Note

sealed interface NotesEvent {
    data class ShowSnackbar(val message: UiText) : NotesEvent
    data class NavigateToNoteDetail(val noteId: Int, val noteColor: Int) : NotesEvent
    data class RequestBiometric(
        val note: Note,
        val intent: BiometricIntent,
    ) : NotesEvent
}

enum class BiometricIntent {
    /** User tapped a locked note to open it for viewing. Note stays locked; navigates to detail. */
    ViewLockedNote,

    /** User tapped "Lock" on an unlocked note via the long-press dropdown. Sets isLocked = true. */
    LockNote,

    /** User tapped "Unlock" on a locked note via the long-press dropdown. Sets isLocked = false. */
    UnlockNote,
}
