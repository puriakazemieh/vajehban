package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.linguistics.DictEntryModel
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import org.jetbrains.compose.resources.stringResource

private typealias Send = (LibraryIntent) -> Unit
private typealias Speak = (String, Float) -> Unit

internal fun GrammarTopicUi.matches(filter: String?, query: String) =
    (filter == null || level == filter) && (title.contains(query, true) || summaryFa.contains(query, true) ||
        examples.any { it.first.contains(query, true) || it.second.contains(query) })

internal fun ReadingStoryUi.matches(filter: String?, query: String) =
    (filter == null || level == filter) && (titleDe.contains(query, true) || titleFa.contains(query) ||
        paragraphs.any { it.first.contains(query, true) || it.second.contains(query) })

internal fun localWords(lines: List<Pair<String, String>>): List<DictEntryModel> =
    lines.asSequence().flatMap { it.first.splitToSequence(' ', '\n') }.distinct()
        .mapNotNull { OfflineDictionaryEngine.lookupExactOrInflected(it)?.entry }
        .filter { it.meaningsFa.isNotEmpty() }.distinctBy { it.id }.take(32).toList()

@Composable
internal fun LevelChooser(levels: List<String>, selected: String?, send: Send) {
    val c = VajehbanTheme.colors
    val group = listOf<String?>(null) + levels
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val count = minOf(4, group.size)
        val width = ((maxWidth - 5.dp * (count - 1)) / count).coerceAtLeast(64.dp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            group.forEach { level ->
                val active = selected == level
                Box(Modifier.width(width).heightIn(min = 44.dp).clip(RoundedCornerShape(13.dp))
                    .background(if (active) c.primary else c.secondary)
                    .selectable(active, role = Role.Tab) { send(LibraryIntent.SetLevel(level)) },
                    contentAlignment = Alignment.Center) {
                    Text(level ?: stringResource(Res.string.drill_all), color = if (active) c.inverse else c.muted,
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
            Icon(icon, null, Modifier.size(23.dp), ink)
        }
        Column(Modifier.weight(1f)) {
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
        .clickable(role = Role.Button) { speak(de, 1f) }.padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(fa, Modifier.weight(1f), color = c.muted, fontSize = 14.sp)
        BidiText(de, Modifier.weight(1.2f), color = c.ink, textAlign = TextAlign.Left, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), Modifier.size(20.dp), c.brand)
    }
}

@Composable
internal fun GrammarPanel(topic: GrammarTopicUi, close: () -> Unit, speak: Speak, drill: (String) -> Unit) {
    val c = VajehbanTheme.colors
    val topics = LibraryCatalog.grammarTopics
    val index = topics.indexOf(topic) + 1
    val title = if (topic.id == 1L) stringResource(Res.string.l42_article) else topic.title.substringBefore(" (")
    Column(Modifier.fillMaxSize()) {
        DetailHeading(title, close)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row {
                Text(topic.level, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = c.ink)
                Text(stringResource(Res.string.review_queue_position, index.toFa(), topics.size.toFa()), color = c.brand)
            }
            ExamProgressBar(index.toFloat() / topics.size)
            Column(Modifier.fillMaxWidth().background(c.lavender, RoundedCornerShape(20.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val label = topic.title.substringAfter(" (", "").removeSuffix(")")
                if (label.isNotBlank()) BidiText(label.replace(" / ", "  ·  "), Modifier.fillMaxWidth(),
                    color = c.brand, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(topic.summaryFa, color = c.ink, fontSize = 16.sp, lineHeight = 26.sp)
            }
            topic.examples.forEach { (de, fa) ->
                val terms = de.split(" / ")
                val meanings = fa.split(" / ")
                if (terms.size == meanings.size) {
                    terms.zip(meanings).forEach { (term, meaning) -> StudyExample(term, meaning, speak) }
                } else StudyExample(de, fa, speak)
            }
            val example = topic.context ?: remember(topic) {
                topic.examples.asSequence().flatMap { it.first.split(' ') }
                    .mapNotNull { OfflineDictionaryEngine.lookupExactOrInflected(it)?.entry }
                    .flatMap { it.examples }.firstOrNull()
            }
            if (example != null) {
                Text(stringResource(Res.string.l42_example), color = c.ink, fontWeight = FontWeight.ExtraBold)
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface)
                    .clickable { speak(example.de, 1f) }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BidiText(example.de, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.ink, fontWeight = FontWeight.Bold)
                    Text(example.fa, color = c.muted)
                }
            }
        }
        VajehbanPrimaryButton(stringResource(Res.string.l42_practice), { drill(topic.relatedDrillId) }, Modifier.fillMaxWidth().padding(18.dp))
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
internal fun ListeningPanel(s: LibraryState, send: Send, play: Speak, stop: () -> Unit) {
    val c = VajehbanTheme.colors
    val item = s.selectedAudio ?: return
    val words = remember(item) { localWords(item.lines) }
    val index = s.currentLine
    val end = s.endLine ?: index
    val title = if (item.id == 4L) stringResource(Res.string.l42_station) else item.title
    val speak = {
        val range = if (s.loopAbActive) item.lines.slice(index..end) else item.lines.drop(index)
        val text = range.joinToString(". ") { it.first }
        play(if (s.loopAbActive) "$text. $text" else text, s.audioSpeed)
    }
    Column(Modifier.fillMaxSize().imePadding()) {
        DetailHeading(title, { send(LibraryIntent.CloseDetail) }, stringResource(Res.string.l42_options),
            { send(LibraryIntent.ToggleAudioOptions) })
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SceneImage(if (item.id == 3L) Res.drawable.vb_scene_01 else Res.drawable.vb_scene_04, 206.dp)
            BidiText(item.title, color = c.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(listOf(item.kind, item.artistOrSource, item.level).joinToString(" · "), color = c.muted, fontSize = 13.sp)
            Column(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(20.dp)).padding(14.dp)) {
                ExamProgressBar((index + 1f) / item.lines.size.coerceAtLeast(1))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(Res.string.lib_progress, (index + 1).toFa(), item.lines.size.toFa()), color = c.muted, fontSize = 12.sp)
                    IconButton({ stop(); send(LibraryIntent.Line(index - 1)) }, enabled = index > 0) {
                        Icon(VajehbanIcons.ArrowRight, stringResource(Res.string.l42_prev), tint = if (index > 0) c.ink else c.subdued)
                    }
                    IconButton(speak) { Icon(VajehbanIcons.Play, stringResource(Res.string.lib_tts), tint = c.brand) }
                    IconButton(stop) { Icon(VajehbanIcons.Close, stringResource(Res.string.lib_stop), tint = c.ink) }
                    IconButton({ stop(); send(LibraryIntent.Line(index + 1)) }, enabled = index < item.lines.lastIndex) {
                        Icon(VajehbanIcons.ArrowLeft, stringResource(Res.string.l42_next), tint = if (index < item.lines.lastIndex) c.ink else c.subdued)
                    }
                }
                if (s.audioOptions) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.75f, 1f, 1.25f).forEach { speed ->
                        Text(speed.toString().toFa(), Modifier.clip(RoundedCornerShape(12.dp))
                            .background(if (s.audioSpeed == speed) c.lavender else c.surface)
                            .selectable(s.audioSpeed == speed) { send(LibraryIntent.SetAudioSpeed(speed)) }.padding(12.dp), color = c.brand)
                    }
                    Text(stringResource(Res.string.lib_repeat), Modifier.clip(RoundedCornerShape(12.dp))
                        .background(if (s.loopAbActive) c.primary else c.secondary)
                        .clickable { send(LibraryIntent.ToggleLoopAb) }.padding(12.dp),
                        color = if (s.loopAbActive) c.inverse else c.muted)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(false, true).forEach { vocabulary ->
                    val active = vocabulary == s.audioWords
                    Text(stringResource(if (vocabulary) Res.string.l42_words else Res.string.l42_text),
                        Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(if (active) c.primary else c.secondary)
                            .selectable(active, role = Role.Tab) { send(LibraryIntent.AudioWords(vocabulary)) }.padding(12.dp),
                        color = if (active) c.inverse else c.muted, textAlign = TextAlign.Center)
                }
            }
            if (s.audioWords) {
                if (words.isEmpty()) Text(stringResource(Res.string.l42_no_vocab), color = c.muted)
                words.forEach { StudyExample(it.lemma, it.meaningsFa.first(), play) }
            } else item.lines.forEachIndexed { n, (de, fa) ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(if (n in index..end) c.lavender else c.surface)
                    .clickable { send(LibraryIntent.Line(n)); play(de, s.audioSpeed) }.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BidiText(de, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.ink, fontWeight = FontWeight.Bold)
                    Text(fa, color = c.muted)
                    if (s.loopAbActive) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VajehbanSecondaryButton(stringResource(Res.string.lib_start), { send(LibraryIntent.Line(n)) }, Modifier.weight(1f))
                        VajehbanSecondaryButton(stringResource(Res.string.lib_end), { send(LibraryIntent.MarkEnd(n)) },
                            Modifier.weight(1f), enabled = n >= index)
                    }
                }
            }
        }
        VajehbanPrimaryButton(stringResource(Res.string.l42_listen), { send(LibraryIntent.ListeningExercise) },
            Modifier.fillMaxWidth().padding(18.dp))
    }
    if (s.listeningExercise) {
        val dismiss = { send(LibraryIntent.ListeningExercise) }
        AlertDialog(onDismissRequest = dismiss, containerColor = c.surface,
            title = { Text(stringResource(Res.string.l42_listen), color = c.ink) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(Res.string.l42_hear), color = c.ink)
                    VajehbanSecondaryButton(stringResource(Res.string.lib_tts), {
                        val line = item.lines.firstOrNull { it.first.contains(item.lyricsBlankWord, true) }
                        play(line?.first ?: item.lyricsBlankWord, s.audioSpeed)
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
