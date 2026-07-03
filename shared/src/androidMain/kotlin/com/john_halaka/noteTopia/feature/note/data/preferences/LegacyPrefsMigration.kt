package com.john_halaka.noteTopia.feature.note.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.migrations.SharedPreferencesMigration
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Bridges the legacy `MyPrefs` (EncryptedSharedPreferences) into the new plain DataStore on first
 * run. DataStore runs the migration exactly once per file, then no-ops on subsequent launches.
 *
 * The legacy keys (`note_order`, `order_type`, `viewPreference`) map 1:1 to
 * [NOTE_ORDER_KEY]/[ORDER_TYPE_KEY]/[VIEW_TYPE_KEY] since the auto-migration produces a
 * `stringPreferencesKey(name)` for each String value, and our key definitions use the same names.
 */
internal fun legacyEncryptedPrefsMigration(context: Context): SharedPreferencesMigration<Preferences> =
    SharedPreferencesMigration(
        produceSharedPreferences = { produceLegacyEncryptedPrefs(context) },
        keysToMigrate = setOf("note_order", "order_type", "viewPreference"),
    )

private fun produceLegacyEncryptedPrefs(context: Context): SharedPreferences {
    val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    return EncryptedSharedPreferences.create(
        context,
        "MyPrefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )
}
