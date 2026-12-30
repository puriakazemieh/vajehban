package com.kazemieh.vajehban.composeapp

import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import com.kazemieh.vajehban.audio.GermanTts
import com.kazemieh.vajehban.composeapp.navigation.MainTab
import com.kazemieh.vajehban.composeapp.navigation.Screen
import com.kazemieh.vajehban.preferences.ThemeMode
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.skia.Image
import org.koin.core.context.GlobalContext
import java.io.File
import java.sql.DriverManager
import kotlin.test.assertEquals
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class NavigationUiTest {
    @Test
    fun shortcutsAndOverlaysInBothThemes() {
        val home = File(System.getProperty("user.home"))
        check(home.name == "app-home") { "Use the Gradle jvmTest task with an isolated home" }
        initKoin()
        val prefs = VajehbanPreferences(com.russhwolf.settings.MapSettings())
        GlobalContext.get().declare(prefs, allowOverride = true)
        assertTrue(GlobalContext.get().get<VajehbanPreferences>() === prefs)
        val spoken = java.util.concurrent.CopyOnWriteArrayList<String>()
        GlobalContext.get().declare<GermanTts>(object : GermanTts {
            override fun speak(text: String, speed: Float) { spoken.add(text) }
            override fun stop() = Unit
        }, allowOverride = true)
        val screens = Channel<Screen>(Channel.BUFFERED)
        val incoming = screens.receiveAsFlow()
        runDesktopComposeUiTest(width = 390, height = 844, testTimeout = 90.seconds) {
            val rows = "der Bahnhof,ایستگاه قطار\nder Zug,قطار\ndas Gleis,خط راه‌آهن"
            setContent { App(incomingScreens = incoming, onPickWords = { it(rows) }) }
            fun tab(tab: MainTab) = onNodeWithTag("main-tab-${tab.name}")
            fun snapshot(name: String) {
                waitForIdle()
                val file = File(home, "$name.png")
                Image.makeFromBitmap(captureToImage().asSkiaBitmap()).use { image ->
                    file.writeBytes(checkNotNull(image.encodeToData()).use { it.bytes })
                }
            }
            fun awaitText(value: String) {
                waitUntil(timeoutMillis = 8000) {
                    onAllNodesWithText(value, substring = true).fetchSemanticsNodes().isNotEmpty()
                }
            }
            fun escape() = onRoot().performKeyInput { pressKey(Key.Escape) }
            for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
                runOnIdle { prefs.update { it.copy(themeMode = theme) } }
                tab(MainTab.HOME).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)
                val shortcuts = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five)
                MainTab.entries.forEachIndexed { index, target ->
                    onRoot().performKeyInput {
                        keyDown(Key.AltLeft)
                        pressKey(shortcuts[index])
                        keyUp(Key.AltLeft)
                    }
                    tab(target).assertIsSelected().assertIsFocused().assertIsDisplayed()
                    MainTab.entries.filterNot { it == target }.forEach { tab(it).assertIsNotSelected() }
                    if (target == MainTab.DICTIONARY) {
                        onNode(hasSetTextAction()).performTextReplacement("Bahn")
                        awaitText("der Bahnhof")
                    }
                    snapshot("$theme-$target")
                }
                assertTrue(screens.trySend(Screen.QuickWord("die U-Bahn")).isSuccess)
                waitUntil(timeoutMillis = 5000) { onAllNodesWithText("U-Bahn").fetchSemanticsNodes().isNotEmpty() }
                tab(MainTab.DICTIONARY).assertDoesNotExist()
                onAllNodes(hasSetTextAction()).assertCountEquals(2)
                snapshot("$theme-quick")
                onNodeWithText("مترو").performClick()
                onRoot().performKeyInput { pressKey(Key.Escape) }
                tab(MainTab.DICTIONARY).assertIsSelected()
                onNode(hasSetTextAction()).assertTextContains("Bahn", substring = true)
                onAllNodesWithText("der Bahnhof", substring = true).onFirst().performClick()
                awaitText("der Zug")
                tab(MainTab.DICTIONARY).assertDoesNotExist()
                snapshot("$theme-meaning")
                onNodeWithContentDescription("گزینه‌های واژه").performClick()
                onNodeWithText("معنی در بافت").performClick()
                onNodeWithText("معنی در بافت").assertIsDisplayed()
                escape()
                awaitText("der Zug")
                onNodeWithText("der Zug", substring = true).performScrollTo().performClick()
                awaitText("der Zug")
                onNodeWithText("der Zug", substring = true).assertIsDisplayed()
                escape()
                awaitText("der Bahnhof")
                escape()
                onNode(hasSetTextAction()).assertTextContains("Bahn", substring = true)
                tab(MainTab.HOME).performClick()
                assertTrue(screens.trySend(Screen.LeitnerHome).isSuccess)
                awaitText("۱۵ واژه")
                onNodeWithText("۹ واژه").assertIsDisplayed()
                snapshot("$theme-leitner")
                escape()
                assertTrue(screens.trySend(Screen.ReviewSession()).isSuccess)
                awaitText("نمایش معنی")
                snapshot("$theme-front")
                onNodeWithText("نمایش معنی").performClick()
                awaitText("یادم نبود")
                onNodeWithText("Das Haus ist groß und hell.", substring = true).assertIsDisplayed()
                snapshot("$theme-back")
                escape()
                assertTrue(screens.trySend(Screen.WordBag).isSuccess)
                awaitText("۳ واژه")
                snapshot("$theme-bag")
                onNodeWithText("همهٔ واژه‌ها").performClick()
                onNodeWithText("wichtig", substring = true).performScrollTo().assertIsDisplayed()
                onNodeWithText("نمایش کمتر").performScrollTo().performClick()
                onNodeWithText("wichtig", substring = true).assertDoesNotExist()
                escape()
                tab(MainTab.HOME).assertIsSelected()
            }
            fun captureThemes(name: String) {
                for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
                    runOnIdle { prefs.update { it.copy(themeMode = theme) } }
                    snapshot("$theme-$name")
                }
            }
            fun visibleText(value: String) = onAllNodesWithText(value, substring = true).fetchSemanticsNodes().isNotEmpty()
            val words = mapOf("Bibliothek" to "کتابخانه", "Reise" to "سفر", "wichtig" to "مهم")
            val radio = SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.Role, androidx.compose.ui.semantics.Role.RadioButton,
            )
            fun choose(text: String) = onNode(radio and hasText(text, substring = true)).performScrollTo().performClick()
            assertTrue(screens.trySend(Screen.BagExam).isSuccess)
            awaitText("معنی واژه چیست؟")
            repeat(8) { index ->
                val check = onNodeWithText("بررسی")
                check.assertIsNotEnabled()
                when (index) {
                    0, 1 -> {
                        val answer = words.entries.single { visibleText(it.key) }.value
                        if (index == 0) onAllNodes(radio and !hasText(answer)).onFirst().performScrollTo().performClick()
                        else choose(answer)
                    }
                    2, 3 -> {
                        val word = words.entries.single { visibleText(it.value) }.key
                        onNode(hasSetTextAction()).performTextReplacement(if (index == 2) word.dropLast(1) else word)
                    }
                    4, 5 -> {
                        waitUntil(timeoutMillis = 5000) { spoken.size >= index - 3 }
                        if (index == 4) captureThemes("listen")
                        choose(spoken.last())
                    }
                    else -> choose("die")
                }
                check.assertIsEnabled().performClick()
                val next = if (index == 7) "دیدن نتیجه" else "سؤال بعدی"
                awaitText(next)
                when (index) {
                    0 -> captureThemes("translation")
                    2 -> captureThemes("spelling")
                    6 -> captureThemes("gender")
                }
                onNodeWithText(next).performClick()
            }
            awaitText("دقت ۷۵٪")
            assertEquals(2, spoken.size)
            captureThemes("result")
            onNodeWithText("مرور اشتباهات").performClick()
            awaitText("۲ واژه برای تمرین")
            captureThemes("mistakes")
            onNodeWithText("تمرین دوباره").assertIsEnabled().performClick()
            awaitText("معنی واژه چیست؟")
            choose(words.entries.single { visibleText(it.key) }.value)
            onNodeWithText("بررسی").performClick()
            onNodeWithText("سؤال بعدی").performClick()
            onNode(hasSetTextAction()).performTextReplacement(words.entries.single { visibleText(it.value) }.key)
            onNodeWithText("بررسی").performClick()
            onNodeWithText("دیدن نتیجه").performClick()
            awaitText("دقت ۱۰۰٪")
            escape()
            tab(MainTab.HOME).assertIsSelected()
            // Deliberately fail the second row of a real SQLite import in the isolated test home.
            val database = File(home, ".vajehban/vajehban_user.db")
            check(database.isFile)
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    val sample = "Donaudampfschifffahrtsgesellschaftskapitän"
                    val example = "Er steht am Bahnhof. ".repeat(24).trim()
                    assertTrue(screens.trySend(Screen.AddWord()).isSuccess)
                    awaitText("ذخیره واژه")
                    val fields = onAllNodes(hasSetTextAction())
                    fields.assertCountEquals(3)
                    onNodeWithText("ذخیره واژه").assertIsNotEnabled()
                    fields[0].performTextReplacement("der $sample")
                    fields[1].performTextReplacement("ناخدای کشتی")
                    fields[2].performTextReplacement(example)
                    for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
                        runOnIdle { prefs.update { it.copy(themeMode = theme) } }
                        fields[0].assertTextContains(sample, substring = true).performScrollTo()
                        fields[2].assertTextContains(example)
                        snapshot("$theme-manual")
                        onNodeWithText("دسته‌ای").performClick()
                        onNode(hasSetTextAction()).performTextReplacement(rows + "\ninvalid")
                        onNodeWithText("ذخیره ۳ واژه").assertIsNotEnabled()
                        onNodeWithText("انتخاب فایل CSV یا TSV").performClick()
                        onNodeWithText("ذخیره ۳ واژه").assertIsEnabled()
                        snapshot("$theme-bulk")
                        onNodeWithText("تک‌واژه").performClick()
                        fields[2].assertTextContains(example)
                    }
                    onNodeWithText("ذخیره واژه").performClick()
                    waitUntil(timeoutMillis = 8000) { onAllNodesWithTag("main-tab-HOME").fetchSemanticsNodes().isNotEmpty() }
                    sql.executeQuery("SELECT article,example_de FROM word JOIN leitner_card ON word.id=word_id WHERE de='$sample'").use {
                        assertTrue(it.next())
                        assertEquals("der", it.getString(1))
                        assertEquals(example, it.getString(2))
                    }
                    sql.execute("CREATE TRIGGER test_abort BEFORE INSERT ON word WHEN NEW.de='Zug' BEGIN SELECT RAISE(ABORT, 'test'); END")
                    assertTrue(screens.trySend(Screen.AddWord()).isSuccess)
                    awaitText("دسته‌ای")
                    onNodeWithText("دسته‌ای").performClick()
                    onNode(hasSetTextAction()).assertTextContains(rows)
                    onNodeWithText("ذخیره ۳ واژه").performClick()
                    snapshot("partial")
                    awaitText("فقط موارد باقی‌مانده")
                    onNode(hasSetTextAction()).assertTextContains(rows.substringAfter('\n'))
                    sql.execute("DROP TRIGGER test_abort")
                    onNodeWithText("ذخیره ۲ واژه").performClick()
                    waitUntil(timeoutMillis = 8000) { onAllNodesWithTag("main-tab-HOME").fetchSemanticsNodes().isNotEmpty() }
                    sql.executeQuery("SELECT COUNT(*),COUNT(DISTINCT de) FROM word JOIN leitner_card ON word.id=word_id WHERE de IN ('Bahnhof','Zug','Gleis')").use {
                        assertTrue(it.next())
                        assertEquals(3, it.getInt(1))
                        assertEquals(3, it.getInt(2))
                    }
                }
            }
        }
    }
}
