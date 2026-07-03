package com.john_halaka.noteTopia.feature.note.domain.util

enum class ViewType {
    GRID,
    LIST,
    SMALL_GRID;

    companion object {
        val DEFAULT = GRID

        fun fromString(name: String?): ViewType = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
