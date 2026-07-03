package com.john_halaka.noteTopia.feature.note.domain.validation

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.model.NoteValidationError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NoteValidatorTest {

    private val validator = NoteValidator()

    private fun sampleNote(
        title: String = "title",
        content: String = "content",
    ) = Note(
        id = 1,
        title = title,
        content = content,
        timestamp = 0L,
        color = 0,
    )

    @Test
    fun blank_title_returns_TitleEmpty_even_when_content_is_valid() {
        assertEquals(
            NoteValidationError.TitleEmpty,
            validator.validate(sampleNote(title = "   ", content = "ok")),
        )
    }

    @Test
    fun blank_content_returns_ContentEmpty_when_title_is_valid() {
        assertEquals(
            NoteValidationError.ContentEmpty,
            validator.validate(sampleNote(title = "ok", content = "")),
        )
    }

    @Test
    fun valid_note_returns_null() {
        assertNull(validator.validate(sampleNote(title = "ok", content = "ok")))
    }

    @Test
    fun title_takes_precedence_over_content_when_both_blank() {
        assertEquals(
            NoteValidationError.TitleEmpty,
            validator.validate(sampleNote(title = "", content = "")),
        )
    }
}
