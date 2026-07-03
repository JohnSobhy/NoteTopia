package com.john_halaka.noteTopia.feature.todo.presentation.todolist

import com.john_halaka.noteTopia.feature.todo.domain.model.Todo

sealed interface TodoListAction {
    data class OnTodoClick(val todo: Todo) : TodoListAction
    data object OnAddTodoClick : TodoListAction
    data class OnDeleteTodoClick(val todo: Todo) : TodoListAction
    data object OnUndoDeleteClick : TodoListAction
    data class OnCompletedChange(val todo: Todo, val isCompleted: Boolean) : TodoListAction
}
