package com.bitrice.sumapo.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// HTML モックの SVG（viewBox 0 0 24 24）を ImageVector にしたもの。
// 単色アイコンは黒で描き、Icon の tint で色を付ける。
object SumapoIcons {

    // アプリ選択用のカラーアイコン
    val Design = icon {
        addPath(pathData = addPathNodes(roundRect(2f, 2f, 20f, 20f, 5f)), fill = SolidColor(Color(0xFF2563EB)))
        addPath(pathData = addPathNodes(circle(8f, 8f, 3f)), fill = SolidColor(Color(0xFF93D9FF)))
        addPath(pathData = addPathNodes("M5,18L14,7L19,18Z"), fill = SolidColor(Color.White))
    }

    val Presentation = icon {
        addPath(pathData = addPathNodes("M11,15h2v3l5,3H6l5,-3Z"), fill = SolidColor(Color(0xFF475569)))
        addPath(pathData = addPathNodes(roundRect(1f, 3f, 22f, 14f, 2f)), fill = SolidColor(Color(0xFFB83D40)))
        addPath(pathData = addPathNodes("M6,14v-4h3v4ZM11,14V6h3v8ZM16,14V8h3v6Z"), fill = SolidColor(Color.White))
    }

    val SlideDeck = icon {
        addPath(pathData = addPathNodes(roundRect(1f, 7f, 18f, 14f, 2f)), fill = SolidColor(Color(0xFFBD8500)))
        addPath(pathData = addPathNodes(roundRect(5f, 3f, 18f, 14f, 2f)), fill = SolidColor(Color(0xFFFFCD24)))
        addPath(pathData = addPathNodes("M8,7h12v2H8ZM8,11h8v2H8Z"), fill = SolidColor(Color(0xFF674800)))
    }

    val Desktop = icon {
        addPath(
            pathData = addPathNodes(
                "M3,3h18a2,2 0,0 1,2 2v12a2,2 0,0 1,-2 2h-7v1h3v2H7v-2h3v-1H3" +
                    "a2,2 0,0 1,-2 -2V5a2,2 0,0 1,2 -2Z",
            ),
            fill = SolidColor(Color.White),
        )
        addPath(pathData = addPathNodes("M3,5h18v11H3Z"), fill = SolidColor(Color(0xFF64748B)))
        addPath(pathData = addPathNodes("M3,16L21,7v9Z"), fill = SolidColor(Color(0xFFE2E8F0)))
    }

    // 下部タブ
    val Cursor = filled("M5.5 2.8l13.6 7.4c.6.3.5 1.2-.2 1.4l-5.4 1.5-3 4.9c-.4.6-1.3.5-1.5-.2L4.3 3.9c-.2-.8.5-1.4 1.2-1.1z")
    val Screen = filled(roundRect(2f, 3.5f, 20f, 13.5f, 2.5f) + roundRect(7f, 19f, 10f, 2.2f, 1.1f))

    val Slides = stroked("M3 8v11h14M7 5h14v11H7zM10 9h8M10 12h5", 2f)

    // 針の部分は塗りを抜いて，背景色が透けるようにする
    val Timer = filled(
        roundRect(9f, 1.5f, 6f, 2.6f, 1.3f) +
            circle(12f, 13.5f, 8.5f) +
            roundRect(10.9f, 7.9f, 2.2f, 7.2f, 1.1f),
        fillType = PathFillType.EvenOdd,
    )
    val Sparkle = filled(
        "M10.5 3l1.9 5.6 5.6 1.9-5.6 1.9-1.9 5.6-1.9-5.6L3 10.5l5.6-1.9z" +
            "M18.5 14.5l.9 2.6 2.6.9-2.6.9-.9 2.6-.9-2.6-2.6-.9 2.6-.9z",
    )

    // タッチパッド。区切り線（左右クリックの境目）は塗りを抜いて背景色を透かす
    val Touchpad = filled(
        roundRect(2.5f, 4f, 19f, 16f, 3.5f) +
            roundRect(2.5f, 13.6f, 19f, 1.8f, 0.9f) +
            roundRect(11.1f, 15.4f, 1.8f, 4.6f, 0.9f),
        fillType = PathFillType.EvenOdd,
    )

    // 切り替え（⇆）
    val Swap = stroked("M7 7h13M16 3l4 4-4 4M17 17H4M8 13l-4 4 4 4", 2.2f)

    // 上部バー
    val Laptop = filled(roundRect(4f, 4.5f, 16f, 11f, 2f) + roundRect(1.5f, 17.5f, 21f, 2.2f, 1.1f))
    val More = filled(circle(5f, 12f, 2f) + circle(12f, 12f, 2f) + circle(19f, 12f, 2f))
    val ChevronDown = stroked("M6 9l6 6 6-6", width = 2.8f)
    val Check = stroked("M5 12l5 5 9-10", width = 2.8f)
    val Pencil = stroked("M4 20h4L19 9l-4-4L4 16z M13.5 6.5l4 4", width = 2.2f)

    // ストップウォッチ
    val Play = filled("M7 4.5v15l12-7.5z")
    val Pause = filled(roundRect(6f, 5f, 4f, 14f, 1f) + roundRect(14f, 5f, 4f, 14f, 1f))
    val Stop = filled(roundRect(5f, 5f, 14f, 14f, 2.5f))
    val Reset = stroked("M4 12a8 8 0 1 0 2.4-5.7M4 4v4.5h4.5", 2.4f)

    // メモ編集
    val Undo = stroked("M9 4L3 10L9 16M3 10H14C18 10 21 13 21 18V19", 2.2f)
    val Redo = stroked("M15 4L21 10L15 16M21 10H10C6 10 3 13 3 18V19", 2.2f)
    val PageHeading = stroked("M10 4L7 20M17 4L14 20M4 9H21M3 15H20", 2.2f)
    val Subheading = stroked(
        "M6 6L4 18M10 6L8 18M2 10H11M1 14H10M16 6L14 18M20 6L18 18M14 10H23M13 14H22", 1.7f,
    )
    val BulletList = stroked("M4 6h.2M4 12h.2M4 18h.2M9 6H21M9 12H21M9 18H21", 2.5f)
    private val keyboard = roundRect(2f, 3f, 20f, 12f, 2f) +
        "M6 7h.1M10 7h.1M14 7h.1M18 7h.1M8 11h8"
    val HideKeyboard = stroked(keyboard + "M9 18l3 3 3-3", 1.9f)
    val ShowKeyboard = stroked(keyboard + "M9 21l3-3 3 3", 1.9f)

    // ページ送り
    val ChevronLeft = stroked("M15 6l-6 6 6 6", width = 2.6f)
    val ChevronRight = stroked("M9 6l6 6-6 6", width = 2.6f)
}

private fun icon(block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun filled(pathData: String, fillType: PathFillType = PathFillType.NonZero) = icon {
    addPath(
        pathData = addPathNodes(pathData),
        pathFillType = fillType,
        fill = SolidColor(Color.Black),
    )
}

private fun stroked(pathData: String, width: Float) = icon {
    addPath(
        pathData = addPathNodes(pathData),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

// SVG の <rect rx> をパス文字列にする
private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float): String {
    val iw = w - 2 * r
    val ih = h - 2 * r
    return "M${x + r},${y}h${iw}a$r,$r 0 0 1 $r,${r}v${ih}a$r,$r 0 0 1 ${-r},${r}" +
        "h${-iw}a$r,$r 0 0 1 ${-r},${-r}v${-ih}a$r,$r 0 0 1 $r,${-r}z"
}

// SVG の <circle> をパス文字列にする
private fun circle(cx: Float, cy: Float, r: Float): String =
    "M${cx - r},${cy}a$r,$r 0 1 0 ${2 * r},0a$r,$r 0 1 0 ${-2 * r},0z"
