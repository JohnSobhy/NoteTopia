package com.john_halaka.noteTopia.data.database

import androidx.room.RoomDatabase

/**
 * Platform seam that produces a configured [RoomDatabase.Builder] for [NoteDatabase].
 * - Android: resolves the legacy `app_db` path via [android.content.Context.getDatabasePath] so
 *   the new build opens the user's existing DB in place.
 * - iOS: file under the Application Support directory (iOS has no existing users, so a fresh
 *   path is fine).
 *
 * The builder is then configured with [BundledSQLiteDriver] + migrations + built by
 * [buildNoteDatabase] in common code, keeping platform-specific concerns to this class only.
 */
expect class DatabaseFactory {
    fun create(): RoomDatabase.Builder<NoteDatabase>
}
