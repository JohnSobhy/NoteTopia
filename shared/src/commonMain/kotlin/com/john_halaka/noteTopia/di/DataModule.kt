package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.data.database.DatabaseFactory
import com.john_halaka.noteTopia.data.database.NoteDatabase
import com.john_halaka.noteTopia.data.database.buildNoteDatabase
import org.koin.dsl.module

val dataModule = module {
    single { buildNoteDatabase(get<DatabaseFactory>()) }
    single { get<NoteDatabase>().noteDao }
    single { get<NoteDatabase>().todoDao }
    single { get<NoteDatabase>().noteColorDao }
}
