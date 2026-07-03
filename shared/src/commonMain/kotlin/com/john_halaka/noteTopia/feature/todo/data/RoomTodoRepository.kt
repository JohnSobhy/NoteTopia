package com.john_halaka.noteTopia.feature.todo.data

import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import com.john_halaka.noteTopia.feature.todo.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow

class RoomTodoRepository(
    private val dao: TodoDao,
) : TodoRepository {
    override fun getAllTodos(): Flow<List<Todo>> = dao.getAllTodos()
    override suspend fun addTodo(todo: Todo) = dao.addTodo(todo)
    override suspend fun deleteTodo(todo: Todo) = dao.deleteTodo(todo)
    override suspend fun getTodoById(id: Int): Todo? = dao.getTodoById(id)
}
