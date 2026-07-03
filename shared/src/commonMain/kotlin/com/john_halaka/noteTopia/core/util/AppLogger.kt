package com.john_halaka.noteTopia.core.util

import co.touchlab.kermit.Logger

/**
 * Thin wrapper over Kermit so call sites stay free of the logging library. Replace the
 * underlying [Logger] here in one place if the logging stack ever changes.
 */
object AppLogger {
    fun d(tag: String = "", message: String) {
        Logger.d(tag) { message }
    }

    fun e(tage: String = "", message: String, throwable: Throwable? = null) {
        Logger.e(throwable, tage) { message }
    }
}
