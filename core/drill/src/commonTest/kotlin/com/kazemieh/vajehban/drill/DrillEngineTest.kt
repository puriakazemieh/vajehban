package com.kazemieh.vajehban.drill

import com.kazemieh.vajehban.common.model.Word
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DrillEngineTest {
    @Test fun multipleHintsCanBeAppliedWithoutReindexingTheAnswer() {
        for ((input, target) in listOf(
            "Banhhofx" to "Bahnhof", "Huasx" to "Haus", "Bnhof" to "Bahnhof",
            "Stadttx" to "Stadt", "Schlißen" to "schließen", "Bisliothak" to "Bibliothek",
        )) {
            var text = input
            for (hint in spellingCorrections(input, target)) {
                val start = hint.position - 1
                val width = when (hint.issue) {
                    SpellingIssue.MISSING -> 0
                    SpellingIssue.SWAPPED -> 2
                    else -> 1
                }
                text = text.replaceRange(start, start + width, hint.expected)
            }
            assertTrue(target.equals(text, ignoreCase = true), "$input -> $text")
        }
    }

    @Test fun multipleHintsSkipDistantAndAcceptedSpellings() {
        for (input in listOf("strasse", "Straße", "", "Lampe", "x".repeat(5000))) {
            assertTrue(spellingCorrections(input, "Straße").isEmpty())
        }
        assertEquals(2, spellingCorrections("Huasx", "Haus").size)
        assertTrue(spellingCorrections("Zug", "Tag").isEmpty())
    }

    @Test
    fun spellingHintsLocateExactlyOneEditAndRespectAcceptedAnswers() {
        assertEquals(SpellingHint(SpellingIssue.MISSING, 3, "h"), spellingHint("BanHof", "Bahnhof"))
        assertEquals(SpellingHint(SpellingIssue.MISSING, 4, "s"), spellingHint("Hau", "Haus"))
        assertEquals(SpellingHint(SpellingIssue.EXTRA, 5, ""), spellingHint("Hausx", "Haus"))
        assertEquals(SpellingHint(SpellingIssue.REPLACED, 2, "ü"), spellingHint("Tur", "Tür"))
        assertEquals(SpellingHint(SpellingIssue.SWAPPED, 2, "au"), spellingHint(" Huas ", "Haus"))
        assertEquals(null, spellingHint("schoen", "Schön"))
        assertEquals(null, spellingHint("strasse", "Straße"))
        assertEquals(null, spellingHint("Zug", "Tag"))
        assertEquals(null, spellingHint("", "A"))
    }

    @Test
    fun practiceSetsPreserveAnswersAndIncludeCalendarDates() {
        val pool = with(GermanDrillPools) {
            prepositionPool + casePool + collocationPool + numbersPool + clozePool
        }
        assertTrue(GermanDrillPools.numbersPool.count { it.options.all { option -> '.' in option } } >= 3)
        with(GermanDrillPools) {
            listOf(prepositionPool, casePool, collocationPool, numbersPool, clozePool).forEach { bank ->
                assertTrue(bank.distinctBy { it.prompt }.size >= 10)
                assertTrue(bank.all { it.options.size == it.options.distinct().size && it.explanationFa.isNotBlank() })
            }
        }
        val shuffled = DrillEngine.practiceSet(pool, Random(82))
        assertEquals(pool.size, shuffled.size)
        assertTrue(shuffled.map { it.correctIndex }.distinct().size > 1)
        shuffled.forEach { item ->
            val original = pool.first { it.prompt == item.prompt && it.germanKey == item.germanKey }
            assertEquals(original.options.sorted(), item.options.sorted())
            assertEquals(original.options[original.correctIndex], item.options[item.correctIndex])
        }
    }


    @Test
    fun buildBagExamCreatesEightFourSkillQuestionsEvenWhenBagEmpty() {
        val exam = DrillEngine.buildBagExam(emptyList(), Random(42))
        assertEquals(8, exam.size)
        assertEquals(2, exam.count { it.skill == ExamSkill.TRANSLATION })
        assertEquals(2, exam.count { it.skill == ExamSkill.SPELLING })
        assertEquals(2, exam.count { it.skill == ExamSkill.LISTENING })
        assertEquals(2, exam.count { it.skill == ExamSkill.GENDER })

        exam.filter { it.skill != ExamSkill.SPELLING }.forEach { q ->
            assertTrue(q.correctIndex in q.options.indices)
        }
        exam.filter { it.skill == ExamSkill.SPELLING }.forEach { q ->
            assertTrue(!q.expectedInput.isNullOrBlank())
        }
        exam.filter { it.skill == ExamSkill.LISTENING }.forEach { q ->
            assertTrue(!q.audioText.isNullOrBlank())
        }
    }

    @Test
    fun buildBagExamIncludesUserBagWords() {
        val custom = listOf(
            Word(id = 1, de = "Schmetterling", fa = "پروانه", article = "der"),
            Word(id = 2, de = "Krankenhaus", fa = "بیمارستان", article = "das"),
        )
        repeat(30) { seed ->
            val exam = DrillEngine.buildBagExam(custom, Random(seed))
            assertEquals(8, exam.size)
            ExamSkill.entries.forEach { skill ->
                assertEquals(custom.map { it.de }.toSet(),
                    exam.filter { it.skill == skill }.map { it.germanWord }.toSet())
            }
        }
    }

    @Test
    fun smallBagsKeepPersonalWordsAndUseOnlyValidArticles() {
        val personal = Word(de = "Sonderzug", fa = "قطار", article = " DER ")
        val invalid = Word(de = "schnell", fa = "سریع", article = "unknown")
        val exam = DrillEngine.buildBagExam(listOf(personal, invalid), Random(5))
        val gender = exam.filter { it.skill == ExamSkill.GENDER }
        assertEquals(2, gender.size)
        assertTrue(gender.none { it.germanWord == invalid.de })
        val own = gender.single { it.germanWord == personal.de }
        assertEquals("der", own.options[own.correctIndex])
        exam.forEach { assertEquals(it.options.size, it.options.distinct().size) }
        val single = DrillEngine.buildBagExam(listOf(personal), Random(5))
        assertEquals(4, single.count { it.germanWord == personal.de })
    }

    @Test
    fun spellingCheckSupportsCaseAndUmlautTransliteration() {
        assertTrue(DrillEngine.isSpellingCorrect("Schön", "schön"))
        assertTrue(DrillEngine.isSpellingCorrect("schoen", "schön"))
        assertTrue(DrillEngine.isSpellingCorrect("strasse", "Straße"))
        assertFalse(DrillEngine.isSpellingCorrect("haus", "Buch"))
    }

    @Test
    fun genderAndImageDrillsGenerateValidItems() {
        val gender = DrillEngine.buildGenderDrill(6, Random(1))
        assertEquals(6, gender.size)
        assertTrue(gender.all { it.options == listOf("der", "die", "das") })

        val full = DrillEngine.buildImageMatchDrill(100, Random(3))
        assertEquals(12, full.map { it.germanKey }.distinct().size)
        assertTrue(full.all { it.options.distinct().size == 3 && it.options[it.correctIndex].substringAfter(" ") == it.germanKey })
        assertEquals("die Sonne", full.single { it.germanKey == "Sonne" }.run { options[correctIndex] })
        val images = DrillEngine.buildImageMatchDrill(5, Random(2))
        assertEquals(5, images.size)
        assertTrue(images.all { it.correctIndex in it.options.indices })
    }
}
