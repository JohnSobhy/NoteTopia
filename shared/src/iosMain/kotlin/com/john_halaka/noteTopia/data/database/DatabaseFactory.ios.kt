package com.john_halaka.noteTopia.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

actual class DatabaseFactory {
    @OptIn(ExperimentalForeignApi::class)
    actual fun create(): RoomDatabase.Builder<NoteDatabase> {
        val appSupport = NSSearchPathForDirectoriesInDomains(
            NSApplicationSupportDirectory,
            NSUserDomainMask,
            true,
        ).first() as String
        NSFileManager.defaultManager.createDirectoryAtPath(
            appSupport,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        val dbFile = "$appSupport/${NoteDatabase.DATABASE_NAME}"
        return Room.databaseBuilder<NoteDatabase>(name = dbFile)
    }
}
