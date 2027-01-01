package com.kazemieh.vajehban.common.model

import kotlinx.serialization.Serializable

@Serializable
enum class ReviewRating(val score: Int) {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4),
}

@Serializable
enum class SrsAlgorithm {
    LEITNER_5_BOX,
    FSRS_V5,
}

@Serializable
enum class ReviewDirection {
    DE_TO_FA,
    FA_TO_DE,
    AUDIO_ONLY,
}

@Serializable
enum class FsrsCardState {
    NEW,
    LEARNING,
    REVIEW,
    RELEARNING,
}

@Serializable
enum class MistakeCategory {
    GENDER,
    CASE,
    SPELLING,
    PREPOSITION,
    MEANING,
    OTHER,
}

@Serializable
enum class LexemeStatus(val level: Int) {
    NEW(0),
    SEEN(1),
    LEARNING(2),
    KNOWN(3),
    DIFFICULT(4),
}

@Serializable
data class Word(
    val id: Long = 0L,
    val de: String,
    val fa: String,
    val article: String? = null,
    val plural: String? = null,
    val ipa: String? = null,
    val exampleDe: String? = null,
    val exampleFa: String? = null,
    val mnemonic: String? = null,
    val audioUri: String? = null,
    val tags: List<String> = emptyList(),
    val sourceRef: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deletedAt: Long? = null,
)

@Serializable
data class LeitnerCardSnapshot(
    val wordId: Long,
    val box: Int = 1,
    val dueAtMillis: Long = 0L,
    val lastReviewAtMillis: Long? = null,
    val lapses: Int = 0,
    val reps: Int = 0,
    val fsrsStability: Double = 0.0,
    val fsrsDifficulty: Double = 5.0,
    val fsrsState: FsrsCardState = FsrsCardState.NEW,
)

@Serializable
data class WordWithCard(
    val word: Word,
    val card: LeitnerCardSnapshot,
)

@Serializable
data class BagWordItem(
    val word: Word,
    val addedAt: Long,
    val masteredInBag: Boolean = false,
)

@Serializable
data class ReviewLog(
    val id: Long = 0L,
    val wordId: Long,
    val source: String,
    val direction: ReviewDirection = ReviewDirection.DE_TO_FA,
    val rating: ReviewRating = ReviewRating.GOOD,
    val isCorrect: Boolean,
    val elapsedMs: Long = 0L,
    val reviewedAt: Long,
    val fromBox: Int = 1,
    val toBox: Int = 1,
)

@Serializable
data class Mistake(
    val id: Long = 0L,
    val wordId: Long? = null,
    val de: String,
    val fa: String,
    val category: MistakeCategory = MistakeCategory.MEANING,
    val wrongAnswer: String? = null,
    val correctAnswer: String? = null,
    val contextSentence: String? = null,
    val count: Int = 1,
    val consecutiveCorrect: Int = 0,
    val resolvedAt: Long? = null,
    val lastMistakeAt: Long = 0L,
)

@Serializable
data class UserNote(
    val id: Long = 0L,
    val title: String,
    val body: String,
    val linkedWordIds: List<Long> = emptyList(),
    val tags: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val deletedAt: Long? = null,
)

@Serializable
data class DailyStats(
    val date: String,
    val xp: Int = 0,
    val reviewCount: Int = 0,
    val correctCount: Int = 0,
    val listeningSec: Int = 0,
    val readingWords: Int = 0,
    val coinsEarned: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (reviewCount == 0) 0 else ((correctCount * 100.0) / reviewCount).toInt()
}

@Serializable
data class StreakInfo(
    val current: Int = 0,
    val longest: Int = 0,
    val freezeCount: Int = 1,
    val lastActiveDate: String? = null,
)

@Serializable
data class GamificationProfile(
    val coins: Int = 340,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val dailyXp: Int = 0,
    val dailyGoal: Int = 50,
    val leagueTier: String = "برنزی",
    val weeklyXp: Int = 0,
)

@Serializable
data class SkillProfile(
    val listening: Int = 60,
    val speaking: Int = 45,
    val reading: Int = 72,
    val writing: Int = 50,
    val grammar: Int = 65,
    val vocab: Int = 78,
    val updatedAt: Long = 0L,
)

@Serializable
data class KnownLexeme(
    val lemma: String,
    val status: LexemeStatus = LexemeStatus.NEW,
    val updatedAt: Long = 0L,
)
