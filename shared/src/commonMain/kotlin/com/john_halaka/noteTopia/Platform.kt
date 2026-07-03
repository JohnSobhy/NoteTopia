package com.john_halaka.noteTopia

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform