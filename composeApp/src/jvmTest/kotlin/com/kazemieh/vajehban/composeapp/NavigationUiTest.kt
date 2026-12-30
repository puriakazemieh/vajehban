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
        val prefs = GlobalContext.get().get<VajehbanPreferences>()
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
                tab(MainTab.HOME).performClick()
                tab(MainTab.HOME).assertIsSelected()
            }
        }
    }
}
