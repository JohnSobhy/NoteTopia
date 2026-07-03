package com.john_halaka.noteTopia.data.database

import androidx.sqlite.driver.bundled.BundledSQLiteDriver

/**
 * Configures and builds [NoteDatabase] from the platform-provided [RoomDatabase.Builder] returned
 * by [DatabaseFactory.create]. Common code owns the [BundledSQLiteDriver] (identical SQLite
 * behavior across Android and iOS) and migration registration. No `fallbackToDestructiveMigration`
 * — a schema mismatch must fail loudly rather than silently wipe user data.
 */
fun buildNoteDatabase(factory: DatabaseFactory): NoteDatabase =
    factory.create()
        .setDriver(BundledSQLiteDriver())
        .addMigrations(*ALL_MIGRATIONS)
        .build()
