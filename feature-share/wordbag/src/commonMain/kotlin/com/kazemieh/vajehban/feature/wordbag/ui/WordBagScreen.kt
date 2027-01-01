package com.kazemieh.vajehban.feature.wordbag.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.CategoryTile
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.RetryPanel
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.WordIllustration
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.vb_scene_06
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.home_wordbag_title
import com.kazemieh.vajehban.designsystem.generated.resources.wordbag_move_all
import com.kazemieh.vajehban.designsystem.generated.resources.wordbag_subtitle
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WordBagScreen(
    onDictionary: () -> Unit,
    onSpeak: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onOpenAddWord: () -> Unit,
    onStartExam: () -> Unit,
    onStartReview: () -> Unit,
    onOpenPracticeHub: () -> Unit,
    onShowToast: (String) -> Unit,
    notes: List<com.kazemieh.vajehban.common.model.UserNote>,
    onEditSource: (com.kazemieh.vajehban.common.model.UserNote) -> Unit,
    viewModel: WordBagViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                WordBagEffect.NavigateToAddBagWord -> onOpenAddWord()
                WordBagEffect.NavigateToExam -> onStartExam()
                WordBagEffect.NavigateToBagReview -> onStartReview()
                WordBagEffect.NavigateToPracticeHub -> onOpenPracticeHub()
                is WordBagEffect.Speak -> onSpeak(effect.text)
                WordBagEffect.NavigateBack -> onNavigateBack()
                is WordBagEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    val send = viewModel::onIntent
    val current = state.studyItem
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            if (state.isStudying && current != null) {
                val term = listOfNotNull(current.word.article, current.word.de).joinToString(" ")
                DetailHeading(stringResource(Res.string.b36_study), { send(WordBagIntent.ExitFreeStudy) })
                Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.b36_words), Modifier.weight(1f), color = colors.ink,
                            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text(stringResource(Res.string.review_queue_position, (state.studyIndex + 1).toFa(), state.items.size.toFa()),
                            color = colors.brand, fontSize = 13.sp)
                    }
                    ExamProgressBar((state.studyIndex + 1f) / state.items.size)
                    VajehbanCard(Modifier.fillMaxWidth().weight(1f), borderColor = colors.surface,
                        contentPadding = PaddingValues(20.dp), onClick = { send(WordBagIntent.FlipStudyCard) }) {
                        androidx.compose.runtime.key(current.word.id) {
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                WordIllustration(current.word.de, 202.dp, current.word.exampleDe)
                                BidiText(term, color = colors.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                                    style = androidx.compose.material3.LocalTextStyle.current.copy(lineHeight = 40.sp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                IconButton({ send(WordBagIntent.Pronounce(term)) },
                                    Modifier.testTag("study-pronunciation").size(76.dp).background(colors.primary, androidx.compose.foundation.shape.CircleShape)) {
                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), Modifier.size(34.dp), colors.inverse)
                                }
                                Text(if (state.studyFlipped) current.word.fa else stringResource(Res.string.review_hint),
                                    color = if (state.studyFlipped) colors.brand else colors.muted,
                                    fontSize = if (state.studyFlipped) 20.sp else 16.sp, fontWeight = FontWeight.SemiBold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                if (state.studyFlipped) com.kazemieh.vajehban.designsystem.components.NoteLinks(current.word, notes, onEditSource)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VajehbanPrimaryButton(stringResource(if (state.studyIndex == state.items.lastIndex)
                            Res.string.b36_finish else Res.string.b36_next), { send(WordBagIntent.NextStudyCard) }, Modifier.weight(1f))
                        VajehbanSecondaryButton(stringResource(Res.string.b36_flip), { send(WordBagIntent.FlipStudyCard) },
                            Modifier.weight(1f), height = 54.dp, radius = 16.dp)
                    }
                }
                return@Column
            }
            if (state.loadFailed) {
                DetailHeading(stringResource(Res.string.home_wordbag_title), { send(WordBagIntent.Close) })
                RetryPanel(
                    message = stringResource(Res.string.bag_load_error),
                    label = stringResource(Res.string.rv_retry),
                    onRetry = { send(WordBagIntent.RetryLoad) },
                    modifier = Modifier.padding(18.dp),
                )
                return@Column
            }
            val empty = state.items.isEmpty()
            Box(Modifier.fillMaxWidth()) {
                val menu = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                DetailHeading(
                    stringResource(if (empty && !state.isLoading) Res.string.b36_empty else Res.string.home_wordbag_title),
                    { send(if (state.editing) WordBagIntent.ToggleEdit else WordBagIntent.Close) },
                    stringResource(if (state.editing && !empty) Res.string.b36_close else Res.string.b36_actions),
                    { if (empty) menu.value = true else send(WordBagIntent.ToggleEdit) },
                    if (!empty && state.editing) VajehbanIcons.Checked else VajehbanIcons.More,
                )
                Box(Modifier.align(Alignment.BottomEnd)) {
                    androidx.compose.material3.DropdownMenu(
                        expanded = empty && menu.value,
                        onDismissRequest = { menu.value = false },
                    ) {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(stringResource(Res.string.b36_new)) },
                            onClick = { menu.value = false; send(WordBagIntent.OpenAddToBag) },
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(stringResource(Res.string.bag_drill)) },
                            onClick = { menu.value = false; onOpenPracticeHub() },
                        )
                    }
                }
            }
            if (state.isLoading) {
                androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                return@Column
            }
            if (empty) {
                Column(Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    VajehbanCard(Modifier.weight(1f).fillMaxWidth(), borderColor = colors.surface, contentPadding = PaddingValues(20.dp)) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
                            SceneImage(Res.drawable.vb_scene_06, 216.dp)
                            Text(stringResource(Res.string.bag_empty), color = colors.ink, fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text(stringResource(Res.string.bag_tip), color = colors.muted, fontSize = 16.sp, lineHeight = 24.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                    VajehbanSecondaryButton(stringResource(Res.string.bag_sample),
                        { send(WordBagIntent.StartExam) }, Modifier.fillMaxWidth(), height = 54.dp, radius = 16.dp)
                    VajehbanPrimaryButton(stringResource(Res.string.bag_dict), onDictionary, Modifier.fillMaxWidth())
                }
                return@Column
            }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.pagePadding, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender, borderColor = colors.lavender,
                    contentPadding = PaddingValues(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.leitner_due, state.items.size.toFa()), Modifier.weight(1f), color = colors.ink,
                            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        androidx.compose.material3.TextButton({ send(WordBagIntent.OpenAddToBag) }) {
                            Icon(VajehbanIcons.Add, null, Modifier.size(16.dp), colors.brand)
                            Text(stringResource(Res.string.b36_new), color = colors.brand)
                        }
                    }
                    Text(stringResource(Res.string.b36_last, state.items.first().word.fa), color = colors.ink, fontSize = 15.sp)
                }
                Text(stringResource(Res.string.b36_modes), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryTile(Modifier.weight(1f), stringResource(Res.string.b36_exam), stringResource(Res.string.b36_exam_tip),
                        VajehbanIcons.Checklist, colors.lavender, colors.brand) { send(WordBagIntent.StartExam) }
                    CategoryTile(Modifier.weight(1f), stringResource(Res.string.b36_review), stringResource(Res.string.b36_review_tip),
                        VajehbanIcons.Repeat, colors.mint, colors.success) { send(WordBagIntent.StartReview) }
                }
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryTile(Modifier.weight(1f), stringResource(Res.string.b36_read), stringResource(Res.string.b36_read_tip),
                        VajehbanIcons.TabLibrary, colors.amber, colors.orange) { send(WordBagIntent.StartFreeStudy) }
                    CategoryTile(Modifier.weight(1f), stringResource(Res.string.b36_play), stringResource(Res.string.b36_play_tip),
                        VajehbanIcons.Gamepad, colors.rose, colors.pink) { send(WordBagIntent.OpenPracticeHub) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.b36_recent), Modifier.weight(1f), color = colors.ink,
                        fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    if (state.items.size > 2 && !state.editing) androidx.compose.material3.TextButton({ send(WordBagIntent.ToggleAll) }) {
                        Text(stringResource(if (state.showAll) Res.string.b36_fewer else Res.string.b36_all), color = colors.brand)
                    }
                }
                val rows = if (state.showAll || state.editing) state.items else state.items.take(2)
                rows.forEach { item ->
                    val term = listOfNotNull(item.word.article, item.word.de).joinToString(" ")
                    VajehbanCard(Modifier.fillMaxWidth(), radius = 16.dp, contentPadding = PaddingValues(start = 16.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                        borderColor = colors.surface) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.word.fa, Modifier.weight(1f), color = colors.muted, fontSize = 14.sp)
                            BidiText(term, Modifier.weight(1f), color = colors.ink, fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Left)
                            if (state.editing) IconButton({ send(WordBagIntent.RemoveWord(item.word.id)) }, enabled = !state.busy) {
                                Icon(VajehbanIcons.Close, stringResource(Res.string.remove_term, term), tint = colors.error)
                            } else IconButton({ send(WordBagIntent.Pronounce(term)) }) {
                                Icon(VajehbanIcons.Speaker, stringResource(Res.string.speak_term, term), Modifier.size(20.dp), tint = colors.brand)
                            }
                        }
                        com.kazemieh.vajehban.designsystem.components.NoteLinks(item.word, notes, onEditSource)
                    }
                }
            }
            if (state.failed) Text(stringResource(Res.string.b36_failed), Modifier.padding(horizontal = 18.dp), color = colors.error)
            VajehbanPrimaryButton(stringResource(Res.string.b36_move), { send(WordBagIntent.MoveAllToLeitner) },
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), enabled = !state.busy)
        }
    }
}
