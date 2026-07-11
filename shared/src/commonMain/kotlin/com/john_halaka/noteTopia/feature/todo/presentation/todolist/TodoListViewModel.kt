package com.john_halaka.noteTopia.feature.todo.presentation.todolist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.core.util.AppLogger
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
import notetopia.shared.generated.resources.todo_deleted
import notetopia.shared.generated.resources.undo

class TodoListViewModel(
    private val todoRepository: TodoRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TodoListState())
    val state: StateFlow<TodoListState> = _state.asStateFlow()

    private val _events = Channel<TodoListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var deletedTodo: Todo? = null

    init {
        observeTodos()
    }

    private fun observeTodos() {
        viewModelScope.launch {
            todoRepository.getAllTodos().collect { todos ->
                _state.update {
                    it.copy(todos = todos.asReversed(), isLoading = false)
                }
            }
        }
    }

    fun onAction(action: TodoListAction) {
        when (action) {
            is TodoListAction.OnTodoClick -> {
                val todoId = action.todo.id ?: return
                emitEvent(TodoListEvent.NavigateToEditTodo(todoId))
            }

            TodoListAction.OnAddTodoClick -> emitEvent(TodoListEvent.NavigateToAddTodo)
            is TodoListAction.OnDeleteTodoClick -> deleteTodo(action.todo)
            TodoListAction.OnUndoDeleteClick -> undoDelete()
            is TodoListAction.OnCompletedChange -> updateCompletion(action.todo, action.isCompleted)
        }
    }

    private fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            deletedTodo = todo
            todoRepository.deleteTodo(todo)
            emitEvent(
                TodoListEvent.ShowSnackbar(
                    message = UiText.StringResource(Res.string.todo_deleted),
                    actionLabel = UiText.StringResource(Res.string.undo),
                ),
            )
        }
    }

    private fun undoDelete() {
        val toRestore = deletedTodo ?: return
        viewModelScope.launch {
            todoRepository.addTodo(toRestore)
            deletedTodo = null
        }
    }

    private fun updateCompletion(todo: Todo, isCompleted: Boolean) {
        viewModelScope.launch {
            todoRepository.addTodo(todo.copy(completed = isCompleted))
        }
    }

    private fun emitEvent(event: TodoListEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        AppLogger.d(message = "TodoListViewModel cleared")
    }
}
