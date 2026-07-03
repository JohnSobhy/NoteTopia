package com.john_halaka.noteTopia.feature.note.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.note.data.preferences.PreferencesRepository
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.applyNoteOrder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.added_to_favorites
import notetopia.shared.generated.resources.note_is_locked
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

    init {
        observeNotes()
    }

    private fun observeNotes() {
        combine(
            noteRepository.getNotes(),
            noteRepository.getFavouriteNotes(),
            noteRepository.getLockedNotes(),
            noteRepository.getDeletedNotes(),
            preferencesRepository.noteOrder,
        ) { active, favs, locked, deleted, order ->
            NotesDataSnapshot(active, favs, locked, deleted, order)
        }.let { combined ->
            viewModelScope.launch {
                combined.collect { snapshot ->
                    _state.update {
                        it.copy(
                            notes = snapshot.active.applyNoteOrder(snapshot.order),
                            favouriteNotes = snapshot.favs.applyNoteOrder(snapshot.order),
                            lockedNotes = snapshot.locked.applyNoteOrder(snapshot.order),
                            deletedNotes = snapshot.deleted.applyNoteOrder(snapshot.order),
                            noteOrder = snapshot.order,
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: NotesAction) {
        when (action) {
            is NotesAction.OnOrderChange -> changeOrder(action.noteOrder)
            NotesAction.OnToggleOrderSection -> toggleOrderSection()

            is NotesAction.OnFavoriteToggle -> toggleFavorite(action.note)
            is NotesAction.OnPinToggle -> togglePinned(action.note)
            is NotesAction.OnLockToggle -> toggleLocked(action.note)
            is NotesAction.OnTrashToggle -> toggleTrashed(action.note)

            is NotesAction.OnDeletePermanently -> deletePermanently(action.note)
            NotesAction.OnUndoDeletePermanently -> undoDeletePermanently()

            is NotesAction.OnNoteClick -> handleNoteClick(action.note)
            is NotesAction.OnBiometricUnlockSucceeded -> {
                val note = action.note
                emitEvent(NotesEvent.NavigateToNoteDetail(note.id ?: -1, note.color))
            }
        }
    }

    private fun changeOrder(order: NoteOrder) {
        viewModelScope.launch {
            preferencesRepository.setNoteOrder(order)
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

    private fun toggleLocked(note: Note) {
        viewModelScope.launch {
            noteRepository.lockNote(note.id!!, !note.isLocked)
            emitEvent(
                NotesEvent.ShowSnackbar(UiText.StringResource(Res.string.note_is_locked)),
            )
        }
    }

    private fun toggleTrashed(note: Note) {
        viewModelScope.launch {
            noteRepository.moveNoteToTrash(note.id!!, !note.isDeleted)
            emitEvent(
                NotesEvent.ShowSnackbar(UiText.StringResource(Res.string.note_moved_to_trash)),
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
            emitEvent(NotesEvent.RequestBiometricUnlock(note))
        } else {
            emitEvent(NotesEvent.NavigateToNoteDetail(note.id ?: -1, note.color))
        }
    }

    private fun emitEvent(event: NotesEvent) {
        viewModelScope.launch {
            _events.send(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Logger.d { "NotesViewModel cleared" }
    }
}

private data class NotesDataSnapshot(
    val active: List<Note>,
    val favs: List<Note>,
    val locked: List<Note>,
    val deleted: List<Note>,
    val order: NoteOrder,
)
