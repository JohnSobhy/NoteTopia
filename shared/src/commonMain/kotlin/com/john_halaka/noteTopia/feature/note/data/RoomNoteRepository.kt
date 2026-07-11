package com.john_halaka.noteTopia.feature.note.data

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow

class RoomNoteRepository(
    private val dao: NoteDao,
) : NoteRepository {
    override fun getAllNotes(): Flow<List<Note>> = dao.getAllNotes()

    override suspend fun getNoteById(id: Int): Note? = dao.getNoteById(id)
    override suspend fun insertNote(note: Note) = dao.insertNote(note)
    override suspend fun deleteNote(note: Note) = dao.deleteNote(note)

    override suspend fun updateNote(noteId: Int, isFavourite: Boolean) =
        dao.updateIsFavourite(noteId, isFavourite)

    override suspend fun moveNoteToTrash(noteId: Int, isDeleted: Boolean) =
        dao.updateIsDeleted(noteId, isDeleted)

    override suspend fun pinNote(noteId: Int, isPinned: Boolean) =
        dao.updateIsPinned(noteId, isPinned)

    override suspend fun lockNote(noteId: Int, isLocked: Boolean) =
        dao.updateIsLocked(noteId, isLocked)
}
