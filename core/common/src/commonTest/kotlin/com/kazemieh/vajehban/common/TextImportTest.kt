package com.kazemieh.vajehban.common

import kotlin.test.*

class TextImportTest {
    @Test fun multilingualTextAndLineEndings() {
        assertEquals("Tür\tدر\nStraße\tخیابان\n", decodeTextImport("\uFEFFTür\tدر\r\nStraße\tخیابان\r".encodeToByteArray()))
    }

    @Test fun limitIsMeasuredInBytes() {
        val valid = "Ö".repeat(MAX_TEXT_IMPORT_BYTES / 2).encodeToByteArray()
        assertEquals(MAX_TEXT_IMPORT_BYTES / 2, decodeTextImport(valid).length)
        assertFailsWith<IllegalArgumentException> { decodeTextImport(valid + 1.toByte()) }
    }

    @Test fun invalidFilesNeverReturnPartialText() {
        for (text in listOf("\uFEFF", " \t", "abc\u0000xyz", "a\r".repeat(10000))) {
            assertFailsWith<IllegalArgumentException> { decodeTextImport(text.encodeToByteArray()) }
        }
        assertFails { decodeTextImport(byteArrayOf(65, -61)) }
    }
}
