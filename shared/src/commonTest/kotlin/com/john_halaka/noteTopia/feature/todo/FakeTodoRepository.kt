package com.john_halaka.noteTopia.feature.todo

import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import com.john_halaka.noteTopia.feature.todo.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeTodoRepository(initial: List<Todo> = emptyList()) : TodoRepository {
    private val state = MutableStateFlow(initial)
    var lastDeletedId: Int? = null
        private set
    var lastInserted: Todo? = null
        private set

    override fun getAllTodos(): Flow<List<Todo>> = state.asStateFlow()
    override suspend fun addTodo(todo: Todo) {
        lastInserted = todo
        state.value = (state.value.filterNot { it.id == todo.id } + todo)
    }
    override suspend fun deleteTodo(todo: Todo) {
        lastDeletedId = todo.id
        state.value = state.value.filterNot { it.id == todo.id }
    }
    override suspend fun getTodoById(id: Int): Todo? = state.value.firstOrNull { it.id == id }
}
