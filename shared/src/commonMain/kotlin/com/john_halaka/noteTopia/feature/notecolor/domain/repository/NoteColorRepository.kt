package com.john_halaka.noteTopia.feature.notecolor.domain.repository

import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor

interface NoteColorRepository {
    suspend fun getAll(): List<NoteColor>
    suspend fun insert(color: NoteColor)
    suspend fun delete(color: NoteColor)
    suspend fun deleteAll()
    suspend fun colorExists(argb: Int): Int
}
