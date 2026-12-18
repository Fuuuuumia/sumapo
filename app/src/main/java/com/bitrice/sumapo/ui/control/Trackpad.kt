package com.bitrice.sumapo.ui.control

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun Trackpad(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    onMouseMove: (Int, Int) -> Unit = { _, _ -> },
    onWheel: (Int, Int, Boolean) -> Unit = { _, _, _ -> }
) {
    val click by rememberUpdatedState(onClick)
    val rightClick by rememberUpdatedState(onRightClick)
    val move by rememberUpdatedState(onMouseMove)
    val wheel by rememberUpdatedState(onWheel)
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val gesture = PadGesture(viewConfiguration.touchSlop, density)
                    val origins = mutableMapOf(down.id to down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.any { it.isConsumed }) break
                        val fingers = event.changes.count { it.pressed }
                        if (gesture.canTap || gesture.canRightTap) {
                            for (change in event.changes) {
                                if (change.pressed && !change.previousPressed) {
                                    origins[change.id] = change.position
                                }
                                val start = origins[change.id] ?: continue
                                if ((change.position - start).getDistance() > viewConfiguration.touchSlop) {
                                    gesture.cancelTap()
                                }
                            }
                        }
                        if (fingers == 0) {
                            val elapsed = event.changes.first().uptimeMillis - down.uptimeMillis
                            if (event.changes.all { it.changedToUp() } &&
                                elapsed < viewConfiguration.longPressTimeoutMillis
                            ) {
                                when {
                                    gesture.canTap -> click()
                                    gesture.canRightTap -> rightClick()
                                }
                            }
                            event.changes.forEach { it.consume() }
                            break
                        }
                        val pan = event.calculatePan()
                        val spanChange = if (fingers == 2) {
                            2 * (event.calculateCentroidSize(true) - event.calculateCentroidSize(false))
                        } else 0f
                        gesture.update(fingers, pan.x, pan.y, spanChange, move, wheel)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        ) {
            Text("トラックパッド", style = MaterialTheme.typography.labelLarge)
        }
    }
}

internal class PadGesture(
    private val slop: Float,
    density: Float
) {
    private val moveThreshold = minOf(slop, 2f * density)
    private val scrollStep = 12f * density
    private val zoomStep = 24f * density

    // Kurza (Patrik Florek, MIT) と同じく、画面上の移動量(px)を1.5倍する。
    // https://github.com/patrikflorek/Kurza
    private val sensitivity = 1.5f

    private enum class Mode { TAP, MOVE, TWO, RELEASING, SCROLL, ZOOM, DONE }

    private var mode = Mode.TAP
    private var x = 0f
    private var y = 0f
    private var span = 0f
    private var tapCancelled = false
    val canTap get() = !tapCancelled && mode == Mode.TAP
    val canRightTap get() = !tapCancelled && (mode == Mode.TWO || mode == Mode.RELEASING)

    fun cancelTap() {
        tapCancelled = true
    }

    fun update(
        fingers: Int, dx: Float, dy: Float, spanChange: Float,
        move: (Int, Int) -> Unit, wheel: (Int, Int, Boolean) -> Unit
    ) {
        if (mode == Mode.DONE) return
        // 2本指タップは最後の指が離れるまで待つ。指を置き直したら無効。
        if (fingers == 1 && (mode == Mode.TWO || mode == Mode.RELEASING)) {
            mode = Mode.RELEASING
            return
        }
        if (mode == Mode.RELEASING || fingers > 2 || (fingers == 1 && mode != Mode.TAP && mode != Mode.MOVE)) {
            mode = Mode.DONE
            return
        }
        if (fingers == 1) {
            x += dx * sensitivity
            y += dy * sensitivity
            if (mode == Mode.TAP) {
                val distance = hypot(x, y)
                val threshold = moveThreshold * sensitivity
                if (distance <= threshold) return
                // タップ判定中に保留した距離を一度に送らず、境界を超えた分から動かす。
                val fraction = (distance - threshold) / distance
                x *= fraction
                y *= fraction
                mode = Mode.MOVE
            }
            // 符号付きの端数を残し、反転した直後も最寄りの座標に追従する。
            val mx = x.roundToInt()
            val my = y.roundToInt()
            x -= mx
            y -= my
            if (mx != 0 || my != 0) move(mx, my)
            return
        }

        // 2本目が触れた位置を基準にし、操作中は種類を固定する。
        if (mode == Mode.TAP || mode == Mode.MOVE) {
            if (mode == Mode.MOVE) cancelTap()
            mode = Mode.TWO
            x = 0f
            y = 0f
            return
        }
        x += dx
        y += dy
        span += spanChange
        if (mode == Mode.TWO) {
            val travel = hypot(x, y)
            if (maxOf(travel, abs(span)) <= slop) return
            mode = if (abs(span) > travel) Mode.ZOOM else Mode.SCROLL
        }
        if (mode == Mode.ZOOM) {
            val steps = (span / zoomStep).toInt()
            span -= steps * zoomStep
            if (steps != 0) wheel(0, steps, true)
        } else {
            // 指と同じ向きにコンテンツを動かす。端数は次のイベントに持ち越す。
            val horizontal = (-x / scrollStep).toInt()
            val vertical = (y / scrollStep).toInt()
            x += horizontal * scrollStep
            y -= vertical * scrollStep
            if (horizontal != 0 || vertical != 0) wheel(horizontal, vertical, false)
        }
    }
}
