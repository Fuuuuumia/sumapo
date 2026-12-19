package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.unit.dp

private val BarToFirstRow = 18.dp

internal data class SlideSelection(val tab: PresenterTab? = null, val item: Int? = null)

// 指が (x, y) に動いたあとの選択。y は下部バーの上端が 0 で，上に行くほどマイナスになる
internal fun SlideSelection.moveTo(
    x: Float,
    y: Float,
    barWidth: Float,
    // 画面に並んでいる順のタブ（ソフトごとに違う）
    tabs: List<PresenterTab>,
    firstRow: Float,
    rowHeight: Float,
    disabled: Set<PresenterTab>,
    itemCount: (PresenterTab) -> Int,
): SlideSelection {
    // バーの中：横の位置でタブを選ぶ。使えないタブとカーソルは飛ばす
    if (y >= 0f) {
        val touched = tabs[(x / barWidth * tabs.size).toInt().coerceIn(tabs.indices)]
        val usable = touched.opensPanel && touched !in disabled
        return SlideSelection(tab = if (usable) touched else tab)
    }
    // バーより上：タブは固定して，縦の位置で行を選ぶ
    if (tab == null) return this
    return copy(item = rowAt(-y - firstRow, rowHeight, itemCount(tab), current = item))
}

// 一番下の行の下端から distance だけ上にある行
private fun rowAt(distance: Float, rowHeight: Float, count: Int, current: Int?): Int? {
    // 境目で指が震えても何度も振動しないように，今の行は上下に少し広げて判定する
    if (current != null) {
        val slack = rowHeight * 0.15f
        val bottom = current * rowHeight
        if (distance in (bottom - slack)..(bottom + rowHeight + slack)) return current
    }
    if (distance < 0f || count == 0) return null
    return (distance / rowHeight).toInt().coerceAtMost(count - 1)
}

// 下部バーから始まるスライドを検出する。動かさずに離したとき（タップ）は何もしない
internal suspend fun PointerInputScope.detectTabSlide(
    tabs: () -> List<PresenterTab>,
    disabled: () -> Set<PresenterTab>,
    itemCount: (PresenterTab) -> Int,
    onStep: () -> Unit,
    onSlide: (PresenterTab, Int?) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
) = awaitEachGesture {
    fun SlideSelection.moveTo(position: Offset) = moveTo(
        x = position.x,
        y = position.y,
        barWidth = size.width.toFloat(),
        tabs = tabs(),
        firstRow = BarToFirstRow.toPx(),
        rowHeight = PanelRowHeight.toPx(),
        disabled = disabled(),
        itemCount = itemCount,
    )

    // Initial で受け取ると，タブの clickable より先に処理できる
    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
    var selection = SlideSelection().moveTo(down.position)
    var sliding = false
    var ended = false
    try {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.find { it.id == down.id } ?: break
            // OS に操作を取り消されたときは，消費済みの「離した」が届く
            if (change.isConsumed) break

            if (!sliding) {
                // 動かさずに離したらタップ。タブの clickable に任せる
                if (!change.pressed) break
                val moved = (change.position - down.position).getDistance()
                if (moved <= viewConfiguration.touchSlop) continue
                sliding = true
                // 触れたタブを開く（まだ1つも動いていないので振動させない）
                selection.tab?.let { onSlide(it, null) }
            }

            // 消費すると，タブの clickable がタップとして反応しなくなる
            event.changes.forEach { it.consume() }
            if (!change.pressed) {
                ended = true
                onEnd()
                break
            }

            val next = selection.moveTo(change.position)
            if (next == selection) continue
            // 選択肢からバーに戻っただけのときは振動させない
            if (next.item != null || next.tab != selection.tab) onStep()
            selection = next
            next.tab?.let { onSlide(it, next.item) }
        }
    } finally {
        if (sliding && !ended) onCancel()
    }
}
