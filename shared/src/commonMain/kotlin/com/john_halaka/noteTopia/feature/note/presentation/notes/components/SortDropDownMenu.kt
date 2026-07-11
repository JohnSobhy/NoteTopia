package com.john_halaka.noteTopia.feature.note.presentation.notes.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Arrow_downward
import com.composables.icons.materialicons.filled.Arrow_upward
import com.composables.icons.materialicons.filled.Check
import com.john_halaka.noteTopia.core.designsystem.BrandGreen
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.OrderType
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.color
import notetopia.shared.generated.resources.date
import notetopia.shared.generated.resources.title
import org.jetbrains.compose.resources.stringResource

private data class SortDropDownMenuItem(
    val text: String,
    val trailingIcon: ImageVector,
    val noteOrder: NoteOrder,
)

@Composable
fun SortDropDownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    noteOrder: NoteOrder,
    onOrderChange: (NoteOrder) -> Unit,
) {
    val menuItems: List<SortDropDownMenuItem> = listOf(
        SortDropDownMenuItem(
            text = stringResource(Res.string.date),
            trailingIcon = MaterialIcons.Filled.Arrow_downward,
            noteOrder = NoteOrder.Date(OrderType.Descending),
        ),
        SortDropDownMenuItem(
            text = stringResource(Res.string.date),
            trailingIcon = MaterialIcons.Filled.Arrow_upward,
            noteOrder = NoteOrder.Date(OrderType.Ascending),
        ),
        SortDropDownMenuItem(
            text = stringResource(Res.string.title),
            trailingIcon = MaterialIcons.Filled.Arrow_downward,
            noteOrder = NoteOrder.Title(OrderType.Descending),
        ),
        SortDropDownMenuItem(
            text = stringResource(Res.string.title),
            trailingIcon = MaterialIcons.Filled.Arrow_upward,
            noteOrder = NoteOrder.Title(OrderType.Ascending),
        ),
        SortDropDownMenuItem(
            text = stringResource(Res.string.color),
            trailingIcon = MaterialIcons.Filled.Arrow_downward,
            noteOrder = NoteOrder.Color(OrderType.Descending),
        ),
        SortDropDownMenuItem(
            text = stringResource(Res.string.color),
            trailingIcon = MaterialIcons.Filled.Arrow_upward,
            noteOrder = NoteOrder.Color(OrderType.Ascending),
        ),
    )

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        menuItems.chunked(2).forEach { rowItems ->
            Row(Modifier.fillMaxWidth()) {
                rowItems.forEach { item ->
                    Box(modifier = Modifier.weight(1f)) {
                        DropdownMenuItem(
                            leadingIcon = {
                                if (noteOrder.toString() == item.noteOrder.toString() &&
                                    noteOrder.orderType == item.noteOrder.orderType
                                ) {
                                    Icon(
                                        imageVector = MaterialIcons.Filled.Check,
                                        tint = BrandGreen,
                                        contentDescription = null,
                                    )
                                }
                            },
                            text = { Text(text = item.text) },
                            trailingIcon = {
                                Icon(
                                    imageVector = item.trailingIcon,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                onOrderChange(item.noteOrder)
                                onDismissRequest()
                            },
                        )
                    }
                }
            }
        }
    }
}
