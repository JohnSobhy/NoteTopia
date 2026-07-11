package com.john_halaka.noteTopia.feature.todo.presentation.todolist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.john_halaka.noteTopia.core.presentation.ObserveAsEvents
import com.john_halaka.noteTopia.core.presentation.resolveAsString
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import com.john_halaka.noteTopia.feature.todo.presentation.todolist.components.TodoItem
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.add
import notetopia.shared.generated.resources.menu
import notetopia.shared.generated.resources.todo_list
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.composables.icons.materialicons.filled.Add
import com.composables.icons.materialicons.filled.Menu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListRoot(
    onNavigateToAddTodo: () -> Unit = {},
    onNavigateToEditTodo: (Int) -> Unit = {},
    onMenuClick: () -> Unit = {},
) {
    val viewModel: TodoListViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is TodoListEvent.ShowSnackbar -> {
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message.resolveAsString(),
                        actionLabel = event.actionLabel?.resolveAsString(),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onAction(TodoListAction.OnUndoDeleteClick)
                    }
                }
            }
            TodoListEvent.NavigateToAddTodo -> onNavigateToAddTodo()
            is TodoListEvent.NavigateToEditTodo -> onNavigateToEditTodo(event.todoId)
        }
    }

    TodoListScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
        onMenuClick = onMenuClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    state: TodoListState,
    onAction: (TodoListAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(Res.string.todo_list)) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Menu,
                            contentDescription = stringResource(Res.string.menu),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = { onAction(TodoListAction.OnAddTodoClick) },
            ) {
                Icon(
                    imageVector = MaterialIcons.Filled.Add,
                    contentDescription = stringResource(Res.string.add),
                )
            }
        },
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            items(items = state.todos, key = { it.id ?: -1 }) { todo ->
                TodoItem(
                    todo = todo,
                    onAction = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAction(TodoListAction.OnTodoClick(todo)) }
                        .padding(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoListScreenPreview() {
    TodoListScreen(
        state = TodoListState(
            todos = listOf(
                Todo(id = 1, title = "Read for 20 minutes", description = "Chapter 3 of the book", completed = false),
                Todo(id = 2, title = "Groceries", description = null, completed = true),
                Todo(id = 3, title = "Workout", description = "Push + Pull day", completed = false),
            ),
            isLoading = false,
        ),
        onAction = {},
        snackbarHostState = remember { SnackbarHostState() },
    )
}
