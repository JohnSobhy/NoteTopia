package com.john_halaka.noteTopia.core.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource as ComposeStringResource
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
