package com.john_halaka.noteTopia.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

actual class DatabaseFactory(
    private val context: Context,
) {
    actual fun create(): RoomDatabase.Builder<NoteDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath(NoteDatabase.DATABASE_NAME)
        return Room.databaseBuilder<NoteDatabase>(
            context = appContext,
            name = dbFile.absolutePath,
        )
    }
}
