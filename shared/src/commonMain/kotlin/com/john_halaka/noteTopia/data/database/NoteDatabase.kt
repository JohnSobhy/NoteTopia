package com.john_halaka.noteTopia.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.john_halaka.noteTopia.feature.note.data.NoteDao
import com.john_halaka.noteTopia.feature.note.domain.model.Note
import com.john_halaka.noteTopia.feature.notecolor.data.NoteColorDao
import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor
import com.john_halaka.noteTopia.feature.todo.data.TodoDao
import com.john_halaka.noteTopia.feature.todo.domain.model.Todo

@Database(
    entities = [Note::class, Todo::class, NoteColor::class],
    version = 6,
    exportSchema = true,
)
@ConstructedBy(NoteDatabaseConstructor::class)
abstract class NoteDatabase : RoomDatabase() {
    abstract val noteDao: NoteDao
    abstract val todoDao: TodoDao
    abstract val noteColorDao: NoteColorDao

    companion object {
        const val DATABASE_NAME = "app_db"
    }
}

/**
 * Reflection-free instantiation seam. Room's KSP processor generates the Android `actual object`
 * (no iOS actual is needed — iOS resolves via [RoomDatabaseConstructor] at runtime through the
 * `findDatabaseConstructorAndInitDatabaseImpl` factory default in `Room.databaseBuilder<T>`).
 * `@Suppress("NO_ACTUAL_FOR_EXPECT")` silences the resulting "no actual for expect" warning.
 */
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object NoteDatabaseConstructor : RoomDatabaseConstructor<NoteDatabase> {
    override fun initialize(): NoteDatabase
}
