package com.kazemieh.vajehban.feature.practice.ui

import com.kazemieh.vajehban.designsystem.components.AnswerChoice
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

internal val focusDrills = mapOf(
    "speakingChallenge" to Res.string.z88_challenge,
    "pronun" to Res.string.drill_pronounce,
    "voiceCheck" to Res.string.vc_title,
    "shadow" to Res.string.drill_shadow,
    "listeningCard" to Res.string.drill_listen,
    "memory" to Res.string.drill_memory,
    "match" to Res.string.drill_match,
    "speed" to Res.string.drill_speed,
    "sprint" to Res.string.drill_speed,
    "dictation" to Res.string.drill_dictation,
)

private typealias Send = (PracticeIntent) -> Unit

@Composable
internal fun FocusDrillScreen(s: PracticeDrillState, send: Send, microphone: () -> Boolean, stop: () -> Unit) {
    val c = VajehbanTheme.colors
    val type = s.drillType
    val voice = type in voiceModes
    val pairs = type == "memory" || type == "match"
    val sprint = type == "sprint"
    val speed = type == "speed" || sprint
    val total = when {
        type == "voiceCheck" -> s.pronunciationCount
        type == "speakingChallenge" -> 1
        voice -> PracticeCatalog.shadowingSentences.size
        type == "memory" -> s.memoryCards.size / 2
        type == "match" -> s.matchLeft.size
        else -> s.mcItems.size
    }
    val position = if (pairs) s.score else s.currentIndex + 1
    val close = { send(PracticeIntent.Close) }
    val retry = { send(PracticeIntent.StartDrill(type, s.pronunciationSample)) }
    val focus = LocalFocusManager.current
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Column(Modifier.fillMaxSize().imePadding()) {
            DetailHeading(stringResource(focusDrills.getValue(type)), close,
                action = if (!s.isDone && (voice || type == "dictation"))
                    stringResource(if (!voice) Res.string.p40_hint else if (s.showingHint) Res.string.p40_hide else Res.string.p40_translate)
                else null, onAction = { send(PracticeIntent.ToggleHint) })
            if (s.isDone) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (voice || type == "listeningCard") {
                        Text(stringResource(Res.string.p40_done), color = c.ink, fontSize = 20.sp)
                        VajehbanPrimaryButton(stringResource(Res.string.drill_retry), retry, Modifier.fillMaxWidth())
                    } else if (pairs) {
                        DrillDoneCard(
                            score = s.score,
                            total = total,
                            extraNote = stringResource(Res.string.drill_moves, s.moves.toFa(), s.pairClock()),
                            onRetry = retry,
                            onClose = close,
                        )
                    } else DrillDoneCard(s.score, if (speed && !sprint) (s.currentIndex + if (s.isAnswered) 1 else 0).coerceAtLeast(s.score) else total,
                        if (speed) stringResource(Res.string.p40_best, (if (sprint) 10 else 60).toFa(), (if (sprint) s.sprintBestScore else s.speedBestScore).toFa()) else null, retry, close)
                }
                return@Column
            }
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(when {
                        speed -> Res.string.p40_time
                        pairs -> Res.string.p40_find
                        type == "dictation" -> Res.string.p40_input
                        type == "listeningCard" -> Res.string.drill_listen_sub
                        type == "voiceCheck" -> Res.string.vc_compare
                        type == "speakingChallenge" -> Res.string.challenge_breakfast
                        voice && s.currentIndex == 0 -> Res.string.travel_conversation
                        else -> Res.string.p40_conversation
                    }), Modifier.weight(1f), color = c.ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(if (speed) stringResource(Res.string.drill_timer, s.secondsLeft.toFa())
                        else if (type == "speakingChallenge") stringResource(Res.string.challenge_length)
                        else stringResource(Res.string.review_queue_position, position.toFa(), total.toFa()),
                        color = c.brand, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                if (type != "speakingChallenge") ExamProgressBar(if (speed) s.secondsLeft / (if (sprint) 10f else 60f) else position.toFloat() / total.coerceAtLeast(1))
                val scroll = key(type, s.currentIndex) { rememberScrollState() }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight),
                        verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        when {
                            pairs -> PairBoard(s, send)
                            speed -> SpeedQuestion(s, send, this@BoxWithConstraints.maxHeight)
                            type == "dictation" -> Dictation(s, send, this@BoxWithConstraints.maxHeight)
                            type == "voiceCheck" -> {
                                PronunciationComparison(s, send)
                                RecordingControls(s, send, stop)
                            }
                            else -> AudioCard(s, send, stop, this@BoxWithConstraints.maxHeight)
                        }
                    }
                }
                if (voice && s.recordingFailed) {
                    Text(
                        stringResource(Res.string.drill_failed),
                        Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        color = c.error, textAlign = TextAlign.Center, fontSize = 14.sp,
                    )
                }
                when {
                    pairs -> VajehbanPrimaryButton(stringResource(Res.string.p40_restart), retry, Modifier.fillMaxWidth())
                    speed -> VajehbanSecondaryButton(stringResource(Res.string.p40_skip),
                        { send(PracticeIntent.Next) }, Modifier.fillMaxWidth(), enabled = !s.isAnswered)
                    voice -> VajehbanPrimaryButton(stringResource(when {
                        s.isRecording -> Res.string.drill_stop
                        type == "voiceCheck" && s.lastClip != null -> Res.string.vc_record_again
                        else -> Res.string.drill_record
                    }), {
                        if (s.isRecording || microphone()) {
                            stop()
                            send(PracticeIntent.ToggleRecording)
                        } else send(PracticeIntent.MicrophoneUnavailable)
                    }, Modifier.fillMaxWidth(), enabled = s.recorderSupported)
                    else -> VajehbanPrimaryButton(stringResource(when {
                        s.isAnswered -> Res.string.next
                        type == "dictation" -> Res.string.drill_check
                        else -> Res.string.drill_reveal
                    }), {
                        focus.clearFocus()
                        stop()
                        send(when {
                            s.isAnswered -> PracticeIntent.Next
                            type == "dictation" -> PracticeIntent.CheckDictation
                            else -> PracticeIntent.RevealAudio
                        })
                    }, Modifier.fillMaxWidth(), enabled = type != "dictation" || s.dictationInput.isNotBlank())
                }
            }
        }
    }
}

@Composable
private fun Speaker(enabled: Boolean = true, play: () -> Unit) {
    val c = VajehbanTheme.colors
    Box(Modifier.size(76.dp).clip(CircleShape).background(if (enabled) c.primary else c.muted).clickable(enabled = enabled, role = Role.Button, onClick = play),
        contentAlignment = Alignment.Center) {
        Icon(VajehbanIcons.Speaker, stringResource(Res.string.drill_play), Modifier.size(34.dp), c.inverse)
    }
}

@Composable
private fun AudioCard(s: PracticeDrillState, send: Send, stop: () -> Unit, available: androidx.compose.ui.unit.Dp) {
    val c = VajehbanTheme.colors
    val listen = s.drillType == "listeningCard"
    val item = s.mcItems.getOrNull(s.currentIndex)
    if (s.drillType == "speakingChallenge") {
        SceneImage(Res.drawable.vb_scene_03, 197.dp)
        Text(stringResource(Res.string.challenge_steps), Modifier.fillMaxWidth(), color = c.ink, fontSize = 16.sp)
        for ((phraseId, label) in listOf(
            Res.string.challenge_request to Res.string.challenge_order,
            Res.string.challenge_cost to Res.string.challenge_ask,
        )) {
            val phrase = stringResource(phraseId)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface)
                .clickable(enabled = !s.isRecording, role = Role.Button) { send(PracticeIntent.Speak(phrase)) }
                .padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(label), Modifier.weight(1f), color = c.brand, fontSize = 13.sp)
                BidiText(phrase, Modifier.weight(1.2f), color = c.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
        if (s.showingHint) Text(stringResource(Res.string.z88_request_fa), color = c.muted)
        RecordingControls(s, send, stop)
        return
    }
    val pair = PracticeCatalog.shadowingSentences.getOrNull(s.currentIndex)
    val phrase = if (listen) item?.germanKey ?: return else pair?.german ?: return
    val play = { send(PracticeIntent.Speak(phrase)) }
    val cardHeight = if (listen) available else (available - 168.dp).coerceAtLeast(320.dp)
    Column(Modifier.heightIn(min = cardHeight).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.surface)
        .then(if (listen) Modifier.clickable(onClick = play) else Modifier).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
        if (listen) WordIllustration(phrase, 178.dp)
        else SceneImage(when (pair?.scene ?: return) {
            PracticeCatalog.Scene.PLATFORM -> Res.drawable.vb_scene_04
            PracticeCatalog.Scene.CITY -> Res.drawable.vb_scene_10
            PracticeCatalog.Scene.STATION -> Res.drawable.vb_scene_05
            PracticeCatalog.Scene.STUDY -> Res.drawable.vb_scene_07
        }, 178.dp)
        Speaker(enabled = !s.isRecording, play = play)
        if (listen && !s.isAnswered) {
            Text(stringResource(Res.string.drill_listen_prompt), color = c.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        } else BidiText(phrase, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center)
        Text(when {
            listen && s.isAnswered -> item?.persianHint.orEmpty()
            listen -> stringResource(Res.string.p40_again)
            s.showingHint -> pair?.persian.orEmpty()
            s.drillType == "shadow" -> stringResource(Res.string.p40_shadow)
            else -> stringResource(Res.string.p40_record)
        }, color = c.muted, textAlign = TextAlign.Center, fontSize = 15.sp)
    }
    if (!listen) RecordingControls(s, send, stop)
}

@Composable
private fun PronunciationComparison(s: PracticeDrillState, send: Send) {
    val c = VajehbanTheme.colors
    s.pronunciationSample?.let { sample ->
        BidiText(sample, color = c.ink, fontWeight = FontWeight.ExtraBold, fontSize = 48.sp)
        VajehbanSecondaryButton(stringResource(Res.string.drill_play),
            { send(PracticeIntent.Speak(sample)) }, Modifier.fillMaxWidth(), enabled = !s.isRecording)
        return
    }
    val entry = pronunciationWords.getOrNull(s.currentIndex) ?: return
    BidiText(entry.lemma, color = c.ink, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp)
    BidiText(stringResource(Res.string.vc_ipa, entry.ipa), color = c.muted, fontSize = 18.sp)
    if (s.showingHint) Text(entry.meaningsFa.first(), color = c.ink, fontSize = 16.sp)
    Text(stringResource(Res.string.vc_syllables), color = c.muted, fontSize = 14.sp)
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            entry.syllables.orEmpty().split('·').forEach { syllable ->
                BidiText(syllable, Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(c.lavender).padding(vertical = 14.dp), color = c.ink,
                    fontSize = 18.sp, textAlign = TextAlign.Center)
            }
        }
    }
    Text(stringResource(Res.string.vc_help), Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(18.dp))
        .padding(16.dp), color = c.ink, fontSize = 15.sp)
    VajehbanSecondaryButton(stringResource(Res.string.drill_play),
        { send(PracticeIntent.Speak(entry.lemma)) }, Modifier.fillMaxWidth(), enabled = !s.isRecording)
}

@Composable
private fun RecordingControls(s: PracticeDrillState, send: Send, stop: () -> Unit) {
    val c = VajehbanTheme.colors
    val challenge = s.drillType == "speakingChallenge"
    if (s.recorderSupported) {
        val bins = s.lastClip?.amplitudes.orEmpty()
        val travel = s.drillType == "pronun" || s.drillType == "shadow"
        val bars = if (travel) 44 else 36
        val waveHeight = if (travel) 60 else 38
        if (!challenge || bins.isNotEmpty()) Row(Modifier.fillMaxWidth().height(waveHeight.dp), horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            repeat(bars) { i ->
                val level = bins.getOrNull(i * bins.size / bars)?.coerceIn(0f, 1f)
                Box(Modifier.weight(1f).height((5 + (level ?: 0f) * (waveHeight - 5)).dp)
                    .background(if (level == null) c.rail else c.brand, CircleShape))
            }
        }
        BidiText(s.timerText(), color = if (challenge) c.brand else c.muted, fontSize = if (challenge) 32.sp else 14.sp)
        Text(stringResource(if (challenge) Res.string.z88_limit else Res.string.drill_limit), color = c.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    } else Text(stringResource(Res.string.recording_unavailable), color = c.muted)
    if (!s.isRecording) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (s.lastClip != null) VajehbanSecondaryButton(stringResource(Res.string.drill_clip),
            { stop(); send(PracticeIntent.PlayRecordedClip) }, Modifier.weight(1f))
        if (!challenge || s.lastClip != null) VajehbanSecondaryButton(
            stringResource(when {
                challenge -> Res.string.book_finish
                s.drillType != "voiceCheck" -> Res.string.drill_next
                s.currentIndex == s.pronunciationCount - 1 -> Res.string.book_finish
                else -> Res.string.vc_next
            }),
            { stop(); send(PracticeIntent.Next) }, Modifier.weight(1f))
    }
}

@Composable
private fun PairBoard(s: PracticeDrillState, send: Send) {
    val c = VajehbanTheme.colors
    val matched = stringResource(Res.string.pair_matched)
    if (s.drillType == "memory") {
        val revealed = stringResource(Res.string.memory_revealed)
        val columns = if (LocalDensity.current.fontScale >= 1.35f) 2 else 3
        s.memoryCards.chunked(columns).forEachIndexed { row, cards ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                cards.forEachIndexed { col, card ->
                    val face = card.flipped || card.matched
                    Box(Modifier.weight(1f).fillMaxHeight().heightIn(min = 108.dp).clip(RoundedCornerShape(20.dp))
                        .background(if (face) c.mint else c.lavender)
                        .then(if (card.matched) Modifier.border(2.dp, c.success, RoundedCornerShape(20.dp)) else Modifier)
                        .semantics {
                            if (face) stateDescription = if (card.matched) matched else revealed
                        }
                        .selectable(selected = face, enabled = !face && s.openMemoryIds.size < 2, role = Role.Button) {
                            send(PracticeIntent.FlipMemoryCard(card.id))
                        }.padding(8.dp), contentAlignment = Alignment.Center) {
                        if (!face) Icon(VajehbanIcons.Layers, stringResource(Res.string.p40_hidden, (row * columns + col + 1).toFa()),
                            Modifier.size(28.dp), tint = c.brand)
                        else if (card.text == card.pairKey) BidiText(card.text, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                        else Text(card.text, color = c.ink, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    } else {
        s.matchRight.zip(s.matchLeft).forEach { (fa, de) ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(fa, de).forEach { card ->
                    val german = card === de
                    val selected = (if (german) s.selectedLeftKey else s.selectedRightKey) == card.pairKey
                    val shape = RoundedCornerShape(16.dp)
                    Box(Modifier.weight(1f).fillMaxHeight().heightIn(min = 54.dp).clip(shape)
                        .background(when { card.matched -> c.mint; selected -> c.lavender; else -> c.surface })
                        .then(if (selected) Modifier.border(2.dp, c.brand, shape) else Modifier)
                        .semantics { if (card.matched) stateDescription = matched }
                        .selectable(selected = selected || card.matched, enabled = !card.matched, role = Role.Button) {
                            send(if (german) PracticeIntent.SelectMatchLeft(card.pairKey) else PracticeIntent.SelectMatchRight(card.pairKey))
                        }.padding(8.dp), contentAlignment = Alignment.Center) {
                        val ink = if (card.matched) c.success else c.ink
                        if (german) BidiText(card.text, color = ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                        else Text(card.text, color = ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
    Text(stringResource(Res.string.drill_moves, s.moves.toFa(), s.pairClock()), color = c.muted, fontSize = 15.sp)
}

@Composable
private fun SpeedQuestion(s: PracticeDrillState, send: Send, available: androidx.compose.ui.unit.Dp) {
    val c = VajehbanTheme.colors
    val item = s.mcItems.getOrNull(s.currentIndex) ?: return
    val optionsHeight = (56.dp + 14.dp) * item.options.size
    Column(Modifier.fillMaxWidth().heightIn(min = (available - optionsHeight).coerceIn(144.dp, 320.dp)).background(c.lavender, RoundedCornerShape(20.dp)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
        Icon(VajehbanIcons.Timer, null, Modifier.size(32.dp), c.brand)
        BidiText(item.prompt, color = c.ink, fontWeight = FontWeight.Bold, fontSize = 32.sp, textAlign = TextAlign.Center)
        if (s.drillType == "sprint") Text(stringResource(Res.string.dr9_meaning), color = c.muted, fontSize = 16.sp)
        else if (item.subtitle.isNotBlank()) Text(item.subtitle, color = c.muted, textAlign = TextAlign.Center)
    }
    item.options.forEachIndexed { index, text ->
        AnswerChoice(index, s.selectedOpt, item.correctIndex.takeIf { s.isAnswered },
            enabled = !s.isAnswered, onSelect = { send(PracticeIntent.SelectOption(index)) }) {
            Text(text, color = c.ink, fontSize = 17.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Dictation(s: PracticeDrillState, send: Send, available: androidx.compose.ui.unit.Dp) {
    val c = VajehbanTheme.colors
    val item = s.mcItems.getOrNull(s.currentIndex) ?: return
    Column(Modifier.fillMaxWidth().heightIn(min = (available - 150.dp).coerceIn(156.dp, 490.dp)).background(c.lavender, RoundedCornerShape(20.dp)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
        Speaker { send(PracticeIntent.Speak(item.germanKey)) }
        Text(stringResource(Res.string.p40_slow), Modifier.clickable(role = Role.Button) {
            send(PracticeIntent.Speak(item.germanKey, slow = true))
        }.padding(12.dp), color = c.brand, fontWeight = FontWeight.Bold)
        if (s.showingHint) Text(item.persianHint, color = c.muted)
    }
    if (!s.isAnswered) {
        var editor by remember(s.currentIndex, item.germanKey) {
            mutableStateOf(TextFieldValue(s.dictationInput, TextRange(s.dictationInput.length)))
        }
        val update: (TextFieldValue) -> Unit = {
            if (it.text != editor.text) send(PracticeIntent.DictationChanged(it.text))
            editor = it
        }
        VajehbanTextField(editor, update, stringResource(Res.string.drill_hint), VajehbanIcons.Pencil) {
            send(PracticeIntent.CheckDictation)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("ß", "ü", "ö", "ä").forEach { letter ->
                // Capture the range before a pointer press moves focus away from the editor.
                var pressed by remember { mutableStateOf<TextFieldValue?>(null) }
                Box(Modifier.weight(1f).heightIn(min = 54.dp).clip(RoundedCornerShape(16.dp)).background(c.surface)
                    .pointerInput(s.currentIndex) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            pressed = editor
                            if (waitForUpOrCancellation(pass = PointerEventPass.Initial) == null) pressed = null
                        }
                    }
                    .clickable(role = Role.Button) {
                        val input = pressed?.takeIf { it.text == editor.text } ?: editor
                        pressed = null
                        update(input.insertLetter(letter))
                    },
                    contentAlignment = Alignment.Center) {
                    BidiText(letter, color = c.ink, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        Column(
            Modifier.fillMaxWidth().background(if (s.isCorrect) c.mint else c.danger, RoundedCornerShape(16.dp)).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BidiText(s.dictationInput, color = if (s.isCorrect) c.success else c.error, textAlign = TextAlign.Center)
            Text(stringResource(if (s.isCorrect) Res.string.p40_yes else Res.string.p40_sub), color = c.ink)
            if (!s.isCorrect) BidiText(item.germanKey, color = c.ink, fontWeight = FontWeight.Bold)
        }
    }
}

internal fun TextFieldValue.insertLetter(letter: String): TextFieldValue {
    val start = selection.min
    return TextFieldValue(text.replaceRange(start, selection.max, letter), TextRange(start + letter.length))
}
