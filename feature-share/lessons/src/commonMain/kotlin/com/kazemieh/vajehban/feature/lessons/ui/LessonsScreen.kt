package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.background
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
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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

@Composable
fun LessonsScreen(
    onOpenDrill: (String) -> Unit,
    onPlayTts: (String) -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: LessonsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LessonsEffect.Drill -> onOpenDrill(effect.id)
                is LessonsEffect.PlayTts -> onPlayTts(effect.text)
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
            state.activeExamRunning -> OfficialExamView(state, viewModel::onIntent)
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    com.kazemieh.vajehban.designsystem.components.TabHeading(
                        stringResource(if (state.onlySaved) Res.string.path_saved else Res.string.learning_path),
                        stringResource(if (state.onlySaved) Res.string.learning_path else Res.string.path_saved),
                        active = state.onlySaved,
                    ) { viewModel.onIntent(LessonsIntent.ToggleSaved) }

                    if (state.activeTab != LessonsTrackTab.PATH) TrackSelector(state, viewModel::onIntent)
                    when (state.activeTab) {
                        LessonsTrackTab.PATH -> {
                            if (!state.onlySaved) SceneImage(Res.drawable.vb_scene_01, 142.dp)
                            if (state.onlySaved && state.saved.isEmpty()) {
                                Text(stringResource(Res.string.path_empty), color = colors.muted)
                            }
                            state.units.forEachIndexed { index, unit ->
                                val lessons = unit.lessons.filter { !state.onlySaved || it.id in state.saved }
                                if (lessons.isEmpty()) return@forEachIndexed
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(unit.title, Modifier.weight(1f), color = colors.ink,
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
                                    val (bg, fg) = when (position % 4) {
                                        0 -> colors.lavender to colors.brand
                                        1 -> colors.mint to colors.success
                                        2 -> colors.amber to colors.orange
                                        else -> colors.rose to colors.pink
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

                        LessonsTrackTab.ALPHABET -> SoundLesson(state, viewModel::onIntent)

                        LessonsTrackTab.TEXTBOOKS -> {
                            if (state.companionMode) {
                                Text(stringResource(Res.string.companion_title), color = colors.ink, fontWeight = FontWeight.Bold)
                                LessonsCatalog.textbooks.find { it.id == state.lastChapterId }?.let { last ->
                                    VajehbanSecondaryButton(stringResource(Res.string.companion_resume) + " · " + last.bookTitle,
                                        {
                                            viewModel.onIntent(LessonsIntent.OpenChapter(last))
                                            viewModel.onIntent(LessonsIntent.StudyChapter)
                                        }, Modifier.fillMaxWidth())
                                }
                            }
                            com.kazemieh.vajehban.designsystem.components.VajehbanTextField(
                                state.bookQuery, { viewModel.onIntent(LessonsIntent.FindBook(it)) },
                                stringResource(Res.string.book_search), Modifier.fillMaxWidth(),
                            )
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val levels = LessonsCatalog.textbooks.map { it.level }.distinct()
                                (listOf<String?>(null) + levels).forEach { level ->
                                    val selected = level == state.bookLevel
                                    Text(level ?: stringResource(Res.string.book_level),
                                        color = if (selected) Color.White else colors.muted,
                                        modifier = Modifier.clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) colors.primary else colors.secondary)
                                            .clickable { viewModel.onIntent(LessonsIntent.FilterBook(level)) }
                                            .padding(horizontal = 15.dp, vertical = 12.dp))
                                }
                            }
                            SceneImage(if (state.companionMode) Res.drawable.vb_scene_07 else Res.drawable.vb_scene_06, 160.dp)
                            val books = LessonsCatalog.textbooks.filter { ch ->
                                (state.bookLevel == null || state.bookLevel == ch.level) &&
                                    (ch.bookTitle.contains(state.bookQuery.trim(), true) || ch.chapterTitle.contains(state.bookQuery.trim(), true))
                            }
                            if (books.isEmpty()) Text(stringResource(Res.string.book_empty), color = colors.muted)
                            books.forEach { ch ->
                                VajehbanCard(Modifier.fillMaxWidth(), onClick = { viewModel.onIntent(LessonsIntent.OpenChapter(ch)) }) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Icon(VajehbanIcons.TabLibrary, null, tint = colors.brand)
                                        Column(Modifier.weight(1f)) {
                                            BidiText(ch.bookTitle, color = colors.ink, fontWeight = FontWeight.Bold)
                                            Text(ch.chapterTitle, color = colors.muted, fontSize = 13.sp)
                                        }
                                        Icon(VajehbanIcons.ChevronBack, stringResource(Res.string.book_open), tint = colors.muted)
                                    }
                                }
                            }
                        }

                        LessonsTrackTab.EXAMS -> {
                            SceneImage(Res.drawable.vb_scene_11, 164.dp)
                            Text(stringResource(Res.string.lesson_local), color = colors.muted)
                            LessonsCatalog.officialExams.groupBy { it.examName }.forEach { (name, questions) ->
                                VajehbanCard(Modifier.fillMaxWidth(), onClick = {
                                    viewModel.onIntent(LessonsIntent.ConfigureExam(name))
                                }) {
                                    BidiText(name, color = colors.ink, fontWeight = FontWeight.Bold)
                                    BidiText(questions.map { it.level }.distinct().sorted().joinToString(" · "), color = colors.brand)
                                }
                            }
                            VajehbanSecondaryButton(stringResource(Res.string.lesson_all),
                                { viewModel.onIntent(LessonsIntent.ConfigureExam(null)) }, Modifier.fillMaxWidth())
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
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
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            when {
                state.showGrammarTip -> {
                    VajehbanSecondaryButton(stringResource(if (lesson.id in state.saved) Res.string.path_remove else Res.string.path_save),
                        { onIntent(LessonsIntent.SaveCurrent) }, Modifier.fillMaxWidth())
                    VajehbanCard(radius = 20.dp, backgroundColor = colors.brandTint, borderColor = colors.brand.copy(alpha = 0.3f)) {
                        Text("💡 نکته‌ی گرامری قبل از درس", color = colors.brand, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(8.dp))
                        Text(lesson.grammarTipFa, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                    VajehbanPrimaryButton(text = "شروع تمرین‌های درس", onClick = { onIntent(LessonsIntent.DismissGrammarTip) }, modifier = Modifier.fillMaxWidth())
                }
                state.lessonDone -> {
                    VajehbanCard(radius = 20.dp) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("🏆", fontSize = 44.sp)
                            Text("درس با موفقیت کامل شد!", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text("امتیاز: ${state.lessonScore.toFa()} از ${lesson.steps.size.toFa()} · +۲۰ XP", color = colors.brand, fontWeight = FontWeight.Bold)
                            VajehbanSecondaryButton(text = "＋ افزودن واژگان این درس به لایتنر", onClick = { onIntent(LessonsIntent.AddLessonVocabToLeitner(lesson)) }, modifier = Modifier.fillMaxWidth())
                            VajehbanPrimaryButton(text = "بازگشت به مسیر", onClick = { onIntent(LessonsIntent.CloseLesson) }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                else -> {
                    val step = lesson.steps[state.stepIndex]
                    ExamProgressBar(state.stepIndex.toFloat() / lesson.steps.size.coerceAtLeast(1))
                    VajehbanCard(radius = 20.dp) {
                        BidiText(step.prompt, color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(6.dp))
                        Text(step.subtitle, color = colors.textSecondary, fontSize = 13.sp)
                        step.audioDe?.let { aud ->
                            Spacer(Modifier.height(10.dp))
                            VajehbanSecondaryButton(text = "🔊 گوش دادن", onClick = { onIntent(LessonsIntent.Speak(aud)) }, height = 36.dp)
                        }
                    }
                    step.options.forEachIndexed { idx, opt ->
                        val ok = idx == step.correctIndex
                        val sel = idx == state.selectedOption
                        val bg = when { !state.stepAnswered -> colors.card; ok -> colors.successTint; sel -> colors.errorTint; else -> colors.card }
                        val border = when { !state.stepAnswered -> colors.border; ok -> colors.success; sel -> colors.error; else -> colors.border }
                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).border(2.dp, border, RoundedCornerShape(14.dp))
                                .clickable(enabled = !state.stepAnswered) { onIntent(LessonsIntent.AnswerLessonStep(idx)) }.padding(14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BidiText(opt, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                    if (state.stepAnswered) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.brandTint).padding(12.dp)) {
                            Text("💡 ${step.tipFa}", color = colors.brand, fontSize = 12.sp)
                        }
                        VajehbanDarkButton(text = "مرحله‌ی بعدی", onClick = { onIntent(LessonsIntent.NextLessonStep) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacementView(state: LessonsState, onIntent: (LessonsIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    Column(modifier = Modifier.fillMaxSize()) {
        OverlayTopBar(title = stringResource(Res.string.lesson_place), onClose = { onIntent(LessonsIntent.ClosePlacement) })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (state.placementIntro) {
                SceneImage(Res.drawable.vb_scene_11, 188.dp)
                Text(stringResource(Res.string.lesson_place_info), color = colors.ink, lineHeight = 24.sp)
                VajehbanPrimaryButton(stringResource(Res.string.lesson_place_start),
                    { onIntent(LessonsIntent.BeginPlacement) }, Modifier.fillMaxWidth())
                VajehbanSecondaryButton(stringResource(Res.string.lesson_place_skip),
                    { onIntent(LessonsIntent.ClosePlacement) }, Modifier.fillMaxWidth())
            } else if (state.placementResultLevel != null) {
                VajehbanCard(radius = 20.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SceneImage(Res.drawable.vb_scene_08, 162.dp)
                        Text(stringResource(Res.string.lesson_offer, state.placementResultLevel.orEmpty()), color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(Res.string.book_summary, state.placementScore.toFa(), LessonsCatalog.placementQuestions.size.toFa()), color = colors.textSecondary, fontSize = 13.sp)
                        VajehbanPrimaryButton(text = stringResource(Res.string.lesson_continue), onClick = { onIntent(LessonsIntent.ClosePlacement) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            } else {
                val q = LessonsCatalog.placementQuestions[state.placementIdx]
                ExamProgressBar(state.placementIdx.toFloat() / LessonsCatalog.placementQuestions.size)
                VajehbanCard(backgroundColor = colors.lavender, borderColor = colors.lavender) {
                    SceneImage(Res.drawable.vb_scene_02, 146.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(q.subtitle, color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    BidiText(q.prompt, color = colors.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                }
                q.options.forEachIndexed { idx, opt ->
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.card).border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable { onIntent(LessonsIntent.AnswerPlacement(idx)) }.padding(14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BidiText(opt, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialExamView(state: LessonsState, onIntent: (LessonsIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    Column(modifier = Modifier.fillMaxSize()) {
        OverlayTopBar(title = stringResource(if (state.examDone) Res.string.lesson_report else Res.string.lesson_mock), onClose = { onIntent(LessonsIntent.CloseOfficialExam) })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (state.examIntro) {
                val name = state.examPool.map { it.examName }.distinct().singleOrNull()
                Text(name ?: stringResource(Res.string.lesson_all), color = colors.ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                if (name != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LessonsCatalog.officialExams.filter { it.examName == name }.map { it.level }.distinct().sorted().forEach { level ->
                        androidx.compose.material3.FilterChip(state.examPool.all { it.level == level },
                            { onIntent(LessonsIntent.ExamLevel(level)) }, label = { BidiText(level) })
                    }
                }
                state.examPool.groupBy { it.section }.forEach { (section, questions) ->
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        BidiText(section, color = colors.ink, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.lesson_count, questions.size.toFa()), color = colors.muted)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.lesson_feedback), Modifier.weight(1f), color = colors.ink)
                    androidx.compose.material3.Switch(state.examFeedback, { onIntent(LessonsIntent.ToggleFeedback) })
                }
                Text(stringResource(Res.string.lesson_local), color = colors.muted)
                VajehbanPrimaryButton(stringResource(Res.string.lesson_exam_start),
                    { onIntent(LessonsIntent.StartOfficialExam) }, Modifier.fillMaxWidth())
            } else if (state.examDone) {
                val pct = (state.examScore * 100) / state.examPool.size
                SceneImage(Res.drawable.vb_scene_08, 146.dp)
                Text(stringResource(Res.string.lesson_total, pct.toFa()), color = colors.brand, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                ExamProgressBar(pct / 100f)
                Text(stringResource(Res.string.book_summary, state.examScore.toFa(), state.examPool.size.toFa()), color = colors.ink)
                Text(stringResource(Res.string.lesson_missed, state.examErrors.size.toFa()), color = colors.muted)
                Text(stringResource(Res.string.lesson_local), color = colors.muted)
                state.examPool.filter { it.id in state.examErrors || it.id in state.examFlags }.forEach { item ->
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        Text(stringResource(if (item.id in state.examErrors) Res.string.lesson_mistakes else Res.string.lesson_flagged), color = colors.brand)
                        Text(item.prompt, color = colors.ink)
                        Text(item.options[item.correctIndex], color = colors.successText, fontWeight = FontWeight.Bold)
                        Text(item.explanationFa, color = colors.muted)
                    }
                }
                VajehbanPrimaryButton(stringResource(Res.string.book_finish),
                    { onIntent(LessonsIntent.CloseOfficialExam) }, Modifier.fillMaxWidth())
            } else {
                Text(stringResource(Res.string.lesson_exam_progress, (state.examIdx + 1).toFa(), state.examPool.size.toFa()), color = colors.brand)
                val q = state.examPool[state.examIdx]
                ExamProgressBar(state.examIdx.toFloat() / state.examPool.size)
                VajehbanCard(radius = 18.dp) {
                    Text("${q.examName} · ${q.section} (${q.level})", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(q.prompt, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                }
                q.options.forEachIndexed { idx, opt ->
                    val ok = idx == q.correctIndex
                    val sel = idx == state.examSelected
                    val bg = when { !state.examFeedback && sel -> colors.lavender; !state.examAnswered || !state.examFeedback -> colors.card; ok -> colors.successTint; sel -> colors.errorTint; else -> colors.card }
                    val border = when { !state.examFeedback && sel -> colors.brand; !state.examAnswered || !state.examFeedback -> colors.border; ok -> colors.success; sel -> colors.error; else -> colors.border }
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).border(2.dp, border, RoundedCornerShape(14.dp))
                            .clickable(enabled = !state.examAnswered) { onIntent(LessonsIntent.AnswerOfficialExam(idx)) }.padding(14.dp),
                    ) {
                        Text(opt, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(q.id in state.examFlags, { onIntent(LessonsIntent.FlagQuestion) })
                    Text(stringResource(Res.string.lesson_flag), color = colors.ink)
                }
                if (state.examAnswered) {
                    if (state.examFeedback) Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.brandTint).padding(12.dp)) {
                        Text("💡 ${q.explanationFa}", color = colors.brand, fontSize = 12.sp)
                    }
                    VajehbanDarkButton(text = stringResource(Res.string.rv_next), onClick = { onIntent(LessonsIntent.NextOfficialExam) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}


@Composable
private fun TrackSelector(state: LessonsState, onIntent: (LessonsIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LessonsTrackTab.entries.forEach { tab ->
            val active = state.activeTab == tab
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) colors.primary else colors.card)
                    .border(1.dp, if (active) colors.brand else colors.border, RoundedCornerShape(12.dp))
                    .clickable { onIntent(LessonsIntent.SelectTrack(tab)) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(tab.labelFa, color = if (active) colors.inverse else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
