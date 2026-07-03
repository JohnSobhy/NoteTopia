package com.john_halaka.noteTopia.core.util

import co.touchlab.kermit.Logger

/**
 * Thin wrapper over Kermit so call sites stay free of the logging library. Replace the
 * underlying [Logger] here in one place if the logging stack ever changes.
 */
object AppLogger {
    fun d(message: String) {
        Logger.d { message }
    }

    fun e(message: String, throwable: Throwable? = null) {
        Logger.e(throwable) { message }
    }
}
