package com.john_halaka.noteTopia.feature.note.domain.validation

import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.note.domain.model.NoteValidationError

class NoteValidator {
    fun validate(note: Note): NoteValidationError? = when {
        note.title.isBlank() -> NoteValidationError.TitleEmpty
        note.content.isBlank() -> NoteValidationError.ContentEmpty
        else -> null
    }
}
