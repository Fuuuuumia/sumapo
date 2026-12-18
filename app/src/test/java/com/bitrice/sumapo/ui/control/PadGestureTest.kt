package com.bitrice.sumapo.ui.control

import com.bitrice.sumapo.hid.HidReports
import org.junit.Assert.*
import org.junit.Test

class PadGestureTest {
    private val pad = PadGesture(5f, 1f)
    private val moves = mutableListOf<Pair<Int, Int>>()
    private val wheels = mutableListOf<Triple<Int, Int, Boolean>>()

    private fun touch(count: Int, x: Float = 0f, y: Float = 0f, span: Float = 0f) {
        pad.update(count, x, y, span,
            { a, b -> moves.add(a to b) },
            { h, v, zoom -> wheels.add(Triple(h, v, zoom)) })
    }

    @Test fun smallJitterAllowsTapButDragCancelsIt() {
        touch(1, 2f)
        assertTrue(pad.canTap)
        touch(1, 8f)
        touch(1, 16f)
        assertEquals(listOf(15 to 0, 24 to 0), moves)
        assertFalse(pad.canTap)
    }

    @Test fun motionUsesPixelsAndKeepsFractionalMovement() {
        val dense = PadGesture(24f, 3f)
        for (dx in listOf(7f, 1f, -2f)) {
            dense.update(1, dx, 0f, 0f, { x, y -> moves.add(x to y) }, { _, _, _ -> })
        }
        assertEquals(listOf(10 to 0, 2 to 0, -3 to 0), moves)
    }

    @Test fun twoFingerTapWaitsForBothFingersToLift() {
        touch(2)
        touch(2, x = 1f, y = 1f)
        assertTrue(pad.canRightTap)
        touch(1)
        touch(1, x = 1f)
        assertTrue(pad.canRightTap)
        assertFalse(pad.canTap)
        assertTrue(moves.isEmpty())
        touch(2)
        assertFalse(pad.canRightTap)
    }

    @Test fun dragThenSecondFingerCannotRightClick() {
        touch(1, x = 10f)
        touch(2)
        touch(1)
        assertFalse(pad.canRightTap)
    }

    @Test fun cancelledOrThreeFingerTapCannotRightClick() {
        touch(2)
        pad.cancelTap()
        assertFalse(pad.canRightTap)
        val other = PadGesture(5f, 1f)
        for (count in listOf(2, 3, 2, 1)) {
            other.update(count, 0f, 0f, 0f, { _, _ -> }, { _, _, _ -> })
        }
        assertFalse(other.canRightTap)
    }

    @Test fun scrollAccumulatesInBothAxesAndIgnoresRemainingFinger() {
        touch(2)
        touch(2, 7f)
        touch(2, 5f)
        touch(2, -12f, -24f)
        touch(2, y = 12f)
        touch(1, 30f)
        assertFalse(pad.canRightTap)
        assertEquals(listOf(Triple(-1, 0, false), Triple(1, -2, false), Triple(0, 1, false)), wheels)
        assertTrue(moves.isEmpty())
        assertFalse(pad.canTap)
    }

    @Test fun pinchWorksInBothDirections() {
        touch(2)
        touch(2, y = 12f, span = 25f)
        touch(2, span = -26f)
        assertFalse(pad.canRightTap)
        assertEquals(listOf(Triple(0, 1, true), Triple(0, -1, true)), wheels)
    }

    @Test fun reportsMatchButtonAxesWheelPanAndCtrlBits() {
        assertArrayEquals(byteArrayOf(1, 0, 0), HidReports.leftPress())
        assertArrayEquals(byteArrayOf(2, 0, 0), HidReports.rightPress())
        assertArrayEquals(ByteArray(3), HidReports.mouseMove(0, 0))
        assertArrayEquals(byteArrayOf(0, 127, -127), HidReports.mouseMove(200, -200))
        assertArrayEquals(byteArrayOf(-1, 2, 0), HidReports.scroll(-1, 2))
        assertArrayEquals(byteArrayOf(1, 0, 0, 0, 0, 0, 0, 0), HidReports.ctrlPress())
        assertArrayEquals(byteArrayOf(0, 0, 0x4e, 0, 0, 0, 0, 0), HidReports.keyPress(0x4e))
    }
}
