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
