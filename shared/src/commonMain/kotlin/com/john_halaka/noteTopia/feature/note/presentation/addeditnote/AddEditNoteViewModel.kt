package com.john_halaka.noteTopia.feature.note.presentation.addeditnote

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.john_halaka.noteTopia.core.designsystem.defaultNoteColors
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.core.util.AppLogger
import com.john_halaka.noteTopia.core.util.nowLong
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import com.john_halaka.noteTopia.feature.note.domain.validation.NoteValidator
import com.john_halaka.noteTopia.feature.note.presentation.toUiText
import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor
import com.john_halaka.noteTopia.feature.notecolor.domain.repository.NoteColorRepository
import com.john_halaka.noteTopia.navigation.AddEditNoteRoute
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.couldn_t_save_note
import notetopia.shared.generated.resources.note_moved_to_trash
import notetopia.shared.generated.resources.note_saved
import kotlin.time.Clock

class AddEditNoteViewModel(
    private val noteRepository: NoteRepository,
    private val noteColorRepository: NoteColorRepository,
    private val noteValidator: NoteValidator,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditNoteState())
    val state: StateFlow<AddEditNoteState> = _state.asStateFlow()

    private val _events = Channel<AddEditNoteEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        bootstrapFromNavArgs()
        observeSavedColors()
    }

    private fun bootstrapFromNavArgs() {
        // Read args by key instead of toRoute(): on Android, toRoute() decodes through android.os.Bundle,
        // which is only a stub in JVM host tests. The keys come from AddEditNoteRoute's property names,
        // so renaming a property updates them too.
        val noteIdArg = savedStateHandle.get<Int>(AddEditNoteRoute::noteId.name)?.takeIf { it != -1 }
        val noteColorArg = savedStateHandle.get<Int>(AddEditNoteRoute::noteColor.name)?.takeIf { it != -1 }

        val initialColor = noteColorArg ?: defaultNoteColors.random().toArgb()
        _state.update {
            it.copy(
                noteId = noteIdArg,
                noteColor = initialColor,
                tempNoteColor = initialColor,
                isLoading = noteIdArg != null,
            )
        }

        if (noteIdArg != null) {
            loadExistingNote(noteIdArg)
        }
    }

    private fun loadExistingNote(noteId: Int) {
        viewModelScope.launch {
            val note = noteRepository.getNoteById(noteId)
            if (note == null) {
                Logger.w { "AddEditNote: note $noteId not found" }
                _state.update { it.copy(isLoading = false) }
                emitEvent(AddEditNoteEvent.NavigateBack)
                return@launch
            }
            _state.update {
                it.copy(
                    noteId = note.id,
                    titleTextFieldState = TextFieldState(note.title),
                    contentTextFieldState = TextFieldState(note.content),
                    noteColor = note.color,
                    tempNoteColor = note.color,
                    isFavorite = note.isFavourite,
                    isPinned = note.isPinned,
                    isLocked = note.isLocked,
                    isLoading = false,
                )
            }
        }
    }

    private fun observeSavedColors() {
        viewModelScope.launch {
            // Synchronous one-shot fetch matches legacy behavior; color list is short and
            // rarely changes during the editing session. Re-fetch after each mutation below.
            _state.update { it.copy(savedColors = noteColorRepository.getAll()) }
        }
    }

    fun onAction(action: AddEditNoteAction) {
        when (action) {
            is AddEditNoteAction.OnColorPickerTempChange ->
                _state.update { it.copy(tempNoteColor = action.color) }

            AddEditNoteAction.OnColorPickerDone ->
                _state.update { it.copy(noteColor = it.tempNoteColor) }

            AddEditNoteAction.OnColorPickerCancel ->
                _state.update { it.copy(tempNoteColor = it.noteColor) }

            AddEditNoteAction.OnFavoriteToggle ->
                _state.update { it.copy(isFavorite = !it.isFavorite) }

            AddEditNoteAction.OnPinToggle ->
                _state.update { it.copy(isPinned = !it.isPinned) }

            AddEditNoteAction.OnLockToggle ->
                _state.update { it.copy(isLocked = !it.isLocked) }

            is AddEditNoteAction.OnPickSavedColor ->
                _state.update {
                    it.copy(noteColor = action.argb, tempNoteColor = action.argb)
                }

            is AddEditNoteAction.OnAddSavedColor -> addSavedColor(action.argb)
            is AddEditNoteAction.OnDeleteSavedColor -> deleteSavedColor(action.color)
            AddEditNoteAction.OnDeleteAllSavedColors -> deleteAllSavedColors()

            AddEditNoteAction.OnSaveClick -> saveNote()
            AddEditNoteAction.OnBackClick -> handleBackClick()
            AddEditNoteAction.OnDeleteClick -> deleteCurrentNote()
        }
    }

    private fun addSavedColor(argb: Int) {
        viewModelScope.launch {
            val existing = noteColorRepository.colorExists(argb)
            if (existing == 0) {
                noteColorRepository.insert(NoteColor(argb = argb))
                refreshSavedColors()
            }
        }
    }

    private fun deleteSavedColor(color: NoteColor) {
        viewModelScope.launch {
            noteColorRepository.delete(color)
            refreshSavedColors()
        }
    }

    private fun deleteAllSavedColors() {
        viewModelScope.launch {
            noteColorRepository.deleteAll()
            refreshSavedColors()
        }
    }

    private suspend fun refreshSavedColors() {
        _state.update { it.copy(savedColors = noteColorRepository.getAll()) }
    }

    private fun saveNote() {
        val current = _state.value
        val candidate = Note(
            id = current.noteId,
            title = current.titleTextFieldState.text.toString(),
            content = current.contentTextFieldState.text.toString(),
            timestamp = nowLong(),
            color = current.noteColor,
            isFavourite = current.isFavorite,
            isPinned = current.isPinned,
            isLocked = current.isLocked,
        )

        val validationError = noteValidator.validate(candidate)
        if (validationError != null) {
            emitEvent(AddEditNoteEvent.ShowSnackbar(validationError.toUiText()))
            return
        }

        viewModelScope.launch {
            noteRepository.insertNote(candidate)
            emitEvent(
                AddEditNoteEvent.ShowSnackbar(UiText.StringResource(Res.string.note_saved)),
            )
            emitEvent(AddEditNoteEvent.NavigateBack)
        }
    }

    private fun handleBackClick() {
        val current = _state.value
        val titleBlank = current.titleTextFieldState.text.isBlank()
        val contentBlank = current.contentTextFieldState.text.isBlank()

        when {
            !titleBlank && !contentBlank -> saveNote()
            titleBlank && contentBlank -> emitEvent(AddEditNoteEvent.NavigateBack)
            else -> emitEvent(
                AddEditNoteEvent.ShowSnackbar(
                    UiText.StringResource(Res.string.couldn_t_save_note),
                ),
            )
        }
    }

    private fun deleteCurrentNote() {
        val current = _state.value
        // Match legacy: an unsaved or empty note just navigates back without touching the DB.
        if (current.noteId == null ||
            current.titleTextFieldState.text.isBlank() ||
            current.contentTextFieldState.text.isBlank()
        ) {
            emitEvent(AddEditNoteEvent.NavigateBack)
            return
        }
        viewModelScope.launch {
            noteRepository.moveNoteToTrash(current.noteId, isDeleted = true)
            emitEvent(
                AddEditNoteEvent.ShowSnackbar(
                    UiText.StringResource(Res.string.note_moved_to_trash),
                ),
            )
            emitEvent(AddEditNoteEvent.NavigateBack)
        }
    }

    private fun emitEvent(event: AddEditNoteEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        AppLogger.d(message = "AddEditNoteViewModel cleared")
    }
}
