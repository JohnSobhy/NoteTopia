package com.john_halaka.noteTopia.feature.note.presentation

import com.john_halaka.noteTopia.core.presentation.UiText
import com.john_halaka.noteTopia.feature.note.domain.model.NoteValidationError
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.the_content_of_the_note_cannot_be_empty
import notetopia.shared.generated.resources.the_title_cannot_be_empty

fun NoteValidationError.toUiText(): UiText = when (this) {
    NoteValidationError.TitleEmpty ->
        UiText.StringResource(Res.string.the_title_cannot_be_empty)
    NoteValidationError.ContentEmpty ->
        UiText.StringResource(Res.string.the_content_of_the_note_cannot_be_empty)
}
