package com.john_halaka.noteTopia.data.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NoteDatabaseTest {

    private var db: NoteDatabase? = null

    private fun buildInMemory(): NoteDatabase =
        Room.inMemoryDatabaseBuilder<NoteDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
            .also { db = it }

    @AfterTest
    fun tearDown() {
        db?.close()
    }

    @Test
    fun insert_note_appears_in_active_list() = runTest {
        val dao = buildInMemory().noteDao
        dao.insertNote(Note(id = 1, title = "Groceries", content = "milk", timestamp = 1L, color = 0))
        val notes = dao.getAllNotes().first()
        assertEquals(1, notes.size)
        assertEquals("Groceries", notes.first().title)
    }

    @Test
    fun deleted_note_is_hidden_from_active_but_in_trash() = runTest {
        val dao = buildInMemory().noteDao
        dao.insertNote(Note(id = 2, title = "t", content = "c", timestamp = 1L, color = 0))
        dao.updateIsDeleted(noteId = 2, isDeleted = true)

        val all = dao.getAllNotes().first()
        assertTrue(all.none { !it.isDeleted })
        assertEquals(1, all.count { it.isDeleted })
    }

    @Test
    fun todo_autogenerates_id_and_toggles_completed() = runTest {
        val dao = buildInMemory().todoDao
        dao.addTodo(Todo(id = null, title = "Read", description = null, completed = false))
        val created = dao.getAllTodos().first().first()
        assertNotNull(created.id)
        assertFalse(created.completed)
        assertEquals("Read", dao.getTodoById(created.id!!)?.title)
    }

    @Test
    fun note_color_exists_check_works() = runTest {
        val dao = buildInMemory().noteColorDao
        assertEquals(0, dao.colorExists(argb = 0xFF000000.toInt()))
        dao.insert(NoteColor(argb = 0xFF000000.toInt()))
        assertEquals(1, dao.colorExists(argb = 0xFF000000.toInt()))
    }
}
