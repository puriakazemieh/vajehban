package com.kazemieh.vajehban.domain.repository

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.common.model.WalletChange
import com.kazemieh.vajehban.common.model.WalletResult
import com.kazemieh.vajehban.common.model.BagWordItem
import com.kazemieh.vajehban.common.model.DailyStats
import com.kazemieh.vajehban.common.model.GamificationProfile
import com.kazemieh.vajehban.common.model.KnownLexeme
import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.ReviewLog
import com.kazemieh.vajehban.common.model.SkillProfile
import com.kazemieh.vajehban.common.model.StreakInfo
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.model.WordWithCard
import kotlinx.coroutines.flow.Flow

interface WordRepository {
    suspend fun withWordTransaction(write: suspend () -> Unit)
    fun observeActiveWords(): Flow<List<Word>>
    suspend fun getWordById(id: Long): Word?
    suspend fun findByGerman(de: String): Word?
    suspend fun findForDestination(de: String, senseRef: String?): Word?
    suspend fun saveWord(word: Word): Long
    suspend fun deleteWord(id: Long, nowMillis: Long)
}

interface LeitnerRepository {
    /** Snapshot and writes must use the same local transaction. */
    suspend fun withReviewTransaction(write: suspend (GamificationProfile, StreakInfo) -> Unit)
    fun observeAllCards(): Flow<List<WordWithCard>>
    suspend fun getCard(wordId: Long): LeitnerCardSnapshot?
    suspend fun saveCard(card: LeitnerCardSnapshot)
    suspend fun logReview(log: ReviewLog)
    suspend fun getRecentLogs(limit: Int = 100): List<ReviewLog>
    fun observeAccuracyPercent(): Flow<Int>
}

interface WordBagRepository {
    fun observeBagWords(): Flow<List<BagWordItem>>
    suspend fun addToBag(wordId: Long, addedAt: Long)
    suspend fun removeFromBag(wordId: Long)
    suspend fun setMastered(wordId: Long, mastered: Boolean)
    suspend fun moveAllToLeitner(nowMillis: Long): Int
}

interface MistakeRepository {
    fun observeActiveMistakes(): Flow<List<Mistake>>
    suspend fun recordMistake(mistake: Mistake)
    suspend fun recordCorrectAttempt(de: String, nowMillis: Long)
}

interface NoteRepository {
    suspend fun updateNoteIfUnchanged(original: UserNote, replacement: UserNote): Boolean
    suspend fun deleteNoteIfUnchanged(original: UserNote, nowMillis: Long): Boolean
    suspend fun createNoteCard(noteId: Long, link: Boolean, nowMillis: Long, createWord: suspend () -> Long)
    fun observeNotes(): Flow<List<UserNote>>
    suspend fun saveNote(note: UserNote): Long
    suspend fun deleteNote(id: Long, nowMillis: Long)
}

interface StatsRepository {
    fun observeRecentDailyStats(limit: Int = 7): Flow<List<DailyStats>>
    suspend fun recordDailyProgress(
        date: String,
        xpDelta: Int,
        reviewDelta: Int = 0,
        correctDelta: Int = 0,
        coinsDelta: Int = 0,
    )
    fun observeStreak(): Flow<StreakInfo>
    suspend fun saveStreak(streak: StreakInfo)
    suspend fun bestDailyRun(date: String): Int
    suspend fun dailyLessonCount(date: String): Int = 0
    suspend fun recordCompletedLesson(date: String, lessonId: Long) = Unit
    suspend fun claimedRewards(date: String): Set<WalletItem>
    suspend fun applyWalletChange(change: WalletChange): WalletResult
    fun observeGamification(): Flow<GamificationProfile>
    suspend fun saveGamification(profile: GamificationProfile)
    fun observeSkillProfile(): Flow<SkillProfile>
    suspend fun saveSkillProfile(profile: SkillProfile)
    fun observeKnownLexemes(): Flow<Map<String, LexemeStatus>>
    suspend fun setLexemeStatus(lexeme: KnownLexeme)
}
