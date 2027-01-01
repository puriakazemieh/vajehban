package com.kazemieh.vajehban.composeapp

import androidx.compose.ui.input.key.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.audio.GermanTts
import com.kazemieh.vajehban.audio.audioModule
import com.kazemieh.vajehban.common.model.StudyResourceType
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.composeapp.navigation.MainTab
import com.kazemieh.vajehban.composeapp.navigation.PlatformBackHandler
import com.kazemieh.vajehban.composeapp.navigation.Screen
import com.kazemieh.vajehban.composeapp.notifications.DefaultSmartReminderScheduler
import com.kazemieh.vajehban.composeapp.notifications.SmartReminderScheduler
import com.kazemieh.vajehban.data.dataModule
import com.kazemieh.vajehban.database.DatabaseSeeder
import com.kazemieh.vajehban.database.databaseModule
import com.kazemieh.vajehban.designsystem.components.EmptyStateDashed
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanToast
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.tts_failed
import com.kazemieh.vajehban.designsystem.generated.resources.tab_courses
import com.kazemieh.vajehban.designsystem.generated.resources.tab_dictionary
import com.kazemieh.vajehban.designsystem.generated.resources.tab_home
import com.kazemieh.vajehban.designsystem.generated.resources.tab_lessons
import com.kazemieh.vajehban.designsystem.generated.resources.tab_library
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.domain.usecase.domainModule
import com.kazemieh.vajehban.feature.addword.di.addWordPresentationModule
import com.kazemieh.vajehban.feature.addword.ui.AddWordScreen
import com.kazemieh.vajehban.feature.addword.ui.QuickWordScreen
import com.kazemieh.vajehban.feature.aichat.di.aiPresentationModule
import com.kazemieh.vajehban.feature.aichat.ui.AiStudioScreen
import com.kazemieh.vajehban.feature.aichat.ui.CoachScreen
import com.kazemieh.vajehban.feature.aichat.ui.AiStudioTab
import com.kazemieh.vajehban.feature.courses.ui.CoursesScreen
import com.kazemieh.vajehban.feature.courses.ui.CoursesIntent
import com.kazemieh.vajehban.feature.courses.ui.CoursesViewModel
import com.kazemieh.vajehban.feature.courses.ui.coursesPresentationModule
import com.kazemieh.vajehban.feature.dictionary.di.dictionaryPresentationModule
import com.kazemieh.vajehban.feature.dictionary.ui.DictionaryScreen
import com.kazemieh.vajehban.feature.dictionary.ui.DictionaryViewModel
import com.kazemieh.vajehban.feature.dictionary.ui.DictionaryIntent
import com.kazemieh.vajehban.feature.dictionary.ui.WordPopupSheet
import com.kazemieh.vajehban.feature.exam.di.examPresentationModule
import com.kazemieh.vajehban.feature.exam.ui.BagExamScreen
import com.kazemieh.vajehban.feature.exam.ui.BagExamViewModel
import com.kazemieh.vajehban.feature.exam.ui.BagExamIntent
import com.kazemieh.vajehban.feature.home.di.homePresentationModule
import com.kazemieh.vajehban.feature.home.ui.HomeScreen
import com.kazemieh.vajehban.feature.home.ui.ExploreScreen
import com.kazemieh.vajehban.feature.home.ui.ExploreTarget
import com.kazemieh.vajehban.feature.home.ui.WidgetOptionsScreen
import com.kazemieh.vajehban.feature.onboarding.ui.OnboardingScreen
import com.kazemieh.vajehban.feature.onboarding.ui.OnboardingViewModel
import com.kazemieh.vajehban.feature.onboarding.ui.OnboardingIntent
import com.kazemieh.vajehban.feature.onboarding.ui.OnboardingStep
import com.kazemieh.vajehban.feature.onboarding.ui.onboardingPresentationModule
import com.kazemieh.vajehban.feature.leitner.di.leitnerPresentationModule
import com.kazemieh.vajehban.feature.leitner.ui.LeitnerScreen
import com.kazemieh.vajehban.feature.leitner.ui.ReviewOptionsScreen
import com.kazemieh.vajehban.feature.lessons.di.lessonsPresentationModule
import com.kazemieh.vajehban.feature.lessons.ui.LessonsScreen
import com.kazemieh.vajehban.feature.lessons.ui.LessonsIntent
import com.kazemieh.vajehban.feature.lessons.ui.LessonsViewModel
import com.kazemieh.vajehban.feature.library.di.libraryPresentationModule
import com.kazemieh.vajehban.feature.library.ui.LibraryScreen
import com.kazemieh.vajehban.feature.library.ui.LibraryIntent
import com.kazemieh.vajehban.feature.library.ui.LibraryCategory
import com.kazemieh.vajehban.feature.library.ui.LibraryCatalog
import com.kazemieh.vajehban.feature.lessons.ui.LessonsCatalog
import com.kazemieh.vajehban.designsystem.generated.resources.resource_missing
import com.kazemieh.vajehban.feature.lessons.ui.LessonsTrackTab
import com.kazemieh.vajehban.feature.notes.di.notesPresentationModule
import com.kazemieh.vajehban.feature.notes.ui.NotesScreen
import com.kazemieh.vajehban.feature.notes.ui.NotesViewModel
import com.kazemieh.vajehban.feature.notes.ui.NotesIntent
import com.kazemieh.vajehban.feature.practice.di.practicePresentationModule
import com.kazemieh.vajehban.feature.practice.ui.PracticeDrillScreen
import com.kazemieh.vajehban.feature.practice.ui.PracticeHubScreen
import com.kazemieh.vajehban.feature.review.di.reviewPresentationModule
import com.kazemieh.vajehban.feature.review.ui.ReviewScreen
import com.kazemieh.vajehban.feature.settings.di.settingsPresentationModule
import com.kazemieh.vajehban.feature.settings.ui.SettingsScreen
import com.kazemieh.vajehban.feature.stats.di.statsPresentationModule
import com.kazemieh.vajehban.feature.stats.ui.StatsDashboardScreen
import com.kazemieh.vajehban.feature.stats.ui.StatsTab
import com.kazemieh.vajehban.feature.wordbag.di.wordBagPresentationModule
import com.kazemieh.vajehban.feature.wordbag.ui.WordBagScreen
import com.kazemieh.vajehban.feature.wordbag.ui.WordBagViewModel
import com.kazemieh.vajehban.feature.wordbag.ui.WordBagIntent
import com.kazemieh.vajehban.leitner.AdaptiveLeitnerScheduler
import com.kazemieh.vajehban.leitner.LeitnerScheduler
import com.kazemieh.vajehban.network.networkModule
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import com.kazemieh.vajehban.preferences.preferencesModule
import com.kazemieh.vajehban.storage.storageModule
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import kotlin.time.Clock
import kotlinx.datetime.toLocalDateTime

private var koinStarted = false

private val appWiringModule = module {
    single<LeitnerScheduler> {
        val prefs = get<VajehbanPreferences>()
        AdaptiveLeitnerScheduler(algorithmProvider = { prefs.snapshot.value.srsAlgorithm })
    }
    single<SmartReminderScheduler> { DefaultSmartReminderScheduler() }
}

fun initKoin(
    studyPackUpdates: org.koin.core.module.Module? = null,
    appDeclaration: KoinAppDeclaration = {},
) {
    if (koinStarted) return
    koinStarted = true
    startKoin {
        appDeclaration()
        modules(
            databaseModule,
            dataModule,
            domainModule,
            preferencesModule,
            storageModule,
            networkModule,
            audioModule,
            appWiringModule,
            homePresentationModule,
            onboardingPresentationModule,
            leitnerPresentationModule,
            addWordPresentationModule,
            reviewPresentationModule,
            wordBagPresentationModule,
            examPresentationModule,
            dictionaryPresentationModule,
            practicePresentationModule,
            lessonsPresentationModule,
            libraryPresentationModule,
            notesPresentationModule,
            aiPresentationModule,
            statsPresentationModule,
            settingsPresentationModule,
            coursesPresentationModule,
        )
        studyPackUpdates?.let { modules(it) }
    }
}

@Composable
fun App(
    initialSharedText: String? = null,
    initialScreen: Screen? = null,
    incomingScreens: kotlinx.coroutines.flow.Flow<Screen>? = null,
    sharedTexts: kotlinx.coroutines.flow.Flow<String>? = null,
    onPickWords: (((String) -> Unit) -> Unit)? = null,
    onPickBook: (((String) -> Unit) -> Unit)? = null,
    pdfBooks: Boolean = false,
    epubBooks: Boolean = onPickBook != null && !pdfBooks,
    onPickScan: (((String) -> Unit) -> Unit)? = null,
    onPermissions: (() -> Unit)? = null,
    onPinWidget: ((String, Boolean) -> Unit)? = null,
    onExport: ((String, String) -> Unit)? = null,
    onSchedule: ((Boolean, Int, Int) -> Unit)? = null,
    onWeeklyReport: ((Boolean) -> Unit)? = null,
    onAppLock: ((Boolean) -> Unit)? = null,
    prepareMicrophone: () -> Boolean = { false },
    extendedReminders: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
) {
    val preferences = koinInject<VajehbanPreferences>()
    val seeder = koinInject<DatabaseSeeder>()
    val tts = koinInject<GermanTts>()
    val userSettings by preferences.snapshot.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        seeder.seedIfNeeded(Clock.System.now().toEpochMilliseconds())
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlayStack by remember { mutableStateOf<List<Screen>>(listOfNotNull(initialScreen)) }
    var bagReturn by remember { mutableStateOf<Pair<MainTab, List<Screen>>?>(null) }
    val activeOverlay = overlayStack.lastOrNull()
    val settingsPages = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val inSettingsFlow = overlayStack.any { it == Screen.Settings || it is Screen.SettingsDetail }
    LaunchedEffect(inSettingsFlow) {
        if (!inSettingsFlow) settingsPages.removeState("settings")
    }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    val speechFailure = stringResource(Res.string.tts_failed)
    LaunchedEffect(tts, speechFailure) {
        tts.failures.collect { toastMessage = speechFailure }
    }
    var popupWordToken by remember(initialSharedText) { mutableStateOf(initialSharedText) }
    val leitnerUseCases = koinInject<com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup>()
    val appScope = androidx.compose.runtime.rememberCoroutineScope()

    fun pushOverlay(screen: Screen) {
        if (overlayStack.lastOrNull() != screen) {
            toastMessage = null
            overlayStack = overlayStack + screen
        }
    }

    LaunchedEffect(incomingScreens) {
        incomingScreens?.collect { screen ->
            bagReturn = null
            popupWordToken = null
            pushOverlay(screen)
        }
    }

    LaunchedEffect(sharedTexts) { sharedTexts?.collect { popupWordToken = it } }

    fun popOverlay() {
        overlayStack = if (overlayStack.isNotEmpty()) overlayStack.dropLast(1) else emptyList()
    }

    fun clearOverlays() {
        bagReturn = null
        overlayStack = emptyList()
    }

    // Intercept system Back button everywhere except when resting on Home with no overlay/popup
    val dictionary = org.koin.compose.viewmodel.koinViewModel<DictionaryViewModel>()
    val dictionaryState by dictionary.state.collectAsStateWithLifecycle()
    val lessons = org.koin.compose.viewmodel.koinViewModel<LessonsViewModel>()
    val lessonState by lessons.state.collectAsStateWithLifecycle()
    val library = org.koin.compose.viewmodel.koinViewModel<com.kazemieh.vajehban.feature.library.ui.LibraryViewModel>()
    val libraryState by library.state.collectAsStateWithLifecycle()
    val courses = org.koin.compose.viewmodel.koinViewModel<CoursesViewModel>()
    val course by courses.state.collectAsStateWithLifecycle()
    val inCourse = currentTab == MainTab.COURSES && (course.selectedCourse != null ||
        course.checkoutCourse != null || course.info != null)
    val inLibrary = currentTab == MainTab.LIBRARY && libraryState.activeCategory != null
    val inLesson = currentTab == MainTab.LESSONS && (lessonState.activeTab != LessonsTrackTab.PATH || lessonState.activeLesson != null ||
        lessonState.showSyllabus || lessonState.placementRunning || lessonState.activeExamRunning || lessonState.chapter != null ||
        lessonState.choosingGoal || lessonState.showingPlan)
    val inCompound = currentTab == MainTab.DICTIONARY && dictionaryState.showCompound
    val inWord = currentTab == MainTab.DICTIONARY && (dictionaryState.selectedEntry != null || inCompound)
    val exam = org.koin.compose.viewmodel.koinViewModel<BagExamViewModel>()
    val examState by exam.state.collectAsStateWithLifecycle()
    val bag = org.koin.compose.viewmodel.koinViewModel<WordBagViewModel>()
    val bagState by bag.state.collectAsStateWithLifecycle()
    val onboarding = org.koin.compose.viewmodel.koinViewModel<OnboardingViewModel>()
    val onboardingState by onboarding.state.collectAsStateWithLifecycle()
    val notes = org.koin.compose.viewmodel.koinViewModel<NotesViewModel>()
    val noteState by notes.state.collectAsStateWithLifecycle()
    val editingSource = noteState.isEditing &&
        (activeOverlay == Screen.WordBag || activeOverlay is Screen.ReviewSession)
    val shouldHandleBack = popupWordToken != null || overlayStack.isNotEmpty() || currentTab != MainTab.HOME
    val showTabs = activeOverlay == null && !inWord && !inLibrary && !inLesson && !inCourse
    val navigateBack: () -> Unit = {
        when {
            editingSource -> notes.onIntent(NotesIntent.CancelEdit)
            popupWordToken != null -> popupWordToken = null
            overlayStack.lastOrNull() == Screen.Notes && noteState.preview != null -> notes.onIntent(NotesIntent.CancelCards)
            overlayStack.lastOrNull() == Screen.Notes && noteState.isEditing -> notes.onIntent(NotesIntent.CancelEdit)
            overlayStack.lastOrNull() == Screen.BagExam && examState.reviewing -> exam.onIntent(BagExamIntent.ToggleReview)
            overlayStack.lastOrNull() == Screen.WordBag && bagState.isStudying -> bag.onIntent(WordBagIntent.ExitFreeStudy)
            overlayStack.lastOrNull() == Screen.WordBag && bagState.editing -> bag.onIntent(WordBagIntent.ToggleEdit)
            (activeOverlay == Screen.Login || activeOverlay == Screen.Register || activeOverlay == Screen.Welcome) &&
                onboardingState.step == OnboardingStep.RECOVERY -> onboarding.onIntent(OnboardingIntent.GoTo(OnboardingStep.LOGIN))
            overlayStack.isNotEmpty() -> popOverlay()
            inCourse || (currentTab == MainTab.COURSES && (course.savedOnly || course.filterVisible || course.level != null)) ->
                courses.onIntent(CoursesIntent.Back)
            inLibrary -> {
                val detail = libraryState.selectedGrammar != null || libraryState.selectedStory != null ||
                    libraryState.selectedVideo != null || libraryState.selectedAudio != null
                library.onIntent(if (detail) LibraryIntent.CloseDetail else LibraryIntent.BackToGrid)
            }
            currentTab == MainTab.LESSONS && lessonState.companionGuide && lessonState.chapter == null ->
                lessons.onIntent(LessonsIntent.ToggleBookGuide)
            currentTab == MainTab.LESSONS && lessonState.companionMode && lessonState.chapter == null -> {
                lessons.onIntent(LessonsIntent.SelectTrack(LessonsTrackTab.PATH))
                currentTab = MainTab.LIBRARY
            }
            inLesson -> lessons.onIntent(when {
                lessonState.choosingGoal || lessonState.showingPlan -> LessonsIntent.ClosePlan
                lessonState.showSyllabus && lessonState.activeLesson == null -> LessonsIntent.ShowSyllabus
                lessonState.chapter != null -> LessonsIntent.ChapterBack
                lessonState.activeExamRunning -> LessonsIntent.CloseOfficialExam
                lessonState.placementRunning -> LessonsIntent.ClosePlacement
                lessonState.activeTab != LessonsTrackTab.PATH && lessonState.activeLesson == null -> LessonsIntent.SelectTrack(LessonsTrackTab.PATH)
                else -> LessonsIntent.CloseLesson
            })
            currentTab == MainTab.LESSONS && lessonState.onlySaved -> lessons.onIntent(LessonsIntent.ToggleSaved)
            inCompound -> dictionary.onIntent(DictionaryIntent.OpenCompound(false))
            inWord -> dictionary.onIntent(DictionaryIntent.CloseDetail)
            currentTab == MainTab.DICTIONARY && dictionaryState.historyOnly -> dictionary.onIntent(DictionaryIntent.ToggleHistory)
            currentTab == MainTab.DICTIONARY && dictionaryState.filtersVisible -> dictionary.onIntent(DictionaryIntent.ToggleFilters)
            currentTab == MainTab.DICTIONARY && bagReturn != null -> {
                val (tab, stack) = checkNotNull(bagReturn)
                bagReturn = null
                currentTab = tab
                overlayStack = stack
            }
            currentTab != MainTab.HOME -> currentTab = MainTab.HOME
        }
    }

    PlatformBackHandler(enabled = shouldHandleBack, onBack = navigateBack)

    fun selectTab(tab: MainTab) {
        currentTab = tab
        clearOverlays()
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            toastMessage = null
        }
    }

    val appearance = if (activeOverlay == Screen.Appearance) {
        val settings = org.koin.compose.viewmodel.koinViewModel<com.kazemieh.vajehban.feature.settings.ui.SettingsViewModel>()
        settings.state.collectAsStateWithLifecycle().value
    } else null
    val mode = appearance?.preview ?: userSettings.themeMode
    val schedule = appearance?.night ?: userSettings.night
    val dark = if (schedule.enabled) {
        val instant by remember {
            kotlinx.coroutines.flow.flow {
                while (true) {
                    emit(Clock.System.now())
                    delay(60_000L - Clock.System.now().toEpochMilliseconds().mod(60_000L))
                }
            }
        }.collectAsStateWithLifecycle(initialValue = Clock.System.now())
        schedule.solarCoordinates?.let { com.kazemieh.vajehban.domain.usecase.isSolarNight(it, instant) }
            ?: schedule.darkAt(localMinute(instant), mode.isDark(isSystemInDarkTheme()))
    } else mode.isDark(isSystemInDarkTheme())
    LaunchedEffect(dark) { onThemeChanged(dark) }
    VajehbanTheme(
        darkTheme = dark,
        fontScale = userSettings.fontScale,
        highContrast = userSettings.highContrast,
        reducedMotion = userSettings.reducedMotion,
    ) {
        val colors = VajehbanTheme.colors
        val focusManager = LocalFocusManager.current
        // Removed controls can leave the window without a key event target.
        val shellFocus = remember { FocusRequester() }
        var hasFocus by remember { mutableStateOf(false) }
        LaunchedEffect(hasFocus) {
            if (!hasFocus) shellFocus.requestFocus()
        }
        val tabFocus = remember { MainTab.entries.associateWith { FocusRequester() } }
        val tabTitle = stringResource(currentTab.label())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.outerBackground)
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    if (event.key == Key.Escape && shouldHandleBack) {
                        navigateBack()
                        return@onKeyEvent true
                    }
                    if (!showTabs || popupWordToken != null || !event.isAltPressed ||
                        event.isCtrlPressed || event.isMetaPressed || event.isShiftPressed
                    ) return@onKeyEvent false
                    val target = tabForShortcut(event.key) ?: return@onKeyEvent false
                    tabFocus.getValue(target).requestFocus()
                    selectTab(target)
                    true
                }
                .focusRequester(shellFocus)
                .onFocusChanged { hasFocus = it.hasFocus }
                .focusTarget(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .background(colors.background)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
            // Preserve each tab's state while removing covered controls from traversal.
            val covered = activeOverlay != null || popupWordToken != null
            LaunchedEffect(covered) {
                if (covered) focusManager.clearFocus(force = true)
            }
            val behindOverlay = if (activeOverlay == null) Modifier else Modifier.layout { measurable, constraints ->
                val content = measurable.measure(constraints)
                layout(content.width, content.height) { /* Keep composed but not placed. */ }
            }
            Column(modifier = Modifier.fillMaxSize()
                .then(if (covered) Modifier.clearAndSetSemantics { } else Modifier)
                .then(behindOverlay)) {
                // Main Content Area
                Box(modifier = Modifier.weight(1f).fillMaxWidth()
                    .semantics { if (showTabs) paneTitle = tabTitle }) {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            onSpeak = { tts.speak(it) },
                            lessonTitle = lessonState.currentLesson?.title,
                            lessonLevel = lessonState.currentLesson?.level,
                            lessonNumber = lessonState.currentLesson?.let { current ->
                                lessonState.units.firstNotNullOfOrNull { unit ->
                                    unit.lessons.indexOfFirst { it.id == current.id }.takeIf { it >= 0 }?.plus(1)
                                }
                            },
                            onOpenExplore = { pushOverlay(Screen.Explore) },
                            onOpenLeitner = { pushOverlay(Screen.LeitnerHome) },
                            onOpenWordBag = { pushOverlay(Screen.WordBag) },
                            onStartReview = { pushOverlay(Screen.ReviewSession()) },
                            onOpenLessons = {
                                val state = lessons.state.value
                                if (state.activeLesson == null && !state.placementRunning && !state.activeExamRunning) {
                                    state.currentLesson?.let { lessons.onIntent(LessonsIntent.OpenLesson(it)) }
                                }
                                currentTab = MainTab.LESSONS
                            },
                            onOpenPracticeHub = { pushOverlay(Screen.PracticeHub) },
                            onOpenDrill = { id -> pushOverlay(Screen.Drill(id)) },
                            onOpenSettings = { pushOverlay(Screen.Settings) },
                            onOpenStats = { pushOverlay(Screen.StatsDashboard) },
                            onShowToast = { toastMessage = it },
                        )
                        MainTab.LESSONS -> LessonsScreen(
                            onCloseBooks = { currentTab = MainTab.LIBRARY },
                            onOpenResource = { resource ->
                                val destination = when (resource.type) {
                                    StudyResourceType.Grammar -> Screen.GrammarDetail(resource.id)
                                    StudyResourceType.Reading -> Screen.ReadingDetail(resource.id, bilingual = true)
                                    StudyResourceType.Listening -> Screen.PodcastDetail(resource.id)
                                }
                                pushOverlay(destination)
                            },
                            viewModel = lessons,
                            onOpenDrill = { pushOverlay(Screen.Drill(it)) },
                            onRecordSound = { pushOverlay(Screen.Drill("voiceCheck", pronunciationSample = it)) },
                            onPlayTts = { tts.speak(it) },
                            onStopTts = { tts.stop() },
                            onShowToast = { toastMessage = it },
                        )
                        MainTab.LIBRARY -> LibraryScreen(
                            onPickText = onPickBook ?: onPickWords,
                            epubSupported = onPickBook != null && epubBooks,
                            pdfSupported = pdfBooks,
                            imageScan = onPickScan != null,
                            onScanPage = { pushOverlay(Screen.AiScanner) },
                            viewModel = library,
                            onStopTts = { tts.stop() },
                            onOpenWordPopup = { token -> popupWordToken = token },
                            onPlayTts = { text, speed -> tts.speak(text, speed) },
                            onTrackedSpeech = if (tts.supportsTrackedSpeech) tts::speakAndWait else null,
                            onOpenDrill = { id -> pushOverlay(Screen.Drill(id)) },
                            onNavigateToBooks = {
                                lessons.onIntent(LessonsIntent.CompanionBooks)
                                currentTab = MainTab.LESSONS
                            },
                            onNavigateToNotes = { pushOverlay(Screen.Notes) },
                            onNavigateToPracticeHub = { pushOverlay(Screen.PracticeHub) },
                            onNavigateToAiChat = { pushOverlay(Screen.AiStudio()) },
                            onShowToast = { toastMessage = it },
                        )
                        MainTab.COURSES -> CoursesScreen(
                            viewModel = courses,
                            onPractice = { pushOverlay(Screen.Drill(it)) },
                            onShowToast = { toastMessage = it },
                        )
                        MainTab.DICTIONARY -> DictionaryScreen(
                            viewModel = dictionary,
                            onPlayTts = { tts.speak(it) },
                            onShowToast = { toastMessage = it },
                        )
                    }
                }

                // 5-Tab Bottom Bar (hidden when any overlay is open)
                if (showTabs) {
                    VajehbanNavigationBar(
                        currentTab = currentTab,
                        onSelectTab = ::selectTab,
                        tabFocus = tabFocus,
                    )
                }
            }

            // Full-Screen Overlay Layer
            val overlay = activeOverlay
            if (overlay != null) {
                when (overlay) {
                    is Screen.LeitnerHome -> LeitnerScreen(
                        onNavigateBack = { popOverlay() },
                        onStartReview = { mode, boxNum ->
                            if (mode in setOf("night", "smart", "manage")) pushOverlay(Screen.ReviewOptions(mode))
                            else pushOverlay(Screen.ReviewSession(mode, boxNum))
                        },
                        onOpenAddWord = { pushOverlay(Screen.AddWord("leitner")) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.WordBag -> WordBagScreen(
                        notes = noteState.notes,
                        onEditSource = { notes.onIntent(NotesIntent.Edit(it)) },
                        viewModel = bag, onSpeak = { tts.speak(it) },
                        onDictionary = {
                            bagReturn = currentTab to overlayStack
                            overlayStack = emptyList()
                            currentTab = MainTab.DICTIONARY
                        },
                        onNavigateBack = { popOverlay() },
                        onOpenAddWord = { pushOverlay(Screen.AddWord("bag")) },
                        onStartExam = { pushOverlay(Screen.BagExam) },
                        onStartReview = { pushOverlay(Screen.ReviewSession("bag")) },
                        onOpenPracticeHub = { pushOverlay(Screen.PracticeHub) },
                        onShowToast = { toastMessage = it },
                    )
                    Screen.WidgetOptions -> WidgetOptionsScreen(
                        onPin = onPinWidget, onBack = { popOverlay() },
                    )
                    is Screen.QuickWord -> QuickWordScreen(
                        vm = org.koin.compose.viewmodel.koinViewModel(key = "quick-${overlayStack.size}"),
                        onSpeak = { tts.speak(it) },
                        text = overlay.text, onBack = { popOverlay() }, toast = { toastMessage = it },
                    )
                    is Screen.AddWord -> AddWordScreen(
                        onSpeak = { tts.speak(it) },
                        importOnly = overlay.initialMode == "anki",
                        startBulk = overlay.initialMode == "csv",
                        onPickWords = onPickWords,
                        initialDest = overlay.dest,
                        onNavigateBack = { popOverlay() },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.ReviewOptions -> ReviewOptionsScreen(
                        kind = overlay.kind,
                        onBack = { popOverlay() },
                        onSpeak = { tts.speak(it) },
                        onStart = { kind, options ->
                            val manage = kind == "manage"
                            pushOverlay(Screen.ReviewSession(
                                mode = kind,
                                autoSpeak = !manage && options.speak,
                                reverse = !manage && options.reverse,
                                selectedIds = if (manage) options.selected.toList() else emptyList(),
                                dimNight = kind == "night" && options.dimNight,
                                timedNight = kind == "night" && !options.untimedNight,
                            ))
                        },
                    )
                    is Screen.ReviewSession -> ReviewScreen(
                        notes = noteState.notes,
                        onEditSource = { notes.onIntent(NotesIntent.Edit(it)) },
                        autoSpeak = overlay.autoSpeak,
                        dimNight = overlay.dimNight,
                        timedNight = overlay.timedNight,
                        reverse = overlay.reverse,
                        selectedIds = overlay.selectedIds,
                        onStopSpeech = { tts.stop() },
                        onHome = { clearOverlays(); currentTab = MainTab.HOME },
                        mode = overlay.mode,
                        boxNum = overlay.boxNum,
                        onNavigateBack = { popOverlay() },
                        onSpeakGerman = { text -> tts.speak(text) },
                    )
                    is Screen.BagExam -> BagExamScreen(
                        viewModel = exam,
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { text -> tts.speak(text) },
                    )
                    is Screen.PracticeHub -> PracticeHubScreen(
                        onClose = { popOverlay() },
                        onOpenDrill = { id -> pushOverlay(Screen.Drill(id)) },
                        onStartReviewMode = { mode -> pushOverlay(Screen.ReviewSession(mode)) },
                    )
                    is Screen.Drill -> PracticeDrillScreen(
                        drillType = overlay.type,
                        pronunciationSample = overlay.pronunciationSample,
                        prepareMicrophone = prepareMicrophone,
                        onSlowTts = { tts.speak(it, 0.7f) },
                        stopAudio = { tts.stop() },
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { text -> tts.speak(text) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.Notes -> NotesScreen(
                        viewModel = notes,
                        onNavigateBack = { popOverlay() },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.AiStudio, is Screen.AiWritingCoach, is Screen.AiScanner ->
                        if (overlay is Screen.AiStudio && overlay.mode == "menu") CoachScreen(
                            onBack = { popOverlay() },
                            onTool = { pushOverlay(Screen.AiStudio(it.name)) },
                            onVoice = { pushOverlay(Screen.Drill("voiceCheck")) },
                        ) else AiStudioScreen(
                        onVoiceChallenge = { pushOverlay(Screen.Drill("speakingChallenge")) },
                        onPickScan = onPickScan,
                        onUseBookText = if (overlay == Screen.AiScanner && inLibrary &&
                            libraryState.activeCategory == LibraryCategory.IMPORT && libraryState.importBodyDe.isBlank()
                        ) { text ->
                            library.onIntent(LibraryIntent.BookText(text))
                            popOverlay()
                        } else null,
                        initialScenarioId = (overlay as? Screen.AiStudio)?.scenarioId,
                        initialTab = when (overlay) {
                            Screen.AiWritingCoach -> AiStudioTab.WRITING
                            Screen.AiScanner -> AiStudioTab.SCANNER
                            else -> AiStudioTab.entries.find { it.name == (overlay as? Screen.AiStudio)?.mode }
                                ?: AiStudioTab.ROLEPLAY
                        },
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { tts.speak(it) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.StatsDashboard, is Screen.StatsDetail, is Screen.CommunityHub, is Screen.SkillMap -> StatsDashboardScreen(
                        section = when (overlay) {
                            is Screen.StatsDetail -> StatsTab.entries.firstOrNull { it.name == overlay.section } ?: StatsTab.OVERVIEW
                            Screen.CommunityHub -> StatsTab.COMMUNITY
                            Screen.SkillMap -> StatsTab.SKILLS
                            else -> StatsTab.OVERVIEW
                        },
                        onOpen = { pushOverlay(Screen.StatsDetail(it.name)) },
                        draftId = (overlay as? Screen.StatsDetail)?.draftId,
                        onReadDraft = { pushOverlay(Screen.StatsDetail(StatsTab.COMMUNITY.name, it)) },
                        onPractice = { pushOverlay(Screen.Drill(it)) },
                        weeklyReportEnabled = userSettings.weeklyReportNotification,
                        onWeeklyReport = onWeeklyReport,
                        onNavigateBack = { popOverlay() },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.WordOfDay -> PracticeDrillScreen(
                        drillType = "wordday",
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { text -> tts.speak(text) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.Families -> PracticeDrillScreen(
                        drillType = "families",
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { text -> tts.speak(text) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.Situations -> PracticeDrillScreen(
                        drillType = "situations",
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { text -> tts.speak(text) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.MistakesClinic -> PracticeDrillScreen(
                        drillType = "mistakes",
                        onNavigateBack = { popOverlay() },
                        onPlayTts = { text -> tts.speak(text) },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.PlacementTest, is Screen.AlphabetFoundations,
                    is Screen.OfficialExamSimulator, is Screen.LessonExercise -> {
                        val missing = stringResource(Res.string.resource_missing)
                        LaunchedEffect(overlay) {
                            val state = lessons.state.value
                            // Keep an existing attempt intact when a second link arrives.
                            if (!state.activeExamRunning && !state.placementRunning && state.activeLesson == null &&
                                state.chapter == null && !state.showingPlan && !state.choosingGoal) {
                                if (state.showSyllabus) lessons.onIntent(LessonsIntent.ShowSyllabus)
                                val track = when (overlay) {
                                    is Screen.AlphabetFoundations -> LessonsTrackTab.ALPHABET
                                    is Screen.OfficialExamSimulator -> LessonsTrackTab.EXAMS
                                    else -> LessonsTrackTab.PATH
                                }
                                lessons.onIntent(LessonsIntent.SelectTrack(track))
                                when (overlay) {
                                    is Screen.PlacementTest -> lessons.onIntent(LessonsIntent.StartPlacement)
                                    is Screen.LessonExercise -> {
                                        val lesson = state.units.flatMap { it.lessons }.find { it.id == overlay.lessonId }
                                        if (lesson == null) toastMessage = missing
                                        else lessons.onIntent(LessonsIntent.OpenLesson(lesson))
                                    }
                                    is Screen.OfficialExamSimulator -> {
                                        val exam = LessonsCatalog.examFamily(overlay.examType, overlay.level)
                                        if (exam == null) toastMessage = missing
                                        else {
                                            lessons.onIntent(LessonsIntent.ConfigureExam(exam))
                                            lessons.onIntent(LessonsIntent.ExamLevel(overlay.level.uppercase()))
                                        }
                                    }
                                    else -> Unit
                                }
                            }
                            currentTab = MainTab.LESSONS
                            clearOverlays()
                        }
                    }
                    is Screen.GrammarDetail, is Screen.ReadingDetail, is Screen.PodcastDetail,
                    is Screen.SongDetail, is Screen.VideoPlayer, is Screen.BookDetail -> {
                        val missing = stringResource(Res.string.resource_missing)
                        LaunchedEffect(overlay) {
                            tts.stop()
                            if (overlay is Screen.BookDetail) {
                                lessons.onIntent(LessonsIntent.CompanionBooks)
                                val chapter = LessonsCatalog.bookChapter(overlay.bookId, lessons.state.value.lastChapterId)
                                if (chapter == null) toastMessage = missing
                                else lessons.onIntent(LessonsIntent.OpenChapter(chapter))
                                currentTab = MainTab.LESSONS
                            } else {
                                val request = overlay.libraryResource()
                                library.onIntent(request)
                                if (request.detail == null) toastMessage = missing
                                currentTab = MainTab.LIBRARY
                            }
                            clearOverlays()
                        }
                    }
                    is Screen.CourseDetail, is Screen.Checkout -> {
                        LaunchedEffect(overlay) {
                            val id = if (overlay is Screen.CourseDetail) overlay.courseId else (overlay as Screen.Checkout).courseId
                            courses.state.value.courses.find { it.id == "c$id" }?.let {
                                courses.onIntent(CoursesIntent.OpenCourse(it))
                                if (overlay is Screen.Checkout) courses.onIntent(CoursesIntent.StartCheckout(it))
                            }
                            currentTab = MainTab.COURSES
                            clearOverlays()
                        }
                    }
                    is Screen.Explore -> ExploreScreen(
                        onBack = { popOverlay() },
                        onOpen = { target ->
                            when (target) {
                                ExploreTarget.Lessons -> {
                                    lessons.onIntent(LessonsIntent.SelectTrack(LessonsTrackTab.PATH))
                                    clearOverlays()
                                    currentTab = MainTab.LESSONS
                                }
                                ExploreTarget.Library -> {
                                    clearOverlays()
                                    currentTab = MainTab.LIBRARY
                                }
                                ExploreTarget.Exams -> {
                                    lessons.onIntent(LessonsIntent.SelectTrack(LessonsTrackTab.EXAMS))
                                    currentTab = MainTab.LESSONS
                                    clearOverlays()
                                }
                                ExploreTarget.Appearance -> pushOverlay(Screen.Appearance)
                                ExploreTarget.Scanner -> pushOverlay(Screen.AiScanner)
                                ExploreTarget.Tools -> Unit // Handled locally by the exploration panel.
                                ExploreTarget.Downloads -> {
                                    library.onIntent(LibraryIntent.OpenResource(
                                        com.kazemieh.vajehban.feature.library.ui.LibraryCategory.DOWNLOADS, null,
                                    ))
                                    currentTab = MainTab.LIBRARY
                                    clearOverlays()
                                }
                                ExploreTarget.Media -> {
                                    library.onIntent(LibraryIntent.OpenCategory(com.kazemieh.vajehban.feature.library.ui.LibraryCategory.MEDIA))
                                    currentTab = MainTab.LIBRARY
                                    clearOverlays()
                                }
                                ExploreTarget.Situations -> pushOverlay(Screen.Drill("situations"))
                                ExploreTarget.League -> pushOverlay(Screen.StatsDetail(StatsTab.LEAGUE.name))
                                ExploreTarget.Access -> pushOverlay(Screen.Accessibility)
                                ExploreTarget.Practice -> pushOverlay(Screen.PracticeHub)
                                ExploreTarget.Notes -> pushOverlay(Screen.Notes)
                                ExploreTarget.Leitner -> pushOverlay(Screen.LeitnerHome)
                                ExploreTarget.Stats -> pushOverlay(Screen.StatsDashboard)
                                ExploreTarget.Coach -> pushOverlay(Screen.AiStudio())
                                ExploreTarget.Settings -> pushOverlay(Screen.Settings)
                                ExploreTarget.Widget -> pushOverlay(Screen.WidgetOptions)
                                ExploreTarget.Quick -> pushOverlay(Screen.QuickWord())
                                ExploreTarget.Anki -> pushOverlay(Screen.AddWord("bag", "anki"))
                                ExploreTarget.Welcome -> pushOverlay(Screen.Welcome)
                            }
                        },
                    )
                    is Screen.Accessibility, is Screen.DailyGoal ->
                        com.kazemieh.vajehban.feature.settings.ui.PreferenceScreen(
                            isGoal = overlay == Screen.DailyGoal,
                            onBack = { popOverlay() },
                        )
                    is Screen.Appearance -> com.kazemieh.vajehban.feature.settings.ui.AppearanceScreen(
                        onAccess = { pushOverlay(Screen.Accessibility) },
                        onBack = { popOverlay() },
                    )
                    is Screen.Settings, is Screen.SettingsDetail -> settingsPages.SaveableStateProvider("settings") {
                        SettingsScreen(
                            section = (overlay as? Screen.SettingsDetail)?.key,
                            onOpenSection = { pushOverlay(Screen.SettingsDetail(it)) },
                            onExport = onExport,
                            onImport = { pushOverlay(Screen.AddWord("bag", "csv")) },
                            onSchedule = onSchedule,
                            onAppLock = onAppLock,
                            extendedReminders = extendedReminders,
                            onPermissions = onPermissions,
                            onStats = { pushOverlay(Screen.StatsDashboard) },
                            onOpenAppearance = { pushOverlay(Screen.Appearance) },
                            onOpenAccessibility = { pushOverlay(Screen.Accessibility) },
                            onOpenDailyGoal = { pushOverlay(Screen.DailyGoal) },
                            onNavigateBack = { popOverlay() },
                            onOpenOnboarding = { pushOverlay(Screen.Welcome) },
                            onLeague = { pushOverlay(Screen.StatsDetail(StatsTab.LEAGUE.name)) },
                            onCourses = { currentTab = MainTab.COURSES; clearOverlays() },
                            onShowToast = { toastMessage = it },
                        )
                    }
                    is Screen.Welcome, is Screen.Login, is Screen.Register -> OnboardingScreen(
                        viewModel = onboarding,
                        initialStep = when (overlay) {
                            Screen.Login -> OnboardingStep.LOGIN
                            Screen.Register -> OnboardingStep.SIGNUP
                            else -> OnboardingStep.WELCOME
                        },
                        onFinished = { popOverlay() },
                        onShowToast = { toastMessage = it },
                    )
                    is Screen.Home,
                    is Screen.Lessons,
                    is Screen.Library,
                    is Screen.Courses,
                    is Screen.Dictionary,
                    -> {
                        LaunchedEffect(overlay) {
                            MainTab.entries.firstOrNull { it.route == overlay }?.let { currentTab = it }
                            clearOverlays()
                        }
                    }
                }
            }

            // Keep the card composed so returning from the editor does not reload the review queue.
            if (editingSource) {
                val dismiss = { notes.onIntent(NotesIntent.CancelEdit) }
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = dismiss,
                    properties = androidx.compose.ui.window.DialogProperties(
                        usePlatformDefaultWidth = false,
                        dismissOnClickOutside = false,
                    ),
                ) {
                    NotesScreen(
                        viewModel = notes,
                        onNavigateBack = dismiss,
                        onShowToast = { toastMessage = it },
                    )
                }
            }

            val popup = popupWordToken
            if (popup != null) {
                WordPopupSheet(
                    token = popup,
                    onDismiss = { popupWordToken = null },
                    onSpeak = { tts.speak(it) },
                    onAddToLeitner = { de, fa, art, sourceRef ->
                        appScope.launch {
                            leitnerUseCases.addWord(
                                com.kazemieh.vajehban.common.model.Word(de = de, fa = fa, article = art, sourceRef = sourceRef, tags = listOf("پاپ‌آپ")),
                                toBag = false,
                                nowMillis = Clock.System.now().toEpochMilliseconds(),
                            )
                            toastMessage = "«$de» به جعبه ۱ لایتنر اضافه شد"
                        }
                    },
                    onAddToBag = { de, fa, art, sourceRef ->
                        appScope.launch {
                            leitnerUseCases.addWord(
                                com.kazemieh.vajehban.common.model.Word(de = de, fa = fa, article = art, sourceRef = sourceRef, tags = listOf("پاپ‌آپ")),
                                toBag = true,
                                nowMillis = Clock.System.now().toEpochMilliseconds(),
                            )
                            toastMessage = "«$de» به کیف لغت اضافه شد"
                        }
                    },
                )
            }

            VajehbanToast(
                message = toastMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp).padding(bottom = 78.dp),
            )
            }
        }
    }
}

internal fun Screen.libraryResource(): LibraryIntent.OpenResource = when (this) {
    is Screen.GrammarDetail -> LibraryIntent.OpenResource(LibraryCategory.GRAMMAR,
        LibraryCatalog.grammarTopics.find { it.id == topicId }?.let(LibraryIntent::OpenGrammar))
    is Screen.ReadingDetail -> LibraryIntent.OpenResource(LibraryCategory.READING,
        LibraryCatalog.stories.find { it.id == textId }?.let(LibraryIntent::OpenStory), bilingual = bilingual)
    is Screen.PodcastDetail -> LibraryIntent.OpenResource(LibraryCategory.AUDIO,
        LibraryCatalog.audioItems.find { it.id == episodeId }?.let(LibraryIntent::OpenAudio))
    is Screen.SongDetail -> LibraryIntent.OpenResource(LibraryCategory.AUDIO,
        LibraryCatalog.audioItems.find { it.id == songId }?.let(LibraryIntent::OpenAudio), exercise = lyricsGame)
    is Screen.VideoPlayer -> LibraryIntent.OpenResource(LibraryCategory.VIDEO,
        LibraryCatalog.videos.find { it.id == videoId }?.let(LibraryIntent::OpenVideo))
    else -> error("Expected a library destination")
}

internal fun tabForShortcut(key: Key): MainTab? = when (key) {
    Key.One -> MainTab.HOME
    Key.Two -> MainTab.LESSONS
    Key.Three -> MainTab.LIBRARY
    Key.Four -> MainTab.COURSES
    Key.Five -> MainTab.DICTIONARY
    else -> null
}

private fun MainTab.label() = when (this) {
    MainTab.HOME -> Res.string.tab_home
    MainTab.LESSONS -> Res.string.tab_lessons
    MainTab.LIBRARY -> Res.string.tab_library
    MainTab.COURSES -> Res.string.tab_courses
    MainTab.DICTIONARY -> Res.string.tab_dictionary
}

@Composable
fun VajehbanNavigationBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    tabFocus: Map<MainTab, FocusRequester> = remember { MainTab.entries.associateWith { FocusRequester() } },
) {
    val colors = VajehbanTheme.colors
    val tabs = listOf(
        Triple(MainTab.HOME, stringResource(MainTab.HOME.label()), VajehbanIcons.TabHome),
        Triple(MainTab.LESSONS, stringResource(MainTab.LESSONS.label()), VajehbanIcons.Path),
        Triple(MainTab.LIBRARY, stringResource(MainTab.LIBRARY.label()), VajehbanIcons.Shelves),
        Triple(MainTab.COURSES, stringResource(MainTab.COURSES.label()), VajehbanIcons.TabLessons),
        Triple(MainTab.DICTIONARY, stringResource(MainTab.DICTIONARY.label()), VajehbanIcons.Lexicon),
    )
    Column(modifier = Modifier.fillMaxWidth().background(colors.card)) {
        HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { (tab, label, icon) ->
                var focused by remember(tab) { mutableStateOf(false) }
                val selected = tab == currentTab
                val tint = if (selected) colors.brand else colors.textMuted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(17.dp))
                        .background(if (selected) colors.lavender else colors.surface)
                        .testTag("main-tab-${tab.name}")
                        .focusRequester(tabFocus.getValue(tab))
                        .onFocusChanged { focused = it.isFocused }
                        .then(if (focused) Modifier.border(2.dp, colors.brand, RoundedCornerShape(17.dp)) else Modifier)
                        .selectable(selected, role = androidx.compose.ui.semantics.Role.Tab) { onSelectTab(tab) }
                        .padding(horizontal = 2.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp),
                    )
                    androidx.compose.foundation.text.BasicText(
                        text = label,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                            color = tint, fontSize = 11.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        ),
                        maxLines = 1,
                        autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                            minFontSize = 8.5.sp, maxFontSize = 11.sp, stepSize = 0.5.sp,
                        ),
                    )
                }
            }
        }
    }
}

private fun localMinute(instant: kotlin.time.Instant): Int {
    val local = instant.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
    return local.hour * 60 + local.minute
}
