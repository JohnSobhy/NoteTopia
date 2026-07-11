package com.john_halaka.noteTopia.navigation

import kotlinx.serialization.Serializable

@Serializable
data object NoteListRoute

@Serializable
data class AddEditNoteRoute(
    val noteId: Int = -1,
    val noteColor: Int = -1,
)

@Serializable
data object TodoListRoute

@Serializable
data class AddEditTodoRoute(
    val todoId: Int = -1,
)

@Serializable
data object FavNotesRoute

@Serializable
data object DeletedNotesRoute

@Serializable
data object LockedNotesRoute
