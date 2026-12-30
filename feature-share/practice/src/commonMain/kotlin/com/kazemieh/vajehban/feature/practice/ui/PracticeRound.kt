package com.kazemieh.vajehban.feature.practice.ui

import kotlin.time.Duration
import kotlin.time.TimeSource

/** A new question resets elapsed time without resuming a backgrounded drill. */
internal class PracticeClock(private val source: TimeSource = TimeSource.Monotonic) {
    private var accumulated = Duration.ZERO
    private var start: kotlin.time.TimeMark? = source.markNow()
    val seconds: Int get() = (accumulated + (start?.elapsedNow() ?: Duration.ZERO)).inWholeSeconds.toInt()

    fun reset() {
        accumulated = Duration.ZERO
        if (start != null) start = source.markNow()
    }

    fun foreground(active: Boolean) {
        if (active) {
            if (start == null) start = source.markNow()
        } else {
            accumulated += start?.elapsedNow() ?: Duration.ZERO
            start = null
        }
    }
}

internal fun PracticeDrillState.flipMemory(id: Int): PracticeDrillState {
    if (isDone || openMemoryIds.size >= 2) return this
    val card = memoryCards.firstOrNull { it.id == id && !it.matched && !it.flipped } ?: return this
    val ids = openMemoryIds + id
    val pair = ids.size == 2 && memoryCards.any { it.id == ids.first() && it.pairKey == card.pairKey }
    val cards = memoryCards.map { if (it.id in ids) it.copy(flipped = true, matched = pair) else it }
    return copy(
        memoryCards = cards,
        openMemoryIds = if (pair) emptyList() else ids,
        moves = if (ids.size == 2) moves + 1 else moves,
        score = if (pair) score + 1 else score,
        isDone = cards.all { it.matched },
    )
}

internal fun PracticeDrillState.hideMismatch(): PracticeDrillState {
    if (openMemoryIds.size != 2) return this
    return copy(
        memoryCards = memoryCards.map { if (it.id in openMemoryIds) it.copy(flipped = false) else it },
        openMemoryIds = emptyList(),
    )
}
