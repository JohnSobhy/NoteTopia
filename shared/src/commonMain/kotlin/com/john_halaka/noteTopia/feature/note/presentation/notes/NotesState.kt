package com.john_halaka.noteTopia.feature.note.presentation.notes

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder

data class NotesState(
    val notes: List<Note> = emptyList(),
    val favouriteNotes: List<Note> = emptyList(),
    val lockedNotes: List<Note> = emptyList(),
    val deletedNotes: List<Note> = emptyList(),
    val noteOrder: NoteOrder = NoteOrder.DEFAULT,
    val isOrderSectionVisible: Boolean = false,
    val isLoading: Boolean = true,
)
