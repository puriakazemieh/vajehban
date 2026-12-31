package com.kazemieh.vajehban.storage

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class BookTextTest {
    private fun book(body: String): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { out ->
            fun add(name: String, value: String) {
                out.putNextEntry(ZipEntry(name))
                out.write(value.encodeToByteArray())
                out.closeEntry()
            }
            add("mimetype", "application/epub+zip")
            add("META-INF/container.xml", """<container><rootfile full-path="Buch/text.opf"/></container>""")
            add("Buch/text.opf", """<package><manifest>
                <item id="a" href="a.xhtml"/><item id="b" href="b%202.xhtml"/></manifest>
                <spine><itemref idref="b"/><itemref idref="a"/></spine></package>""")
            add("Buch/a.xhtml", body)
            add("Buch/b 2.xhtml", """<!DOCTYPE html><html><head><title>Skip</title></head>
                 <body><h1>Kapitel 1</h1><script>Skip</script><p>Der <b>Zug</b> fährt.</p></body></html>""")
        }
        return bytes.toByteArray()
    }

    @Test fun followsReadingOrderAndPreservesGerman() {
        val bytes = book("<html><body><p>Öl &amp; Käse</p></body></html>")
        assertEquals("Kapitel 1\nDer Zug fährt.\nÖl & Käse", readBookText(bytes.inputStream()))
        assertEquals("Grün\nÖl", readBookText("\uFEFFGrün\r\nÖl".byteInputStream()))
    }

    @Test fun invalidDocumentsDoNotYieldPartialImports() {
        assertFails { readBookText(book("<html>").inputStream()) }
        assertFails { readBookText(book("<!DOCTYPE html SYSTEM 'file:///missing'><html/>").inputStream()) }
        assertFails { readBookText("%PDF-1.4".byteInputStream()) }
        assertFails { readBookText(ByteArray(8 * 1024 * 1024 + 1).inputStream()) }
    }
}
