package com.john_halaka.noteTopia.feature.note.presentation.notes

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType

data class NotesState(
    val notes: List<Note> = emptyList(),
    val noteOrder: NoteOrder = NoteOrder.DEFAULT,
    val viewType: ViewType = ViewType.DEFAULT,
    val isOrderSectionVisible: Boolean = false,
    val isLoading: Boolean = true,
)
