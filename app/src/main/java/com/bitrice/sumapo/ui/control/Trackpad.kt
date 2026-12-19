package com.bitrice.sumapo.ui.control

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun Trackpad(
    modifier: Modifier = Modifier,
    settings: PadSettings = PadSettings(),
    enabled: Boolean = true,
    onClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    onMouseMove: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    onWheel: (Int, Int, Boolean) -> Unit = { _, _, _ -> }
) {
    val click by rememberUpdatedState(onClick)
    val rightClick by rememberUpdatedState(onRightClick)
    val move by rememberUpdatedState(onMouseMove)
    val wheel by rememberUpdatedState(onWheel)
    val view = LocalView.current
    fun feedback() {
        if (settings.haptics) view.performPadClickFeedback()
    }

    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .glass(shape = shape, fill = SumapoColors.White04)
            .clip(shape)
            .semantics { contentDescription = "トラックパッド" }
            .pointerInput(settings, enabled) {
                if (!enabled) return@pointerInput
                handlePad(
                    settings = settings,
                    click = { click() },
                    rightClick = { rightClick() },
                    move = { x, y, held -> move(x, y, held) },
                    wheel = { h, v, zoom -> wheel(h, v, zoom) },
                    feedback = ::feedback,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(28.dp)) {
            for (x in -1..1) for (y in -1..1) {
                drawCircle(
                    SumapoColors.White25,
                    radius = 1.5.dp.toPx(),
                    center = center + Offset(x * 8.dp.toPx(), y * 8.dp.toPx()),
                )
            }
        }
    }
}

internal fun View.performPadClickFeedback() {
    if (!performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)) {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.handlePad(
    settings: PadSettings,
    click: () -> Unit,
    rightClick: () -> Unit,
    move: (Int, Int, Boolean) -> Unit,
    wheel: (Int, Int, Boolean) -> Unit,
    feedback: () -> Unit
) = coroutineScope {
    var inertia: Job? = null
    var lastTap: Long? = null
    var lastPosition = Offset.Zero
    awaitEachGesture {
        val down = awaitFirstDown()
        inertia?.cancel()
        down.consume()
        val config = viewConfiguration
        val doubleTap = lastTap?.let {
            down.uptimeMillis - it in config.doubleTapMinTimeMillis..config.doubleTapTimeoutMillis &&
                (down.position - lastPosition).getDistance() <= config.touchSlop * 3
        } == true
        lastTap = null
        val pad = PadGesture(config.touchSlop, density, settings, doubleTap)
        val origins = mutableMapOf(down.id to down.position)
        var previousTime = down.uptimeMillis
        var pressed = false
        var lifted = false
        var flingOnRelease = false
        var twoFingerTime = down.uptimeMillis
        val pointerMove: (Int, Int) -> Unit = { dx, dy ->
            if (pad.dragging && !pressed) {
                pressed = true
                move(0, 0, true)
                feedback()
            }
            move(dx, dy, pressed)
        }
        try {
            while (true) {
                val event = awaitPointerEvent()
                val changes = event.changes
                if (changes.any { it.isConsumed }) break
                val now = changes.first().uptimeMillis
                val elapsed = now - down.uptimeMillis
                val fingers = changes.count { it.pressed }
                if (pressed && fingers != 1 || fingers > 2 || lifted && fingers == 2) break
                if (changes.any { !it.pressed }) lifted = true
                var opposite = false
                if (pad.canTap || pad.canRightTap || fingers == 2 && !pad.scrolling) {
                    for (change in changes) {
                        if (change.pressed && !change.previousPressed) {
                            // 2本目が触れた時点を両指の基準にする。
                            for (point in changes) origins[point.id] = point.position
                        }
                        val start = origins[change.id] ?: continue
                        if ((change.position - start).getDistance() > config.touchSlop) pad.cancelTap()
                    }
                    if (fingers == 2) {
                        val a = changes[0].position - (origins[changes[0].id] ?: break)
                        val b = changes[1].position - (origins[changes[1].id] ?: break)
                        opposite = a.x * b.x + a.y * b.y < 0f
                    }
                }
                if (fingers == 0) {
                    if (!changes.all { it.changedToUp() }) break
                    if (origins.size == 1) {
                        pad.update(1, 0f, 0f, 0f, pointerMove, wheel)
                    }
                    if (elapsed < config.longPressTimeoutMillis) {
                        when {
                            pad.canTap -> {
                                click()
                                feedback()
                                lastTap = now
                                lastPosition = down.position
                            }
                            pad.canRightTap -> {
                                rightClick()
                                feedback()
                            }
                        }
                    }
                    flingOnRelease = pad.scrolling && now - twoFingerTime < 80
                    changes.forEach { it.consume() }
                    break
                }
                if (pad.scrolling && fingers == 1) {
                    changes.forEach { it.consume() }
                    continue
                }
                if (fingers == 2) twoFingerTime = now
                val pan = event.calculatePan()
                val span = if (fingers == 2) {
                    2 * (event.calculateCentroidSize(true) - event.calculateCentroidSize(false))
                } else 0f
                pad.update(fingers, pan.x, pan.y, span, pointerMove, wheel,
                    now - previousTime, elapsed, opposite)
                previousTime = now
                changes.forEach { it.consume() }
            }
            if (flingOnRelease) {
                inertia = launch {
                    var last = withFrameNanos { it }
                    while (true) {
                        val frame = withFrameNanos { it }
                        val ms = (frame - last) / 1_000_000f
                        if (ms > 80 || !pad.fling(ms, wheel)) break
                        last = frame
                    }
                }
            }
        } finally {
            if (pressed) move(0, 0, false)
        }
    }
}
