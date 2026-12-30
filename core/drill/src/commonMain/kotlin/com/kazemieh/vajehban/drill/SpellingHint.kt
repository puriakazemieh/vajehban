package com.kazemieh.vajehban.drill

enum class SpellingIssue { MISSING, EXTRA, REPLACED, SWAPPED }

data class SpellingHint(
    val issue: SpellingIssue,
    val position: Int,
    val expected: String,
)

/** Only report a local correction when a single edit explains the entire answer. */
fun spellingHint(answer: String, expected: String): SpellingHint? {
    if (DrillEngine.isSpellingCorrect(answer, expected)) return null
    val typed = answer.trim()
    val target = expected.trim()
    if (typed.isBlank() || target.isBlank() || kotlin.math.abs(typed.length - target.length) > 1) return null
    val index = target.commonPrefixWith(typed, ignoreCase = true).length
    fun matches(skipAnswer: Int, skipTarget: Int) =
        typed.substring(index + skipAnswer).equals(target.substring(index + skipTarget), ignoreCase = true)

    val issue = when {
        typed.length < target.length -> if (matches(0, 1)) SpellingIssue.MISSING else return null
        typed.length > target.length -> if (matches(1, 0)) SpellingIssue.EXTRA else return null
        index == target.length -> return null
        matches(1, 1) -> SpellingIssue.REPLACED
        index + 1 < target.length &&
            typed[index].equals(target[index + 1], ignoreCase = true) &&
            typed[index + 1].equals(target[index], ignoreCase = true) &&
            matches(2, 2) -> SpellingIssue.SWAPPED
        else -> return null
    }
    val count = when (issue) {
        SpellingIssue.EXTRA -> 0
        SpellingIssue.SWAPPED -> 2
        else -> 1
    }
    return SpellingHint(issue, index + 1, target.substring(index, index + count))
}

/**
 * Local edits in the order they can be applied, from right to left. Positions
 * therefore still refer to the submitted text after a deletion or insertion.
 * Avoid guessing at unrelated words or allocating a matrix for pasted text.
 */
fun spellingCorrections(answer: String, expected: String): List<SpellingHint> {
    val source = answer.trim()
    val target = expected.trim()
    if (source.isEmpty() || target.isEmpty() || DrillEngine.isSpellingCorrect(source, target)) return emptyList()
    spellingHint(source, target)?.let { return listOf(it) }
    if (source.length > 96 || target.length !in 4..96 || kotlin.math.abs(source.length - target.length) > 3 ||
        source.any { it.isSurrogate() } || target.any { it.isSurrogate() }) return emptyList()

    val cost = Array(source.length + 1) { i -> IntArray(target.length + 1) { j -> i + j } }
    fun matches(i: Int, j: Int) = source[i - 1].equals(target[j - 1], ignoreCase = true)
    fun swapped(i: Int, j: Int) = i >= 2 && j >= 2 && matches(i - 1, j) && matches(i, j - 1)
    for (i in 1..source.length) {
        for (j in 1..target.length) {
            cost[i][j] = minOf(
                cost[i - 1][j] + 1,
                cost[i][j - 1] + 1,
                cost[i - 1][j - 1] + if (matches(i, j)) 0 else 1,
            )
            if (swapped(i, j)) cost[i][j] = minOf(cost[i][j], cost[i - 2][j - 2] + 1)
        }
    }
    var i = source.length
    var j = target.length
    if (cost[i][j] > minOf(3, target.length / 2)) return emptyList()
    return buildList {
        while (i > 0 || j > 0) {
            val distance = cost[i][j]
            when {
                i > 0 && j > 0 && matches(i, j) && distance == cost[i - 1][j - 1] -> {
                    i--
                    j--
                }
                swapped(i, j) && distance == cost[i - 2][j - 2] + 1 -> {
                    add(SpellingHint(SpellingIssue.SWAPPED, i - 1, target.substring(j - 2, j)))
                    i -= 2
                    j -= 2
                }
                i > 0 && j > 0 && distance == cost[i - 1][j - 1] + 1 -> {
                    add(SpellingHint(SpellingIssue.REPLACED, i, target[j - 1].toString()))
                    i--
                    j--
                }
                i > 0 && distance == cost[i - 1][j] + 1 -> {
                    add(SpellingHint(SpellingIssue.EXTRA, i, ""))
                    i--
                }
                else -> {
                    add(SpellingHint(SpellingIssue.MISSING, i + 1, target[j - 1].toString()))
                    j--
                }
            }
        }
    }
}
