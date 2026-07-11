package com.john_halaka.noteTopia.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.john_halaka.noteTopia.feature.note.presentation.addeditnote.AddEditNoteRoot
import com.john_halaka.noteTopia.feature.note.presentation.deletednotes.DeletedNotesRoot
import com.john_halaka.noteTopia.feature.note.presentation.favnotes.FavNotesRoot
import com.john_halaka.noteTopia.feature.note.presentation.lockednotes.LockedNotesRoot
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesRoot
import com.john_halaka.noteTopia.feature.todo.presentation.addedittodo.AddEditTodoRoot
import com.john_halaka.noteTopia.feature.todo.presentation.todolist.TodoListRoot

@Composable
fun AppNavHost(
    navController: NavHostController,
    onMenuClick: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = NoteListRoute,
    ) {
        composable<NoteListRoute> {
            NotesRoot(
                onMenuClick = onMenuClick,
                onNavigateToAddNote = {
                    navController.navigate(AddEditNoteRoute())
                },
                onNavigateToNoteDetail = { noteId, noteColor ->
                    navController.navigate(AddEditNoteRoute(noteId = noteId, noteColor = noteColor))
                },
            )
        }

        composable<FavNotesRoute> {
            FavNotesRoot(
                onMenuClick = onMenuClick,
                onNavigateToNoteDetail = { noteId, noteColor ->
                    navController.navigate(AddEditNoteRoute(noteId = noteId, noteColor = noteColor))
                },
            )
        }

        composable<DeletedNotesRoute> {
            DeletedNotesRoot(
                onBackClick = { navController.popBackStack() },
                onNavigateToNoteDetail = { noteId, noteColor ->
                    navController.navigate(AddEditNoteRoute(noteId = noteId, noteColor = noteColor))
                },
            )
        }

        composable<LockedNotesRoute> {
            LockedNotesRoot(
                onBackClick = { navController.popBackStack() },
                onNavigateToNoteDetail = { noteId, noteColor ->
                    navController.navigate(AddEditNoteRoute(noteId = noteId, noteColor = noteColor))
                },
            )
        }

        composable<AddEditNoteRoute> {
            AddEditNoteRoot(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<TodoListRoute> {
            TodoListRoot(
                onMenuClick = onMenuClick,
                onNavigateToAddTodo = {
                    navController.navigate(AddEditTodoRoute())
                },
                onNavigateToEditTodo = { todoId ->
                    navController.navigate(AddEditTodoRoute(todoId = todoId))
                },
            )
        }

        composable<AddEditTodoRoute> {
            AddEditTodoRoot(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
