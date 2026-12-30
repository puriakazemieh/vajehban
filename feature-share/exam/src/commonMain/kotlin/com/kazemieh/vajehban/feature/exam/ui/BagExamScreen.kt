package com.kazemieh.vajehban.feature.exam.ui

import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ConicProgressRing
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.drill.ExamSkill
import com.kazemieh.vajehban.drill.SpellingHint
import com.kazemieh.vajehban.drill.SpellingIssue
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BagExamScreen(
    onNavigateBack: () -> Unit,
    onPlayTts: (String) -> Unit,
    viewModel: BagExamViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(Unit) {
        viewModel.onIntent(BagExamIntent.Init)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is BagExamEffect.PlayTts -> onPlayTts(effect.text)
                BagExamEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    val send = viewModel::onIntent
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            val title = when {
                state.resumeAvailable || state.reviewing -> stringResource(Res.string.ex37_wrong)
                state.isDone -> stringResource(if (state.correctionRound) Res.string.ex37_summary else Res.string.ex37_result)
                else -> stringResource(Res.string.ex37_name, state.activeSkill.label())
            }
            val explanation = state.currentQuestion?.explanationFa?.takeIf {
                it.isNotBlank() && state.isAnswered && !state.isLastCorrect && !state.isDone
            }
            val toggle = { send(BagExamIntent.ToggleExplanation) }
            com.kazemieh.vajehban.designsystem.components.DetailHeading(title, {
                send(if (state.reviewing) BagExamIntent.ToggleReview else BagExamIntent.Close)
            }, action = if (explanation != null) stringResource(Res.string.ex37_explain) else null, onAction = toggle)
            if (state.showExplanation && explanation != null) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = toggle,
                    containerColor = colors.surface,
                    title = { Text(stringResource(Res.string.ex37_explain), color = colors.ink) },
                    text = { Text(explanation, Modifier.verticalScroll(rememberScrollState()), color = colors.ink) },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = toggle) {
                            Text(stringResource(Res.string.ex37_hide), color = colors.brand)
                        }
                    },
                )
            }
            if (state.saveFailed) Text(stringResource(Res.string.ex37_failed), Modifier.padding(horizontal = 18.dp).semantics { liveRegion = LiveRegionMode.Assertive }, color = colors.error)
            when {
                state.isLoading -> androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                state.loadFailed -> Column(Modifier.padding(18.dp)) {
                    Text(stringResource(Res.string.ex37_load), color = colors.error)
                    VajehbanPrimaryButton(stringResource(Res.string.rv_retry), { send(BagExamIntent.Retry) })
                }
                state.resumeAvailable -> Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SceneImage(Res.drawable.vb_scene_05, 182.dp)
                    Text(stringResource(Res.string.exam_resume_count,
                        (state.correctIndices.size + state.wrongAnswers.size).toFa(), state.questions.size.toFa()),
                        color = colors.ink)
                    VajehbanPrimaryButton(stringResource(if (state.isDone) Res.string.ex37_end else Res.string.exam_resume),
                        { send(BagExamIntent.ResumeCorrection) }, Modifier.fillMaxWidth())
                    VajehbanSecondaryButton(stringResource(Res.string.exam_new),
                        { send(BagExamIntent.Retry) }, Modifier.fillMaxWidth())
                }
                state.isDone -> ResultPanel(state, send)
                else -> androidx.compose.runtime.key(state.currentIndex) { QuestionPanel(state, send) }
            }
        }
    }
}

@Composable
private fun QuestionPanel(state: BagExamState, send: (BagExamIntent) -> Unit) {
    val q = state.currentQuestion ?: return
    val c = VajehbanTheme.colors
    val spelling = q.skill == ExamSkill.SPELLING
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            val controlsHeight = if (spelling) 292.dp else 121.dp + 68.dp * q.options.size
            val extraTextSpace = 84.dp * (scale - 1f).coerceAtLeast(0f)
            val compact = maxHeight < 600.dp
            val questionHeight = (maxHeight - controlsHeight - extraTextSpace).coerceAtLeast(92.dp)
            val scroll = androidx.compose.runtime.key(state.currentIndex, q.skill) { rememberScrollState() }
            Column(Modifier.fillMaxSize().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val perRow = if (this@BoxWithConstraints.maxWidth < 340.dp && scale >= 1.25f || scale >= 1.5f) 2 else 4
                Column(Modifier.fillMaxWidth().semantics { isTraversalGroup = true },
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    ExamSkill.entries.chunked(perRow).forEach { skills ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            skills.forEach { skill ->
                                val active = skill == q.skill
                                Box(Modifier.weight(1f).heightIn(min = 42.dp).semantics { selected = active }.clip(RoundedCornerShape(13.dp))
                                    .background(if (active) c.primary else c.secondary).padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center) {
                                    Text(skill.label(), color = if (active) c.inverse else c.ink, fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(when (q.skill) {
                        ExamSkill.TRANSLATION -> Res.string.ex37_translate
                        ExamSkill.SPELLING -> Res.string.ex37_spelling
                        ExamSkill.LISTENING -> Res.string.ex37_listen
                        ExamSkill.GENDER -> Res.string.ex37_gender
                    }), Modifier.weight(1f).semantics { heading() }, color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(Res.string.review_queue_position, (state.currentIndex + 1).toFa(), state.questions.size.toFa()),
                        color = c.brand, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                ExamProgressBar((state.currentIndex + 1f) / state.questions.size)
                Column(Modifier.fillMaxWidth().heightIn(min = questionHeight).background(c.lavender, RoundedCornerShape(20.dp))
                    .padding(if (compact) 10.dp else 20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 18.dp, Alignment.CenterVertically)) {
                    when (q.skill) {
                        ExamSkill.LISTENING -> {
                            androidx.compose.material3.IconButton({ send(BagExamIntent.PlayAudio) },
                                Modifier.size(if (compact) 54.dp else 76.dp).background(c.primary, CircleShape)) {
                                Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), Modifier.size(32.dp), c.inverse)
                            }
                            Text(stringResource(Res.string.ex37_replay), color = c.muted, fontSize = 14.sp)
                        }
                        ExamSkill.SPELLING -> Text(q.prompt, color = c.ink, fontSize = 30.sp,
                            lineHeight = 42.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        else -> BidiText(
                            q.prompt, Modifier.fillMaxWidth(), color = c.ink,
                            fontSize = if (q.prompt.length > 24) 23.sp else if (q.prompt.length > 16) 27.sp else 32.sp,
                            fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                        )
                    }
                }
                if (spelling) {
                    OutlinedTextField(value = state.spellingInput, onValueChange = { send(BagExamIntent.SpellingChanged(it)) },
                        modifier = Modifier.fillMaxWidth(), readOnly = state.isAnswered, singleLine = true,
                        trailingIcon = if (state.spellingInput.isNotEmpty() && !state.isAnswered) {
                            {
                                androidx.compose.material3.IconButton({ send(BagExamIntent.SpellingChanged("")) }) {
                                    Icon(VajehbanIcons.Close, stringResource(Res.string.clear_spelling), tint = c.muted)
                                }
                            }
                        } else null,
                        shape = RoundedCornerShape(16.dp), placeholder = { Text(stringResource(Res.string.ex37_answer)) },
                        textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = c.surface, unfocusedContainerColor = c.surface,
                            focusedBorderColor = c.brand, unfocusedBorderColor = c.border, focusedTextColor = c.ink, unfocusedTextColor = c.ink))
                    if (state.isAnswered) {
                        val ok = state.isLastCorrect
                        VajehbanCard(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, backgroundColor = if (ok) c.positive else c.danger, borderColor = Color.Transparent) {
                            val hints = state.spellingHints[state.currentIndex].orEmpty()
                            if (hints.isEmpty()) Text(stringResource(if (ok) Res.string.exam_hit else Res.string.exam_miss),
                                color = if (ok) c.success else c.error, fontWeight = FontWeight.Bold)
                            hints.forEach { Text(spellingMessage(it), color = c.error, fontWeight = FontWeight.Bold) }
                            BidiText(q.expectedInput ?: q.germanWord, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.success, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else Column(Modifier.fillMaxWidth().selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    q.options.forEachIndexed { index, option ->
                        val selected = index == state.selectedOptionIndex
                        val right = state.isAnswered && index == q.correctIndex
                        val wrong = state.isAnswered && selected && !right
                        val border = when {
                            right -> c.success
                            wrong -> c.error
                            selected -> c.brand
                            else -> c.border
                        }
                        val background = when {
                            right -> c.positive
                            wrong -> c.danger
                            selected -> c.lavender
                            else -> c.surface
                        }
                        val shape = RoundedCornerShape(16.dp)
                        Box(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape).background(background)
                            .semantics { if (right || wrong) liveRegion = LiveRegionMode.Polite }
                            .border(if (selected || right) 2.dp else 1.dp, border, shape)
                            .selectable(selected, enabled = !state.isAnswered, role = androidx.compose.ui.semantics.Role.RadioButton) {
                                send(BagExamIntent.SelectOption(index))
                            }.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            if (right || wrong) {
                                Icon(if (right) VajehbanIcons.Checked else VajehbanIcons.Close,
                                    stringResource(if (right) Res.string.exam_hit else Res.string.exam_miss),
                                    Modifier.align(Alignment.CenterEnd).size(21.dp), border)
                            } else Box(Modifier.align(Alignment.CenterEnd).size(18.dp).border(1.dp, if (selected) c.brand else c.muted, CircleShape)
                                .padding(4.dp).background(if (selected) c.brand else Color.Transparent, CircleShape))
                            if (q.skill == ExamSkill.TRANSLATION) Text(option, Modifier.padding(horizontal = 25.dp), color = c.ink,
                                textAlign = TextAlign.Center, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            else BidiText(option, Modifier.padding(horizontal = 25.dp), color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }

            }
        }
        VajehbanPrimaryButton(stringResource(when {
            !state.isAnswered -> Res.string.ex37_check
            state.currentIndex == state.questions.lastIndex -> Res.string.ex37_end
            else -> Res.string.ex37_next
        }), {
            focus.clearFocus()
            send(when {
                state.isAnswered -> BagExamIntent.Next
                spelling -> BagExamIntent.CheckSpelling
                else -> BagExamIntent.CheckOption
            })
        }, Modifier.fillMaxWidth(), enabled = state.isAnswered || if (spelling) state.spellingInput.isNotBlank() else state.selectedOptionIndex != null)
    }
}

@Composable
private fun spellingMessage(hint: SpellingHint): String {
    val position = hint.position.toFa()
    return when (hint.issue) {
        SpellingIssue.MISSING -> stringResource(Res.string.spelling_missing, position, hint.expected)
        SpellingIssue.EXTRA -> stringResource(Res.string.spelling_extra, position)
        SpellingIssue.REPLACED -> stringResource(Res.string.spelling_replace, position, hint.expected)
        SpellingIssue.SWAPPED -> stringResource(Res.string.spelling_swap, position, hint.expected)
    }
}

@Composable
private fun ResultPanel(state: BagExamState, send: (BagExamIntent) -> Unit) {
    val c = VajehbanTheme.colors
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        androidx.compose.runtime.key(state.reviewing) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.reviewing) {
                    SceneImage(Res.drawable.vb_scene_05, 182.dp)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(Res.string.ex37_words, state.wrongAnswers.size.toFa()),
                            Modifier.weight(1f), color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(if (state.correctionRound) Res.string.ex37_summary else Res.string.exam_this_run),
                            color = c.brand, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    state.questions.forEachIndexed { index, question ->
                        val answer = state.wrongAnswers[index] ?: return@forEachIndexed
                        val correct = question.expectedInput ?: question.options.getOrNull(question.correctIndex).orEmpty()
                        VajehbanCard(Modifier.fillMaxWidth(), borderColor = c.surface) {
                            BidiText(question.germanWord, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.ink, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(if (answer.isBlank()) stringResource(Res.string.exam_old_wrong)
                                else stringResource(Res.string.ex37_selected, answer), color = c.error)
                            Spacer(Modifier.height(6.dp))
                            Text(stringResource(Res.string.ex37_right, correct), color = c.success)
                            state.spellingHints[index].orEmpty().forEach {
                                Text(spellingMessage(it), color = c.muted, fontSize = 14.sp)
                            }
                        }
                    }
                    Text(stringResource(Res.string.ex37_source), color = c.muted, fontSize = 13.sp)
                } else {
                    SceneImage(Res.drawable.vb_scene_06, 202.dp)
                    Text(stringResource(Res.string.review_queue_position, state.score.toFa(), state.questions.size.toFa()),
                        color = c.brand, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
                    val message = when {
                        state.scorePercent >= 70 && state.learner.isNotBlank() ->
                            stringResource(Res.string.exam_praise, state.learner)
                        state.scorePercent >= 70 -> stringResource(Res.string.ex37_great)
                        state.scorePercent >= 50 -> stringResource(Res.string.ex37_good)
                        else -> stringResource(Res.string.ex37_more)
                    }
                    Text(message, color = c.ink, fontSize = 23.sp, lineHeight = 34.sp,
                        textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold)
                    ExamSkill.entries.forEach { skill ->
                        val indices = state.questions.indices.filter { state.questions[it].skill == skill }
                        if (indices.isNotEmpty()) {
                            val correct = indices.count { it in state.correctIndices }
                            val perfect = correct == indices.size
                            val tint = if (perfect) c.success else c.brand
                            Row(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(14.dp)).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(if (perfect) VajehbanIcons.Checked else VajehbanIcons.History, null, Modifier.size(23.dp), tint)
                                Text(skill.label(), Modifier.weight(1f), color = c.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.review_queue_position, correct.toFa(), indices.size.toFa()), color = tint, fontSize = 15.sp)
                            }
                        }
                    }
                    Text(stringResource(Res.string.ex37_score, state.scorePercent.toFa()), color = c.muted)
                }
            }
        }
        if (state.pendingWrites > 0) androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        if (state.reviewing) {
            VajehbanPrimaryButton(stringResource(Res.string.ex37_again), { send(BagExamIntent.RepeatMistakes) },
                Modifier.fillMaxWidth(), enabled = state.pendingWrites == 0)
        } else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val perfect = state.wrongAnswers.isEmpty()
            VajehbanPrimaryButton(stringResource(if (perfect) Res.string.ex37_bag else Res.string.ex37_review),
                { send(if (perfect) BagExamIntent.Close else BagExamIntent.ToggleReview) }, Modifier.weight(1f))
            VajehbanSecondaryButton(stringResource(Res.string.ex37_retry), { send(BagExamIntent.Retry) },
                Modifier.weight(1f), enabled = state.pendingWrites == 0, height = 54.dp, radius = 16.dp)
        }
    }
}

@Composable
private fun ExamSkill.label() = stringResource(when (this) {
    ExamSkill.TRANSLATION -> Res.string.bag_translate
    ExamSkill.SPELLING -> Res.string.quick_dictation
    ExamSkill.LISTENING -> Res.string.quick_listen
    ExamSkill.GENDER -> Res.string.quick_gender
})
