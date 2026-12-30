package com.kazemieh.vajehban.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WidgetOptionsScreen(
    onPin: ((String, Boolean) -> Unit)?,
    onBack: () -> Unit,
    vm: WidgetOptionsViewModel = koinViewModel(),
) {
    val c = VajehbanTheme.colors
    val state by vm.state.collectAsStateWithLifecycle()
    val kind = state.kind
    val showMeaning = state.showMeaning
    LaunchedEffect(vm) {
        vm.onIntent(WidgetIntent.Load)
        vm.effect.collect {
            when (it) {
                WidgetEffect.Back -> onBack()
                is WidgetEffect.Request -> onPin?.invoke(it.kind, it.meaning)
            }
        }
    }
    val choices = mapOf("daily" to Res.string.daily_word_title, "review" to Res.string.wid_review, "add" to Res.string.wid_quick)
    Box(Modifier.fillMaxSize().background(c.background)) {
        Column {
            OverlayTopBar(stringResource(Res.string.wid_home), { vm.onIntent(WidgetIntent.Back) }, closeIcon = "›")
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    choices.forEach { (key, label) ->
                        FilterChip(kind == key, { vm.onIntent(WidgetIntent.Select(key)) }, label = { Text(stringResource(label)) })
                    }
                }
                VajehbanCard(Modifier.align(Alignment.CenterHorizontally)
                    .fillMaxWidth(listOf(.62f, .84f, 1f)[state.previewSize]), backgroundColor = c.lavender) {
                    SceneImage(Res.drawable.vb_scene_05, listOf(88.dp, 124.dp, 164.dp)[state.previewSize])
                    Spacer(Modifier.height(12.dp))
                    if (kind == "daily") {
                        val item = state.word
                        if (state.isLoading) androidx.compose.material3.CircularProgressIndicator()
                        else if (item == null) Text(stringResource(Res.string.wid_no_word), color = c.muted)
                        else {
                            BidiText(listOfNotNull(item.article, item.de).joinToString(" "), color = c.ink, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                            if (showMeaning) Text(item.fa, color = c.muted)
                        }
                    } else Text(stringResource(choices.getValue(kind)), color = c.ink, fontSize = 18.sp)
                }
                Text(stringResource(Res.string.z129_size), color = c.ink, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Res.string.z129_small, Res.string.z129_medium, Res.string.z129_large).forEachIndexed { index, label ->
                        FilterChip(state.previewSize == index, { vm.onIntent(WidgetIntent.Preview(index)) },
                            modifier = Modifier.weight(1f), label = { Text(stringResource(label)) })
                    }
                }
                if (kind == "daily") Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.wid_show), Modifier.weight(1f), color = c.ink)
                    Switch(showMeaning, { vm.onIntent(WidgetIntent.Meaning(it)) })
                }
                Text(stringResource(if (onPin == null) Res.string.wid_unsupported else Res.string.wid_help), color = c.muted)
            }
            VajehbanPrimaryButton(stringResource(Res.string.wid_pin), { vm.onIntent(WidgetIntent.Pin) },
                    Modifier.fillMaxWidth().padding(18.dp), enabled = onPin != null)
        }
    }
}
