package com.john_halaka.noteTopia.di

import org.koin.core.module.Module

/**
 * Platform-specific Koin module. Currently provides [com.john_halaka.noteTopia.data.database.DatabaseFactory]
 * (Android via `androidContext()`, iOS via NSFileManager's Application Support directory). Add more platform
 * bindings here as needed.
 */
expect val platformModule: Module
