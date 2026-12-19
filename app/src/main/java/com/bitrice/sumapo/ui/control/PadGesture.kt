package com.bitrice.sumapo.ui.control

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot

internal data class PadSettings(
    val sensitivity: Float = 1f,
    val natural: Boolean = true,
    val haptics: Boolean = true
)

internal class PadGesture(
    private val slop: Float,
    private val density: Float,
    private val settings: PadSettings = PadSettings(),
    private val doubleTap: Boolean = false
) {
    private enum class Mode { TAP, MOVE, TWO, RELEASING, HORIZONTAL, VERTICAL, ZOOM, DONE }

    private var mode = Mode.TAP
    private var x = 0f
    private var y = 0f
    private var span = 0f
    private var tapCancelled = false
    private var velocity = 0f
    private var scrollSent = false
    private val scrollStep = 12f * density
    private val zoomStep = 24f * density
    val canTap get() = !tapCancelled && mode == Mode.TAP
    val canRightTap get() = !tapCancelled && (mode == Mode.TWO || mode == Mode.RELEASING)
    val dragging get() = doubleTap && mode == Mode.MOVE
    val scrolling get() = mode == Mode.HORIZONTAL || mode == Mode.VERTICAL

    fun cancelTap() {
        tapCancelled = true
    }

    fun update(
        fingers: Int, dx: Float, dy: Float, spanChange: Float,
        move: (Int, Int) -> Unit, wheel: (Int, Int, Boolean) -> Unit,
        elapsedMs: Long = 0, sinceDownMs: Long = Long.MAX_VALUE,
        opposite: Boolean = true
    ) {
        if (mode == Mode.DONE) return
        if (fingers == 1 && (mode == Mode.TWO || mode == Mode.RELEASING)) {
            mode = Mode.RELEASING
            return
        }
        if (fingers > 2 || mode == Mode.RELEASING || dragging && fingers != 1) {
            mode = Mode.DONE
            return
        }
        if (fingers == 1) {
            if (mode != Mode.TAP && mode != Mode.MOVE) {
                mode = Mode.DONE
                return
            }
            val speed = if (elapsedMs > 0) hypot(dx, dy) / density / elapsedMs else 0f
            val gain = (1.5f + (speed - 0.35f).coerceIn(0f, 1.5f)) * settings.sensitivity
            if (mode == Mode.TAP) {
                x += dx
                y += dy
                // 2本目が触れるまでのわずかな時間は移動を保留する。
                if (sinceDownMs < 45 || hypot(x, y) <= minOf(slop, 2f * density)) return
                mode = Mode.MOVE
                x *= gain
                y *= gain
            } else {
                x += dx * gain
                y += dy * gain
            }
            val mx = x.toInt()
            val my = y.toInt()
            x -= mx
            y -= my
            if (mx != 0 || my != 0) move(mx, my)
            return
        }

        if (mode == Mode.TAP || mode == Mode.MOVE) {
            if (mode == Mode.MOVE) cancelTap()
            mode = Mode.TWO
            x = 0f
            y = 0f
            return
        }
        if (mode == Mode.TWO) {
            x += dx
            y += dy
            span += spanChange
            val travel = hypot(x, y)
            val spread = abs(span)
            if (maxOf(travel, spread) <= slop) return
            cancelTap()
            mode = when {
                opposite && spread >= 12f * density && spread > travel * 1.5f -> Mode.ZOOM
                travel <= slop || spread > travel * 1.5f -> return
                abs(x) > abs(y) * 1.5f -> Mode.HORIZONTAL
                abs(y) > abs(x) * 1.5f -> Mode.VERTICAL
                travel < scrollStep -> return
                abs(x) > abs(y) -> Mode.HORIZONTAL
                else -> Mode.VERTICAL
            }
        } else if (mode == Mode.ZOOM) {
            span += spanChange
        } else if (mode == Mode.HORIZONTAL) {
            x += dx
        } else {
            y += dy
        }
        if (mode == Mode.ZOOM) {
            val steps = (span / zoomStep).toInt()
            span -= steps * zoomStep
            if (steps != 0) wheel(0, steps, true)
            return
        }
        val delta = if (mode == Mode.HORIZONTAL) dx else dy
        if (elapsedMs > 0) {
            val sample = delta / elapsedMs
            velocity = if (elapsedMs > 80 || sample * velocity < 0) sample
                else velocity * 0.6f + sample * 0.4f
        }
        sendScroll(wheel)
    }

    private fun sendScroll(wheel: (Int, Int, Boolean) -> Unit) {
        val horizontal = mode == Mode.HORIZONTAL
        val steps = ((if (horizontal) x else y) / scrollStep).toInt()
        if (steps == 0) return
        scrollSent = true
        if (horizontal) x -= steps * scrollStep else y -= steps * scrollStep
        val signed = if (settings.natural) steps else -steps
        if (horizontal) wheel(-signed, 0, false) else wheel(0, signed, false)
    }

    fun fling(frameMs: Float, wheel: (Int, Int, Boolean) -> Unit): Boolean {
        if (!scrolling || !scrollSent || abs(velocity) < 0.08f * density) return false
        val decay = exp(-frameMs / 180f)
        velocity = velocity.coerceIn(-3f * density, 3f * density)
        val distance = velocity * 180f * (1f - decay)
        velocity *= decay
        if (mode == Mode.HORIZONTAL) x += distance else y += distance
        sendScroll(wheel)
        return true
    }
}
