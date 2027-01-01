package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.heading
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

private val syllabusLevels = listOf("A1", "A2", "B1", "B2")

@Composable
internal fun SyllabusScreen(state: LessonsState, send: (LessonsIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(stringResource(Res.string.lesson_syllabus), { send(LessonsIntent.ShowSyllabus) })
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SceneImage(Res.drawable.vb_scene_02, 161.dp)
                Text(stringResource(Res.string.syllabus_intro), color = colors.muted, fontSize = 15.sp,
                    lineHeight = 24.sp)
                val levels = syllabusLevels + state.units.flatMap { unit -> unit.lessons.map { it.level } }
                    .filterNot { it in syllabusLevels }.distinct().sorted()
                levels.forEachIndexed { index, level ->
                    val units = state.units.filter { unit -> unit.lessons.any { it.level == level } }
                    val lessons = units.flatMap { it.lessons }.filter { it.level == level }
                    val done = lessons.count { it.status == LessonStatus.DONE }
                    val complete = lessons.isNotEmpty() && done == lessons.size
                    val locked = lessons.all { it.status == LessonStatus.LOCKED }
                    val expanded = state.expandedSyllabusLevel == level
                    val status = stringResource(when {
                        lessons.isEmpty() -> Res.string.syllabus_unavailable
                        complete -> Res.string.path_done
                        locked -> Res.string.lesson_lock
                        else -> Res.string.lesson_continue
                    })
                    val disclosure = stringResource(if (expanded) Res.string.syllabus_expanded else Res.string.syllabus_collapsed)
                    val (background, foreground) = when (index % 4) {
                        0 -> colors.lavender to colors.brand
                        1 -> colors.mint to colors.success
                        2 -> colors.amber to colors.orange
                        else -> colors.rose to colors.pink
                    }
                    val title = when (level) {
                        "A1" -> Res.string.syllabus_a1
                        "A2" -> Res.string.syllabus_a2
                        "B1" -> Res.string.syllabus_b1
                        "B2" -> Res.string.syllabus_b2
                        "C1" -> Res.string.syllabus_c1
                        "C2" -> Res.string.syllabus_c2
                        else -> Res.string.lesson_syllabus
                    }
                    VajehbanCard(
                        Modifier.fillMaxWidth().testTag("syllabus-level-$level")
                            .semantics { stateDescription = if (lessons.isEmpty()) status else "$status · $disclosure" },
                        radius = 18.dp, borderColor = colors.surface, contentPadding = PaddingValues(12.dp),
                        onClick = if (lessons.isEmpty()) null else ({ send(LessonsIntent.ToggleSyllabusLevel(level)) }),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(background),
                                contentAlignment = Alignment.Center) {
                                Icon(when {
                                    complete -> VajehbanIcons.Checked
                                    locked -> VajehbanIcons.Lock
                                    else -> VajehbanIcons.Play
                                }, null, Modifier.size(23.dp), foreground)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(stringResource(Res.string.syllabus_level_title, level, stringResource(title)),
                                    color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(if (lessons.isEmpty()) status else stringResource(Res.string.syllabus_progress,
                                    units.size.toFa(), done.toFa(), lessons.size.toFa()), color = colors.muted,
                                    fontSize = 13.sp, lineHeight = 19.sp)
                            }
                            if (lessons.isNotEmpty()) Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
                        }
                    }
                    if (expanded) {
                        units.forEach { unit ->
                            Text(unit.title, Modifier.semantics { heading() }, color = colors.ink, fontWeight = FontWeight.Bold)
                            unit.lessons.filter { it.level == level }.forEach { lesson ->
                                val isLocked = lesson.status == LessonStatus.LOCKED
                                VajehbanCard(Modifier.fillMaxWidth().testTag("syllabus-lesson-${lesson.id}"),
                                    onClick = if (isLocked) null else ({ send(LessonsIntent.OpenLesson(lesson)) })) {
                                    Row(verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        val icon = when (lesson.status) {
                                            LessonStatus.LOCKED -> VajehbanIcons.Lock
                                            LessonStatus.DONE -> VajehbanIcons.Checked
                                            LessonStatus.CURRENT -> VajehbanIcons.Play
                                        }
                                        Icon(icon, if (isLocked) stringResource(Res.string.lesson_lock) else null,
                                            tint = if (isLocked) colors.muted else colors.brand)
                                        Text(lesson.title, Modifier.weight(1f), color = colors.ink)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            state.currentLesson?.takeIf { it.status != LessonStatus.LOCKED }?.let { next ->
                VajehbanPrimaryButton(stringResource(Res.string.syllabus_continue, next.level),
                    { send(LessonsIntent.OpenLesson(next)) },
                    Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp))
            }
        }
    }
}

private fun soundRules(group: Int) = when (group) {
    0 -> LessonsCatalog.phonetics.filter { it.grapheme in listOf("ä", "ö", "ü", "ß") }
    1 -> emptyList()
    2 -> LessonsCatalog.phonetics.filter { it.grapheme !in listOf("ä", "ö", "ü", "ß") }
    else -> LessonsCatalog.phonetics
}

private fun soundLabels(group: Int) =
    if (group == 1) ('A'..'Z').map { it.toString() } else soundRules(group).map { it.grapheme }

internal fun selectedSound(state: LessonsState): String? = soundLabels(state.soundGroup).getOrNull(state.soundIndex)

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
    val rules = soundRules(state.soundGroup)
    val labels = soundLabels(state.soundGroup)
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
