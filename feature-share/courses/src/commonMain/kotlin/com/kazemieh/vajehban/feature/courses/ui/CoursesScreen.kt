package com.kazemieh.vajehban.feature.courses.ui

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
    val colorStart: Long,
    val colorEnd: Long,
    val syllabus: List<Pair<String, Boolean>>, // title to unlockedPreview
)

data class CoursesState(
    val courses: List<CourseUi> = defaultCourses(),
    val purchasedIds: Set<String> = emptySet(),
    val downloadedIds: Set<String> = emptySet(),
    val selectedCourse: CourseUi? = null,
    val checkoutCourse: CourseUi? = null,
    val selectedGateway: String = "زرین‌پال",
    val isPro: Boolean = false,
)

sealed interface CoursesIntent {
    data class OpenCourse(val course: CourseUi) : CoursesIntent
    data object CloseDetail : CoursesIntent
    data class StartCheckout(val course: CourseUi) : CoursesIntent
    data class SelectGateway(val gateway: String) : CoursesIntent
    data object ConfirmSandboxPayment : CoursesIntent
    data object CloseCheckout : CoursesIntent
    data class ToggleDownload(val courseId: String) : CoursesIntent
    data object ActivateProSandbox : CoursesIntent
}

sealed interface CoursesEffect {
    data class ShowToast(val message: String) : CoursesEffect
}

class CoursesViewModel(
    private val preferences: VajehbanPreferences,
) : ViewModel() {
    private val _state = MutableStateFlow(CoursesState(isPro = preferences.snapshot.value.isProSubscriber))
    val state: StateFlow<CoursesState> = _state.asStateFlow()

    private val _effect = Channel<CoursesEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: CoursesIntent) {
        when (intent) {
            is CoursesIntent.OpenCourse -> _state.update { it.copy(selectedCourse = intent.course) }
            CoursesIntent.CloseDetail -> _state.update { it.copy(selectedCourse = null) }
            is CoursesIntent.StartCheckout -> _state.update { it.copy(checkoutCourse = intent.course) }
            is CoursesIntent.SelectGateway -> _state.update { it.copy(selectedGateway = intent.gateway) }
            CoursesIntent.ConfirmSandboxPayment -> {
                val c = _state.value.checkoutCourse ?: return
                _state.update { it.copy(purchasedIds = it.purchasedIds + c.id, checkoutCourse = null, selectedCourse = c) }
                viewModelScope.launch { _effect.send(CoursesEffect.ShowToast("پرداخت آزمایشی (${_state.value.selectedGateway}) موفق بود! دوره باز شد 🎉")) }
            }
            CoursesIntent.CloseCheckout -> _state.update { it.copy(checkoutCourse = null) }
            is CoursesIntent.ToggleDownload -> {
                val added = intent.courseId !in _state.value.downloadedIds
                _state.update { s ->
                    val next = if (added) s.downloadedIds + intent.courseId else s.downloadedIds - intent.courseId
                    s.copy(downloadedIds = next)
                }
                viewModelScope.launch { _effect.send(CoursesEffect.ShowToast(if (added) "فایل‌های دوره برای مطالعه‌ی آفلاین ذخیره شدند ✓" else "فایل آفلاین حذف شد")) }
            }
            CoursesIntent.ActivateProSandbox -> {
                preferences.update { it.copy(isProSubscriber = true) }
                _state.update { it.copy(isPro = true, purchasedIds = it.courses.map { c -> c.id }.toSet()) }
                viewModelScope.launch { _effect.send(CoursesEffect.ShowToast("اشتراک واژه‌بان Pro (آزمایشی) فعال شد ✨")) }
            }
        }
    }
}

@Composable
fun CoursesScreen(
    onShowToast: (String) -> Unit,
    viewModel: CoursesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is CoursesEffect.ShowToast -> onShowToast(eff.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when {
            state.checkoutCourse != null -> {
                val c = state.checkoutCourse!!
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar("تسویه حساب امن", onClose = { viewModel.onIntent(CoursesIntent.CloseCheckout) })
                    Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        VajehbanCard {
                            Text(c.title, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text("مبلغ قابل پرداخت: ${c.priceThousandToman.toFa()} هزار تومان", color = colors.brand, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("انتخاب درگاه پرداخت:", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("زرین‌پال", "سامان", "ملت").forEach { gw ->
                                val active = state.selectedGateway == gw
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                        .background(if (active) colors.brandTint else colors.card)
                                        .border(1.5.dp, if (active) colors.brand else colors.border, RoundedCornerShape(12.dp))
                                        .clickable { viewModel.onIntent(CoursesIntent.SelectGateway(gw)) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(gw, color = if (active) colors.brand else colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        VajehbanPrimaryButton(
                            text = "پرداخت آزمایشی (${state.selectedGateway})",
                            onClick = { viewModel.onIntent(CoursesIntent.ConfirmSandboxPayment) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            state.selectedCourse != null -> {
                val c = state.selectedCourse!!
                val owned = c.id in state.purchasedIds
                val downloaded = c.id in state.downloadedIds
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar(c.title, onClose = { viewModel.onIntent(CoursesIntent.CloseDetail) }, closeIcon = "›")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(listOf(Color(c.colorStart), Color(c.colorEnd))))
                                .padding(16.dp),
                            contentAlignment = Alignment.BottomStart,
                        ) {
                            Column {
                                Text(c.level, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(c.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Text(c.longDesc, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 21.sp)
                        if (owned) {
                            VajehbanSecondaryButton(
                                text = if (downloaded) "✓ دانلودشده برای حالت آفلاین" else "⬇ دانلود آفلاین ویدیو و جزوه",
                                onClick = { viewModel.onIntent(CoursesIntent.ToggleDownload(c.id)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            VajehbanPrimaryButton(
                                text = "خرید دوره · ${c.priceThousandToman.toFa()} هزار تومان",
                                onClick = { viewModel.onIntent(CoursesIntent.StartCheckout(c)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Text("سرفصل‌های دوره", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        c.syllabus.forEachIndexed { idx, (lessonTitle, freePreview) ->
                            val unlocked = owned || freePreview
                            VajehbanCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${(idx + 1).toFa()}. $lessonTitle", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(if (unlocked) "▶ باز" else "🔒 قفل", color = if (unlocked) colors.successText else colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("دوره‌های آموزشی", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)

                    // Pro Subscription Card
                    if (!state.isPro) {
                        VajehbanCard(backgroundColor = colors.aiVioletTint, borderColor = colors.aiViolet.copy(alpha = 0.3f)) {
                            Text("✨ اشتراک واژه‌بان Pro", color = colors.aiViolet, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text("دسترسی نامحدود به ۱۴ ابزار هوش مصنوعی، همه‌ی دوره‌ها، شبیه‌ساز آزمون گوته/تلک و بسته‌ی کامل دیکشنری آفلاین.", color = colors.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            VajehbanPrimaryButton("فعال‌سازی اشتراک آزمایشی Pro", { viewModel.onIntent(CoursesIntent.ActivateProSandbox) }, height = 42.dp, radius = 12.dp, modifier = Modifier.fillMaxWidth())
                        }
                    }

                    // My Courses
                    val mine = state.courses.filter { it.id in state.purchasedIds }
                    if (mine.isNotEmpty()) {
                        Text("دوره‌های من", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        mine.forEach { c ->
                            VajehbanCard(onClick = { viewModel.onIntent(CoursesIntent.OpenCourse(c)) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(Color(c.colorStart), Color(c.colorEnd)))))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.title, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("خریداری‌شده ✓", color = colors.success, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("‹", color = colors.textFaint, fontSize = 18.sp)
                                }
                            }
                        }
                    }

                    Text("همه دوره‌ها", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    state.courses.forEach { c ->
                        VajehbanCard(onClick = { viewModel.onIntent(CoursesIntent.OpenCourse(c)) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(Color(c.colorStart), Color(c.colorEnd))))
                                    .padding(14.dp),
                            ) {
                                Text(
                                    text = c.level,
                                    color = Color.White.copy(alpha = 0.14f),
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.align(Alignment.BottomEnd),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.24f))
                                        .padding(horizontal = 9.dp, vertical = 3.dp),
                                ) {
                                    Text(c.level, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = c.meta,
                                    color = Color.White.copy(alpha = 0.90f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.align(Alignment.BottomStart),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(c.title, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            Text(c.longDesc, color = colors.textSecondary, fontSize = 12.sp, maxLines = 2)
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(c.meta, color = colors.textMuted, fontSize = 11.sp)
                                Text(
                                    text = if (c.id in state.purchasedIds) "خریداری‌شده ✓" else "${c.priceThousandToman.toFa()} هزار تومان",
                                    color = if (c.id in state.purchasedIds) colors.success else colors.brand,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

private fun defaultCourses() = listOf(
    CourseUi(
        id = "c1", title = "دوره جامع آلمانی A1 تا A2", level = "A1–A2", priceThousandToman = 480,
        meta = "۳۰ درس · ۶ ساعت ویدیو + جزوه",
        longDesc = "یک دوره کامل برای شروع آلمانی از صفر تا سطح A2؛ شامل ویدیوهای آموزشی، جزوه قابل دانلود، تمرین و آزمون پایان هر فصل.",
        colorStart = 0xFF4F46E5, colorEnd = 0xFF7C6FE8,
        syllabus = listOf("الفبا و تلفظ" to true, "ضمایر و فعل sein" to true, "اسم‌ها و حروف تعریف" to false, "زمان حال و گذشته Perfekt" to false, "مکالمه روزمره" to false),
    ),
    CourseUi(
        id = "c2", title = "جزوه گرامر کامل آلمانی به فارسی", level = "A1–B1", priceThousandToman = 150,
        meta = "جزوه PDF · ۸۰ صفحه آفلاین",
        longDesc = "مرجع کامل دستور زبان آلمانی از پایه تا متوسط با جدول‌های صرف، مثال و تمرین. مناسب مرور و مطالعه آفلاین.",
        colorStart = 0xFF12806A, colorEnd = 0xFF2FB89A,
        syllabus = listOf("حالت‌های دستوری چهارگانه" to true, "صرف افعال باقاعده و بی‌قاعده" to true, "حروف اضافه" to false, "جملات وابسته" to false),
    ),
    CourseUi(
        id = "c3", title = "دوره مکالمه و آمادگی آزمون گوته/تلک B1", level = "B1", priceThousandToman = 620,
        meta = "۲۰ درس ویدیویی · شبیه‌ساز Sprechen",
        longDesc = "تقویت مهارت مکالمه، نامه‌نگاری رسمی و آمادگی کامل آزمون‌های سفارت آلمان و اتریش.",
        colorStart = 0xFFB4790E, colorEnd = 0xFFE0A93A,
        syllabus = listOf("معرفی و برنامه‌ریزی مشترک" to true, "ارائه‌ی موضوع (Präsentation)" to true, "نامه‌ی رسمی و نیمه‌رسمی" to false, "مصاحبه‌ی کاری و مهاجرت" to false),
    ),
)

val coursesPresentationModule = module {
    viewModel { CoursesViewModel(get()) }
}
