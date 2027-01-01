package com.kazemieh.vajehban.composeapp

import com.kazemieh.vajehban.feature.lessons.ui.LessonsCatalog
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import kotlin.test.Test
import kotlin.test.assertEquals

class ContentIdentityTest {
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
