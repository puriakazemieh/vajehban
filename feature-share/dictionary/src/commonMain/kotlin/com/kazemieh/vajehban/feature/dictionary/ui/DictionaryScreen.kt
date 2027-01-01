package com.kazemieh.vajehban.feature.dictionary.ui

import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.EmptyStateDashed
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.linguistics.DictEntryModel
import com.kazemieh.vajehban.linguistics.verbTables
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.linguistics.GermanLinguistics
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DictionaryScreen(
    onPlayTts: (String) -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: DictionaryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DictionaryEffect.PlayTts -> onPlayTts(effect.text)
                is DictionaryEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        val resultsScroll = rememberScrollState()
        LaunchedEffect(state.query, state.historyOnly, state.resultsPage) { resultsScroll.scrollTo(0) }
        val selected = state.selectedEntry
        if (selected != null) {
            WordDetailView(
                state = state,
                entry = selected,
                panel = state.panel,
                isBookmarked = selected.id in state.bookmarkedIds,
                selectedExampleLevel = state.selectedExampleLevel,
                selectedTenseIndex = state.selectedTenseIndex,
                onIntent = viewModel::onIntent,
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(resultsScroll)
                    .padding(start = 18.dp, end = 18.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                com.kazemieh.vajehban.designsystem.components.TabHeading(
                    stringResource(if (state.historyOnly) Res.string.dict_recent else Res.string.tab_dictionary),
                    stringResource(if (state.historyOnly) Res.string.dict_back else Res.string.dict_recent),
                    if (state.historyOnly) VajehbanIcons.ChevronBack else VajehbanIcons.History,
                ) { viewModel.onIntent(DictionaryIntent.ToggleHistory) }
                if (state.historyOnly) {
                    if (state.recentEntries.isEmpty()) Text(stringResource(Res.string.dict_no_history), color = colors.muted)
                    else RecentEntries(state, viewModel::onIntent)
                    return@Column
                }
                VajehbanTextField(
                    value = state.query,
                    onValueChange = { viewModel.onIntent(DictionaryIntent.QueryChanged(it)) },
                    placeholder = stringResource(Res.string.dictionary_search),
                    inputDirection = androidx.compose.ui.text.style.TextDirection.Content,
                    search = true, clearLabel = stringResource(Res.string.dict_reset),
                )
                val expanded = state.query.isBlank() || state.mode != DictionaryMode.WORDS || state.filtersVisible
                if (expanded) {
                    // Mode Tabs (Words / Parallel Examples / Bookmarks)
                    Row(
                        modifier = Modifier.selectableGroup()
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceNeutral)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        DictionaryMode.entries.forEach { m ->
                            val active = state.mode == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) colors.textPrimary else Color.Transparent)
                                    .selectable(active, role = Role.Tab) { viewModel.onIntent(DictionaryIntent.ModeSelected(m)) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(m.labelFa, color = if (active) colors.card else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (state.query.isBlank() && state.mode == DictionaryMode.WORDS && state.recentEntries.isNotEmpty()) {
                    RecentEntries(state, viewModel::onIntent)
                }
                if (state.mode == DictionaryMode.WORDS) state.compoundResult?.let { compound ->
                    Text(stringResource(Res.string.dict_compound), color = colors.ink, fontWeight = FontWeight.Bold)
                    com.kazemieh.vajehban.designsystem.components.WordIllustration(compound.original, 158.dp)
                    VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                        BidiText(listOfNotNull(compound.inferredArticle, compound.original).joinToString(" "),
                            color = colors.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            compound.parts.asReversed().forEach { part ->
                                BidiText(part.text, Modifier.background(colors.card, RoundedCornerShape(12.dp)).padding(12.dp),
                                    color = colors.brand, fontWeight = FontWeight.Bold)
                            }
                        }
                        compound.parts.forEach { part ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(part.meaningFa, Modifier.weight(1f), color = colors.muted)
                                BidiText(part.text, Modifier.weight(1f), color = colors.brand, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (compound.inferredArticle != null) Text(stringResource(Res.string.dict_compound_rule), color = colors.muted)
                    }
                    state.compoundEntry?.let { entry ->
                        val saved = state.compoundSaved == entry.id
                        if (state.compoundFailed == entry.id) Text(stringResource(Res.string.dict_failed), color = colors.error)
                        VajehbanPrimaryButton(
                            stringResource(if (saved) Res.string.dict_bag_saved else Res.string.book_add),
                            { viewModel.onIntent(DictionaryIntent.SaveCompound) },
                            Modifier.fillMaxWidth(), enabled = !state.saving && !saved,
                        )
                    }
                }
                when (state.mode) {
                    DictionaryMode.WORDS -> {
                        if (expanded) Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf("همه", "A1", "A2", "B1", "B2").forEach { lvl ->
                                val active = state.selectedCefr == lvl
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) colors.primary else colors.card)
                                        .border(1.dp, if (active) colors.brand else colors.border, RoundedCornerShape(10.dp))
                                        .selectable(active, role = Role.Tab) { viewModel.onIntent(DictionaryIntent.CefrSelected(lvl)) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(lvl, color = if (active) colors.inverse else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.dict_result), Modifier.weight(1f), color = colors.ink,
                                fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            if (state.query.isNotBlank()) {
                                val reverse = state.query.any { it in '؀'..'ۿ' }
                                val description = if (state.selectedCefr == "همه") stringResource(Res.string.dict_filter_level)
                                    else stringResource(Res.string.dict_filter_active, state.selectedCefr)
                                androidx.compose.material3.TextButton(
                                    { viewModel.onIntent(DictionaryIntent.ToggleFilters) },
                                    Modifier.semantics { stateDescription = description },
                                    contentPadding = PaddingValues(horizontal = 2.dp),
                                ) {
                                    Text(stringResource(if (reverse) Res.string.dict_to_de else Res.string.dict_to_fa),
                                        color = colors.brand, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    if (state.selectedCefr != "همه") {
                                        BidiText(state.selectedCefr, Modifier.padding(start = 6.dp), color = colors.brand, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                        if (state.loadingDictionary && state.query.isNotBlank()) {
                            Text(stringResource(Res.string.dict_pack_loading), color = colors.muted)
                        } else if (state.dictionaryLoadFailed) {
                            androidx.compose.material3.TextButton({
                                viewModel.onIntent(DictionaryIntent.RetryDictionaryLoad)
                            }) {
                                Text(stringResource(Res.string.dict_pack_retry), color = colors.brand)
                            }
                        }
                        if (state.hits.firstOrNull()?.isSpellingSuggestion == true) {
                            Text(stringResource(Res.string.dict_spelling_suggestions), color = colors.muted)
                        }
                        val recent = remember(state.recentEntries, state.hits) {
                            state.recentEntries.filterNot { entry -> state.hits.any { it.entry.id == entry.id } }
                        }
                        val showRecent = state.query.isNotBlank() && recent.isNotEmpty()
                        val collapsible = showRecent && !expanded && state.hits.size > 4
                        val collapsed = collapsible && !state.allMatchesVisible
                        val pageSize = 60
                        val pageCount = (state.hits.size + pageSize - 1) / pageSize
                        val page = state.resultsPage.coerceAtMost((pageCount - 1).coerceAtLeast(0))
                        val start = page * pageSize
                        val visibleHits = if (collapsed) state.hits.take(4)
                            else state.hits.subList(start, minOf(start + pageSize, state.hits.size))
                        if (state.hits.isEmpty()) {
                            if (state.compoundResult == null) EmptyStateDashed(stringResource(Res.string.dict_empty, state.query))
                        } else {
                            visibleHits.forEach { hit -> EntryRow(hit.entry, hit.matchedInflectionTag, viewModel::onIntent) }
                        }
                        if (collapsible) {
                            androidx.compose.material3.TextButton(
                                { viewModel.onIntent(DictionaryIntent.ToggleMatches) }, Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(if (state.allMatchesVisible) Res.string.b36_fewer else Res.string.b36_all),
                                    color = colors.brand, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (!collapsed && pageCount > 1) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.TextButton(
                                    { viewModel.onIntent(DictionaryIntent.ResultsPage(page - 1)) },
                                    enabled = page > 0,
                                ) { Text(stringResource(Res.string.dict_previous_page)) }
                                Text(stringResource(Res.string.dict_page_count, (page + 1).toFa(), pageCount.toFa()),
                                    color = colors.muted)
                                androidx.compose.material3.TextButton(
                                    { viewModel.onIntent(DictionaryIntent.ResultsPage(page + 1)) },
                                    enabled = page + 1 < pageCount,
                                ) { Text(stringResource(Res.string.dict_next_page)) }
                            }
                        }
                        if (showRecent) RecentEntries(state, viewModel::onIntent, recent.take(2))
                    }

                    DictionaryMode.EXAMPLES -> {
                        if (state.parallelExamples.isEmpty()) {
                            EmptyStateDashed(message = "جمله‌ی موازی برای این عبارت یافت نشد")
                        } else {
                            state.parallelExamples.forEach { ex ->
                                VajehbanCard(contentPadding = PaddingValues(14.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(ex.level, color = colors.brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Icon(
                                            imageVector = VajehbanIcons.Speaker,
                                            contentDescription = "پخش جمله",
                                            tint = colors.brand,
                                            modifier = Modifier.size(18.dp).clickable { viewModel.onIntent(DictionaryIntent.Speak(ex.de)) },
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    BidiText(ex.de, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(ex.fa, color = colors.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    DictionaryMode.BOOKMARKS -> {
                        val bookmarked = state.hits.filter { it.entry.id in state.bookmarkedIds }
                        if (bookmarked.isEmpty()) {
                            EmptyStateDashed(message = stringResource(Res.string.dict_no_bookmark))
                        } else {
                            bookmarked.forEach { hit ->
                                VajehbanCard(
                                    contentPadding = PaddingValues(14.dp),
                                    onClick = { viewModel.onIntent(DictionaryIntent.OpenEntry(hit.entry)) },
                                ) {
                                    BidiText(hit.entry.lemma, color = colors.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    Text(hit.entry.meaningsFa.joinToString("، "), color = colors.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RecentEntries(
    state: DictionaryState,
    send: (DictionaryIntent) -> Unit,
    entries: List<DictEntryModel> = state.recentEntries,
) {
    val c = VajehbanTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (!state.historyOnly) Text(stringResource(Res.string.dict_recent), Modifier.weight(1f),
            color = c.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        androidx.compose.material3.TextButton({ send(DictionaryIntent.ClearHistory) }) {
            Text(stringResource(Res.string.dict_clear), color = c.brand, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    entries.forEach { EntryRow(it, null, send) }
}

@Composable
private fun EntryRow(entry: DictEntryModel, inflection: String?, onIntent: (DictionaryIntent) -> Unit) {
    val c = VajehbanTheme.colors
    VajehbanCard(
        Modifier.fillMaxWidth(), radius = 16.dp, contentPadding = PaddingValues(start = 16.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
        borderColor = c.surface, onClick = { onIntent(DictionaryIntent.OpenEntry(entry)) },
    ) {
        val spoken = listOfNotNull(entry.article, entry.lemma).joinToString(" ")
        val meaning = entry.meaningsFa.firstOrNull().orEmpty()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.25f ||
                spoken.length > 18 || meaning.length > 22) {
                Column(Modifier.weight(1f).padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BidiText(spoken, Modifier.fillMaxWidth(), color = c.ink, fontSize = 17.sp, fontWeight = FontWeight(650))
                    Text(meaning, Modifier.fillMaxWidth(), color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            } else {
                Text(meaning, Modifier.weight(1f), color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                BidiText(spoken, Modifier.weight(1.2f), color = c.ink, fontSize = 17.sp, fontWeight = FontWeight(650),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Left)
            }
            androidx.compose.material3.IconButton({ onIntent(DictionaryIntent.Speak(spoken)) }) {
                Icon(VajehbanIcons.Speaker, stringResource(Res.string.dict_voice_entry, spoken), Modifier.size(20.dp), tint = c.brand)
            }
        }
        inflection?.let { Text(stringResource(Res.string.dict_inflected, it), color = c.brand, fontSize = 12.sp) }
    }
}

@Composable
private fun WordDetailView(
    state: DictionaryState,
    entry: DictEntryModel,
    panel: EntryPanel,
    isBookmarked: Boolean,
    selectedExampleLevel: String?,
    selectedTenseIndex: Int,
    onIntent: (DictionaryIntent) -> Unit,
) {
    val colors = VajehbanTheme.colors
    val context = state.context
    val shown = if (panel == EntryPanel.Context) entry.examples.filter {
        (selectedExampleLevel == null || it.level == selectedExampleLevel) &&
            (context.matches(it.de) || context.matches(it.fa))
    } else emptyList()
    val current = context.selected?.takeIf { it in shown } ?: shown.firstOrNull()
    Column(modifier = Modifier.fillMaxSize()) {
        var menuOpen by remember(entry.id, panel) { mutableStateOf(false) }
        Box(Modifier.fillMaxWidth()) {
            com.kazemieh.vajehban.designsystem.components.DetailHeading(
                title = stringResource(when (panel) {
                    EntryPanel.Meaning -> Res.string.dict_details
                    EntryPanel.Conjugation -> if (state.verbPractice == null) Res.string.dict_conjugate else Res.string.drill_presentverb_tip
                    EntryPanel.Context -> Res.string.dict_examples
                }),
                onBack = { onIntent(DictionaryIntent.CloseDetail) },
                action = stringResource(Res.string.dict_actions),
                onAction = { menuOpen = true },
            )
            Box(Modifier.align(Alignment.BottomEnd)) {
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    @Composable
                    fun action(label: String, intent: DictionaryIntent, enabled: Boolean = true) {
                        DropdownMenuItem(
                            text = { Text(label) },
                            enabled = enabled,
                            onClick = {
                                menuOpen = false
                                onIntent(intent)
                            },
                        )
                    }
                    action(stringResource(if (isBookmarked) Res.string.dict_unmark else Res.string.dict_bookmark),
                        DictionaryIntent.ToggleBookmark(entry.id))
                    action(stringResource(if (state.savedToBag) Res.string.dict_bag_saved else Res.string.home_wordbag_title),
                        DictionaryIntent.AddToBag(entry), !state.saving && !state.savedToBag)
                    if (panel == EntryPanel.Meaning) {
                        if (entry.conjugation != null) action(stringResource(Res.string.dict_conjugate),
                            DictionaryIntent.Panel(EntryPanel.Conjugation))
                        if (entry.examples.isNotEmpty()) action(stringResource(Res.string.dict_examples),
                            DictionaryIntent.Panel(EntryPanel.Context))
                        action(stringResource(if (state.expandedDetails) Res.string.dict_less else Res.string.dict_more),
                            DictionaryIntent.ToggleDetails)
                    }
                }
            }
        }
        androidx.compose.runtime.key(entry.id, panel, state.verbPractice?.index) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (panel != EntryPanel.Meaning) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BidiText(entry.lemma, Modifier.weight(1f), color = colors.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    androidx.compose.material3.IconButton({ onIntent(DictionaryIntent.Speak(entry.lemma)) }) {
                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.dict_speech), tint = colors.brand)
                    }
                }
                Text(entry.meaningsFa.joinToString("، "), color = colors.muted)
            }
            if (panel == EntryPanel.Meaning) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BidiText(listOfNotNull(entry.article, entry.lemma).joinToString(" "), Modifier.weight(1f),
                        color = colors.ink, fontSize = 30.sp, fontWeight = FontWeight.Medium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Left)
                    androidx.compose.material3.IconButton({ onIntent(DictionaryIntent.Speak(entry.lemma)) }) {
                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.dict_speech), Modifier.size(30.dp), colors.brand)
                    }
                }
                val plural = entry.plural
                val metadata = listOfNotNull(
                    entry.pos.takeIf { it.isNotBlank() },
                    if (entry.cefrLevel.isNotBlank()) stringResource(Res.string.dict_level, entry.cefrLevel) else null,
                    if (plural != null) stringResource(Res.string.dict_plural, plural) else null,
                )
                if (metadata.isNotEmpty()) {
                    Text(metadata.joinToString("   •   "), color = colors.muted,
                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                if (entry.isImported) DictionaryAttribution()
                com.kazemieh.vajehban.designsystem.components.WordIllustration(entry.lemma, 174.dp)
                Text(entry.meaningsFa.joinToString("، "), color = colors.ink,
                    fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 32.sp)
                EntryExample(entry, onIntent)
                if (state.related.isNotEmpty()) {
                    Text(stringResource(Res.string.dict_related), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    state.related.forEach { EntryRow(it, null, onIntent) }
                }
                if (state.expandedDetails) {
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        entry.article?.let { GenderBadge(it) }
                        if (entry.ipa.isNotBlank()) {
                            BidiText("/${entry.ipa}/", color = colors.ink, fontSize = 16.sp)
                        }
                        entry.syllables?.let { BidiText(it, color = colors.muted, fontSize = 14.sp) }
                        entry.freqRank?.let { Text(stringResource(Res.string.dict_rank, it.toFa()), color = colors.muted) }
                    }
                    // Meanings
                    VajehbanCard(Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.dict_meaning), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(8.dp))
                        entry.meaningsFa.forEachIndexed { idx, m ->
                            Text("${(idx + 1).toFa()}. $m", color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp))
                        }
                        GermanLinguistics.inferGenderRule(entry.lemma)?.let { rule ->
                            Spacer(Modifier.height(8.dp))
                            Text("💡 ${rule.explanationFa}", color = colors.brand, fontSize = 12.sp)
                        }
                    }

                    // Etymology
                    entry.etymologyFa?.let { ety ->
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            Text(stringResource(Res.string.dict_etymology), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(4.dp))
                            Text(ety, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                        }
                    }

                    // Synonyms & Antonyms (Phase 13)
                    if (entry.synonyms.isNotEmpty() || entry.antonyms.isNotEmpty()) {
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            if (entry.synonyms.isNotEmpty()) {
                                Text(stringResource(Res.string.dict_synonyms), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    entry.synonyms.forEach { syn ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.brandTint)
                                                .clickable { onIntent(DictionaryIntent.OpenByLemma(syn)) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            BidiText(syn, color = colors.brand, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                            if (entry.antonyms.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Text(stringResource(Res.string.dict_antonyms), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    entry.antonyms.forEach { ant ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.errorTint)
                                                .clickable { onIntent(DictionaryIntent.OpenByLemma(ant)) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            BidiText(ant, color = colors.error, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Collocations (Phase 13)
                    if (entry.collocations.isNotEmpty()) {
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            Text(stringResource(Res.string.dict_collocations), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(6.dp))
                            entry.collocations.forEach { (de, fa) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    BidiText(de, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(fa, color = colors.textSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Noun 4-Case Declension Table (Phase 13)
                    entry.declension?.let { decl ->
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            Text(stringResource(Res.string.dict_cases), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            listOf(
                                "Nominativ" to decl.nominativ,
                                "Akkusativ" to decl.akkusativ,
                                "Dativ" to decl.dativ,
                                "Genitiv" to decl.genitiv,
                            ).forEachIndexed { idx, (caseName, pair) ->
                                if (idx > 0) HorizontalDivider(color = colors.divider)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    BidiText(caseName, color = colors.brand, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    BidiText(pair.first, color = colors.textPrimary, fontSize = 13.sp)
                                    BidiText(pair.second, color = colors.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    // Leveled Example Sentences (Phase 12)
                    }
            }
            if (panel == EntryPanel.Conjugation && state.verbPractice != null) {
                val round = state.verbPractice
                val question = round.current
                BidiText(entry.verbTables()[selectedTenseIndex].first, color = colors.brand)
                if (question == null) {
                    Text(stringResource(Res.string.book_summary, round.score.toFa(), round.questions.size.toFa()),
                        color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                } else {
                    Text(stringResource(Res.string.review_queue_position, (round.index + 1).toFa(), round.questions.size.toFa()),
                        color = colors.brand)
                    ExamProgressBar((round.index + 1f) / round.questions.size)
                    VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                        BidiText(question.pronoun, color = colors.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEach { form ->
                            val selected = round.picked == form
                            val fill = when {
                                round.picked != null && question.answer == form -> colors.mint
                                selected -> colors.danger
                                else -> colors.surface
                            }
                            BidiText(form, Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(fill)
                                .selectable(selected, enabled = round.picked == null, role = Role.RadioButton) {
                                    onIntent(DictionaryIntent.ChooseForm(form))
                                }.padding(16.dp), color = colors.ink, fontSize = 18.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                    if (round.picked != null) {
                        Text(stringResource(Res.string.ex37_right, question.answer), color = colors.successText)
                    }
                }
            } else if (panel == EntryPanel.Conjugation) {
                val tenses = entry.verbTables()
                val activeRows = tenses.getOrElse(selectedTenseIndex) { tenses.first() }.second
                VajehbanCard(Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tenses.forEachIndexed { idx, (label, _) ->
                            val active = idx == selectedTenseIndex
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) colors.primary else colors.surfaceNeutral)
                                    .selectable(active, role = Role.Tab) { onIntent(DictionaryIntent.TenseSelected(idx)) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                BidiText(label, color = if (active) colors.card else colors.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    activeRows.forEachIndexed { idx, (pron, form) ->
                        if (idx > 0) HorizontalDivider(color = colors.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            BidiText(form, Modifier.weight(1.4f), textAlign = androidx.compose.ui.text.style.TextAlign.Right, color = colors.brand, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            BidiText(pron, Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
                EntryExample(entry, onIntent)
            }
            if (panel == EntryPanel.Context) {
                VajehbanTextField(context.query, { onIntent(DictionaryIntent.ContextSearch(it)) },
                    stringResource(Res.string.context_search), search = true, clearLabel = stringResource(Res.string.dict_clear))
                Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ContextSection.entries.forEach { section ->
                        val active = section == context.section
                        val label = when (section) {
                            ContextSection.Examples -> Res.string.context_tab
                            ContextSection.Synonyms -> Res.string.dict_synonyms
                            ContextSection.Antonyms -> Res.string.dict_antonyms
                        }
                        Text(stringResource(label), Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                            .background(if (active) colors.primary else colors.secondary)
                            .selectable(active, role = Role.Tab) { onIntent(DictionaryIntent.ContextTab(section)) }
                            .padding(vertical = 13.dp), color = if (active) colors.inverse else colors.ink,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                if (context.section == ContextSection.Examples) {
                    val levels = entry.examples.map { it.level }.distinct().sorted()
                    if (levels.size > 1 || selectedExampleLevel != null) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            (listOf(null) + levels).forEach { level ->
                                val active = selectedExampleLevel == level
                                Text(level ?: stringResource(Res.string.drill_filter_all),
                                    Modifier.clip(RoundedCornerShape(13.dp)).background(if (active) colors.primary else colors.secondary)
                                        .selectable(active, role = Role.Tab) { onIntent(DictionaryIntent.ExampleLevelSelected(level)) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    color = if (active) colors.inverse else colors.ink, fontSize = 13.sp)
                            }
                        }
                    }
                    if (shown.isEmpty()) Text(stringResource(Res.string.dict_missing_example), color = colors.muted)
                    shown.forEach { ex ->
                        val active = ex == current
                        val tint = if (active) colors.lavender else colors.surface
                        VajehbanCard(Modifier.fillMaxWidth().selectable(active, role = Role.RadioButton) {
                            onIntent(DictionaryIntent.SelectExample(ex))
                        }, radius = 20.dp, backgroundColor = tint, borderColor = tint) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BidiText(ex.de, Modifier.weight(1f), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                androidx.compose.material3.IconButton({ onIntent(DictionaryIntent.Speak(ex.de)) }) {
                                    Icon(VajehbanIcons.Speaker, stringResource(Res.string.dict_speech), Modifier.size(20.dp), colors.brand)
                                }
                            }
                            Text(ex.fa, color = colors.muted, fontSize = 15.sp)
                            if (active) androidx.compose.material3.TextButton(
                                onClick = { onIntent(DictionaryIntent.AddToBag(entry.copy(examples = listOf(ex)))) },
                                enabled = !state.saving && !state.savedToBag,
                            ) { Text(stringResource(if (state.savedToBag) Res.string.dict_bag_saved else Res.string.z91_example), color = colors.brand) }
                        }
                    }
                } else {
                    val words = if (context.section == ContextSection.Synonyms) entry.synonyms else entry.antonyms
                    val filtered = words.filter(context::matches)
                    if (filtered.isEmpty()) Text(stringResource(Res.string.context_none), color = colors.muted)
                    filtered.forEach { term ->
                        VajehbanCard(Modifier.fillMaxWidth(), onClick = { onIntent(DictionaryIntent.OpenByLemma(term)) }) {
                            BidiText(term, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 18.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        }
        if (panel == EntryPanel.Context && context.section == ContextSection.Examples && current != null) {
            VajehbanPrimaryButton(
                stringResource(when (current.de) {
                    in state.savedExamples -> Res.string.context_done
                    state.failedExample -> Res.string.context_retry
                    else -> Res.string.context_card
                }),
                { onIntent(DictionaryIntent.SaveExample(current)) },
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                enabled = !state.saving && current.de !in state.savedExamples,
            )
        }
        if (panel == EntryPanel.Conjugation) {
            val round = state.verbPractice
            val next = round?.current != null
            VajehbanPrimaryButton(
                stringResource(when {
                    round == null -> Res.string.l42_practice
                    next -> Res.string.next
                    else -> Res.string.drill_retry
                }),
                { onIntent(if (next) DictionaryIntent.NextForm else DictionaryIntent.StartVerbPractice) },
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                enabled = !next || round.picked != null,
            )
        }
        if (state.failedSave?.entry?.id == entry.id) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.dict_failed),
                    Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, color = colors.error)
                androidx.compose.material3.TextButton(
                    onClick = { onIntent(DictionaryIntent.RetrySave) }, enabled = !state.saving,
                ) { Text(stringResource(Res.string.drill_retry), color = colors.brand) }
            }
        }
        if (panel == EntryPanel.Meaning) {
            VajehbanPrimaryButton(
                stringResource(if (state.savedToLeitner) Res.string.dict_added else Res.string.dict_add),
                { onIntent(DictionaryIntent.AddToLeitner(entry)) },
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                enabled = !state.saving && !state.savedToLeitner,
            )
        }
    }
}

@Composable
private fun TagChip(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}


@Composable
private fun EntryExample(entry: DictEntryModel, onIntent: (DictionaryIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    entry.examples.firstOrNull()?.let { example ->
        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender, borderColor = colors.lavender,
            onClick = { onIntent(DictionaryIntent.Speak(example.de)) }) {
            BidiText(example.de, Modifier.fillMaxWidth(), color = colors.ink, fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Left)
            Spacer(Modifier.height(10.dp))
            Text(example.fa, color = colors.muted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun DictionaryAttribution() {
    val uriHandler = LocalUriHandler.current
    androidx.compose.material3.TextButton(
        onClick = { uriHandler.openUri("https://github.com/freedict/fd-dictionaries/pull/80") },
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(stringResource(Res.string.dict_imported_source), color = VajehbanTheme.colors.brand,
            fontSize = 12.sp)
    }
}
