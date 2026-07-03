package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.feature.note.domain.validation.NoteValidator
import org.koin.core.module.Module
import org.koin.dsl.module

val domainModule: Module = module {
    single { NoteValidator() }
}
