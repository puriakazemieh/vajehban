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

data class PageRequest(
    val page: Int = 0,
    val pageSize: Int = 30,
) {
    val safePage: Int get() = page.coerceAtLeast(0)
    val safePageSize: Int get() = pageSize.coerceIn(1, 200)
    val offset: Int get() = safePage * safePageSize
}

data class PagedResult<T>(
    val items: List<T>,
    val totalCount: Int,
    val page: Int,
    val pageSize: Int,
) {
    val hasNext: Boolean get() = (page + 1) * pageSize < totalCount
}

fun <T> List<T>.paginate(request: PageRequest): PagedResult<T> {
    val from = request.offset.coerceAtMost(size)
    val to = (from + request.safePageSize).coerceAtMost(size)
    return PagedResult(
        items = subList(from, to),
        totalCount = size,
        page = request.safePage,
        pageSize = request.safePageSize,
    )
}
