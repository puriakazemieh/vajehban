package com.kazemieh.vajehban.feature.library.ui

import com.kazemieh.vajehban.common.toFa

enum class ClipScene { CAFE, CITY, HOME, SHOP, STUDY, TRANSIT, WORK }

data class ClipPractice(val prompt: String, val options: List<String>, val correctIndex: Int, val explanation: String) {
    init {
        require(prompt.isNotBlank() && explanation.isNotBlank())
        require(options.size == 3 && options.distinct().size == 3 && options.none(String::isBlank))
        require(correctIndex in options.indices)
    }
}

data class TimedClip(
    val scene: ClipScene,
    val cueDurationsMs: List<Long>,
    val practice: ClipPractice? = null,
) {
    init {
        require(cueDurationsMs.isNotEmpty() && cueDurationsMs.all { it in 500L..120_000L })
    }

    val durationMs = cueDurationsMs.sum()
    private val startsMs = cueDurationsMs.runningFold(0L, Long::plus).dropLast(1)

    fun startOf(index: Int): Long = startsMs[index]

    fun cueAt(positionMs: Long): Int = startsMs.indexOfLast { it <= positionMs }.coerceAtLeast(0)
}

data class ClipPlayback(val positionMs: Long = 0, val playing: Boolean = false, val generation: Long = 0) {
    fun toggle(clip: TimedClip): ClipPlayback =
        if (playing) pause()
        else copy(positionMs = if (positionMs == clip.durationMs) 0 else positionMs, playing = true, generation = generation + 1)

    fun pause(): ClipPlayback = if (playing) copy(playing = false, generation = generation + 1) else this

    fun seek(clip: TimedClip, targetMs: Long): ClipPlayback =
        pause().copy(positionMs = targetMs.coerceIn(0, clip.durationMs))

    fun advance(clip: TimedClip, run: Long, targetMs: Long): ClipPlayback {
        if (!playing || run != generation || targetMs <= positionMs) return this
        return if (targetMs >= clip.durationMs) seek(clip, clip.durationMs)
        else copy(positionMs = targetMs)
    }
}

internal fun clipTimeText(positionMs: Long): String {
    val seconds = positionMs / 1000L
    return (seconds / 60).toString().padStart(2, '0').toFa() + ":" +
        (seconds % 60).toString().padStart(2, '0').toFa()
}
