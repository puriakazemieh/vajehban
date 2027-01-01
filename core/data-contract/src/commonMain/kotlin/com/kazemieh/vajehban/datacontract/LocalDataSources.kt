package com.kazemieh.vajehban.datacontract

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

interface WordLocalDataSource {
    suspend fun withWordTransaction(write: suspend () -> Unit)
    fun observeActiveWords(): Flow<List<Word>>
    suspend fun getWordById(id: Long): Word?
    suspend fun findByGerman(de: String): Word?
    suspend fun findForDestination(de: String, senseRef: String?): Word?
    suspend fun upsertWord(word: Word): Long
    suspend fun softDeleteWord(id: Long, deletedAt: Long)
}

interface LeitnerLocalDataSource {
    /** Snapshot and writes must use the same local transaction. */
    suspend fun withReviewTransaction(write: suspend (GamificationProfile, StreakInfo) -> Unit)
    fun observeAllCards(): Flow<List<WordWithCard>>
    suspend fun getCard(wordId: Long): LeitnerCardSnapshot?
    suspend fun upsertCard(card: LeitnerCardSnapshot)
    suspend fun insertReviewLog(log: ReviewLog)
    suspend fun getRecentReviewLogs(limit: Long): List<ReviewLog>
    fun observeAccuracyPercent(): Flow<Int>
}

interface BagLocalDataSource {
    suspend fun transferToLeitner(nowMillis: Long): Int
    fun observeBagWords(): Flow<List<BagWordItem>>
    suspend fun addToBag(wordId: Long, addedAt: Long)
    suspend fun removeFromBag(wordId: Long)
    suspend fun markMastered(wordId: Long, mastered: Boolean)
    suspend fun clearBag()
}

interface MistakeLocalDataSource {
    fun observeActiveMistakes(): Flow<List<Mistake>>
    suspend fun recordMistake(mistake: Mistake)
    suspend fun recordCorrectAttempt(de: String, nowMillis: Long)
}

interface NoteLocalDataSource {
    suspend fun updateNoteIfUnchanged(original: UserNote, replacement: UserNote): Boolean
    suspend fun deleteNoteIfUnchanged(original: UserNote, nowMillis: Long): Boolean
    suspend fun createNoteCard(noteId: Long, link: Boolean, nowMillis: Long, createWord: suspend () -> Long)
    fun observeNotes(): Flow<List<UserNote>>
    suspend fun upsertNote(note: UserNote): Long
    suspend fun softDeleteNote(id: Long, deletedAt: Long)
}

interface StatsLocalDataSource {
    fun observeRecentDailyStats(limit: Long): Flow<List<DailyStats>>
    suspend fun addDailyProgress(
        date: String,
        xpDelta: Int,
        reviewDelta: Int,
        correctDelta: Int,
        coinsDelta: Int,
    )
    fun observeStreak(): Flow<StreakInfo>
    suspend fun updateStreak(streak: StreakInfo)
    suspend fun bestDailyRun(date: String): Int
    suspend fun dailyLessonCount(date: String): Int = 0
    suspend fun recordCompletedLesson(date: String, lessonId: Long) = Unit
    suspend fun claimedRewards(date: String): Set<WalletItem>
    suspend fun applyWalletChange(change: WalletChange): WalletResult
    fun observeGamification(): Flow<GamificationProfile>
    suspend fun updateGamification(profile: GamificationProfile)
    fun observeSkillProfile(): Flow<SkillProfile>
    suspend fun updateSkillProfile(profile: SkillProfile)
    fun observeKnownLexemes(): Flow<Map<String, LexemeStatus>>
    suspend fun setLexemeStatus(lexeme: KnownLexeme)
}
