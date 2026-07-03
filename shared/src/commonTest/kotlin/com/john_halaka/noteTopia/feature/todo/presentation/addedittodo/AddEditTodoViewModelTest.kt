package com.john_halaka.noteTopia.feature.todo.presentation.addedittodo

import androidx.lifecycle.SavedStateHandle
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
import notetopia.shared.generated.resources.the_title_can_t_be_empty
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AddEditTodoViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun new_todo_has_null_id_and_no_loading() = runTest {
        val vm = AddEditTodoViewModel(FakeTodoRepository(), SavedStateHandle())
        vm.state.test {
            val state = awaitItem()
            assertNull(state.todoId)
            assertEquals(false, state.isLoading)
        }
    }

    @Test
    fun save_with_blank_title_emits_validation_error() = runTest {
        val repo = FakeTodoRepository()
        val vm = AddEditTodoViewModel(repo, SavedStateHandle())

        vm.events.test {
            vm.onAction(AddEditTodoAction.OnSaveClick)
            val event = awaitItem()
            assertIs<AddEditTodoEvent.ShowSnackbar>(event)
            val msg = event.message
            assertIs<UiText.StringResource>(msg)
            assertEquals(Res.string.the_title_can_t_be_empty, msg.resource)
        }
        assertNull(repo.lastInserted, "no insert should happen on validation failure")
    }

    @Test
    fun save_with_title_inserts_and_navigates_back() = runTest {
        val repo = FakeTodoRepository()
        val vm = AddEditTodoViewModel(repo, SavedStateHandle())

        vm.state.value.titleTextFieldState.edit {
            replace(0, length, "Buy milk")
        }

        vm.events.test {
            vm.onAction(AddEditTodoAction.OnSaveClick)
            assertIs<AddEditTodoEvent.NavigateBack>(awaitItem())
        }
        val inserted = repo.lastInserted
        assertEquals("Buy milk", inserted?.title)
    }
}
