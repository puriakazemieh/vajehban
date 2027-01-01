package com.kazemieh.vajehban.feature.library.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class LibraryFilterTest {
    @Test
    fun chaptersAreOptionalAndLongSectionsRemainBounded() {
        val input = listOf("Vorwort", "Kapitel 1: Berlin", "ein Kapitel 2", "TEIL II", "3. Kapitel").map { it to "" }
        assertEquals(1, readerSections(input).size)
        val pages = readerSections(input, true)
        assertEquals(4, pages.size)
        assertEquals(readerSections(input).flatten(), pages.flatten())
        assertEquals(listOf(80, 1), readerSections(listOf(List(81) { "Wort" }.joinToString(" ") to ""), true).map { it.size })
        assertEquals("B1", personalLevel(personalTags("B1", true)))
        assertTrue(personalTags(null, true) != personalTags(null))
    }

    @Test
    fun publishedChaptersKeepEveryBilingualParagraphInOrder() {
        val story = LibraryCatalog.stories.single { it.id == 12202L }
        assertEquals(mapOf("A1" to 2, "A2" to 2, "B1" to 2, "B2" to 2, "C1" to 2, "C2" to 2),
            chapterReadings.groupingBy { it.level }.eachCount())
        assertTrue(chapterReadings.all { reading ->
            reading.chapterCount == 3 && reading.paragraphs.size == 6 &&
                reading.paragraphs.all { (de, fa) -> de.isNotBlank() && fa.isNotBlank() }
        })
        assertEquals(3, story.chapterCount)
        assertEquals(listOf(0..1, 2..3, 4..5), (0 until story.chapterCount).map(story::chapterRange))
        assertTrue(story.paragraphs.all { it.first.isNotBlank() && it.second.isNotBlank() })
        assertTrue(story.matches("B1", "Fluchtwege"))
        assertTrue(story.matches("B1", "خروج اضطراری"))
    }

    @Test
    fun repetitionRequiresBothEndpointsInTheCurrentPassage() {
        val item = LibraryCatalog.audioItems.first { it.lines.size >= 3 }
        val off = LibraryState(selectedAudio = item, currentLine = 1)
        assertEquals(off, off.markListeningEnd(2))
        val active = off.copy(loopAbActive = true)
        assertEquals(active, active.markListeningEnd(0))
        assertEquals(active, active.markListeningEnd(item.lines.size))
        assertEquals(2, active.markListeningEnd(2).endLine)
    }

    @Test
    fun readingPreservesPunctuationButIndexesOnlyWords() {
        val paragraph = "  „Schön!“\tE-Mail\nStraße…  —  123  geht’s\u00a0weiter."
        assertEquals(listOf("„Schön!“", "E-Mail", "Straße…", "—", "123", "geht’s", "weiter."),
            paragraph.readingTokens().toList())
        assertEquals(listOf("Schön", "E-Mail", "Straße", "geht’s", "weiter"),
            paragraph.readingTokens().mapNotNull { it.readingTerm() }.toList())
    }

    @Test
    fun localizedSearchSupportsVisibleLabelsPersianFormsAndGermanAlternatives() {
        val article = GrammarTopicUi(1, "A1", "Artikel", "", emptyList(), "gender")
        assertTrue(article.matches("A1", "اسم ها", "حرف تعریف اسم‌ها"))
        assertFalse(article.matches("A2", "اسمها", "حرف تعریف اسم‌ها"))
        val story = ReadingStoryUi(2, "A2", "Grüße", "یک کتاب", listOf("Straße" to "کتاب‌خانه"))
        assertTrue(story.matches(null, "gruesse"))
        assertTrue(story.matches("A2", "STRASSE"))
        assertTrue(story.matches(null, "يِك كتاب"))
        assertTrue(story.matches(null, "کتاب خانه"))
        assertFalse(story.matches("A1", "straße"))
        assertTrue(LibraryCatalog.audioItems.first { it.id == 4L }.matches(null, "ايستگاه", "در ایستگاه"))
    }

    @Test
    fun onlyOpenAnImportIfItsFormIsStillCurrent() {
        val form = LibraryState(activeCategory = LibraryCategory.IMPORT, importBodyDe = "Guten Tag")
        assertTrue(form.canOpenSavedImport(form))
        assertFalse(form.copy(importLevel = "A1").canOpenSavedImport(form))
        assertFalse(form.copy(activeCategory = null).canOpenSavedImport(form))
        val reader = form.copy(activeCategory = LibraryCategory.READING, showImportBox = true)
        assertTrue(reader.canOpenSavedImport(reader))
        assertFalse(reader.copy(showImportBox = false).canOpenSavedImport(reader))
    }

    @Test
    fun personalTagsPreserveLegacyTextsAndRejectUnknownLevels() {
        val legacy = listOf("vajehban:reader:v2")
        assertEquals(legacy, personalTags(null))
        assertEquals(legacy, personalTags("A7"))
        assertEquals("", personalLevel(legacy))
        assertEquals("", personalLevel(legacy + "B1"))
        personalLevels.forEach { level ->
            assertEquals(level, personalLevel(personalTags(level)))
        }
    }

    @Test
    fun spokenLessonsHaveSearchablePromptsAndStableIds() {
        val audio = LibraryCatalog.audioItems
        assertEquals((1L..6L) + (13001L..13020L) + (13101L..13112L) + (13201L..13205L) +
            (13208L..13213L) + (13301L..13311L) + (13401L..13411L) + (13501L..13511L) +
            (13601L..13608L) + (13701L..13709L) + (13801L..13809L) + (13901L..13909L) + (13921L..13929L),
            audio.map { it.id }.sorted())
        assertTrue(a1Listening.all { it.lines.size == 4 && it.lines.all { pair -> pair.second.isNotBlank() } })
        val call = audio.single { it.matches("A1", "پشت تلفن", "") }
        assertTrue(call.passage(0, 3, false).contains("Klein"))
        assertEquals((1L..6L).toList(), LibraryCatalog.videos.filter { it.timedClip == null }.map { it.id }.sorted())
        assertTrue(audio.all { item -> item.lines.any { it.first.contains(item.lyricsBlankWord, true) } })
        val room = audio.single { it.id == 5L }
        assertTrue(room.matches("A2", "frühstück", ""))
        val authored = audio.filter { it.artistOrSource == "واژه‌بان · TTS" }
        assertEquals(listOf("A1", "A2", "B1", "B2", "C1", "C2").associateWith { 20 },
            authored.groupingBy { it.level }.eachCount())
        assertEquals(44, listeningSupplement.size)
        assertTrue(listeningSupplement.all { it.lines.size == 4 && it.lines.all { pair -> pair.second.isNotBlank() } })
        assertTrue(room.matches(null, "صبحانه", ""))
        assertTrue(room.matches(null, "رزرو", ""))
        assertFalse(room.matches("B1", "رزرو", ""))
        assertEquals(setOf(4L, 13014L), audio.filter { it.matches(null, "در ایستگاه", "در ایستگاه") }.map { it.id }.toSet())
        assertEquals(5L, LibraryCatalog.videos.single { it.matches("B1", "Kunden") }.id)
    }

    @Test
    fun animatedDialoguesHaveStableIdsAndSearchableBilingualCues() {
        val videos = LibraryCatalog.videos.filter { it.timedClip != null }
        val levels = listOf("A1", "A2", "B1", "B2", "C1", "C2")
        levels.forEachIndexed { index, level ->
            val group = videos.filter { it.level == level }
            assertEquals((1L..4L).map { 20_100L + index * 100 + it }, group.map { it.id }.sorted())
            group.forEach { video ->
                val clip = checkNotNull(video.timedClip)
                assertEquals(4, clip.cueDurationsMs.size)
                assertEquals(4, video.subtitles.size)
                assertTrue(video.subtitles.all { (de, fa) -> de.isNotBlank() && fa.isNotBlank() })
            }
        }
        assertEquals(96, videos.flatMap { it.subtitles }.toSet().size)
        val practices = videos.map { checkNotNull(it.timedClip?.practice) }
        assertEquals(24, practices.distinctBy { it.prompt }.size)
        assertEquals(mapOf(0 to 8, 1 to 8, 2 to 8), practices.groupingBy { it.correctIndex }.eachCount())
        assertEquals(20201L, videos.single { it.matches("A2", "gelben Regenschirm") }.id)
        assertEquals(20201L, videos.single { it.matches("A2", "چتر زرد") }.id)
    }

    @Test
    fun clipPlaybackClampsSeeksAndRejectsTicksFromAnEarlierPlay() {
        val clip = TimedClip(ClipScene.CAFE, listOf(4000L, 5500L))
        assertEquals(0, clip.cueAt(3999))
        assertEquals(1, clip.cueAt(4000))
        assertEquals(1, clip.cueAt(clip.durationMs))
        val started = ClipPlayback().toggle(clip)
        val second = started.advance(clip, started.generation, clip.startOf(1))
        assertEquals(4000L, second.positionMs)
        val paused = second.seek(clip, -1)
        assertFalse(paused.playing)
        assertEquals(0L, paused.positionMs)
        val restarted = paused.toggle(clip)
        assertEquals(restarted, restarted.advance(clip, started.generation, 7000))
        val finished = restarted.advance(clip, restarted.generation, 10_000)
        assertFalse(finished.playing)
        assertEquals(9500L, finished.positionMs)
        assertEquals(0L, finished.toggle(clip).positionMs)
    }

    @Test
    fun passagePreservesPunctuationAndRespectsLoopBounds() {
        val item = LibraryCatalog.audioItems.first().copy(lines = listOf("A?" to "", "B!" to "", "C." to ""))
        assertEquals("B! C.", item.passage(1, null, false))
        assertEquals("A? B! A? B!", item.passage(0, 1, true))
        assertEquals("C. C.", item.passage(2, 8, true))
        assertEquals("", item.passage(-1, null, false))
    }

    @Test
    fun grammarAndReadingCatalogsPreserveIdsAndSearch() {
        val topics = LibraryCatalog.grammarTopics
        assertEquals(14205L, topics.single { it.matches("B1", "um Erfahrung zu sammeln", "") }.id)
        assertEquals(14206L, topics.single { it.matches("B1", "Trotzdem möchte ich die Sache", "") }.id)
        assertEquals(12205L, LibraryCatalog.stories.single { it.matches("B1", "einer Minute erklären") }.id)
        assertEquals(12206L, LibraryCatalog.stories.single { it.matches("B1", "den Freitag separat besprechen") }.id)
        assertEquals(13204L, LibraryCatalog.audioItems.single { it.matches("B1", "wie man Anfragen schnell beantwortet", "") }.id)
        assertEquals(13205L, LibraryCatalog.audioItems.single { it.matches("B1", "Freitag besprechen wir extra", "") }.id)
        assertEquals(14109L, topics.single { it.matches("A2", "so bequem wie meine alten Schuhe", "") }.id)
        assertEquals(14110L, topics.single { it.matches("A2", "weil ihr Zug von diesem Gleis abfährt", "") }.id)
        assertEquals(12107L, LibraryCatalog.stories.single { it.matches("A2", "fast so warm wie die rote") }.id)
        assertEquals(12108L, LibraryCatalog.stories.single { it.matches("A2", "Ich komme über Brühl") }.id)
        assertEquals(13107L, LibraryCatalog.audioItems.single { it.matches("A2", "hat kürzere Ärmel", "") }.id)
        assertEquals(13108L, LibraryCatalog.audioItems.single { it.matches("A2", "vor dem Ausgang an der Bahnhofstraße", "") }.id)
        assertEquals(14108L, topics.single { it.matches("A2", "meine Versichertenkarte mitbringen soll", "") }.id)
        assertEquals(12106L, LibraryCatalog.stories.single { it.matches("A2", "Mittwoch um acht Uhr") }.id)
        assertEquals(13106L, LibraryCatalog.audioItems.single { it.matches("A2", "Donnerstag um elf Uhr", "") }.id)
        assertEquals(14107L, topics.single { it.matches("A2", "Ich zeige ihn Ihnen", "") }.id)
        assertEquals(12502L, LibraryCatalog.stories.single { it.matches("C2", "Informationsbroschüre") }.id)
        assertEquals(13303L, LibraryCatalog.audioItems.single { it.matches("B2", "Die Etiketten sind gedruckt", "") }.id)
        assertEquals(14401L, topics.single { it.matches("C1", "Prüfung sei abgeschlossen", "") }.id)
        assertEquals(12501L, LibraryCatalog.stories.single { it.matches("C2", "Kerzen brannten") }.id)
        assertEquals(13501L, LibraryCatalog.audioItems.single { it.matches("C2", "Bei dem Andrang", "") }.id)
        assertEquals(14301L, topics.single { it.matches("B2", "Den Vorschlag prüfen", "") }.id)
        assertEquals(12301L, LibraryCatalog.stories.single { it.matches("B2", "bis Mittwochmittag") }.id)
        assertEquals(13301L, LibraryCatalog.audioItems.single { it.matches("B2", "verlässliche Schätzung", "") }.id)
        assertEquals(14202L, topics.single { it.matches("B1", "mein erstes Zeugnis", "") }.id)
        assertEquals(12201L, LibraryCatalog.stories.single { it.matches("B1", "sechzehn war") }.id)
        assertEquals(13202L, LibraryCatalog.audioItems.single { it.matches("B1", "feste Lernzeiten", "") }.id)
        assertEquals(14106L, topics.single { it.matches("A2", "Leiter hinter die Kommode", "") }.id)
        assertEquals(12102L, LibraryCatalog.stories.single { it.matches("A2", "sechs Kartons") }.id)
        assertEquals(13104L, LibraryCatalog.audioItems.single { it.matches("A2", "oberen Schublade", "") }.id)
        assertEquals(14102L, topics.single { it.matches("A2", "Ufer gelaufen", "") }.id)
        assertEquals(12101L, LibraryCatalog.stories.single { it.matches("A2", "Frühstück eingepackt") }.id)
        assertEquals(13102L, LibraryCatalog.audioItems.single { it.matches("A2", "Brücke war gesperrt", "") }.id)
        assertEquals(180, topics.map { it.id }.distinct().size)
        assertEquals(30, topics.count { it.level == "A1" })
        assertEquals(30, topics.count { it.level == "B1" })
        assertEquals(30, topics.count { it.level == "B2" })
        assertEquals(30, topics.count { it.level == "C1" })
        assertEquals(30, topics.count { it.level == "C2" })
        assertEquals(88, a1Grammar.flatMap { it.examples }.distinctBy { it.first }.size)
        assertTrue(a1Grammar.all { topic ->
            topic.examples.size == 4 && topic.examples.all { it.second.isNotBlank() }
        })
        assertEquals(14014L, topics.single { it.matches("A1", "mit deinem Bruder", "") }.id)
        assertEquals(LibraryCatalog.foundations, topics.take(4).map { it.id })
        assertEquals("separable", topics.single { it.id == 7L }.relatedDrillId)
        assertEquals("pluralForm", topics.single { it.id == 9L }.relatedDrillId)
        assertTrue(topics.all { it.studyMinutes() > 0 })
        val stories = LibraryCatalog.stories
        assertEquals((1L..6L).toList() + (12001L..12012L).toList() +
            (12101L..12112L).toList() + (12201L..12206L).toList() + (12209L..12214L).toList() + (12301L..12312L).toList() +
            (12401L..12412L).toList() + (12501L..12512L).toList(), stories.map { it.id }.sorted())
        assertTrue(a1Readings.all { it.paragraphs.size == 5 && it.paragraphs.all { pair -> pair.second.isNotBlank() } })
        assertEquals(12009L, stories.single { it.matches("A1", "Schlüssel steckt") }.id)
        val train = stories.single { it.matches("A2", "Gleis drei") }
        assertEquals(5L, train.id)
        assertTrue(localWords(train.paragraphs).any { it.lemma == "Fahrkarte" })
        val quoted = listOf("„Fahrkarte!“\tFahrkarte… 123 — " to "")
        assertEquals(2, train.copy(paragraphs = quoted).wordCount())
        assertEquals(listOf("Fahrkarte"), localWords(quoted).map { it.lemma })
        assertEquals(2, train.copy(paragraphs = listOf(" Der   Zug! –  " to "قطار")).wordCount())
    }

    @Test
    fun longImportKeepsEveryTokenAcrossSections() {
        val tokens = (1..161).map { "Wort$it" }
        val sections = readerSections(listOf(tokens.joinToString("  ") to "", "  " to ""))
        assertEquals(listOf(80, 80, 1), sections.map { it.size })
        assertEquals(tokens, sections.flatten())
        assertTrue(readerSections(emptyList()).isEmpty())
    }

    @Test
    fun videoSearchIncludesBothSubtitleLanguagesAndLevel() {
        val cafe = LibraryCatalog.videos.single { it.id == 3L }
        assertTrue(cafe.matches("A1", "zitrone"))
        assertTrue(cafe.matches(null, "لیمو"))
        assertFalse(cafe.matches("B1", "لیمو"))
    }

    @Test
    fun combineReadingLevelAndBodyInEitherLanguage() {
        val story = ReadingStoryUi(1, "A1", "Berlin", "برلین", listOf("Das Haus" to "خانه"))
        assertTrue(story.matches(null, "خانه"))
        assertTrue(story.matches("A1", "haus"))
        assertFalse(story.matches("A2", "haus"))
        assertFalse(story.matches("A1", "Hamburg"))
    }

    @Test
    fun grammarExamplesAreSearchable() {
        val topic = GrammarTopicUi(1, "A1", "Artikel", "", listOf("der Mann" to "مرد"), "gender")
        assertTrue(topic.matches("A1", "mann"))
        assertTrue(topic.matches(null, "مرد"))
        assertFalse(topic.matches("B1", "مرد"))
    }

    @Test
    fun wordPracticeDeduplicatesAndSkipsUnknownTokens() {
        val words = localWords(listOf("groß. groß! zzzzxxxyy" to ""))
        assertEquals(listOf("groß"), words.map { it.lemma })
    }
}
