package com.john_halaka.noteTopia.feature.todo.presentation.todolist

import com.john_halaka.noteTopia.feature.todo.domain.model.Todo

data class TodoListState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = true,
)
