package com.bitrice.sumapo.pointer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random
import kotlin.math.abs

class PointerMotionFilterTest {

    private val dt = 0.005 // 200Hz

    // 一定の速さ（rad/s）で seconds 秒動かしたときの合計移動量
    private fun move(
        filter: PointerMotionFilter,
        speedX: Double,
        speedY: Double,
        seconds: Double,
        noise: Double = 0.0,
        random: Random = Random(1),
    ): MouseDelta {
        var sumX = 0
        var sumY = 0
        repeat((seconds / dt).toInt()) {
            val wx = speedX + random.nextGaussian() * noise
            val wy = speedY + random.nextGaussian() * noise
            val d = filter.update(wx * dt, wy * dt, dt)
            sumX += d.dx
            sumY += d.dy
        }
        return MouseDelta(sumX, sumY)
    }

    @Test
    fun `最初のサンプルでは動かない`() {
        assertEquals(MouseDelta.ZERO, PointerMotionFilter().update(0.01, 0.01, dt))
    }

    @Test
    fun `止めているときのセンサーの揺らぎではカーソルが流れない`() {
        // 一般的なスマホのジャイロより大きめの揺らぎ（標準偏差 0.03 rad/s）
        var travel = 0
        val filter = PointerMotionFilter()
        val random = Random(42)
        repeat((3.0 / dt).toInt()) {
            val d = filter.update(random.nextGaussian() * 0.03 * dt, random.nextGaussian() * 0.03 * dt, dt)
            travel += abs(d.dx) + abs(d.dy)
        }
        assertTrue("3秒で $travel カウント動いた", travel <= 3)
    }

    @Test
    fun `不感帯より遅い一定の回転では動かない`() {
        assertEquals(MouseDelta.ZERO, move(PointerMotionFilter(), 0.01, 0.0, seconds = 3.0))
    }

    @Test
    fun `ゆっくり動かすと細かく動き，端数も積み上がる`() {
        // 0.1 rad/s（約 6 度/秒）で 2 秒 = 0.2 rad
        val total = move(PointerMotionFilter(), 0.1, 0.0, seconds = 2.0)
        assertTrue("x = ${total.dx}", total.dx in 70..95)
        assertEquals(0, total.dy)
    }

    @Test
    fun `速く振るほど同じ角度でも大きく動く（加速）`() {
        val slow = move(PointerMotionFilter(), 0.1, 0.0, seconds = 5.0)  // 0.5 rad
        val fast = move(PointerMotionFilter(), 2.0, 0.0, seconds = 0.25) // 0.5 rad
        assertTrue("slow=${slow.dx} fast=${fast.dx}", fast.dx > slow.dx * 3)
    }

    @Test
    fun `同じ角度なら速さに対して移動量は単調に増える`() {
        val angle = 0.5
        val totals = listOf(0.05, 0.1, 0.2, 0.5, 1.0, 2.0, 4.0).map { speed ->
            move(PointerMotionFilter(), speed, 0.0, seconds = angle / speed).dx
        }
        totals.zipWithNext().forEach { (a, b) -> assertTrue("$totals", b > a) }
    }

    @Test
    fun `斜めに動かすと向きを保ったまま動く`() {
        val total = move(PointerMotionFilter(), 0.5, -0.5, seconds = 1.0)
        assertTrue(total.dx > 0)
        assertTrue("$total", abs(total.dx + total.dy) <= 1)
    }

    @Test
    fun `時間が飛んだり値が壊れていたりするサンプルは無視する`() {
        val filter = PointerMotionFilter()
        filter.update(0.0, 0.0, dt)
        assertEquals(MouseDelta.ZERO, filter.update(0.5, 0.5, 1.0))
        assertEquals(MouseDelta.ZERO, filter.update(Double.NaN, 0.0, dt))
        assertEquals(MouseDelta.ZERO, filter.update(0.01, 0.0, 0.0))
    }

    @Test
    fun `リセットすると前の動きを引き継がない`() {
        val filter = PointerMotionFilter()
        move(filter, 2.0, 0.0, seconds = 0.2)
        filter.reset()
        assertEquals(MouseDelta.ZERO, filter.update(0.0, 0.0, dt))
        assertEquals(MouseDelta.ZERO, move(filter, 0.0, 0.0, seconds = 0.5))
    }

    @Test
    fun `倍率は遅いと最小，速いと最大に近づき，中間の速さでちょうど半分`() {
        val params = PointerMotionFilter.Params()
        val filter = PointerMotionFilter(params)
        assertEquals(params.minGain, filter.gain(1e-4), 1.0)
        assertEquals(params.maxGain, filter.gain(100.0), 1.0)
        assertEquals((params.minGain + params.maxGain) / 2, filter.gain(params.midSpeed), 1e-9)
    }
}
