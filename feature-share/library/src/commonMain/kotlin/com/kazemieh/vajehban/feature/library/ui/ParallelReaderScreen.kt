package com.kazemieh.vajehban.feature.library.ui

import com.kazemieh.vajehban.common.model.LexemeStatus
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
internal fun ParallelReaderScreen(
    state: LibraryState,
    send: (LibraryIntent) -> Unit,
    play: (String, Float) -> Unit,
    stop: () -> Unit,
    openWord: (String) -> Unit,
    trackedSpeech: (suspend (String, Float) -> Boolean)?,
) {
    val story = state.selectedStory ?: return
    val c = VajehbanTheme.colors
    val lines = story.paragraphs
    val index = state.currentLine.coerceIn(0, lines.lastIndex.coerceAtLeast(0))
    val current = lines.getOrNull(index)
    val chapter = story.chapterStarts.indexOfLast { it <= index }.coerceAtLeast(0)
    val chapterRange = story.chapterRange(chapter)
    val words = remember(story) { localWords(lines) }
    val links = remember(current) { localWords(listOfNotNull(current)) }
    val scroll = key(story.id, index) { rememberScrollState() }
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var narration by remember(story.id) { mutableStateOf<Job?>(null) }
    var narrating by remember(story.id) { mutableStateOf(false) }
    val stopCurrent by rememberUpdatedState(stop)

    fun stopNarration() {
        narration?.cancel()
        narration = null
        narrating = false
        stopCurrent()
    }

    DisposableEffect(story.id, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) stopNarration()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            stopNarration()
        }
    }
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(stringResource(Res.string.lib_read), { send(LibraryIntent.CloseDetail) },
                stringResource(if (state.bilingualParallel) Res.string.l42_on else Res.string.l42_off),
                { send(LibraryIntent.ToggleBilingual) })
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(story.titleFa.ifBlank { story.titleDe }, Modifier.weight(1f), color = c.ink,
                        fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    IconButton({
                        if (narrating) stopNarration()
                        else if (trackedSpeech == null) play(lines.joinToString(" ") { it.first }, state.audioSpeed)
                        else {
                            narrating = true
                            narration = scope.launch {
                                try {
                                    for (line in index until chapterRange.last + 1) {
                                        send(LibraryIntent.Line(line))
                                        if (!trackedSpeech(lines[line].first, state.audioSpeed)) break
                                    }
                                } finally {
                                    if (narration == coroutineContext[Job]) narrating = false
                                }
                            }
                        }
                    }, enabled = current != null) {
                        Icon(if (narrating) VajehbanIcons.Close else VajehbanIcons.Speaker,
                            stringResource(if (narrating) Res.string.parallel_stop else Res.string.l42_read), tint = c.brand)
                    }
                }
                if (story.chapterCount > 1) ChapterNavigation(chapter, story.chapterCount) {
                    stopNarration()
                    send(LibraryIntent.ReadChapter(it))
                }
                ExamProgressBar((index - chapterRange.first + 1f) / chapterRange.count().coerceAtLeast(1))
                lines.getOrNull(index - 1)?.let { previous ->
                    BidiText(previous.first, Modifier.fillMaxWidth(), color = c.ink, fontSize = 19.sp, textAlign = TextAlign.Left)
                }
                current?.let { (de, fa) ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.lavender)
                        .clickable(role = Role.Button) { stopNarration(); play(de, state.audioSpeed) }.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BidiText(de, Modifier.fillMaxWidth(), color = c.ink, fontSize = 19.sp, textAlign = TextAlign.Left)
                        if (state.bilingualParallel && fa.isNotBlank()) Text(fa, color = c.muted, fontSize = 15.sp)
                    }
                }
                lines.getOrNull(index + 1)?.let { next ->
                    BidiText(next.first, Modifier.fillMaxWidth(), color = c.ink, fontSize = 19.sp, textAlign = TextAlign.Left)
                }
                if (state.masteryFailed) Text(stringResource(Res.string.parallel_error), color = c.error)
                links.forEach { entry ->
                    val term = listOfNotNull(entry.article, entry.lemma).joinToString(" ")
                    val status = state.knownLexemes[entry.lemma.lowercase()] ?: LexemeStatus.NEW
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface)
                        .clickable(role = Role.Button) { openWord(entry.lemma) }.padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.meaningsFa.first(), Modifier.weight(1f), color = c.muted, fontSize = 14.sp)
                        BidiText(term, Modifier.weight(1.2f), color = c.ink, fontSize = 17.sp, textAlign = TextAlign.Left)
                        IconButton({ stopNarration(); play(term, state.audioSpeed) }) {
                            Icon(VajehbanIcons.Speaker, stringResource(Res.string.dict_voice_entry, term), tint = c.brand)
                        }
                    }
                    FlowRow(Modifier.fillMaxWidth().selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(LexemeStatus.NEW, LexemeStatus.DIFFICULT, LexemeStatus.LEARNING,
                            LexemeStatus.KNOWN, LexemeStatus.SEEN).forEach { value ->
                            val active = status == value
                            val title = when (value) {
                                LexemeStatus.NEW -> Res.string.z91_new
                                LexemeStatus.SEEN -> Res.string.parallel_seen
                                LexemeStatus.LEARNING -> Res.string.parallel_learning
                                LexemeStatus.KNOWN -> Res.string.parallel_known
                                LexemeStatus.DIFFICULT -> Res.string.parallel_difficult
                            }
                            val label = stringResource(title)
                            Text(label, Modifier.clip(RoundedCornerShape(13.dp))
                                .background(when {
                                    active -> c.primary
                                    value == LexemeStatus.NEW -> c.danger
                                    value == LexemeStatus.DIFFICULT -> c.amber
                                    value == LexemeStatus.KNOWN -> c.mint
                                    else -> c.lavender
                                })
                                .selectable(active, role = Role.RadioButton) {
                                    send(LibraryIntent.SetMastery(entry.lemma, value))
                                }.semantics { contentDescription = "$term $label" }.padding(horizontal = 13.dp, vertical = 13.dp),
                                color = if (active) c.inverse else c.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (words.isNotEmpty()) VajehbanSecondaryButton(stringResource(Res.string.l42_quiz),
                    { send(LibraryIntent.ReviewWord(0)) }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)
                .background(c.surface, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.75f, 1f, 1.25f).forEach { speed ->
                        FilterChip(state.audioSpeed == speed, { stopNarration(); send(LibraryIntent.SetAudioSpeed(speed)) },
                            label = { Text(if (speed == 1f) stringResource(Res.string.rv_normal) else speed.toString().toFa() + "×") })
                    }
                }
                PassageControls(index, lines.size, send, ::stopNarration, stringResource(Res.string.lib_read_section)) {
                    stopNarration()
                    if (current != null) play(current.first, state.audioSpeed)
                }
            }
        }
        state.wordIndex?.let { WordDialog(words, it, state.wordRevealed, send, play) }
    }
}

@Composable
internal fun ChapterNavigation(chapter: Int, count: Int, select: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(Res.string.lib_story_chapter, (chapter + 1).toFa(), count.toFa()),
            color = VajehbanTheme.colors.ink, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VajehbanSecondaryButton(stringResource(Res.string.lib_chapter_previous),
                { select(chapter - 1) }, Modifier.weight(1f), enabled = chapter > 0)
            VajehbanSecondaryButton(stringResource(Res.string.lib_chapter_next),
                { select(chapter + 1) }, Modifier.weight(1f), enabled = chapter + 1 < count)
        }
    }
}
