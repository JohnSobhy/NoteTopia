package com.john_halaka.noteTopia.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.Flow

/**
 * Collects a one-time-event [flow] (e.g. ViewModel effects emitted via Channel) and invokes
 * [onEvent] for each emission. Keyed on the flow instance so it survives recomposition.
 */
@Composable
fun <T> ObserveAsEvents(flow: Flow<T>, onEvent: (T) -> Unit) {
    LaunchedEffect(flow) {
        flow.collect { onEvent(it) }
    }
}
