package com.kazemieh.vajehban.feature.library.ui

import com.kazemieh.vajehban.common.model.LexemeStatus
import com.kazemieh.vajehban.audio.LessonAudioPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.study.a1GrammarDrillId
import com.kazemieh.vajehban.common.study.a2GrammarDrillId
import com.kazemieh.vajehban.common.study.b1GrammarDrillId
import com.kazemieh.vajehban.common.study.b2GrammarDrillId
import com.kazemieh.vajehban.common.study.c1GrammarDrillId
import com.kazemieh.vajehban.common.study.c2GrammarDrillId
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.linguistics.DictEntryModel
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.CancellationException
import org.koin.compose.koinInject

private typealias Send = (LibraryIntent) -> Unit
private typealias Speak = (String, Float) -> Unit

// Suggested time for the guided exercise, independent of any user's recorded activity.
internal fun GrammarTopicUi.studyMinutes() = when (id) {
    1L -> 5
    2L -> 8
    7L -> 12
    11L -> 15
    else -> 4 + examples.size * 2 + if (level in listOf("B1", "B2", "C1")) 4 else 0
}

@Composable
internal fun GrammarTopicUi.shortTitle() = when (id) {
    1L -> stringResource(Res.string.l42_article)
    2L -> stringResource(Res.string.lib_word_order)
    7L -> stringResource(Res.string.lib_separable)
    11L -> stringResource(Res.string.lib_simple_past)
    else -> title.substringBefore(" (")
}

private fun searchKey(value: String): String =
    com.kazemieh.vajehban.linguistics.GermanLinguistics.normalizeSearchQuery(value.replace('\u200c', ' '))
        .replace(" ", "")

internal fun matchesLesson(
    level: String, filter: String?, query: String, fields: List<String>, lines: List<Pair<String, String>>,
): Boolean {
    if (filter != null && level != filter) return false
    if (query.isBlank()) return true
    val key = searchKey(query)
    return fields.any { key in searchKey(it) } ||
        lines.any { (de, fa) -> key in searchKey(de) || key in searchKey(fa) }
}

internal fun GrammarTopicUi.matches(filter: String?, query: String, label: String = title) =
    matchesLesson(level, filter, query, listOf(title, label, summaryFa), examples)

internal fun ReadingStoryUi.matches(filter: String?, query: String) =
    matchesLesson(level, filter, query, listOf(titleDe, titleFa), paragraphs)

internal fun localWords(lines: List<Pair<String, String>>): List<DictEntryModel> =
    lines.asSequence().flatMap { it.first.readingTokens() }.mapNotNull { it.readingTerm() }.distinct()
        .mapNotNull { OfflineDictionaryEngine.lookupExactOrInflected(it)?.entry }
        .filter { it.meaningsFa.isNotEmpty() }.distinctBy { it.id }.take(32).toList()

@Composable
internal fun LevelChooser(levels: List<String>, selected: String?, send: Send, importing: Boolean = false) {
    val c = VajehbanTheme.colors
    val group = listOf<String?>(null) + levels
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val count = minOf(4, group.size)
        val width = ((maxWidth - 5.dp * (count - 1)) / count).coerceAtLeast(64.dp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            group.forEach { level ->
                val active = selected == level
                Box(Modifier.width(width).heightIn(min = 48.dp).clip(RoundedCornerShape(13.dp))
                    .background(if (active) c.primary else c.secondary)
                    .selectable(active, role = Role.Tab) { send(if (importing) LibraryIntent.ImportLevel(level) else LibraryIntent.SetLevel(level)) },
                    contentAlignment = Alignment.Center) {
                    Text(level ?: stringResource(if (importing) Res.string.reader_unspecified else Res.string.drill_all), color = if (active) c.inverse else c.muted,
                        fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
internal fun StudyListRow(index: Int, icon: ImageVector, title: String, subtitle: String, open: () -> Unit) {
    val c = VajehbanTheme.colors
    val (ink, bg) = listOf(c.brand to c.lavender, c.success to c.mint, c.orange to c.amber, c.pink to c.rose)[index % 4]
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface)
        .clickable(role = Role.Button, onClick = open).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(44.dp).background(bg, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            val iconSize = Modifier.size(23.dp)
            Icon(icon, null, if (icon == VajehbanIcons.Play) iconSize.border(2.dp, ink, CircleShape).padding(3.dp) else iconSize, ink)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = c.ink, fontSize = 16.sp, lineHeight = 23.sp)
            Text(subtitle, color = c.muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), c.muted)
    }
}

@Composable
internal fun StudyExample(de: String, fa: String, speak: Speak) {
    val c = VajehbanTheme.colors
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clip(RoundedCornerShape(16.dp)).background(c.surface)
        .clickable(role = Role.Button) { speak(de, 1f) }.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(fa, Modifier.weight(1f), color = c.muted, fontSize = 14.sp)
        BidiText(de, Modifier.weight(1.2f), color = c.ink, textAlign = TextAlign.Left, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Icon(VajehbanIcons.Speaker, stringResource(Res.string.speak_term, de), Modifier.size(20.dp), c.brand)
    }
}

@Composable
internal fun GrammarPanel(topic: GrammarTopicUi, close: () -> Unit, speak: Speak, drill: (String) -> Unit) {
    val c = VajehbanTheme.colors
    val foundation = topic.id in LibraryCatalog.foundations
    val topics = LibraryCatalog.grammarTopics.filter { (it.id in LibraryCatalog.foundations) == foundation }
    val index = topics.indexOf(topic) + 1
    val title = topic.shortTitle()
    Column(Modifier.fillMaxSize()) {
        DetailHeading(title, close)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row {
                Text(if (foundation) stringResource(Res.string.lib_foundation) else topic.level, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = c.ink)
                Text(stringResource(Res.string.review_queue_position, index.toFa(), topics.size.toFa()), color = c.brand, fontSize = 13.sp)
            }
            ExamProgressBar(index.toFloat() / topics.size)
            Column(Modifier.fillMaxWidth().background(c.lavender, RoundedCornerShape(20.dp)).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val label = topic.title.substringAfter(" (", "").removeSuffix(")")
                if (label.isNotBlank()) BidiText(label.replace(" / ", "   •   "), Modifier.fillMaxWidth(),
                    color = c.brand, fontSize = 29.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(if (topic.id == 1L) stringResource(Res.string.lib_article_intro) else topic.summaryFa, color = c.ink, fontSize = 17.sp, lineHeight = 26.sp)
            }
            if (topic.id == 1L) {
                StudyExample(stringResource(Res.string.lib_example_m), stringResource(Res.string.lib_article_m), speak)
                StudyExample(stringResource(Res.string.lib_example_f), stringResource(Res.string.lib_article_f), speak)
                StudyExample(stringResource(Res.string.lib_example_n), stringResource(Res.string.lib_article_n), speak)
                Text(stringResource(Res.string.l42_example), color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                val trip = stringResource(Res.string.lib_trip_de)
                VajehbanCard(Modifier.fillMaxWidth(), onClick = { speak(trip, 1f) }) {
                    BidiText(trip, Modifier.fillMaxWidth(), color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(Res.string.lib_trip_example), color = c.muted, fontSize = 15.sp)
                }
                Text(topic.summaryFa, color = c.ink, fontSize = 16.sp, lineHeight = 26.sp)
            }
            topic.examples.forEach { (de, fa) ->
                val terms = de.split(" / ")
                val meanings = fa.split(" / ")
                if (terms.size == meanings.size) {
                    terms.zip(meanings).forEach { (term, meaning) -> StudyExample(term, meaning, speak) }
                } else StudyExample(de, fa, speak)
            }
            val example = topic.context
            if (example != null) {
                Text(stringResource(Res.string.l42_example), color = c.ink, fontWeight = FontWeight.ExtraBold)
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface)
                    .clickable { speak(example.de, 1f) }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BidiText(example.de, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.ink, fontWeight = FontWeight.Bold)
                    Text(example.fa, color = c.muted)
                }
            }
        }
        val drillId = when (topic.level) {
            "A1" -> a1GrammarDrillId(topic.id)
            "A2" -> a2GrammarDrillId(topic.id)
            "B1" -> b1GrammarDrillId(topic.id)
            "B2" -> b2GrammarDrillId(topic.id)
            "C1" -> c1GrammarDrillId(topic.id)
            "C2" -> c2GrammarDrillId(topic.id)
            else -> topic.relatedDrillId
        }
        VajehbanPrimaryButton(
            stringResource(if (topic.id == 1L) Res.string.lib_practice_article else Res.string.l42_practice),
            { drill(drillId) }, Modifier.fillMaxWidth().padding(18.dp),
        )
    }
}

@Composable
internal fun WordDialog(words: List<DictEntryModel>, index: Int, revealed: Boolean, send: Send, speak: Speak) {
    val word = words.getOrNull(index) ?: return
    val c = VajehbanTheme.colors
    val dismiss = { send(LibraryIntent.ReviewWord(null)) }
    AlertDialog(onDismissRequest = dismiss, containerColor = c.surface,
        title = { Text(stringResource(Res.string.review_queue_position, (index + 1).toFa(), words.size.toFa()), color = c.brand) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val text = listOfNotNull(word.article, word.lemma).joinToString(" ")
                BidiText(text, Modifier.clickable { speak(text, 1f) }.padding(vertical = 16.dp), fontSize = 26.sp, color = c.ink)
                if (revealed) Text(word.meaningsFa.joinToString("، "), color = c.success)
            }
        },
        confirmButton = {
            TextButton({
                if (!revealed) send(LibraryIntent.RevealWord)
                else send(LibraryIntent.ReviewWord((index + 1).takeIf { it < words.size }))
            }) {
                Text(stringResource(when {
                    !revealed -> Res.string.l42_answer
                    index == words.lastIndex -> Res.string.l42_finish
                    else -> Res.string.next
                }), color = c.brand)
            }
        }, dismissButton = { TextButton(dismiss) { Text(stringResource(Res.string.review_back), color = c.ink) } })
}

@Composable
internal fun PassageControls(
    index: Int, count: Int, send: Send, stop: () -> Unit, playLabel: String, play: () -> Unit,
) {
    val c = VajehbanTheme.colors
    ExamProgressBar((index + 1f) / count.coerceAtLeast(1))
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        Text(stringResource(Res.string.lib_progress, (index + 1).toFa(), count.toFa()), Modifier.weight(1f), color = c.muted, fontSize = 13.sp)
        IconButton({ stop(); send(LibraryIntent.Line(index - 1)) }, enabled = index > 0) {
            Icon(VajehbanIcons.ArrowRight, stringResource(Res.string.l42_prev), tint = if (index > 0) c.ink else c.subdued)
        }
        IconButton(play, enabled = count > 0) {
            Icon(VajehbanIcons.Play, playLabel, Modifier.size(36.dp).border(2.dp, c.brand, CircleShape).padding(5.dp), c.brand)
        }
        IconButton({ stop(); send(LibraryIntent.Line(index + 1)) }, enabled = index + 1 < count) {
            Icon(VajehbanIcons.ArrowLeft, stringResource(Res.string.l42_next), tint = if (index + 1 < count) c.ink else c.subdued)
        }
        val stopLabel = stringResource(Res.string.lib_stop)
        IconButton(stop, Modifier.semantics { contentDescription = stopLabel }) {
            Box(Modifier.size(16.dp).background(c.ink, RoundedCornerShape(3.dp)))
        }
    }
}

@Composable
internal fun ListeningPanel(s: LibraryState, send: Send, play: Speak, stop: () -> Unit) {
    val c = VajehbanTheme.colors
    val item = s.selectedAudio ?: return
    val words = remember(item) { localWords(item.lines) }
    val index = s.currentLine
    val end = if (s.loopAbActive) s.endLine ?: index else index
    val player = if (item.id == StationRecording.itemId) koinInject<LessonAudioPlayer>() else null
    val recording by produceState<ByteArray?>(null, player) {
        value = if (player?.isAvailable == true) {
            try {
                Res.readBytes(StationRecording.path)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        } else null
    }
    DisposableEffect(player) {
        onDispose { player?.stop() }
    }
    val stopAudio: () -> Unit = { player?.stop(); stop() }
    fun playRange(first: Int, last: Int, repeat: Boolean) {
        stopAudio()
        val clip = recording?.let { StationRecording.range(it, first, last) }
        if (clip == null || player?.play(clip, s.audioSpeed, repeat) != true) {
            play(item.passage(first, last, repeat), s.audioSpeed)
        }
    }
    val playText: Speak = { text, speed ->
        stopAudio()
        play(text, speed)
    }
    val title = when (item.id) {
        2L -> stringResource(Res.string.lib_podcast)
        3L -> stringResource(Res.string.lib_news)
        4L -> stringResource(Res.string.l42_station)
        else -> item.titleFa.ifBlank { item.title }
    }
    val audioLabel = stringResource(if (recording != null) Res.string.lib_station_audio else Res.string.lib_tts)
    val source = when (item.id) {
        2L -> "https://slowgerman.com/" to Res.string.source_slow_german_latest
        3L -> "https://learngerman.dw.com/de/langsam-gesprochene-nachrichten/s-60040332" to Res.string.source_dw_latest
        else -> null
    }
    val linkHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Column(Modifier.fillMaxSize().imePadding()) {
        DetailHeading(title, { send(LibraryIntent.CloseDetail) }, stringResource(Res.string.l42_options),
            { send(LibraryIntent.ToggleAudioOptions) })
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(if (item.id == 2L) 10.dp else 11.dp)) {
            val coverHeight = when (item.id) {
                2L -> 205.dp
                3L -> 157.dp
                else -> 222.dp
            }
            SceneImage(if (item.id == 3L || item.id == 6L) Res.drawable.vb_scene_01 else Res.drawable.vb_scene_04, coverHeight)
            BidiText(item.title, color = c.ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            source?.let { (url, label) ->
                VajehbanSecondaryButton(stringResource(label), { linkHandler.openUri(url) }, Modifier.fillMaxWidth())
            }
            if (s.audioOptions) Text(listOf(item.kind, item.artistOrSource, item.level).joinToString(" · "), color = c.muted, fontSize = 13.sp)
            Column(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(20.dp)).padding(16.dp)) {
                PassageControls(index, item.lines.size, send, stopAudio, audioLabel) {
                    playRange(index, end, s.loopAbActive)
                }
                if (recording != null) {
                    Text(stringResource(Res.string.lib_station_interval,
                        clipTimeText(StationRecording.start(index)), clipTimeText(StationRecording.end(end))),
                        color = c.muted, fontSize = 13.sp)
                }
                if (s.audioOptions || s.loopAbActive || item.id == 3L) FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.75f, 1f, 1.25f).forEach { speed ->
                        Text((if (speed == 1f) stringResource(Res.string.rv_normal) else speed.toString().toFa() + "×"), Modifier.clip(RoundedCornerShape(12.dp))
                            .background(if (s.audioSpeed == speed) c.lavender else c.surface)
                            .selectable(s.audioSpeed == speed, role = Role.RadioButton) { stopAudio(); send(LibraryIntent.SetAudioSpeed(speed)) }.padding(12.dp), color = c.brand)
                    }
                    Text(stringResource(Res.string.lib_repeat), Modifier.clip(RoundedCornerShape(12.dp))
                        .background(if (s.loopAbActive) c.primary else c.secondary)
                        .selectable(s.loopAbActive, role = Role.Checkbox) { stopAudio(); send(LibraryIntent.ToggleLoopAb) }.padding(12.dp),
                        color = if (s.loopAbActive) c.inverse else c.muted)
                }
            }
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(false, true).forEach { vocabulary ->
                    val active = vocabulary == s.audioWords
                    Text(stringResource(if (vocabulary) Res.string.l42_words else Res.string.l42_text),
                        Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(if (active) c.primary else c.secondary)
                            .selectable(active, role = Role.Tab) { send(LibraryIntent.AudioWords(vocabulary)) }.padding(12.dp),
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) c.inverse else c.muted, textAlign = TextAlign.Center)
                }
            }
            if (s.audioWords) {
                if (words.isEmpty()) Text(stringResource(Res.string.l42_no_vocab), color = c.muted)
                words.forEach { StudyExample(listOfNotNull(it.article, it.lemma).joinToString(" "), it.meaningsFa.first(), playText) }
            } else item.lines.forEachIndexed { n, (de, fa) ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .semantics { selected = n in index..end }
                    .background(if (n in index..end) c.lavender else c.surface)
                    .clickable { send(LibraryIntent.Line(n)); playRange(n, n, false) }.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BidiText(de, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(fa, color = c.muted, fontSize = 15.sp)
                    if (s.loopAbActive) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VajehbanSecondaryButton(stringResource(Res.string.lib_start), { stopAudio(); send(LibraryIntent.Line(n)) }, Modifier.weight(1f))
                        VajehbanSecondaryButton(stringResource(Res.string.lib_end), { stopAudio(); send(LibraryIntent.MarkEnd(n)) },
                            Modifier.weight(1f), enabled = n >= index)
                    }
                }
            }
        }
        VajehbanPrimaryButton(stringResource(Res.string.l42_listen), { stopAudio(); send(LibraryIntent.ListeningExercise) },
            Modifier.fillMaxWidth().padding(18.dp))
    }
    if (s.listeningExercise) {
        val dismiss = { stopAudio(); send(LibraryIntent.ListeningExercise) }
        AlertDialog(onDismissRequest = dismiss, containerColor = c.surface,
            title = { Text(stringResource(Res.string.l42_listen), color = c.ink) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(Res.string.l42_hear), color = c.ink)
                    VajehbanSecondaryButton(audioLabel, {
                        val line = item.lines.indexOfFirst { it.first.contains(item.lyricsBlankWord, true) }
                        if (line >= 0) playRange(line, line, false) else playText(item.lyricsBlankWord, s.audioSpeed)
                    })
                    VajehbanTextField(s.lyricsGameInput, { send(LibraryIntent.LyricsInputChanged(it)) },
                        stringResource(Res.string.l42_word), inputDirection = TextDirection.Ltr)
                    if (s.lyricsGameChecked) {
                        val ok = s.lyricsGameInput.trim().equals(item.lyricsBlankWord, true)
                        BidiText(item.lyricsBlankWord, color = if (ok) c.success else c.error)
                    }
                }
            },
            confirmButton = { TextButton({ send(LibraryIntent.CheckLyricsGame) }, enabled = s.lyricsGameInput.isNotBlank()) {
                Text(stringResource(Res.string.drill_check), color = c.brand)
            } }, dismissButton = { TextButton(dismiss) { Text(stringResource(Res.string.review_back), color = c.ink) } })
    }
}

internal fun VideoLessonUi.matches(filter: String?, query: String) =
    matchesLesson(level, filter, query, listOf(title, descFa), subtitles)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun VideoPanel(s: LibraryState, send: Send, play: Speak, stop: () -> Unit, word: (String) -> Unit) {
    val v = s.selectedVideo ?: return
    val c = VajehbanTheme.colors
    val words = remember(v) { localWords(v.subtitles) }
    val draft = s.videoDrafts[v.id].orEmpty()
    val timedClip = v.timedClip
    Column(Modifier.fillMaxSize().imePadding()) {
        if (timedClip == null) {
            DetailHeading(v.title, { send(LibraryIntent.CloseDetail) }, stringResource(Res.string.v44_full),
                { play(v.subtitles.joinToString(" ") { it.first }, 1f) })
        } else {
            DetailHeading(v.title, { send(LibraryIntent.CloseDetail) })
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (timedClip != null) {
                TimedClipPlayer(v, timedClip, s.videoPlayback, s.videoTranslation, send, play, stop)
            } else {
                SceneImage(when (v.id) {
                    4L -> Res.drawable.vb_scene_04
                    6L -> Res.drawable.vb_scene_01
                    else -> Res.drawable.vb_scene_03
                }, 196.dp)
                Column(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(20.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(Res.string.video_missing), color = c.muted, fontSize = 13.sp)
                    if (v.subtitles.isNotEmpty()) {
                        val index = s.currentLine.coerceIn(v.subtitles.indices)
                        PassageControls(index, v.subtitles.size, send, stop, stringResource(Res.string.subtitles_audio)) {
                            play(v.subtitles[index].first, 1f)
                        }
                    }
                }
            }
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                val sections = listOf(Res.string.b43_video, Res.string.b43_word, Res.string.b43_note)
                val labels = if (timedClip?.practice == null) sections else sections + Res.string.clip_practice
                labels.forEachIndexed { index, label ->
                    val selected = s.videoSection == index
                    Text(stringResource(label), Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(13.dp))
                        .background(if (selected) c.primary else c.secondary)
                        .selectable(selected, role = Role.Tab) { send(LibraryIntent.VideoSection(index)) }
                        .padding(vertical = 12.dp), textAlign = TextAlign.Center,
                        color = if (selected) c.inverse else c.muted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            when (s.videoSection) {
                0 -> {
                    v.subtitles.forEachIndexed { index, (de, fa) ->
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .semantics { selected = s.currentLine == index }
                            .background(if (s.currentLine == index) c.lavender else c.surface)
                            .clickable {
                                send(LibraryIntent.Line(index))
                                if (timedClip == null) play(de, 1f)
                            }.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    remember(de) { de.readingTokens().toList() }.forEach { token ->
                                        val term = token.readingTerm()
                                        val action = if (term == null) Modifier else Modifier.clickable(role = Role.Button) {
                                            if (timedClip != null) send(LibraryIntent.PauseClip(v.id))
                                            word(term)
                                        }
                                        BidiText(token, action.padding(vertical = 4.dp),
                                            color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            if (s.videoTranslation) Text(fa, color = c.muted, fontSize = 15.sp)
                        }
                    }
                    val current = v.subtitles.getOrNull(s.currentLine)
                    val term = remember(current) {
                        current?.let { localWords(listOf(it)).firstOrNull { entry -> entry.article != null } }
                    }
                    if (term != null) {
                        StudyExample(listOfNotNull(term.article, term.lemma).joinToString(" "), term.meaningsFa.first(), play)
                    }
                    Text(v.descFa, color = c.muted)
                }
                1 -> {
                    if (words.isEmpty()) Text(stringResource(Res.string.l42_no_vocab), color = c.muted)
                    words.forEach { StudyExample(listOfNotNull(it.article, it.lemma).joinToString(" "), it.meaningsFa.first(), play) }
                }
                3 -> timedClip?.practice?.let { practice ->
                    ClipPracticePanel(practice, s.clipSelectedAnswer, s.clipAnswerChecked, send)
                }
                else -> {
                    VajehbanTextField(draft, { send(LibraryIntent.VideoDraft(it)) }, stringResource(Res.string.b43_note_hint),
                        Modifier.fillMaxWidth().heightIn(min = 128.dp), singleLine = false)
                    if (v.id in s.videoFailed) Text(stringResource(Res.string.v44_failed), color = c.error)
                    if (v.id in s.videoSaved) Text(stringResource(Res.string.v44_saved), color = c.success)
                    VajehbanPrimaryButton(stringResource(Res.string.b43_note_save), { send(LibraryIntent.SaveVideoNote) },
                        Modifier.fillMaxWidth(), enabled = draft.isNotBlank() && v.id !in s.videoSaving)
                }
            }
        }
    }
}

@Composable
internal fun PersonalReader(s: LibraryState, send: Send, play: Speak, stop: () -> Unit, word: (String) -> Unit) {
    val story = s.selectedStory ?: return
    val c = VajehbanTheme.colors
    val pages = remember(story) { story.sections() }
    val page = s.currentLine.coerceIn(0, pages.lastIndex.coerceAtLeast(0))
    val tokens = pages.getOrNull(page).orEmpty()
    val text = remember(tokens) { tokens.joinToString(" ") }
    val words = remember(text) { localWords(listOf(text to "")) }
    val scroll = remember(story.id, page) { androidx.compose.foundation.ScrollState(s.readerOffset) }
    val latest by rememberUpdatedState(page)
    val persisted = s.personal.any { it.id == story.id }
    val latestPersisted by rememberUpdatedState(persisted)
    LaunchedEffect(scroll, persisted) {
        if (persisted) {
            snapshotFlow { scroll.value.takeIf { scroll.viewportSize > 0 && !scroll.isScrollInProgress } }
                .filterNotNull()
                .collect { send(LibraryIntent.SavePosition(story.id, it)) }
        }
    }
    DisposableEffect(scroll) {
        onDispose {
            if (page == latest && latestPersisted && scroll.viewportSize > 0) {
                send(LibraryIntent.SavePosition(story.id, scroll.value))
            }
        }
    }
    fun move(index: Int) {
        stop()
        send(LibraryIntent.ReadSection(index))
    }
    Column(Modifier.fillMaxSize()) {
        DetailHeading(stringResource(Res.string.r45_reader), { send(LibraryIntent.CloseDetail) })
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(Res.string.lib_progress, (page + 1).toFa(), pages.size.coerceAtLeast(1).toFa()), color = c.brand)
            ExamProgressBar((page + 1f) / pages.size.coerceAtLeast(1))
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.75f, 1f, 1.25f).forEach { speed ->
                    FilterChip(s.audioSpeed == speed, { stop(); send(LibraryIntent.SetAudioSpeed(speed)) },
                        label = { Text(if (speed == 1f) stringResource(Res.string.rv_normal) else speed.toString().toFa() + "×") })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ play(text, s.audioSpeed) }, enabled = text.isNotBlank()) {
                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.l42_read), tint = c.brand)
                }
                BidiText(story.titleDe, Modifier.weight(1f), color = c.ink, fontSize = 25.sp,
                    fontWeight = FontWeight.Bold, forceLtr = story.titleDe.none { it in '؀'..'ۿ' })
            }
            CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    tokens.forEach { token ->
                        val term = token.readingTerm()
                        val clean = term?.lowercase().orEmpty()
                        val tint = when (s.knownLexemes[clean]) {
                            LexemeStatus.SEEN -> c.lexemeSeenBg
                            LexemeStatus.LEARNING -> c.lexemeLearningBg
                            else -> androidx.compose.ui.graphics.Color.Transparent
                        }
                        val action = if (term == null) Modifier else Modifier.clickable(role = Role.Button) {
                            send(LibraryIntent.CycleLexemeMastery(term))
                            word(term)
                        }
                        BidiText(token, Modifier.background(tint).then(action),
                            color = c.ink, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            var entryIndex by remember(story.id, page, words) { mutableIntStateOf(0) }
            words.getOrNull(entryIndex)?.let { entry ->
                Column(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(20.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (words.size > 1) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton({ entryIndex-- }, enabled = entryIndex > 0) {
                                Icon(VajehbanIcons.ArrowRight, stringResource(Res.string.reader_prev))
                            }
                            Text(stringResource(Res.string.review_queue_position,
                                (entryIndex + 1).toFa(), words.size.toFa()), color = c.ink)
                            IconButton({ entryIndex++ }, enabled = entryIndex < words.lastIndex) {
                                Icon(VajehbanIcons.ArrowLeft, stringResource(Res.string.book_next))
                            }
                        }
                    }
                    val term = listOfNotNull(entry.article, entry.lemma).joinToString(" ")
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { play(term, s.audioSpeed) },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BidiText(term, Modifier.weight(1f), color = c.ink, textAlign = TextAlign.Left,
                            fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.speak_term, term), Modifier.size(23.dp), c.brand)
                    }
                    Text(listOf(entry.meaningsFa.first(), entry.pos).filterNotNull().filter { it.isNotBlank() }
                        .joinToString("  •  "), color = c.ink, fontSize = 16.sp)
                    entry.plural?.takeIf { it.isNotBlank() }?.let {
                        Text(stringResource(Res.string.dict_plural, it), color = c.muted, fontSize = 15.sp)
                    }
                    val key = story.id to entry.lemma
                    if (s.personalOnly && story.id < 0) {
                        if (s.failedTerm == key) Text(stringResource(Res.string.d41_save_error), color = c.error)
                        VajehbanPrimaryButton(stringResource(when {
                            s.savingTerm == key -> Res.string.d41_saving
                            key in s.savedTerms -> Res.string.d41_saved
                            else -> Res.string.dr9_add
                        }), { send(LibraryIntent.SaveTerm(entry)) }, Modifier.fillMaxWidth(),
                            enabled = s.savingTerm == null && key !in s.savedTerms)
                        VajehbanSecondaryButton(stringResource(Res.string.reader_details), { word(entry.lemma) }, Modifier.fillMaxWidth())
                    } else VajehbanPrimaryButton(stringResource(Res.string.r45_word), { word(entry.lemma) }, Modifier.fillMaxWidth())
                }
                s.wordIndex?.takeIf { it in words.indices }?.let { WordDialog(words, it, s.wordRevealed, send, play) }
            }
            if (page < pages.lastIndex && words.isNotEmpty()) {
                VajehbanSecondaryButton(stringResource(Res.string.l42_quiz), { send(LibraryIntent.ReviewWord(0)) })
            }
        }
        Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (page > 0) VajehbanSecondaryButton(stringResource(Res.string.l42_prev), { move(page - 1) }, Modifier.weight(1f))
            val next = page < pages.lastIndex
            VajehbanPrimaryButton(stringResource(when {
                next -> Res.string.l42_next
                words.isNotEmpty() -> Res.string.l42_quiz
                else -> Res.string.l42_finish
            }), {
                when {
                    next -> move(page + 1)
                    words.isNotEmpty() -> send(LibraryIntent.ReviewWord(0))
                    else -> send(LibraryIntent.CloseDetail)
                }
            }, Modifier.weight(1f))
        }
    }
}
