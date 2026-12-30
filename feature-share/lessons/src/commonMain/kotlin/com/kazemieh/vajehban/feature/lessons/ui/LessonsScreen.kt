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
            state.placementRunning -> PlacementView(state, viewModel::onIntent)
            state.activeExamRunning -> OfficialExamView(state, viewModel::onIntent)
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(stringResource(Res.string.learning_path), color = colors.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)

                    // Track selector chips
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
                                    .clickable { viewModel.onIntent(LessonsIntent.SelectTrack(tab)) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(tab.labelFa, color = if (active) Color.White else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    when (state.activeTab) {
                        LessonsTrackTab.PATH -> {
                            SceneImage(Res.drawable.vb_scene_01, 142.dp)
                            VajehbanSecondaryButton(
                                stringResource(if (state.studyGoal == null) Res.string.study_goal else Res.string.study_week),
                                { viewModel.onIntent(LessonsIntent.ShowPlan) }, Modifier.fillMaxWidth(),
                            )
                            // Placement test banner
                            VajehbanCard(backgroundColor = colors.brandTint, borderColor = colors.brand.copy(alpha = 0.25f)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("🎯 آزمون تعیین سطح سریع", color = colors.brand, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                        Text("سطح واقعی‌ات (A1 تا B2) را بسنج و واحدها را باز کن", color = colors.textSecondary, fontSize = 11.sp)
                                    }
                                    VajehbanPrimaryButton(
                                        text = "شروع",
                                        onClick = { viewModel.onIntent(LessonsIntent.StartPlacement) },
                                        height = 38.dp,
                                        radius = 10.dp,
                                    )
                                }
                            }

                            state.units.forEach { unit ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(colors.primary).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                            Text(unit.level, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text(unit.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                            Text(unit.subtitle, color = colors.textSecondary, fontSize = 11.sp)
                                        }
                                    }
                                    com.kazemieh.vajehban.designsystem.components.ExamProgressBar(
                                        unit.lessons.count { it.status == LessonStatus.DONE }.toFloat() / unit.lessons.size.coerceAtLeast(1),
                                    )
                                    unit.lessons.forEach { lesson ->
                                        val (iconVec, iconBg, iconFg) = when (lesson.status) {
                                            LessonStatus.DONE -> Triple(VajehbanIcons.Check, colors.successTint, colors.successText)
                                            LessonStatus.CURRENT -> Triple(VajehbanIcons.Play, colors.brandTint, colors.brand)
                                            LessonStatus.LOCKED -> Triple(VajehbanIcons.Lock, colors.surfaceNeutral, colors.textMuted)
                                        }
                                        VajehbanCard(
                                            contentPadding = PaddingValues(14.dp),
                                            onClick = { viewModel.onIntent(LessonsIntent.OpenLesson(lesson)) },
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Box(
                                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(iconBg),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = iconVec,
                                                        contentDescription = lesson.status.name,
                                                        tint = iconFg,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(lesson.title, color = if (lesson.status == LessonStatus.LOCKED) colors.textSecondary else colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                    Text("${lesson.steps.size.toFa()} مرحله · سطح ${lesson.level}", color = colors.textMuted, fontSize = 11.sp)
                                                }
                                                Text("‹", color = colors.textFaint, fontSize = 18.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LessonsTrackTab.ALPHABET -> {
                            Text("الفبا، اوملائوت‌ها و ترکیب‌های آوایی آلمانی", color = colors.textSecondary, fontSize = 13.sp)
                            LessonsCatalog.phonetics.forEach { ph ->
                                VajehbanCard(contentPadding = PaddingValues(14.dp), onClick = { viewModel.onIntent(LessonsIntent.Speak(ph.exampleDe)) }) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Box(
                                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(colors.brandTint),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            BidiText(ph.grapheme, color = colors.brand, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                BidiText(ph.ipa, color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                BidiText(ph.exampleDe, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            Text(ph.persianGuide, color = colors.textSecondary, fontSize = 12.sp)
                                            Text("مثال: ${ph.exampleFa}", color = colors.textMuted, fontSize = 11.sp)
                                        }
                                        Text("🔊", fontSize = 18.sp)
                                    }
                                }
                            }
                        }

                        LessonsTrackTab.TEXTBOOKS -> {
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
                            SceneImage(Res.drawable.vb_scene_07, 160.dp)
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
                            VajehbanCard(backgroundColor = colors.amberTint, borderColor = colors.orange.copy(alpha = 0.3f)) {
                                Text("🏛️ شبیه‌ساز آزمون‌های رسمی آلمان", color = colors.orange, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "شامل نمونه سؤالات استاندارد Goethe-Zertifikat، Telc B1/B2 و بانک سؤالات آزمون شهروندی آلمان (Einbürgerungstest / Leben in Deutschland) با حد نصاب قبولی ۶۰٪.",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 20.sp,
                                )
                                Spacer(Modifier.height(12.dp))
                                VajehbanPrimaryButton(
                                    text = "شروع آزمون آزمایشی",
                                    onClick = { viewModel.onIntent(LessonsIntent.StartOfficialExam) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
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
        Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            when {
                state.showGrammarTip -> {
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
        OverlayTopBar(title = "تعیین سطح آلمانی", onClose = { onIntent(LessonsIntent.ClosePlacement) })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (state.placementResultLevel != null) {
                VajehbanCard(radius = 20.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SceneImage(Res.drawable.vb_scene_08, 162.dp)
                        Text("سطح پیشنهادی تو: ${state.placementResultLevel}", color = colors.brand, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("واحدهای متناسب در مسیر آموزش برای تو باز شدند.", color = colors.textSecondary, fontSize = 13.sp)
                        VajehbanPrimaryButton(text = "شروع یادگیری", onClick = { onIntent(LessonsIntent.ClosePlacement) }, modifier = Modifier.fillMaxWidth())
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
        OverlayTopBar(title = "شبیه‌ساز آزمون رسمی", onClose = { onIntent(LessonsIntent.CloseOfficialExam) })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (state.examDone) {
                val pct = (state.examScore * 100) / LessonsCatalog.officialExams.size
                val passed = pct >= 60
                VajehbanCard(radius = 20.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SceneImage(Res.drawable.vb_scene_08, 146.dp)
                        Text(if (passed) "🎉 قبول شدی!" else "📚 نیاز به تمرین بیشتر", color = if (passed) colors.successText else colors.error, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("نمره: ${pct.toFa()}٪ (حد نصاب قبولی ۶۰٪)", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        VajehbanPrimaryButton(text = "بستن", onClick = { onIntent(LessonsIntent.CloseOfficialExam) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            } else {
                val q = LessonsCatalog.officialExams[state.examIdx]
                ExamProgressBar(state.examIdx.toFloat() / LessonsCatalog.officialExams.size)
                VajehbanCard(radius = 18.dp) {
                    Text("${q.examName} · ${q.section} (${q.level})", color = colors.brand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(q.prompt, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                }
                q.options.forEachIndexed { idx, opt ->
                    val ok = idx == q.correctIndex
                    val sel = idx == state.examSelected
                    val bg = when { !state.examAnswered -> colors.card; ok -> colors.successTint; sel -> colors.errorTint; else -> colors.card }
                    val border = when { !state.examAnswered -> colors.border; ok -> colors.success; sel -> colors.error; else -> colors.border }
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).border(2.dp, border, RoundedCornerShape(14.dp))
                            .clickable(enabled = !state.examAnswered) { onIntent(LessonsIntent.AnswerOfficialExam(idx)) }.padding(14.dp),
                    ) {
                        Text(opt, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                if (state.examAnswered) {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(colors.brandTint).padding(12.dp)) {
                        Text("💡 ${q.explanationFa}", color = colors.brand, fontSize = 12.sp)
                    }
                    VajehbanDarkButton(text = "سؤال بعدی", onClick = { onIntent(LessonsIntent.NextOfficialExam) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
