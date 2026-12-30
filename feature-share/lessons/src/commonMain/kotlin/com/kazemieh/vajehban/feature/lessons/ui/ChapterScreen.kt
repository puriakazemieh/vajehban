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
internal fun ChapterScreen(state: LessonsState, send: (LessonsIntent) -> Unit) {
    val chapter = state.chapter ?: return
    val c = VajehbanTheme.colors
    val title = when (state.chapterMode) {
        ChapterMode.Overview -> chapter.bookTitle
        ChapterMode.Study -> stringResource(Res.string.book_study)
        ChapterMode.Quiz -> stringResource(Res.string.book_test)
        ChapterMode.Result -> stringResource(Res.string.book_result)
    }
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Column(Modifier.fillMaxSize()) {
            OverlayTopBar(title, { send(LessonsIntent.ChapterBack) }, closeIcon = "›")
            androidx.compose.runtime.key(state.chapterMode, state.chapterIndex) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(chapter.chapterTitle, color = c.ink, fontWeight = FontWeight.Bold)
                    if (state.chapterMode == ChapterMode.Overview) {
                        SceneImage(Res.drawable.vb_scene_06, 188.dp)
                        Text(stringResource(Res.string.book_words, chapter.words.size.toFa()), color = c.muted)
                        chapter.words.forEach { (de, fa, article) ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { send(LessonsIntent.Speak(de)) }) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(fa, Modifier.weight(1f), color = c.muted)
                                    BidiText(listOfNotNull(article, de).joinToString(" "), Modifier.weight(1.3f), color = c.ink)
                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), tint = c.brand)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            VajehbanPrimaryButton(stringResource(Res.string.book_study),
                                { send(LessonsIntent.StudyChapter) }, Modifier.weight(1f))
                            VajehbanSecondaryButton(stringResource(Res.string.book_test),
                                { send(LessonsIntent.QuizChapter) }, Modifier.weight(1f))
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.book_save_all),
                            { send(LessonsIntent.AddChapterToBag(chapter)) }, Modifier.fillMaxWidth())
                    } else if (state.chapterMode == ChapterMode.Result) {
                        SceneImage(Res.drawable.vb_scene_06, 188.dp)
                        Text(stringResource(Res.string.book_summary, state.chapterScore.toFa(), chapter.words.size.toFa()),
                            color = c.brand, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        VajehbanPrimaryButton(stringResource(Res.string.book_retry),
                            { send(LessonsIntent.QuizChapter) }, Modifier.fillMaxWidth())
                        VajehbanSecondaryButton(stringResource(Res.string.book_overview),
                            { send(LessonsIntent.ChapterBack) }, Modifier.fillMaxWidth())
                    } else {
                        val (de, fa, article) = chapter.words[state.chapterIndex]
                        val study = state.chapterMode == ChapterMode.Study
                        val answered = state.chapterChoice != null
                        ExamProgressBar((state.chapterIndex + if (answered) 1 else 0).toFloat() / chapter.words.size)
                        VajehbanCard(Modifier.fillMaxWidth(), onClick = { send(LessonsIntent.Speak(de)) }) {
                            SceneImage(Res.drawable.vb_scene_07, 154.dp)
                            Spacer(Modifier.height(18.dp))
                            BidiText(listOfNotNull(article, de).joinToString(" "), color = c.ink,
                                fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            if (study) Text(fa, color = c.brand, fontSize = 18.sp)
                            Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), tint = c.brand)
                        }
                        if (study) {
                            VajehbanSecondaryButton(stringResource(Res.string.book_add),
                                { send(LessonsIntent.SaveChapterWord) }, Modifier.fillMaxWidth())
                        } else {
                            val options = androidx.compose.runtime.remember(chapter.id) { chapter.words.map { it.second }.distinct().shuffled() }
                            options.forEach { choice ->
                                val correct = answered && choice == fa
                                val wrong = state.chapterChoice == choice && !correct
                                VajehbanCard(Modifier.fillMaxWidth(),
                                    backgroundColor = when { correct -> c.positive; wrong -> c.danger; else -> c.surface },
                                    borderColor = when { correct -> c.success; wrong -> c.error; else -> c.border },
                                    onClick = if (answered) null else ({ send(LessonsIntent.AnswerChapter(choice)) })) {
                                    Row(Modifier.fillMaxWidth()) {
                                        Text(choice, Modifier.weight(1f), color = c.ink)
                                        if (correct || wrong) Icon(if (correct) VajehbanIcons.Check else VajehbanIcons.Close,
                                            null, tint = if (correct) c.success else c.error)
                                    }
                                }
                            }
                        }
                        VajehbanPrimaryButton(
                            stringResource(if (state.chapterIndex == chapter.words.lastIndex) Res.string.book_finish else Res.string.next),
                            { send(LessonsIntent.NextChapterWord) }, Modifier.fillMaxWidth(), enabled = study || answered,
                        )
                    }
                }
            }
        }
    }
}
