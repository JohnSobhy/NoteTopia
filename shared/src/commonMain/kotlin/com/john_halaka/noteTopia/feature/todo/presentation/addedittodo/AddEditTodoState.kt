package com.john_halaka.noteTopia.feature.todo.presentation.addedittodo

import androidx.compose.foundation.text.input.TextFieldState

data class AddEditTodoState(
    val todoId: Int? = null,
    val titleTextFieldState: TextFieldState = TextFieldState(),
    val descriptionTextFieldState: TextFieldState = TextFieldState(),
    val completed: Boolean = false,
    val isLoading: Boolean = true,
) {
    val isNewTodo: Boolean get() = todoId == null
}
