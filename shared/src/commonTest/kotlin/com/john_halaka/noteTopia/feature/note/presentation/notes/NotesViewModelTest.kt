package com.john_halaka.noteTopia.feature.note.presentation.notes

import app.cash.turbine.test
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.note.data.preferences.PreferencesRepository
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import com.john_halaka.noteTopia.feature.note.domain.util.NoteOrder
import com.john_halaka.noteTopia.feature.note.domain.util.OrderType
import com.john_halaka.noteTopia.feature.note.domain.util.ViewType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.added_to_favorites
import notetopia.shared.generated.resources.note_is_locked
import notetopia.shared.generated.resources.note_moved_to_trash
import notetopia.shared.generated.resources.note_pinned
import notetopia.shared.generated.resources.note_removed
import notetopia.shared.generated.resources.note_restored
import notetopia.shared.generated.resources.note_unpinned
import notetopia.shared.generated.resources.removed_from_favourites
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_loads_master_list_clears_loading_and_derives_views() = runTest {
        val repo = FakeNoteRepository(
            listOf(
                note(1, isPinned = true),
                note(2, isFavourite = true),
                note(3, isLocked = true),
                note(4, isDeleted = true),
                note(5, isFavourite = true, isDeleted = true), // deleted-fav: should be in trash only
            ),
        )
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        val loaded = vm.state.value
        assertFalse(loaded.isLoading)
        assertEquals(5, loaded.notes.size)

        vm.activeNotes.test {
            assertEquals(3, awaitItem().size)
        }
        vm.favouriteNotes.test {
            assertEquals(1, awaitItem().size)
        }
        vm.lockedNotes.test {
            assertEquals(1, awaitItem().size)
        }
        vm.deletedNotes.test {
            assertEquals(2, awaitItem().size)
        }
    }

    @Test
    fun pinned_notes_are_partitioned_to_front_in_active_view() = runTest {
        val repo = FakeNoteRepository(
            listOf(
                note(1, title = "zeta", isPinned = false),
                note(2, title = "alpha", isPinned = true),
                note(3, title = "beta", isPinned = false),
            ),
        )
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        vm.activeNotes.test {
            assertEquals("alpha", awaitItem()[0].title)
        }
    }

    @Test
    fun favorite_toggle_emits_correct_snackbar_and_persists() = runTest {
        val repo = FakeNoteRepository(listOf(note(1, isFavourite = false)))
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        vm.events.test {
            vm.onAction(NotesAction.OnFavoriteToggle(note(1, isFavourite = false)))
            val event = awaitItem()
            assertIs<NotesEvent.ShowSnackbar>(event)
            assertIs<UiText.StringResource>(event.message)
            assertEquals(Res.string.added_to_favorites, event.message.resource)
        }
        assertTrue(repo.lastUpdateIsFavoriteValue ?: false)
    }

    @Test
    fun favorite_toggle_off_emits_removed_snackbar() = runTest {
        val repo = FakeNoteRepository(listOf(note(1, isFavourite = true)))
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        vm.events.test {
            vm.onAction(NotesAction.OnFavoriteToggle(note(1, isFavourite = true)))
            val event = awaitItem()
            assertIs<NotesEvent.ShowSnackbar>(event)
            assertIs<UiText.StringResource>(event.message)
            assertEquals(Res.string.removed_from_favourites, event.message.resource)
        }
        assertFalse(repo.lastUpdateIsFavoriteValue ?: true)
    }

    @Test
    fun pin_toggle_emits_pinned_then_unpinned() = runTest {
        val repo = FakeNoteRepository(listOf(note(1, isPinned = false)))
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        vm.events.test {
            vm.onAction(NotesAction.OnPinToggle(note(1, isPinned = false)))
            val pinned = assertIs<NotesEvent.ShowSnackbar>(awaitItem())
            val pinnedMsg = assertIs<UiText.StringResource>(pinned.message)
            assertEquals(Res.string.note_pinned, pinnedMsg.resource)

            vm.onAction(NotesAction.OnPinToggle(note(1, isPinned = true)))
            val unpinned = assertIs<NotesEvent.ShowSnackbar>(awaitItem())
            val unpinnedMsg = assertIs<UiText.StringResource>(unpinned.message)
            assertEquals(Res.string.note_unpinned, unpinnedMsg.resource)
        }
    }

    @Test
    fun trash_toggle_emits_snackbar() = runTest {
        val repo = FakeNoteRepository(listOf(note(1, isDeleted = false)))
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        vm.events.test {
            vm.onAction(NotesAction.OnTrashToggle(note(1, isDeleted = false)))
            val event = awaitItem()
            assertIs<NotesEvent.ShowSnackbar>(event)
            assertIs<UiText.StringResource>(event.message)
            assertEquals(Res.string.note_moved_to_trash, event.message.resource)
        }
    }

    @Test
    fun delete_permanently_then_undo_restores() = runTest {
        val repo = FakeNoteRepository(listOf(note(7, title = "trash-me", isDeleted = true)))
        val vm = NotesViewModel(repo, FakePreferencesRepository())

        vm.events.test {
            vm.onAction(NotesAction.OnDeletePermanently(note(7, title = "trash-me", isDeleted = true)))
            val removed = assertIs<NotesEvent.ShowSnackbar>(awaitItem())
            val removedMsg = assertIs<UiText.StringResource>(removed.message)
            assertEquals(Res.string.note_removed, removedMsg.resource)

            vm.onAction(NotesAction.OnUndoDeletePermanently)
            val restored = assertIs<NotesEvent.ShowSnackbar>(awaitItem())
            val restoredMsg = assertIs<UiText.StringResource>(restored.message)
            assertEquals(Res.string.note_restored, restoredMsg.resource)
        }
        assertEquals(7, repo.lastInsertedNote?.id)
    }

    @Test
    fun click_on_locked_note_requests_biometric_unlock() = runTest {
        val vm = NotesViewModel(
            FakeNoteRepository(listOf(note(9, isLocked = true))),
            FakePreferencesRepository(),
        )

        vm.events.test {
            vm.onAction(NotesAction.OnNoteClick(note(9, isLocked = true)))
            val event = awaitItem()
            assertIs<NotesEvent.RequestBiometric>(event)
            assertEquals(9, event.note.id)
            assertEquals(BiometricIntent.ViewLockedNote, event.intent)
        }
    }

    @Test
    fun click_on_unlocked_note_navigates_to_detail() = runTest {
        val vm = NotesViewModel(
            FakeNoteRepository(listOf(note(10, color = 0xFF00FF))),
            FakePreferencesRepository(),
        )

        vm.events.test {
            vm.onAction(NotesAction.OnNoteClick(note(10, color = 0xFF00FF)))
            val event = awaitItem()
            assertIs<NotesEvent.NavigateToNoteDetail>(event)
            assertEquals(10, event.noteId)
            assertEquals(0xFF00FF, event.noteColor)
        }
    }

    @Test
    fun biometric_success_then_navigates() = runTest {
        val vm = NotesViewModel(
            FakeNoteRepository(listOf(note(11, isLocked = true, color = 123))),
            FakePreferencesRepository(),
        )

        vm.events.test {
            vm.onAction(NotesAction.OnBiometricSuccess(note(11, isLocked = true, color = 123), BiometricIntent.ViewLockedNote))
            val event = awaitItem()
            assertIs<NotesEvent.NavigateToNoteDetail>(event)
            assertEquals(11, event.noteId)
            assertEquals(123, event.noteColor)
        }
    }

    @Test
    fun order_change_persists_to_preferences() = runTest {
        val prefs = FakePreferencesRepository()
        val vm = NotesViewModel(FakeNoteRepository(), prefs)

        vm.onAction(NotesAction.OnOrderChange(NoteOrder.Title(NoteOrder.DEFAULT.orderType)))

        assertEquals(NoteOrder.Title::class, prefs.lastSetOrder?.let { it::class })
    }

    @Test
    fun toggle_order_section_flips_visibility() = runTest {
        val vm = NotesViewModel(FakeNoteRepository(), FakePreferencesRepository())
        assertFalse(vm.state.value.isOrderSectionVisible)
        vm.onAction(NotesAction.OnToggleOrderSection)
        assertTrue(vm.state.value.isOrderSectionVisible)
        vm.onAction(NotesAction.OnToggleOrderSection)
        assertFalse(vm.state.value.isOrderSectionVisible)
    }

    @Test
    fun order_change_re_sorts_active_view_and_re_emits() = runTest {
        val repo = FakeNoteRepository(
            listOf(
                note(1, title = "zeta", timestamp = 3L),
                note(2, title = "alpha", timestamp = 1L),
                note(3, title = "mi", timestamp = 2L),
            ),
        )
        // Prefs default = Date/Descending → newest first → zeta, mi, alpha
        val prefs = FakePreferencesRepository()
        val vm = NotesViewModel(repo, prefs)

        vm.activeNotes.test {
            assertEquals(listOf("zeta", "mi", "alpha"), awaitItem().map { it.title })
            vm.onAction(NotesAction.OnOrderChange(NoteOrder.Title(OrderType.Ascending)))
            assertEquals(listOf("alpha", "mi", "zeta"), awaitItem().map { it.title })
        }
    }

    private fun note(
        id: Int,
        title: String = "title",
        color: Int = 0,
        timestamp: Long = 0L,
        isPinned: Boolean = false,
        isFavourite: Boolean = false,
        isLocked: Boolean = false,
        isDeleted: Boolean = false,
    ) = Note(
        id = id,
        title = title,
        content = "content",
        timestamp = timestamp,
        color = color,
        isPinned = isPinned,
        isFavourite = isFavourite,
        isLocked = isLocked,
        isDeleted = isDeleted,
    )
}

private class FakeNoteRepository(
    notes: List<Note> = emptyList(),
) : NoteRepository {
    private val notesFlow = MutableStateFlow(notes)

    var lastUpdateIsFavoriteValue: Boolean? = null
        private set
    var lastInsertedNote: Note? = null
        private set

    override fun getAllNotes(): Flow<List<Note>> = notesFlow.asStateFlow()
    override suspend fun getNoteById(id: Int): Note? = notesFlow.value.firstOrNull { it.id == id }
    override suspend fun insertNote(note: Note) {
        lastInsertedNote = note
        notesFlow.value = notesFlow.value + note
    }
    override suspend fun deleteNote(note: Note) {
        notesFlow.value = notesFlow.value.filterNot { it.id == note.id }
    }
    override suspend fun updateNote(noteId: Int, isFavourite: Boolean) {
        lastUpdateIsFavoriteValue = isFavourite
    }
    override suspend fun moveNoteToTrash(noteId: Int, isDeleted: Boolean) {}
    override suspend fun pinNote(noteId: Int, isPinned: Boolean) {}
    override suspend fun lockNote(noteId: Int, isLocked: Boolean) {}
}

private class FakePreferencesRepository(
    initialOrder: NoteOrder = NoteOrder.DEFAULT,
) : PreferencesRepository {
    private val orderFlow = MutableStateFlow(initialOrder)
    var lastSetOrder: NoteOrder? = null
        private set

    override val noteOrder: Flow<NoteOrder> = orderFlow.asStateFlow()
    override val viewType: Flow<ViewType>
        get() = flowOf(ViewType.GRID)

    override suspend fun setNoteOrder(order: NoteOrder) {
        lastSetOrder = order
        orderFlow.value = order
    }
    override suspend fun setViewType(type: ViewType) {}
}
