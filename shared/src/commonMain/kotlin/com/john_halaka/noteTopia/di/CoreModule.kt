package com.john_halaka.noteTopia.di

import com.john_halaka.noteTopia.core.util.DispatchersProvider
import com.john_halaka.noteTopia.core.util.provideDispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

val coreModule: Module = module {
    single<DispatchersProvider> { provideDispatchers() }
}

/**
 * All Koin modules assembled in one place. Platform entry points (:androidApp Application,
 * iOS MainViewController) call this from `startKoin { modules(appModules()) }` — see Phase 9.
 */


val appModule = module {
    includes(coreModule, dataModule, platformModule)
}