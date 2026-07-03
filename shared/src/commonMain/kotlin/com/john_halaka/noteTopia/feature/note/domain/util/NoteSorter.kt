package com.john_halaka.noteTopia.feature.note.domain.util

import com.john_halaka.noteTopia.feature.note.domain.model.Note

fun List<Note>.applyNoteOrder(order: NoteOrder): List<Note> {
    val (pinned, unpinned) = partition { it.isPinned }
    return pinned.sortedBy(order) + unpinned.sortedBy(order)
}

private fun List<Note>.sortedBy(order: NoteOrder): List<Note> = when (order.orderType) {
    OrderType.Ascending -> when (order) {
        is NoteOrder.Title -> sortedBy { it.title.lowercase() }
        is NoteOrder.Date -> sortedBy { it.timestamp }
        is NoteOrder.Color -> sortedBy { it.color }
    }
    OrderType.Descending -> when (order) {
        is NoteOrder.Title -> sortedByDescending { it.title.lowercase() }
        is NoteOrder.Date -> sortedByDescending { it.timestamp }
        is NoteOrder.Color -> sortedByDescending { it.color }
    }
}
