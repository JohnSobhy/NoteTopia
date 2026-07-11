package com.john_halaka.noteTopia.feature.note.presentation.notes.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Delete
import com.composables.icons.materialicons.filled.Favorite
import com.composables.icons.materialicons.filled.Favorite_border
import com.composables.icons.materialicons.filled.Lock
import com.composables.icons.materialicons.filled.Lock_open
import com.composables.icons.materialicons.filled.Push_pin
import com.composables.icons.materialicons.filled.Refresh
import com.john_halaka.noteTopia.core.designsystem.LightGray
import com.john_halaka.noteTopia.core.designsystem.MetallicGold
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesAction
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.cancel
import notetopia.shared.generated.resources.confirm
import notetopia.shared.generated.resources.delete
import notetopia.shared.generated.resources.delete_permanently
import notetopia.shared.generated.resources.lock
import notetopia.shared.generated.resources.mark_note_as_favorite
import notetopia.shared.generated.resources.note_color
import notetopia.shared.generated.resources.note_color_trans
import notetopia.shared.generated.resources.note_is_locked
import notetopia.shared.generated.resources.pinned_note
import notetopia.shared.generated.resources.pin
import notetopia.shared.generated.resources.restore
import notetopia.shared.generated.resources.this_note_will_be_removed_permanently
import notetopia.shared.generated.resources.unpin
import notetopia.shared.generated.resources.unlock
import notetopia.shared.generated.resources.warning
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private data class DropDownItem(
    val text: String,
    val icon: ImageVector,
)

enum class NoteItemDropdownMode { Default, Deleted }

@Composable
fun NoteItem(
    note: Note,
    modifier: Modifier,
    isClickable: Boolean,
    showFavoriteIcon: Boolean,
    dropdownMode: NoteItemDropdownMode,
    onAction: (NotesAction) -> Unit,
) {
    var showDeleteNoteDialog by remember { mutableStateOf(false) }
    var isContextMenuVisible by rememberSaveable { mutableStateOf(false) }
    var pressOffset by remember { mutableStateOf(DpOffset.Zero) }
    var itemHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }

    val unpinText = stringResource(Res.string.unpin)
    val pinText = stringResource(Res.string.pin)
    val unlockText = stringResource(Res.string.unlock)
    val lockText = stringResource(Res.string.lock)
    val deleteText = stringResource(Res.string.delete)
    val restoreText = stringResource(Res.string.restore)
    val deletePermanentlyText = stringResource(Res.string.delete_permanently)

    val defaultDropDownItems: List<DropDownItem> = listOf(
        DropDownItem(
            text = if (note.isPinned) unpinText else pinText,
            icon = MaterialIcons.Filled.Push_pin,
        ),
        DropDownItem(
            text = if (note.isLocked) unlockText else lockText,
            icon = if (note.isLocked) MaterialIcons.Filled.Lock_open else MaterialIcons.Filled.Lock,
        ),
        DropDownItem(
            text = deleteText,
            icon = MaterialIcons.Filled.Delete,
        ),
    )

    val deletedNoteDropDownItems: List<DropDownItem> = listOf(
        DropDownItem(restoreText, MaterialIcons.Filled.Refresh),
        DropDownItem(deletePermanentlyText, MaterialIcons.Filled.Delete),
    )

    val onItemClick: (DropDownItem) -> Unit = { item ->
        when (item.text) {
            deleteText -> onAction(NotesAction.OnTrashToggle(note))
            pinText, unpinText -> onAction(NotesAction.OnPinToggle(note))
            lockText, unlockText -> onAction(NotesAction.OnLockToggle(note))
            restoreText -> onAction(NotesAction.OnTrashToggle(note))
            deletePermanentlyText -> showDeleteNoteDialog = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
            .background(color = LightGray, shape = RoundedCornerShape(10.dp))
            .onSizeChanged {
                itemHeight = with(density) { it.height.toDp() }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .indication(interactionSource, LocalIndication.current)
                .pointerInput(true) {
                    detectTapGestures(
                        onPress = {
                            val press = PressInteraction.Press(it)
                            interactionSource.tryEmit(press)
                            tryAwaitRelease()
                            interactionSource.tryEmit(PressInteraction.Release(press))
                        },
                        onLongPress = {
                            isContextMenuVisible = true
                            pressOffset = DpOffset(it.x.toDp(), it.y.toDp())
                        },
                        onTap = {
                            if (isClickable) onAction(NotesAction.OnNoteClick(note))
                        },
                    )
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.note_color_trans),
                        contentDescription = stringResource(Res.string.note_color),
                        tint = Color(note.color),
                    )
                    if (note.isPinned && !note.isDeleted) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Push_pin,
                            modifier = Modifier.padding(top = 8.dp),
                            contentDescription = stringResource(Res.string.pinned_note),
                            tint = MetallicGold,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 16.dp),
                ) {
                    Text(
                        text = note.title,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 16.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (note.isLocked) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Lock,
                            contentDescription = stringResource(Res.string.note_is_locked),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    } else {
                        Text(
                            text = note.content,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            if (showFavoriteIcon) {
                IconButton(
                    onClick = { onAction(NotesAction.OnFavoriteToggle(note)) },
                    modifier = Modifier.align(Alignment.BottomEnd),
                ) {
                    Icon(
                        imageVector = if (note.isFavourite) MaterialIcons.Filled.Favorite
                            else MaterialIcons.Filled.Favorite_border,
                        contentDescription = stringResource(Res.string.mark_note_as_favorite),
                        tint = Color.Unspecified,
                    )
                }
            }
        }

        DropdownMenu(
            expanded = isContextMenuVisible,
            onDismissRequest = { isContextMenuVisible = false },
            offset = pressOffset.copy(
                y = pressOffset.y - itemHeight,
                x = pressOffset.x,
            ),
        ) {
            val items = if (dropdownMode == NoteItemDropdownMode.Default) defaultDropDownItems else deletedNoteDropDownItems
            items.forEach { item ->
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(imageVector = item.icon, contentDescription = item.text)
                    },
                    text = { Text(text = item.text) },
                    onClick = {
                        onItemClick(item)
                        isContextMenuVisible = false
                    },
                )
            }
        }
    }

    if (showDeleteNoteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteNoteDialog = false },
            title = { Text(stringResource(Res.string.warning)) },
            text = { Text(stringResource(Res.string.this_note_will_be_removed_permanently)) },
            confirmButton = {
                Button(onClick = {
                    onAction(NotesAction.OnDeletePermanently(note))
                    showDeleteNoteDialog = false
                }) { Text(stringResource(Res.string.confirm)) }
            },
            dismissButton = {
                Button(onClick = { showDeleteNoteDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
}
