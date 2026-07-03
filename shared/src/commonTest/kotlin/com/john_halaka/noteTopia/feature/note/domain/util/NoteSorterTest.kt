package com.john_halaka.noteTopia.feature.note.domain.util

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NoteSorterTest {

    private fun note(
        id: Int,
        title: String,
        timestamp: Long,
        color: Int,
        isPinned: Boolean = false,
    ) = Note(
        id = id,
        title = title,
        content = "",
        timestamp = timestamp,
        color = color,
        isPinned = isPinned,
    )

    private val pinnedA = note(id = 1, title = "alpha", timestamp = 100L, color = 1, isPinned = true)
    private val pinnedB = note(id = 2, title = "beta",  timestamp = 50L,  color = 5, isPinned = true)
    private val unpinnedC = note(id = 3, title = "gamma", timestamp = 200L, color = 3, isPinned = false)
    private val unpinnedD = note(id = 4, title = "delta", timestamp = 75L,  color = 2, isPinned = false)
    private val all = listOf(unpinnedC, pinnedB, unpinnedD, pinnedA)

    @Test
    fun pinned_notes_always_come_before_unpinned_regardless_of_order() {
        NoteOrder.Title(OrderType.Ascending).let { order ->
            val sorted = all.applyNoteOrder(order)
            assertEquals(true, sorted[0].isPinned)
            assertEquals(true, sorted[1].isPinned)
            assertEquals(false, sorted[2].isPinned)
            assertEquals(false, sorted[3].isPinned)
        }
    }

    @Test
    fun title_ascending_sorts_alphabetically_within_each_partition() {
        val sorted = all.applyNoteOrder(NoteOrder.Title(OrderType.Ascending))
        assertEquals("alpha", sorted[0].title) // pinned alpha
        assertEquals("beta", sorted[1].title)  // pinned beta
        assertEquals("delta", sorted[2].title) // unpinned delta
        assertEquals("gamma", sorted[3].title) // unpinned gamma
    }

    @Test
    fun title_descending_reverses_within_each_partition() {
        val sorted = all.applyNoteOrder(NoteOrder.Title(OrderType.Descending))
        assertEquals("beta", sorted[0].title)
        assertEquals("alpha", sorted[1].title)
        assertEquals("gamma", sorted[2].title)
        assertEquals("delta", sorted[3].title)
    }

    @Test
    fun date_ascending_sorts_oldest_first_within_each_partition() {
        val sorted = all.applyNoteOrder(NoteOrder.Date(OrderType.Ascending))
        // pinned partition: pinnedB(50) before pinnedA(100)
        assertEquals(2, sorted[0].id)
        assertEquals(1, sorted[1].id)
        // unpinned partition: unpinnedD(75) before unpinnedC(200)
        assertEquals(4, sorted[2].id)
        assertEquals(3, sorted[3].id)
    }

    @Test
    fun date_descending_sorts_newest_first_within_each_partition() {
        val sorted = all.applyNoteOrder(NoteOrder.Date(OrderType.Descending))
        assertEquals(1, sorted[0].id) // pinnedA(100)
        assertEquals(2, sorted[1].id) // pinnedB(50)
        assertEquals(3, sorted[2].id) // unpinnedC(200)
        assertEquals(4, sorted[3].id) // unpinnedD(75)
    }

    @Test
    fun color_ascending_sorts_by_color_value_low_to_high() {
        val sorted = all.applyNoteOrder(NoteOrder.Color(OrderType.Ascending))
        // pinned partition: pinnedA(1) before pinnedB(5)
        assertEquals(1, sorted[0].id)
        assertEquals(2, sorted[1].id)
        // unpinned partition: unpinnedD(2) before unpinnedC(3)
        assertEquals(4, sorted[2].id)
        assertEquals(3, sorted[3].id)
    }

    @Test
    fun color_descending_sorts_by_color_value_high_to_low() {
        val sorted = all.applyNoteOrder(NoteOrder.Color(OrderType.Descending))
        assertEquals(2, sorted[0].id) // pinnedB(5)
        assertEquals(1, sorted[1].id) // pinnedA(1)
        assertEquals(3, sorted[2].id) // unpinnedC(3)
        assertEquals(4, sorted[3].id) // unpinnedD(2)
    }

    @Test
    fun empty_list_returns_empty_list() {
        val sorted = emptyList<Note>().applyNoteOrder(NoteOrder.Date(OrderType.Descending))
        assertTrue(sorted.isEmpty())
    }

    @Test
    fun title_sort_is_case_insensitive() {
        val notes = listOf(
            note(id = 10, title = "Banana", timestamp = 0L, color = 0),
            note(id = 11, title = "apple", timestamp = 0L, color = 0),
            note(id = 12, title = "Cherry", timestamp = 0L, color = 0),
        )
        val sorted = notes.applyNoteOrder(NoteOrder.Title(OrderType.Ascending))
        assertEquals("apple", sorted[0].title)
        assertEquals("Banana", sorted[1].title)
        assertEquals("Cherry", sorted[2].title)
    }
}
