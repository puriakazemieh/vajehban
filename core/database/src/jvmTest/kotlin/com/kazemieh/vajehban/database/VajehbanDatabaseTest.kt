package com.kazemieh.vajehban.database

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.common.model.WalletChange
import com.kazemieh.vajehban.common.model.WalletResult
import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.Mistake
import com.kazemieh.vajehban.common.model.MistakeCategory
import com.kazemieh.vajehban.common.model.ReviewLog
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.model.Word
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class VajehbanDatabaseTest {
    @Test fun resolvedMeaningsAndPersonalWordsStaySeparate() = runTest {
        val source = WordLocalDataSourceImpl(createInMemoryDb())
        val bank = source.upsertWord(Word(de = "Bank", fa = "بانک", sourceRef = "dict-sense:10001"))
        val bench = source.upsertWord(Word(de = "Bank", fa = "نیمکت", sourceRef = "dict-sense:10002"))
        assertEquals(null, source.findForDestination("Bank", null))
        val personal = source.upsertWord(Word(de = "Bank", fa = "شخصی"))
        assertEquals(personal, source.findForDestination("bank", null)?.id)
        assertEquals(bank, source.findForDestination("Bank", "dict-sense:10001")?.id)
        assertEquals(bench, source.findForDestination("Bank", "dict-sense:10002")?.id)
        source.softDeleteWord(bank, 100L)
        assertEquals(null, source.findForDestination("Bank", "dict-sense:10001"))
        assertEquals(bench, source.findForDestination("Bank", "dict-sense:10002")?.id)
    }

    @Test fun noteCardWritesRollbackAndDeduplicate() = runTest {
        val db = createInMemoryDb()
        val notes = NoteLocalDataSourceImpl(db)
        val id = notes.upsertNote(UserNote(title = "A", body = "B", createdAt = 1L, updatedAt = 1L))
        repeat(2) { notes.createNoteCard(id, true, 2L) { 7L } }
        notes.createNoteCard(id, false, 3L) { 8L }
        kotlin.test.assertFailsWith<IllegalStateException> {
            notes.createNoteCard(id, true, 4L) {
                notes.softDeleteNote(id, 4L)
                error("rollback")
            }
        }
        val note = notes.observeNotes().first().single()
        assertEquals(listOf(7L), note.linkedWordIds)
        assertEquals(2L, note.updatedAt)
        notes.softDeleteNote(id, 5L)
        kotlin.test.assertFailsWith<IllegalStateException> {
            notes.createNoteCard(id, true, 6L) { throw AssertionError("deleted note") }
        }
    }

    @Test fun consecutiveAnswersResetOnMissAndAtMidnightAndPayOnce() = runTest {
        val db = createInMemoryDb()
        val source = StatsLocalDataSourceImpl(db)
        val claim = WalletChange(WalletItem.DailyRun, "2026-12-29", 10, 5)
        val start = kotlinx.datetime.LocalDate.parse(claim.date)
            .atStartOfDayIn(kotlinx.datetime.TimeZone.currentSystemDefault()).toEpochMilliseconds()
        source.updateGamification(com.kazemieh.vajehban.common.model.GamificationProfile(coins = 0))
        source.addDailyProgress(claim.date, 20, 10, 9, 0)
        suspend fun log(offset: Long, answer: Long) {
            db.reviewLogQueries.insertReviewLog(1, "leitner", "DE_TO_FA", "GOOD", answer, 10, start + offset, 1, 2)
        }
        log(-1, 1)
        repeat(4) { log(0, 1) }
        log(0, 0)
        repeat(4) { log(1, 1) }
        assertEquals(4, source.bestDailyRun(claim.date))
        assertEquals(WalletResult.Incomplete, source.applyWalletChange(claim))
        log(2, 1)
        log(3, 0)
        assertEquals(5, source.bestDailyRun(claim.date))
        assertEquals(WalletResult.Applied, source.applyWalletChange(claim))
        assertEquals(WalletResult.AlreadyClaimed, source.applyWalletChange(claim))
        assertEquals(setOf(WalletItem.DailyRun), source.claimedRewards(claim.date))
        assertEquals(10, source.observeGamification().first().coins)
    }

    @Test fun distinctLessonsAreCountedOncePerLocalDay() = runTest {
        val db = createInMemoryDb()
        val source = StatsLocalDataSourceImpl(db)
        source.updateGamification(com.kazemieh.vajehban.common.model.GamificationProfile(coins = 0))
        val today = WalletChange(WalletItem.DailyLessons, "2027-01-01", 15, 2)
        repeat(2) { source.recordCompletedLesson(today.date, 10L) }
        assertEquals(1, source.dailyLessonCount(today.date))
        assertEquals(WalletResult.Incomplete, source.applyWalletChange(today))
        source.recordCompletedLesson(today.date, 11L)
        val reopened = StatsLocalDataSourceImpl(db)
        assertEquals(2, reopened.dailyLessonCount(today.date))
        assertEquals(WalletResult.Applied, reopened.applyWalletChange(today))
        assertEquals(WalletResult.AlreadyClaimed, reopened.applyWalletChange(today))
        assertEquals(WalletResult.Incomplete, reopened.applyWalletChange(today.copy(date = "2027-01-02")))
        assertEquals(0, reopened.dailyLessonCount("2027-01-02"))
        assertEquals(15, reopened.observeGamification().first().coins)
    }

    @Test
    fun rewardAndClaimAreCommittedTogetherAndSurviveReopeningTheSource() = runTest {
        val db = createInMemoryDb()
        val source = StatsLocalDataSourceImpl(db)
        source.updateGamification(com.kazemieh.vajehban.common.model.GamificationProfile(coins = 0))
        val claim = WalletChange(WalletItem.DailyXp, "2026-12-29", 20, 50)
        assertEquals(WalletResult.Incomplete, source.applyWalletChange(claim))
        source.addDailyProgress(claim.date, 50, 0, 0, 0)
        assertEquals(WalletResult.Applied, source.applyWalletChange(claim))
        assertEquals(WalletResult.AlreadyClaimed, StatsLocalDataSourceImpl(db).applyWalletChange(claim))
        assertEquals(WalletResult.Incomplete, source.applyWalletChange(claim.copy(date = "2026-12-30")))
        assertEquals(setOf(WalletItem.DailyXp), source.claimedRewards(claim.date))
        assertEquals(20, source.observeGamification().first().coins)
    }

    @Test
    fun purchasesCheckBalanceAndRefillOnlyWhenNeeded() = runTest {
        val source = StatsLocalDataSourceImpl(createInMemoryDb())
        source.updateGamification(com.kazemieh.vajehban.common.model.GamificationProfile(coins = 100, hearts = 4))
        source.updateStreak(com.kazemieh.vajehban.common.model.StreakInfo(freezeCount = 0))
        val refill = WalletChange(WalletItem.Refill, "2026-12-29", -50)
        val freeze = WalletChange(WalletItem.Freeze, refill.date, -80)
        assertEquals(WalletResult.Applied, source.applyWalletChange(refill))
        assertEquals(WalletResult.Full, source.applyWalletChange(refill))
        assertEquals(WalletResult.Insufficient, source.applyWalletChange(freeze))
        assertEquals(50, source.observeGamification().first().coins)
        assertEquals(0, source.observeStreak().first().freezeCount)
        source.updateGamification(source.observeGamification().first().copy(coins = 80))
        assertEquals(WalletResult.Applied, source.applyWalletChange(freeze))
        assertEquals(0, source.observeGamification().first().coins)
        assertEquals(1, source.observeStreak().first().freezeCount)
    }


    private fun seeder(db: VajehbanDatabase) = DatabaseSeeder(
        db, WordLocalDataSourceImpl(db), LeitnerLocalDataSourceImpl(db), BagLocalDataSourceImpl(db),
        MistakeLocalDataSourceImpl(db), NoteLocalDataSourceImpl(db), StatsLocalDataSourceImpl(db),
    )

    @Test fun fileBackedWordAndNoteIdsSurviveReopen() = runTest {
        val file = kotlin.io.path.createTempFile(suffix = ".db").toFile()
        val url = "jdbc:sqlite:${file.absolutePath}"
        try {
            val first = JdbcSqliteDriver(url)
            try {
                VajehbanDatabase.Schema.synchronous().create(first)
                val db = VajehbanDatabase(first)
                seeder(db).seedIfNeeded(1_700_000_000_000L)
                val wordId = WordLocalDataSourceImpl(db).upsertWord(Word(de = "Gleis", fa = "سکو"))
                assertEquals(19L, wordId)
                assertEquals(3L, NoteLocalDataSourceImpl(db).upsertNote(
                    UserNote(title = "Test", body = "Gleis", linkedWordIds = listOf(wordId), createdAt = 1, updatedAt = 1)))
            } finally {
                first.close()
            }
            val next = JdbcSqliteDriver(url)
            try {
                val db = VajehbanDatabase(next)
                seeder(db).seedIfNeeded(1_700_000_010_000L)
                assertEquals(15, LeitnerLocalDataSourceImpl(db).observeAllCards().first().size)
                assertEquals(3, BagLocalDataSourceImpl(db).observeBagWords().first().size)
                val note = NoteLocalDataSourceImpl(db).observeNotes().first().single { it.id == 3L }
                assertEquals(listOf(19L), note.linkedWordIds)
                assertEquals("Gleis", WordLocalDataSourceImpl(db).getWordById(19L)?.de)
            } finally {
                next.close()
            }
        } finally {
            file.delete()
        }
    }

    @Test fun onlyExactBrokenStarterLinksAreRecovered() = runTest {
        for (edited in listOf(false, true)) {
            val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
            try {
                VajehbanDatabase.Schema.synchronous().create(driver)
                val db = VajehbanDatabase(driver)
                val stamp = 1_700_000_000_000L
                seeder(db).seedIfNeeded(stamp)
                fun sql(statement: String) = driver.execute(null, statement, 0).value
                sql("DELETE FROM app_meta WHERE key = 'checked_seed_links_v1'")
                sql("DELETE FROM leitner_card WHERE word_id != 15")
                sql("UPDATE leitner_card SET word_id = 0")
                sql("DELETE FROM bag_word WHERE word_id != 18")
                sql("UPDATE bag_word SET word_id = 0")
                if (edited) sql("UPDATE word SET fa = 'ویرایش' WHERE id = 2")
                seeder(db).seedIfNeeded(stamp + 1000)
                seeder(db).seedIfNeeded(stamp + 2000)
                assertEquals(if (edited) 0 else 15, LeitnerLocalDataSourceImpl(db).observeAllCards().first().size)
                assertEquals(if (edited) 0 else 3, BagLocalDataSourceImpl(db).observeBagWords().first().size)
                assertEquals(18, WordLocalDataSourceImpl(db).observeActiveWords().first().size)
                assertEquals(if (edited) "ویرایش" else "آب", WordLocalDataSourceImpl(db).getWordById(2)?.fa)
                assertEquals(edited, db.leitnerCardQueries.selectCardByWordId(0).executeAsOneOrNull() != null)
            } finally {
                driver.close()
            }
        }
    }

    private fun createInMemoryDb(): VajehbanDatabase {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        VajehbanDatabase.Schema.synchronous().create(driver)
        return VajehbanDatabase(driver)
    }

    @Test
    fun seederPopulatesInitialWordsBagNotesAndMistakes() = runTest {
        val db = createInMemoryDb()
        val wordDs = WordLocalDataSourceImpl(db)
        val leitnerDs = LeitnerLocalDataSourceImpl(db)
        val bagDs = BagLocalDataSourceImpl(db)
        val mistakeDs = MistakeLocalDataSourceImpl(db)
        val noteDs = NoteLocalDataSourceImpl(db)
        val statsDs = StatsLocalDataSourceImpl(db)
        val seeder = DatabaseSeeder(db, wordDs, leitnerDs, bagDs, mistakeDs, noteDs, statsDs)

        seeder.seedIfNeeded(1_700_000_000_000L)
        seeder.seedIfNeeded(1_700_000_000_000L) // idempotent

        assertEquals(15, leitnerDs.observeAllCards().first().size)
        assertEquals(3, bagDs.observeBagWords().first().size)
        assertEquals(2, noteDs.observeNotes().first().size)
        assertEquals(2, mistakeDs.observeActiveMistakes().first().size)
    }

    @Test
    fun wordCrudSoftDeleteAndMistakeAutoResolveWork() = runTest {
        val db = createInMemoryDb()
        val wordDs = WordLocalDataSourceImpl(db)
        val leitnerDs = LeitnerLocalDataSourceImpl(db)
        val mistakeDs = MistakeLocalDataSourceImpl(db)

        val id = wordDs.upsertWord(
            Word(de = "Apfel", fa = "سیب", article = "der", createdAt = 100L, updatedAt = 100L)
        )
        assertNotNull(wordDs.findByGerman("apfel"))
        leitnerDs.upsertCard(LeitnerCardSnapshot(wordId = id, box = 2, dueAtMillis = 200L))
        leitnerDs.insertReviewLog(ReviewLog(wordId = id, source = "leitner", isCorrect = true, reviewedAt = 200L, fromBox = 1, toBox = 2))
        assertEquals(100, leitnerDs.observeAccuracyPercent().first())

        wordDs.softDeleteWord(id, 300L)
        assertTrue(wordDs.observeActiveWords().first().isEmpty())

        mistakeDs.recordMistake(Mistake(de = "Apfel", fa = "سیب", category = MistakeCategory.GENDER, lastMistakeAt = 400L))
        assertEquals(1, mistakeDs.observeActiveMistakes().first().size)
        mistakeDs.recordCorrectAttempt("Apfel", 500L)
        assertEquals(1, mistakeDs.observeActiveMistakes().first().size) // needs 2 consecutive
        mistakeDs.recordCorrectAttempt("Apfel", 600L)
        assertTrue(mistakeDs.observeActiveMistakes().first().isEmpty())
    }

    @Test
    fun noteCrudAndSoftDeleteWork() = runTest {
        val db = createInMemoryDb()
        val noteDs = NoteLocalDataSourceImpl(db)
        val id = noteDs.upsertNote(UserNote(title = "Dativ", body = "mit, nach, aus", createdAt = 1L, updatedAt = 1L))
        assertEquals(1, noteDs.observeNotes().first().size)
        noteDs.softDeleteNote(id, 2L)
        assertTrue(noteDs.observeNotes().first().isEmpty())
    }

    @Test
    fun dictionarySchemaSupportsUmlautInflectionAndExamples() = runTest {
        val db = createInMemoryDb()
        db.dictQueries.insertEntry(
            lemma = "gehen",
            lemma_no_umlaut = "gehen",
            pos = "verb",
            article = null,
            plural = null,
            ipa = "ˈɡeːən",
            cefr_level = "A1",
            freq_rank = 18L,
            meanings_fa_json = "[\"رفتن\"]",
            definitions_de_json = "[]",
            etymology_fa = null,
            synonyms_json = "[\"laufen\"]",
            antonyms_json = "[\"kommen\"]",
            collocations_json = "[]",
            conjugation_json = null,
            declension_json = null,
            audio_ref = null,
        )
        val gehenId = db.dictQueries.lastInsertedEntryId().executeAsOne()
        db.dictQueries.insertInflection("ging", "ging", gehenId, "Präteritum")
        db.dictQueries.insertExample(gehenId, "Ich gehe nach Hause.", "من به خانه می‌روم.", "A1", null)

        assertEquals(1L, db.dictQueries.countEntries().executeAsOne())
        val searchHits = db.dictQueries.searchEntries("رفتن", 10L).executeAsList()
        assertEquals("gehen", searchHits.first().lemma)

        val cefrHits = db.dictQueries.searchEntriesByCefr("A1", "geh", 10L).executeAsList()
        assertEquals("gehen", cefrHits.first().lemma)

        val inflectionHits = db.dictQueries.lookupByInflection("ging", 5L).executeAsList()
        assertEquals("gehen", inflectionHits.first().lemma)
        assertEquals("Präteritum", inflectionHits.first().form_tag)

        val examples = db.dictQueries.selectExamplesForEntry(gehenId).executeAsList()
        assertEquals(1, examples.size)
        assertEquals("A1", examples.first().level)
    }
}
