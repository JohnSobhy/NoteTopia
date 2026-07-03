package com.john_halaka.noteTopia.feature.todo.presentation.todolist

import app.cash.turbine.test
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.todo.FakeTodoRepository
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.todo_deleted
import notetopia.shared.generated.resources.undo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_loads_todos_in_reverse_order() = runTest {
        val repo = FakeTodoRepository(listOf(todo(1, "first"), todo(2, "second")))
        val vm = TodoListViewModel(repo)

        val loaded = vm.state.value
        assertEquals(false, loaded.isLoading)
        assertEquals(listOf(2, 1), loaded.todos.map { it.id })
    }

    @Test
    fun delete_emits_snackbar_with_undo_and_removes_todo() = runTest {
        val repo = FakeTodoRepository(listOf(todo(1, "first")))
        val vm = TodoListViewModel(repo)

        vm.events.test {
            vm.onAction(TodoListAction.OnDeleteTodoClick(todo(1, "first")))
            val event = assertIs<TodoListEvent.ShowSnackbar>(awaitItem())
            val message = assertIs<UiText.StringResource>(event.message)
            assertEquals(Res.string.todo_deleted, message.resource)
            val actionLabel = assertIs<UiText.StringResource>(event.actionLabel)
            assertEquals(Res.string.undo, actionLabel.resource)
        }

        vm.state.test {
            val state = awaitItem()
            assertEquals(true, state.todos.none { it.id == 1 })
        }
    }

    @Test
    fun undo_delete_restores_todo() = runTest {
        val repo = FakeTodoRepository(listOf(todo(1, "first")))
        val vm = TodoListViewModel(repo)

        vm.onAction(TodoListAction.OnDeleteTodoClick(todo(1, "first")))
        vm.onAction(TodoListAction.OnUndoDeleteClick)

        val state = vm.state.value
        assertEquals(1, state.todos.size)
        assertEquals(1, state.todos.first().id)
    }

    @Test
    fun add_todo_click_emits_navigate_event() = runTest {
        val vm = TodoListViewModel(FakeTodoRepository(emptyList()))
        vm.events.test {
            vm.onAction(TodoListAction.OnAddTodoClick)
            assertIs<TodoListEvent.NavigateToAddTodo>(awaitItem())
        }
    }

    private fun todo(id: Int, title: String) = Todo(id = id, title = title, description = null, completed = false)
}

