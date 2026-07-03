package com.john_halaka.noteTopia.feature.todo.presentation.addedittodo

sealed interface AddEditTodoAction {
    data object OnSaveClick : AddEditTodoAction
    data object OnBackClick : AddEditTodoAction
}
