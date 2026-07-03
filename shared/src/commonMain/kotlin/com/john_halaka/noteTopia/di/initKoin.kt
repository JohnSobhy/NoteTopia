package com.john_halaka.noteTopia.di

import co.touchlab.kermit.Logger
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {

    startKoin {
        Logger.d("initKoin: Starting Koin")
        config?.invoke(this)
        modules(
            appModule,
        )
    }
}