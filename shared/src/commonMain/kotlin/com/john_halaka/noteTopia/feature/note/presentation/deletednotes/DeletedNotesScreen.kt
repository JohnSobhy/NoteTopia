package com.john_halaka.noteTopia.feature.note.presentation.deletednotes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesScreenBody
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesScreenConfig
import com.john_halaka.noteTopia.feature.note.presentation.notes.NotesViewModel
import com.john_halaka.noteTopia.feature.note.presentation.notes.TopBarMode
import com.john_halaka.noteTopia.feature.note.presentation.notes.WireNotesEventsAndBiometric
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.NoteItemDropdownMode
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.recently_deleted_notes
import notetopia.shared.generated.resources.trash_can_is_empty
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DeletedNotesRoot(
    onBackClick: () -> Unit = {},
    onNavigateToNoteDetail: (noteId: Int, noteColor: Int) -> Unit = { _, _ -> },
) {
    val viewModel: NotesViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val notes by viewModel.deletedNotes.collectAsState(emptyList())
    val snackbarHostState = remember { SnackbarHostState() }

    WireNotesEventsAndBiometric(
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
        onNavigateToNoteDetail = onNavigateToNoteDetail,
    )

    NotesScreenBody(
        config = NotesScreenConfig(
            titleResource = Res.string.recently_deleted_notes,
            topBarMode = TopBarMode.BackButton(onBackClick),
            showSortAction = true,
            showViewAction = false,
            showFavoriteIcon = false,
            dropdownMode = NoteItemDropdownMode.Deleted,
            itemsClickable = false,
            forceGridView = true,
            emptyMessageResource = Res.string.trash_can_is_empty,
        ),
        state = state,
        notesList = notes,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
        onMenuClick = {},
        onNavigateToAddNote = {},
    )
}
