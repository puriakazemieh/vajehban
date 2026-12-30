package com.kazemieh.vajehban.feature.addword.ui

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
fun QuickWordScreen(
    text: String,
    onBack: () -> Unit,
    toast: (String) -> Unit,
    onSpeak: (String) -> Unit,
    vm: AddWordViewModel = koinViewModel(key = "quick"),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = VajehbanTheme.colors
    LaunchedEffect(text) { vm.onIntent(AddWordIntent.Quick(text)) }
    LaunchedEffect(vm) {
        vm.effect.collect {
            when (it) {
                AddWordEffect.NavigateBack -> onBack()
                is AddWordEffect.Pronounce -> onSpeak(it.text)
                is AddWordEffect.ShowToast -> toast(it.message)
            }
        }
    }
    Box(Modifier.fillMaxSize().background(c.background)) {
        Column(Modifier.fillMaxSize().imePadding()) {
            OverlayTopBar(stringResource(Res.string.wid_quick), onBack, closeIcon = "›")
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (text.isNotBlank()) {
                    Text(stringResource(Res.string.wid_text), color = c.muted)
                    val expanded = remember(text) { mutableStateOf(false) }
                    val overflow = remember(text) { mutableStateOf(false) }
                    VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = c.lavender) {
                        BidiText(text, Modifier.fillMaxWidth(), color = c.ink, fontWeight = FontWeight.Bold,
                            maxLines = if (expanded.value) Int.MAX_VALUE else 4,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            onTextLayout = { if (!expanded.value) overflow.value = it.hasVisualOverflow },
                        )
                        if (overflow.value || expanded.value) androidx.compose.material3.TextButton(onClick = { expanded.value = !expanded.value }) {
                            Text(stringResource(if (expanded.value) Res.string.b36_fewer else Res.string.quick_show_full))
                        }
                    }
                    val tokens = remember(text) { quickWords(text) }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tokens.forEach { token ->
                            FilterChip(token == state.german, { vm.onIntent(AddWordIntent.Suggest(token)) }, label = { BidiText(token) })
                        }
                    }
                }
                VajehbanTextField(state.german, { vm.onIntent(AddWordIntent.GermanChanged(it)) },
                    stringResource(Res.string.wid_term), Modifier.fillMaxWidth(),
                    inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                    trailingAction = { DraftPronunciation(state.german, vm::onIntent) })
                if (state.persian.isBlank() && state.german.isNotBlank()) {
                    VajehbanSecondaryButton(stringResource(Res.string.z129_lookup),
                        { vm.onIntent(AddWordIntent.Suggest(state.german.trim())) }, Modifier.fillMaxWidth())
                    if (state.missingTerm) Text(stringResource(Res.string.dict_empty, state.german), color = c.muted)
                }
                VajehbanTextField(state.persian, { vm.onIntent(AddWordIntent.PersianChanged(it)) },
                    stringResource(Res.string.wid_fa), Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WordDestination.entries.forEach { dest ->
                        FilterChip(state.destination == dest, { vm.onIntent(AddWordIntent.SetDestination(dest)) },
                            modifier = Modifier.weight(1f), label = {
                                Text(stringResource(if (dest == WordDestination.BAG) Res.string.wid_dest_bag else Res.string.wid_dest_box))
                            })
                    }
                }
                if (text.isNotBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.wid_example), Modifier.weight(1f), color = c.ink)
                    Switch(state.exampleDe.isNotBlank(), { vm.onIntent(AddWordIntent.ExampleChanged(if (it) text else "")) })
                }
                if (state.saveFailed) Text(stringResource(Res.string.wid_failed), color = c.error)
            }
            VajehbanPrimaryButton(stringResource(Res.string.wid_add),
                    { vm.onIntent(AddWordIntent.SaveManual) }, Modifier.fillMaxWidth().padding(18.dp), enabled = state.canSaveManual && !state.isSaving)
        }
    }
}
