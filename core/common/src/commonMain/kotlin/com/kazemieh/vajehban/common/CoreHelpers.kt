package com.kazemieh.vajehban.common

/**
 * Converts ASCII digits 0-9 to Persian digits ۰-۹.
 */
fun String.toFa(): String = buildString(length) {
    for (ch in this@toFa) {
        append(if (ch in '0'..'9') ('۰'.code + (ch.code - '0'.code)).toChar() else ch)
    }
}

fun Int.toFa(): String = toString().toFa()
fun Long.toFa(): String = toString().toFa()
fun faNum(value: Number): String = value.toString().toFa()

sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    data class Key(val key: String, val args: List<String> = emptyList()) : UiText
}

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : AppResult<Nothing>
}
