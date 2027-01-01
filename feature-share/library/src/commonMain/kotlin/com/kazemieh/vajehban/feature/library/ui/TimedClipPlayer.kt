package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.TimeSource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TimedClipPlayer(
    video: VideoLessonUi,
    clip: TimedClip,
    playback: ClipPlayback,
    translation: Boolean,
    send: (LibraryIntent) -> Unit,
    speak: (String, Float) -> Unit,
    stop: () -> Unit,
) {
    val cue = clip.cueAt(playback.positionMs)
    val (german, persian) = video.subtitles[cue]
    val colors = VajehbanTheme.colors
    var narrate by remember(video.id) { mutableStateOf(true) }

    val latestSend by rememberUpdatedState(send)
    DisposableEffect(video.id) {
        onDispose { latestSend(LibraryIntent.PauseClip(video.id)) }
    }

    LaunchedEffect(video.id, playback.playing, playback.generation) {
        if (!playback.playing) return@LaunchedEffect
        val start = TimeSource.Monotonic.markNow()
        val offset = playback.positionMs
        while (true) {
            delay(50)
            val position = (offset + start.elapsedNow().inWholeMilliseconds).coerceAtMost(clip.durationMs)
            send(LibraryIntent.AdvanceClip(video.id, playback.generation, position))
            if (position == clip.durationMs) break
        }
    }

    LaunchedEffect(video.id, cue, playback.playing, narrate) {
        if (playback.playing && narrate) speak(german, 1f) else stop()
    }

    val art = when (clip.scene) {
        ClipScene.CAFE -> Res.drawable.vb_scene_03
        ClipScene.CITY -> Res.drawable.vb_scene_10
        ClipScene.HOME -> Res.drawable.vb_scene_06
        ClipScene.SHOP -> Res.drawable.vb_scene_05
        ClipScene.STUDY -> Res.drawable.vb_scene_11
        ClipScene.TRANSIT -> Res.drawable.vb_scene_04
        ClipScene.WORK -> Res.drawable.vb_scene_02
    }
    val progress = ((playback.positionMs - clip.startOf(cue)).toFloat() / clip.cueDurationsMs[cue])
        .coerceIn(0f, 1f)
    val speaker = cue % 2 + 1
    val seekLabel = stringResource(Res.string.clip_position)

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.surface).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(Res.string.clip_original), color = colors.muted, fontSize = 13.sp)
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))) {
            SceneImage(art, 148.dp, Modifier.graphicsLayer {
                scaleX = 1.04f + 0.06f * progress
                scaleY = scaleX
                translationX = (if (speaker == 1) 1f else -1f) * size.width * 0.018f * progress
            })
            Text(
                stringResource(Res.string.clip_speaker, speaker.toFa()),
                Modifier.align(if (speaker == 1) Alignment.BottomStart else Alignment.BottomEnd)
                    .padding(10.dp).background(colors.surface, RoundedCornerShape(9.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                color = colors.brand, fontWeight = FontWeight.Bold,
            )
        }
        Column(Modifier.fillMaxWidth().testTag("clip-caption"), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            BidiText(german, Modifier.fillMaxWidth(), color = colors.ink, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Left, fontSize = 16.sp)
            if (translation) Text(persian, color = colors.muted, lineHeight = 23.sp)
        }
        Slider(
            value = playback.positionMs.toFloat(),
            onValueChange = { send(LibraryIntent.SeekClip(it.toLong())) },
            valueRange = 0f..clip.durationMs.toFloat(),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = seekLabel },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BidiText(clipTimeText(playback.positionMs), color = colors.brand)
            BidiText(clipTimeText(clip.durationMs), color = colors.muted)
        }
        VajehbanPrimaryButton(stringResource(if (playback.playing) Res.string.clip_pause else Res.string.clip_play),
            { send(LibraryIntent.ToggleClipPlayback) }, Modifier.fillMaxWidth())
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            VajehbanSecondaryButton(stringResource(Res.string.v44_previous),
                { send(LibraryIntent.SeekClip(clip.startOf(cue - 1))) }, enabled = cue > 0)
            VajehbanSecondaryButton(stringResource(Res.string.v44_next),
                { send(LibraryIntent.SeekClip(clip.startOf(cue + 1))) }, enabled = cue < video.subtitles.lastIndex)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val voiceLabel = stringResource(Res.string.clip_voice)
            Text(voiceLabel, Modifier.weight(1f), color = colors.muted)
            Switch(narrate, { narrate = it }, Modifier.semantics { contentDescription = voiceLabel })
        }
    }
}
