package com.john_halaka.noteTopia.di

import co.touchlab.kermit.Logger
import com.john_halaka.noteTopia.core.util.AppLogger
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {

    startKoin {
        AppLogger.d(message = "initKoin: Starting Koin")
        config?.invoke(this)
        modules(
            appModule,
        )
    }
}