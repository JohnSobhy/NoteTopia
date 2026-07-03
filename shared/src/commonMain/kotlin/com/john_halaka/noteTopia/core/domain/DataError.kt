package com.john_halaka.noteTopia.core.domain

sealed interface DataError : Error {
    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,
        UNKNOWN
    }
    // Add a `Network` enum here if networking is reintroduced.
}
