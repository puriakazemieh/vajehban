package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.datacontract.StudyPackSource
import com.kazemieh.vajehban.domain.repository.StudyPackRepository
import com.kazemieh.vajehban.domain.repository.StudyPackUpdates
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
import com.kazemieh.vajehban.datacontract.BagLocalDataSource
import com.kazemieh.vajehban.datacontract.LeitnerLocalDataSource
import com.kazemieh.vajehban.datacontract.MistakeLocalDataSource
import com.kazemieh.vajehban.datacontract.NoteLocalDataSource
import com.kazemieh.vajehban.datacontract.StatsLocalDataSource
import com.kazemieh.vajehban.datacontract.WordLocalDataSource
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.repository.MistakeRepository
import com.kazemieh.vajehban.domain.repository.NoteRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.domain.repository.WordRepository
import kotlinx.coroutines.flow.Flow
import org.koin.dsl.module

class WordRepositoryImpl(
    private val local: WordLocalDataSource,
) : WordRepository {
    override suspend fun withWordTransaction(write: suspend () -> Unit) = local.withWordTransaction(write)
    override fun observeActiveWords(): Flow<List<Word>> = local.observeActiveWords()
    override suspend fun getWordById(id: Long): Word? = local.getWordById(id)
    override suspend fun findByGerman(de: String): Word? = local.findByGerman(de)
    override suspend fun findForDestination(de: String, senseRef: String?) = local.findForDestination(de, senseRef)
    override suspend fun saveWord(word: Word): Long = local.upsertWord(word)
    override suspend fun deleteWord(id: Long, nowMillis: Long) = local.softDeleteWord(id, nowMillis)
}

class LeitnerRepositoryImpl(
    private val local: LeitnerLocalDataSource,
) : LeitnerRepository {
    override suspend fun withReviewTransaction(write: suspend (GamificationProfile, StreakInfo) -> Unit) = local.withReviewTransaction(write)
    override fun observeAllCards(): Flow<List<WordWithCard>> = local.observeAllCards()
    override suspend fun getCard(wordId: Long): LeitnerCardSnapshot? = local.getCard(wordId)
    override suspend fun saveCard(card: LeitnerCardSnapshot) = local.upsertCard(card)
    override suspend fun logReview(log: ReviewLog) = local.insertReviewLog(log)
    override suspend fun getRecentLogs(limit: Int): List<ReviewLog> = local.getRecentReviewLogs(limit.toLong())
    override fun observeAccuracyPercent(): Flow<Int> = local.observeAccuracyPercent()
}

class WordBagRepositoryImpl(
    private val bagLocal: BagLocalDataSource,
) : WordBagRepository {
    override fun observeBagWords(): Flow<List<BagWordItem>> = bagLocal.observeBagWords()
    override suspend fun addToBag(wordId: Long, addedAt: Long) = bagLocal.addToBag(wordId, addedAt)
    override suspend fun removeFromBag(wordId: Long) = bagLocal.removeFromBag(wordId)
    override suspend fun setMastered(wordId: Long, mastered: Boolean) = bagLocal.markMastered(wordId, mastered)

    override suspend fun moveAllToLeitner(nowMillis: Long): Int = bagLocal.transferToLeitner(nowMillis)
}

class MistakeRepositoryImpl(
    private val local: MistakeLocalDataSource,
) : MistakeRepository {
    override fun observeActiveMistakes(): Flow<List<Mistake>> = local.observeActiveMistakes()
    override suspend fun recordMistake(mistake: Mistake) = local.recordMistake(mistake)
    override suspend fun recordCorrectAttempt(de: String, nowMillis: Long) = local.recordCorrectAttempt(de, nowMillis)
}

class NoteRepositoryImpl(
    private val local: NoteLocalDataSource,
) : NoteRepository {
    override suspend fun updateNoteIfUnchanged(original: UserNote, replacement: UserNote) =
        local.updateNoteIfUnchanged(original, replacement)
    override suspend fun deleteNoteIfUnchanged(original: UserNote, nowMillis: Long) =
        local.deleteNoteIfUnchanged(original, nowMillis)

    override suspend fun createNoteCard(noteId: Long, link: Boolean, nowMillis: Long, createWord: suspend () -> Long) =
        local.createNoteCard(noteId, link, nowMillis, createWord)
    override fun observeNotes(): Flow<List<UserNote>> = local.observeNotes()
    override suspend fun saveNote(note: UserNote): Long = local.upsertNote(note)
    override suspend fun deleteNote(id: Long, nowMillis: Long) = local.softDeleteNote(id, nowMillis)
}

class StatsRepositoryImpl(
    private val local: StatsLocalDataSource,
) : StatsRepository {
    override fun observeRecentDailyStats(limit: Int): Flow<List<DailyStats>> =
        local.observeRecentDailyStats(limit.toLong())

    override suspend fun recordDailyProgress(
        date: String,
        xpDelta: Int,
        reviewDelta: Int,
        correctDelta: Int,
        coinsDelta: Int,
    ) = local.addDailyProgress(date, xpDelta, reviewDelta, correctDelta, coinsDelta)

    override fun observeStreak(): Flow<StreakInfo> = local.observeStreak()
    override suspend fun saveStreak(streak: StreakInfo) = local.updateStreak(streak)
    override suspend fun bestDailyRun(date: String): Int = local.bestDailyRun(date)
    override suspend fun dailyLessonCount(date: String) = local.dailyLessonCount(date)
    override suspend fun recordCompletedLesson(date: String, lessonId: Long) = local.recordCompletedLesson(date, lessonId)
    override suspend fun claimedRewards(date: String): Set<WalletItem> = local.claimedRewards(date)
    override suspend fun applyWalletChange(change: WalletChange) = local.applyWalletChange(change)
    override fun observeGamification(): Flow<GamificationProfile> = local.observeGamification()
    override suspend fun saveGamification(profile: GamificationProfile) = local.updateGamification(profile)
    override fun observeSkillProfile(): Flow<SkillProfile> = local.observeSkillProfile()
    override suspend fun saveSkillProfile(profile: SkillProfile) = local.updateSkillProfile(profile)
    override fun observeKnownLexemes(): Flow<Map<String, LexemeStatus>> = local.observeKnownLexemes()
    override suspend fun setLexemeStatus(lexeme: KnownLexeme) = local.setLexemeStatus(lexeme)
}

val dataModule = module {
    single<StudyPackSource> { BundledStudySource() }
    single { ManagedStudyPack(get(), getOrNull()) }
    single<StudyPackRepository> { get<ManagedStudyPack>() }
    single<StudyPackUpdates> { get<ManagedStudyPack>() }
    single<WordRepository> { WordRepositoryImpl(get()) }
    single<LeitnerRepository> { LeitnerRepositoryImpl(get()) }
    single<WordBagRepository> { WordBagRepositoryImpl(get()) }
    single<MistakeRepository> { MistakeRepositoryImpl(get()) }
    single<NoteRepository> { NoteRepositoryImpl(get()) }
    single<StatsRepository> { StatsRepositoryImpl(get()) }
}
