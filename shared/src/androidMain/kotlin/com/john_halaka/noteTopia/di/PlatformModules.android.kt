package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.data.database.DatabaseFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() =
        module {
            single { DatabaseFactory(androidContext()) }
        }
