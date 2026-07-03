package com.john_halaka.noteTopia.core.util

import kotlinx.coroutines.Dispatchers

actual fun provideDispatchers(): DispatchersProvider = object : DispatchersProvider {
    override val main = Dispatchers.Main
    override val io = Dispatchers.IO
    override val default = Dispatchers.Default
}
