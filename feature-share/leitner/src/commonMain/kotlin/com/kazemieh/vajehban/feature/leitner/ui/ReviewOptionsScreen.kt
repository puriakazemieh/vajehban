package com.kazemieh.vajehban.feature.leitner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.model.WordWithCard
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import com.kazemieh.vajehban.preferences.ManagedCardSelection
import com.kazemieh.vajehban.preferences.ReviewBehavior

enum class CardFilter { All, Due, Difficult, New }

data class ReviewOptionsState(
    val cards: List<WordWithCard> = emptyList(),
    val selected: Set<Long> = emptySet(),
    val filter: CardFilter = CardFilter.All,
    val boxes: Set<Int> = emptySet(),
    val query: String = "",
    val smart: Boolean = false,
    val speak: Boolean = false,
    val reverse: Boolean = false,
    val dimNight: Boolean = true,
    val untimedNight: Boolean = true,
    val isLoading: Boolean = true,
)

sealed interface OptionsIntent {
    data class Open(val kind: String) : OptionsIntent
    data class Find(val text: String) : OptionsIntent
    data class ToggleBox(val box: Int) : OptionsIntent
    data class Filter(val filter: CardFilter) : OptionsIntent
    data class Select(val id: Long) : OptionsIntent
    data class Algorithm(val smart: Boolean) : OptionsIntent
    data object Speak : OptionsIntent
    data object Reverse : OptionsIntent
    data object DimNight : OptionsIntent
    data object UntimedNight : OptionsIntent
    data class Start(val kind: String) : OptionsIntent
}

sealed interface OptionsEffect {
    data class Start(val kind: String, val state: ReviewOptionsState) : OptionsEffect
}

class ReviewOptionsViewModel(
    repository: LeitnerRepository,
    private val preferences: VajehbanPreferences,
) : ViewModel() {
    private val _state = MutableStateFlow(ReviewOptionsState(
        smart = preferences.snapshot.value.srsAlgorithm == SrsAlgorithm.FSRS_V5))
    val state = _state.asStateFlow()
    private val _effect = Channel<OptionsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.observeAllCards().collect { rows ->
                val valid = rows.mapTo(mutableSetOf()) { it.word.id }
                val previous = _state.value
                val current = previous.copy(cards = rows.sortedBy { row -> row.card.box },
                    selected = previous.selected.intersect(valid), isLoading = false)
                _state.value = current
                if (previous.selected != current.selected) saveSelection(current)
            }
        }
    }

    fun onIntent(intent: OptionsIntent) {
        when (intent) {
            is OptionsIntent.Open -> {
                val behavior = preferences.reviewBehavior(intent.kind)
                val saved = preferences.managedCardSelection()
                _state.update {
                    val available = it.cards.mapTo(mutableSetOf()) { card -> card.word.id }
                    it.copy(query = saved.query, filter = CardFilter.entries.find { filter -> filter.name == saved.filter } ?: CardFilter.All,
                        boxes = saved.boxes, selected = if (it.isLoading) saved.wordIds else saved.wordIds.intersect(available),
                        smart = preferences.snapshot.value.srsAlgorithm == SrsAlgorithm.FSRS_V5,
                        speak = behavior.speak, reverse = behavior.reverse, dimNight = behavior.dimNight, untimedNight = behavior.untimedNight)
                }
            }
            is OptionsIntent.Find -> updateSelection { it.copy(query = intent.text) }
            is OptionsIntent.ToggleBox -> updateSelection {
                it.copy(boxes = if (intent.box in it.boxes) it.boxes - intent.box else it.boxes + intent.box)
            }
            is OptionsIntent.Filter -> updateSelection { it.copy(filter = intent.filter) }
            is OptionsIntent.Select -> updateSelection {
                it.copy(selected = if (intent.id in it.selected) it.selected - intent.id else it.selected + intent.id)
            }
            is OptionsIntent.Algorithm -> _state.update { it.copy(smart = intent.smart) }
            OptionsIntent.Speak -> _state.update { it.copy(speak = !it.speak) }
            OptionsIntent.DimNight -> _state.update { it.copy(dimNight = !it.dimNight) }
            OptionsIntent.UntimedNight -> _state.update { it.copy(untimedNight = !it.untimedNight) }
            OptionsIntent.Reverse -> _state.update { it.copy(reverse = !it.reverse) }
            is OptionsIntent.Start -> {
                val current = state.value
                if (intent.kind == "manage" && current.selected.isEmpty()) return
                if (intent.kind == "smart") preferences.update {
                    it.copy(srsAlgorithm = if (current.smart) SrsAlgorithm.FSRS_V5 else SrsAlgorithm.LEITNER_5_BOX)
                }
                if (intent.kind != "manage") preferences.saveReviewBehavior(intent.kind,
                    ReviewBehavior(current.speak, current.reverse, current.dimNight, current.untimedNight))
                _effect.trySend(OptionsEffect.Start(intent.kind, current))
            }
        }
    }

    private fun updateSelection(transform: (ReviewOptionsState) -> ReviewOptionsState) {
        val next = transform(state.value)
        _state.value = next
        saveSelection(next)
    }

    private fun saveSelection(state: ReviewOptionsState) {
        preferences.saveManagedCardSelection(ManagedCardSelection(state.query, state.filter.name, state.boxes, state.selected))
    }
}

@Composable
fun ReviewOptionsScreen(
    kind: String,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onStart: (String, ReviewOptionsState) -> Unit,
    vm: ReviewOptionsViewModel = koinViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = VajehbanTheme.colors
    val manage = kind == "manage"
    val night = kind == "night"
    val title = when {
        manage -> Res.string.rv_manage
        night -> Res.string.rv_night
        else -> Res.string.rv_smart
    }
    LaunchedEffect(vm, kind) {
        vm.onIntent(OptionsIntent.Open(kind))
        vm.effect.collect { effect ->
            when (effect) {
                is OptionsEffect.Start -> onStart(effect.kind, effect.state)
            }
        }
    }
    val shown = remember(state.cards, state.query, state.filter, state.boxes) {
        state.filteredCards(Clock.System.now().toEpochMilliseconds())
    }
    Box(Modifier.fillMaxSize().background(c.background)) {
        Column(Modifier.fillMaxSize()) {
            OverlayTopBar(stringResource(title), onClose = onBack)
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (manage) 10.dp else 14.dp)) {
                if (manage) {
                    item {
                        VajehbanTextField(value = state.query, onValueChange = { vm.onIntent(OptionsIntent.Find(it)) },
                            search = true, clearLabel = stringResource(Res.string.z91_clear), placeholder = stringResource(Res.string.rv_filter), modifier = Modifier.fillMaxWidth())
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CardFilter.entries.forEach { filter ->
                                val label = when (filter) {
                                    CardFilter.All -> Res.string.rv_all
                                    CardFilter.Due -> Res.string.rv_due
                                    CardFilter.New -> Res.string.z91_new
                                    CardFilter.Difficult -> Res.string.rv_hard
                                }
                                FilterChip(state.filter == filter, { vm.onIntent(OptionsIntent.Filter(filter)) },
                                    label = { Text(stringResource(label)) })
                            }
                        }
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..5).forEach { box ->
                                FilterChip(box in state.boxes, { vm.onIntent(OptionsIntent.ToggleBox(box)) },
                                    label = { Text(stringResource(Res.string.rv_box, box.toFa())) })
                            }
                        }
                    }
                    if (!state.isLoading && shown.isEmpty()) item {
                        Text(stringResource(Res.string.rv_empty), color = c.muted)
                    }
                    shown.groupBy { it.card.box }.forEach { (box, rows) ->
                        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(Res.string.rv_box, box.toFa()), color = c.ink, fontWeight = FontWeight.Bold)
                            Text(stringResource(Res.string.z82_words, rows.size.toFa()), color = c.brand)
                        } }
                        items(rows, key = { it.word.id }) { row ->
                            val selected = row.word.id in state.selected
                            VajehbanCard(Modifier.fillMaxWidth().toggleable(selected, role = Role.Checkbox) {
                                vm.onIntent(OptionsIntent.Select(row.word.id))
                            }, radius = 16.dp, borderColor = c.surface, contentPadding = PaddingValues(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(selected, onCheckedChange = null)
                                    Text(row.word.fa, color = c.muted, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                    BidiText(listOfNotNull(row.word.article, row.word.de).joinToString(" "),
                                        modifier = Modifier.weight(1f), color = c.ink, fontWeight = FontWeight.Bold)
                                    IconButton({ onSpeak(listOfNotNull(row.word.article, row.word.de).joinToString(" ")) }) {
                                        Icon(VajehbanIcons.Speaker, stringResource(Res.string.review_speak), tint = c.brand)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (night) item {
                        SceneImage(Res.drawable.vb_scene_09, 221.dp)
                        Text(stringResource(Res.string.night_count, minOf(5, state.cards.size).toFa()),
                            color = c.ink, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
                        Text(stringResource(Res.string.rv_night_note), color = c.ink, modifier = Modifier.padding(vertical = 14.dp))
                    } else item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(false, true).forEach { smart ->
                                FilterChip(state.smart == smart, { vm.onIntent(OptionsIntent.Algorithm(smart)) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text(stringResource(if (smart) Res.string.rv_fsrs else Res.string.rv_classic)) })
                            }
                        }
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = c.lavender) {
                            if (state.smart) {
                                Text(stringResource(Res.string.z91_target), color = c.ink, fontWeight = FontWeight.Bold)
                                ExamProgressBar(0.9f)
                                Spacer(Modifier.height(12.dp))
                            }
                            Text(stringResource(Res.string.rv_due), color = c.muted)
                            val now = Clock.System.now().toEpochMilliseconds()
                            Text(state.cards.count { it.card.dueAtMillis <= now }.toFa(), color = c.brand, fontSize = 28.sp)
                        }
                    }
                    item {
                        val switches = buildList {
                            if (night) {
                                add(Triple(Res.string.night_quiet, !state.speak, OptionsIntent.Speak))
                                add(Triple(Res.string.night_dim, state.dimNight, OptionsIntent.DimNight))
                                add(Triple(Res.string.night_untimed, state.untimedNight, OptionsIntent.UntimedNight))
                            } else {
                                add(Triple(Res.string.rv_auto, state.speak, OptionsIntent.Speak))
                            }
                            add(Triple(Res.string.rv_direction, state.reverse, OptionsIntent.Reverse))
                        }
                        switches.forEach { (label, active, intent) ->
                            VajehbanCard(Modifier.fillMaxWidth().padding(vertical = 5.dp), contentPadding = PaddingValues(horizontal = 14.dp)) {
                                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                    .toggleable(active, role = Role.Switch) { vm.onIntent(intent) },
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(label), color = c.ink, modifier = Modifier.weight(1f))
                                    Switch(active, null)
                                }
                            }
                        }
                    }
                }
            }
            VajehbanPrimaryButton(
                when {
                    manage -> stringResource(Res.string.rv_select, state.selected.size.toFa())
                    night -> stringResource(Res.string.rv_start)
                    else -> stringResource(Res.string.rv_save)
                },
                { vm.onIntent(OptionsIntent.Start(kind)) }, Modifier.fillMaxWidth().padding(18.dp),
                enabled = !state.isLoading && (!manage || state.selected.isNotEmpty()),
            )
        }
    }
}

internal fun ReviewOptionsState.filteredCards(now: Long): List<WordWithCard> {
    val q = query.trim()
    return cards.filter { row ->
        (boxes.isEmpty() || row.card.box in boxes) &&
            (row.word.de.contains(q, true) || row.word.fa.contains(q) || row.word.tags.any { it.contains(q, true) }) &&
            when (filter) {
                CardFilter.All -> true
                CardFilter.Due -> row.card.dueAtMillis <= now
                CardFilter.New -> row.card.lastReviewAtMillis == null
                CardFilter.Difficult -> row.card.lapses > 0
            }
    }
}
