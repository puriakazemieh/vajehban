package com.kazemieh.vajehban.composeapp

import com.kazemieh.vajehban.feature.lessons.ui.LessonsCatalog
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import com.kazemieh.vajehban.data.dataModule
import com.kazemieh.vajehban.domain.usecase.LoadStudyPack
import com.kazemieh.vajehban.domain.usecase.domainModule
import org.koin.dsl.koinApplication
import com.kazemieh.vajehban.common.model.StudyResourceType
import com.kazemieh.vajehban.composeapp.navigation.Screen
import com.kazemieh.vajehban.common.study.a1GrammarDrillId
import com.kazemieh.vajehban.common.study.a2GrammarDrillId
import com.kazemieh.vajehban.common.study.b1GrammarDrillId
import com.kazemieh.vajehban.common.study.b2GrammarDrillId
import com.kazemieh.vajehban.common.study.c1GrammarDrillId
import com.kazemieh.vajehban.common.study.c2GrammarDrillId
import com.kazemieh.vajehban.drill.DrillEngine
import kotlin.random.Random
import com.kazemieh.vajehban.drill.grammarPractice
import com.kazemieh.vajehban.feature.library.ui.LibraryCatalog
import kotlin.test.assertNotNull
import kotlin.test.Test
import kotlin.test.assertEquals

class ContentIdentityTest {
    @Test
    fun cafeWorkshopHasUniqueLessonsAndCompleteChoices() {
        val app = koinApplication { modules(dataModule, domainModule) }
        val pack = try { app.koin.get<LoadStudyPack>()() } finally { app.close() }
        assertEquals("de-fa.core", pack.key)
        val weekend = pack.units.single { it.id == 10101L }
        val moving = pack.units.single { it.id == 10102L }
        assertEquals(3, weekend.resources.size)
        assertEquals(3, moving.resources.size)
        val biography = pack.units.single { it.id == 10201L }
        assertEquals(3, biography.resources.size)
        val meeting = pack.units.single { it.id == 10301L }
        assertEquals(3, meeting.resources.size)
        val sources = pack.units.single { it.id == 10401L }
        val irony = pack.units.single { it.id == 10501L }
        assertEquals(3, sources.resources.size)
        assertEquals(3, irony.resources.size)
        val unitsWithResources = pack.units.filter { it.level != "A1" }
        assertEquals(26, unitsWithResources.size)
        assertEquals(true, unitsWithResources.all { it.resources.size == 3 })
        for (resource in unitsWithResources.flatMap { it.resources }) {
            val screen = when (resource.type) {
                StudyResourceType.Grammar -> Screen.GrammarDetail(resource.id)
                StudyResourceType.Reading -> Screen.ReadingDetail(resource.id)
                StudyResourceType.Listening -> Screen.PodcastDetail(resource.id)
            }
            assertNotNull(screen.libraryResource().detail)
        }
        val clinic = pack.units.single { it.id == 10104L }
        val clinicEntries = clinic.lessons.first().vocabToSave.mapNotNull { (term, _, _) ->
            OfflineDictionaryEngine.lookupExactOrInflected(term)?.entry?.takeIf { it.id in 160L..167L }
        }
        assertEquals((160L..167L).toList(), clinicEntries.map { it.id }.sorted())
        clinicEntries.forEach { entry ->
            assertEquals(2, entry.examples.size)
            assertEquals(true, OfflineDictionaryEngine.search(entry.meaningsFa.first()).any { it.entry.id == entry.id })
        }
        val vocabulary = weekend.lessons.first().vocabToSave
        assertEquals((114L..125L).toList(), vocabulary.map { (term, _, article) ->
            val entry = checkNotNull(OfflineDictionaryEngine.lookupExactOrInflected(term)).entry
            assertEquals(article, entry.article)
            assertEquals("A2", entry.cefrLevel)
            assertEquals(2, entry.examples.size)
            entry.id
        })
        val cafe = pack.units.single { it.id == 10005L }
        assertEquals((10001L..10005L).toList(), cafe.lessons.map { it.id })
        val steps = cafe.lessons.flatMap { it.steps }
        assertEquals(60, steps.size)
        assertEquals(60, steps.distinctBy { it.prompt to it.subtitle }.size)
        assertEquals(true, cafe.lessons.all { it.steps.size == 12 })
        assertEquals(true, steps.all { it.tipFa.isNotBlank() && it.options.distinct().size == 3 && it.correctIndex in it.options.indices })
        assertEquals(true, steps.mapNotNull { it.audioDe }.distinct().size >= 2)
    }

    @Test
    fun advancedLessonWordsResolveInDictionaryInBothLanguages() {
        val app = koinApplication { modules(dataModule, domainModule) }
        val pack = try { app.koin.get<LoadStudyPack>()() } finally { app.close() }
        val units = pack.units.filter { it.id in setOf(10401L, 10501L) }
        val matchedIds = units.flatMap { unit ->
            unit.lessons.first().vocabToSave.mapNotNull { (term, _, article) ->
                val entry = OfflineDictionaryEngine.lookupExactOrInflected(term)?.entry ?: return@mapNotNull null
                if (entry.id !in 126L..137L) return@mapNotNull null
                assertEquals(unit.level, entry.cefrLevel)
                assertEquals(article, entry.article)
                assertEquals(2, entry.examples.size)
                assertEquals(true, OfflineDictionaryEngine.search(entry.meaningsFa.first()).any { it.entry.id == entry.id })
                entry.id
            }
        }
        assertEquals((126L..137L).toList(), matchedIds.sorted())

        val newUnits = pack.units.filter { it.id in setOf(10402L, 10502L) }
        val newMatches = newUnits.flatMap { unit ->
            unit.lessons.first().vocabToSave.map { (term, _, article) ->
                val entry = checkNotNull(OfflineDictionaryEngine.lookupExactOrInflected(term)).entry
                assertEquals(unit.level, entry.cefrLevel)
                assertEquals(term, entry.lemma)
                assertEquals(article, entry.article)
                assertEquals(2, entry.examples.size)
                assertEquals(true, OfflineDictionaryEngine.search(entry.meaningsFa.first()).any { it.entry.id == entry.id })
                entry.id
            }
        }
        // Both units reuse the already published sense of one word.
        assertEquals(listOf(127L, 132L) + (138L..159L).toList(), newMatches.sorted())
    }

    @Test
    fun allA1GrammarTopicsHaveDedicatedBilingualPractice() {
        val a1 = LibraryCatalog.grammarTopics.filter { it.level == "A1" }
        assertEquals(30, a1.size)
        val questions = a1.flatMap { grammarPractice.getValue(a1GrammarDrillId(it.id)) }
        assertEquals(600, questions.size)
        assertEquals(600, questions.map { it.prompt }.distinct().size)
        for (topic in a1) {
            val exercise = grammarPractice.getValue(a1GrammarDrillId(topic.id))
            assertEquals(20, exercise.size)
            for (question in exercise) {
                assertEquals(3, question.options.map { it.trim().lowercase() }.distinct().size)
                val answer = question.options[question.correctIndex]
                assertEquals(question.germanKey, question.prompt.replace("…", answer))
                val prefix = question.prompt.substringBefore('…').trimEnd()
                if (prefix.isBlank() || prefix.last() in ".?!") {
                    assertEquals(true, answer.first().isUpperCase(), question.prompt)
                }
                assertEquals(true, question.persianHint.isNotBlank())
                assertEquals(true, question.explanationFa.any { it in '؀'..'ۿ' }, question.prompt)
            }
        }
    }

    @Test
    fun everyA2GrammarScreenHasTwentyNewGradableQuestions() {
        assertGrammarBank("A2", ::a2GrammarDrillId, listOf("a1-grammar-"))
    }

    @Test
    fun everyB1GrammarScreenHasTwentyNewGradableQuestions() {
        assertGrammarBank("B1", ::b1GrammarDrillId, listOf("a1-grammar-", "a2-grammar-"))
    }

    @Test
    fun everyB2GrammarScreenHasTwentyNewGradableQuestions() {
        assertGrammarBank("B2", ::b2GrammarDrillId, listOf("a1-grammar-", "a2-grammar-", "b1-grammar-"))
    }

    @Test
    fun everyC1GrammarScreenHasTwentyNewGradableQuestions() {
        assertGrammarBank("C1", ::c1GrammarDrillId, listOf("a1-grammar-", "a2-grammar-", "b1-grammar-", "b2-grammar-"))
    }

    @Test
    fun everyC2GrammarScreenHasTwentyNewGradableQuestions() {
        assertGrammarBank(
            "C2",
            ::c2GrammarDrillId,
            listOf("a1-grammar-", "a2-grammar-", "b1-grammar-", "b2-grammar-", "c1-grammar-"),
        )
    }

    private fun assertGrammarBank(level: String, drillId: (Long) -> String, earlierPrefixes: List<String>) {
        val topics = LibraryCatalog.grammarTopics.filter { it.level == level }
        assertEquals(30, topics.size)
        val earlierPrompts = grammarPractice.filterKeys { key -> earlierPrefixes.any(key::startsWith) }
            .values.flatten().map { it.prompt }.toSet()
        val prompts = mutableSetOf<String>()
        val solutions = mutableSetOf<String>()
        for (topic in topics) {
            val pool = grammarPractice.getValue(drillId(topic.id))
            assertEquals(20, pool.size, topic.title)
            val shuffled = DrillEngine.practiceSet(pool, Random(topic.id))
            assertEquals(pool.map { it.prompt }.toSet(), shuffled.map { it.prompt }.toSet())
            for (item in shuffled) {
                assertEquals(true, prompts.add(item.prompt), item.prompt)
                assertEquals(false, item.prompt in earlierPrompts, item.prompt)
                assertEquals(true, solutions.add(item.germanKey), item.germanKey)
                assertEquals(3, item.options.map { it.trim().lowercase() }.distinct().size)
                assertEquals(item.germanKey, item.prompt.replace("…", item.options[item.correctIndex]))
                assertEquals(true, item.persianHint.any { it in '؀'..'ۿ' }, item.prompt)
                assertEquals(true, item.explanationFa.any { it in '؀'..'ۿ' }, item.prompt)
            }
        }
        assertEquals(600, prompts.size)
    }

    @Test
    fun oldBookmarksStillResolveAfterCatalogExpansion() {
        val expected = listOf(
            "gehen", "Haus", "sprechen", "Arbeit", "Schmetterling", "essen",
            "Entscheidung", "Freund", "schön", "Bibliothek", "Anmeldung", "lernen",
            "Wasser", "Apfel", "Zeit", "Buch", "Tag", "kommen",
            "sagen", "groß", "klein", "gut", "Reise", "wichtig",
            "sein", "haben", "machen", "können", "müssen", "wollen",
            "verstehen", "schreiben", "lesen", "fahren", "wohnen", "kaufen",
            "trinken", "helfen", "brauchen", "bleiben", "Wohnung", "Bahnhof",
            "Flughafen", "Arzt", "Apotheke", "Schule", "Universität", "Geld",
            "Termin", "Vertrag", "Sprache", "Wort", "Frage", "Antwort",
            "Stadt", "Land", "neu", "alt", "schnell", "langsam",
            "einfach", "schwer", "richtig", "falsch", "heute", "Zug",
            "Gleis", "Bahn", "Bahnsteig", "Fahrkarte", "Fahrplan", "Haltestelle",
            "Umstieg", "Hauptbahnhof", "U-Bahn", "S-Bahn", "Bahnkarte", "Kaffee",
            "Milch", "Kuchen", "Tee", "Tasse", "Glas", "Zucker",
            "Löffel", "Gabel", "Messer", "Teller", "Brot", "Butter",
            "Käse", "Ei", "Saft", "Zitrone", "Honig", "Speisekarte",
            "Rechnung", "Trinkgeld", "Bestellung", "Tisch", "Stuhl", "Serviette",
            "Frühstück", "Suppe", "Eis", "Café",
        )
        val entries = OfflineDictionaryEngine.entries
        val byId = entries.associateBy { it.id }
        assertEquals(entries.size, byId.size)
        expected.forEachIndexed { index, lemma -> assertEquals(lemma, byId.getValue(index + 1L).lemma) }

        val lessons = LessonsCatalog.initialUnits.flatMap { it.lessons }
        val indexed = lessons.associateBy { it.id }
        assertEquals(lessons.size, indexed.size)
        val original = mapOf(
            101L to "سلام و احوال‌پرسی",
            102L to "معرفی خود و فعل sein",
            103L to "اسم‌ها و حروف تعریف (der/die/das)",
            201L to "زمان گذشته‌ی Perfekt",
            301L to "جملات پیرو با weil / dass / obwohl",
        )
        assertEquals(5, original.size)
        original.forEach { (id, title) -> assertEquals(title, indexed.getValue(id).title) }
    }
}
