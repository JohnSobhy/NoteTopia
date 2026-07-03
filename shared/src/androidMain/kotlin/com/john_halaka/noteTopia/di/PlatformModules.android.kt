package com.john_halaka.noteTopia.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.core.DataStore
import com.john_halaka.noteTopia.data.database.DatabaseFactory
import com.john_halaka.noteTopia.feature.note.data.preferences.legacyEncryptedPrefsMigration
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() =
        module {
            single { DatabaseFactory(androidContext()) }
            single<DataStore<Preferences>> {
                val context = androidContext()
                PreferenceDataStoreFactory.create(
                    produceFile = { context.preferencesDataStoreFile("notetopia_prefs") },
                    migrations = listOf(legacyEncryptedPrefsMigration(context)),
                )
            }
        }
