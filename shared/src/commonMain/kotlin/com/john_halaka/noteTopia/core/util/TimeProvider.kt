package com.john_halaka.noteTopia.core.util

import kotlin.time.Clock

fun nowLong() = Clock.System.now().toEpochMilliseconds()

fun nowIso() = Clock.System.now().toString()