package com.john_halaka.noteTopia.feature.note.presentation.notes.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Check
import com.composables.icons.materialicons.filled.Grid_on
import com.composables.icons.materialicons.filled.Grid_view
import com.composables.icons.materialicons.filled.List
import com.john_halaka.noteTopia.core.designsystem.BrandGreen
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.grid
import notetopia.shared.generated.resources.list
import notetopia.shared.generated.resources.small_grid
import org.jetbrains.compose.resources.stringResource

private data class NotesViewDropDownItem(
    val text: String,
    val leadingIcon: ImageVector,
    val viewType: ViewType,
)

@Composable
fun NotesViewDropDownMenu(
    viewMenuExpanded: Boolean,
    onDismiss: () -> Unit,
    viewType: ViewType,
    onViewChanged: (ViewType) -> Unit,
) {
    val menuItems: List<NotesViewDropDownItem> = listOf(
        NotesViewDropDownItem(
            text = stringResource(Res.string.grid),
            leadingIcon = MaterialIcons.Filled.Grid_view,
            viewType = ViewType.GRID,
        ),
        NotesViewDropDownItem(
            text = stringResource(Res.string.list),
            leadingIcon = MaterialIcons.Filled.List,
            viewType = ViewType.LIST,
        ),
        NotesViewDropDownItem(
            text = stringResource(Res.string.small_grid),
            leadingIcon = MaterialIcons.Filled.Grid_on,
            viewType = ViewType.SMALL_GRID,
        ),
    )
    DropdownMenu(
        expanded = viewMenuExpanded,
        onDismissRequest = onDismiss,
    ) {
        menuItems.forEach { item ->
            DropdownMenuItem(
                text = { Text(text = item.text) },
                leadingIcon = {
                    Icon(
                        imageVector = item.leadingIcon,
                        contentDescription = item.text,
                    )
                },
                trailingIcon = {
                    if (item.viewType == viewType) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Check,
                            tint = BrandGreen,
                            contentDescription = null,
                        )
                    }
                },
                onClick = { onViewChanged(item.viewType) },
            )
        }
    }
}
