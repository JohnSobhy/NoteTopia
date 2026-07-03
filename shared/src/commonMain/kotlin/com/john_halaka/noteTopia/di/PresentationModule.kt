package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.feature.note.presentation.addeditnote.AddEditNoteViewModel
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesViewModel
import com.john_halaka.noteTopia.feature.todo.presentation.addedittodo.AddEditTodoViewModel
import com.john_halaka.noteTopia.feature.todo.presentation.todolist.TodoListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule: Module = module {
    viewModelOf(::NotesViewModel)
    viewModelOf(::AddEditNoteViewModel)
    viewModelOf(::TodoListViewModel)
    viewModelOf(::AddEditTodoViewModel)
}
