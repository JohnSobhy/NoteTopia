package com.john_halaka.noteTopia.feature.note.presentation.lockednotes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesScreenBody
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesScreenConfig
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesViewModel
import com.john_halaka.noteTopia.feature.note.presentation.notes.TopBarMode
import com.john_halaka.noteTopia.feature.note.presentation.notes.WireNotesEventsAndBiometric
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.NoteItemDropdownMode
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.locked_notes
import notetopia.shared.generated.resources.you_have_no_locked_notes
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LockedNotesRoot(
    onBackClick: () -> Unit = {},
    onNavigateToNoteDetail: (noteId: Int, noteColor: Int) -> Unit = { _, _ -> },
) {
    val viewModel: NotesViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val notes by viewModel.lockedNotes.collectAsState(emptyList())
    val snackbarHostState = remember { SnackbarHostState() }

    WireNotesEventsAndBiometric(
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
        onNavigateToNoteDetail = onNavigateToNoteDetail,
    )

    NotesScreenBody(
        config = NotesScreenConfig(
            titleResource = Res.string.locked_notes,
            topBarMode = TopBarMode.BackButton(onBackClick),
            showSortAction = true,
            showViewAction = true,
            showFavoriteIcon = true,
            dropdownMode = NoteItemDropdownMode.Default,
            itemsClickable = true,
            leadingSpacerDp = 16.dp,
            emptyMessageResource = Res.string.you_have_no_locked_notes,
        ),
        state = state,
        notesList = notes,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
        onMenuClick = {},
        onNavigateToAddNote = {},
    )
}
