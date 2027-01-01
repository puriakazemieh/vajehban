package com.kazemieh.vajehban.feature.courses.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.domain.repository.CourseReceipt.Status
import com.kazemieh.vajehban.domain.usecase.ReceiptCheck
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReceiptNotice(state: CoursesState) {
    val message = when {
        state.checking -> Res.string.receipt_checking
        state.verification == ReceiptCheck.Retry -> Res.string.receipt_error
        state.verification == ReceiptCheck.Missing -> Res.string.receipt_missing
        state.verification == ReceiptCheck.Unavailable -> Res.string.checkout_unavailable
        else -> return
    }
    Text(stringResource(message), color = VajehbanTheme.colors.muted, textAlign = TextAlign.Center)
}

@Composable
internal fun ReceiptScreen(state: CoursesState, send: (CoursesIntent) -> Unit, practice: (String) -> Unit) {
    val course = state.checkoutCourse ?: return
    val receipt = state.receipt?.takeIf { it.courseId == course.id } ?: return
    val active = receipt.status == Status.Activated && course.id in state.purchasedIds
    val pending = receipt.status == Status.Pending
    val colors = VajehbanTheme.colors
    val largeText = LocalDensity.current.fontScale >= 1.3f
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            DetailHeading(stringResource(when {
                active -> Res.string.receipt_success
                pending -> Res.string.receipt_pending
                else -> Res.string.receipt_fail
            }), { send(CoursesIntent.CloseCheckout) })
            Column(Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                VajehbanCard(Modifier.fillMaxWidth().weight(1f), backgroundColor = colors.surface,
                    contentPadding = PaddingValues(20.dp)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
                        SceneImage(course.cover(), if (active) 196.dp else 216.dp)
                        if (active) Icon(VajehbanIcons.Checked, null, Modifier.size(62.dp), colors.success)
                        Text(stringResource(when {
                            active -> Res.string.receipt_active
                            pending -> Res.string.receipt_pending
                            else -> Res.string.receipt_declined
                        }), color = colors.ink, fontWeight = FontWeight.SemiBold, fontSize = 24.sp,
                            lineHeight = 34.sp, textAlign = TextAlign.Center)
                        if (active) {
                            Text(course.title, color = colors.brand, fontSize = 19.sp,
                                textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                            course.syllabus.firstOrNull()?.let {
                                Text(stringResource(Res.string.receipt_first, it.first), color = colors.muted,
                                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                            }
                        } else {
                            Text(stringResource(if (pending) Res.string.receipt_wait else Res.string.receipt_help),
                                color = colors.muted, fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp, textAlign = TextAlign.Center)
                            ReceiptNotice(state)
                        }
                    }
                }
                if (active) {
                    val firstPractice = course.practiceAt(0, owned = true)
                    val actions: @Composable (Modifier) -> Unit = { modifier ->
                        if (firstPractice != null) {
                            VajehbanPrimaryButton(stringResource(Res.string.receipt_start), {
                                send(CoursesIntent.CloseCheckout)
                                practice(firstPractice)
                            }, modifier)
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.course_mine),
                            { send(CoursesIntent.MyCourses) }, modifier, height = 54.dp)
                    }
                    if (largeText) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            actions(Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            actions(Modifier.weight(1f))
                        }
                    }
                } else VajehbanPrimaryButton(stringResource(Res.string.receipt_check),
                    { send(CoursesIntent.CheckReceipt) }, Modifier.fillMaxWidth(), enabled = !state.checking)
            }
        }
    }
}
