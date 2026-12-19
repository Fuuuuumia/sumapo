package com.bitrice.sumapo.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchTest {

    @Test
    fun `スタートしてからの時間を測る`() {
        val running = Stopwatch().toggle(now = 1_000)

        assertTrue(running.isRunning)
        assertEquals(2_500, running.elapsedMillis(now = 3_500))
    }

    @Test
    fun `一時停止中は進まず，再開すると続きから測る`() {
        val paused = Stopwatch().toggle(now = 0).toggle(now = 1_000)

        assertFalse(paused.isRunning)
        assertEquals(1_000, paused.elapsedMillis(now = 9_000))

        val resumed = paused.toggle(now = 10_000)
        assertEquals(1_500, resumed.elapsedMillis(now = 10_500))
    }

    @Test
    fun `リセットすると0に戻る`() {
        val reset = Stopwatch().toggle(now = 0).reset()

        assertTrue(reset.isIdle)
        assertEquals(0, reset.elapsedMillis(now = 5_000))
    }

    @Test
    fun `一度も動かしていないときはリセットできない`() {
        assertFalse(Stopwatch().canReset)
    }

    @Test
    fun `計測中はリセットできない`() {
        val running = Stopwatch().toggle(now = 0)
        assertFalse(running.canReset)

        // 一時停止から再開して，時間が残っているときも同じ
        val resumed = running.toggle(now = 1_000).toggle(now = 2_000)
        assertFalse(resumed.canReset)
    }

    @Test
    fun `一時停止して時間が残っているときはリセットできる`() {
        val paused = Stopwatch().toggle(now = 0).toggle(now = 1_000)

        assertTrue(paused.canReset)
    }

    @Test
    fun `リセットしたあとはもうリセットできない`() {
        val reset = Stopwatch().toggle(now = 0).toggle(now = 1_000).reset()

        assertFalse(reset.canReset)
    }

    @Test
    fun `分_秒_100分の1秒で表示する`() {
        assertEquals("00:00:00", formatStopwatch(0))
        assertEquals("03:24:57", formatStopwatch(3 * 60_000 + 24_000 + 570))
        assertEquals("00:01:09", formatStopwatch(1_099))
        assertEquals("125:00:00", formatStopwatch(125 * 60_000L))
    }
}
