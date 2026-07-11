package com.john_halaka.noteTopia.feature.note.presentation.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.john_halaka.noteTopia.core.designsystem.BabyBlue
import com.john_halaka.noteTopia.core.designsystem.Typography
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.NoteItem
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.NoteItemDropdownMode
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.NotesViewDropDownMenu
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.SearchTextField
import com.john_halaka.noteTopia.feature.note.presentation.notes.components.SortDropDownMenu
import kotlinx.coroutines.delay
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.add_a_note
import notetopia.shared.generated.resources.add_your_first_note
import notetopia.shared.generated.resources.back
import notetopia.shared.generated.resources.change_notes_view_to_grid
import notetopia.shared.generated.resources.find_in_your_notes
import notetopia.shared.generated.resources.menu
import notetopia.shared.generated.resources.notes
import notetopia.shared.generated.resources.search_icon
import notetopia.shared.generated.resources.sort_notes
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.composables.icons.materialicons.filled.Add
import com.composables.icons.materialicons.filled.Arrow_back
import com.composables.icons.materialicons.filled.Grid_view
import com.composables.icons.materialicons.filled.Menu
import com.composables.icons.materialicons.filled.Search
import com.composables.icons.materialicons.filled.Sort


sealed interface TopBarMode {
    data object DrawerTrigger : TopBarMode
    data class BackButton(val onBackClick: () -> Unit) : TopBarMode
}

data class NotesScreenConfig(
    val titleResource: StringResource,
    val topBarMode: TopBarMode,
    val showSortAction: Boolean = true,
    val showViewAction: Boolean = true,
    val showFab: Boolean = false,
    val showSearchRow: Boolean = false,
    val leadingSpacerDp: Dp = 0.dp,
    val showFavoriteIcon: Boolean = true,
    val dropdownMode: NoteItemDropdownMode = NoteItemDropdownMode.Default,
    val itemsClickable: Boolean = true,
    val forceGridView: Boolean = false,
    val emptyMessageResource: StringResource,
)

@Composable
fun NotesRoot(
    onNavigateToAddNote: () -> Unit = {},
    onNavigateToNoteDetail: (noteId: Int, noteColor: Int) -> Unit = { _, _ -> },
    onMenuClick: () -> Unit = {},
) {
    val viewModel: NotesViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val notes by viewModel.activeNotes.collectAsState(emptyList())
    val snackbarHostState = remember { SnackbarHostState() }

    WireNotesEventsAndBiometric(
        viewModel = viewModel,
        snackbarHostState = snackbarHostState,
        onNavigateToNoteDetail = onNavigateToNoteDetail,
    )

    NotesScreenBody(
        config = NotesScreenConfig(
            titleResource = Res.string.notes,
            topBarMode = TopBarMode.DrawerTrigger,
            showFab = true,
            showSearchRow = true,
            showFavoriteIcon = true,
            dropdownMode = NoteItemDropdownMode.Default,
            itemsClickable = true,
            emptyMessageResource = Res.string.add_your_first_note,
        ),
        state = state,
        notesList = notes,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
        onMenuClick = onMenuClick,
        onNavigateToAddNote = onNavigateToAddNote,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotesScreenBody(
    config: NotesScreenConfig,
    state: NotesState,
    notesList: List<Note>,
    onAction: (NotesAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMenuClick: () -> Unit,
    onNavigateToAddNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val searchTextFieldState = remember { TextFieldState() }
    val searchText = searchTextFieldState.text.toString()

    Scaffold(
        modifier = modifier,
        topBar = {
            NotesTopBar(
                config = config,
                state = state,
                onAction = onAction,
                onMenuClick = onMenuClick,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (config.showFab) {
                FloatingActionButton(
                    shape = CircleShape,
                    onClick = onNavigateToAddNote,
                ) {
                    Icon(
                        imageVector = MaterialIcons.Filled.Add,
                        contentDescription = stringResource(Res.string.add_a_note),
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (config.showSearchRow) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        SearchTextField(
                            state = searchTextFieldState,
                            leadingIcon = {
                                Icon(
                                    imageVector = MaterialIcons.Filled.Search,
                                    contentDescription = stringResource(Res.string.search_icon),
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.clickable(onClick = { focusManager.clearFocus() }),
                                )
                            },
                            placeholder = {
                                Text(
                                    stringResource(Res.string.find_in_your_notes),
                                    style = Typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                )
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                } else if (config.leadingSpacerDp > 0.dp) {
                    Spacer(modifier = Modifier.height(config.leadingSpacerDp))
                }

                if (notesList.isEmpty()) {
                    var showProgress by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        delay(1000)
                        showProgress = false
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (showProgress) {
                            CircularProgressIndicator(color = BabyBlue)
                        } else {
                            Text(text = stringResource(config.emptyMessageResource))
                        }
                    }
                } else {
                    val visibleNotes = if (config.showSearchRow && searchText.isNotEmpty()) {
                        notesList.filter {
                            it.title.contains(searchText, ignoreCase = true) ||
                                    it.content.contains(searchText, ignoreCase = true)
                        }
                    } else {
                        notesList
                    }
                    val effectiveViewType =
                        if (config.forceGridView) ViewType.GRID else state.viewType
                    NotesListLayout(
                        notes = visibleNotes,
                        viewType = effectiveViewType,
                        config = config,
                        onAction = onAction,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesTopBar(
    config: NotesScreenConfig,
    state: NotesState,
    onAction: (NotesAction) -> Unit,
    onMenuClick: () -> Unit,
) {
    val title: @Composable () -> Unit = {
        if (config.topBarMode is TopBarMode.DrawerTrigger) {
            Text(text = stringResource(config.titleResource), style = Typography.headlineLarge)
        } else {
            Text(text = stringResource(config.titleResource))
        }
    }
    val navigationIcon: @Composable () -> Unit = {
        when (val mode = config.topBarMode) {
            TopBarMode.DrawerTrigger -> IconButton(onClick = onMenuClick) {
                Icon(
                   imageVector = MaterialIcons.Filled.Menu,
                    contentDescription = stringResource(Res.string.menu),
                )
            }

            is TopBarMode.BackButton -> IconButton(onClick = mode.onBackClick) {
                Icon(
                    imageVector = MaterialIcons.Filled.Arrow_back,
                    contentDescription = stringResource(Res.string.back),
                )
            }
        }
    }
    val actions: @Composable RowScope.() -> Unit = {
        NotesTopBarActions(config = config, state = state, onAction = onAction)
    }

    if (config.topBarMode is TopBarMode.DrawerTrigger) {
        CenterAlignedTopAppBar(title = title, navigationIcon = navigationIcon, actions = actions)
    } else {
        TopAppBar(title = title, navigationIcon = navigationIcon, actions = actions)
    }
}

@Composable
private fun RowScope.NotesTopBarActions(
    config: NotesScreenConfig,
    state: NotesState,
    onAction: (NotesAction) -> Unit,
) {
    if (config.showSortAction) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            IconButton(
                onClick = {
                    onAction(NotesAction.OnToggleOrderSection)
                    expanded = !expanded
                },
            ) {
                Icon(
                    imageVector = MaterialIcons.Filled.Sort,
                    contentDescription = stringResource(Res.string.sort_notes),
                )
            }
            SortDropDownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                noteOrder = state.noteOrder,
                onOrderChange = { onAction(NotesAction.OnOrderChange(it)) },
            )
        }
    }
    if (config.showViewAction) {
        var viewMenuExpanded by remember { mutableStateOf(false) }
        Box {
            IconButton(onClick = { viewMenuExpanded = !viewMenuExpanded }) {
                Icon(
                    imageVector = MaterialIcons.Filled.Grid_view,
                    contentDescription = stringResource(Res.string.change_notes_view_to_grid),
                )
            }
            NotesViewDropDownMenu(
                viewMenuExpanded = viewMenuExpanded,
                onDismiss = { viewMenuExpanded = false },
                viewType = state.viewType,
                onViewChanged = { onAction(NotesAction.OnViewTypeChange(it)) },
            )
        }
    }
}

@Composable
private fun NotesListLayout(
    notes: List<Note>,
    viewType: ViewType,
    config: NotesScreenConfig,
    onAction: (NotesAction) -> Unit,
) {
    when (viewType) {
        ViewType.GRID ->
            NoteGrid(
                notes = notes,
                columns = 2,
                cellHeight = 140.dp,
                config = config,
                onAction = onAction
            )

        ViewType.SMALL_GRID ->
            NoteGrid(
                notes = notes,
                columns = 3,
                cellHeight = 120.dp,
                config = config,
                onAction = onAction
            )

        ViewType.LIST -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 8.dp),
            ) {
                items(items = notes, key = { it.id ?: -1 }) { note ->
                    NoteItem(
                        note = note,
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        isClickable = config.itemsClickable,
                        showFavoriteIcon = config.showFavoriteIcon,
                        dropdownMode = config.dropdownMode,
                        onAction = onAction,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun NoteGrid(
    notes: List<Note>,
    columns: Int,
    cellHeight: Dp,
    config: NotesScreenConfig,
    onAction: (NotesAction) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.padding(8.dp),
    ) {
        items(items = notes, key = { it.id ?: -1 }) { note ->
            NoteItem(
                note = note,
                modifier = Modifier.fillMaxWidth().height(cellHeight),
                isClickable = config.itemsClickable,
                showFavoriteIcon = config.showFavoriteIcon,
                dropdownMode = config.dropdownMode,
                onAction = onAction,
            )
        }
    }
}
