package com.john_halaka.noteTopia.feature.notecolor.data

import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor
import com.john_halaka.noteTopia.feature.notecolor.domain.repository.NoteColorRepository

class RoomNoteColorRepository(
    private val dao: NoteColorDao,
) : NoteColorRepository {
    override suspend fun getAll(): List<NoteColor> = dao.getAll()
    override suspend fun insert(color: NoteColor) = dao.insert(color)
    override suspend fun delete(color: NoteColor) = dao.delete(color)
    override suspend fun deleteAll() = dao.deleteAll()
    override suspend fun colorExists(argb: Int): Int = dao.colorExists(argb)
}
