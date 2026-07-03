package com.john_halaka.noteTopia.feature.todo.presentation.todolist

import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo

sealed interface TodoListEvent {
    data class ShowSnackbar(
        val message: UiText,
        val actionLabel: UiText? = null,
    ) : TodoListEvent
    data object NavigateToAddTodo : TodoListEvent
    data class NavigateToEditTodo(val todoId: Int) : TodoListEvent
}
