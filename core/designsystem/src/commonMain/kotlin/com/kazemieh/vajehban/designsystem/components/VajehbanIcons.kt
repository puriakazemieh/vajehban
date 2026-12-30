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
}
