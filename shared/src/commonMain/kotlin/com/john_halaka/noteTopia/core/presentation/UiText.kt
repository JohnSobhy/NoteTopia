package com.john_halaka.noteTopia.core.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource as ComposeStringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    data class StringResource(
        val resource: ComposeStringResource,
        val args: Array<Any> = emptyArray(),
    ) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.DynamicString -> value
    is UiText.StringResource -> stringResource(resource, *args)
}

/**
 * Suspend variant of [asString] for use from coroutines (e.g. a `scope.launch` triggered by an
 * MVI Event). The @Composable [asString] can't be called from a non-composable context such as
 * the snackbar callback inside [ObserveAsEvents].
 */
suspend fun UiText.resolveAsString(): String = when (this) {
    is UiText.DynamicString -> value
    is UiText.StringResource -> getString(resource, *args)
}
