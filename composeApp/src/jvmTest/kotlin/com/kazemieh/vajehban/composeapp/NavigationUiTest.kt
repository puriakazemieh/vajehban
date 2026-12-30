package com.kazemieh.vajehban.composeapp

import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import com.kazemieh.vajehban.composeapp.navigation.MainTab
import com.kazemieh.vajehban.composeapp.navigation.Screen
import com.kazemieh.vajehban.preferences.ThemeMode
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.skia.Image
import org.koin.core.context.GlobalContext
import java.io.File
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
        val screens = Channel<Screen>(Channel.BUFFERED)
        val incoming = screens.receiveAsFlow()
        runDesktopComposeUiTest(width = 390, height = 844, testTimeout = 90.seconds) {
            setContent { App(incomingScreens = incoming) }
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
        }
    }
}
