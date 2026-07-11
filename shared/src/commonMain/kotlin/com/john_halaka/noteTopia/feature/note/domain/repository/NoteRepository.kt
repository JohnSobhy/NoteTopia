package com.john_halaka.noteTopia.feature.note.domain.repository

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getAllNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Int): Note?
    suspend fun insertNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun updateNote(noteId: Int, isFavourite: Boolean)
    suspend fun moveNoteToTrash(noteId: Int, isDeleted: Boolean)
    suspend fun pinNote(noteId: Int, isPinned: Boolean)
    suspend fun lockNote(noteId: Int, isLocked: Boolean)
}
