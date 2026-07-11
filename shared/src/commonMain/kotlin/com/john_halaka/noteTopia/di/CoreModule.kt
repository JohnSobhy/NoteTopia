package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.core.util.DispatchersProvider
import com.john_halaka.noteTopia.core.util.provideDispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

val coreModule: Module = module {
    single<DispatchersProvider> { provideDispatchers() }
}


