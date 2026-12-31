package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

private typealias ChapterSend = (LessonsIntent) -> Unit

@Composable
internal fun TextbooksScreen(state: LessonsState, send: ChapterSend, close: () -> Unit) {
    val c = VajehbanTheme.colors
    val query = state.bookQuery.trim()
    val books = LessonsCatalog.textbooks.groupBy { it.bookTitle }
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Column(Modifier.fillMaxSize()) {
            val guide = state.companionGuide
            DetailHeading(
                stringResource(if (guide) Res.string.companion_title else Res.string.b43_title),
                { if (guide) send(LessonsIntent.ToggleBookGuide) else close() },
                if (guide) null else stringResource(Res.string.companion_title),
                { send(LessonsIntent.ToggleBookGuide) },
                VajehbanIcons.Shelves,
            )
            val catalogScroll = key(guide) { rememberScrollState() }
            Column(Modifier.fillMaxSize().verticalScroll(catalogScroll).padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                VajehbanTextField(state.bookQuery, { send(LessonsIntent.FindBook(it)) },
                    stringResource(Res.string.book_search), search = true, clearLabel = stringResource(Res.string.dict_clear))
                if (guide) SceneImage(Res.drawable.vb_scene_11, 160.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (listOf<String?>(null) + LessonsCatalog.textbooks.map { it.level }.distinct()).forEach { level ->
                        val active = level == state.bookLevel
                        Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(13.dp))
                            .background(if (active) c.primary else c.secondary)
                            .selectable(active, role = Role.Tab) { send(LessonsIntent.FilterBook(level)) },
                            contentAlignment = Alignment.Center) {
                            Text(level?.let { "\u2066$it\u2069" } ?: stringResource(Res.string.book_level), color = if (active) c.inverse else c.muted,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (!guide) SceneImage(Res.drawable.vb_scene_06, 150.dp)
                val filtered = books.values.filter { chapters -> chapters.any { it.matchesBook(state.bookLevel, query) } }
                if (filtered.isEmpty()) Text(stringResource(Res.string.book_empty), color = c.muted)
                filtered.forEachIndexed { index, chapters ->
                    val current = chapters.firstOrNull { it.id == state.lastChapterId && it.matchesBook(state.bookLevel, query) }
                        ?: chapters.first { it.matchesBook(state.bookLevel, query) }
                    BookRow(index, "\u2068${current.bookTitle}\u2069", "\u2066${current.level}\u2069 · " +
                        stringResource(Res.string.b43_count, chapters.size.toFa(), chapters.sumOf { it.words.size }.toFa()),
                        current.id == state.lastChapterId, false) { send(LessonsIntent.OpenChapter(current)) }
                }
                LessonsCatalog.textbooks.find { it.id == state.lastChapterId && it.matchesBook(state.bookLevel, query) }?.let { last ->
                    VajehbanSecondaryButton(stringResource(Res.string.companion_resume) + " · " + last.bookTitle,
                        { send(LessonsIntent.OpenChapter(last)); send(LessonsIntent.StudyChapter) }, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

internal fun TextbookChapterUi.matchesBook(filter: String?, query: String) =
    (filter == null || level == filter) && (level.equals(query, true) || bookTitle.contains(query, true) || chapterTitle.contains(query, true) ||
        words.any { it.first.contains(query, true) || it.second.contains(query) } || examples.values.any { it.contains(query, true) })

@Composable
private fun BookRow(index: Int, title: String, subtitle: String, selected: Boolean, done: Boolean, open: () -> Unit) {
    val c = VajehbanTheme.colors
    val (ink, bg) = listOf(c.brand to c.lavender, c.success to c.mint, c.orange to c.amber, c.pink to c.rose)[index % 4]
    val shape = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(c.surface)
        .then(if (selected) Modifier.border(1.dp, c.brand, shape) else Modifier)
        .selectable(selected, role = Role.Button, onClick = open).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).background(bg, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(if (done) VajehbanIcons.Checked else VajehbanIcons.Shelves, null, Modifier.size(23.dp), ink)
        }
        Column(Modifier.weight(1f)) {
            BidiText(title, Modifier.fillMaxWidth(), textAlign = TextAlign.Right, forceLtr = false, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.ink)
            Text(subtitle, fontSize = 13.sp, color = c.muted)
        }
        Icon(VajehbanIcons.Next, stringResource(Res.string.book_open), Modifier.size(17.dp), c.muted)
    }
}

@Composable
internal fun ChapterScreen(state: LessonsState, send: ChapterSend) {
    val chapter = state.chapter ?: return
    val c = VajehbanTheme.colors
    val mode = state.chapterMode
    val overview = mode == ChapterMode.Overview
    val study = mode == ChapterMode.Study
    val title = when (mode) {
        ChapterMode.Overview -> chapter.bookTitle
        ChapterMode.Study -> stringResource(Res.string.b43_study, chapter.chapterTitle.substringBefore(" ·"))
        ChapterMode.Quiz -> stringResource(Res.string.b43_quiz, chapter.chapterTitle.substringBefore(" ·"))
        ChapterMode.Result -> stringResource(Res.string.book_result)
    }
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        key(chapter.id, mode, state.chapterIndex) {
            Column(Modifier.fillMaxSize()) {
                DetailHeading(title, { send(LessonsIntent.ChapterBack) },
                    if (overview && !state.vocabSaving) stringResource(Res.string.book_save_all) else null,
                    { send(LessonsIntent.AddChapterToBag(chapter)) }, VajehbanIcons.Add)
                Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val scroll = rememberScrollState()
                    if (study || mode == ChapterMode.Quiz) {
                        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                            QuestionColumn(maxHeight, Modifier.fillMaxSize().verticalScroll(scroll), spacing = 14.dp) {
                                ChapterQuestion(state, chapter, send)
                            }
                        }
                    } else Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (mode) {
                            ChapterMode.Overview -> {
                                SceneImage(Res.drawable.vb_scene_06, 192.dp)
                                val chapters = LessonsCatalog.textbooks.filter { it.bookTitle == chapter.bookTitle }
                                val total = chapters.sumOf { it.words.size }
                                val seen = chapters.sumOf { state.chapterProgress[it.id] ?: 0 }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(Res.string.b43_status), Modifier.weight(1f), color = c.ink,
                                        fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                    Text(stringResource(Res.string.review_queue_position, seen.toFa(), total.toFa()), color = c.brand)
                                }
                                ExamProgressBar(seen.toFloat() / total.coerceAtLeast(1))
                                chapters.forEachIndexed { index, ch ->
                                    val count = state.chapterProgress[ch.id] ?: 0
                                    val label = when (count) {
                                        0 -> stringResource(Res.string.book_unread)
                                        ch.words.size -> stringResource(Res.string.book_done)
                                        else -> stringResource(Res.string.review_queue_position, count.toFa(), ch.words.size.toFa())
                                    }
                                    BookRow(index, ch.chapterTitle, stringResource(Res.string.book_words, ch.words.size.toFa()) + " · " + label,
                                        ch.id == chapter.id, count == ch.words.size) {
                                        send(LessonsIntent.OpenChapter(ch))
                                    }
                                }
                                chapter.words.forEach { (de, fa, article) ->
                                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface)
                                        .clickable(role = Role.Button) { send(LessonsIntent.Speak(listOfNotNull(article, de).joinToString(" "))) }.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(fa, Modifier.weight(1f), color = c.muted, fontSize = 14.sp)
                                        BidiText(listOfNotNull(article, de).joinToString(" "), Modifier.weight(1.2f),
                                            textAlign = TextAlign.Left, color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), Modifier.size(20.dp), c.brand)
                                    }
                                }
                            }
                            ChapterMode.Result -> {
                                SceneImage(Res.drawable.vb_scene_06, 192.dp)
                                Text(stringResource(Res.string.book_summary, state.chapterScore.toFa(), state.chapterLength.toFa()),
                                    color = c.brand, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                VajehbanPrimaryButton(stringResource(Res.string.book_retry),
                                    { send(LessonsIntent.QuizChapter) }, Modifier.fillMaxWidth())
                                VajehbanSecondaryButton(stringResource(Res.string.book_overview),
                                    { send(LessonsIntent.ChapterBack) }, Modifier.fillMaxWidth())
                            }
                            else -> Unit
                        }
                    }
                    if (state.vocabSaving) Text(stringResource(Res.string.d41_saving), color = c.muted)
                    if (state.chapterSaveError == chapter.id) {
                        Text(stringResource(Res.string.chapter_save_failed), color = c.error)
                    }
                    if (overview) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VajehbanPrimaryButton(stringResource(Res.string.book_study),
                            { send(LessonsIntent.StudyChapter) }, Modifier.weight(1f))
                        VajehbanSecondaryButton(stringResource(Res.string.book_test),
                            { send(LessonsIntent.QuizChapter) }, Modifier.weight(1f), height = 54.dp)
                    } else if (study || mode == ChapterMode.Quiz) {
                        val check = !study && state.chapterChoice == null
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            VajehbanPrimaryButton(stringResource(when {
                                check -> Res.string.ex37_check
                                state.chapterIndex == state.chapterLength - 1 -> Res.string.book_finish
                                else -> Res.string.next
                            }), { send(if (check) LessonsIntent.CheckChapter else LessonsIntent.NextChapterWord) },
                                Modifier.weight(1f), enabled = !check || state.pendingChoice != null)
                            if (study) VajehbanSecondaryButton(stringResource(Res.string.book_add),
                                { send(LessonsIntent.SaveChapterWord) }, Modifier.weight(1f), height = 54.dp, enabled = !state.vocabSaving)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterQuestion(s: LessonsState, chapter: TextbookChapterUi, send: ChapterSend) {
    val c = VajehbanTheme.colors
    val study = s.chapterMode == ChapterMode.Study
    val (de, fa, article) = chapter.words[s.wordPosition]
    val term = listOfNotNull(article, de).joinToString(" ")
    val example = chapter.examples[de]
    val prompt = example?.takeIf { !study && it.contains(de) }?.replace(de, "…")?.replace("….", "…")
    Row {
        Text(if (study) chapter.chapterTitle.substringAfter(" · ") else stringResource(Res.string.b43_pick),
            Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = c.ink)
        Text(stringResource(Res.string.review_queue_position, (s.chapterIndex + 1).toFa(), s.chapterLength.toFa()), color = c.brand, fontSize = 13.sp)
    }
    ExamProgressBar((s.chapterIndex + 1f) / s.chapterLength)
    Column(Modifier.fillMaxWidth().layoutId(QuestionPart.Prompt)
        .background(c.surface, RoundedCornerShape(20.dp)).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
        SceneImage(when (chapter.id) {
            "vb_berlin_1" -> Res.drawable.vb_scene_04
            "vb_berlin_2" -> Res.drawable.vb_scene_01
            "vb_berlin_4" -> Res.drawable.vb_scene_06
            else -> Res.drawable.vb_scene_03
        }, if (study) 189.dp else if (prompt == null) 124.dp else 155.dp)
        BidiText(prompt ?: term, textAlign = TextAlign.Center, color = c.ink,
            fontSize = if (study) 32.sp else 26.sp, fontWeight = FontWeight.Bold,
            style = androidx.compose.material3.LocalTextStyle.current.copy(lineHeight = if (study) 40.sp else 32.sp))
        if (prompt != null) Text(fa, color = c.muted, fontSize = 15.sp)
        if (study) {
            Text(fa, color = c.brand, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.size(76.dp).clip(CircleShape).background(c.primary).clickable(role = Role.Button) { send(LessonsIntent.Speak(term)) },
                contentAlignment = Alignment.Center) {
                Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), Modifier.size(34.dp), c.inverse)
            }
            if (example != null) BidiText(example, Modifier.clickable(role = Role.Button) { send(LessonsIntent.Speak(example)) },
                color = c.ink, fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
        } else if (prompt == null || s.chapterChoice != null) {
            Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak),
                Modifier.size(48.dp).clickable(role = Role.Button) { send(LessonsIntent.Speak(term)) }.padding(8.dp), c.brand)
        }
    }
    if (!study) {
        val options = remember(chapter.id, s.wordPosition, s.quizOrder) {
            val random = kotlin.random.Random(chapter.id.hashCode() + s.quizOrder.hashCode() + s.wordPosition)
            val all = chapter.words.distinctBy { it.second }
            if (prompt == null) all.shuffled(random)
            else (all.filterNot { it.second == fa }.shuffled(random).take(2) + chapter.words[s.wordPosition]).shuffled(random)
        }
        options.forEach { (option, choice) ->
            val correct = s.chapterChoice != null && choice == fa
            val selected = s.pendingChoice == choice
            val wrong = s.chapterChoice == choice && !correct
            val shape = RoundedCornerShape(16.dp)
            Box(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape)
                .background(when { correct -> c.mint; wrong -> c.danger; selected -> c.lavender; else -> c.surface })
                .border(1.dp, when { correct -> c.success; wrong -> c.error; selected -> c.brand; else -> c.border }, shape)
                .selectable(selected, enabled = s.chapterChoice == null, role = Role.RadioButton) { send(LessonsIntent.AnswerChapter(choice)) }
                .padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                if (prompt == null) Text(choice, Modifier.padding(horizontal = 24.dp), color = c.ink, fontSize = 17.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                else BidiText(option, Modifier.padding(horizontal = 24.dp), color = c.ink, fontSize = 17.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                Box(Modifier.align(Alignment.CenterEnd).size(21.dp).border(1.dp, c.subdued, CircleShape)
                    .background(when { correct -> c.success; wrong -> c.error; selected -> c.brand; else -> c.surface }, CircleShape))
            }
        }
    }
}
