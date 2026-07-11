package com.john_halaka.noteTopia.feature.todo.presentation.todolist.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.materialicons.MaterialIcons
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import com.john_halaka.noteTopia.feature.todo.presentation.todolist.TodoListAction
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.delete
import org.jetbrains.compose.resources.stringResource
import com.composables.icons.materialicons.filled.Delete

@Composable
fun TodoItem(
    todo: Todo,
    onAction: (TodoListAction) -> Unit,
   modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = todo.completed,
            onCheckedChange = { isChecked ->
                onAction(TodoListAction.OnCompletedChange(todo, isChecked))
            },
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.secondary,
                uncheckedColor = MaterialTheme.colorScheme.onPrimary,
                checkmarkColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = todo.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
            )
            todo.description?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = it, maxLines = 3)
            }
        }
        IconButton(onClick = { onAction(TodoListAction.OnDeleteTodoClick(todo)) }) {
            Icon(
                imageVector = MaterialIcons.Filled.Delete,
                contentDescription = stringResource(Res.string.delete),
            )
        }
    }
}
