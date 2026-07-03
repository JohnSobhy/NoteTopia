package com.john_halaka.noteTopia.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.john_halaka.noteTopia.data.database.DatabaseFactory
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
actual val platformModule: Module
    get() =
        module {
            single { DatabaseFactory() }
            single<DataStore<Preferences>> {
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
                PreferenceDataStoreFactory.createWithPath(
                    produceFile = { "$appSupport/notetopia_prefs.preferences_pb".toPath() },
                )
            }
        }
