package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SyllabusScreen(state: LessonsState, send: (LessonsIntent) -> Unit) {
    val c = VajehbanTheme.colors
    Box(Modifier.fillMaxSize().background(c.background)) {
        Column {
            DetailHeading(stringResource(Res.string.lesson_syllabus), { send(LessonsIntent.ShowSyllabus) })
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SceneImage(Res.drawable.vb_scene_02, 166.dp)
                state.units.forEach { unit ->
                    Text(unit.title, color = c.ink, fontWeight = FontWeight.Bold)
                    Text(unit.subtitle, color = c.muted, fontSize = 13.sp)
                    unit.lessons.forEach { lesson ->
                        val locked = lesson.status == LessonStatus.LOCKED
                        val icon = when (lesson.status) {
                            LessonStatus.LOCKED -> VajehbanIcons.Lock
                            LessonStatus.DONE -> VajehbanIcons.Check
                            LessonStatus.CURRENT -> VajehbanIcons.Play
                        }
                        VajehbanCard(Modifier.fillMaxWidth(),
                            onClick = if (locked) null else ({ send(LessonsIntent.OpenLesson(lesson)) })) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(icon, if (locked) stringResource(Res.string.lesson_lock) else null, tint = if (locked) c.muted else c.brand)
                                Text(lesson.title, Modifier.weight(1f), color = c.ink)
                                BidiText(lesson.level, color = c.brand)
                            }
                        }
                    }
                }
            }
            state.currentLesson?.takeIf { it.status != LessonStatus.LOCKED }?.let { next ->
                VajehbanPrimaryButton(stringResource(Res.string.lesson_continue) + " · " + next.level,
                    { send(LessonsIntent.OpenLesson(next)) }, Modifier.fillMaxWidth().padding(18.dp))
            }
        }
    }
}

@Composable
internal fun SoundLesson(state: LessonsState, send: (LessonsIntent) -> Unit) {
    val c = VajehbanTheme.colors
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1 to Res.string.lesson_letters, 0 to Res.string.lesson_umlauts, 2 to Res.string.lesson_mixed,
            3 to Res.string.lesson_all_sounds).forEach { (index, label) ->
            FilterChip(state.soundGroup == index, { send(LessonsIntent.PickSoundGroup(index)) },
                label = { Text(stringResource(label)) })
        }
    }
    val rules = when (state.soundGroup) {
        0 -> LessonsCatalog.phonetics.filter { it.grapheme in listOf("ä", "ö", "ü", "ß") }
        1 -> emptyList()
        2 -> LessonsCatalog.phonetics.filter { it.grapheme !in listOf("ä", "ö", "ü", "ß") }
        else -> LessonsCatalog.phonetics
    }
    val labels = if (state.soundGroup == 1) ('A'..'Z').map { it.toString() } else rules.map { it.grapheme }
    val selected = labels.getOrNull(state.soundIndex) ?: return
    val sound = rules.getOrNull(state.soundIndex)
    VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = c.lavender) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val symbol = if (selected.length == 1 && selected != "ß") selected.uppercase() + "  " + selected.lowercase() else selected
            BidiText(symbol, color = c.brand, fontSize = 64.sp, fontWeight = FontWeight.ExtraBold)
            IconButton({ send(LessonsIntent.Speak(sound?.exampleDe ?: selected)) },
                modifier = Modifier.size(66.dp), colors = androidx.compose.material3.IconButtonDefaults.iconButtonColors(containerColor = c.primary)) {
                Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = c.inverse)
            }
            if (sound != null) {
                BidiText(sound.exampleDe, color = c.ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(sound.exampleFa, color = c.muted)
                BidiText(sound.ipa, color = c.brand)

            }
        }
    }
    if (sound == null) Text(stringResource(Res.string.lesson_examples), color = c.muted)
    labels.chunked(4).forEachIndexed { row, values ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            values.forEachIndexed { col, value ->
                val idx = 4 * row + col
                FilterChip(idx == state.soundIndex, {
                    send(LessonsIntent.PickSound(idx))
                    send(LessonsIntent.Speak(rules.getOrNull(idx)?.exampleDe ?: value))
                }, label = { BidiText(if (value == "ß") value else value.uppercase()) }, modifier = Modifier.weight(1f))
            }
        }
    }
    if (sound != null) VajehbanCard(Modifier.fillMaxWidth()) {
        Text(sound.persianGuide, color = c.ink)
    }
}
