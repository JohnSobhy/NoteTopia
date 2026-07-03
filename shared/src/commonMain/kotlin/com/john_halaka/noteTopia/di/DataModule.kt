package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.data.database.DatabaseFactory
import com.john_halaka.noteTopia.data.database.NoteDatabase
import com.john_halaka.noteTopia.data.database.buildNoteDatabase
import com.john_halaka.noteTopia.feature.note.data.NoteDao
import com.john_halaka.noteTopia.feature.note.data.RoomNoteRepository
import com.john_halaka.noteTopia.feature.note.domain.repository.NoteRepository
import com.john_halaka.noteTopia.feature.note.data.preferences.DefaultPreferencesRepository
import com.john_halaka.noteTopia.feature.note.data.preferences.PreferencesRepository
import com.john_halaka.noteTopia.feature.notecolor.data.RoomNoteColorRepository
import com.john_halaka.noteTopia.feature.notecolor.domain.repository.NoteColorRepository
import com.john_halaka.noteTopia.feature.todo.data.RoomTodoRepository
import com.john_halaka.noteTopia.feature.todo.domain.repository.TodoRepository
import org.koin.dsl.module

val dataModule = module {
    single { buildNoteDatabase(get<DatabaseFactory>()) }
    single { get<NoteDatabase>().noteDao }
    single { get<NoteDatabase>().todoDao }
    single { get<NoteDatabase>().noteColorDao }

    single<NoteRepository> { RoomNoteRepository(get<NoteDao>()) }
    single<NoteColorRepository> { RoomNoteColorRepository(get()) }
    single<TodoRepository> { RoomTodoRepository(get()) }

    single<PreferencesRepository> { DefaultPreferencesRepository(get()) }
}
