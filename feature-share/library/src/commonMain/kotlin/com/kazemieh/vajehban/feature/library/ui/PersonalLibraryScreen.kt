package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PersonalLibraryScreen(state: LibraryState, send: (LibraryIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    val listState = rememberLazyListState()
    val levels = remember(state.personal) {
        (personalLevels.take(3) + state.personal.mapNotNull { it.level.takeIf(String::isNotBlank) }).distinct().sorted()
    }
    val query = state.listQuery.trim()
    val stories = remember(state.personal, state.level, query) {
        state.personal.filter { it.matches(state.level, query) }
    }
    val toggleImport = { send(LibraryIntent.ToggleImportBox) }

    LaunchedEffect(state.showImportBox) {
        if (state.showImportBox) listState.scrollToItem(0)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(
                stringResource(Res.string.reader_saved),
                { send(LibraryIntent.BackToGrid) },
                stringResource(Res.string.reader_other),
                { send(LibraryIntent.TogglePersonal) },
            )
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    VajehbanTextField(
                        state.listQuery, { send(LibraryIntent.ListQueryChanged(it)) },
                        stringResource(Res.string.r45_search), search = true,
                        clearLabel = stringResource(Res.string.dict_clear),
                    )
                }
                item { LevelChooser(levels, state.level, send) }
                if (state.showImportBox) item { ReaderImportForm(state, send) }
                item { SceneImage(Res.drawable.vb_scene_06, 150.dp) }
                if (stories.isEmpty()) {
                    item {
                        Text(
                            stringResource(if (state.personal.isEmpty()) Res.string.reader_empty else Res.string.l42_empty),
                            color = colors.muted,
                        )
                    }
                }
                itemsIndexed(stories, key = { _, story -> story.id }) { index, story ->
                    val sections = remember(story) { story.sections().size }
                    val level = story.level.ifBlank { stringResource(Res.string.reader_unspecified) }
                    val subtitle = listOf(
                        level,
                        stringResource(Res.string.r45_size, sections.toFa()),
                        stringResource(Res.string.reader_count, (state.linkedCounts[story.id] ?: 0).toFa()),
                    ).joinToString(" · ")
                    StudyListRow(index, VajehbanIcons.FileText, story.titleDe, subtitle) {
                        send(LibraryIntent.OpenStory(story))
                    }
                }
            }
            VajehbanPrimaryButton(
                stringResource(if (state.showImportBox) Res.string.reader_close else Res.string.reader_add),
                toggleImport, Modifier.fillMaxWidth().padding(18.dp),
            )
        }
    }
}

@Composable
internal fun ReaderImportForm(state: LibraryState, send: (LibraryIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    VajehbanCard {
        VajehbanTextField(
            state.importTitle, { send(LibraryIntent.ImportTitleChanged(it)) },
            stringResource(Res.string.reader_name),
        )
        Spacer(Modifier.height(8.dp))
        VajehbanTextField(
            state.importBodyDe, { send(LibraryIntent.ImportBodyChanged(it)) },
            stringResource(Res.string.reader_body), modifier = Modifier.heightIn(min = 120.dp, max = 260.dp),
            singleLine = false, inputDirection = TextDirection.Ltr,
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(Res.string.reader_level), color = colors.ink)
        LevelChooser(personalLevels, state.importLevel, send, importing = true)
        Text(stringResource(Res.string.reader_hint), color = colors.muted, fontSize = 12.sp)
        if (state.importFailed) Text(stringResource(Res.string.reader_failed), color = colors.error)
        VajehbanPrimaryButton(
            stringResource(Res.string.reader_save), { send(LibraryIntent.SavePersonalStory) },
            Modifier.fillMaxWidth(), enabled = !state.importing && state.importBodyDe.isNotBlank(),
        )
        if (!state.importing) {
            VajehbanSecondaryButton(
                stringResource(Res.string.reader_open), { send(LibraryIntent.SaveImportedStory) },
                Modifier.fillMaxWidth(),
            )
        }
    }
}
