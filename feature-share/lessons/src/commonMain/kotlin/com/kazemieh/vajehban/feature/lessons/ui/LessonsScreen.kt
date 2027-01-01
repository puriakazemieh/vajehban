package com.kazemieh.vajehban.feature.lessons.ui

import com.kazemieh.vajehban.designsystem.components.AnswerChoice
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.layoutId
import com.kazemieh.vajehban.designsystem.components.QuestionColumn
import com.kazemieh.vajehban.designsystem.components.QuestionPart
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel
import com.kazemieh.vajehban.common.model.StudyResourceType

@Composable
fun LessonsScreen(
    onOpenDrill: (String) -> Unit,
    onPlayTts: (String) -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: LessonsViewModel = koinViewModel(),
    onCloseBooks: (() -> Unit)? = null,
    onOpenResource: (com.kazemieh.vajehban.common.model.StudyResource) -> Unit,
    onStopTts: () -> Unit = {},
    onRecordSound: (String) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    val saveError = stringResource(Res.string.chapter_save_failed)
    LaunchedEffect(viewModel, saveError) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LessonsEffect.SaveFailed -> onShowToast(saveError)
                is LessonsEffect.Drill -> onOpenDrill(effect.id)
                is LessonsEffect.PlayTts -> onPlayTts(effect.text)
                is LessonsEffect.RecordSound -> onRecordSound(effect.sample)
                is LessonsEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when {
            state.choosingGoal || state.showingPlan -> StudyPlanScreen(state, viewModel::onIntent)
            state.chapter != null -> ChapterScreen(state, viewModel::onIntent)
            state.activeLesson != null -> LessonRunnerView(state, viewModel::onIntent)
            state.showSyllabus -> SyllabusScreen(state, viewModel::onIntent)
            state.placementRunning -> PlacementView(state, viewModel::onIntent)
            state.activeExamRunning -> OfficialExamView(state, viewModel::onIntent, onStopTts)
            state.activeTab == LessonsTrackTab.TEXTBOOKS -> TextbooksScreen(state, viewModel::onIntent) {
                viewModel.onIntent(LessonsIntent.SelectTrack(LessonsTrackTab.PATH))
                if (state.companionMode) onCloseBooks?.invoke()
            }
            state.activeTab != LessonsTrackTab.PATH -> TrackDetail(state, viewModel::onIntent)
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    com.kazemieh.vajehban.designsystem.components.TabHeading(
                        stringResource(if (state.onlySaved) Res.string.path_saved else Res.string.learning_path),
                        stringResource(if (state.onlySaved) Res.string.learning_path else Res.string.path_saved),
                        active = state.onlySaved,
                    ) { viewModel.onIntent(LessonsIntent.ToggleSaved) }

                    when (state.activeTab) {
                        LessonsTrackTab.PATH -> {
                            if (!state.onlySaved) SceneImage(Res.drawable.vb_scene_01, 142.dp)
                            if (state.onlySaved && state.saved.isEmpty()) {
                                Text(stringResource(Res.string.path_empty), color = colors.muted)
                            }
                            val availableLevels = state.units.map { it.level }.distinct().sorted()
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                androidx.compose.material3.FilterChip(
                                    selected = state.pathLevel == null,
                                    onClick = { viewModel.onIntent(LessonsIntent.SelectPathLevel(null)) },
                                    label = { Text(stringResource(Res.string.path_all_levels)) },
                                )
                                availableLevels.forEach { level ->
                                    androidx.compose.material3.FilterChip(
                                        selected = state.pathLevel == level,
                                        onClick = { viewModel.onIntent(LessonsIntent.SelectPathLevel(level)) },
                                        label = { BidiText(level) },
                                        modifier = Modifier.testTag("learning-level-$level"),
                                    )
                                }
                            }
                            if (state.onlySaved && state.saved.isNotEmpty() && state.units.none { unit ->
                                (state.pathLevel == null || unit.level == state.pathLevel) &&
                                    unit.lessons.any { it.id in state.saved }
                            }) {
                                Text(stringResource(Res.string.path_no_saved_level), color = colors.muted)
                            }
                            state.units.forEachIndexed { index, unit ->
                                if (state.pathLevel != null && state.pathLevel != unit.level) return@forEachIndexed
                                val lessons = unit.lessons.filter { !state.onlySaved || it.id in state.saved }
                                if (lessons.isEmpty()) return@forEachIndexed
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(unit.title, Modifier.weight(1f).semantics { heading() }, color = colors.ink,
                                        fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(stringResource(Res.string.path_level, unit.level), color = colors.brand,
                                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                ExamProgressBar(unit.lessons.count { it.status == LessonStatus.DONE }.toFloat() /
                                    unit.lessons.size.coerceAtLeast(1))
                                lessons.forEachIndexed { position, lesson ->
                                    val icon = when (lesson.status) {
                                        LessonStatus.DONE -> VajehbanIcons.Checked
                                        LessonStatus.CURRENT -> VajehbanIcons.Play
                                        LessonStatus.LOCKED -> VajehbanIcons.Lock
                                    }
                                    val (bg, fg) = when (position % 5) {
                                        0 -> colors.lavender to colors.brand
                                        1 -> colors.mint to colors.success
                                        2 -> colors.amber to colors.orange
                                        3 -> colors.rose to colors.pink
                                        else -> colors.lavender to colors.brand
                                    }
                                    val label = when (lesson.status) {
                                        LessonStatus.DONE -> stringResource(Res.string.path_done)
                                        LessonStatus.CURRENT -> stringResource(Res.string.path_steps, lesson.steps.size.toFa())
                                        LessonStatus.LOCKED -> stringResource(Res.string.path_locked)
                                    }
                                    VajehbanCard(Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface,
                                        contentPadding = PaddingValues(12.dp),
                                        onClick = { viewModel.onIntent(LessonsIntent.OpenLesson(lesson)) }) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(bg), contentAlignment = Alignment.Center) {
                                                Icon(icon, null, Modifier.size(23.dp), fg)
                                            }
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(lesson.title, color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                                Text(label, color = colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                            }
                                            Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
                                        }
                                    }
                                }
                                if (!state.onlySaved) unit.resources.forEach { resource ->
                                    val label = when (resource.type) {
                                        StudyResourceType.Grammar -> Res.string.path_grammar_resource
                                        StudyResourceType.Reading -> Res.string.path_reading_resource
                                        StudyResourceType.Listening -> Res.string.path_listening_resource
                                    }
                                    val title = stringResource(label)
                                    val description = stringResource(Res.string.path_resource_for_unit, title, unit.title)
                                    VajehbanSecondaryButton(title, { onOpenResource(resource) }, Modifier.fillMaxWidth().semantics {
                                        contentDescription = description
                                    })
                                }
                                if (index == 0 && !state.onlySaved) {
                                    TrackSelector(state, viewModel::onIntent)
                                    VajehbanSecondaryButton(
                                        stringResource(if (state.studyGoal == null) Res.string.study_goal else Res.string.study_week),
                                        { viewModel.onIntent(LessonsIntent.ShowPlan) }, Modifier.fillMaxWidth(),
                                    )
                                    VajehbanSecondaryButton(stringResource(Res.string.lesson_syllabus),
                                        { viewModel.onIntent(LessonsIntent.ShowSyllabus) }, Modifier.fillMaxWidth())
                                    // Placement test banner
                                    VajehbanCard(backgroundColor = colors.brandTint, borderColor = colors.brand.copy(alpha = 0.25f)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(stringResource(Res.string.lesson_place), color = colors.brand, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                                Text(stringResource(Res.string.lesson_place_info), color = colors.textSecondary, fontSize = 11.sp)
                                            }
                                            VajehbanPrimaryButton(
                                                text = stringResource(Res.string.path_start),
                                                onClick = { viewModel.onIntent(LessonsIntent.StartPlacement) },
                                                height = 38.dp,
                                                radius = 10.dp,
                                            )
                                        }
                                    }

                                }
                            }
                        }

                        else -> Unit
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TrackDetail(state: LessonsState, send: (LessonsIntent) -> Unit) {
    val sounds = state.activeTab == LessonsTrackTab.ALPHABET
    val colors = VajehbanTheme.colors
    Column(Modifier.fillMaxSize()) {
        DetailHeading(stringResource(if (sounds) Res.string.lesson_phonetics else Res.string.lesson_exam),
            onBack = { send(LessonsIntent.SelectTrack(LessonsTrackTab.PATH)) })
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (sounds) {
                SoundLesson(state, send)
            } else {
                SceneImage(Res.drawable.vb_scene_11, 161.dp)
                Text(stringResource(Res.string.lesson_local), color = colors.muted)
                LessonsCatalog.officialExams.groupBy { it.family }.forEach { (name, questions) ->
                    VajehbanCard(Modifier.fillMaxWidth(), onClick = {
                        send(LessonsIntent.ConfigureExam(name))
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(VajehbanIcons.TabLessons, null, tint = colors.brand)
                            Column(Modifier.weight(1f)) {
                                BidiText(name, color = colors.ink, fontWeight = FontWeight.Bold, forceLtr = false)
                                BidiText(questions.map { it.level }.distinct().sorted().joinToString(" · "), color = colors.muted)
                            }
                            Icon(VajehbanIcons.Next, null, tint = colors.muted)
                        }
                    }
                }
                VajehbanSecondaryButton(stringResource(Res.string.lesson_all),
                    { send(LessonsIntent.ConfigureExam(null)) }, Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("C1", "C2").forEach { level ->
                        VajehbanSecondaryButton(stringResource(Res.string.exam_advanced_practice, level),
                            { send(LessonsIntent.ConfigureAdvancedPractice(level)) }, Modifier.weight(1f))
                    }
                }
                Text(stringResource(Res.string.exam_short_reading), color = colors.ink, fontWeight = FontWeight.Bold)
                shortReadingForms.groupBy { it.series }.forEach { (series, forms) ->
                    VajehbanSecondaryButton(series,
                        { send(LessonsIntent.ConfigureShortReading(forms.first().id)) },
                        Modifier.fillMaxWidth().testTag("short-family-${forms.first().id.substringBeforeLast('-')}"))
                }
            }
        }
        if (sounds) VajehbanPrimaryButton(stringResource(Res.string.e75_record),
            { selectedSound(state)?.let { send(LessonsIntent.PracticeSound(it)) } }, Modifier.fillMaxWidth().padding(18.dp),
            enabled = selectedSound(state) != null)
    }
}

@Composable
private fun LessonRunnerView(state: LessonsState, onIntent: (LessonsIntent) -> Unit) {
    val lesson = state.activeLesson ?: return
    val colors = VajehbanTheme.colors
    Column(modifier = Modifier.fillMaxSize()) {
        OverlayTopBar(
            title = lesson.title,
            onClose = { onIntent(LessonsIntent.CloseLesson) },
            trailingText = if (!state.lessonDone && !state.showGrammarTip) "${(state.stepIndex + 1).toFa()}/${lesson.steps.size.toFa()}" else null,
        )
        val scroll = androidx.compose.runtime.key(lesson.id, state.showGrammarTip, state.stepIndex, state.lessonDone) {
            rememberScrollState()
        }
        Column(modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            when {
                state.showGrammarTip -> {
                    VajehbanSecondaryButton(stringResource(if (lesson.id in state.saved) Res.string.path_remove else Res.string.path_save),
                        { onIntent(LessonsIntent.SaveCurrent) }, Modifier.fillMaxWidth())
                    VajehbanCard(radius = 20.dp, backgroundColor = colors.brandTint, borderColor = colors.brand.copy(alpha = 0.3f)) {
                        Text(stringResource(Res.string.path_grammar), color = colors.brand, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(8.dp))
                        Text(lesson.grammarTipFa, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                    VajehbanPrimaryButton(text = stringResource(Res.string.path_practise), onClick = { onIntent(LessonsIntent.DismissGrammarTip) }, modifier = Modifier.fillMaxWidth())
                }
                state.lessonDone -> {
                    VajehbanCard(radius = 20.dp) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("🏆", fontSize = 44.sp)
                            Text(stringResource(Res.string.path_complete), color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text(stringResource(Res.string.path_score, state.lessonScore.toFa(), lesson.steps.size.toFa()), color = colors.brand, fontWeight = FontWeight.Bold)
                            VajehbanSecondaryButton(text = stringResource(Res.string.path_add_words), onClick = { onIntent(LessonsIntent.AddLessonVocabToLeitner(lesson)) }, modifier = Modifier.fillMaxWidth())
                            VajehbanPrimaryButton(text = stringResource(Res.string.path_return), onClick = { onIntent(LessonsIntent.CloseLesson) }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                else -> {
                    val step = lesson.steps[state.stepIndex]
                    ExamProgressBar((state.stepIndex + 1f) / lesson.steps.size.coerceAtLeast(1))
                    VajehbanCard(radius = 20.dp) {
                        BidiText(step.prompt, color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(6.dp))
                        Text(step.subtitle, color = colors.textSecondary, fontSize = 13.sp)
                        step.audioDe?.let { aud ->
                            Spacer(Modifier.height(10.dp))
                            VajehbanSecondaryButton(text = stringResource(Res.string.path_listen), onClick = { onIntent(LessonsIntent.Speak(aud)) }, height = 48.dp)
                        }
                    }
                    step.options.forEachIndexed { idx, opt ->
                        val ok = idx == step.correctIndex
                        val sel = idx == state.selectedOption
                        val bg = when { !state.stepAnswered -> colors.card; ok -> colors.successTint; sel -> colors.errorTint; else -> colors.card }
                        val border = when { !state.stepAnswered -> colors.border; ok -> colors.success; sel -> colors.error; else -> colors.border }
                        val response = when {
                            !state.stepAnswered -> null
                            ok -> stringResource(Res.string.path_right)
                            sel -> stringResource(Res.string.path_wrong)
                            else -> null
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).border(2.dp, border, RoundedCornerShape(14.dp))
                                .selectable(sel, enabled = !state.stepAnswered, role = androidx.compose.ui.semantics.Role.RadioButton) {
                                    onIntent(LessonsIntent.AnswerLessonStep(idx))
                                }.padding(14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                BidiText(opt, color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp, forceLtr = false)
                                if (response != null) Text(response, color = colors.ink, fontSize = 13.sp)
                            }
                        }
                    }
                    if (state.stepAnswered) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.brandTint).padding(12.dp)) {
                            Text(step.tipFa, color = colors.brand, fontSize = 12.sp)
                        }
                        VajehbanDarkButton(text = stringResource(Res.string.path_next), onClick = { onIntent(LessonsIntent.NextLessonStep) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacementView(state: LessonsState, onIntent: (LessonsIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val done = state.placementResultLevel != null
    val close = { onIntent(LessonsIntent.ClosePlacement) }
    Column(Modifier.fillMaxSize()) {
        val active = !done && !state.placementIntro
        DetailHeading(stringResource(when {
            done -> Res.string.p70_result
            active -> Res.string.placement_active
            else -> Res.string.lesson_place
        }), close)
        androidx.compose.runtime.key(state.placementIntro, done, state.placementIdx) {
            if (active) {
                val q = state.placementPool[state.placementIdx]
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp)) {
                    QuestionColumn(maxHeight, Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(Res.string.placement_instruction), Modifier.weight(1f),
                                    color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.lesson_exam_progress,
                                    (state.placementIdx + 1).toFa(), state.placementPool.size.toFa()),
                                    color = c.brand, fontSize = 13.sp)
                            }
                            ExamProgressBar((state.placementIdx + 1f) / state.placementPool.size)
                        }
                        Column(
                            Modifier.fillMaxWidth().layoutId(QuestionPart.Prompt)
                                .background(c.surface, androidx.compose.foundation.shape.RoundedCornerShape(20.dp)).padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                        ) {
                            SceneImage(Res.drawable.vb_scene_02, if (q.audioDe == null) 145.dp else 96.dp)
                            q.audioDe?.let { audio ->
                                VajehbanSecondaryButton(stringResource(Res.string.review_speak),
                                    { onIntent(LessonsIntent.Speak(audio)) }, Modifier.fillMaxWidth())
                            }
                            BidiText(q.prompt, color = c.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center, style = androidx.compose.material3.LocalTextStyle.current.copy(lineHeight = 32.sp))
                        }
                        q.options.forEachIndexed { index, option ->
                            AnswerChoice(index, state.placementChoice, correctIndex = null, enabled = true,
                                onSelect = { onIntent(LessonsIntent.SelectPlacement(index)) }) {
                                BidiText(option, color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            } else Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (done) 12.dp else 14.dp)) {
                when {
                    state.placementIntro -> {
                        SceneImage(Res.drawable.vb_scene_11, 204.dp)
                        Text(stringResource(Res.string.p70_start), color = c.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(Res.string.lesson_place_info), color = c.muted, lineHeight = 24.sp)
                        VajehbanSecondaryButton(stringResource(Res.string.lesson_phonetics),
                            { onIntent(LessonsIntent.StartAlphabet) }, Modifier.fillMaxWidth())
                        listOf(Res.string.p70_verbs, Res.string.p70_order).forEachIndexed { index, label ->
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(if (index == 0) VajehbanIcons.Spelling else VajehbanIcons.Headphones, null, tint = c.brand)
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(stringResource(label), color = c.ink, fontWeight = FontWeight.Bold)
                                        Text(stringResource(Res.string.placement_duration, if (index == 0) 4.toFa() else 6.toFa()),
                                            color = c.muted, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                    done -> {
                        SceneImage(Res.drawable.vb_scene_08, 161.dp)
                        Text(stringResource(Res.string.lesson_offer, state.placementResultLevel.orEmpty()),
                            color = c.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(Res.string.book_summary, state.placementScore.toFa(), state.placementPool.size.toFa()), color = c.muted)
                        PlacementSkill.entries.forEach { skill ->
                            val attempts = state.placementPool.indices.filter { state.placementPool[it].skill == skill }
                            val hits = attempts.count { state.placementResults[it] }
                            val percent = hits * 100 / attempts.size.coerceAtLeast(1)
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Row {
                                    Text(placementLabel(skill), Modifier.weight(1f), color = c.ink, fontWeight = FontWeight.Bold)
                                    Text(percent.toFa() + "٪", color = c.brand)
                                }
                                Spacer(Modifier.height(8.dp))
                                ExamProgressBar(percent / 100f)
                            }
                        }
                        state.placementResults.forEachIndexed { i, correct ->
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(placementLabel(state.placementPool[i].skill) + " · " + state.placementPool[i].tipFa, Modifier.weight(1f), color = c.ink, fontWeight = FontWeight.Bold)
                                    Text(stringResource(if (correct) Res.string.exam_hit else Res.string.exam_miss),
                                        color = if (correct) c.success else c.error)
                                }
                            }
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.lesson_continue), close, Modifier.fillMaxWidth())
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VajehbanPrimaryButton(stringResource(when {
                state.placementIntro -> Res.string.lesson_place_start
                done -> Res.string.p70_plan
                else -> Res.string.p70_check
            }), {
                onIntent(when {
                    state.placementIntro -> LessonsIntent.BeginPlacement
                    done -> LessonsIntent.PlacementPlan
                    else -> LessonsIntent.CheckPlacement
                })
            }, Modifier.fillMaxWidth(), enabled = state.placementIntro || done || state.placementChoice != null)
            if (state.placementIntro) VajehbanSecondaryButton(stringResource(Res.string.lesson_place_skip), close, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OfficialExamView(state: LessonsState, onIntent: (LessonsIntent) -> Unit, stopAudio: () -> Unit) {
    val colors = VajehbanTheme.colors
    Column(modifier = Modifier.fillMaxSize()) {
        val heading = when {
            state.examDone -> stringResource(Res.string.lesson_report)
            state.examIntro -> stringResource(Res.string.lesson_mock)
            else -> state.examPool[state.examIdx].let { it.section + " · " + it.level }
        }
        DetailHeading(heading, { onIntent(LessonsIntent.CloseOfficialExam) })
        androidx.compose.runtime.key(state.examIntro, state.examDone, state.examIdx) {
        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.examIntro) {
                val shortForm = state.shortReadingForm
                val advanced = state.advancedPracticeLevel
                val name = if (advanced != null) stringResource(Res.string.exam_advanced_practice, advanced)
                    else shortForm?.series ?: state.examPool.map { it.family }.distinct().singleOrNull()
                Text(name ?: stringResource(Res.string.lesson_all), color = colors.ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                if (advanced != null) {
                    Text(stringResource(Res.string.exam_advanced_hint), color = colors.muted)
                } else if (shortForm != null) {
                    Text(stringResource(Res.string.exam_short_reading), color = colors.muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        shortReadingForms.filter { it.series == shortForm.series }.forEach { form ->
                            androidx.compose.material3.FilterChip(shortForm.id == form.id,
                                { onIntent(LessonsIntent.ConfigureShortReading(form.id)) },
                                label = { Text(stringResource(Res.string.exam_short_number, form.number.toFa())) })
                        }
                    }
                    ExamProductionPanel(shortForm.id) { onIntent(LessonsIntent.Speak(it)) }
                } else if (name != null) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    examQuestions(name).map { it.level }.distinct().sorted().forEach { level ->
                        androidx.compose.material3.FilterChip(state.examPool.all { it.level == level },
                            { onIntent(LessonsIntent.ExamLevel(level)) }, label = { BidiText(level) })
                    }
                }
                state.examPool.groupBy { it.section }.forEach { (section, questions) ->
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        BidiText(section, color = colors.ink, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.lesson_count, questions.size.toFa()), color = colors.muted)
                        Text(stringResource(Res.string.placement_duration, questions.practiceMinutes().toFa()),
                            color = colors.muted, fontSize = 13.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.e75_countdown, state.examPool.practiceMinutes().toFa()), Modifier.weight(1f), color = colors.ink)
                    androidx.compose.material3.Switch(state.examTimed, { onIntent(LessonsIntent.ToggleTimer) })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.lesson_feedback), Modifier.weight(1f), color = colors.ink)
                    androidx.compose.material3.Switch(state.examFeedback, { onIntent(LessonsIntent.ToggleFeedback) })
                }
                Text(stringResource(Res.string.lesson_local), color = colors.muted)

            } else if (state.examDone) {
                val pct = (state.examScore * 100) / state.examPool.size
                SceneImage(Res.drawable.vb_scene_08, 148.dp)
                Text(stringResource(Res.string.lesson_total, pct.toFa()), color = colors.brand, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                ExamProgressBar(pct / 100f)
                listOf(
                    Res.string.exam_hit to state.examScore.toFa(),
                    Res.string.e75_incorrect to state.examErrors.size.toFa(),
                    Res.string.e75_time to ((state.examSeconds / 60).toString().padStart(2, '0') + ":" +
                        (state.examSeconds % 60).toString().padStart(2, '0')).toFa(),
                ).forEach { (label, value) ->
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        Row {
                            Text(stringResource(label), Modifier.weight(1f), color = colors.brand)
                            BidiText(value, color = colors.ink, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(stringResource(Res.string.lesson_local), color = colors.muted)
                val review = state.reviewPool()
                if (review.isNotEmpty()) {
                    VajehbanPrimaryButton(stringResource(Res.string.lesson_retry_review),
                        { onIntent(LessonsIntent.RetryExamReview) }, Modifier.fillMaxWidth())
                }
                review.forEach { item ->
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        if (item.id in state.examErrors) Text(stringResource(Res.string.lesson_mistakes), color = colors.error)
                        if (item.id in state.examFlags) Text(stringResource(Res.string.lesson_flagged), color = colors.brand)
                        ExamText(item.prompt)
                        val answer = item.options[item.correctIndex]
                        BidiText(answer, Modifier.fillMaxWidth(), color = colors.successText, fontWeight = FontWeight.Bold,
                            textAlign = if (answer.any { it in '؀'..'ۿ' }) TextAlign.Right else TextAlign.Left, forceLtr = false)
                        if (item.explanationFa.isNotBlank()) Text(item.explanationFa, color = colors.muted)
                    }
                }

            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(Res.string.lesson_exam_progress, (state.examIdx + 1).toFa(), state.examPool.size.toFa()), color = colors.ink)
                    val seconds = if (state.examTimed) (state.examPool.practiceMinutes() * 60 - state.examSeconds).coerceAtLeast(0) else state.examSeconds
                    BidiText((seconds / 60).toString().padStart(2, '0').toFa() + ":" +
                        (seconds % 60).toString().padStart(2, '0').toFa(), color = colors.brand)
                }
                val q = state.examPool[state.examIdx]
                ExamProgressBar((state.examIdx + 1f) / state.examPool.size)
                val separator = if (q.family == "Goethe-Zertifikat" && q.level == "B1" && q.section == "Lesen")
                    q.prompt.lastIndexOf("\n\n") else -1
                val passage = if (separator >= 0) q.prompt.substring(0, separator) else q.prompt
                VajehbanCard(radius = 18.dp) {
                    Text("${q.examName} · ${q.section} (${q.level})", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    ExamText(passage)
                    q.audioDe?.let { transcript ->
                        val stop by androidx.compose.runtime.rememberUpdatedState(stopAudio)
                        androidx.compose.runtime.DisposableEffect(q.id) { onDispose { stop() } }
                        VajehbanSecondaryButton(stringResource(Res.string.exam_play_passage),
                            { onIntent(LessonsIntent.Speak(transcript)) })
                        if (state.examAnswered && state.examFeedback) ExamText(transcript)
                    }
                }
                if (separator >= 0) {
                    val question = q.prompt.substring(separator + 2)
                    val rtl = question.firstOrNull { it.isLetter() }?.let { it in '؀'..'ۿ' } == true
                    BidiText(question, Modifier.fillMaxWidth().semantics { heading() }, color = colors.ink,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = if (rtl) TextAlign.Right else TextAlign.Left,
                        forceLtr = !rtl)
                }
                q.options.forEachIndexed { idx, opt ->
                    AnswerChoice(idx, state.examSelected, q.correctIndex.takeIf { state.examAnswered && state.examFeedback },
                        enabled = !state.examAnswered, onSelect = { onIntent(LessonsIntent.AnswerOfficialExam(idx)) }) {
                        BidiText(opt, color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                            textAlign = TextAlign.Center, forceLtr = false)
                    }
                }
                val flagged = q.id in state.examFlags
                Row(Modifier.fillMaxWidth().toggleable(flagged, role = androidx.compose.ui.semantics.Role.Checkbox) {
                    onIntent(LessonsIntent.FlagQuestion)
                }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Checkbox(flagged, onCheckedChange = null)
                    Text(stringResource(Res.string.lesson_flag), color = colors.ink)
                }
                if (state.examAnswered) {
                    if (state.examFeedback) Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.brandTint).padding(12.dp)) {
                        Text("💡 ${q.explanationFa}", color = colors.brand, fontSize = 12.sp)
                    }
                }
            }
        }
        }
        val (action, label) = when {
            state.examIntro -> LessonsIntent.StartOfficialExam to Res.string.lesson_exam_start
            state.examDone -> LessonsIntent.CloseOfficialExam to Res.string.book_finish
            else -> LessonsIntent.NextOfficialExam to Res.string.rv_next
        }
        VajehbanPrimaryButton(stringResource(label), { onIntent(action) }, Modifier.fillMaxWidth().padding(18.dp),
            enabled = state.examIntro || state.examDone || state.examAnswered)
    }
}

@Composable
private fun ExamText(prompt: String) {
    val colors = VajehbanTheme.colors
    prompt.split("\n\n").forEachIndexed { i, paragraph ->
        if (i > 0) Spacer(Modifier.height(12.dp))
        val rtl = paragraph.firstOrNull { it.isLetter() }?.let { it in '؀'..'ۿ' } == true
        BidiText(paragraph, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 16.sp,
            textAlign = if (rtl) TextAlign.Right else TextAlign.Left,
            fontWeight = if (i == 0) FontWeight.Medium else FontWeight.Bold, forceLtr = !rtl)
    }
}


@Composable
private fun TrackSelector(state: LessonsState, onIntent: (LessonsIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    Row(
        modifier = Modifier.testTag("lesson-tracks").horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LessonsTrackTab.entries.forEach { tab ->
            val active = state.activeTab == tab
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) colors.primary else colors.card)
                    .border(1.dp, if (active) colors.brand else colors.border, RoundedCornerShape(12.dp))
                    .selectable(active, role = androidx.compose.ui.semantics.Role.Tab) { onIntent(LessonsIntent.SelectTrack(tab)) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(tab.labelFa, color = if (active) colors.inverse else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun placementLabel(skill: PlacementSkill) = stringResource(when (skill) {
    PlacementSkill.Grammar -> Res.string.s52_grammar
    PlacementSkill.Vocabulary -> Res.string.s52_vocab
    PlacementSkill.Reading -> Res.string.s52_read
    PlacementSkill.Listening -> Res.string.s52_listen
})
