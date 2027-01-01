package com.kazemieh.vajehban.database

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.DateTimeUnit
import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.common.model.WalletChange
import com.kazemieh.vajehban.common.model.WalletResult
import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.kazemieh.vajehban.common.model.BagWordItem
import com.kazemieh.vajehban.common.model.DailyStats
import com.kazemieh.vajehban.common.model.FsrsCardState
import com.kazemieh.vajehban.common.model.GamificationProfile
import com.kazemieh.vajehban.common.model.KnownLexeme
import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.MistakeCategory
import com.kazemieh.vajehban.common.model.ReviewDirection
import com.kazemieh.vajehban.common.model.ReviewLog
import com.kazemieh.vajehban.common.model.ReviewRating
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.dsl.module

private val dbJson = Json { ignoreUnknownKeys = true }

private fun decodeStringList(raw: String): List<String> =
    runCatching { dbJson.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())

private fun decodeLongList(raw: String): List<Long> =
    runCatching { dbJson.decodeFromString<List<Long>>(raw) }.getOrDefault(emptyList())

class WordLocalDataSourceImpl(
    private val db: VajehbanDatabase,
) : WordLocalDataSource {
    override suspend fun withWordTransaction(write: suspend () -> Unit) = db.transaction { write() }
    override fun observeActiveWords(): Flow<List<Word>> =
        db.wordQueries.selectAllActive().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { it.toDomain() }
        }

    override suspend fun getWordById(id: Long): Word? =
        db.wordQueries.selectById(id).awaitAsOneOrNull()?.toDomain()

    override suspend fun findByGerman(de: String): Word? =
        db.wordQueries.selectByGerman(de).awaitAsOneOrNull()?.toDomain()

    override suspend fun findForDestination(de: String, senseRef: String?): Word? =
        (if (senseRef == null) db.wordQueries.selectUnscoped(de)
         else db.wordQueries.selectSense(de, senseRef)).awaitAsOneOrNull()?.toDomain()

    override suspend fun upsertWord(word: Word): Long {
        val tagsJson = dbJson.encodeToString(word.tags)
        return if (word.id > 0L) {
            db.wordQueries.updateWord(
                de = word.de,
                fa = word.fa,
                article = word.article,
                plural = word.plural,
                ipa = word.ipa,
                example_de = word.exampleDe,
                example_fa = word.exampleFa,
                mnemonic = word.mnemonic,
                audio_uri = word.audioUri,
                tags_json = tagsJson,
                source_ref = word.sourceRef,
                updated_at = word.updatedAt,
                id = word.id,
            )
            word.id
        } else db.transactionWithResult {
            // SQLite last_insert_rowid is connection-local. Keep both calls on one connection.
            db.wordQueries.insertWord(
                de = word.de,
                fa = word.fa,
                article = word.article,
                plural = word.plural,
                ipa = word.ipa,
                example_de = word.exampleDe,
                example_fa = word.exampleFa,
                mnemonic = word.mnemonic,
                audio_uri = word.audioUri,
                tags_json = tagsJson,
                source_ref = word.sourceRef,
                created_at = word.createdAt,
                updated_at = word.updatedAt,
                deleted_at = word.deletedAt,
            )
            db.wordQueries.lastInsertedRowId().awaitAsOne().also { check(it > 0L) }
        }
    }

    override suspend fun softDeleteWord(id: Long, deletedAt: Long) {
        db.wordQueries.softDeleteWord(deleted_at = deletedAt, updated_at = deletedAt, id = id)
    }

    private fun com.kazemieh.vajehban.database.Word.toDomain() = Word(
        id = id,
        de = de,
        fa = fa,
        article = article,
        plural = plural,
        ipa = ipa,
        exampleDe = example_de,
        exampleFa = example_fa,
        mnemonic = mnemonic,
        audioUri = audio_uri,
        tags = decodeStringList(tags_json),
        sourceRef = source_ref,
        createdAt = created_at,
        updatedAt = updated_at,
        deletedAt = deleted_at,
    )
}

class LeitnerLocalDataSourceImpl(
    private val db: VajehbanDatabase,
) : LeitnerLocalDataSource {
    override suspend fun withReviewTransaction(write: suspend (GamificationProfile, StreakInfo) -> Unit) {
        db.transaction {
            // Query directly here. Collecting a Flow can move a read off the transaction thread.
            val profile = db.statsQueries.selectGamification().awaitAsOneOrNull().toModel()
            val streak = db.statsQueries.selectStreak().awaitAsOneOrNull().toModel()
            write(profile, streak)
        }
    }

    override fun observeAllCards(): Flow<List<WordWithCard>> =
        db.leitnerCardQueries.selectAllCardsWithWords().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { r ->
                WordWithCard(
                    word = Word(
                        id = r.id,
                        de = r.de,
                        fa = r.fa,
                        article = r.article,
                        plural = r.plural,
                        ipa = r.ipa,
                        exampleDe = r.example_de,
                        exampleFa = r.example_fa,
                        mnemonic = r.mnemonic,
                        audioUri = r.audio_uri,
                        tags = decodeStringList(r.tags_json),
                        sourceRef = r.source_ref,
                        createdAt = r.created_at,
                        updatedAt = r.updated_at,
                        deletedAt = r.deleted_at,
                    ),
                    card = LeitnerCardSnapshot(
                        wordId = r.id,
                        box = r.box.toInt(),
                        dueAtMillis = r.due_at,
                        lastReviewAtMillis = r.last_review_at,
                        lapses = r.lapses.toInt(),
                        reps = r.reps.toInt(),
                        fsrsStability = r.fsrs_stability,
                        fsrsDifficulty = r.fsrs_difficulty,
                        fsrsState = runCatching { FsrsCardState.valueOf(r.fsrs_state) }.getOrDefault(FsrsCardState.NEW),
                    ),
                )
            }
        }

    override suspend fun getCard(wordId: Long): LeitnerCardSnapshot? =
        db.leitnerCardQueries.selectCardByWordId(wordId).awaitAsOneOrNull()?.let { c ->
            LeitnerCardSnapshot(
                wordId = c.word_id,
                box = c.box.toInt(),
                dueAtMillis = c.due_at,
                lastReviewAtMillis = c.last_review_at,
                lapses = c.lapses.toInt(),
                reps = c.reps.toInt(),
                fsrsStability = c.fsrs_stability,
                fsrsDifficulty = c.fsrs_difficulty,
                fsrsState = runCatching { FsrsCardState.valueOf(c.fsrs_state) }.getOrDefault(FsrsCardState.NEW),
            )
        }

    override suspend fun upsertCard(card: LeitnerCardSnapshot) {
        db.leitnerCardQueries.upsertCard(
            word_id = card.wordId,
            box = card.box.toLong(),
            due_at = card.dueAtMillis,
            last_review_at = card.lastReviewAtMillis,
            lapses = card.lapses.toLong(),
            reps = card.reps.toLong(),
            fsrs_stability = card.fsrsStability,
            fsrs_difficulty = card.fsrsDifficulty,
            fsrs_state = card.fsrsState.name,
        )
    }

    override suspend fun insertReviewLog(log: ReviewLog) {
        db.reviewLogQueries.insertReviewLog(
            word_id = log.wordId,
            source = log.source,
            direction = log.direction.name,
            rating = log.rating.name,
            is_correct = if (log.isCorrect) 1L else 0L,
            elapsed_ms = log.elapsedMs,
            reviewed_at = log.reviewedAt,
            from_box = log.fromBox.toLong(),
            to_box = log.toBox.toLong(),
        )
    }

    override suspend fun getRecentReviewLogs(limit: Long): List<ReviewLog> =
        db.reviewLogQueries.selectRecentLogs(limit).awaitAsList().map { r ->
            ReviewLog(
                id = r.id,
                wordId = r.word_id,
                source = r.source,
                direction = runCatching { ReviewDirection.valueOf(r.direction) }.getOrDefault(ReviewDirection.DE_TO_FA),
                rating = runCatching { ReviewRating.valueOf(r.rating) }.getOrDefault(ReviewRating.GOOD),
                isCorrect = r.is_correct != 0L,
                elapsedMs = r.elapsed_ms,
                reviewedAt = r.reviewed_at,
                fromBox = r.from_box.toInt(),
                toBox = r.to_box.toInt(),
            )
        }

    override fun observeAccuracyPercent(): Flow<Int> =
        db.reviewLogQueries.selectAccuracyStats().asFlow().mapToOneOrNull(Dispatchers.Default).map { row ->
            if (row == null || row.total_count == 0L) 92
            else ((row.correct_count * 100L) / row.total_count).toInt()
        }
}

class BagLocalDataSourceImpl(
    private val db: VajehbanDatabase,
    private val cards: LeitnerLocalDataSource = LeitnerLocalDataSourceImpl(db),
) : BagLocalDataSource {
    override suspend fun transferToLeitner(nowMillis: Long): Int = db.transactionWithResult {
        val rows = db.bagWordQueries.selectAllBagWords().awaitAsList()
        var added = 0
        for (row in rows) {
            if (cards.getCard(row.id) == null) {
                cards.upsertCard(LeitnerCardSnapshot(wordId = row.id, box = 1, dueAtMillis = nowMillis))
                added++
            }
            db.bagWordQueries.deleteBagWord(row.id)
        }
        added
    }

    override fun observeBagWords(): Flow<List<BagWordItem>> =
        db.bagWordQueries.selectAllBagWords().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { r ->
                BagWordItem(
                    word = Word(
                        id = r.id,
                        de = r.de,
                        fa = r.fa,
                        article = r.article,
                        plural = r.plural,
                        ipa = r.ipa,
                        exampleDe = r.example_de,
                        exampleFa = r.example_fa,
                        mnemonic = r.mnemonic,
                        audioUri = r.audio_uri,
                        tags = decodeStringList(r.tags_json),
                        sourceRef = r.source_ref,
                        createdAt = r.created_at,
                        updatedAt = r.updated_at,
                        deletedAt = r.deleted_at,
                    ),
                    addedAt = r.added_at,
                    masteredInBag = r.mastered_in_bag != 0L,
                )
            }
        }

    override suspend fun addToBag(wordId: Long, addedAt: Long) {
        db.bagWordQueries.insertBagWordIfMissing(wordId, addedAt)
    }

    override suspend fun removeFromBag(wordId: Long) {
        db.bagWordQueries.deleteBagWord(wordId)
    }

    override suspend fun markMastered(wordId: Long, mastered: Boolean) {
        db.bagWordQueries.updateMastered(if (mastered) 1L else 0L, wordId)
    }

    override suspend fun clearBag() {
        db.bagWordQueries.clearBag()
    }
}

class MistakeLocalDataSourceImpl(
    private val db: VajehbanDatabase,
) : MistakeLocalDataSource {
    override fun observeActiveMistakes(): Flow<List<Mistake>> =
        db.mistakeQueries.selectActiveMistakes().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { m ->
                Mistake(
                    id = m.id,
                    wordId = m.word_id,
                    de = m.de,
                    fa = m.fa,
                    category = runCatching { MistakeCategory.valueOf(m.category) }.getOrDefault(MistakeCategory.MEANING),
                    wrongAnswer = m.wrong_answer,
                    correctAnswer = m.correct_answer,
                    contextSentence = m.context_sentence,
                    count = m.mistake_count.toInt(),
                    consecutiveCorrect = m.consecutive_correct.toInt(),
                    resolvedAt = m.resolved_at,
                    lastMistakeAt = m.last_mistake_at,
                )
            }
        }

    override suspend fun recordMistake(mistake: Mistake) {
        val existing = db.mistakeQueries.selectByGerman(mistake.de).awaitAsOneOrNull()
        if (existing != null) {
            db.mistakeQueries.incrementMistake(
                wrong_answer = mistake.wrongAnswer,
                last_mistake_at = mistake.lastMistakeAt,
                id = existing.id,
            )
        } else {
            db.mistakeQueries.insertMistake(
                word_id = mistake.wordId,
                de = mistake.de,
                fa = mistake.fa,
                category = mistake.category.name,
                wrong_answer = mistake.wrongAnswer,
                correct_answer = mistake.correctAnswer,
                context_sentence = mistake.contextSentence,
                mistake_count = mistake.count.toLong(),
                consecutive_correct = 0L,
                resolved_at = null,
                last_mistake_at = mistake.lastMistakeAt,
            )
        }
    }

    override suspend fun recordCorrectAttempt(de: String, nowMillis: Long) {
        val existing = db.mistakeQueries.selectByGerman(de).awaitAsOneOrNull() ?: return
        val nextConsecutive = existing.consecutive_correct + 1L
        val resolvedAt = if (nextConsecutive >= 2L) nowMillis else null
        db.mistakeQueries.updateCorrectAttempt(
            consecutive_correct = nextConsecutive,
            resolved_at = resolvedAt,
            id = existing.id,
        )
    }
}

class NoteLocalDataSourceImpl(
    private val db: VajehbanDatabase,
) : NoteLocalDataSource {
    override suspend fun createNoteCard(noteId: Long, link: Boolean, nowMillis: Long, createWord: suspend () -> Long) {
        db.transaction {
            val note = checkNotNull(db.noteQueries.selectForCard(noteId).awaitAsOneOrNull())
            val id = createWord()
            check(id > 0)
            if (link) {
                val ids = dbJson.decodeFromString<List<Long>>(note.linked_word_ids_json)
                if (id !in ids) db.noteQueries.linkCard(
                    dbJson.encodeToString(ids + id), maxOf(nowMillis, note.updated_at), noteId,
                )
            }
        }
    }

    override fun observeNotes(): Flow<List<UserNote>> =
        db.noteQueries.selectActiveNotes().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { n ->
                UserNote(
                    id = n.id,
                    title = n.title,
                    body = n.body,
                    linkedWordIds = decodeLongList(n.linked_word_ids_json),
                    tags = decodeStringList(n.tags_json),
                    createdAt = n.created_at,
                    updatedAt = n.updated_at,
                    deletedAt = n.deleted_at,
                )
            }
        }

    private suspend fun stillCurrent(original: UserNote): Boolean {
        val row = db.noteQueries.selectForCard(original.id).awaitAsOneOrNull() ?: return false
        return row.updated_at == original.updatedAt && row.created_at == original.createdAt &&
            row.title == original.title && row.body == original.body &&
            decodeLongList(row.linked_word_ids_json) == original.linkedWordIds &&
            decodeStringList(row.tags_json) == original.tags
    }

    override suspend fun updateNoteIfUnchanged(original: UserNote, replacement: UserNote): Boolean =
        db.transactionWithResult {
            require(original.id > 0L && original.id == replacement.id)
            if (!stillCurrent(original)) return@transactionWithResult false
            upsertNote(replacement)
            true
        }

    override suspend fun deleteNoteIfUnchanged(original: UserNote, nowMillis: Long): Boolean =
        db.transactionWithResult {
            if (!stillCurrent(original)) return@transactionWithResult false
            softDeleteNote(original.id, nowMillis)
            true
        }

    override suspend fun upsertNote(note: UserNote): Long {
        val linkedJson = dbJson.encodeToString(note.linkedWordIds)
        val tagsJson = dbJson.encodeToString(note.tags)
        return if (note.id > 0L) {
            db.noteQueries.updateNote(
                title = note.title,
                body = note.body,
                linked_word_ids_json = linkedJson,
                tags_json = tagsJson,
                updated_at = note.updatedAt,
                id = note.id,
            )
            note.id
        } else db.transactionWithResult {
            // SQLite last_insert_rowid is connection-local. Keep both calls on one connection.
            db.noteQueries.insertNote(
                title = note.title,
                body = note.body,
                linked_word_ids_json = linkedJson,
                tags_json = tagsJson,
                created_at = note.createdAt,
                updated_at = note.updatedAt,
            )
            db.noteQueries.lastInsertedNoteId().awaitAsOne().also { check(it > 0L) }
        }
    }

    override suspend fun softDeleteNote(id: Long, deletedAt: Long) {
        db.noteQueries.softDeleteNote(deleted_at = deletedAt, updated_at = deletedAt, id = id)
    }
}

class StatsLocalDataSourceImpl(
    private val db: VajehbanDatabase,
) : StatsLocalDataSource {
    override fun observeRecentDailyStats(limit: Long): Flow<List<DailyStats>> =
        db.statsQueries.selectRecentDailyStats(limit).asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.map { r ->
                DailyStats(
                    date = r.date,
                    xp = r.xp.toInt(),
                    reviewCount = r.review_count.toInt(),
                    correctCount = r.correct_count.toInt(),
                    listeningSec = r.listening_sec.toInt(),
                    readingWords = r.reading_words.toInt(),
                    coinsEarned = r.coins_earned.toInt(),
                )
            }
        }

    override suspend fun addDailyProgress(
        date: String,
        xpDelta: Int,
        reviewDelta: Int,
        correctDelta: Int,
        coinsDelta: Int,
    ) {
        val current = db.statsQueries.selectDailyStatsByDate(date).awaitAsOneOrNull()
        db.statsQueries.upsertDailyStats(
            date = date,
            xp = (current?.xp ?: 0L) + xpDelta,
            review_count = (current?.review_count ?: 0L) + reviewDelta,
            correct_count = (current?.correct_count ?: 0L) + correctDelta,
            listening_sec = current?.listening_sec ?: 0L,
            reading_words = current?.reading_words ?: 0L,
            coins_earned = (current?.coins_earned ?: 0L) + coinsDelta,
        )
    }

    override fun observeStreak(): Flow<StreakInfo> =
        db.statsQueries.selectStreak().asFlow().mapToOneOrNull(Dispatchers.Default).map { it.toModel() }

    override suspend fun updateStreak(streak: StreakInfo) {
        db.statsQueries.upsertStreak(
            current_streak = streak.current.toLong(),
            longest_streak = streak.longest.toLong(),
            freeze_count = streak.freezeCount.toLong(),
            last_active_date = streak.lastActiveDate,
        )
    }

    override suspend fun bestDailyRun(date: String): Int {
        val day = LocalDate.parse(date)
        val zone = TimeZone.currentSystemDefault()
        val start = day.atStartOfDayIn(zone).toEpochMilliseconds()
        val end = day.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone).toEpochMilliseconds()
        var run = 0
        var best = 0
        for (answer in db.reviewLogQueries.dailyAnswers(start, end).awaitAsList()) {
            run = if (answer == 1L) run + 1 else 0
            best = maxOf(best, run)
        }
        return best
    }

    private suspend fun completedLessons(date: String): Set<Long> =
        db.appMetaQueries.selectValue("lessons:$date").awaitAsOneOrNull()
            ?.split(',')?.mapNotNull { it.toLongOrNull() }?.toSet().orEmpty()

    override suspend fun dailyLessonCount(date: String) = completedLessons(date).size

    override suspend fun recordCompletedLesson(date: String, lessonId: Long) {
        db.transaction {
            db.appMetaQueries.upsertValue("lessons:$date", (completedLessons(date) + lessonId).joinToString(","))
        }
    }

    override suspend fun claimedRewards(date: String): Set<WalletItem> =
        setOf(WalletItem.DailyXp, WalletItem.DailyReviews, WalletItem.DailyRun, WalletItem.DailyLessons).filterTo(mutableSetOf()) {
            db.appMetaQueries.selectValue("claimed:${it.name}:$date").awaitAsOneOrNull() != null
        }

    override suspend fun applyWalletChange(change: WalletChange): WalletResult = db.transactionWithResult {
        val q = db.statsQueries
        val wallet = q.selectGamification().awaitAsOneOrNull()
            ?: return@transactionWithResult WalletResult.Unavailable
        if (change.item == WalletItem.Refill && wallet.hearts >= wallet.max_hearts)
            return@transactionWithResult WalletResult.Full
        if (wallet.coins + change.coins < 0) return@transactionWithResult WalletResult.Insufficient
        when (change.item) {
            WalletItem.Freeze -> {
                val streak = q.selectStreak().awaitAsOneOrNull()
                    ?: return@transactionWithResult WalletResult.Unavailable
                q.upsertStreak(streak.current_streak, streak.longest_streak, streak.freeze_count + 1, streak.last_active_date)
            }
            WalletItem.Refill -> Unit
            WalletItem.DailyXp, WalletItem.DailyReviews, WalletItem.DailyRun, WalletItem.DailyLessons -> {
                val key = "claimed:${change.item.name}:${change.date}"
                if (db.appMetaQueries.selectValue(key).awaitAsOneOrNull() != null)
                    return@transactionWithResult WalletResult.AlreadyClaimed
                val current = when (change.item) {
                    WalletItem.DailyXp -> q.selectDailyStatsByDate(change.date).awaitAsOneOrNull()?.xp ?: 0L
                    WalletItem.DailyRun -> bestDailyRun(change.date).toLong()
                    WalletItem.DailyLessons -> dailyLessonCount(change.date).toLong()
                    else -> q.selectDailyStatsByDate(change.date).awaitAsOneOrNull()?.review_count ?: 0L
                }
                if (current < change.target) return@transactionWithResult WalletResult.Incomplete
                db.appMetaQueries.upsertValue(key, "1")
                addDailyProgress(change.date, 0, 0, 0, change.coins)
            }
        }
        val hearts = if (change.item == WalletItem.Refill) wallet.max_hearts else wallet.hearts
        q.upsertGamification(wallet.coins + change.coins, hearts, wallet.max_hearts, wallet.daily_xp,
            wallet.daily_goal, wallet.league_tier, wallet.weekly_xp)
        WalletResult.Applied
    }

    override fun observeGamification(): Flow<GamificationProfile> =
        db.statsQueries.selectGamification().asFlow().mapToOneOrNull(Dispatchers.Default).map { it.toModel() }

    override suspend fun updateGamification(profile: GamificationProfile) {
        db.statsQueries.upsertGamification(
            coins = profile.coins.toLong(),
            hearts = profile.hearts.toLong(),
            max_hearts = profile.maxHearts.toLong(),
            daily_xp = profile.dailyXp.toLong(),
            daily_goal = profile.dailyGoal.toLong(),
            league_tier = profile.leagueTier,
            weekly_xp = profile.weeklyXp.toLong(),
        )
    }

    override fun observeSkillProfile(): Flow<SkillProfile> =
        db.statsQueries.selectSkillProfile().asFlow().mapToOneOrNull(Dispatchers.Default).map { r ->
            if (r == null) SkillProfile()
            else SkillProfile(
                listening = r.listening.toInt(),
                speaking = r.speaking.toInt(),
                reading = r.reading.toInt(),
                writing = r.writing.toInt(),
                grammar = r.grammar.toInt(),
                vocab = r.vocab.toInt(),
                updatedAt = r.updated_at,
            )
        }

    override suspend fun updateSkillProfile(profile: SkillProfile) {
        db.statsQueries.upsertSkillProfile(
            listening = profile.listening.toLong(),
            speaking = profile.speaking.toLong(),
            reading = profile.reading.toLong(),
            writing = profile.writing.toLong(),
            grammar = profile.grammar.toLong(),
            vocab = profile.vocab.toLong(),
            updated_at = profile.updatedAt,
        )
    }

    override fun observeKnownLexemes(): Flow<Map<String, LexemeStatus>> =
        db.statsQueries.selectAllKnownLexemes().asFlow().mapToList(Dispatchers.Default).map { rows ->
            rows.associate { r ->
                val status = LexemeStatus.entries.firstOrNull { it.level == r.status.toInt() } ?: LexemeStatus.NEW
                r.lemma.lowercase() to status
            }
        }

    override suspend fun setLexemeStatus(lexeme: KnownLexeme) {
        db.statsQueries.upsertKnownLexeme(
            lemma = lexeme.lemma.lowercase(),
            status = lexeme.status.level.toLong(),
            updated_at = lexeme.updatedAt,
        )
    }
}

class DatabaseSeeder(
    private val db: VajehbanDatabase,
    private val wordDs: WordLocalDataSource,
    private val leitnerDs: LeitnerLocalDataSource,
    private val bagDs: BagLocalDataSource,
    private val mistakeDs: MistakeLocalDataSource,
    private val noteDs: NoteLocalDataSource,
    private val statsDs: StatsLocalDataSource,
) {
    private val initialLeitner = listOf(
        Triple("Haus", "خانه", "das") to 1,
        Triple("Wasser", "آب", "das") to 1,
        Triple("Freund", "دوست", "der") to 1,
        Triple("Zeit", "زمان", "die") to 1,
        Triple("gehen", "رفتن", null) to 1,
        Triple("Buch", "کتاب", "das") to 2,
        Triple("Tag", "روز", "der") to 2,
        Triple("lernen", "یاد گرفتن", null) to 2,
        Triple("Arbeit", "کار", "die") to 2,
        Triple("kommen", "آمدن", null) to 3,
        Triple("sagen", "گفتن", null) to 3,
        Triple("schön", "زیبا", null) to 3,
        Triple("groß", "بزرگ", null) to 4,
        Triple("klein", "کوچک", null) to 4,
        Triple("gut", "خوب", null) to 5,
    )
    private val initialBag = listOf(
        Triple("Bibliothek", "کتابخانه", "die"),
        Triple("Reise", "سفر", "die"),
        Triple("wichtig", "مهم", null),
    )

    suspend fun seedIfNeeded(nowMillis: Long) {
        if (db.appMetaQueries.selectValue("checked_seed_links_v1").awaitAsOneOrNull() != null) return
        db.transaction {
            if (db.appMetaQueries.selectValue("initial_seed_v1").awaitAsOneOrNull() == null) {
                seedNewDatabase(nowMillis)
            } else if (db.appMetaQueries.selectValue("checked_seed_links_v1").awaitAsOneOrNull() == null) {
                restoreKnownSeedLinks()
            }
            db.appMetaQueries.upsertValue("checked_seed_links_v1", "1")
        }
    }

    // Older file-backed desktop databases could link all starter rows to id zero.
    // Only repair the exact original seed signature. Never infer a user's own destination.
    private suspend fun restoreKnownSeedLinks() {
        val stamp = db.wordQueries.brokenSeedTimestamp().awaitAsOneOrNull() ?: return
        val starter = initialLeitner.map { it.first } + initialBag
        val words = starter.mapIndexed { index, (de, fa, article) ->
            val word = wordDs.getWordById(index + 1L) ?: return
            val createdAt = if (index < initialLeitner.size) stamp - index * 1000L else stamp
            if (word.de != de || word.fa != fa || word.article != article || word.deletedAt != null ||
                word.createdAt != createdAt || word.updatedAt != stamp) return
            word
        }
        initialLeitner.forEachIndexed { index, (_, box) ->
            leitnerDs.upsertCard(starterCard(words[index].id, box, stamp))
        }
        words.drop(initialLeitner.size).forEach { bagDs.addToBag(it.id, stamp) }
        db.wordQueries.removeInvalidSeedCard()
        db.wordQueries.removeInvalidSeedBagLink()
    }

    private fun starterCard(wordId: Long, box: Int, nowMillis: Long) = LeitnerCardSnapshot(
        wordId = wordId,
        box = box,
        dueAtMillis = if (box <= 2) nowMillis - 1000L else nowMillis + box * 86_400_000L,
    )

    private suspend fun seedNewDatabase(nowMillis: Long) {
        initialLeitner.forEachIndexed { idx, (triple, box) ->
            val wordId = wordDs.upsertWord(
                Word(
                    de = triple.first,
                    fa = triple.second,
                    article = triple.third,
                    tags = listOf("پایه", "A1"),
                    createdAt = nowMillis - idx * 1000L,
                    updatedAt = nowMillis,
                )
            )
            leitnerDs.upsertCard(starterCard(wordId, box, nowMillis))
        }
        initialBag.forEach { (de, fa, article) ->
            val wordId = wordDs.upsertWord(
                Word(de = de, fa = fa, article = article, tags = listOf("کیف لغت"), createdAt = nowMillis, updatedAt = nowMillis)
            )
            bagDs.addToBag(wordId, nowMillis)
        }

        mistakeDs.recordMistake(Mistake(de = "sprechen", fa = "صحبت کردن", category = MistakeCategory.SPELLING, lastMistakeAt = nowMillis))
        mistakeDs.recordMistake(Mistake(de = "schön", fa = "زیبا", category = MistakeCategory.SPELLING, lastMistakeAt = nowMillis))

        noteDs.upsertNote(
            UserNote(
                title = "گرامر Perfekt",
                body = "برای زمان گذشته کامل: haben/sein + Partizip II. مثال: Ich habe gegessen.",
                tags = listOf("گرامر", "A2"),
                createdAt = nowMillis,
                updatedAt = nowMillis,
            )
        )
        noteDs.upsertNote(
            UserNote(
                title = "لغات سفر",
                body = "Reise (سفر)، Flughafen (فرودگاه)، Gepäck (چمدان)، Fahrkarte (بلیط)",
                tags = listOf("سفر"),
                createdAt = nowMillis - 86_400_000L,
                updatedAt = nowMillis,
            )
        )

        statsDs.updateStreak(StreakInfo(current = 12, longest = 14, freezeCount = 1))
        statsDs.updateGamification(GamificationProfile(coins = 340, hearts = 5, dailyXp = 25, dailyGoal = 50, weeklyXp = 210))
        statsDs.updateSkillProfile(SkillProfile(updatedAt = nowMillis))

        db.appMetaQueries.upsertValue("initial_seed_v1", "1")
    }
}

val databaseModule = module {
    single { VajehbanDatabase(createVajehbanDriver()) }
    single<WordLocalDataSource> { WordLocalDataSourceImpl(get()) }
    single<LeitnerLocalDataSource> { LeitnerLocalDataSourceImpl(get()) }
    single<BagLocalDataSource> { BagLocalDataSourceImpl(get(), get()) }
    single<MistakeLocalDataSource> { MistakeLocalDataSourceImpl(get()) }
    single<NoteLocalDataSource> { NoteLocalDataSourceImpl(get()) }
    single<StatsLocalDataSource> { StatsLocalDataSourceImpl(get()) }
    single { DatabaseSeeder(get(), get(), get(), get(), get(), get(), get()) }
}

private fun Streak_state?.toModel(): StreakInfo {
    val r = this
    return if (r == null) StreakInfo(current = 12, longest = 12, freezeCount = 1)
    else StreakInfo(
        current = r.current_streak.toInt(),
        longest = r.longest_streak.toInt(),
        freezeCount = r.freeze_count.toInt(),
        lastActiveDate = r.last_active_date,
    )
}

private fun Gamification_state?.toModel(): GamificationProfile {
    val r = this
    return if (r == null) GamificationProfile()
    else GamificationProfile(
        coins = r.coins.toInt(),
        hearts = r.hearts.toInt(),
        maxHearts = r.max_hearts.toInt(),
        dailyXp = r.daily_xp.toInt(),
        dailyGoal = r.daily_goal.toInt(),
        leagueTier = r.league_tier,
        weeklyXp = r.weekly_xp.toInt(),
    )
}
