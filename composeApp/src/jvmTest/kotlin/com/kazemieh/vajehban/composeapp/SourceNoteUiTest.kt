package com.kazemieh.vajehban.composeapp

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.designsystem.components.NoteLinks
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SourceNoteUiTest {
    @Test fun renderEachLiveSourceOnceAndEditByIdentity() {
        val body = "Wo ist der Bahnhof?\nایستگاه کجاست؟"
        val first = UserNote(id = 1L, title = "سفر", body = body, linkedWordIds = listOf(42L))
        val second = UserNote(id = 2L, title = "قطار", body = "Fahrkarte", linkedWordIds = listOf(42L))
        val deleted = second.copy(id = 3L, title = "حذف", deletedAt = 1L)
        val word = Word(id = 42L, de = "Bahnhof", fa = "ایستگاه", sourceRef = "note:1")
        var selected: UserNote? = null
        runDesktopComposeUiTest(width = 320, height = 640) {
            setContent {
                VajehbanTheme(fontScale = 1.5f) {
                    Column { NoteLinks(word, listOf(first, second, deleted)) { selected = it } }
                }
            }
            onNodeWithText("یادداشت مبدأ").performClick()
            onAllNodesWithText("ویرایش یادداشت مبدأ", substring = true).assertCountEquals(2)
            val layout = mutableListOf<TextLayoutResult>()
            onNodeWithText("Wo ist der Bahnhof?", substring = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layout) }
            assertEquals(2, layout.first().lineCount)
            assertEquals(ResolvedTextDirection.Ltr, layout.first().getParagraphDirection(0))
            assertEquals(ResolvedTextDirection.Rtl, layout.first().getParagraphDirection(body.lastIndex))
            onNodeWithText("قطار", substring = true).performClick()
            runOnIdle { assertEquals(second, selected) }
            onNodeWithText("یادداشت مبدأ").performClick()
            onNodeWithText("Wo ist der Bahnhof?", substring = true).assertDoesNotExist()
        }
    }
}
