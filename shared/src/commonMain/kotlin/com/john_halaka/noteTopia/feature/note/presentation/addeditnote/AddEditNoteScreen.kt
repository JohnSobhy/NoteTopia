package com.john_halaka.noteTopia.feature.note.presentation.addeditnote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.john_halaka.noteTopia.core.designsystem.defaultNoteColors
import com.john_halaka.noteTopia.core.presentation.ObserveAsEvents
import com.john_halaka.noteTopia.core.presentation.resolveAsString
import com.john_halaka.noteTopia.feature.note.presentation.addeditnote.components.ColorPicker
import com.john_halaka.noteTopia.feature.note.presentation.addeditnote.components.TransparentHintTextField
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.back
import notetopia.shared.generated.resources.delete_note
import notetopia.shared.generated.resources.enter_the_content_of_your_note
import notetopia.shared.generated.resources.enter_title
import notetopia.shared.generated.resources.mark_note_as_favorite
import notetopia.shared.generated.resources.note_color
import notetopia.shared.generated.resources.note_color_trans
import notetopia.shared.generated.resources.save
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.composables.icons.materialicons.filled.Arrow_back
import com.composables.icons.materialicons.filled.Delete
import com.composables.icons.materialicons.filled.Favorite
import com.composables.icons.materialicons.filled.Favorite_border
import com.composables.icons.materialicons.filled.Save_alt

@Composable
fun AddEditNoteRoot(
    onNavigateBack: () -> Unit = {},
) {
    val viewModel: AddEditNoteViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is AddEditNoteEvent.NavigateBack -> onNavigateBack()
            is AddEditNoteEvent.ShowSnackbar -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message.resolveAsString())
                }
            }
        }
    }

    AddEditNoteScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEditNoteScreen(
    state: AddEditNoteState,
    onAction: (AddEditNoteAction) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    var showColorMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.titleTextFieldState.text.toString(),
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onAction(AddEditNoteAction.OnBackClick) }) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Arrow_back,
                            contentDescription = stringResource(Res.string.back),
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showColorMenu = true }) {
                            Icon(
                                painter = painterResource(Res.drawable.note_color_trans),
                                contentDescription = stringResource(Res.string.note_color),
                                tint = Color(state.tempNoteColor),
                            )
                        }
                        DropdownMenu(
                            modifier = Modifier.background(MaterialTheme.colorScheme.onSecondary),
                            expanded = showColorMenu,
                            onDismissRequest = {
                                showColorMenu = false
                                onAction(AddEditNoteAction.OnColorPickerCancel)
                            },
                        ) {
                            ColorPicker(
                                currentColor = Color(state.tempNoteColor),
                                onColorChange = { color ->
                                    onAction(AddEditNoteAction.OnColorPickerTempChange(color.toArgb()))
                                },
                                defaultColors = defaultNoteColors,
                                savedColors = state.savedColors,
                                onPickDefaultColor = { color ->
                                    onAction(AddEditNoteAction.OnPickSavedColor(color.toArgb()))
                                },
                                onPickSavedColor = { color ->
                                    onAction(AddEditNoteAction.OnPickSavedColor(color.toArgb()))
                                },
                                onSaveColor = { color ->
                                    onAction(AddEditNoteAction.OnAddSavedColor(color.toArgb()))
                                },
                                onDeleteSavedColor = { noteColor ->
                                    onAction(AddEditNoteAction.OnDeleteSavedColor(noteColor))
                                },
                                onDeleteAllSavedColors = {
                                    onAction(AddEditNoteAction.OnDeleteAllSavedColors)
                                },
                                onDone = {
                                    showColorMenu = false
                                    onAction(AddEditNoteAction.OnColorPickerDone)
                                },
                                onCancel = {
                                    showColorMenu = false
                                    // onDismissRequest will fire once the menu closes, dispatching
                                    // OnColorPickerCancel to revert tempNoteColor -> noteColor.
                                },
                            )
                        }
                    }

                    IconButton(onClick = { onAction(AddEditNoteAction.OnDeleteClick) }) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Delete,
                            contentDescription = stringResource(Res.string.delete_note),
                        )
                    }

                    IconButton(onClick = { onAction(AddEditNoteAction.OnFavoriteToggle) }) {
                        Icon(
                            imageVector = if (state.isFavorite) {
                                MaterialIcons.Filled.Favorite
                            } else {
                                MaterialIcons.Filled.Favorite_border
                            },
                            tint = Color.Unspecified,
                            contentDescription = stringResource(Res.string.mark_note_as_favorite),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = { onAction(AddEditNoteAction.OnSaveClick) },
            ) {
                Icon(
                    imageVector = MaterialIcons.Filled.Save_alt,
                    contentDescription = stringResource(Res.string.save),
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Spacer(Modifier.height(16.dp))

            TransparentHintTextField(
                state = state.titleTextFieldState,
                hint = stringResource(Res.string.enter_title),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.onPrimary,
                ),
            )

            Spacer(Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
            ) {
                TransparentHintTextField(
                    state = state.contentTextFieldState,
                    hint = stringResource(Res.string.enter_the_content_of_your_note),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.fillMaxHeight(),
                )
            }
        }
    }
}
