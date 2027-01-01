package com.kazemieh.vajehban.feature.courses.ui

import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.domain.repository.CourseReceipt
import com.kazemieh.vajehban.domain.usecase.CheckCourseReceipt
import com.kazemieh.vajehban.domain.usecase.ReceiptCheck
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import com.kazemieh.vajehban.designsystem.components.TabHeading
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import androidx.compose.runtime.Composable
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

data class CourseUi(
    val id: String,
    val title: String,
    val level: String,
    val priceThousandToman: Int,
    val meta: String,
    val longDesc: String,
    val syllabus: List<Pair<String, Boolean>>, // title to unlockedPreview
)

internal val travelOutline = listOf(
    "sp_transit" to Res.string.c49_train,
    "sp_directions" to Res.string.trip_directions,
    "sp_hotel" to Res.string.c49_hotel,
    "sp_cafe" to Res.string.c49_cafe,
    "sp_airport" to Res.string.trip_airport,
    "sp_luggage" to Res.string.trip_luggage,
    "sp_taxi" to Res.string.trip_taxi,
    "sp_museum" to Res.string.trip_museum,
    "sp_weather" to Res.string.trip_weather,
    "sp_shop" to Res.string.trip_shop,
    "sp_doctor" to Res.string.trip_doctor,
    "sp_return" to Res.string.trip_return,
)

internal val CourseUi.localPractice get() = id == "travel-local"
internal fun CourseUi.practiceAt(index: Int, owned: Boolean): String? {
    val row = syllabus.getOrNull(index) ?: return null
    if (!owned && !row.second) return null
    return when (id) {
        "travel-local" -> travelOutline.getOrNull(index)?.first
        "c1" -> if (index == 0) "pronun" else "sentenceBuild"
        "c2" -> if (index == 0) "cases" else "cloze"
        "c3" -> "shadow"
        else -> null
    }
}

@Composable
private fun travelCourse() = CourseUi(
    id = "travel-local", title = stringResource(Res.string.c49_title), level = "A1–A2",
    priceThousandToman = 0, meta = stringResource(Res.string.c49_meta),
    longDesc = stringResource(Res.string.c49_desc),
    syllabus = travelOutline.map { stringResource(it.second) to true },
)

enum class CourseGateway { ZarinPal, Saman, Mellat }

enum class CourseInfo { Pro, Live }

data class CoursesState(
    val saved: Set<String> = emptySet(),
    val savedOnly: Boolean = false,
    val level: String? = null,
    val filterVisible: Boolean = false,
    val info: CourseInfo? = null,
    val courses: List<CourseUi> = defaultCourses(),
    val purchasedIds: Set<String> = emptySet(),
    val purchasedProgress: Map<String, Int> = emptyMap(),
    val outlineExpanded: Boolean = false,
    val selectedCourse: CourseUi? = null,
    val checkoutCourse: CourseUi? = null,
    val receipt: CourseReceipt? = null,
    val verification: ReceiptCheck? = null,
    val checking: Boolean = false,
    val canVerify: Boolean = false,
    val selectedGateway: CourseGateway = CourseGateway.ZarinPal,
    val isPro: Boolean = false,
)

sealed interface CoursesIntent {
    data object ToggleSaved : CoursesIntent
    data object ToggleFilter : CoursesIntent
    data class PickLevel(val level: String?) : CoursesIntent
    data object SaveCurrent : CoursesIntent
    data class ShowInfo(val info: CourseInfo) : CoursesIntent
    data object Back : CoursesIntent
    data object ToggleOutline : CoursesIntent
    data class OpenCourse(val course: CourseUi) : CoursesIntent
    data object CloseDetail : CoursesIntent
    data class StartCheckout(val course: CourseUi) : CoursesIntent
    data class SelectGateway(val gateway: CourseGateway) : CoursesIntent
    data object CheckReceipt : CoursesIntent
    data object MyCourses : CoursesIntent
    data object CloseCheckout : CoursesIntent
}

sealed interface CoursesEffect {
    data class ShowToast(val message: String) : CoursesEffect
}

class CoursesViewModel(
    private val preferences: VajehbanPreferences,
    private val verify: CheckCourseReceipt,
) : ViewModel() {
    private val _state = MutableStateFlow(CoursesState(canVerify = verify.available, saved = preferences.savedCourseIds(), isPro = preferences.snapshot.value.isProSubscriber))
    val state: StateFlow<CoursesState> = _state.asStateFlow()

    private val _effect = Channel<CoursesEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var checkJob: kotlinx.coroutines.Job? = null

    private fun checkReceipt() {
        val current = state.value
        val course = current.checkoutCourse ?: return
        if (current.checking || !current.canVerify || course.id in current.purchasedIds) return
        _state.update { it.copy(checking = true, verification = null) }
        checkJob = viewModelScope.launch {
            val result = verify(course.id, current.receipt?.purchaseId)
            if (!isActive) return@launch
            _state.update {
                if (it.checkoutCourse != course) return@update it
                val receipt = (result as? ReceiptCheck.Resolved)?.receipt
                val activated = receipt?.status == CourseReceipt.Status.Activated
                val progress = receipt?.progressPercent?.takeIf { activated && it in 0..100 }
                it.copy(
                    checking = false,
                    verification = result,
                    receipt = receipt ?: it.receipt,
                    purchasedIds = if (activated) it.purchasedIds + course.id else it.purchasedIds,
                    purchasedProgress = if (progress != null) it.purchasedProgress + (course.id to progress)
                        else it.purchasedProgress,
                )
            }
        }
    }

    fun onIntent(intent: CoursesIntent) {
        if (intent == CoursesIntent.Back || intent == CoursesIntent.CloseCheckout ||
            intent == CoursesIntent.MyCourses || intent is CoursesIntent.OpenCourse) {
            checkJob?.cancel()
            _state.update { it.copy(receipt = null, verification = null, checking = false) }
        }
        when (intent) {
            CoursesIntent.CheckReceipt -> checkReceipt()
            CoursesIntent.MyCourses -> _state.update {
                it.copy(checkoutCourse = null, selectedCourse = null, savedOnly = false, filterVisible = false, level = null)
            }
            CoursesIntent.ToggleSaved -> _state.update { it.copy(savedOnly = !it.savedOnly, level = null, filterVisible = false) }
            CoursesIntent.ToggleFilter -> _state.update { it.copy(filterVisible = !it.filterVisible) }
            is CoursesIntent.PickLevel -> _state.update { it.copy(level = intent.level, filterVisible = false) }
            CoursesIntent.SaveCurrent -> _state.value.selectedCourse?.let { course ->
                val saved = preferences.toggleSavedCourse(course.id)
                _state.update { it.copy(saved = saved) }
            }
            is CoursesIntent.ShowInfo -> _state.update { it.copy(info = intent.info) }
            CoursesIntent.Back -> _state.update {
                when {
                    it.info != null -> it.copy(info = null)
                    it.checkoutCourse != null -> it.copy(checkoutCourse = null)
                    it.selectedCourse != null -> it.copy(selectedCourse = null)
                    it.filterVisible -> it.copy(filterVisible = false)
                    else -> it.copy(savedOnly = false, level = null)
                }
            }
            CoursesIntent.ToggleOutline -> _state.update { it.copy(outlineExpanded = !it.outlineExpanded) }
            is CoursesIntent.OpenCourse -> _state.update { it.copy(selectedCourse = intent.course, checkoutCourse = null, info = null, outlineExpanded = false) }
            CoursesIntent.CloseDetail -> _state.update { it.copy(selectedCourse = null) }
            is CoursesIntent.StartCheckout -> _state.update {
                if (intent.course.localPractice || intent.course.id in it.purchasedIds ||
                    intent.course != it.selectedCourse || intent.course !in it.courses) it
                else it.copy(checkoutCourse = intent.course)
            }
            is CoursesIntent.SelectGateway -> _state.update { it.copy(selectedGateway = intent.gateway) }
            CoursesIntent.CloseCheckout -> _state.update { it.copy(checkoutCourse = null) }
        }
    }
}

@Composable
fun CoursesScreen(
    onPractice: (String) -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: CoursesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val catalog = state.courses + travelCourse()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is CoursesEffect.ShowToast -> onShowToast(eff.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when {
            state.info != null -> {
                val live = state.info == CourseInfo.Live
                val back = { viewModel.onIntent(CoursesIntent.Back) }
                Column(Modifier.fillMaxSize()) {
                    OverlayTopBar(stringResource(if (live) Res.string.course_live else Res.string.course_pro), onClose = back)
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SceneImage(if (live) Res.drawable.vb_scene_11 else Res.drawable.vb_scene_08,
                            if (live) 192.dp else 155.dp)
                        Text(stringResource(if (live) Res.string.z125_classes else Res.string.z125_plans),
                            color = colors.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            Text(stringResource(if (live) Res.string.course_live_offline else Res.string.course_pro_note),
                                color = colors.ink, fontSize = 15.sp, lineHeight = 24.sp)
                        }
                        VajehbanCard(Modifier.fillMaxWidth(), backgroundColor = colors.lavender) {
                            Text(stringResource(if (live) Res.string.z125_reserve else Res.string.z125_checkout), color = colors.muted)
                        }
                        if (live) VajehbanSecondaryButton(stringResource(Res.string.study_speak),
                            { onPractice("pronun") }, Modifier.fillMaxWidth())
                    }
                    VajehbanPrimaryButton(stringResource(Res.string.course_end), back, Modifier.fillMaxWidth().padding(18.dp))
                }
            }
            state.checkoutCourse != null && state.receipt != null -> {
                ReceiptScreen(state, viewModel::onIntent, onPractice)
            }
            state.checkoutCourse != null -> {
                val c = state.checkoutCourse!!
                Column(modifier = Modifier.fillMaxSize()) {
                    DetailHeading(stringResource(Res.string.checkout_title), onBack = { viewModel.onIntent(CoursesIntent.CloseCheckout) })
                    Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(c.cover(), 149.dp)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(c.title, Modifier.weight(1f), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(stringResource(Res.string.lesson_steps, c.syllabus.size.toFa()), color = colors.muted, fontSize = 13.sp)
                        }
                        Text(stringResource(Res.string.course_coupon_unavailable), color = colors.muted, fontSize = 14.sp)
                        VajehbanCard(radius = 20.dp, borderColor = colors.surface) {
                            Row(Modifier.fillMaxWidth()) {
                                Text(stringResource(Res.string.c49_price), Modifier.weight(1f), color = colors.ink, fontSize = 18.sp)
                                Text(stringResource(Res.string.course_price, c.priceThousandToman.toFa()), color = colors.brand,
                                    fontWeight = FontWeight.Bold)
                            }
                            for (label in listOf(Res.string.course_discount, Res.string.course_total)) {
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(label), Modifier.weight(1f), color = colors.ink, fontSize = 18.sp)
                                    Text(stringResource(Res.string.course_pending_price), color = colors.muted, fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(stringResource(Res.string.course_catalog_note), color = colors.muted, fontSize = 13.sp)
                        }
                        Text(stringResource(Res.string.course_gate), color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CourseGateway.entries.forEach { gw ->
                                val active = state.selectedGateway == gw
                                Box(
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                                        .background(if (active) colors.brandTint else colors.card)
                                        .border(1.5.dp, if (active) colors.brand else colors.border, RoundedCornerShape(12.dp))
                                        .selectable(active, role = androidx.compose.ui.semantics.Role.RadioButton) { viewModel.onIntent(CoursesIntent.SelectGateway(gw)) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(stringResource(when (gw) {
                                        CourseGateway.ZarinPal -> Res.string.gateway_zarinpal
                                        CourseGateway.Saman -> Res.string.gateway_saman
                                        CourseGateway.Mellat -> Res.string.gateway_mellat
                                    }), color = if (active) colors.brand else colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        Text(stringResource(if (state.canVerify) Res.string.receipt_only else Res.string.checkout_unavailable), color = colors.muted)
                        if (state.canVerify) {
                            ReceiptNotice(state)
                            VajehbanSecondaryButton(stringResource(Res.string.receipt_check),
                                { viewModel.onIntent(CoursesIntent.CheckReceipt) }, Modifier.fillMaxWidth(), enabled = !state.checking)
                        }
                    }
                    VajehbanPrimaryButton(stringResource(Res.string.course_back),
                        { viewModel.onIntent(CoursesIntent.CloseCheckout) }, Modifier.fillMaxWidth().padding(18.dp))
                }
            }

            state.selectedCourse != null -> {
                val c = state.selectedCourse!!
                val owned = c.id in state.purchasedIds
                val saved = c.id in state.saved
                Column(Modifier.fillMaxSize()) {
                    DetailHeading(c.title, { viewModel.onIntent(CoursesIntent.CloseDetail) },
                        stringResource(if (saved) Res.string.course_remove else Res.string.course_save),
                        { viewModel.onIntent(CoursesIntent.SaveCurrent) }, VajehbanIcons.Bookmark)
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(c.cover(), 193.dp)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(c.meta, Modifier.weight(1f), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(c.level, color = colors.brand, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(c.longDesc, color = colors.ink, fontSize = 15.sp, lineHeight = 24.sp)
                        if (owned) {
                            CourseProgress(state.purchasedProgress[c.id])
                            Text(stringResource(Res.string.download_unavailable), color = colors.muted)
                        }
                        if (saved) Text(stringResource(Res.string.course_remove), color = colors.brand,
                            modifier = Modifier.clickable { viewModel.onIntent(CoursesIntent.SaveCurrent) })
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.course_outline), Modifier.weight(1f), color = colors.ink,
                                fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            if (c.syllabus.size > 3) androidx.compose.material3.TextButton(
                                onClick = { viewModel.onIntent(CoursesIntent.ToggleOutline) },
                            ) {
                                Text(stringResource(if (state.outlineExpanded) Res.string.b36_fewer else Res.string.trip_outline), color = colors.brand)
                            }
                        }
                        val visibleLessons = if (state.outlineExpanded) c.syllabus else c.syllabus.take(3)
                        visibleLessons.forEachIndexed { index, row ->
                            val target = c.practiceAt(index, owned)
                            val (ink, bg) = listOf(colors.brand to colors.lavender, colors.success to colors.mint,
                                colors.orange to colors.amber)[index % 3]
                            VajehbanCard(Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface, contentPadding = PaddingValues(12.dp), onClick = target?.let { route -> { onPractice(route) } }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(Modifier.size(44.dp).background(bg, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                        Icon(if (target != null) VajehbanIcons.Play else VajehbanIcons.Lock, null, Modifier.size(23.dp), tint = ink)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text((index + 1).toFa() + ". " + row.first, color = colors.ink, fontWeight = FontWeight.Bold)
                                        Text(stringResource(if (target != null) Res.string.course_preview else Res.string.course_locked),
                                            color = colors.muted, fontSize = 13.sp)
                                    }
                                    if (target != null) Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), tint = colors.muted)
                                }
                            }
                        }
                    }
                    if (c.localPractice) {
                        VajehbanPrimaryButton(stringResource(Res.string.c49_start), { c.practiceAt(0, false)?.let(onPractice) },
                            Modifier.fillMaxWidth().padding(18.dp))
                    } else if (!owned) {
                        VajehbanPrimaryButton(stringResource(Res.string.course_pay) + " · " +
                            stringResource(Res.string.course_price, c.priceThousandToman.toFa()),
                            { viewModel.onIntent(CoursesIntent.StartCheckout(c)) }, Modifier.fillMaxWidth().padding(18.dp))
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    TabHeading(
                        stringResource(if (state.savedOnly) Res.string.course_saved else Res.string.course_catalog),
                        stringResource(if (state.savedOnly) Res.string.course_catalog else Res.string.course_saved),
                        active = state.savedOnly,
                    ) { viewModel.onIntent(CoursesIntent.ToggleSaved) }
                    val mine = state.courses.filter { it.id in state.purchasedIds }
                    if (!state.savedOnly && mine.isNotEmpty()) {
                        Text(stringResource(Res.string.course_mine), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        mine.forEach { course ->
                            CompactCourse(course, true, state.purchasedProgress[course.id]) {
                                viewModel.onIntent(CoursesIntent.OpenCourse(course))
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(Res.string.course_all), Modifier.weight(1f), color = colors.ink,
                            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        androidx.compose.material3.TextButton({ viewModel.onIntent(CoursesIntent.ToggleFilter) }) {
                            Text(state.level ?: stringResource(Res.string.course_filter), color = colors.brand,
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (state.filterVisible) {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val levels = catalog.map { it.level }.distinct()
                            (listOf<String?>(null) + levels).forEach { level ->
                                androidx.compose.material3.FilterChip(
                                    state.level == level, { viewModel.onIntent(CoursesIntent.PickLevel(level)) },
                                    label = { Text(level ?: stringResource(Res.string.lib_filter)) },
                                )
                            }
                        }
                    }
                    val visible = catalog.filter { (!state.savedOnly || it.id in state.saved) &&
                        (state.level == null || state.level == it.level) }
                    if (visible.isEmpty()) Text(stringResource(if (state.savedOnly && state.level == null)
                        Res.string.course_no_saved else Res.string.course_no_level), color = colors.muted)
                    visible.forEachIndexed { index, c ->
                        val owned = c.id in state.purchasedIds
                        val open = { viewModel.onIntent(CoursesIntent.OpenCourse(c)) }
                        if (index == 0) {
                            VajehbanCard(Modifier.fillMaxWidth(), borderColor = colors.surface,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), onClick = open) {
                                SceneImage(c.cover(), 155.dp)
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(c.title, Modifier.weight(1f), color = colors.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    com.kazemieh.vajehban.designsystem.components.BidiText(c.level, color = colors.brand,
                                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(c.meta, color = colors.muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (owned) stringResource(Res.string.course_owned)
                                        else if (c.localPractice) stringResource(Res.string.c49_free) else stringResource(Res.string.course_price, c.priceThousandToman.toFa()),
                                        Modifier.weight(1f), color = if (owned) colors.success else colors.brand,
                                        fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                    Icon(VajehbanIcons.ArrowLeft, null, Modifier.size(23.dp), colors.brand)
                                }
                            }
                        } else CompactCourse(c, owned, onOpen = open)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!state.isPro) VajehbanSecondaryButton(stringResource(Res.string.course_pro),
                            { viewModel.onIntent(CoursesIntent.ShowInfo(CourseInfo.Pro)) }, Modifier.weight(1f))
                        VajehbanSecondaryButton(stringResource(Res.string.course_live),
                            { viewModel.onIntent(CoursesIntent.ShowInfo(CourseInfo.Live)) }, Modifier.weight(1f))
                    }
                    Text(stringResource(Res.string.course_catalog_note), color = colors.muted, fontSize = 12.sp)

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CompactCourse(course: CourseUi, owned: Boolean, progress: Int? = null, onOpen: () -> Unit) {
    val colors = VajehbanTheme.colors
    VajehbanCard(Modifier.fillMaxWidth(), borderColor = colors.surface,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp), onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SceneImage(course.cover(), 84.dp, Modifier.size(110.dp, 84.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(course.title, color = colors.ink, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Text(if (owned) stringResource(Res.string.course_owned)
                    else if (course.localPractice) stringResource(Res.string.c49_free) else stringResource(Res.string.course_price, course.priceThousandToman.toFa()),
                    color = if (owned) colors.success else colors.brand, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                CourseProgress(progress)
            }
        }
    }
}

@Composable
private fun CourseProgress(progress: Int?) {
    if (progress != null) {
        Text(
            stringResource(Res.string.course_progress, progress.toFa()),
            color = VajehbanTheme.colors.textPrimary,
            fontSize = 14.sp,
        )
    }
}

internal fun CourseUi.cover() = when (id) {
    "c1" -> Res.drawable.vb_scene_03
    "c2", "travel-local" -> Res.drawable.vb_scene_02
    else -> Res.drawable.vb_scene_04
}

private fun defaultCourses() = listOf(
    CourseUi(
        id = "c1", title = "دوره جامع آلمانی A1 تا A2", level = "A1–A2", priceThousandToman = 480,
        meta = "۳۰ درس · ۶ ساعت ویدیو + جزوه",
        longDesc = "یک دوره کامل برای شروع آلمانی از صفر تا سطح A2؛ شامل ویدیوهای آموزشی، جزوه قابل دانلود، تمرین و آزمون پایان هر فصل.",
        syllabus = listOf("الفبا و تلفظ" to true, "ضمایر و فعل sein" to true, "اسم‌ها و حروف تعریف" to false, "زمان حال و گذشته Perfekt" to false, "مکالمه روزمره" to false),
    ),
    CourseUi(
        id = "c2", title = "جزوه گرامر کامل آلمانی به فارسی", level = "A1–B1", priceThousandToman = 150,
        meta = "جزوه PDF · ۸۰ صفحه آفلاین",
        longDesc = "مرجع کامل دستور زبان آلمانی از پایه تا متوسط با جدول‌های صرف، مثال و تمرین. مناسب مرور و مطالعه آفلاین.",
        syllabus = listOf("حالت‌های دستوری چهارگانه" to true, "صرف افعال باقاعده و بی‌قاعده" to true, "حروف اضافه" to false, "جملات وابسته" to false),
    ),
    CourseUi(
        id = "c3", title = "دوره مکالمه و آمادگی آزمون گوته/تلک B1", level = "B1", priceThousandToman = 620,
        meta = "۲۰ درس ویدیویی · شبیه‌ساز Sprechen",
        longDesc = "تقویت مهارت مکالمه، نامه‌نگاری رسمی و آمادگی کامل آزمون‌های سفارت آلمان و اتریش.",
        syllabus = listOf("معرفی و برنامه‌ریزی مشترک" to true, "ارائه‌ی موضوع (Präsentation)" to true, "نامه‌ی رسمی و نیمه‌رسمی" to false, "مصاحبه‌ی کاری و مهاجرت" to false),
    ),
)

val coursesPresentationModule = module {
    viewModel { CoursesViewModel(get(), CheckCourseReceipt(getOrNull())) }
}
