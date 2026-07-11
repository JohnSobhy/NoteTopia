package com.john_halaka.noteTopia.feature.note.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.core.util.AppLogger
import com.john_halaka.noteTopia.feature.note.data.preferences.PreferencesRepository
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType
import com.john_halaka.noteTopia.feature.note.domain.util.applyNoteOrder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.added_to_favorites
import notetopia.shared.generated.resources.note_is_locked
import notetopia.shared.generated.resources.note_is_unlocked
import notetopia.shared.generated.resources.note_moved_to_trash
import notetopia.shared.generated.resources.note_pinned
import notetopia.shared.generated.resources.note_removed
import notetopia.shared.generated.resources.note_restored
import notetopia.shared.generated.resources.note_unpinned
import notetopia.shared.generated.resources.removed_from_favourites

class NotesViewModel(
    private val noteRepository: NoteRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val recentlyDeletedNote = MutableStateFlow<Note?>(null)

    private val _state = MutableStateFlow(NotesState())
    val state: StateFlow<NotesState> = _state.asStateFlow()

    private val _events = Channel<NotesEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Derived views — cold flows, only computed when collected. Each filters the master list
    // in state and applies the current sort order. distinctUntilChanged so a noteOrder change
    // doesn't re-emit the deleted list (which isn't affected by order).
    val activeNotes: Flow<List<Note>> = _state
        .map { it.notes.filterNot { n -> n.isDeleted }.applyNoteOrder(it.noteOrder) }
        .distinctUntilChanged()

    val favouriteNotes: Flow<List<Note>> = _state
        .map { it.notes.filter { n -> n.isFavourite && !n.isDeleted }.applyNoteOrder(it.noteOrder) }
        .distinctUntilChanged()

    val lockedNotes: Flow<List<Note>> = _state
        .map { it.notes.filter { n -> n.isLocked && !n.isDeleted }.applyNoteOrder(it.noteOrder) }
        .distinctUntilChanged()

    val deletedNotes: Flow<List<Note>> = _state
        .map { it.notes.filter { n -> n.isDeleted } }
        .distinctUntilChanged()

    init {
        observeNotes()
        observeOrder()
        observeViewType()
    }

    private fun observeNotes() {
        viewModelScope.launch {
            noteRepository.getAllNotes().collect { notes ->
                _state.update { it.copy(notes = notes, isLoading = false) }
            }
        }
    }

    private fun observeOrder() {
        viewModelScope.launch {
            preferencesRepository.noteOrder.collect { order ->
                _state.update { it.copy(noteOrder = order) }
            }
        }
    }

    private fun observeViewType() {
        viewModelScope.launch {
            preferencesRepository.viewType.collect { viewType ->
                _state.update { it.copy(viewType = viewType) }
            }
        }
    }

    fun onAction(action: NotesAction) {
        when (action) {
            is NotesAction.OnOrderChange -> changeOrder(action.noteOrder)
            NotesAction.OnToggleOrderSection -> toggleOrderSection()
            is NotesAction.OnViewTypeChange -> changeViewType(action.viewType)

            is NotesAction.OnFavoriteToggle -> toggleFavorite(action.note)
            is NotesAction.OnPinToggle -> togglePinned(action.note)
            is NotesAction.OnLockToggle -> requestLockToggle(action.note)
            is NotesAction.OnTrashToggle -> toggleTrashed(action.note)

            is NotesAction.OnDeletePermanently -> deletePermanently(action.note)
            NotesAction.OnUndoDeletePermanently -> undoDeletePermanently()

            is NotesAction.OnNoteClick -> handleNoteClick(action.note)
            is NotesAction.OnBiometricSuccess -> handleBiometricSuccess(action.note, action.intent)
        }
    }

    private fun changeOrder(order: NoteOrder) {
        viewModelScope.launch {
            preferencesRepository.setNoteOrder(order)
        }
    }

    private fun changeViewType(viewType: ViewType) {
        viewModelScope.launch {
            preferencesRepository.setViewType(viewType)
        }
    }

    private fun toggleOrderSection() {
        _state.update { it.copy(isOrderSectionVisible = !it.isOrderSectionVisible) }
    }

    private fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            val newFavorite = !note.isFavourite
            noteRepository.updateNote(note.id!!, newFavorite)
            emitEvent(
                NotesEvent.ShowSnackbar(
                    if (newFavorite) UiText.StringResource(Res.string.added_to_favorites)
                    else UiText.StringResource(Res.string.removed_from_favourites),
                ),
            )
        }
    }

    private fun togglePinned(note: Note) {
        viewModelScope.launch {
            val newPinned = !note.isPinned
            noteRepository.pinNote(note.id!!, newPinned)
            emitEvent(
                NotesEvent.ShowSnackbar(
                    if (newPinned) UiText.StringResource(Res.string.note_pinned)
                    else UiText.StringResource(Res.string.note_unpinned),
                ),
            )
        }
    }

    /**
     * Lock/unlock via the long-press dropdown. Both directions require biometric authorization —
     * locking so we never let the user lock a note without enrollment (which would make it
     * unrecoverable), unlocking so the lock is enforced by identity, not just by tap-intent.
     * The actual DB write happens in [handleBiometricSuccess] after the prompt succeeds.
     */
    private fun requestLockToggle(note: Note) {
        val intent = if (note.isLocked) BiometricIntent.UnlockNote else BiometricIntent.LockNote
        emitEvent(NotesEvent.RequestBiometric(note, intent))
    }

    private fun lockNote(note: Note) {
        viewModelScope.launch {
            noteRepository.lockNote(note.id!!, isLocked = true)
            emitEvent(NotesEvent.ShowSnackbar(UiText.StringResource(Res.string.note_is_locked)))
        }
    }

    private fun unlockNote(note: Note) {
        viewModelScope.launch {
            noteRepository.lockNote(note.id!!, isLocked = false)
            emitEvent(NotesEvent.ShowSnackbar(UiText.StringResource(Res.string.note_is_unlocked)))
        }
    }

    private fun toggleTrashed(note: Note) {
        viewModelScope.launch {
            val newTrashed = !note.isDeleted
            noteRepository.moveNoteToTrash(note.id!!, newTrashed)
            emitEvent(
                NotesEvent.ShowSnackbar(
                    if (newTrashed) UiText.StringResource(Res.string.note_moved_to_trash)
                    else UiText.StringResource(Res.string.note_restored),
                ),
            )
        }
    }

    private fun deletePermanently(note: Note) {
        viewModelScope.launch {
            recentlyDeletedNote.value = note
            noteRepository.deleteNote(note)
            emitEvent(
                NotesEvent.ShowSnackbar(UiText.StringResource(Res.string.note_removed)),
            )
        }
    }

    private fun undoDeletePermanently() {
        val toRestore = recentlyDeletedNote.value ?: return
        viewModelScope.launch {
            noteRepository.insertNote(toRestore)
            recentlyDeletedNote.value = null
            emitEvent(
                NotesEvent.ShowSnackbar(UiText.StringResource(Res.string.note_restored)),
            )
        }
    }

    private fun handleNoteClick(note: Note) {
        if (note.isLocked) {
            emitEvent(NotesEvent.RequestBiometric(note, BiometricIntent.ViewLockedNote))
        } else {
            emitEvent(NotesEvent.NavigateToNoteDetail(note.id ?: -1, note.color))
        }
    }

    private fun handleBiometricSuccess(note: Note, intent: BiometricIntent) {
        when (intent) {
            BiometricIntent.ViewLockedNote ->
                emitEvent(NotesEvent.NavigateToNoteDetail(note.id ?: -1, note.color))
            BiometricIntent.LockNote -> lockNote(note)
            BiometricIntent.UnlockNote -> unlockNote(note)
        }
    }

    private fun emitEvent(event: NotesEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        AppLogger.d(message = "NotesViewModel cleared")
    }
}
