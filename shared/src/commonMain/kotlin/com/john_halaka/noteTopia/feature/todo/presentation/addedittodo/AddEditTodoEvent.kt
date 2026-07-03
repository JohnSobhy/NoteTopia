package com.john_halaka.noteTopia.feature.todo.presentation.addedittodo

import com.john_halaka.noteTopia.core.presentation.UiText

sealed interface AddEditTodoEvent {
    data object NavigateBack : AddEditTodoEvent
    data class ShowSnackbar(val message: UiText) : AddEditTodoEvent
}
