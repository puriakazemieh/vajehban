package com.kazemieh.vajehban.composeapp

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.domain.repository.CourseReceipt
import com.kazemieh.vajehban.domain.repository.CourseReceiptRepository
import com.kazemieh.vajehban.domain.usecase.CheckCourseReceipt
import com.kazemieh.vajehban.feature.courses.ui.CoursesIntent
import com.kazemieh.vajehban.feature.courses.ui.CoursesScreen
import com.kazemieh.vajehban.feature.courses.ui.CoursesViewModel
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import com.russhwolf.settings.MapSettings
import org.jetbrains.skia.Image
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Only in jvmTest. No real account, transaction, network, or entitlement storage. */
@OptIn(ExperimentalTestApi::class)
class ReceiptUiTest {
    @Test fun checkAndRecheckSameReceipt() {
        val home = File(System.getProperty("user.home"))
        check(home.name == "app-home")
        val profile = System.getProperty("vajehban.viewport", "reference")
        val (width, height) = when (profile) {
            "compact" -> 320 to 640
            "wide" -> 1024 to 900
            else -> 390 to 844
        }
        val ids = mutableListOf<String?>()
        val store = object : CourseReceiptRepository {
            override suspend fun lookup(courseId: String, purchaseId: String?): CourseReceipt {
                ids.add(purchaseId)
                val status = when (ids.size) {
                    1 -> CourseReceipt.Status.Pending
                    2 -> CourseReceipt.Status.Declined
                    3 -> throw java.io.IOException("offline")
                    else -> CourseReceipt.Status.Activated
                }
                return CourseReceipt(courseId, "test-only", status, progressPercent = 65)
            }
        }
        val vm = CoursesViewModel(VajehbanPreferences(MapSettings()), CheckCourseReceipt(store))
        val course = vm.state.value.courses.single { it.id == "c2" }
        val practice = mutableListOf<String>()
        vm.onIntent(CoursesIntent.OpenCourse(course))
        vm.onIntent(CoursesIntent.StartCheckout(course))
        runDesktopComposeUiTest(width = width, height = height) {
            val dark = mutableStateOf(false)
            setContent {
                VajehbanTheme(darkTheme = dark.value, fontScale = if (profile == "largeText") 1.5f else 1f) {
                    CoursesScreen({ practice.add(it) }, {}, vm)
                }
            }
            fun pair(name: String) {
                for (theme in listOf("Light", "Dark")) {
                    runOnIdle { dark.value = theme == "Dark" }
                    waitForIdle()
                    Image.makeFromBitmap(captureToImage().asSkiaBitmap()).use { image ->
                        File(home, "$theme-$name.png").writeBytes(checkNotNull(image.encodeToData()).use { it.bytes })
                    }
                }
            }
            fun checkAgain(message: String) {
                onNodeWithText("بررسی وضعیت پرداخت").apply { if (ids.isEmpty()) performScrollTo() }.assertIsDisplayed().performClick()
                waitUntil(timeoutMillis = 8000) { onAllNodesWithText(message, substring = true).fetchSemanticsNodes().isNotEmpty() }
            }
            checkAgain("در انتظار تأیید پرداخت")
            pair("paymentPending")
            checkAgain("پرداخت تأیید نشد")
            pair("paymentFailure")
            checkAgain("استعلام ممکن نشد")
            onNodeWithText("شروع دوره").assertDoesNotExist()
            assertTrue(vm.state.value.purchasedIds.isEmpty())
            assertTrue(vm.state.value.purchasedProgress.isEmpty())
            checkAgain("دوره فعال شد")
            pair("paymentSuccess")
            onNodeWithText("دوره‌های من").assertIsDisplayed()
            onNodeWithText("شروع دوره").assertIsDisplayed().performClick()
            runOnIdle {
                assertEquals(listOf(null, "test-only", "test-only", "test-only"), ids)
                assertEquals(listOf("cases"), practice)
                assertEquals(setOf(course.id), vm.state.value.purchasedIds)
                assertEquals(null, vm.state.value.checkoutCourse)
            }
            onNodeWithText("پیشرفت دوره ۶۵٪").assertIsDisplayed()
            onAllNodesWithText(course.title).onFirst().performClick()
            onNodeWithText("پیشرفت دوره ۶۵٪").performScrollTo().assertIsDisplayed()
        }
    }
}
