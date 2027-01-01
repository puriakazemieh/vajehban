package com.kazemieh.vajehban.composeapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.kazemieh.vajehban.audio.GermanTts
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.domain.repository.StudyPackUpdates
import com.kazemieh.vajehban.domain.usecase.LoadStudyPack
import com.kazemieh.vajehban.data.studyPackUpdateModule
import com.kazemieh.vajehban.feature.wordbag.ui.WordBagViewModel
import com.kazemieh.vajehban.feature.exam.ui.BagExamViewModel
import com.kazemieh.vajehban.common.model.BagWordItem
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.study.a1GrammarDrillId
import com.kazemieh.vajehban.common.study.a2GrammarDrillId
import com.kazemieh.vajehban.common.study.b1GrammarDrillId
import com.kazemieh.vajehban.common.study.b2GrammarDrillId
import com.kazemieh.vajehban.common.study.c1GrammarDrillId
import com.kazemieh.vajehban.common.study.c2GrammarDrillId
import com.kazemieh.vajehban.designsystem.components.isolateLtr
import com.kazemieh.vajehban.drill.grammarPractice
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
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
import com.kazemieh.vajehban.audio.VoiceRecorder
import com.kazemieh.vajehban.audio.RecordedClip
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class NavigationUiTest {
    private var releaseHost: StudyReleaseFixture? = null

    @AfterTest
    fun stopReleaseHost() { releaseHost?.close() }

    @Test
    fun shortcutsAndOverlaysInBothThemes() {
        val home = File(System.getProperty("user.home"))
        check(home.name == "app-home") { "Use the Gradle jvmTest task with an isolated home" }
        val release = StudyReleaseFixture().also { releaseHost = it }
        val updateModule = checkNotNull(studyPackUpdateModule(File(home, "study-packs"), release.url, release.publisherKey, 1))
        initKoin(studyPackUpdates = updateModule)
        val bundledPack = GlobalContext.get().get<LoadStudyPack>()()
        val updates = GlobalContext.get().get<StudyPackUpdates>()
        val prefs = VajehbanPreferences(com.russhwolf.settings.MapSettings())
        GlobalContext.get().declare(prefs, allowOverride = true)
        assertTrue(GlobalContext.get().get<VajehbanPreferences>() === prefs)
        val storedCards = GlobalContext.get().get<LeitnerRepository>()
        val failNextQueue = java.util.concurrent.atomic.AtomicBoolean(false)
        GlobalContext.get().declare<LeitnerRepository>(object : LeitnerRepository by storedCards {
            override fun observeAllCards() = if (failNextQueue.getAndSet(false)) {
                kotlinx.coroutines.flow.flow<Nothing> { throw java.io.IOException("Simulated queue read failure") }
            } else storedCards.observeAllCards()
        }, allowOverride = true)
        // Isolate the failure to the bag screen. Home and the exam keep observing the database.
        val storedBag = GlobalContext.get().get<WordBagRepository>()
        val failInitialBag = java.util.concurrent.atomic.AtomicBoolean(true)
        val longExam = kotlinx.coroutines.flow.MutableStateFlow(false)
        val compounds = listOf(
            "Donaudampfschifffahrtsgesellschaftskapitän" to "ناخدای شرکت کشتی‌رانی بخار رود دانوب",
            "Kraftfahrzeughaftpflichtversicherung" to "بیمهٔ مسئولیت مدنی وسایل نقلیهٔ موتوری",
        )
        val longWords = compounds.mapIndexed { index, (de, fa) ->
            BagWordItem(Word(id = 9000L + index, de = de, fa = fa,
                article = if (index == 0) "der" else "die"), 0L)
        }
        val examSource = object : WordBagRepository by storedBag {
            override fun observeBagWords() = if (longExam.value) kotlinx.coroutines.flow.flowOf(longWords)
                else storedBag.observeBagWords()
        }
        val bagSource = object : WordBagRepository by storedBag {
            override fun observeBagWords() = if (failInitialBag.getAndSet(false)) {
                kotlinx.coroutines.flow.flow<Nothing> { throw java.io.IOException("Simulated bag read failure") }
            } else kotlinx.coroutines.flow.combine(storedBag.observeBagWords(), longExam) { words, testing ->
                if (testing) longWords else words
            }
        }
        GlobalContext.get().loadModules(listOf(module {
            viewModel { BagExamViewModel(examSource, get(), get(), get()) }
            viewModel { WordBagViewModel(bagSource) }
        }), allowOverride = true)
        val spoken = java.util.concurrent.CopyOnWriteArrayList<String>()
        val playbackErrors = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        GlobalContext.get().declare<GermanTts>(object : GermanTts {
            override val failures = playbackErrors
            override fun speak(text: String, speed: Float) { spoken.add(text) }
            override fun stop() = Unit
        }, allowOverride = true)
        val microphone = java.util.concurrent.atomic.AtomicBoolean(false)
        val recorder = object : VoiceRecorder {
            override val isSupported = true
            @Volatile var active = false
            @Volatile var limit = 0
            @Volatile var plays = 0
            override fun startRecording(maxSeconds: Int): Boolean {
                check(!active)
                limit = maxSeconds
                active = true
                return true
            }
            override fun stopRecording(): RecordedClip {
                check(active)
                active = false
                return RecordedClip("test", 2300L, List(36) { (it % 7) / 7f })
            }
            override fun discard() { active = false }
            override fun playClip(clip: RecordedClip) {
                check(!active && clip.id == "test")
                plays++
            }
        }
        GlobalContext.get().declare<VoiceRecorder>(recorder, allowOverride = true)
        val screens = Channel<Screen>(Channel.BUFFERED)
        val incoming = screens.receiveAsFlow()
        val viewport = System.getProperty("vajehban.viewport", "reference")
        val (width, height) = when (viewport) {
            "reference", "largeText" -> 390 to 844
            "compact" -> 320 to 640
            "wide" -> 1024 to 900
            else -> error("Unknown test viewport: $viewport")
        }
        val normalScale = if (viewport == "largeText") 1.5f else 1f
        prefs.update { it.copy(fontScale = normalScale) }
        runDesktopComposeUiTest(width = width, height = height, testTimeout = 360.seconds) {
            val rows = "der Bahnhof,ایستگاه قطار\nder Zug,قطار\ndas Gleis,خط راه‌آهن"
            val narrow = androidx.compose.runtime.mutableStateOf(false)
            setContent {
                val bounds = if (narrow.value) androidx.compose.ui.Modifier.size(320.dp, 640.dp)
                    else androidx.compose.ui.Modifier.fillMaxSize()
                androidx.compose.foundation.layout.Box(bounds) {
                    App(
                        incomingScreens = incoming,
                        prepareMicrophone = { microphone.get() },
                        onPickWords = { it(rows) },
                        onPickBook = { it(rows) },
                        onPickScan = { it("Der Zug fährt nach Berlin.") },
                    )
                }
            }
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
                        onNode(hasSetTextAction()).performImeAction()
                        onNode(hasSetTextAction()).assertIsNotFocused()
                        onNodeWithContentDescription("پخش تلفظ die Bahnkarte").assertExists()
                    }
                    snapshot("$theme-$target")
                    if (target == MainTab.HOME) {
                        onNodeWithContentDescription("پخش تلفظ").performScrollTo().performClick()
                        waitUntil(timeoutMillis = 5000) { spoken.isNotEmpty() }
                        assertTrue(spoken.single().isNotBlank())
                        spoken.clear()
                        assertTrue(playbackErrors.tryEmit(Unit))
                        val message = "پخش تلفظ انجام نشد. صدای آلمانی دستگاه را بررسی کن."
                        waitUntil(timeoutMillis = 5000) { onAllNodesWithText(message).fetchSemanticsNodes().isNotEmpty() }
                        onNodeWithText(message).assertIsDisplayed()
                        snapshot("$theme-speechFailure")
                        waitUntil(timeoutMillis = 6000) { onAllNodesWithText(message).fetchSemanticsNodes().isEmpty() }
                    }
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
                snapshot("$theme-context")
                escape()
                awaitText("der Zug")
                onNodeWithText("der Zug", substring = true).performScrollTo().performClick()
                awaitText("der Zug")
                onNodeWithText("der Zug", substring = true).assertIsDisplayed()
                escape()
                awaitText("der Bahnhof")
                escape()
                onNode(hasSetTextAction()).assertTextContains("Bahn", substring = true)
                onNodeWithText("همهٔ واژه‌ها").performScrollTo().performClick()
                onNodeWithText("die U-Bahn", substring = true).performScrollTo().assertIsDisplayed()
                onNodeWithText("نمایش کمتر").performScrollTo().performClick()
                onNodeWithText("die U-Bahn", substring = true).assertDoesNotExist()
                onNodeWithText("جست‌وجوهای اخیر").performScrollTo().assertIsDisplayed()
                onNodeWithText("آلمانی به فارسی").performScrollTo().performClick()
                onNodeWithText("A1").performScrollTo().performClick()
                onNodeWithContentDescription("پخش تلفظ die Bahnkarte").assertDoesNotExist()
                onNodeWithText("آلمانی به فارسی").performScrollTo().performClick()
                onNodeWithText("A1", substring = true).assertExists()
                snapshot("$theme-levelFilter")
                onNodeWithText("آلمانی به فارسی").performScrollTo().performClick()
                onNodeWithText("همه").performScrollTo().performClick()
                onNodeWithText("آلمانی به فارسی").performScrollTo().performClick()
                onNodeWithContentDescription("پخش تلفظ die Bahnkarte").assertExists()
                onNode(hasSetTextAction()).performScrollTo().performTextReplacement("Hauptbahnhof")
                awaitText("واژه‌های مرکب")
                snapshot("$theme-compound")
                onNode(hasSetTextAction()).performTextReplacement("fahren")
                val verb = hasText("رانندگی کردن", substring = true)
                waitUntil(timeoutMillis = 6000) { onAllNodes(verb).fetchSemanticsNodes().isNotEmpty() }
                onAllNodes(verb).onFirst().performScrollTo().performClick()
                onNodeWithContentDescription("گزینه‌های واژه").performClick()
                onNodeWithText("صرف فعل").performClick()
                awaitText("fährst")
                snapshot("$theme-verb")
                onNodeWithText("Perfekt", substring = true).performClick()
                awaitText("bist gefahren")
                onNodeWithText("تمرین این مبحث").performClick()
                awaitText("صرف فعل با فاعل")
                snapshot("$theme-formQuiz")
                for (form in listOf("bin", "bist", "ist", "sind", "seid", "sind")) {
                    onNodeWithText("بعدی").assertIsNotEnabled()
                    onNodeWithText("\u2066$form gefahren\u2069").performScrollTo().performClick()
                    onNodeWithText("بعدی").assertIsEnabled().performClick()
                }
                awaitText("۶ پاسخ درست از ۶ سؤال")
                snapshot("$theme-formDone")
                escape()
                awaitText("bist gefahren")
                escape()
                escape()
                tab(MainTab.HOME).performClick()
                assertTrue(screens.trySend(Screen.LeitnerHome).isSuccess)
                awaitText("۱۵ واژه")
                onNodeWithText("۹ واژه").assertIsDisplayed()
                for (box in 1..5) {
                    onNodeWithContentDescription("جعبه ${"۰۱۲۳۴۵"[box]}").performScrollTo().assertIsDisplayed()
                }
                onNodeWithText("۹ واژه").performScrollTo()
                snapshot("$theme-leitner")
                onNodeWithContentDescription("گزینه‌های جعبه").performClick()
                val scheduler = GlobalContext.get().get<com.kazemieh.vajehban.leitner.LeitnerScheduler>()
                val sample = com.kazemieh.vajehban.common.model.LeitnerCardSnapshot(wordId = 1)
                val intervals = scheduler.previewIntervals(sample)
                onNodeWithText("موتور تکرار فاصله‌دار").performScrollTo().performClick()
                awaitText("زمان‌بندی هوشمند FSRS")
                assertTrue(scheduler.previewIntervals(sample) != intervals)
                snapshot("$theme-adaptiveBoxes")
                onNodeWithText("موتور تکرار فاصله‌دار").performScrollTo().performClick()
                awaitText("لایتنر کلاسیک پنج جعبه‌ای")
                assertEquals(intervals, scheduler.previewIntervals(sample))
                onNodeWithContentDescription("گزینه‌های جعبه").performClick()
                mainClock.advanceTimeBy(3000)
                escape()
                failNextQueue.set(true)
                onNodeWithText("مرور لایتنر").performScrollTo().performClick()
                awaitText("بارگذاری کارت‌ها ممکن نشد")
                onNodeWithText("نمایش معنی").assertDoesNotExist()
                snapshot("$theme-loadError")
                onNodeWithText("تلاش دوباره").assertIsDisplayed().performClick()
                awaitText("نمایش معنی")
                onNodeWithText("۱ از ۹").assertIsDisplayed()
                val progress = hasProgressBarRangeInfo(androidx.compose.ui.semantics.ProgressBarRangeInfo(1f / 9, 0f..1f))
                onNode(progress).assertIsDisplayed()
                mainClock.advanceTimeBy(350)
                snapshot("$theme-front")
                onNodeWithText("نمایش معنی").performClick()
                awaitText("یادم نبود")
                onNodeWithText("Das Haus ist groß und hell.", substring = true).assertIsDisplayed()
                onNode(progress).assertIsDisplayed()
                snapshot("$theme-back")
                // Fail after writing the card, log and daily progress, in this test's private SQLite file.
                val dbFile = File(home, ".vajehban/vajehban_user.db")
                check(dbFile.isFile)
                DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}").use { db ->
                    db.createStatement().use { sql ->
                        fun persisted() = listOf("leitner_card", "review_log", "daily_stats", "gamification_state",
                            "streak_state", "mistake").map { table ->
                            sql.executeQuery("SELECT * FROM $table ORDER BY rowid").use { rows ->
                                buildList {
                                    while (rows.next()) add((1..rows.metaData.columnCount).map { rows.getString(it) })
                                }
                            }
                        }
                        val before = persisted()
                        onNodeWithText("Das Haus ist groß und hell.", substring = true).performClick()
                        awaitText("نمایش معنی")
                        runOnIdle {
                            narrow.value = true
                            prefs.update { it.copy(fontScale = 1.5f) }
                        }
                        onNodeWithText("نمایش معنی").performClick()
                        awaitText("یادم نبود")
                        mainClock.advanceTimeBy(1000)
                        onNodeWithText("خانه", useUnmergedTree = true).assertIsDisplayed()
                        snapshot("$theme-smallReviewAnswer")
                        onNodeWithText("Das Haus ist groß und hell.", substring = true, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
                        runOnIdle {
                            narrow.value = false
                            prefs.update { it.copy(fontScale = normalScale) }
                        }
                        onNodeWithText("یادم نبود").assertIsDisplayed()
                        assertEquals(before, persisted())
                        sql.execute("CREATE TRIGGER fail_grade BEFORE INSERT ON gamification_state BEGIN SELECT RAISE(ABORT, 'test'); END")
                        try {
                            onNodeWithText("یادم نبود").performClick()
                            awaitText("بارگذاری دوبارهٔ جلسه")
                            assertEquals(before, persisted())
                            snapshot("$theme-gradeError")
                        } finally {
                            sql.execute("DROP TRIGGER fail_grade")
                        }
                        onNodeWithText("بارگذاری دوبارهٔ جلسه").performClick()
                        awaitText("نمایش معنی")
                        onNodeWithText("۱ از ۹").assertIsDisplayed()
                        assertEquals(before, persisted())
                    }
                }
                escape()
                assertTrue(screens.trySend(Screen.WordBag).isSuccess)
                if (theme == ThemeMode.Light) {
                    awaitText("کیف لغت بارگذاری نشد")
                    for (mode in listOf(ThemeMode.Dark, ThemeMode.Light)) {
                        runOnIdle { prefs.update { it.copy(themeMode = mode) } }
                        onNodeWithText("کیف خالی").assertDoesNotExist()
                        onNodeWithText("تلاش دوباره").assertIsDisplayed()
                        snapshot("$mode-bagLoadError")
                    }
                    onNodeWithText("تلاش دوباره").performClick()
                }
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
                    if (name == "appearance") {
                        val mode = onNodeWithText(if (theme == ThemeMode.Light) "روشن" else "تیره")
                        mode.performClick().assertIsSelected()
                    }
                    if (name == "emptyBag" || name == "placementDone") mainClock.advanceTimeBy(2800)
                    snapshot("$theme-$name")
                }
            }
            fun smallPreview(name: String, button: String) {
                runOnIdle {
                    narrow.value = true
                    prefs.update { it.copy(fontScale = 1.5f) }
                }
                onNodeWithText(button).assertIsDisplayed()
                captureThemes(name)
                runOnIdle {
                    narrow.value = false
                    prefs.update { it.copy(fontScale = normalScale) }
                }
                onNodeWithText(button).assertIsDisplayed()
            }
            fun visibleText(value: String) = onAllNodesWithText(value, substring = true).fetchSemanticsNodes().isNotEmpty()
            val words = mapOf("Bibliothek" to "کتابخانه", "Reise" to "سفر", "wichtig" to "مهم")
            val radio = SemanticsMatcher.expectValue(
                SemanticsProperties.Role, androidx.compose.ui.semantics.Role.RadioButton,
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
                        onNode(hasSetTextAction()).performTextReplacement(if (index == 2) "xx" + word.drop(2) else word)
                    }
                    4, 5 -> {
                        waitUntil(timeoutMillis = 5000) { spoken.size >= index - 3 }
                        if (index == 4) captureThemes("listen")
                        choose(spoken.last())
                    }
                    else -> choose("die")
                }
                check.assertIsEnabled()
                if (index == 2) onNode(hasSetTextAction()).performImeAction() else check.performClick()
                val next = if (index == 7) "دیدن نتیجه" else "سؤال بعدی"
                awaitText(next)
                when (index) {
                    0 -> {
                        captureThemes("translation")
                        smallPreview("smallTranslation", next)
                    }
                    2 -> {
                        onAllNodesWithText("حرف شمارهٔ", substring = true, useUnmergedTree = true).assertCountEquals(2)
                        captureThemes("spelling")
                        smallPreview("smallSpelling", next)
                    }
                    6 -> {
                        captureThemes("gender")
                        smallPreview("smallGender", next)
                    }
                }
                onNodeWithText(next).performClick()
            }
            awaitText("دقت ۷۵٪")
            assertEquals(2, spoken.size)
            captureThemes("result")
            onNodeWithText("مرور اشتباهات").performClick()
            awaitText("۲ واژه برای تمرین")
            onAllNodesWithText("حرف شمارهٔ", substring = true, useUnmergedTree = true).assertCountEquals(2)
            captureThemes("mistakes")
            onNodeWithText("تمرین دوباره").assertIsEnabled().performClick()
            awaitText("معنی واژه چیست؟")
            choose(words.entries.single { visibleText(it.key) }.value)
            onNodeWithText("بررسی").performClick()
            onNodeWithText("سؤال بعدی").performClick()
            escape()
            tab(MainTab.HOME).assertIsSelected()
            assertTrue(screens.trySend(Screen.BagExam).isSuccess)
            awaitText("ادامهٔ تمرین اشتباهات")
            captureThemes("resumeCorrection")
            onNodeWithText("ادامهٔ تمرین اشتباهات").performScrollTo().performClick()
            awaitText("به آلمانی بنویس")
            onNodeWithText("۲ از ۲").assertIsDisplayed()
            onNode(hasSetTextAction()).performTextReplacement(words.entries.single { visibleText(it.value) }.key)
            onNodeWithText("بررسی").performClick()
            onNodeWithText("دیدن نتیجه").performClick()
            awaitText("دقت ۱۰۰٪")
            escape()
            tab(MainTab.HOME).assertIsSelected()
            fun open(screen: Screen, title: String) {
                assertTrue(screens.trySend(screen).isSuccess)
                awaitText(title)
                tab(MainTab.HOME).assertDoesNotExist()
            }
            fun returnHome() {
                escape()
                tab(MainTab.HOME).assertIsSelected()
            }
            open(Screen.PracticeHub, "تمرین سریع")
            captureThemes("hub")
            onNodeWithContentDescription("همه").performClick()
            val item = SemanticsMatcher("practice item") {
                it.config.getOrNull(SemanticsProperties.TestTag)
                    ?.startsWith("practice-item-") == true
            }
            onAllNodes(item).assertCountEquals(36)
            val ids = onAllNodes(item).fetchSemanticsNodes().map {
                it.config[SemanticsProperties.TestTag].removePrefix("practice-item-")
            }.toSet()
            assertEquals(36, ids.size)
            for (id in ids) {
                onNodeWithTag("practice-item-$id").performScrollTo().performClick()
                if (id in setOf("reverse", "night", "audioOnly")) {
                    onAllNodes(item).assertCountEquals(0)
                    onNodeWithContentDescription("بازگشت").assertExists()
                } else {
                    waitUntil("opening $id", timeoutMillis = 5000) {
                        onAllNodesWithTag("active-drill-$id").fetchSemanticsNodes().isNotEmpty()
                    }
                    onNodeWithTag("active-drill-$id").assertIsDisplayed()
                    if (id in setOf("prep", "cases", "collocations", "numbers", "imageMatch", "cloze",
                            "listenArrange", "sentenceDaily", "situations")) captureThemes(id)
                }
                escape()
                onAllNodes(item).assertCountEquals(36)
            }
            onNodeWithContentDescription("محبوب").performClick()
            onNodeWithTag("practice-item-sentenceBuild").performScrollTo().performClick()
            awaitText("بررسی جمله")
            onNodeWithText("بررسی جمله").assertIsNotEnabled()
            onNodeWithTag("sentence-slot-0").performClick()
            onNodeWithTag("sentence-slot-1").performClick()
            captureThemes("arrange")
            smallPreview("smallArrange", "بررسی جمله")
            onNodeWithTag("sentence-slot-0").assertIsNotEnabled()
            escape()
            awaitText("تمرین سریع")
            returnHome()
            listOf("pronun" to "تلفظ", "shadow" to "سایه‌خوانی", "listeningCard" to "کارت شنیداری").forEach { (id, title) ->
                open(Screen.Drill(id), title)
                val requests = spoken.size
                onNodeWithContentDescription("پخش نمونه").performScrollTo().performClick()
                waitUntil(timeoutMillis = 5000) { spoken.size > requests }
                captureThemes(id)
                if (id == "listeningCard") {
                    repeat(10) { index ->
                        if (index > 0) {
                            val previous = spoken.size
                            onNodeWithContentDescription("پخش نمونه").performScrollTo().performClick()
                            waitUntil(timeoutMillis = 5000) { spoken.size > previous }
                        }
                        val word = spoken.last()
                        val answer = onNodeWithText(com.kazemieh.vajehban.designsystem.components.isolateLtr(word))
                        answer.assertDoesNotExist()
                        onNodeWithText("نمایش پاسخ").performClick()
                        answer.performScrollTo().assertIsDisplayed()
                        if (index == 0) captureThemes("listeningRevealed")
                        onNodeWithText("بعدی").performClick()
                    }
                    awaitText("تمرین تمام شد")
                    onNodeWithText("تلاش دوباره").performScrollTo().performClick()
                    onNodeWithText("نمایش پاسخ").assertIsDisplayed()
                } else {
                    assertEquals("Wo ist der Bahnhof?", spoken.last())
                    microphone.set(false)
                    onNodeWithText("شروع ضبط").performClick()
                    awaitText("ضبط نشد")
                    onNodeWithText("ضبط نشد", substring = true).assertIsDisplayed()
                    onNodeWithText("شروع ضبط").assertIsDisplayed()
                    assertTrue(!recorder.active)
                    microphone.set(true)
                    onNodeWithText("شروع ضبط").performClick()
                    awaitText("توقف ضبط")
                    assertTrue(recorder.active)
                    assertEquals(30, recorder.limit)
                    onNodeWithContentDescription("پخش نمونه").assertIsNotEnabled()
                    captureThemes(id + "Active")
                    onNodeWithText("توقف ضبط").performClick()
                    awaitText("پخش صدای من")
                    captureThemes(id + "Replay")
                    val before = recorder.plays
                    onNodeWithText("پخش صدای من").performScrollTo().performClick()
                    assertEquals(before + 1, recorder.plays)
                    val phrases = com.kazemieh.vajehban.feature.practice.ui.PracticeCatalog.shadowingSentences
                    for ((phrase, translation) in phrases.drop(1)) {
                        onNodeWithText("جملهٔ بعدی").performScrollTo().performClick()
                        onNodeWithText("پخش صدای من").assertDoesNotExist()
                        val previous = spoken.size
                        onNodeWithContentDescription("پخش نمونه").performScrollTo().performClick()
                        waitUntil(timeoutMillis = 5000) { spoken.size > previous }
                        assertEquals(phrase, spoken.last())
                        onNodeWithContentDescription("نمایش ترجمه").performClick()
                        onNodeWithText(translation).performScrollTo().assertIsDisplayed()
                    }
                    onNodeWithText("جملهٔ بعدی").performScrollTo().performClick()
                    awaitText("تمرین تمام شد")
                    onNodeWithText("تلاش دوباره").performScrollTo().performClick()
                    onNodeWithText("شروع ضبط").performClick()
                    awaitText("توقف ضبط")
                }
                returnHome()
                waitUntil(timeoutMillis = 5000) { !recorder.active }
            }
            open(Screen.Drill("sprint"), "رد کردن")
            captureThemes("sprint")
            repeat(6) { onNodeWithText("رد کردن").performClick() }
            awaitText("تمرین تمام شد")
            onNodeWithText("۰ پاسخ درست از ۶ سؤال").assertExists()
            onNodeWithText("تمرین دوباره").performScrollTo().performClick()
            onNodeWithText("رد کردن").assertIsEnabled()
            returnHome()
            open(Screen.Drill("memory"), "بازی حافظه")
            fun pressEnter(node: SemanticsNodeInteraction) {
                node.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)
                node.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
            }
            pressEnter(onNodeWithContentDescription("کارت ۱"))
            captureThemes("memoryFirstFlip")
            onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "کارت رو شده")).assertExists()
            onAllNodes(isSelected()).assertCountEquals(1)
            onNodeWithContentDescription("کارت ۱").assertDoesNotExist()
            onNodeWithText("شروع دوباره").performClick()
            onNodeWithContentDescription("کارت ۱").assertExists()
            // Learn the shuffled board exclusively from revealed faces, as a player would.
            val board = onAllNodes(isSelectable() and hasClickAction()).assertCountEquals(12)
            val faces = mutableMapOf<String, Int>()
            fun flip(index: Int) = board[index].performScrollTo().performClick()
            val matchedCards = onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "جفت شده"))
            fun captureFirstPair() {
                if (matchedCards.fetchSemanticsNodes().size == 2) captureThemes("memory")
            }
            for (first in 0 until 12 step 2) {
                flip(first)
                flip(first + 1)
                if (onAllNodesWithText("تمرین تمام شد").fetchSemanticsNodes().isNotEmpty()) break
                val cards = board.fetchSemanticsNodes()
                for (index in first..first + 1) {
                    val label = cards[index].config[SemanticsProperties.Text].single().text
                    faces[label] = index
                }
                waitUntil(timeoutMillis = 5000) {
                    board.fetchSemanticsNodes().any { !it.config.contains(SemanticsProperties.Disabled) }
                }
                if (cards[first].config.getOrNull(SemanticsProperties.StateDescription) == "جفت شده") captureFirstPair()
            }
            for (word in com.kazemieh.vajehban.drill.GermanDrillPools.practicePool) {
                val german = faces[com.kazemieh.vajehban.designsystem.components.isolateLtr(word.de)] ?: continue
                val persian = faces[word.fa] ?: continue
                if (onAllNodesWithText("تمرین تمام شد").fetchSemanticsNodes().isNotEmpty()) break
                if (board[german].fetchSemanticsNode().config[SemanticsProperties.Selected].not()) {
                    flip(german)
                    flip(persian)
                    captureFirstPair()
                }
            }
            awaitText("تمرین تمام شد")
            onNodeWithText("۶ پاسخ درست از ۶ سؤال").assertExists()
            onNodeWithText("تمرین دوباره").performScrollTo().performClick()
            onAllNodes(isSelected()).assertCountEquals(0)
            onNodeWithContentDescription("کارت ۱۲").assertExists()
            returnHome()
            open(Screen.Drill("match"), "تطبیق واژه‌ها")
            val choices = onAllNodes(isSelectable() and hasClickAction()).assertCountEquals(12)
            pressEnter(choices.onFirst())
            captureThemes("matchSelected")
            onAllNodes(isSelected()).assertCountEquals(1)
            pressEnter(onNode(isSelected()))
            onAllNodes(isSelected()).assertCountEquals(0)
            pressEnter(choices[1])
            onAllNodes(isSelected()).assertCountEquals(1)
            pressEnter(onNode(isSelected()))
            val pairs = com.kazemieh.vajehban.drill.GermanDrillPools.practicePool.filter {
                onAllNodesWithText(it.fa).fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals(6, pairs.size)
            pairs.forEachIndexed { index, item ->
                val german = onNodeWithText(com.kazemieh.vajehban.designsystem.components.isolateLtr(item.de))
                val persian = onNodeWithText(item.fa)
                val order = if (index % 2 == 0) listOf(german, persian) else listOf(persian, german)
                order.forEach { it.performScrollTo().performClick() }
                if (index == 0) {
                    onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "جفت شده")).assertCountEquals(2)
                    captureThemes("match")
                }
            }
            awaitText("تمرین تمام شد")
            onNodeWithText("۶ پاسخ درست از ۶ سؤال").assertExists()
            onNodeWithText("۶ حرکت", substring = true).assertExists()
            onNodeWithText("تمرین دوباره").performScrollTo().performClick()
            onAllNodes(isSelected()).assertCountEquals(0)
            returnHome()
            open(Screen.Drill("dictation"), "آنچه می‌شنوی بنویس")
            val before = spoken.size
            onNodeWithText("پخش با سرعت کمتر").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > before }
            val answer = onNode(hasSetTextAction())
            answer.performTextReplacement("Bxxr")
            answer.performTextInputSelection(androidx.compose.ui.text.TextRange(1, 3))
            onNodeWithText("ü", substring = true).performClick()
            answer.assertTextContains("Bür")
            answer.performTextReplacement(spoken.last())
            captureThemes("dictation")
            answer.performImeAction()
            onNodeWithText("درست بود").performScrollTo().assertIsDisplayed()
            onNodeWithText("بعدی").assertIsDisplayed().performClick()
            repeat(5) { index ->
                val plays = spoken.size
                onNodeWithText("پخش با سرعت کمتر").performScrollTo().performClick()
                waitUntil(timeoutMillis = 5000) { spoken.size > plays }
                val expected = spoken.last()
                onNodeWithText("بررسی پاسخ").assertIsNotEnabled()
                answer.performScrollTo().performTextReplacement(if (index == 0) "xxx" else expected)
                onNodeWithText("بررسی پاسخ").performClick()
                if (index == 0) {
                    onNodeWithText("پاسخ درست").performScrollTo().assertIsDisplayed()
                    onNodeWithText(com.kazemieh.vajehban.designsystem.components.isolateLtr(expected)).performScrollTo().assertIsDisplayed()
                    captureThemes("dictationFeedback")
                }
                onNodeWithText("بعدی").performClick()
            }
            awaitText("تمرین تمام شد")
            onNodeWithText("۵ پاسخ درست از ۶ سؤال").assertExists()
            returnHome()
            open(Screen.WordBag, "حالت‌های مطالعه")
            onNodeWithText("مطالعه").performClick()
            onNodeWithText("برگرداندن کارت").performClick()
            captureThemes("study")
            val studyRequests = spoken.size
            onNodeWithContentDescription("پخش تلفظ").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > studyRequests }
            assertEquals("die Bibliothek", spoken.last())
            smallPreview("smallStudy", "برگرداندن کارت")
            onNodeWithText("کتابخانه").assertIsDisplayed()
            repeat(2) { onNodeWithText("بعدی").performClick() }
            onNodeWithText("پایان مطالعه").performClick()
            awaitText("حالت‌های مطالعه")
            returnHome()
            open(Screen.WordOfDay, "واژه روز")
            awaitText("افزودن به کیف لغت")
            captureThemes("daily")
            val dailyRequests = spoken.size
            onNodeWithContentDescription("پخش تلفظ").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > dailyRequests }
            onNodeWithText("افزودن به کیف لغت").performClick()
            awaitText("به کیف لغت اضافه شد")
            onNodeWithText("به کیف لغت اضافه شد").assertIsNotEnabled()
            captureThemes("dailySaved")
            returnHome()
            open(Screen.Families, "تمرین این خانواده")
            captureThemes("families")
            val familyRequests = spoken.size
            onNodeWithContentDescription("die Fahrt", substring = true).performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > familyRequests }
            assertEquals("die Fahrt", spoken.last())
            val familyDb = File(home, ".vajehban/vajehban_user.db")
            check(familyDb.isFile)
            DriverManager.getConnection("jdbc:sqlite:${familyDb.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    val members = "('Fahrt','Fahrer','abfahren','Abfahrt','Fahrrad')"
                    fun count(join: String) = sql.executeQuery("SELECT COUNT(*) FROM word $join WHERE de IN $members")
                        .use { check(it.next()); it.getInt(1) }
                    val cards = "JOIN leitner_card ON word.id=word_id"
                    val beforeWords = count("")
                    val beforeCards = count(cards)
                    sql.execute("CREATE TRIGGER family_failure BEFORE INSERT ON word WHEN NEW.de = 'Abfahrt' BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithContentDescription("افزودن به لایتنر").performClick()
                        awaitText("ذخیرهٔ گروه انجام نشد")
                        assertEquals(beforeWords, count(""))
                        assertEquals(beforeCards, count(cards))
                        captureThemes("familyError")
                    } finally {
                        sql.execute("DROP TRIGGER family_failure")
                    }
                    onNodeWithContentDescription("افزودن به لایتنر").performClick()
                    awaitText("همهٔ واژه‌ها در لایتنر هستند")
                    assertEquals(5, count(cards))
                    captureThemes("familySaved")
                }
            }
            onNodeWithText("تمرین این خانواده").performClick()
            onNodeWithText("تمرین این خانواده").assertDoesNotExist()
            returnHome()
            verifyCoachAndReview(screens, ::captureThemes)
            assertEquals(60, recorder.limit)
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
                        onNodeWithText("انتخاب فایل CSV، TSV یا JSON").performClick()
                        onNodeWithText("ذخیره ۳ واژه").assertIsEnabled()
                        snapshot("$theme-bulk")
                        onNodeWithText("تک‌واژه").performClick()
                        fields[2].assertTextContains(example)
                    }
                    smallPreview("smallManual", "ذخیره واژه")
                    fields[0].assertTextContains(sample, substring = true)
                    fields[2].assertTextContains(example)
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
            fun libraryList(name: String) {
                escape()
                onNode(hasSetTextAction()).assertIsDisplayed()
                captureThemes(name)
                if (name == "books") {
                    onNode(hasSetTextAction()).performTextReplacement("Speisekarte")
                    awaitText("داستان‌های برلین")
                    captureThemes("bookSearch")
                    onNodeWithContentDescription("پاک کردن").performClick()
                    runOnIdle { narrow.value = true; prefs.update { it.copy(fontScale = 1.5f) } }
                    captureThemes("smallBooks")
                    runOnIdle { narrow.value = false; prefs.update { it.copy(fontScale = normalScale) } }
                }
                val query = when (name) {
                    "grammar" -> "حرف تعريف اسم ها" to "حرف تعریف اسم‌ها"
                    "reading" -> "BIBLIOTHEK" to "یک روز در برلین"
                    "audio" -> "luebeck" to "در ایستگاه"
                    else -> null
                }
                if (query != null) {
                    onNodeWithText("A1").performClick().assertIsSelected()
                    onNode(hasSetTextAction()).performTextReplacement(query.first)
                    awaitText(query.second)
                    onNodeWithText(query.second).assertExists()
                    captureThemes(name + "Search")
                    onNode(hasSetTextAction()).performTextReplacement("zzzzqqxyz")
                    awaitText("نتیجه‌ای با این جستجو")
                    onNodeWithContentDescription("پاک کردن").performClick()
                    onNodeWithText("A1").assertIsSelected()
                    onNodeWithText(query.second).assertExists()
                    onNodeWithText("همه").performClick()
                }
                escape()
                tab(MainTab.LIBRARY).assertIsSelected()
            }
            // Let the import notification leave before tapping the bottom library action.
            mainClock.advanceTimeBy(2800)
            fun mediaItem(title: String) = onNodeWithText(title).performScrollTo().performClick()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-A2").performScrollTo().performClick()
            onNodeWithTag("learning-level-A2").assertIsSelected()
            onNodeWithText("تجربهٔ آخر هفته").performScrollTo().assertIsDisplayed()
            onNodeWithText("معرفی خود و فعل sein").assertDoesNotExist()
            captureThemes("pathA2")
            onNodeWithContentDescription("خواندنی مرتبط · تجربهٔ آخر هفته")
                .performScrollTo().performClick()
            awaitText("Ein Picknick mit Umweg")
            captureThemes("weekendReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-A2").assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · قرار درمانگاه")
                .performScrollTo().performClick()
            awaitText("Ein Termin in der Praxis")
            captureThemes("clinicReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-A2").assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · حمل‌ونقل و مسیر جایگزین")
                .performScrollTo().performClick()
            awaitText("Der Weg über Brühl")
            captureThemes("transitReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-A2").assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · همسایه و ساختمان")
                .performScrollTo().performClick()
            awaitText("Eine Nachricht an die Hausverwaltung")
            captureThemes("buildingReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-A2").assertIsSelected()
            onNodeWithTag("learning-level-B1").performScrollTo().performClick().assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · اختلاف با هم‌خانه")
                .performScrollTo().performClick()
            awaitText("Zwei Vorschläge für die WG")
            captureThemes("roommateReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-B1").assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · برنامه‌ریزی جمعی")
                .performScrollTo().performClick()
            awaitText("Das Protokoll der Planungsrunde")
            captureThemes("b1PlanningReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-B1").assertIsSelected()
            onNodeWithTag("learning-level-B2").performScrollTo().performClick().assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · ارائهٔ حرفه‌ای")
                .performScrollTo().performClick()
            awaitText("Eine Empfehlung mit einer Einschränkung")
            captureThemes("b2PresentationReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-B2").assertIsSelected()
            onNodeWithTag("learning-level-C1").performScrollTo().performClick().assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · سمینار")
                .performScrollTo().performClick()
            awaitText("Ein Befund für die Abschlussfolie")
            captureThemes("c1SeminarReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-C1").assertIsSelected()
            onNodeWithTag("learning-level-C2").performScrollTo().performClick().assertIsSelected()
            onNodeWithContentDescription("خواندنی مرتبط · پروندهٔ نهایی")
                .performScrollTo().performClick()
            awaitText("Zwei Berichte, eine vorsichtige Zusammenfassung")
            captureThemes("c2FinalReportReading")
            escape()
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithTag("learning-level-C2").assertIsSelected()
            onNodeWithText("همهٔ سطح‌ها").performScrollTo().performClick()
            val nouns = "اسم‌ها و حروف تعریف (der/die/das)"
            mediaItem(nouns)
            onNodeWithText("شروع تمرین‌های درس").assertDoesNotExist()
            mainClock.advanceTimeBy(3000)
            mediaItem("معرفی خود و فعل sein")
            mediaItem("شروع تمرین‌های درس")
            choose("bist")
            onNodeWithText("پاسخ انتخابی نادرست").performScrollTo().assertIsDisplayed()
            onNodeWithText("پاسخ درست").assertExists()
            captureThemes("lessonAnswer")
            mediaItem("مرحلهٔ بعد")
            choose("wohnst")
            mediaItem("مرحلهٔ بعد")
            choose("sind")
            mediaItem("مرحلهٔ بعد")
            awaitText("۲ پاسخ درست از ۳ سؤال")
            assertTrue(102L in prefs.completedLessons())
            captureThemes("lessonResult")
            mediaItem("بازگشت به مسیر")
            mediaItem(nouns)
            awaitText("شروع تمرین‌های درس")
            fun finishShortLesson(first: String, second: String) {
                mediaItem("شروع تمرین‌های درس")
                choose(first)
                mediaItem("مرحلهٔ بعد")
                choose(second)
                mediaItem("مرحلهٔ بعد")
                awaitText("۲ پاسخ درست از ۲ سؤال")
                mediaItem("بازگشت به مسیر")
            }
            finishShortLesson("Das", "Die")
            mediaItem("سلام و احوال‌پرسی")
            finishShortLesson("صبح بخیر!", "dir")
            assertTrue(prefs.completedLessons().containsAll(listOf(101L, 102L, 103L)))
            captureThemes("unitComplete")
            mediaItem("زمان گذشته‌ی Perfekt")
            awaitText("شروع تمرین‌های درس")
            escape()
            tab(MainTab.COURSES).performClick()
            mediaItem("فیلتر سطح")
            mediaItem("B1")
            onNodeWithText("دوره جامع آلمانی A1 تا A2").assertDoesNotExist()
            awaitText("آمادگی آزمون گوته")
            captureThemes("courseLevel")
            onAllNodesWithText("B1").onFirst().performScrollTo().performClick()
            mediaItem("همهٔ سطح‌ها")
            awaitText("دوره جامع آلمانی A1 تا A2")
            tab(MainTab.LIBRARY).performClick()
            onNode(hasSetTextAction()).performTextReplacement("يادداشت ها")
            onNodeWithText("یادداشت‌ها").assertExists()
            onNodeWithText("رسانه‌های من").assertDoesNotExist()
            onNodeWithText("متن‌های من").assertDoesNotExist()
            captureThemes("libraryFilter")
            onNodeWithContentDescription("پاک کردن جست‌وجو").performClick()
            onNode(hasSetTextAction()).performImeAction()
            onNodeWithText("رسانه‌های من").assertExists()
            onNode(hasSetTextAction()).performTextReplacement("رسانه های من")
            onNode(hasSetTextAction()).performImeAction()
            awaitText("پادکست روزانه")
            escape()
            onNode(hasSetTextAction()).assertTextContains("رسانه های من")
            onNodeWithContentDescription("پاک کردن جست‌وجو").performClick()
            mediaItem("رسانه‌های من")
            awaitText("پادکست روزانه")
            captureThemes("media")
            mediaItem("اخبار آهسته")
            awaitText("Deutschlandticket")
            captureThemes("news")
            escape()
            mediaItem("پادکست روزانه")
            awaitText("Kaffee und Kuchen")
            captureThemes("podcast")
            escape()
            mediaItem("خواندن هم‌زمان")
            mediaItem("یک روز در برلین")
            awaitText("خواندن هم‌زمان")
            onNodeWithContentDescription("بخش قبل").assertIsNotEnabled()
            onNodeWithContentDescription("بخش بعد").performClick()
            awaitText("بخش ۲ از ۳")
            onNodeWithText("معمولی").performClick()
            val beforeReading = spoken.size
            onNodeWithContentDescription("خواندن این بخش").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > beforeReading }
            assertEquals("Dann gehe ich zu Fuß in die Bibliothek und lerne Deutsch.", spoken.last())
            onNodeWithContentDescription("توقف خوانش").performClick()
            onNodeWithContentDescription("ترجمه روشن است").performClick()
            onNodeWithText("سپس پیاده", substring = true).assertDoesNotExist()
            onNodeWithContentDescription("نمایش ترجمه").performClick()
            onNodeWithText("سپس پیاده", substring = true).assertExists()
            val difficultWord = "die Bibliothek دشوار"
            onNodeWithContentDescription(difficultWord).performScrollTo().performClick()
            waitUntil(timeoutMillis = 8000) {
                onAllNodes(hasContentDescription(difficultWord) and isSelected()).fetchSemanticsNodes().size == 1
            }
            captureThemes("parallel")
            DriverManager.getConnection("jdbc:sqlite:${home.resolve(".vajehban/vajehban_user.db").absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    sql.executeQuery("SELECT status FROM known_lexeme WHERE lemma = 'bibliothek'").use {
                        assertTrue(it.next())
                        assertEquals(4, it.getInt(1))
                    }
                }
            }
            onNodeWithContentDescription("بخش بعد").performClick().assertIsNotEnabled()
            onNodeWithContentDescription("بخش قبل").performClick()
            awaitText("بخش ۲ از ۳")
            escape()
            mediaItem("یک روز در برلین")
            awaitText("بخش ۲ از ۳")
            onNodeWithContentDescription(difficultWord).performScrollTo().assertIsSelected()
            escape()
            mediaItem("جایی برای همه")
            awaitText("فصل ۱ از ۳")
            onNodeWithText("فصل قبل").assertIsNotEnabled()
            onNodeWithText("فصل بعد").performScrollTo().performClick()
            awaitText("بخش ۳ از ۶")
            awaitText("شنبه نظرها متفاوت بود")
            captureThemes("parallelChapter")
            escape()
            mediaItem("جایی برای همه")
            awaitText("فصل ۲ از ۳")
            awaitText("بخش ۳ از ۶")
            escape()
            escape()
            mediaItem("وارد کردن کتاب")
            awaitText("UTF-8")
            captureThemes("bookImport")
            onNodeWithText("تقسیم خودکار به فصل‌ها").performScrollTo().performClick()
            onNodeWithText("تقسیم خودکار به فصل‌ها").assertIsOff().performClick()
            onNodeWithText("تقسیم خودکار به فصل‌ها").assertIsOn()
            onNodeWithText("چسباندن متن").performScrollTo().performClick()
            awaitText("عنوان متن")
            escape()
            awaitText("اسکن صفحه")
            onNodeWithText("اسکن صفحه").performScrollTo().performClick()
            awaitText("انتقال متن به کتاب")
            onNodeWithText("انتخاب تصویر صفحه").performScrollTo().performClick()
            awaitText("Der Zug fährt nach Berlin.")
            onNodeWithText("انتخاب تصویر صفحه").assertDoesNotExist()
            captureThemes("scanReview")
            onNode(hasSetTextAction()).performTextReplacement("Kapitel 1: Die Reise")
            onNodeWithText("انتقال متن به کتاب").performScrollTo().performClick()
            awaitText("عنوان متن")
            onNodeWithText("Kapitel 1: Die Reise", substring = true).assertExists()
            onAllNodes(hasSetTextAction())[1].performTextReplacement("")
            escape()
            awaitText("UTF-8")
            onAllNodesWithText("انتخاب فایل").onFirst().performScrollTo().performClick()
            awaitText("عنوان متن")
            onNodeWithText("der Bahnhof,", substring = true).assertExists()
            onAllNodes(hasSetTextAction())[1].performTextReplacement("")
            escape()
            awaitText("UTF-8")
            escape()
            mediaItem("دانلودها")
            captureThemes("downloads")
            val template = bundledPack.units.first()
            val onlineUnit = template.copy(
                id = 20103L, title = "واحد بستهٔ آزمایشی",
                lessons = listOf(template.lessons.first().copy(id = 20104L)),
            )
            val revision = bundledPack.copy(version = bundledPack.version + 1, units = bundledPack.units + onlineUnit)
            release.publish(revision)
            val download = onNodeWithText("بررسی و دریافت بسته")
            download.performScrollTo().performClick()
            awaitText("بستهٔ تازه در مسیر آموزش فعال شد.")
            assertEquals(revision.version, updates.status.value.version)
            release.publish(revision.copy(version = revision.version + 1))
            release.interruptNextDownload()
            download.performScrollTo().performClick()
            awaitText("دریافت یا بررسی بسته موفق نبود. می‌توانید دوباره تلاش کنید.")
            assertEquals(revision.version, updates.status.value.version)
            download.performScrollTo().performClick()
            awaitText("بستهٔ تازه در مسیر آموزش فعال شد.")
            assertEquals(8192L, release.offset.get())
            assertEquals(revision.version + 1, updates.status.value.version)
            captureThemes("studyPackDownloaded")
            onNodeWithText("بازگشت به نسخهٔ قبلی").performScrollTo().performClick()
            awaitText("نسخهٔ قبلی فعال شد.")
            assertEquals(revision.version, updates.status.value.version)
            captureThemes("studyPackRolledBack")
            release.offset.set(-1)
            download.performScrollTo().performClick()
            awaitText("بستهٔ تازه در مسیر آموزش فعال شد.")
            assertEquals(-1L, release.offset.get())
            assertEquals(revision.version + 1, updates.status.value.version)
            escape()
            escape()
            tab(MainTab.LESSONS).performClick()
            onNodeWithText("همهٔ سطح‌ها").performScrollTo().performClick()
            onNodeWithText("واحد بستهٔ آزمایشی").performScrollTo().assertIsDisplayed()
            tab(MainTab.LIBRARY).performClick().assertIsSelected()
            mediaItem("لغات کتاب‌ها")
            onNodeWithContentDescription("همراه کتاب درسی").performClick()
            awaitText("همراه کتاب درسی")
            tab(MainTab.LESSONS).assertDoesNotExist()
            captureThemes("companion")
            escape()
            awaitText("لغات کتاب‌ها")
            escape()
            tab(MainTab.LIBRARY).assertIsSelected()
            open(Screen.GrammarDetail(1), "تمرین حرف تعریف")
            captureThemes("articles")
            val articleStart = spoken.size
            onNodeWithContentDescription("der Bahnhof", substring = true).performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > articleStart }
            assertEquals("der Bahnhof", spoken.last())
            for (term in listOf("die Reise", "das Gleis", "Die Reise beginnt am Bahnhof.")) {
                val requests = spoken.size
                onNodeWithText(term, substring = true).performScrollTo().performClick()
                waitUntil(timeoutMillis = 5000) { spoken.size > requests }
                assertEquals(term, spoken.last())
            }
            captureThemes("articleSentence")
            smallPreview("smallArticles", "تمرین حرف تعریف")
            onNodeWithText("تمرین حرف تعریف").performClick()
            awaitText("بررسی پاسخ")
            val articleQuestions = grammarPractice.getValue(a1GrammarDrillId(1))
            val articleQuestion = articleQuestions.single {
                onAllNodesWithText(it.prompt, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText(articleQuestion.prompt, substring = true).assertIsDisplayed()
            onNodeWithText("۱ از ۲۰").assertIsDisplayed()
            captureThemes("dedicatedA1Grammar")
            val wrongArticle = articleQuestion.options.first { it != articleQuestion.options[articleQuestion.correctIndex] }
            onNode(isSelectable() and hasText(wrongArticle, substring = true)).performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performClick()
            onNodeWithText(articleQuestion.germanKey, substring = true).performScrollTo().assertIsDisplayed()
            onNodeWithText(articleQuestion.explanationFa).performScrollTo().assertIsDisplayed()
            captureThemes("a1GrammarFeedback")
            escape()
            libraryList("grammar")
            open(Screen.GrammarDetail(14115), "نقل خبر و نظر با dass")
            val practiceA2 = onNodeWithText("تمرین این مبحث")
            practiceA2.assertIsDisplayed().performClick()
            awaitText("بررسی پاسخ")
            onNodeWithText("۱ از ۲۰").assertIsDisplayed()
            val a2Question = grammarPractice.getValue(a2GrammarDrillId(14115)).single {
                onAllNodesWithText(it.prompt, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            val correctA2 = a2Question.options[a2Question.correctIndex]
            onNode(isSelectable() and (hasText(correctA2) or hasText(isolateLtr(correctA2))))
                .performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performClick()
            onNodeWithText(a2Question.germanKey, substring = true).performScrollTo().assertIsDisplayed()
            val reasonA2 = onNodeWithText(a2Question.explanationFa)
            reasonA2.performScrollTo().assertIsDisplayed()
            captureThemes("a2GrammarFeedback")
            onNodeWithText("بعدی").performClick()
            awaitText("۲ از ۲۰")
            escape()
            libraryList("grammar")
            open(Screen.GrammarDetail(14207), "مجهول فرایندی با werden")
            onNodeWithText("تمرین این مبحث").assertIsDisplayed().performClick()
            awaitText("بررسی پاسخ")
            onNodeWithText("۱ از ۲۰").assertIsDisplayed()
            val b1Question = grammarPractice.getValue(b1GrammarDrillId(14207)).single {
                onAllNodesWithText(it.prompt, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            val incorrectB1 = b1Question.options.first { it != b1Question.options[b1Question.correctIndex] }
            onNode(isSelectable() and (hasText(incorrectB1) or hasText(isolateLtr(incorrectB1))))
                .performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performClick()
            onNodeWithText(b1Question.germanKey, substring = true).performScrollTo().assertIsDisplayed()
            onNodeWithText(b1Question.explanationFa).performScrollTo().assertIsDisplayed()
            captureThemes("b1GrammarFeedback")
            onNodeWithText("بعدی").performClick()
            awaitText("۲ از ۲۰")
            escape()
            libraryList("grammar")
            open(Screen.GrammarDetail(14306), "نقل رسمی با Konjunktiv I")
            onNodeWithText("تمرین این مبحث").assertIsDisplayed().performClick()
            awaitText("بررسی پاسخ")
            onNodeWithText("۱ از ۲۰").assertIsDisplayed()
            val b2Question = grammarPractice.getValue(b2GrammarDrillId(14306)).single {
                onAllNodesWithText(it.prompt, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            val incorrectB2 = b2Question.options.first { it != b2Question.options[b2Question.correctIndex] }
            onNode(isSelectable() and (hasText(incorrectB2) or hasText(isolateLtr(incorrectB2))))
                .performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performClick()
            onNodeWithText(b2Question.germanKey, substring = true).performScrollTo().assertIsDisplayed()
            onNodeWithText(b2Question.explanationFa).performScrollTo().assertIsDisplayed()
            captureThemes("b2GrammarFeedback")
            onNodeWithText("بعدی").performClick()
            awaitText("۲ از ۲۰")
            escape()
            libraryList("grammar")
            open(Screen.GrammarDetail(14411), "وصف الزامی یا امکانی با Gerundiv")
            onNodeWithText("تمرین این مبحث").assertIsDisplayed().performClick()
            awaitText("بررسی پاسخ")
            onNodeWithText("۱ از ۲۰").assertIsDisplayed()
            val c1Question = grammarPractice.getValue(c1GrammarDrillId(14411)).single {
                onAllNodesWithText(it.prompt, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            val incorrectC1 = c1Question.options.first { it != c1Question.options[c1Question.correctIndex] }
            onNode(isSelectable() and (hasText(incorrectC1) or hasText(isolateLtr(incorrectC1))))
                .performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performClick()
            onNodeWithText(c1Question.germanKey, substring = true).performScrollTo().assertIsDisplayed()
            onNodeWithText(c1Question.explanationFa).performScrollTo().assertIsDisplayed()
            captureThemes("c1GrammarFeedback")
            onNodeWithText("بعدی").performClick()
            awaitText("۲ از ۲۰")
            escape()
            libraryList("grammar")
            open(Screen.GrammarDetail(14523), "بازگویی خنثی در میانجی‌گری")
            onNodeWithText("تمرین این مبحث").assertIsDisplayed().performClick()
            awaitText("بررسی پاسخ")
            onNodeWithText("۱ از ۲۰").assertIsDisplayed()
            val c2Question = grammarPractice.getValue(c2GrammarDrillId(14523)).single {
                onAllNodesWithText(it.prompt, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            val incorrectC2 = c2Question.options.first { it != c2Question.options[c2Question.correctIndex] }
            onNode(isSelectable() and (hasText(incorrectC2) or hasText(isolateLtr(incorrectC2))))
                .performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performClick()
            onNodeWithText(c2Question.germanKey, substring = true).performScrollTo().assertIsDisplayed()
            onNodeWithText(c2Question.explanationFa).performScrollTo().assertIsDisplayed()
            captureThemes("c2GrammarFeedback")
            onNodeWithText("بعدی").performClick()
            awaitText("۲ از ۲۰")
            escape()
            libraryList("grammar")
            open(Screen.ReadingDetail(1, bilingual = true), "Ein Tag in Berlin")
            onNodeWithContentDescription("ترجمه روشن است").assertExists()
            captureThemes("berlin")
            val berlinStart = spoken.size
            onNodeWithContentDescription("خوانش متن").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > berlinStart }
            assertTrue("Bibliothek" in spoken.last())
            onNodeWithContentDescription("ترجمه روشن است").performClick()
            onNodeWithText("سپس پیاده", substring = true).assertDoesNotExist()
            onNodeWithContentDescription("نمایش ترجمه").performClick()
            onNodeWithText("سپس پیاده", substring = true).assertExists()
            libraryList("reading")
            open(Screen.PodcastDetail(4), "Am Bahnhof")
            captureThemes("station")
            onNodeWithContentDescription("بخش قبل").assertIsNotEnabled()
            onNodeWithContentDescription("بخش بعد").performClick()
            awaitText("بخش ۲ از ۴")
            val stationStart = spoken.size
            onNodeWithContentDescription("خوانش متن با صدای دستگاه").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > stationStart }
            assertEquals("Nein, Sie müssen in Lübeck umsteigen. Wie viel Zeit habe ich zum Umsteigen? Sie haben zwölf Minuten.", spoken.last())
            onNodeWithContentDescription("توقف خوانش").performClick()
            onNodeWithText("واژه‌ها").performClick().assertIsSelected()
            captureThemes("stationWords")
            onNodeWithText("متن و ترجمه").performClick().assertIsSelected()
            onNodeWithContentDescription("سرعت خوانش و تکرار بخش").performClick()
            onNodeWithText("۰.۷۵×").performScrollTo().performClick().assertIsSelected()
            onNodeWithText("تکرار بخش").performScrollTo().performClick().assertIsSelected()
            val ends = onAllNodesWithText("پایان بخش").assertCountEquals(4)
            ends[0].assertIsNotEnabled()
            ends[2].performScrollTo().performClick()
            val repeatStart = spoken.size
            onNodeWithContentDescription("خوانش متن با صدای دستگاه").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > repeatStart }
            val section = "Nein, Sie müssen in Lübeck umsteigen. Wie viel Zeit habe ich zum Umsteigen?"
            assertEquals("$section $section", spoken.last())
            captureThemes("stationRange")
            onNodeWithText("تکرار بخش").performScrollTo().performClick().assertIsNotSelected()
            onNodeWithText("معمولی").performScrollTo().performClick()
            onNodeWithContentDescription("بخش بعد").performScrollTo().performClick()
            onNodeWithContentDescription("بخش بعد").performClick().assertIsNotEnabled()
            libraryList("audio")
            open(Screen.BookDetail(1), "آزمون فصل")
            onNodeWithText("فصل سوم · در کافه", substring = true).performScrollTo().performClick()
            onNodeWithText("فصل سوم · در کافه", substring = true).assertIsSelected()
            captureThemes("chapters")
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    fun bagIds() = sql.executeQuery("SELECT word_id, added_at FROM bag_word ORDER BY word_id").use { rows ->
                        buildList { while (rows.next()) add(rows.getLong(1) to rows.getLong(2)) }
                    }
                    val beforeSave = bagIds()
                    sql.execute("CREATE TRIGGER chapter_failure BEFORE INSERT ON word WHEN NEW.de='Speisekarte' BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithContentDescription("افزودن فصل به کیف").performClick()
                        awaitText("ذخیرهٔ واژه‌ها انجام نشد")
                        assertEquals(beforeSave, bagIds())
                        captureThemes("chapterFailure")
                    } finally {
                        sql.execute("DROP TRIGGER chapter_failure")
                    }
                    onNodeWithContentDescription("افزودن فصل به کیف").performClick()
                    awaitText("به کیف لغت اضافه شد")
                    assertTrue(bagIds().size >= 30)
                    mainClock.advanceTimeBy(2800)
                }
            }
            onNodeWithText("مطالعهٔ فصل").performClick()
            awaitText("der Kaffee")
            captureThemes("cafe")
            val coffeeStart = spoken.size
            onNodeWithContentDescription("پخش تلفظ").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > coffeeStart }
            assertEquals("der Kaffee", spoken.last())
            smallPreview("smallCafe", "ذخیره در کیف")
            val cafeChapter = com.kazemieh.vajehban.feature.lessons.ui.LessonsCatalog.textbooks.single { it.id == "vb_berlin_3" }
            onNodeWithText("بعدی").performClick()
            awaitText("das Wasser")
            escape()
            onNodeWithText("مطالعهٔ فصل").performClick()
            cafeChapter.words.drop(1).forEachIndexed { index, (de, _, article) ->
                val term = listOfNotNull(article, de).joinToString(" ")
                onNodeWithText(com.kazemieh.vajehban.designsystem.components.isolateLtr(term))
                    .performScrollTo().assertIsDisplayed()
                val last = index == cafeChapter.words.size - 2
                if (last) captureThemes("studyLast")
                onNodeWithText(if (last) "پایان" else "بعدی").performClick()
            }
            awaitText("آزمون فصل")
            captureThemes("chapterComplete")
            onNodeWithText("آزمون فصل").performClick()
            awaitText("گزینهٔ درست را انتخاب کن")
            onNodeWithText("بررسی").assertIsNotEnabled()
            captureThemes("quiz")
            smallPreview("smallQuiz", "بررسی")
            pressEnter(onAllNodes(isSelectable() and hasClickAction()).onFirst().performScrollTo())
            onNodeWithText("بررسی").assertIsEnabled().performClick()
            awaitText("بعدی")
            captureThemes("gradedQuiz")
            repeat(9) { index ->
                onNodeWithText("بعدی").performClick()
                onNodeWithText("بررسی").assertIsNotEnabled()
                val options = onAllNodes(isSelectable() and hasClickAction())
                options.onFirst().performScrollTo().performClick()
                options.onLast().performScrollTo().performClick()
                onNodeWithText("بررسی").performClick()
                onNodeWithText(if (index == 8) "پایان" else "بعدی").assertIsEnabled()
            }
            onNodeWithText("پایان").performClick()
            awaitText("نتیجهٔ آزمون فصل")
            onNodeWithText("پاسخ درست از ۱۰ سؤال", substring = true).assertExists()
            captureThemes("quizResult")
            onNodeWithText("تکرار آزمون").performScrollTo().performClick()
            onNodeWithText("بررسی").assertIsNotEnabled()
            onAllNodes(isSelected()).assertCountEquals(0)
            escape()
            libraryList("books")
            open(Screen.SongDetail(13929L), "ثبت یک موضوع حل‌نشده")
            captureThemes("supplementalListening")
            val dialogueStart = spoken.size
            onNodeWithContentDescription("خوانش متن با صدای دستگاه").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > dialogueStart }
            assertTrue(spoken.last().startsWith("Beide Gruppen sagen"))
            escape()
            open(Screen.VideoPlayer(3), "زیرنویس")
            captureThemes("cafeVideo")
            val teaStart = spoken.size
            onNodeWithContentDescription("der Tee", substring = true).performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > teaStart }
            assertEquals("der Tee", spoken.last())
            onNodeWithContentDescription("بخش بعد").performScrollTo().performClick()
            onNodeWithContentDescription("der Kuchen", substring = true).assertExists()
            onNodeWithContentDescription("der Tee", substring = true).assertDoesNotExist()
            val subtitleStart = spoken.size
            onNodeWithContentDescription("شنیدن متن زیرنویس").performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > subtitleStart }
            assertEquals("Möchten Sie auch ein Stück Kuchen?", spoken.last())
            onNodeWithText("واژه‌ها").performScrollTo().performClick().assertIsSelected()
            captureThemes("videoWords")
            onNodeWithText("زیرنویس").performScrollTo().performClick()
            onNodeWithText("یادداشت").performClick()
            onNode(hasSetTextAction()).performTextReplacement("Milch")
            onNodeWithText("زیرنویس").performClick()
            onNodeWithText("یادداشت").performClick()
            onNode(hasSetTextAction()).assertTextContains("Milch")
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    sql.execute("CREATE TRIGGER note_failure BEFORE INSERT ON user_note WHEN NEW.body='Milch' BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithText("ذخیرهٔ یادداشت").performScrollTo().performClick()
                        awaitText("متن را نگه داشتیم")
                        onNode(hasSetTextAction()).assertTextContains("Milch")
                        captureThemes("videoNoteFailure")
                    } finally {
                        sql.execute("DROP TRIGGER note_failure")
                    }
                    onNodeWithText("ذخیرهٔ یادداشت").performScrollTo().performClick()
                    awaitText("یادداشت ذخیره شد")
                    sql.executeQuery("SELECT COUNT(*) FROM user_note WHERE body='Milch' AND tags_json LIKE '%video:3%'").use {
                        check(it.next())
                        assertEquals(1, it.getInt(1))
                    }
                    captureThemes("videoNoteSaved")
                }
            }
            libraryList("videos")
            open(Screen.VideoPlayer(20101L), "یک صندلی آزاد")
            val clipVoiceStart = spoken.size
            onNodeWithText("پخش پویانمایی").performScrollTo().performClick()
            waitUntil(timeoutMillis = 5000) {
                spoken.drop(clipVoiceStart).contains("Entschuldigung, ist der Stuhl frei?")
            }
            waitUntil(timeoutMillis = 8000) {
                spoken.drop(clipVoiceStart).contains("Ja, natürlich. Setzen Sie sich bitte.")
            }
            onNodeWithText("مکث پویانمایی").performScrollTo().performClick()
            onNodeWithText("زیرنویس بعدی").performScrollTo().performClick()
            onNode(
                hasText("ممنون. می‌توانم کیفم را اینجا بگذارم؟") and hasAnyAncestor(hasTestTag("clip-caption")),
            ).assertIsDisplayed()
            onNodeWithText("پخش پویانمایی").performScrollTo().assertIsEnabled()
            captureThemes("timedDialogue")
            onNode(hasText("تمرین") and isSelectable()).performScrollTo().performClick().assertIsSelected()
            onNodeWithText("شخص اول برای چه چیزی اجازه می‌گیرد؟").performScrollTo().assertIsDisplayed()
            onNodeWithText("بررسی پاسخ").performScrollTo().assertIsNotEnabled()
            onNodeWithText("نشستن کنار پنجره").performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performScrollTo().performClick()
            awaitText("پاسخ نیاز به بازبینی دارد")
            onNodeWithText("تلاش دوباره").performScrollTo().performClick()
            onNodeWithText("گذاشتن کیف در همان محل").performScrollTo().performClick()
            onNodeWithText("بررسی پاسخ").performScrollTo().performClick()
            awaitText("پاسخ درست است")
            onNodeWithText("تلاش دوباره").performScrollTo().assertIsDisplayed()
            onNodeWithText("پاسخ درست است").assertIsDisplayed()
            captureThemes("clipPractice")
            libraryList("videos")
            open(Screen.ReadingDetail(12202L, bilingual = true), "Ein Platz für alle")
            awaitText("فصل ۱ از ۳")
            onNodeWithText("فصل قبل").assertIsNotEnabled()
            onNodeWithText("فصل بعد").performScrollTo().performClick()
            awaitText("شنبه نظرها متفاوت بود")
            onNodeWithText("فصل بعد").performScrollTo().performClick()
            awaitText("فصل ۳ از ۳")
            awaitText("خروج اضطراری")
            onNodeWithText("فصل بعد").assertIsNotEnabled()
            captureThemes("publishedChapter")
            escape()
            open(Screen.ReadingDetail(12202L, bilingual = true), "Ein Platz für alle")
            awaitText("فصل ۳ از ۳")
            onNodeWithText("فصل قبل").performScrollTo().performClick()
            awaitText("فصل ۲ از ۳")
            escape()
            open(Screen.ReadingDetail(12504L, bilingual = true), "Eine leise Gegenrede")
            onNodeWithText("فصل بعد").performScrollTo().performClick()
            onNodeWithText("فصل بعد").performScrollTo().performClick()
            awaitText("فصل ۳ از ۳")
            awaitText("وقتی صورت‌جلسه منتشر شد")
            onNodeWithText("فصل بعد").assertIsNotEnabled()
            captureThemes("publishedC2Chapter")
            escape()
            open(Screen.ReadingDetail(1, bilingual = false), "Ein Tag in Berlin")
            onNodeWithContentDescription("نمایش ترجمه").assertExists()
            open(Screen.SongDetail(4, lyricsGame = true), "واژهٔ کلیدی را بشنو و بنویس.")
            onNodeWithText("Ein Tag in Berlin", substring = true).assertDoesNotExist()
            open(Screen.GrammarDetail(-999), "این مورد در فهرست محلی پیدا نشد.")
            onNodeWithText("تمرین حرف تعریف").assertDoesNotExist()
            escape()
            tab(MainTab.LIBRARY).assertIsSelected()
            verifyResourcesAndSettings(screens, ::captureThemes, spoken)
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    sql.executeQuery("SELECT fa,article,example_de FROM word WHERE de='Museum'").use {
                        assertTrue(it.next())
                        assertEquals("موزه", it.getString(1))
                        assertEquals("das", it.getString(2))
                        assertEquals("Das Museum ist heute geöffnet.", it.getString(3))
                    }
                    sql.executeQuery("SELECT fa,source_ref,word.id FROM word JOIN leitner_card ON word.id=word_id WHERE de='Fahrkarte'").use {
                        assertTrue(it.next())
                        assertEquals("بلیت قطار", it.getString(1))
                        assertTrue(it.getString(2).startsWith("note:"))
                        assertTrue(screens.trySend(Screen.ReviewSession("manage", selectedIds = listOf(it.getLong(3)))).isSuccess)
                        awaitText("نمایش معنی")
                        onNodeWithText("نمایش معنی").performClick()
                        awaitText("یادداشت مبدأ")
                        onNodeWithText("یادداشت مبدأ").performScrollTo().performClick()
                        awaitText("Wo ist der Bahnhof?")
                        awaitText("Fahrkarte :: بلیت قطار")
                        captureThemes("sourceNote")
                        checkSourceEditor()
                        escape()
                    }
                }
            }
            if (onAllNodesWithTag("main-tab-LESSONS").fetchSemanticsNodes().isEmpty()) escape()
            tab(MainTab.DICTIONARY).performClick()
            onNode(hasSetTextAction()).performTextReplacement("Hauptbahnhof")
            awaitText("واژه‌های مرکب")
            onNodeWithText("واژه‌های مرکب").performScrollTo().performClick()
            awaitText("ذخیره در کیف")
            onNodeWithText("ذخیره در کیف").performClick()
            awaitText("واژه در کیف است")
            onNodeWithText("واژه در کیف است").assertIsNotEnabled()
            onNodeWithContentDescription("بازگشت").performClick()
            tab(MainTab.HOME).performClick()
            assertTrue(screens.trySend(Screen.WordBag).isSuccess)
            awaitText("Hauptbahnhof")
            escape()
            tab(MainTab.DICTIONARY).performClick()
            onNode(hasSetTextAction()).performTextReplacement("Bahnsteig")
            awaitText("der Bahnsteig")
            onAllNodesWithText("der Bahnsteig", substring = true).onFirst().performScrollTo().performClick()
            awaitText("معنی واژه")
            onNodeWithContentDescription("گزینه‌های واژه").performClick()
            onNodeWithText("معنی در بافت").performClick()
            awaitText("افزودن واژه با این مثال به کیف")
            onNodeWithText("مترادف‌ها").performScrollTo().performClick().assertIsSelected()
            onNodeWithText("متضادها").performClick().assertIsSelected()
            onNodeWithText("مثال‌ها").performClick().assertIsSelected()
            onNode(hasSetTextAction()).performTextReplacement("zzzz")
            onNodeWithText("ساخت کارت از مثال").assertDoesNotExist()
            onNode(hasSetTextAction()).performTextReplacement("warten")
            onNodeWithText("ساخت کارت از مثال").assertIsEnabled()
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    fun entryCount() = sql.executeQuery("SELECT COUNT(*) FROM word WHERE de='Bahnsteig'").use {
                        check(it.next())
                        it.getInt(1)
                    }
                    val initialCount = entryCount()
                    sql.execute("CREATE TRIGGER dictionary_failure BEFORE INSERT ON bag_word BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithText("افزودن واژه با این مثال به کیف").performScrollTo().performClick()
                        awaitText("ذخیرهٔ واژه انجام نشد")
                        captureThemes("dictionaryError")
                        assertEquals(initialCount, entryCount())
                    } finally {
                        sql.execute("DROP TRIGGER dictionary_failure")
                    }
                    onNodeWithText("تلاش دوباره").performClick()
                    awaitText("واژه در کیف است")
                    sql.execute("CREATE TRIGGER fail_example BEFORE INSERT ON leitner_card BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithText("ساخت کارت از مثال").performClick()
                        awaitText("ذخیره نشد. تلاش دوباره")
                        sql.executeQuery("SELECT COUNT(*) FROM word WHERE de='Wir warten auf dem Bahnsteig.'").use {
                            assertTrue(it.next())
                            assertEquals(0, it.getInt(1))
                        }
                    } finally {
                        sql.execute("DROP TRIGGER fail_example")
                    }
                    onNodeWithText("ذخیره نشد. تلاش دوباره").performClick()
                    awaitText("کارت مثال در لایتنر است")
                    onNodeWithText("کارت مثال در لایتنر است").assertIsNotEnabled()
                    // Verify the sentence card and keep it out of the four-card grading fixture below.
                    assertEquals(1, sql.executeUpdate(
                        "UPDATE leitner_card SET due_at=9223372036854 WHERE word_id IN " +
                            "(SELECT id FROM word WHERE de='Wir warten auf dem Bahnsteig.')"
                    ))
                    sql.executeQuery("SELECT example_de FROM word JOIN bag_word ON word.id=word_id WHERE de='Bahnsteig'").use {
                        assertTrue(it.next())
                        assertEquals("Wir warten auf dem Bahnsteig.", it.getString(1))
                        assertTrue(!it.next())
                    }
                }
            }
            escape()
            awaitText("افزودن به لایتنر")
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    sql.execute("CREATE TRIGGER fail_card BEFORE INSERT ON leitner_card BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithText("افزودن به لایتنر").performClick()
                        awaitText("ذخیرهٔ واژه انجام نشد")
                        captureThemes("leitnerSaveError")
                    } finally {
                        sql.execute("DROP TRIGGER fail_card")
                    }
                    onNodeWithText("تلاش دوباره").performClick()
                    awaitText("واژه در لایتنر است")
                    onNodeWithText("واژه در لایتنر است").assertIsNotEnabled()
                    onNodeWithContentDescription("گزینه‌های واژه").performClick()
                    onNodeWithText("واژه در کیف است").assertIsNotEnabled()
                    onNodeWithText("معنی در بافت").performClick()
                    awaitText("کارت مثال در لایتنر است")
                    onNodeWithText("واژه در کیف است").assertIsNotEnabled()
                    captureThemes("bothDestinations")
                    assertEquals(1, sql.executeUpdate(
                        "UPDATE leitner_card SET due_at=9223372036854 WHERE word_id IN (SELECT id FROM word WHERE de='Bahnsteig')"
                    ))
                }
            }
            escape()
            escape()
            awaitText("der Bahnsteig")
            onAllNodesWithText("der Bahnsteig", substring = true).onFirst().performScrollTo().performClick()
            awaitText("واژه در لایتنر است")
            onNodeWithText("واژه در لایتنر است").assertIsNotEnabled()
            onNodeWithContentDescription("گزینه‌های واژه").performClick()
            onNodeWithText("واژه در کیف است").assertIsNotEnabled()
            onNodeWithText("معنی در بافت").performClick()
            awaitText("کارت مثال در لایتنر است")
            onNodeWithText("کارت مثال در لایتنر است").assertIsNotEnabled()
            captureThemes("restoredDictionary")
            escape()
            escape()

            onNode(hasSetTextAction()).performTextReplacement("Sonnenblume")
            awaitText("گل آفتاب‌گردان")
            onNode(hasText("گل آفتاب‌گردان") and hasClickAction() and !hasSetTextAction()).performScrollTo().performClick()
            awaitText("farramir")
            captureThemes("expandedDictionaryEntry")
            onNodeWithContentDescription("گزینه‌های واژه").performClick()
            onNodeWithText("نشان کردن").performClick()
            escape()
            onNode(hasSetTextAction()).performTextReplacement("گل آفتابگردان")
            awaitText("Sonnenblume")
            onNode(hasText("گل آفتاب‌گردان") and hasClickAction() and !hasSetTextAction()).performScrollTo().performClick()
            onNodeWithContentDescription("گزینه‌های واژه").performClick()
            onNodeWithText("حذف نشان").performClick()
            escape()

            tab(MainTab.HOME).performClick()
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    val where = "word_id=(SELECT id FROM word WHERE de='Bahnsteig')"
                    assertEquals(1, sql.executeUpdate("UPDATE bag_word SET mastered_in_bag=1 WHERE $where"))
                    fun storedEntry() = sql.executeQuery(
                        "SELECT added_at,mastered_in_bag,fa,example_de FROM bag_word JOIN word ON word.id=word_id WHERE $where"
                    ).use {
                        check(it.next())
                        listOf(it.getLong(1), it.getLong(2), it.getString(3), it.getString(4))
                    }
                    val beforeImport = storedEntry()
                    open(Screen.AddWord("bag", "csv"), "ورود دسته‌ای")
                    onNode(hasSetTextAction()).performTextReplacement("der Bahnsteig,معنی دیگر")
                    onNodeWithText("ذخیره ۱ واژه").assertIsEnabled().performClick()
                    awaitText("۱ واژه در کیف لغت است")
                    tab(MainTab.HOME).assertIsSelected()
                    assertEquals(beforeImport, storedEntry())
                    mainClock.advanceTimeBy(3000)
                }
            }
            for (type in listOf("prep", "cases", "collocations", "numbers", "imageMatch", "cloze")) {
                open(Screen.Drill(type), "بررسی پاسخ")
                var answered = 0
                do {
                    println("Checking $type question ${answered + 1} on $viewport")
                    onNodeWithText("بررسی پاسخ").assertIsNotEnabled().assertIsDisplayed()
                    val options = onAllNodes(radio)
                    options.onFirst().performScrollTo().performClick().assertIsSelected()
                    options[1].performScrollTo().performClick().assertIsSelected()
                    options.onFirst().assertIsNotSelected()
                    onNodeWithText("بررسی پاسخ").performClick()
                    options[1].assertIsSelected().assertIsNotEnabled()
                    onNodeWithText("پاسخ درست").performScrollTo().assertIsDisplayed()
                    if (type == "cases" && answered == 0) captureThemes("caseFeedback")
                    onNodeWithText("بعدی").assertIsDisplayed().performClick()
                    answered++
                    check(answered <= 60)
                } while (onAllNodesWithText("تمرین تمام شد").fetchSemanticsNodes().isEmpty())
                assertTrue(answered > 1)
                if (type == "cloze") captureThemes("clozeDone")
                onNodeWithText("تمرین دوباره").performScrollTo().performClick()
                onNodeWithText("بررسی پاسخ").assertIsNotEnabled()
                onAllNodes(radio).onFirst().assertIsNotSelected()
                escape()
                tab(MainTab.HOME).assertIsSelected()
            }
            val sentences = com.kazemieh.vajehban.drill.GermanDrillPools.sentencePool
            for (type in listOf("sentenceBuild", "listenArrange")) {
                open(Screen.Drill(type), "بررسی جمله")
                val seen = mutableSetOf<String>()
                repeat(sentences.size) { index ->
                    val item = if (type == "listenArrange") {
                        val beforePlay = spoken.size
                        onNodeWithContentDescription("پخش جملهٔ آلمانی").performScrollTo().performClick()
                        waitUntil(timeoutMillis = 5000) { spoken.size > beforePlay }
                        sentences.single { it.tokens.joinToString(" ") == spoken.last() }
                    } else sentences.single { visibleText(it.fa) }
                    assertTrue(seen.add(item.fa))
                    if (index == 0) {
                        onNodeWithTag("sentence-slot-0").performScrollTo().performClick()
                        onNodeWithTag("sentence-slot-1").performScrollTo().performClick()
                        onNodeWithTag("arranged-token-0").performScrollTo().performClick()
                        onNodeWithTag("sentence-slot-0").assertIsEnabled()
                        onNodeWithTag("sentence-slot-1").assertIsNotEnabled()
                        onNodeWithContentDescription("از اول بچین").performClick()
                        onNodeWithTag("sentence-slot-1").assertIsEnabled()
                    }
                    val order = if (index == 0) item.tokens.reversed() else item.tokens
                    order.forEach { token ->
                        onNode(hasText(com.kazemieh.vajehban.designsystem.components.isolateLtr(token)) and
                            hasClickAction() and isEnabled()).performScrollTo().performClick()
                    }
                    onNodeWithText("بررسی جمله").assertIsDisplayed().performClick()
                    val message = if (index == 0) "ترتیب درست" else "جمله درست است"
                    onNodeWithText(message).performScrollTo().assertIsDisplayed()
                    if (index == 0) captureThemes(type + "Feedback")
                    onNodeWithText("بعدی").assertIsDisplayed().performClick()
                }
                awaitText("تمرین تمام شد")
                onNodeWithText("۱۱ پاسخ درست از ۱۲ سؤال").assertExists()
                onNodeWithText("تمرین دوباره").performScrollTo().performClick()
                onNodeWithText("بررسی جمله").assertIsNotEnabled()
                escape()
                tab(MainTab.HOME).assertIsSelected()
            }
            longExam.value = true
            open(Screen.WordBag, "حالت‌های مطالعه")
            onNodeWithText("مطالعه").performScrollTo().performClick()
            for ((index, word) in compounds.withIndex()) {
                awaitText(word.first)
                onNodeWithText(word.first, substring = true, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
                onNodeWithText(word.second).assertDoesNotExist()
                val samples = spoken.size
                onNodeWithTag("study-pronunciation", useUnmergedTree = true).performScrollTo().performClick()
                waitUntil(timeoutMillis = 5000) { spoken.size > samples }
                assertEquals((if (index == 0) "der " else "die ") + word.first, spoken.last())
                onNodeWithText("برگرداندن کارت").performClick()
                onNodeWithText(word.second, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
                if (index == 0) captureThemes("longStudy")
                onNodeWithText(if (index == 0) "بعدی" else "پایان مطالعه").performClick()
            }
            awaitText("حالت‌های مطالعه")
            returnHome()
            open(Screen.BagExam, "معنی واژه چیست؟")
            repeat(7) { index ->
                if (index == 2 || index == 3) {
                    val word = compounds.single { visibleText(it.second) }
                    onNode(hasSetTextAction()).performTextReplacement(word.first)
                } else {
                    if (index == 0 || index == 6) {
                        val word = compounds.single { visibleText(it.first) }
                        onNodeWithText(word.first, substring = true).performScrollTo().assertIsDisplayed()
                        captureThemes(if (index == 0) "longTranslation" else "longGender")
                    }
                    onAllNodes(radio).onFirst().performScrollTo().performClick()
                }
                onNodeWithText("بررسی").assertIsDisplayed().performClick()
                if (index < 6) onNodeWithText("سؤال بعدی").assertIsDisplayed().performClick()
            }
            escape()
            longExam.value = false
            runOnIdle {
                narrow.value = true
                prefs.update { it.copy(fontScale = 1.5f) }
            }
            for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
                runOnIdle { prefs.update { it.copy(themeMode = theme) } }
                onNodeWithText("سلام،", substring = true).performScrollTo().assertIsDisplayed()
                onNodeWithContentDescription("تنظیمات").assertIsDisplayed()
                onNodeWithContentDescription("کاوش در واژه‌بان").assertIsDisplayed()
                for (tab in MainTab.entries) {
                    val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
                    onNodeWithTag("main-tab-${tab.name}").performSemanticsAction(
                        androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult,
                    ) { it(layouts) }
                    assertTrue(layouts.all { it.lineCount == 1 && !it.didOverflowWidth && !it.didOverflowHeight })
                    assertTrue(layouts.isNotEmpty())
                }
                snapshot("$theme-smallHome")
                onNodeWithText("ادامه درس").performScrollTo().assertIsDisplayed()
                val continueBounds = onNodeWithText("ادامه درس").fetchSemanticsNode().boundsInRoot
                assertTrue(continueBounds.width > 180f)
                tab(MainTab.DICTIONARY).performClick()
                onNodeWithContentDescription("پخش تلفظ der Bahnsteig").performScrollTo().assertIsDisplayed()
                snapshot("$theme-smallDictionary")
                tab(MainTab.HOME).performClick()
                assertTrue(screens.trySend(Screen.Welcome).isSuccess)
                awaitText("ادامه بدون حساب")
                onNodeWithText("حساب دارم، وارد می‌شوم").assertIsDisplayed()
                onNodeWithText("ادامه بدون حساب").assertIsDisplayed()
                snapshot("$theme-smallWelcome")
                onNodeWithText("آلمانی را در موقعیت‌های واقعی یاد بگیر").performScrollTo().assertIsDisplayed()
                onNodeWithText("ادامه بدون حساب").assertIsDisplayed()
                escape()
                assertTrue(screens.trySend(Screen.Settings).isSuccess)
                awaitText("حریم خصوصی")
                onNodeWithText("دسترس‌پذیری").performScrollTo().performClick()
                awaitText("اعمال تنظیمات")
                escape()
                awaitText("تنظیمات")
                onNodeWithText("دسترس‌پذیری").assertIsDisplayed()
                snapshot("$theme-smallSettings")
                escape()
                assertTrue(screens.trySend(Screen.Explore).isSuccess)
                awaitText("کاوش در واژه‌بان")
                onNodeWithText("ظاهر و دسترس‌پذیری").performScrollTo().assertIsDisplayed()
                snapshot("$theme-smallExplore")
                escape()
            }
            // These four cards live only in the test's private database.
            val study = GlobalContext.get().get<com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup>()
            val fresh = compounds.takeLast(1) + listOf("Arbeitsunfähigkeitsbescheinigung" to "گواهی ناتوانی موقت برای کار", "Luftverschmutzung" to "آلودگی هوا", "Buchhandlung" to "کتاب‌فروشی")
            val fixtureIds = fresh.map { (de, fa) -> study.addWord(Word(de = de, fa = fa), false, 1000L) }
            for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
                runOnIdle { prefs.update { it.copy(themeMode = theme) } }
                open(Screen.ReviewSession("manage", selectedIds = fixtureIds.take(1)), "نمایش معنی")
                onNodeWithText(compounds.last().first, substring = true).assertExists()
                onNodeWithText("نمایش معنی").performClick()
                awaitText("یادم نبود")
                mainClock.advanceTimeBy(1000)
                snapshot("$theme-longReview")
                onNodeWithText(compounds.last().second, useUnmergedTree = true).assertIsDisplayed()
                escape()
            }
            runOnIdle {
                narrow.value = false
                prefs.update { it.copy(fontScale = normalScale) }
            }
            open(Screen.ReviewSession("smart"), "نمایش معنی")
            val ratings = listOf("دوباره" to "AGAIN", "سخت" to "HARD", "خوب" to "GOOD", "عالی" to "EASY")
            fun recordedGrades() = DriverManager.getConnection("jdbc:sqlite:${File(home, ".vajehban/vajehban_user.db").absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    sql.executeQuery("SELECT rating FROM review_log ORDER BY id").use { rows ->
                        buildList { while (rows.next()) add(rows.getString(1)) }
                    }
                }
            }
            val baseline = recordedGrades()
            ratings.forEachIndexed { index, (label, _) ->
                awaitText("نمایش معنی")
                onNodeWithText("نمایش معنی").performClick()
                awaitText("دوباره")
                onNodeWithText(label, substring = true).assertIsDisplayed().performClick()
                awaitText(if (index == ratings.lastIndex) "مرور تمام شد" else "نمایش معنی")
                assertEquals(baseline + ratings.take(index + 1).map { it.second }, recordedGrades())
            }
            awaitText("۳ پاسخ درست · ۱ نیاز به تکرار")
            captureThemes("gradedReport")
            escape()
            open(Screen.AiScanner, "استخراج واژه‌ها")
            onNode(hasSetTextAction()).performTextReplacement("123 !")
            onNodeWithText("استخراج واژه‌ها").performScrollTo().performClick()
            awaitText("واژه‌ای پیدا نشد")
            onNode(hasSetTextAction()).performTextReplacement("Tee, Kuchen.")
            onNodeWithText("استخراج واژه‌ها").performScrollTo().performClick()
            val addPair = "افزودن ۲ واژه به کیف"
            awaitText(addPair)
            onNodeWithContentDescription("پخش تلفظ der Tee").performScrollTo().performClick()
            waitUntil(timeoutMillis = 4000) { spoken.lastOrNull() == "der Tee" }
            onNodeWithText("der Tee", substring = true).performClick()
            onNodeWithText("افزودن ۱ واژه به کیف").assertIsEnabled()
            onNodeWithText("der Tee", substring = true).performClick()
            captureThemes("scanner")
            onNodeWithText("ویرایش معنی").performScrollTo().performClick()
            onAllNodes(hasSetTextAction())[0].performTextReplacement("")
            onNodeWithText(addPair).assertIsNotEnabled()
            onAllNodes(hasSetTextAction())[0].performTextReplacement("چای")
            onNodeWithText("پایان ویرایش معنی").performScrollTo().performClick()
            onNodeWithText(addPair).assertIsEnabled()
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    fun pairSize() = sql.executeQuery(
                        "SELECT COUNT(*) FROM bag_word JOIN word ON word.id=word_id WHERE de IN ('Tee','Kuchen')"
                    ).use { it.next(); it.getInt(1) }
                    assertEquals(0, pairSize())
                    sql.execute("CREATE TRIGGER fail_scan BEFORE INSERT ON bag_word " +
                        "WHEN (SELECT de FROM word WHERE id=NEW.word_id)='Kuchen' BEGIN SELECT RAISE(ABORT, 'test'); END")
                    try {
                        onNodeWithText(addPair).performClick()
                        awaitText("ذخیره انجام نشد")
                        assertEquals(0, pairSize())
                    } finally {
                        sql.execute("DROP TRIGGER fail_scan")
                    }
                    onNodeWithText("تلاش دوباره").performClick()
                    awaitText("واژه‌های انتخابی به کیف اضافه شدند")
                    assertEquals(2, pairSize())
                }
            }
            open(Screen.Drill("situations"), "بسته‌های مهاجرت")
            onNodeWithText("اداره مهاجرت").assertIsDisplayed()
            onNodeWithContentDescription("گزینه‌های موقعیت‌ها").performClick()
            onNodeWithText("موقعیت‌های روزمره").performClick()
            awaitText("خرید بلیت")
            onNodeWithContentDescription("گزینه‌های موقعیت‌ها").performClick()
            onNodeWithText("آلمانی در اتریش و سوئیس").performClick()
            awaitText("سوئیس · رفت‌وآمد")
            onNode(hasSetTextAction()).performTextReplacement("Fahrrad")
            onNodeWithText("سوئیس · رفت‌وآمد").performScrollTo().performClick()
            onNodeWithText("das Velo", substring = true).assertExists()
            onNodeWithText("das Fahrrad", substring = true).assertExists()
            captureThemes("regionalComparison")
            onNodeWithContentDescription("گزینه‌های موقعیت‌ها").performClick()
            onNodeWithText("موقعیت‌های شغلی").performClick()
            awaitText("پشتیبانی فناوری")
            onNode(hasSetTextAction()).performTextReplacement("Lieferschein")
            onNodeWithText("انبار و لجستیک").performScrollTo().performClick()
            onNodeWithText("برگهٔ تحویل کالا").assertExists()
            val germanTerm = onNodeWithText("Wareneingangskontrolle", substring = true, useUnmergedTree = true)
            val persianTerm = onNodeWithText("کنترل کالای ورودی", useUnmergedTree = true).performScrollTo()
            assertTrue(germanTerm.fetchSemanticsNode().boundsInRoot.bottom <=
                persianTerm.fetchSemanticsNode().boundsInRoot.top)
            captureThemes("workplacePack")
            DriverManager.getConnection("jdbc:sqlite:${database.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    fun savedLogistics() = sql.executeQuery(
                        "SELECT COUNT(*) FROM bag_word JOIN word ON word.id=word_id " +
                            "WHERE de IN ('Lieferschein','Bestandsaufnahme','Lieferadresse','Wareneingangskontrolle','Versandetikett')",
                    ).use { it.next(); it.getInt(1) }
                    assertEquals(0, savedLogistics())
                    sql.execute("CREATE TRIGGER fail_pack BEFORE INSERT ON bag_word " +
                        "WHEN (SELECT de FROM word WHERE id=NEW.word_id)='Wareneingangskontrolle' " +
                        "BEGIN SELECT RAISE(ABORT,'test'); END")
                    try {
                        onNodeWithText("افزودن به کیف لغت").performScrollTo().performClick()
                        awaitText("ذخیرهٔ گروه انجام نشد. دوباره تلاش کن.")
                        assertEquals(0, savedLogistics())
                    } finally {
                        sql.execute("DROP TRIGGER fail_pack")
                    }
                    onNodeWithText("افزودن به کیف لغت").performScrollTo().performClick()
                    awaitText("واژه‌های این موقعیت به کیف اضافه شدند")
                    assertEquals(5, savedLogistics())
                }
            }
            onNodeWithText("نمایش ۳۰ عبارت").performScrollTo().performClick()
            onNodeWithText("die Lieferung annehmen", substring = true).performScrollTo().assertIsDisplayed()
            captureThemes("workplacePhrases")
            onNodeWithText("تمرین عبارت‌های بسته").performScrollTo().performClick()
            awaitText("معنی درست را انتخاب کن")
        }
        // A separate session keeps workshop XP and progress out of the review fixtures.
        runDesktopComposeUiTest(width = width, height = height) {
            setContent { App() }
            onNodeWithTag("main-tab-LESSONS").performClick()
            fun mediaItem(title: String) = onNodeWithText(title).performScrollTo().performClick()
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
            val radio = SemanticsMatcher.expectValue(
                SemanticsProperties.Role, androidx.compose.ui.semantics.Role.RadioButton,
            )
            mediaItem("اولین سفارش در کافه")
            mediaItem("شروع تمرین‌های درس")
            val cafeAnswers = listOf(
                "چه میل دارید؟", "چای و آب", "قهوه", "آب", "möchte", "möchten",
                "bitte", "bestellen", "und", "Ein Wasser, bitte.", "Für mich einen Tee.", "Nein, danke.",
            )
            cafeAnswers.forEachIndexed { index, answer ->
                if (index == 3) {
                    for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
                        runOnIdle { prefs.update { it.copy(themeMode = theme) } }
                        snapshot("$theme-cafeListening")
                    }
                }
                onNode(radio and SemanticsMatcher("exact cafe answer") { node ->
                    node.config.getOrNull(SemanticsProperties.Text)?.any {
                        it.text.trim { c -> c in '\u2066'..'\u2069' } == answer
                    } == true
                }).performScrollTo().performClick()
                mediaItem("مرحلهٔ بعد")
            }
            awaitText("۱۲ پاسخ درست از ۱۲ سؤال")
            assertTrue(10001L in prefs.completedLessons())
            mediaItem("بازگشت به مسیر")
            mediaItem("یک چای یا یک تکه کیک؟")
            awaitText("شروع تمرین‌های درس")
            escape()
        }
        // Reference and largeText have the same image dimensions.
        File(home, "viewport.txt").writeText(viewport)
    }

    private fun ComposeUiTest.checkSourceEditor() {
        onNodeWithText("ویرایش یادداشت مبدأ", substring = true).performScrollTo().performClick()
        waitUntil(timeoutMillis = 8000) {
            onAllNodesWithText("ویرایش یادداشت").fetchSemanticsNodes().isNotEmpty()
        }
        onNode(hasSetTextAction() and hasText("Wo ist der Bahnhof?", substring = true)).assertExists()
        onNodeWithText("انصراف").performClick()
        waitUntil(timeoutMillis = 8000) {
            onAllNodesWithText("ویرایش یادداشت").fetchSemanticsNodes().isEmpty()
        }
        val body = onNodeWithText("Wo ist der Bahnhof?", substring = true)
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        body.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertEquals(androidx.compose.ui.text.style.ResolvedTextDirection.Ltr, layouts.first().getParagraphDirection(0))
    }

    private fun ComposeUiTest.verifyCoachAndReview(screens: Channel<Screen>, capture: (String) -> Unit) {
        fun waitFor(text: String) {
            waitUntil(text, timeoutMillis = 6000) {
                onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
        }
        fun open(screen: Screen, title: String) {
            assertTrue(screens.trySend(screen).isSuccess)
            waitFor(title)
        }
        fun back() = onRoot().performKeyInput { pressKey(Key.Escape) }
        fun page(screen: Screen, title: String, name: String) {
            open(screen, title)
            capture(name)
            back()
        }
        open(Screen.AiStudio("ROLEPLAY", "townhall"), "Willkommen im Bürgerbüro")
        capture("town")
        back()
        open(Screen.AiWritingCoach, "مربی نگارش")
        onNode(hasSetTextAction()).performTextReplacement("Ich mochte ein Termin vereinbaren.")
        capture("write")
        onNodeWithText("بررسی متن").performScrollTo().performClick()
        waitFor("اصلاح نگارش")
        onNodeWithText(com.kazemieh.vajehban.designsystem.components.isolateLtr("Ich möchte einen Termin vereinbaren.")).performScrollTo().assertIsDisplayed()
        capture("rewrite")
        onNodeWithText("ایجاد کارت از اشتباه").performScrollTo().performClick()
        waitFor("کارت در لایتنر است")
        onNodeWithText("کارت در لایتنر است").assertIsNotEnabled()
        onNodeWithText("پذیرش پیشنهاد").performScrollTo().performClick()
        onNode(hasSetTextAction()).assertTextContains("Sehr geehrte", substring = true)
        onNodeWithText("بازگرداندن متن قبلی").performScrollTo().performClick()
        onNode(hasSetTextAction()).assertTextContains("Ich mochte ein Termin vereinbaren.")
        onNodeWithText("بررسی متن").performScrollTo().performClick()
        onNodeWithText("پذیرش پیشنهاد").performScrollTo().performClick()
        onNode(hasSetTextAction()).performTextReplacement("Mein neuer Text.")
        onNodeWithText("بازگرداندن متن قبلی").assertDoesNotExist()
        back()
        open(Screen.AiStudio("TOOLS"), "واژه یا جملهٔ آلمانی")
        onNode(hasSetTextAction()).performTextReplacement("Ich fahre mit dem Zug.")
        onNode(hasClickAction() and hasText("تحلیل جمله")).performScrollTo().performClick()
        waitFor("mit dem Zug")
        onNodeWithText("\u2066mit dem Zug\u2069").assertExists()
        capture("syntax")
        onNode(hasSetTextAction()).performTextReplacement("Bahnhof")
        onNode(hasClickAction() and hasText("تصویر ذهنی")).performScrollTo().performClick()
        waitFor("تصویر ذهنی خودت را بنویس")
        capture("mental")
        back()
        val story = "خواندن داستان آفلاین · سفر آخر هفته"
        open(Screen.AiStudio("STORY"), story)
        capture("story")
        onNodeWithText(story).performScrollTo().performClick()
        capture("offline")
        back()
        open(Screen.Drill("speakingChallenge"), "چالش گفتاری")
        waitFor("Was kostet")
        capture("speaking")
        onNodeWithText("شروع ضبط").performClick()
        waitFor("توقف ضبط")
        onNodeWithText("توقف ضبط").performClick()
        waitFor("پخش صدای من")
        capture("speakingReplay")
        back()
        page(Screen.AiScanner, "استخراج واژه‌ها", "scannerInput")
        page(Screen.ReviewOptions("smart"), "ذخیره و شروع", "smart")
        open(Screen.ReviewSession("smart"), "نمایش معنی")
        onNodeWithText("نمایش معنی").performClick()
        capture("rating")
        back()
        page(Screen.ReviewOptions("manage"), "مدیریت کارت‌ها", "manage")
        open(Screen.ReviewOptions("night"), "مرور شبانه")
        capture("night")
        onNodeWithContentDescription("بازگشت").assertHasClickAction().assertIsDisplayed()
        onNodeWithText("کاهش روشنایی").performScrollTo().assertIsOn().performClick().assertIsOff().performClick()
        onNodeWithText("مرور بدون زمان‌سنج").performScrollTo().assertIsOn().performClick().assertIsOff()
        onNodeWithText("شروع مرور").performClick()
        waitFor("زمان باقی‌مانده")
        capture("nightTimed")
        back()
        waitFor("کاهش روشنایی")
        back()
        page(Screen.ReviewSession("handsfree"), "توقف هندزفری", "handsfree")
        page(Screen.ReviewSession("reverse", reverse = true), "یادآوری معکوس", "reverse")
    }

    private fun ComposeUiTest.verifyResourcesAndSettings(screens: Channel<Screen>, capture: (String) -> Unit, spoken: List<String>) {
        fun waitFor(text: String) {
            waitUntil(text, timeoutMillis = 6000) {
                onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
        }
        fun open(screen: Screen, title: String) {
            assertTrue(screens.trySend(screen).isSuccess)
            waitFor(title)
        }
        fun back() = onRoot().performKeyInput { pressKey(Key.Escape) }
        fun page(screen: Screen, title: String, name: String) {
            open(screen, title)
            capture(name)
            back()
        }
        fun failNoteWrite(condition: String, verify: () -> Unit) {
            val file = File(System.getProperty("user.home"), ".vajehban/vajehban_user.db")
            check(file.isFile)
            DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}").use { db ->
                db.createStatement().use { sql ->
                    sql.execute("CREATE TRIGGER note_write BEFORE $condition ON user_note BEGIN SELECT RAISE(ABORT,'test'); END")
                    try { verify() } finally { sql.execute("DROP TRIGGER note_write") }
                }
            }
        }
        open(Screen.Notes, "یادداشت جدید")
        capture("notes")
        onNodeWithText("یادداشت جدید").performClick()
        onNodeWithText("ذخیره").assertIsNotEnabled()
        val fields = onAllNodes(hasSetTextAction())
        fields[0].performTextReplacement("ایستگاه قطار")
        fields[1].performTextReplacement("Wo ist der Bahnhof?\nFahrkarte :: بلیت قطار")
        capture("newNote")
        failNoteWrite("INSERT") {
            onNodeWithText("ذخیره").performClick()
            waitFor("متن را نگه داشتیم")
            fields[0].assertTextContains("ایستگاه قطار")
            fields[1].assertTextContains("Fahrkarte", substring = true)
            onNodeWithText("متن را نگه داشتیم", substring = true).performScrollTo()
            capture("noteWriteError")
        }
        onNodeWithText("ذخیره").performClick()
        waitFor("یادداشت جدید")
        onNode(hasSetTextAction()).performTextReplacement("ایستگاه")
        onNodeWithText("ایستگاه قطار").assertIsDisplayed()
        failNoteWrite("UPDATE OF deleted_at") {
            onNodeWithContentDescription("حذف یادداشت").performClick()
            onNodeWithText("حذف").performClick()
            waitFor("حذف یادداشت انجام نشد")
            onNodeWithText("ایستگاه قطار").assertExists()
            capture("noteDeleteError")
        }
        val notesDb = File(System.getProperty("user.home"), ".vajehban/vajehban_user.db")
        DriverManager.getConnection("jdbc:sqlite:${notesDb.absolutePath}").use { db ->
            db.createStatement().use { sql ->
                onNodeWithContentDescription("حذف یادداشت").performClick()
                assertEquals(1, sql.executeUpdate("UPDATE user_note SET updated_at = updated_at + 1 WHERE title = 'ایستگاه قطار'"))
                onNodeWithText("حذف").performClick()
                waitFor("نسخهٔ فعلی را بررسی کنید")
                capture("noteDeleteConflict")
                onNodeWithText("ایستگاه قطار").performClick()
                fields[0].performTextReplacement("کپی پیش‌نویس")
                fields[1].performTextReplacement("Mein Entwurf")
                assertEquals(1, sql.executeUpdate("UPDATE user_note SET body = body || char(10) || 'Nachtrag' WHERE title = 'ایستگاه قطار'"))
                onNodeWithText("ذخیره").performClick()
                waitFor("ذخیرهٔ کپی")
                fields[1].assertTextContains("Mein Entwurf")
                capture("noteEditConflict")
                onNodeWithText("ذخیرهٔ کپی").performClick()
                waitFor("کپی پیش‌نویس")
                sql.executeQuery("SELECT title, body FROM user_note WHERE deleted_at IS NULL").use { result ->
                    val notes = buildMap { while (result.next()) put(result.getString(1), result.getString(2)) }
                    assertEquals("Mein Entwurf", notes["کپی پیش‌نویس"])
                    assertTrue(notes.getValue("ایستگاه قطار").endsWith("Nachtrag"))
                }
            }
        }
        onNode(hasSetTextAction()).performTextReplacement("ایستگاه")
        onNodeWithText("پیش‌نمایش کارت‌ها").performScrollTo().performClick()
        waitFor("یادداشت هوشمند")
        repeat(2) { onNodeWithText("پیوند کارت به یادداشت").performScrollTo().performClick() }
        onNodeWithText("محل ذخیره").performScrollTo().performClick()
        waitFor("کیف لغت")
        onNodeWithText("محل ذخیره").performClick()
        waitFor("جعبه لایتنر")
        capture("cards")
        onNodeWithText("ساخت ۱ کارت").assertIsEnabled().performClick()
        waitFor("یادداشت جدید")
        onNodeWithText("پیش‌نمایش کارت‌ها").performScrollTo().performClick()
        waitFor("یادداشت هوشمند")
        onNodeWithText("محل ذخیره").performScrollTo().performClick()
        waitFor("کیف لغت")
        capture("noteBag")
        onNodeWithText("ساخت ۱ کارت").performClick()
        waitFor("یادداشت جدید")
        back()
        open(Screen.WordBag, "Fahrkarte")
        onNodeWithText("یادداشت مبدأ").performScrollTo().performClick()
        waitFor("Wo ist der Bahnhof?")
        onNodeWithText("Wo ist der Bahnhof?", substring = true).performScrollTo()
        capture("bagSource")
        checkSourceEditor()
        back()
        open(Screen.AiStudio("ROLEPLAY", "cafe"), "Hallo und herzlich willkommen")
        capture("chat")
        onNodeWithText("پیشنهاد پاسخ").performClick()
        val consent = onNode(isToggleable() and hasText("اجازه می‌دهم", substring = true))
        consent.assertIsOff().performClick()
        onNodeWithText("ارسال").assertIsEnabled()
        onNode(hasSetTextAction()).performTextReplacement("Einen Kaffee, bitte.")
        consent.assertIsOff()
        onNodeWithText("ارسال").assertIsNotEnabled()
        capture("cafeDraft")
        onNodeWithText("ثبت نشانی در شهرداری", substring = true).performScrollTo().performClick()
        onNode(hasSetTextAction()).assertTextContains("")
        onNodeWithText("سفارش در کافه و رستوران", substring = true).performScrollTo().performClick()
        onNode(hasSetTextAction()).assertTextContains("Einen Kaffee, bitte.")
        consent.assertIsOff()
        back()
        onNodeWithContentDescription("متن‌های من").performClick()
        waitFor("افزودن متن")
        onNodeWithText("افزودن متن").performClick()
        fields.assertCountEquals(3)
        fields[1].performTextReplacement("Ein Tag in Berlin")
        fields[2].performTextReplacement("Heute bin ich in Berlin. Am Bahnhof treffe ich meine Freundin Mia.")
        onNodeWithText("ذخیره در یادداشت‌ها و مطالعه").performScrollTo().performClick()
        waitFor("متن‌خوان")
        capture("reader")
        onNodeWithText("افزودن به کیف لغت").performScrollTo().performClick()
        waitFor("به کیف لغت اضافه شد")
        onNodeWithText("به کیف لغت اضافه شد").assertIsNotEnabled()
        capture("readerSaved")
        onNodeWithContentDescription("واژهٔ بعدی").performScrollTo().performClick()
        onNodeWithText("افزودن به کیف لغت").performScrollTo().performClick()
        waitFor("به کیف لغت اضافه شد")
        onNodeWithContentDescription("واژهٔ قبلی").performScrollTo().performClick()
        onNodeWithText("به کیف لغت اضافه شد").assertIsNotEnabled()
        back()
        waitFor("۲ واژهٔ پیوندشده")
        waitFor("افزودن متن")
        onNodeWithText("Ein Tag in Berlin", substring = true).assertExists()
        capture("personal")
        onNodeWithText("افزودن متن").assertIsDisplayed().performClick()
        val longTitle = "Vom Hauptbahnhof durch die Altstadt bis zum Museum am Fluss"
        val paragraph = "Am Morgen stehen wir am Bahnhof und warten auf Mia."
        fields[1].performTextReplacement(longTitle)
        fields[2].performTextReplacement(List(16) { paragraph }.joinToString("\n") + "\n„Fahrkarte!“")
        onNodeWithText("ذخیره در یادداشت‌ها و مطالعه").performScrollTo().performClick()
        waitFor("بخش ۱ از ۳")
        onNodeWithText("بخش بعد").performClick()
        waitFor("بخش ۲ از ۳")
        back()
        waitFor(longTitle)
        onNodeWithText(longTitle).performScrollTo().performClick()
        waitFor("بخش ۲ از ۳")
        capture("resumedReader")
        onNodeWithText("بخش بعد").performClick()
        waitFor("بخش ۳ از ۳")
        val beforeReading = spoken.size
        onNodeWithContentDescription("خوانش متن").performScrollTo().performClick()
        waitUntil(timeoutMillis = 5000) { spoken.size > beforeReading }
        assertEquals("„Fahrkarte!“", spoken.last())
        capture("readerQuoted")
        onNodeWithText("بخش قبل").performClick()
        waitFor("بخش ۲ از ۳")
        back()
        waitFor("افزودن متن")
        back()
        open(Screen.Drill("everyday"), "موقعیت‌های روزمره")
        capture("everyday")
        onNodeWithText("A2").performClick()
        onNode(hasSetTextAction()).performTextReplacement("SCHLUESSEL")
        waitFor("موردی پیدا نشد")
        onNodeWithText("A1").performClick()
        onNodeWithText("موردی پیدا نشد").assertDoesNotExist()
        capture("dailyPackFilter")
        onNodeWithContentDescription("پاک کردن").performClick()
        onNode(hasSetTextAction()).performTextReplacement("در كافه")
        onNodeWithText("در کافه").performScrollTo().performClick()
        waitFor("افزودن به کیف لغت")
        onNodeWithText("افزودن به کیف لغت").performScrollTo().performClick()
        waitFor("واژه‌های این موقعیت به کیف اضافه شدند")
        onNodeWithText("واژه‌های این موقعیت به کیف اضافه شدند").assertIsNotEnabled()
        capture("packSaved")
        back()
        onNodeWithTag("main-tab-COURSES").performClick()
        onNodeWithText("اشتراک حرفه‌ای").performScrollTo().performClick()
        waitFor("طرح‌های اشتراک")
        capture("subscription")
        back()
        onNodeWithText("کلاس زنده").performScrollTo().performClick()
        waitFor("زمان‌بندی کلاس‌ها")
        capture("live")
        back()
        onNodeWithText("آلمانی برای سفر", substring = true).performScrollTo().performClick()
        waitFor("شروع تمرین سفر")
        capture("travel")
        onNodeWithContentDescription("افزودن به نشان‌ها").performClick()
        onNodeWithContentDescription("حذف از نشان‌ها").assertExists()
        onNodeWithText("مشاهدهٔ همه").performScrollTo().performClick()
        onNodeWithText("بازگشت از سفر", substring = true).performScrollTo().assertIsDisplayed()
        capture("travelAll")
        onNodeWithText("نمایش کمتر").performScrollTo().performClick()
        onNodeWithText("بازگشت از سفر", substring = true).assertDoesNotExist()
        onNodeWithContentDescription("حذف از نشان‌ها").performClick()
        back()
        open(Screen.Checkout(1), "درگاه پرداخت و تأیید خرید هنوز متصل نیست")
        capture("checkout")
        onAllNodesWithText("نیازمند استعلام").assertCountEquals(2)
        onNodeWithText("زرین‌پال").assertIsSelected()
        onNodeWithText("سامان").performScrollTo().performClick()
        onNodeWithText("سامان").assertIsSelected()
        onNodeWithText("زرین‌پال").assertIsNotSelected()
        back()
        back()
        onNodeWithTag("main-tab-HOME").performClick()
        open(Screen.SkillMap, "نقشهٔ مهارت‌ها")
        waitFor("آخرین آزمون کیف لغت")
        onNodeWithText("ترجمه · ۱ از ۲").assertExists()
        onNodeWithText("املا · ۱ از ۲").assertExists()
        onNodeWithText("شنیداری · ۲ از ۲").assertExists()
        onNodeWithText("جنسیت · ۲ از ۲").assertExists()
        capture("skills")
        back()
        open(Screen.StatsDashboard, "آمار یادگیری")
        onNodeWithText("هفته").assertIsSelected()
        capture("stats")
        onNodeWithText("ماه").performClick().assertIsSelected()
        waitFor("۳۰ روز گذشته")
        capture("statsMonth")
        onNodeWithText("سال").performClick().assertIsSelected()
        waitFor("۱۲ ماه اخیر")
        capture("statsYear")
        onNodeWithText("هفته").performClick().assertIsSelected()
        waitFor("هفت روز گذشته")
        back()
        page(Screen.StatsDetail("LEAGUE"), "لیگ و نشان‌ها", "league")
        page(Screen.Welcome, "آلمانی را در موقعیت‌های واقعی یاد بگیر", "welcome")
        open(Screen.Login, "ورود")
        capture("login")
        onNode(hasSetTextAction()).performTextReplacement("learner@bad..example")
        onNodeWithText("نشانی ایمیل را بررسی کن.").assertExists()
        onNodeWithText("ذخیره پروفایل محلی").assertIsNotEnabled()
        capture("invalidLogin")
        onNode(hasSetTextAction()).performTextReplacement("learner@example.org")
        onNodeWithText("ذخیره پروفایل محلی").assertIsEnabled()
        onNodeWithText("بازیابی حساب").performScrollTo().performClick()
        waitFor("پروفایل محلی گذرواژه ندارد")
        capture("recovery")
        back()
        waitFor("بازیابی حساب")
        onNodeWithText("بازگشت به ورود").assertDoesNotExist()
        back()
        page(Screen.SettingsDetail("privacy"), "حریم خصوصی", "privacy")
        page(Screen.WidgetOptions, "ابزارک صفحهٔ اصلی", "widget")
        open(Screen.AddWord("bag", "anki"), "ورود کارت‌های آنکی")
        onNode(hasSetTextAction()).performTextReplacement("موزه\tdas Museum\tDas Museum ist heute geöffnet.\tder Bahnhof")
        onNodeWithText("واژه آلمانی").performScrollTo().performClick()
        onNodeWithText("ستون ۴", substring = true).performClick()
        onNodeWithText("\u2066der Bahnhof\u2069").assertExists()
        onNodeWithText("واژه آلمانی").performScrollTo().performClick()
        onAllNodesWithText("Front", substring = true).onLast().performClick()
        onNodeWithText("واژه آلمانی").performScrollTo().performClick()
        onAllNodesWithText("Back", substring = true).onLast().performClick()
        onNodeWithText("\u2066das Museum\u2069").assertExists()
        capture("anki")
        onNodeWithText("ذخیره ۱ واژه").assertIsEnabled().performClick()
        waitUntil(timeoutMillis = 5000) {
            onAllNodesWithText("ورود کارت‌های آنکی").fetchSemanticsNodes().isEmpty()
        }
        page(Screen.StatsDetail("QUESTS"), "مأموریت‌های روزانه", "quests")
        open(Screen.StatsDetail("SHOP"), "فروشگاه سکه")
        waitFor("محافظ زنجیره · ۱ عدد")
        onNodeWithText("شارژ قلب‌ها", substring = true).performClick()
        onNodeWithText("قلب‌ها پر هستند").assertIsNotEnabled()
        onNodeWithText("محافظ زنجیره · ۱ عدد").performClick()
        capture("shop")
        onNodeWithText("خرید محافظ زنجیره با ۸۰ سکه").assertIsEnabled().performClick()
        waitFor("موجودی به‌روز شد")
        waitFor("محافظ زنجیره · ۲ عدد")
        back()
        open(Screen.StatsDetail("CALENDAR"), "تقویم یادگیری")
        waitFor("قبلی")
        onNodeWithText("بعدی").assertIsNotEnabled()
        capture("calendar")
        onNodeWithText("قبلی").assertIsEnabled().performClick()
        onNodeWithText("بعدی").assertIsEnabled().performClick()
        onNodeWithText("بعدی").assertIsNotEnabled()
        back()
        open(Screen.StatsDetail("WEEK"), "گزارش هفتگی")
        capture("weekly")
        onNodeWithText("شروع تمرین پیشنهادی").performScrollTo().performClick()
        waitUntil(timeoutMillis = 5000) {
            listOf("listeningCard", "sentenceBuild").any { onAllNodesWithTag("active-drill-$it").fetchSemanticsNodes().isNotEmpty() }
        }
        back()
        waitFor("گزارش هفتگی")
        back()
        open(Screen.StatsDetail("CHALLENGE"), "ساخت چالش")
        capture("challenge")
        onNodeWithText("ساخت چالش").performScrollTo().performClick()
        waitFor("نام گروه")
        onNodeWithText("ذخیره در این جلسه").assertIsNotEnabled()
        fields[0].performTextReplacement("گروه مطالعه")
        fields[1].performTextReplacement("۲۰")
        capture("draft")
        onNodeWithText("ذخیره در این جلسه").assertIsEnabled().performScrollTo().performClick()
        waitFor("مرورهای من در")
        onNodeWithText("گروه مطالعه").assertIsDisplayed()
        back()
        open(Screen.CommunityHub, "تالار تصحیح")
        capture("community")
        fields[0].performTextReplacement("Ich wohne seit zwei Jahre in Berlin.")
        fields[1].performTextReplacement("Ich wohne seit zwei Jahren in Berlin.")
        fields[2].performTextReplacement("پس از seit از داتیو استفاده می‌کنیم.")
        onNodeWithText("ذخیره در این جلسه").performScrollTo().performClick()
        waitFor("جست‌وجو در پیش‌نویس‌ها")
        fields[3].performTextReplacement("München")
        onNodeWithText("نتیجه‌ای برای «München» پیدا نشد").assertExists()
        fields[3].performTextReplacement(" داتیو ")
        onNodeWithText("پسندیدن").performScrollTo().performClick()
        onNodeWithText("لغو پسند").performScrollTo().performClick()
        onNodeWithText("پسندیدن").assertExists()
        onNodeWithText("Ich wohne seit zwei Jahren in Berlin.", substring = true).performScrollTo().performClick()
        waitFor("پیشنهاد اصلاح")
        onNodeWithText("تصحیح همتا").assertIsDisplayed()
        capture("correction")
        back()
        waitFor(" داتیو ")
        back()
        open(Screen.Register, "ثبت‌نام")
        capture("signup")
        fields[1].performTextReplacement("learner@example.org")
        onNodeWithText("ذخیره پروفایل محلی").assertIsNotEnabled()
        fields[0].performTextReplacement("زبان‌آموز")
        onNodeWithText("ذخیره پروفایل محلی").assertIsEnabled()
        capture("localForm")
        back()
        open(Screen.DailyGoal, "هدف روزانه")
        capture("goal")
        onNodeWithText("هدف‌های بیشتر").performScrollTo().performClick()
        onNode(hasSetTextAction()).performScrollTo().performTextReplacement("۰")
        onNodeWithText("ذخیره هدف").assertIsNotEnabled()
        onNode(hasSetTextAction()).performTextReplacement("۷۵")
        onNodeWithText("ذخیره هدف").assertIsEnabled()
        capture("customGoal")
        onNodeWithText("ذخیره هدف").performClick()
        waitUntil(timeoutMillis = 5000) { onAllNodesWithText("ذخیره هدف").fetchSemanticsNodes().isEmpty() }
        open(Screen.DailyGoal, "هدف روزانه")
        waitFor("۷۵ امتیاز")
        onNodeWithText("۷۵ امتیاز").assertIsSelected()
        capture("savedGoal")
        back()
        page(Screen.SettingsDetail("profile"), "حساب من", "profile")
        page(Screen.Settings, "تنظیمات", "settings")
        open(Screen.SettingsDetail("alarm"), "اعلان‌ها")
        onNode(hasText("یادآوری مرور") and isToggleable()).assertIsDisplayed()
        capture("alarm")
        onNodeWithContentDescription("۱۵ دقیقه دیرتر").performScrollTo().performClick()
        onNodeWithText("۲۰:۱۵", substring = true).assertExists()
        onNodeWithContentDescription("۱۵ دقیقه زودتر").performClick()
        onNodeWithText("۲۰:۰۰", substring = true).assertExists()
        onNode(hasText("یادآوری مرور") and isToggleable()).assertIsOff().performClick()
        for (day in listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")) {
            onNodeWithContentDescription(day).assertIsOn().performScrollTo().performClick().assertIsOff()
        }
        onNodeWithText("حداقل یک روز را انتخاب کنید.").performScrollTo().assertIsDisplayed()
        onNodeWithText("ذخیره تنظیمات").assertIsNotEnabled()
        capture("noReminderDays")
        back()
        open(Screen.SettingsDetail("alarm"), "یادآوری مرور")
        onNode(hasText("یادآوری مرور") and isToggleable()).assertIsOff()
        onNodeWithContentDescription("شنبه").assertIsOn()
        back()
        val permission = onNode(hasText("با ارسال این‌بار موافقم") and isToggleable())
        open(Screen.SettingsDetail("sync"), "همگام‌سازی")
        capture("sync")
        permission.assertIsOff().performScrollTo().performClick().assertIsOn()
        back()
        open(Screen.SettingsDetail("sync"), "همگام‌سازی")
        permission.assertIsOff()
        onNodeWithText("ارسال واژه‌ها").assertIsNotEnabled()
        back()
        page(Screen.SettingsDetail("files"), "پشتیبان و خروجی", "files")
        open(Screen.WordBag, "انتقال همه به لایتنر")
        val testDb = File(System.getProperty("user.home"), ".vajehban/vajehban_user.db")
        check(testDb.isFile)
        DriverManager.getConnection("jdbc:sqlite:${testDb.absolutePath}").use { db ->
            db.createStatement().use { sql ->
                fun ids(table: String) = sql.executeQuery("SELECT word_id FROM $table ORDER BY word_id").use { rows ->
                    buildList { while (rows.next()) add(rows.getLong(1)) }
                }
                val cards = ids("leitner_card")
                val bag = ids("bag_word")
                assertTrue(bag.size >= 2)
                sql.execute("CREATE TRIGGER fail_transfer BEFORE DELETE ON bag_word WHEN (SELECT COUNT(*) FROM bag_word) < ${bag.size} BEGIN SELECT RAISE(ABORT, 'test'); END")
                try {
                    onNodeWithText("انتقال همه به لایتنر").performClick()
                    waitFor("عملیات کامل نشد")
                    capture("transferError")
                    assertEquals(bag, ids("bag_word"))
                    assertEquals(cards, ids("leitner_card"))
                } finally {
                    sql.execute("DROP TRIGGER fail_transfer")
                }
            }
        }
        onNodeWithText("انتقال همه به لایتنر").performClick()
        waitFor("کیف خالی")
        capture("emptyBag")
        onNodeWithContentDescription("مدیریت واژه‌ها").performClick()
        onNodeWithText("تمرین سریع").assertIsDisplayed()
        onNodeWithText("افزودن واژه").performClick()
        waitFor("افزودن واژه")
        back()
        waitFor("کیف خالی")
        onNodeWithText("تمرین با واژه‌های نمونه").performClick()
        waitFor("معنی واژه چیست؟")
        back()
        waitFor("کیف خالی")
        onNodeWithText("جست‌وجو در دیکشنری").performClick()
        onNodeWithTag("main-tab-DICTIONARY").assertIsSelected()
        back()
        waitFor("کیف خالی")
        onNodeWithTag("main-tab-DICTIONARY").assertDoesNotExist()
        back()
        val cardCount = DriverManager.getConnection("jdbc:sqlite:${testDb.absolutePath}").use { db ->
            db.createStatement().use { sql ->
                sql.executeQuery("SELECT COUNT(*) FROM leitner_card").use { rows ->
                    check(rows.next())
                    rows.getInt(1)
                }
            }
        }
        open(Screen.ReviewSession(), "نمایش معنی")
        var graded = 0
        while (onAllNodesWithText("مرور امروز تمام شد").fetchSemanticsNodes().isEmpty()) {
            check(graded++ < cardCount)
            onNodeWithText("نمایش معنی").performClick()
            onNodeWithText("بلدم", substring = true).performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("نمایش معنی").fetchSemanticsNodes().isNotEmpty() ||
                    onAllNodesWithText("مرور امروز تمام شد").fetchSemanticsNodes().isNotEmpty()
            }
        }
        assertTrue(graded >= 9)
        capture("reviewDone")
        back()
        open(Screen.Explore, "کاوش در واژه‌بان")
        capture("explore")
        onNodeWithText("ابزارهای من").performScrollTo().performClick()
        onNodeWithText("اسکن متن").assertExists()
        onNodeWithText("دانلودها").assertExists()
        onNodeWithText("بستن").performClick()
        onNode(hasSetTextAction()).performTextReplacement("تلک")
        onNodeWithText("آزمون رسمی").assertExists()
        onNode(hasSetTextAction()).performTextReplacement("شبيه ساز")
        onNodeWithText("آزمون و شبیه‌ساز").assertExists()
        onNode(hasSetTextAction()).performTextReplacement("zzzzzzz")
        waitFor("منبعی با این نام پیدا نشد")
        onNodeWithContentDescription("پاک کردن").performClick()
        onNodeWithText("ظاهر و دسترس‌پذیری").assertExists()
        back()
        open(Screen.Appearance, "ظاهر برنامه")
        capture("appearance")
        val nightSwitch = onNodeWithText("زمان‌بندی تم تیره")
        nightSwitch.performScrollTo().assertIsOff().performClick().assertIsOn()
        onNodeWithContentDescription("شروع تم تیره، ۱۵ دقیقه دیرتر").performScrollTo().performClick()
        onNodeWithText("۱۸:۱۵", substring = true).assertExists()
        onNodeWithContentDescription("شروع تم روشن، ۱۵ دقیقه زودتر").performScrollTo().performClick()
        onNodeWithText("۰۶:۴۵", substring = true).assertExists()
        nightSwitch.performScrollTo().performClick()
        onNodeWithText("روشن").performScrollTo().performClick().assertIsSelected()
        onNodeWithText("انصراف").performScrollTo().performClick()
        waitUntil(timeoutMillis = 5000) { onAllNodesWithText("انتخاب تم").fetchSemanticsNodes().isEmpty() }
        open(Screen.Appearance, "ظاهر برنامه")
        onNodeWithText("تیره").assertIsSelected()
        back()
        open(Screen.Accessibility, "اعمال تنظیمات")
        capture("access")
        val speakOptions = onNodeWithText("خواندن گزینه‌های تعیین سطح با صدا")
        speakOptions.performScrollTo().assertIsOff().performClick().assertIsOn()
        onNodeWithText("اعمال تنظیمات").performClick()
        waitUntil(timeoutMillis = 5000) { onAllNodesWithText("اعمال تنظیمات").fetchSemanticsNodes().isEmpty() }
        open(Screen.Accessibility, "اعمال تنظیمات")
        speakOptions.performScrollTo().assertIsOn()
        back()
        open(Screen.PlacementTest, "شروع تعیین سطح")
        onNodeWithText("حدود ۴ دقیقه").assertExists()
        onNodeWithText("حدود ۶ دقیقه").assertExists()
        capture("placement")
        onNodeWithText("الفبا و آواها").performScrollTo().performClick()
        waitFor("همهٔ آواها")
        back()
        open(Screen.PlacementTest, "شروع تعیین سطح")
        onNodeWithText("شروع تعیین سطح").performClick()
        val options = SemanticsMatcher.expectValue(
            SemanticsProperties.Role, androidx.compose.ui.semantics.Role.RadioButton,
        )
        repeat(10) { index ->
            onNodeWithText("تعیین سطح تطبیقی").assertIsDisplayed()
            onNodeWithText("بررسی پاسخ").assertIsNotEnabled()
            val beforeSpeech = spoken.size
            val choice = onAllNodes(options).onFirst().performScrollTo()
            choice.performClick()
            waitUntil(timeoutMillis = 5000) { spoken.size > beforeSpeech }
            choice.assertIsSelected().assertTextEquals("\u2066${spoken.last()}\u2069")
            if (index == 0) capture("adaptive")
            onNodeWithText("بررسی پاسخ").performClick()
        }
        waitFor("ساخت برنامه شخصی")
        capture("placementDone")
        onNodeWithText("ساخت برنامه شخصی").performClick()
        waitFor("مهاجرت")
        capture("learnGoal")
        onNodeWithText("ادامه با مسیر", substring = true).performClick()
        waitFor("شروع تمرین امروز")
        capture("week")
        back()
        onNodeWithText("سرفصل‌های آلمانی").performScrollTo().performClick()
        capture("syllabus")
        onNodeWithTag("syllabus-level-C2").performScrollTo().performClick()
        onNodeWithTag("syllabus-lesson-16010").performScrollTo().assertHasClickAction()
        onNodeWithTag("syllabus-lesson-16011").performScrollTo().assertHasNoClickAction()
        onNodeWithTag("syllabus-level-C1").performScrollTo().performClick()
        onNodeWithTag("syllabus-lesson-15010").performScrollTo().assertHasClickAction()
        onNodeWithTag("syllabus-level-B2").performScrollTo().performClick()
        onNodeWithTag("syllabus-lesson-14010").performScrollTo().assertHasClickAction()
        onNodeWithTag("syllabus-lesson-14011").performScrollTo().assertHasNoClickAction()
        onNodeWithTag("syllabus-level-B2").performScrollTo().performClick()
        onNodeWithTag("syllabus-level-B1").performScrollTo().performClick()
        onNodeWithTag("syllabus-lesson-13010").performScrollTo().assertHasClickAction().performClick()
        waitFor("واژگان · زندگی‌نامه")
        back()
        onNodeWithTag("syllabus-lesson-13010").assertExists()
        back()
        open(Screen.AlphabetFoundations, "اوملاوت")
        onNodeWithText("اوملاوت").performScrollTo().performClick()
        onNodeWithTag("main-tab-LESSONS").assertDoesNotExist()
        capture("letters")
        back()
        onNodeWithTag("main-tab-LESSONS").assertIsSelected()
        onNodeWithTag("lesson-tracks").performScrollTo()
        onNodeWithText("آزمون‌های رسمی").performScrollTo().assertIsDisplayed().performClick()
        waitFor("تمرین ترکیبی")
        onNodeWithTag("main-tab-LESSONS").assertDoesNotExist()
        capture("exams")
        onNodeWithTag("short-family-goethe-a1").performScrollTo().performClick()
        waitFor("فرم ۲")
        onNodeWithText("فرم ۲").performClick()
        onNodeWithText("شروع تمرین").performClick()
        waitFor("Wer schreibt die Nachricht?")
        onNode(options and hasText("Jonas", substring = true)).performScrollTo().performClick()
        onNodeWithText("بعدی").performClick()
        onNode(options and hasText("vor der Sporthalle", substring = true)).performScrollTo().performClick()
        onNodeWithText("بعدی").performClick()
        onNode(options and hasText("eine blaue Flasche", substring = true)).performScrollTo().performClick()
        onNodeWithText("بعدی").performClick()
        waitFor("کارنامهٔ تمرین")
        onNodeWithText("۱۰۰", substring = true).assertExists()
        capture("shortA1Report")
        back()
        onNodeWithText("تمرین پیشرفتهٔ C2").performScrollTo().performClick()
        waitFor("نتیجه فقط عملکرد همین تمرین")
        onNodeWithText("شروع تمرین").performClick()
        waitFor("Grammatik · C2")
        for (answerIndex in 0 until 12) {
            onAllNodes(options).onFirst().performScrollTo().performClick()
            onNodeWithText("بعدی").performClick()
        }
        waitFor("Hören · C2")
        val advancedAudioStart = spoken.size
        onNodeWithText("پخش متن شنیداری").performScrollTo().performClick()
        waitUntil(timeoutMillis = 5000) { spoken.size > advancedAudioStart }
        capture("advancedC2Listening")
        back()
        open(Screen.OfficialExamSimulator("Goethe", "B1"), "تمرین شبیه‌ساز")
        capture("simulator")
        onNodeWithText("شروع تمرین").performClick()
        waitFor("نشانه‌گذاری سؤال")
        onNodeWithContentDescription("پاسخ درست").assertDoesNotExist()
        capture("goethe")
        onNodeWithText("نشانه‌گذاری سؤال").performScrollTo().performClick().assertIsOn()
        var attempts = 0
        while (onAllNodesWithText("کارنامهٔ تمرین").fetchSemanticsNodes().isEmpty()) {
            check(attempts++ < 40)
            onAllNodes(options).onFirst().performScrollTo().performClick()
            if (attempts == 1) onNodeWithContentDescription("پاسخ درست").assertExists()
            onNodeWithText("بعدی").performClick()
        }
        assertTrue(attempts >= 5)
        capture("examReport")
        onNodeWithText("تمرین اشتباه‌ها و نشان‌دارها").performScrollTo().performClick()
        waitFor("نشانه‌گذاری سؤال")
        onNodeWithText("نشانه‌گذاری سؤال").assertIsOff()
        onNodeWithText("بعدی").assertIsNotEnabled()
        onAllNodes(options).onFirst().performScrollTo().performClick()
        onNodeWithText("بعدی").assertIsEnabled()
        back()
        open(Screen.AiStudio(), "مربی هوشمند")
        capture("coach")
        onNodeWithText("مربی تلفظ").performScrollTo().performClick()
        waitFor("مقایسهٔ تلفظ")
        onNodeWithText("پخش نمونه").performScrollTo().performClick()
        capture("voiceCheck")
        onNodeWithContentDescription("نمایش ترجمه").performClick()
        onNodeWithContentDescription("بستن ترجمه").assertExists()
        onNodeWithText("واژهٔ بعد").performScrollTo().performClick()
        onNodeWithContentDescription("نمایش ترجمه").assertExists()
        back()
        waitFor("مربی هوشمند")
        back()
    }
}
