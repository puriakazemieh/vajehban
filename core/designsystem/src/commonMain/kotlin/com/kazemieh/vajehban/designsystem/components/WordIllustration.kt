package com.kazemieh.vajehban.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.DrawableResource

fun vocabularyScene(term: String): DrawableResource? = when (term.trim().lowercase()) {
    "zug", "fahren", "bahnhof", "hauptbahnhof", "bahn", "gleis", "bahnsteig" -> Res.drawable.vb_scene_05
    "wohnung", "wohnen", "stadt", "kino", "tag", "gehen", "berlin", "straße" -> Res.drawable.vb_scene_01
    "freund", "tee", "essen", "trinken", "kaffee", "café", "restaurant" -> Res.drawable.vb_scene_03
    "see", "wasser", "insel", "boot", "segeln" -> Res.drawable.vb_scene_02
    "reise", "reisen" -> Res.drawable.vb_scene_04
    "fuchs", "lesen" -> Res.drawable.vb_scene_06
    "arbeit", "brief", "schreiben", "schreibtisch" -> Res.drawable.vb_scene_07
    "schön", "berg", "wandern" -> Res.drawable.vb_scene_08
    "nacht", "abend", "mond" -> Res.drawable.vb_scene_09
    "rathaus", "behörde" -> Res.drawable.vb_scene_10
    "sprechen", "lernen", "bibliothek", "lehrer", "lehrerin", "unterricht", "schule" -> Res.drawable.vb_scene_11
    else -> null
}

/** One visual cue per item. The answer is never exposed as an image label. */
@Composable
fun WordIllustration(term: String, height: Dp, example: String? = null) {
    val scene = vocabularyScene(term)
    if (scene != null) {
        SceneImage(scene, height)
        return
    }
    val word = term.trim().lowercase().let { if (it == "zeit") "uhr" else it }
    if (word !in setOf("haus", "apfel", "hund", "sonne", "buch", "auto", "regen", "brot", "uhr")) {
        val context = androidx.compose.runtime.remember(example) {
            example?.splitToSequence(' ', '.', ',', '!', '?', ':', ';', '\n')
                ?.firstNotNullOfOrNull(::vocabularyScene)
        }
        if (context != null) SceneImage(context, height)
        return
    }
    val c = VajehbanTheme.colors
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val factor = minOf(size.width / 180f, size.height / 140f)
        withTransform({
            translate(center.x - 90f * factor, center.y - 70f * factor)
            scale(factor, factor, Offset.Zero)
        }) {
            fun disk(x: Int, y: Int, r: Int, color: Color) =
                drawCircle(color, r.toFloat(), Offset(x.toFloat(), y.toFloat()))
            fun line(x: Int, y: Int, u: Int, v: Int, color: Color, width: Float = 5f) =
                drawLine(color, Offset(x.toFloat(), y.toFloat()), Offset(u.toFloat(), v.toFloat()), width, StrokeCap.Round)
            fun pill(x: Int, y: Int, w: Int, h: Int, r: Int, color: Color) =
                drawRoundRect(color, Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()), CornerRadius(r.toFloat()))
            drawOval(c.brand.copy(alpha = .13f), Offset(32f, 117f), Size(116f, 14f))
            when (word) {
                "haus" -> {
                    pill(41, 49, 98, 74, 5, c.brand)
                    pill(114, 17, 14, 37, 2, c.ink)
                    drawPath(androidx.compose.ui.graphics.Path().apply {
                        moveTo(25f, 56f)
                        lineTo(90f, 9f)
                        lineTo(155f, 56f)
                        close()
                    }, c.pink)
                    pill(78, 77, 24, 46, 4, c.ink)
                    disk(96, 100, 2, c.surface)
                    for (x in listOf(51, 111)) {
                        pill(x, 71, 18, 23, 2, c.surface)
                        line(x, 82, x + 18, 82, c.brand, 2f)
                        line(x + 9, 71, x + 9, 94, c.brand, 2f)
                    }
                }
                "apfel" -> {
                    line(90, 50, 80, 14, c.ink)
                    line(96, 30, 118, 17, c.success, 13f)
                    disk(71, 72, 38, c.pink)
                    disk(109, 72, 38, c.pink)
                    disk(76, 94, 29, c.pink)
                    disk(104, 94, 29, c.pink)
                    line(55, 62, 64, 53, c.rose, 8f)
                }
                "hund" -> {
                    disk(90, 69, 53, c.orange)
                    line(49, 35, 28, 69, c.ink, 30f)
                    line(131, 35, 152, 69, c.ink, 30f)
                    for (x in listOf(68, 112)) {
                        disk(x, 60, 7, c.ink)
                        disk(x + 2, 58, 2, c.surface)
                    }
                    pill(82, 97, 16, 29, 8, c.pink)
                    disk(76, 90, 20, c.amber)
                    disk(104, 90, 20, c.amber)
                    pill(78, 74, 24, 15, 8, c.ink)
                }
                "sonne" -> {
                    repeat(12) { i ->
                        withTransform({ rotate(i * 30f, Offset(90f, 66f)) }) {
                            line(90, 6, 90, 20, c.orange, 7f)
                        }
                    }
                    disk(90, 66, 36, c.orange)
                    disk(80, 54, 10, c.amber)
                }
                "buch" -> {
                    pill(39, 15, 102, 110, 10, c.brand)
                    pill(45, 98, 98, 20, 8, c.surface)
                    line(57, 22, 57, 92, c.lavender, 3f)
                    line(74, 39, 122, 39, c.inverse)
                    line(74, 52, 108, 52, c.inverse)
                    pill(106, 107, 15, 24, 2, c.orange)
                }
                "auto" -> {
                    pill(39, 29, 104, 67, 26, c.brand)
                    pill(49, 38, 84, 44, 17, c.surface)
                    line(91, 35, 91, 78, c.brand, 8f)
                    pill(10, 66, 160, 42, 17, c.primary)
                    pill(150, 73, 16, 10, 5, c.orange)
                    for (x in listOf(47, 133)) {
                        disk(x, 105, 19, c.ink)
                        disk(x, 105, 9, c.surface)
                    }
                }
                "regen" -> {
                    for (x in 44..140 step 22) line(x, 87, x - 9, 109, c.brand, 7f)
                    disk(89, 43, 33, c.ink)
                    disk(54, 53, 23, c.ink)
                    disk(125, 50, 26, c.ink)
                    pill(51, 42, 73, 34, 4, c.ink)
                }
                "brot" -> {
                    pill(15, 40, 148, 68, 34, c.orange)
                    for (x in 62..128 step 33) line(x, 46, x - 13, 70, c.amber, 10f)
                }
                "uhr" -> {
                    disk(90, 68, 57, c.brand)
                    disk(90, 68, 49, c.surface)
                    repeat(12) { i ->
                        withTransform({ rotate(i * 30f, Offset(90f, 68f)) }) {
                            line(90, 25, 90, 29, c.ink, 3f)
                        }
                    }
                    line(90, 68, 67, 55, c.ink, 6f)
                    line(90, 68, 119, 46, c.ink)
                    disk(90, 68, 6, c.pink)
                }
            }
        }
    }
}
