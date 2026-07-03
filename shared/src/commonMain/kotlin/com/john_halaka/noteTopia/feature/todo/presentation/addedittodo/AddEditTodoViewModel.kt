package com.john_halaka.noteTopia.feature.todo.presentation.addedittodo

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import com.john_halaka.noteTopia.feature.todo.domain.repository.TodoRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.the_title_can_t_be_empty

class AddEditTodoViewModel(
    private val todoRepository: TodoRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditTodoState())
    val state: StateFlow<AddEditTodoState> = _state.asStateFlow()

    private val _events = Channel<AddEditTodoEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        bootstrapFromNavArgs()
    }

    // TODO(Phase 8): switch to type-safe nav reading once AddEditTodoRoute exists:
    //   val route = savedStateHandle.toRoute<AddEditTodoRoute>()
    //   val todoIdArg = route.todoId?.takeIf { it != -1 }
    // String-key read below is a temporary stand-in until navigation/ routes land.
    private fun bootstrapFromNavArgs() {
        val todoIdArg = savedStateHandle.get<Int>(KEY_TODO_ID)?.takeIf { it != -1 }
        _state.update { it.copy(todoId = todoIdArg, isLoading = todoIdArg != null) }
        if (todoIdArg != null) {
            loadExistingTodo(todoIdArg)
        }
    }

    private fun loadExistingTodo(todoId: Int) {
        viewModelScope.launch {
            val todo = todoRepository.getTodoById(todoId)
            if (todo == null) {
                Logger.w { "AddEditTodo: todo $todoId not found" }
                _state.update { it.copy(isLoading = false) }
                emitEvent(AddEditTodoEvent.NavigateBack)
                return@launch
            }
            _state.update {
                it.copy(
                    todoId = todo.id,
                    titleTextFieldState = TextFieldState(todo.title),
                    descriptionTextFieldState = TextFieldState(todo.description.orEmpty()),
                    completed = todo.completed,
                    isLoading = false,
                )
            }
        }
    }

    fun onAction(action: AddEditTodoAction) {
        when (action) {
            AddEditTodoAction.OnSaveClick -> saveTodo()
            AddEditTodoAction.OnBackClick -> saveTodo()
        }
    }

    private fun saveTodo() {
        val current = _state.value
        val title = current.titleTextFieldState.text.toString().trim()
        if (title.isEmpty()) {
            emitEvent(
                AddEditTodoEvent.ShowSnackbar(
                    UiText.StringResource(Res.string.the_title_can_t_be_empty),
                ),
            )
            return
        }

        val description = current.descriptionTextFieldState.text.toString().trim()
        viewModelScope.launch {
            todoRepository.addTodo(
                Todo(
                    id = current.todoId,
                    title = title,
                    description = description,
                    completed = current.completed,
                ),
            )
            emitEvent(AddEditTodoEvent.NavigateBack)
        }
    }

    private fun emitEvent(event: AddEditTodoEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Logger.d { "AddEditTodoViewModel cleared" }
    }

    companion object {
        const val KEY_TODO_ID = "todoId"
    }
}
