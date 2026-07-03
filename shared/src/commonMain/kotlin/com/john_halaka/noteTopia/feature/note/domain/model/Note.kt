package com.john_halaka.noteTopia.feature.note.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Note(
    @PrimaryKey
    val id: Int? = null,
    val title: String,
    val content: String,
    val timestamp: Long,
    val color: Int,
    val isFavourite: Boolean = false,
    val isDeleted: Boolean = false,
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
)
