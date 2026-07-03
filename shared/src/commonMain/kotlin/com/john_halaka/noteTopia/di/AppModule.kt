package com.john_halaka.noteTopia.di

import org.koin.dsl.module

val appModule = module {
    includes(coreModule, domainModule, dataModule, presentationModule, platformModule)
}
