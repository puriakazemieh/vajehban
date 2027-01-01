package com.kazemieh.vajehban.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp, zero-dependency Material-style rounded vector icons for Vajehban's
 * 5-tab navigation bar and header actions.
 */
object VajehbanIcons {

    val Cards: ImageVector by lazy {
        ImageVector.Builder("Cards", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineJoin = StrokeJoin.Round, strokeLineCap = StrokeCap.Round) {
                moveTo(3f, 8f); lineTo(21f, 8f); lineTo(21f, 21f); lineTo(3f, 21f); close()
                moveTo(6f, 5f); lineTo(18f, 5f)
                moveTo(9f, 2f); lineTo(15f, 2f)
                moveTo(9f, 12f); lineTo(15f, 12f)
            }
        }.build()
    }

    val Bag: ImageVector by lazy {
        ImageVector.Builder("Bag", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineJoin = StrokeJoin.Round, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 8f); lineTo(20f, 8f); lineTo(21f, 21f); lineTo(3f, 21f); close()
                moveTo(8f, 11f); lineTo(8f, 6f); curveTo(8f, 1f, 16f, 1f, 16f, 6f); lineTo(16f, 11f)
            }
        }.build()
    }

    val Compass: ImageVector by lazy {
        ImageVector.Builder("Compass", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f)
                arcTo(10f, 10f, 0f, true, true, 12f, 22f)
                arcTo(10f, 10f, 0f, true, true, 12f, 2f)
                moveTo(16.5f, 7.5f)
                lineTo(14f, 14f)
                lineTo(7.5f, 16.5f)
                lineTo(10f, 10f)
                close()
            }
        }.build()
    }

    val TabHome: ImageVector by lazy {
        ImageVector.Builder(
            name = "TabHome",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 10.5f)
                lineTo(12f, 3f)
                lineTo(21f, 10.5f)
                moveTo(5f, 9.5f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, false, 7f, 21f)
                horizontalLineTo(17f)
                arcTo(2f, 2f, 0f, false, false, 19f, 19f)
                verticalLineTo(9.5f)
                moveTo(9.5f, 21f)
                verticalLineTo(14.5f)
                horizontalLineTo(14.5f)
                verticalLineTo(21f)
            }
        }.build()
    }

    val TabLessons: ImageVector by lazy {
        ImageVector.Builder(
            name = "TabLessons",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Graduation cap
                moveTo(12f, 3f)
                lineTo(2f, 8.5f)
                lineTo(12f, 14f)
                lineTo(22f, 8.5f)
                close()
                moveTo(6f, 11f)
                verticalLineTo(16.2f)
                curveTo(6f, 18f, 9f, 19.5f, 12f, 19.5f)
                curveTo(15f, 19.5f, 18f, 18f, 18f, 16.2f)
                verticalLineTo(11f)
                moveTo(22f, 8.5f)
                verticalLineTo(14.5f)
            }
        }.build()
    }

    val TabLibrary: ImageVector by lazy {
        ImageVector.Builder(
            name = "TabLibrary",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Open book
                moveTo(2f, 5f)
                horizontalLineTo(8f)
                arcTo(4f, 4f, 0f, false, true, 12f, 9f)
                verticalLineTo(20f)
                arcTo(3f, 3f, 0f, false, false, 9f, 17f)
                horizontalLineTo(2f)
                close()
                moveTo(22f, 5f)
                horizontalLineTo(16f)
                arcTo(4f, 4f, 0f, false, false, 12f, 9f)
                verticalLineTo(20f)
                arcTo(3f, 3f, 0f, false, true, 15f, 17f)
                horizontalLineTo(22f)
                close()
            }
        }.build()
    }

    val TabCourses: ImageVector by lazy {
        ImageVector.Builder(
            name = "TabCourses",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Rounded video card
                moveTo(5f, 5f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 7f)
                verticalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 19f, 19f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 17f)
                verticalLineTo(7f)
                arcTo(2f, 2f, 0f, false, true, 5f, 5f)
                close()
                // Play triangle
                moveTo(10f, 9.2f)
                lineTo(15.5f, 12f)
                lineTo(10f, 14.8f)
                close()
            }
        }.build()
    }

    val TabDictionary: ImageVector by lazy {
        ImageVector.Builder(
            name = "TabDictionary",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Magnifying glass circle
                moveTo(11f, 4f)
                arcTo(7f, 7f, 0f, true, true, 10.99f, 4f)
                close()
                moveTo(20f, 20f)
                lineTo(16.1f, 16.1f)
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "Settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 9f)
                arcTo(3f, 3f, 0f, true, true, 11.99f, 9f)
                close()
                moveTo(19.4f, 15f)
                lineTo(20.9f, 16.2f)
                lineTo(19.1f, 19.3f)
                lineTo(17.2f, 18.6f)
                lineTo(15.6f, 19.5f)
                lineTo(15.2f, 21.5f)
                horizontalLineTo(11.6f)
                lineTo(11.2f, 19.5f)
                lineTo(9.6f, 18.6f)
                lineTo(7.7f, 19.3f)
                lineTo(5.9f, 16.2f)
                lineTo(7.4f, 15f)
                verticalLineTo(13f)
                lineTo(5.9f, 11.8f)
                lineTo(7.7f, 8.7f)
                lineTo(9.6f, 9.4f)
                lineTo(11.2f, 8.5f)
                lineTo(11.6f, 6.5f)
                horizontalLineTo(15.2f)
                lineTo(15.6f, 8.5f)
                lineTo(17.2f, 9.4f)
                lineTo(19.1f, 8.7f)
                lineTo(20.9f, 11.8f)
                lineTo(19.4f, 13f)
                close()
            }
        }.build()
    }

    val Add: ImageVector by lazy {
        ImageVector.Builder(
            name = "Add",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder(
            name = "Close",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }.build()
    }

    val ChevronBack: ImageVector by lazy {
        ImageVector.Builder(
            name = "ChevronBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Right-pointing chevron for RTL "back"
                moveTo(9f, 6f)
                lineTo(15f, 12f)
                lineTo(9f, 18f)
            }
        }.build()
    }

    val Speaker: ImageVector by lazy {
        ImageVector.Builder(
            name = "Speaker",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(11f, 5f)
                lineTo(6f, 9f)
                horizontalLineTo(3f)
                verticalLineTo(15f)
                horizontalLineTo(6f)
                lineTo(11f, 19f)
                close()
                moveTo(15.5f, 8.5f)
                curveTo(16.8f, 9.8f, 16.8f, 14.2f, 15.5f, 15.5f)
                moveTo(18.5f, 6f)
                curveTo(21f, 8.5f, 21f, 15.5f, 18.5f, 18f)
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Lock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 11f)
                horizontalLineTo(18f)
                arcTo(2f, 2f, 0f, false, true, 20f, 13f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 18f, 21f)
                horizontalLineTo(6f)
                arcTo(2f, 2f, 0f, false, true, 4f, 19f)
                verticalLineTo(13f)
                arcTo(2f, 2f, 0f, false, true, 6f, 11f)
                close()
                moveTo(8f, 11f)
                verticalLineTo(8f)
                arcTo(4f, 4f, 0f, false, true, 16f, 8f)
                verticalLineTo(11f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder(
            name = "Check",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12.5f)
                lineTo(10f, 17.5f)
                lineTo(19f, 7f)
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
            ) {
                moveTo(8f, 6f)
                lineTo(18f, 12f)
                lineTo(8f, 18f)
                close()
            }
        }.build()
    }

    val Bolt: ImageVector by lazy {
        ImageVector.Builder(
            name = "Bolt",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13f, 2f)
                lineTo(4f, 13.5f)
                horizontalLineTo(11.5f)
                lineTo(10.5f, 22f)
                lineTo(20f, 10.5f)
                horizontalLineTo(12.5f)
                close()
            }
        }.build()
    }

    val Pencil: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pencil",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(16.5f, 3.5f)
                lineTo(20.5f, 7.5f)
                lineTo(8.5f, 19.5f)
                lineTo(4f, 20f)
                lineTo(4.5f, 15.5f)
                close()
            }
        }.build()
    }

    private fun outline(name: String, data: String) =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(
                pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(data).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round,
                strokeLineCap = StrokeCap.Round,
            )
        }.build()

    val Scan by lazy { outline("Scan", "M3 8V5Q3 3 5 3H8 M16 3H19Q21 3 21 5V8 M21 16V19Q21 21 19 21H16 M8 21H5Q3 21 3 19V16 M3 12H21") }
    val Sparkles by lazy { outline("Sparkles", "M10 4Q11 13 19 14Q11 15 10 22Q9 15 2 14Q9 13 10 4Z M18 2V8 M15 5H21") }
    val Trophy by lazy { outline("Trophy", "M6 3H18V9a6 6 0 0 1 -12 0Z M6 5H2Q2 11 7 11 M18 5H22Q22 11 17 11 M12 15V21 M7 21H17") }
    val Contrast by lazy { outline("Contrast", "M12 2a10 10 0 1 1 0 20a10 10 0 1 1 0 -20 M12 2V22 M15 6V18 M18 9V15") }
    val StreakFreeze by lazy { outline("StreakFreeze", "M12 3V21 M4.2 7.5L19.8 16.5 M4.2 16.5L19.8 7.5 M9 5.5L12 8L15 5.5 M9 18.5L12 16L15 18.5 M5 10.5L8.5 10L7 6.5 M19 13.5L15.5 14L17 17.5 M5 13.5L8.5 14L7 17.5 M19 10.5L15.5 10L17 6.5") }
    val RefillHeart by lazy { outline("RefillHeart", "M12 21L4 13C-2 6 7 0 12 6C17 0 26 6 20 13Z M8.8 11.7H15.2 M12 8.5V14.9") }
    val Shield by lazy { outline("Shield", "M12 2L20 5V11Q20 18 12 22Q4 18 4 11V5Z M8 11L11 14L16 9") }
    val Heart by lazy { outline("Heart", "M12 21L4 13C-2 6 7 0 12 6C17 0 26 6 20 13Z") }
    val Mail by lazy { outline("Mail", "M3 5H21V19H3Z M3 6L12 13L21 6") }
    val Profile by lazy { outline("Profile", "M16 7A4 4 0 1 1 8 7A4 4 0 1 1 16 7 M5 21V19Q5 14 12 14Q19 14 19 19V21") }
    val Bell by lazy { outline("Bell", "M4 17H20L18 14V9A6 6 0 0 0 6 9V14Z M10 20Q12 23 14 20") }
    val CloudOff by lazy { outline("CloudOff", "M3 3L21 21 M6 8A5 5 0 0 0 7 18H18 M9 5Q16 1 18 10Q23 10 22 16") }
    val Gamepad by lazy { outline("Gamepad", "M8 5H16Q20 5 21 12L22 17Q21 22 17 18L15 16H9L7 18Q3 22 2 17L3 12Q4 5 8 5Z M6 11H10 M8 9V13 M15 12H15.4 M18 10H18.4") }
    val Checklist by lazy { outline("Checklist", "M9 4H5V22H19V4H15 M9 2H15V6H9Z M8 12L11 15L16 10") }
    val Puzzle by lazy { outline("Puzzle", "M3 4H9A3 3 0 1 1 15 4H20V9A3 3 0 1 1 20 15V21H15A3 3 0 1 0 9 21H3V15A3 3 0 1 0 3 9Z") }
    val AudioLines by lazy { outline("AudioLines", "M2 10V14 M6 6V18 M10 3V21 M14 7V17 M18 5V19 M22 10V14") }
    val Timer by lazy { outline("Timer", "M10 2H14 M18 7L20 5 M12 9V14 M20 14A8 8 0 1 1 4 14A8 8 0 1 1 20 14Z") }
    val Link by lazy { outline("Link", "M9 15L15 9 M8 10L5 13A4.24 4.24 0 1 0 11 19L14 16 M10 8L13 5A4.24 4.24 0 1 1 19 11L16 14") }
    val Brain by lazy { outline("Brain", "M12 5C12 1 6 1 6 6Q2 7 4 12Q0 17 6 19C6 23 12 23 12 19V5C12 1 18 1 18 6Q22 7 20 12Q24 17 18 19C18 23 12 23 12 19 M6 6L8 8 M18 6L16 8 M4 12L7 13 M20 12L17 13 M12 14L9 17 M12 14L15 17") }
    val Repeat by lazy { outline("Repeat", "M3 11V9Q3 6 6 6H21L18 3 M21 6L18 9 M21 13V15Q21 18 18 18H3L6 21 M3 18L6 15") }
    val Trash by lazy { outline("Trash", "M3 6H21 M9 6V3H15V6 M5 6L6 21H18L19 6 M10 10V17 M14 10V17") }
    val Headphones by lazy { outline("Headphones", "M3 16v-4a9 9 0 0 1 18 0v4 M3 14h4v7H5a2 2 0 0 1 -2 -2z M21 14h-4v7h2a2 2 0 0 0 2 -2z") }
    val Microphone by lazy { outline("Microphone", "M9 5a3 3 0 0 1 6 0v7a3 3 0 0 1 -6 0z M5 11v1a7 7 0 0 0 14 0v-1 M12 19v3") }
    val Streak by lazy { outline("Streak", "M12 22C2 22 2 12 7 8Q7 11 10 12Q8 7 13 2C13 8 20 9 20 15Q20 21 12 22Z") }
    val Layers by lazy { outline("Layers", "M2 7L12 2L22 7L12 12Z M2 12L12 17L22 12 M2 17L12 22L22 17") }
    val Backpack by lazy { outline("Backpack", "M9 5V4Q9 2 11 2H13Q15 2 15 4V5 M4 11Q4 5 10 5H14Q20 5 20 11V20Q20 22 18 22H6Q4 22 4 20Z M8 22V15H16V22 M10 10H14") }
    val Adjust by lazy { outline("Adjust", "M3 7H6 M10 7H21 M3 17H14 M18 17H21 M6 7a2 2 0 1 0 4 0a2 2 0 1 0 -4 0 M14 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0") }
    val Bookmark by lazy { outline("Bookmark", "M5 5Q5 3 7 3H17Q19 3 19 5V22L12 17L5 22Z") }
    val Next by lazy { outline("Next", "M15 5L8 12L15 19") }
    val Path by lazy { outline("Path", "M6 4H16a4 4 0 0 1 0 8H8a4 4 0 0 0 0 8H18 M3 4a2 2 0 1 0 4 0a2 2 0 1 0 -4 0 M17 20a2 2 0 1 0 4 0a2 2 0 1 0 -4 0") }
    val Shelves by lazy { outline("Shelves", "M4 3V21 M9 3V21 M14 3L21 20 M12 9V21") }
    val Lexicon by lazy { outline("Lexicon", "M20 3H6Q4 3 4 5V19Q4 17 6 17H20Z M4 19Q4 21 6 21H20 M9 13L12 7L15 13 M10 11H14") }
    val Chat by lazy { outline("Chat", "M3 3H17V14H8L3 18Z M10 17H16L21 21V8H20") }
    val Camera by lazy { outline("Camera", "M3 5H16V19H3Z M16 10L22 7V17L16 14") }
    val Spelling by lazy { outline("Spelling", "M3 17L9 3L15 17 M5 12H13 M12 19L15 22L22 15") }
    val Checked by lazy { outline("Checked", "M22 12a10 10 0 1 1 -20 0a10 10 0 1 1 20 0 M8 12L11 15L16 9") }
    val History by lazy { outline("History", "M3 5V10H8 M3 10a9 9 0 1 1 1 7 M12 7V12L16 14") }
    val ArrowLeft by lazy { outline("ArrowLeft", "M21 12H3 M11 4L3 12L11 20") }
    val Notebook by lazy { outline("Notebook", "M18 15V21H5V3H13 M2 7H7 M2 12H7 M2 17H7 M11 11L19 3L22 6L14 14L10 15Z") }
    val FileText by lazy { outline("FileText", "M5 2H14L20 8V22H5Z M14 2V8H20 M9 12H16 M9 16H16 M9 8H10") }
    val CivicBuilding by lazy { outline("CivicBuilding", "M2 8L12 3L22 8H2 M4 20H20 M7 10V18 M12 10V18 M17 10V18") }
    val Stethoscope by lazy { outline("Stethoscope", "M4 3V9a4 4 0 0 0 8 0V3 M8 13V16a4 4 0 0 0 8 0V13 M19 10a2 2 0 1 0-4 0a2 2 0 1 0 4 0Z") }
    val Briefcase by lazy { outline("Briefcase", "M3 7H21V20H3Z M8 7V4H16V7 M3 12H21 M10 12V15H14V12") }
    val CreditCard by lazy { outline("CreditCard", "M3 5H21V19H3Z M3 9H21 M6 15H10") }
    val More by lazy { outline("More", "M4 12h0.5 M12 12h0.5 M20 12h0.5") }
    val ArrowRight by lazy { outline("ArrowRight", "M3 12H21 M13 4L21 12L13 20") }
    val Folder by lazy { outline("Folder", "M3 19V5Q3 3 5 3H10L13 6H19Q21 6 21 8V10 M3 20L6 10H22L19 20Z") }
    val Medal by lazy { outline("Medal", "M19 9a7 7 0 1 1 -14 0a7 7 0 1 1 14 0 M8 15L7 22L12 19L17 22L16 15") }
}
