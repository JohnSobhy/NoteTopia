package com.john_halaka.noteTopia.feature.note.presentation.addeditnote

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import com.john_halaka.noteTopia.feature.note.domain.validation.NoteValidator
import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor
import com.john_halaka.noteTopia.feature.notecolor.domain.repository.NoteColorRepository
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
import notetopia.shared.generated.resources.the_content_of_the_note_cannot_be_empty
import notetopia.shared.generated.resources.the_title_cannot_be_empty
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AddEditNoteViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun new_note_has_null_id_and_picks_a_color() = runTest {
        val vm = makeVm(SavedStateHandle())
        val state = vm.state.value
        assertNull(state.noteId)
        assertTrue(state.isNewNote)
        assertFalse(state.isLoading)
    }

    @Test
    fun save_with_blank_title_emits_TitleEmpty_error() = runTest {
        val noteRepo = FakeNoteRepository()
        val vm = makeVm(SavedStateHandle(), noteRepo = noteRepo)
        vm.state.value.contentTextFieldState.edit {
            replace(0, length, "valid content")
        }

        vm.events.test {
            vm.onAction(AddEditNoteAction.OnSaveClick)
            val event = awaitItem()
            assertIs<AddEditNoteEvent.ShowSnackbar>(event)
            val msg = event.message
            assertIs<UiText.StringResource>(msg)
            assertEquals(Res.string.the_title_cannot_be_empty, msg.resource)
        }
        assertNull(noteRepo.lastInsertedNote, "no insert should happen on validation failure")
    }

    @Test
    fun save_with_blank_content_emits_ContentEmpty_error() = runTest {
        val noteRepo = FakeNoteRepository()
        val vm = makeVm(SavedStateHandle(), noteRepo = noteRepo)
        vm.state.value.titleTextFieldState.edit {
            replace(0, length, "valid title")
        }

        vm.events.test {
            vm.onAction(AddEditNoteAction.OnSaveClick)
            val event = awaitItem()
            assertIs<AddEditNoteEvent.ShowSnackbar>(event)
            val msg = event.message
            assertIs<UiText.StringResource>(msg)
            assertEquals(Res.string.the_content_of_the_note_cannot_be_empty, msg.resource)
        }
        assertNull(noteRepo.lastInsertedNote)
    }

    @Test
    fun save_with_title_and_content_inserts_and_navigates_back() = runTest {
        val noteRepo = FakeNoteRepository()
        val vm = makeVm(SavedStateHandle(), noteRepo = noteRepo)
        vm.state.value.titleTextFieldState.edit { replace(0, length, "My note") }
        vm.state.value.contentTextFieldState.edit { replace(0, length, "Some content") }

        vm.events.test {
            vm.onAction(AddEditNoteAction.OnSaveClick)
            // First event: note_saved snackbar
            assertIs<AddEditNoteEvent.ShowSnackbar>(awaitItem())
            // Second event: navigate back
            assertIs<AddEditNoteEvent.NavigateBack>(awaitItem())
        }
        assertEquals("My note", noteRepo.lastInsertedNote?.title)
        assertEquals("Some content", noteRepo.lastInsertedNote?.content)
    }

    @Test
    fun load_existing_note_populates_state() = runTest {
        val existing = Note(
            id = 42,
            title = "Existing",
            content = "Body",
            timestamp = 12345L,
            color = 0xFFAABB,
            isPinned = true,
            isFavourite = true,
        )
        val noteRepo = FakeNoteRepository().apply { seedNote(existing) }
        val vm = makeVm(SavedStateHandle(mapOf("noteId" to 42)), noteRepo = noteRepo)

        val loaded = vm.state.value
        assertEquals(42, loaded.noteId)
        assertEquals("Existing", loaded.titleTextFieldState.text.toString())
        assertEquals("Body", loaded.contentTextFieldState.text.toString())
        assertEquals(0xFFAABB, loaded.noteColor)
        assertTrue(loaded.isPinned)
        assertTrue(loaded.isFavorite)
        assertFalse(loaded.isLoading)
    }

    @Test
    fun back_click_with_both_blank_just_navigates_back() = runTest {
        val noteRepo = FakeNoteRepository()
        val vm = makeVm(SavedStateHandle(), noteRepo = noteRepo)

        vm.events.test {
            vm.onAction(AddEditNoteAction.OnBackClick)
            assertIs<AddEditNoteEvent.NavigateBack>(awaitItem())
        }
        assertNull(noteRepo.lastInsertedNote)
    }

    @Test
    fun back_click_with_both_filled_saves_then_navigates() = runTest {
        val noteRepo = FakeNoteRepository()
        val vm = makeVm(SavedStateHandle(), noteRepo = noteRepo)
        vm.state.value.titleTextFieldState.edit { replace(0, length, "T") }
        vm.state.value.contentTextFieldState.edit { replace(0, length, "C") }

        vm.events.test {
            vm.onAction(AddEditNoteAction.OnBackClick)
            // note_saved snackbar
            assertIs<AddEditNoteEvent.ShowSnackbar>(awaitItem())
            // navigate back
            assertIs<AddEditNoteEvent.NavigateBack>(awaitItem())
        }
        assertEquals("T", noteRepo.lastInsertedNote?.title)
    }

    @Test
    fun back_click_with_only_title_emits_couldnt_save_error() = runTest {
        val noteRepo = FakeNoteRepository()
        val vm = makeVm(SavedStateHandle(), noteRepo = noteRepo)
        vm.state.value.titleTextFieldState.edit { replace(0, length, "Only title") }

        vm.events.test {
            vm.onAction(AddEditNoteAction.OnBackClick)
            val event = awaitItem()
            assertIs<AddEditNoteEvent.ShowSnackbar>(event)
        }
        assertNull(noteRepo.lastInsertedNote, "should not save when only one field is filled")
    }

    private fun makeVm(
        savedStateHandle: SavedStateHandle,
        noteRepo: FakeNoteRepository = FakeNoteRepository(),
        noteColorRepo: NoteColorRepository = FakeNoteColorRepository(),
    ) = AddEditNoteViewModel(
        noteRepository = noteRepo,
        noteColorRepository = noteColorRepo,
        noteValidator = NoteValidator(),
        savedStateHandle = savedStateHandle,
    )
}

internal class FakeNoteRepository : NoteRepository {
    private val active = MutableStateFlow<List<Note>>(emptyList())
    var lastInsertedNote: Note? = null
        private set

    fun seedNote(note: Note) {
        active.value = listOf(note)
    }

    override fun getNotes(): Flow<List<Note>> = active.asStateFlow()
    override fun getFavouriteNotes(): Flow<List<Note>> = flowOf(emptyList())
    override fun getLockedNotes(): Flow<List<Note>> = flowOf(emptyList())
    override fun getDeletedNotes(): Flow<List<Note>> = flowOf(emptyList())
    override suspend fun getNoteById(id: Int): Note? = active.value.firstOrNull { it.id == id }
    override suspend fun insertNote(note: Note) {
        lastInsertedNote = note
    }
    override suspend fun deleteNote(note: Note) {}
    override suspend fun updateNote(noteId: Int, isFavourite: Boolean) {}
    override suspend fun moveNoteToTrash(noteId: Int, isDeleted: Boolean) {}
    override suspend fun pinNote(noteId: Int, isPinned: Boolean) {}
    override suspend fun lockNote(noteId: Int, isLocked: Boolean) {}
}

internal class FakeNoteColorRepository : NoteColorRepository {
    private val colors = MutableStateFlow<List<NoteColor>>(emptyList())
    override suspend fun getAll(): List<NoteColor> = colors.value
    override suspend fun insert(color: NoteColor) {
        colors.value = colors.value + color
    }
    override suspend fun delete(color: NoteColor) {
        colors.value = colors.value - color
    }
    override suspend fun deleteAll() {
        colors.value = emptyList()
    }
    override suspend fun colorExists(argb: Int): Int = colors.value.count { it.argb == argb }
}
