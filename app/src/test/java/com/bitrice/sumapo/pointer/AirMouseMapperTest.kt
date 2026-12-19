package com.bitrice.sumapo.pointer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

class AirMouseMapperTest {

    private val dt = 0.005

    // 行優先の 3×3 行列
    private fun mul(a: DoubleArray, b: DoubleArray) = DoubleArray(9) { i ->
        val row = i / 3
        val col = i % 3
        (0 until 3).sumOf { k -> a[row * 3 + k] * b[k * 3 + col] }
    }

    private fun rotX(deg: Double): DoubleArray {
        val c = cos(deg * PI / 180)
        val s = sin(deg * PI / 180)
        return doubleArrayOf(1.0, 0.0, 0.0, 0.0, c, -s, 0.0, s, c)
    }

    private fun rotZ(deg: Double): DoubleArray {
        val c = cos(deg * PI / 180)
        val s = sin(deg * PI / 180)
        return doubleArrayOf(c, -s, 0.0, s, c, 0.0, 0.0, 0.0, 1.0)
    }

    // 地面から見たベクトルを端末から見たベクトルに直す（回転行列の転置をかける）
    private fun toDevice(r: DoubleArray, x: Double, y: Double, z: Double) = floatArrayOf(
        (r[0] * x + r[3] * y + r[6] * z).toFloat(),
        (r[1] * x + r[4] * y + r[7] * z).toFloat(),
        (r[2] * x + r[5] * y + r[8] * z).toFloat(),
    )

    private fun DoubleArray.toFloats() = FloatArray(9) { this[it].toFloat() }

    // 人は地面の +Y 方向（正面）を向いている。いろいろな持ち方
    private val grips = mapOf(
        "画面を上に向けて水平" to rotZ(0.0),
        "画面を手前に45度起こす" to rotX(45.0),
        "さらに画面の左へ45度傾ける（右利きで音量ボタンを押す持ち方）" to mul(rotX(45.0), rotZ(45.0)),
        "さらに画面の右へ45度傾ける（左利き）" to mul(rotX(45.0), rotZ(-45.0)),
        "縦に立てる" to rotX(90.0),
        "縦に立てて30度傾ける" to mul(rotX(90.0), rotZ(30.0)),
    )

    @Test
    fun `どの持ち方でも真横に振ると真横に動く`() {
        grips.forEach { (name, r) ->
            val mapper = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 1.0))
            // 上から見て時計回り（右向き）に 1 rad/s
            val gyro = toDevice(r, 0.0, 0.0, -1.0)
            val a = mapper.update(r.toFloats(), gyro, null, dt)
            assertEquals(name, dt, a.dx, 1e-6)
            assertEquals(name, 0.0, a.dy, 1e-6)
        }
    }

    // 上下に振るときの軸：端末の横軸（X）を水平面に写した向き
    private fun rightOf(r: DoubleArray): Pair<Double, Double> {
        val len = kotlin.math.hypot(r[0], r[3])
        return r[0] / len to r[3] / len
    }

    @Test
    fun `どの持ち方でも上に振ると真上に動く`() {
        grips.forEach { (name, r) ->
            val mapper = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 1.0))
            // 横軸を水平にした軸まわりに 1 rad/s ＝ 手首を上に振る
            val (rx, ry) = rightOf(r)
            val gyro = toDevice(r, rx, ry, 0.0)
            val a = mapper.update(r.toFloats(), gyro, null, dt)
            assertEquals(name, 0.0, a.dx, 1e-6)
            assertEquals(name, -dt, a.dy, 1e-6)
        }
    }

    private fun rotY(deg: Double): DoubleArray {
        val c = cos(deg * PI / 180)
        val s = sin(deg * PI / 180)
        return doubleArrayOf(c, 0.0, s, 0.0, 1.0, 0.0, -s, 0.0, c)
    }

    // 上端を正面（スクリーン）に向け，画面の横軸（端末の X）を水平から傾けていく持ち方
    private val tiltedGrips = listOf(15.0, 30.0, 45.0, 60.0, 75.0, -30.0, -60.0).flatMap { deg ->
        listOf(
            "上端を正面に向けて横軸を ${deg}度傾ける" to rotY(deg),
            "上端を正面に少し上げ，横軸を ${deg}度傾ける" to mul(rotX(20.0), rotY(deg)),
        )
    }

    @Test
    fun `横軸を水平から傾けて持っても，上下左右が入れ替わらない`() {
        tiltedGrips.forEach { (name, r) ->
            val yaw = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 1.0))
                .update(r.toFloats(), toDevice(r, 0.0, 0.0, -1.0), null, dt)
            assertEquals("$name 横", dt, yaw.dx, 1e-6)
            assertEquals("$name 横", 0.0, yaw.dy, 1e-6)

            // 正面（地面の +Y）が上を向くように振る
            val pitch = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 1.0))
                .update(r.toFloats(), toDevice(r, 1.0, 0.0, 0.0), null, dt)
            assertEquals("$name 縦", 0.0, pitch.dx, 1e-6)
            if (name.startsWith("上端を正面に向けて")) {
                assertEquals("$name 縦", -dt, pitch.dy, 1e-6)
            } else {
                // 上端を上げたまま大きく傾けると横軸が斜めになり，少し弱まる。それでも逆向きにはならない
                assertTrue("$name 縦 ${pitch.dy}", pitch.dy < -dt * 0.6)
            }
        }
    }

    @Test
    fun `横軸を傾けて持っても，右への平行移動は右に動く`() {
        tiltedGrips.forEach { (name, r) ->
            val mapper = AirMouseMapper()
            val total = profile(2.0, 0.3, axis = 0)
                .map { (x, y, z) -> mapper.update(r.toFloats(), floatArrayOf(0f, 0f, 0f), toDevice(r, x, y, z), dt) }
            assertTrue("$name: ${total.sumOf { it.dx }}", total.sumOf { it.dx } > 0.05)
            assertEquals(name, 0.0, total.sumOf { it.dy }, 1e-9)
        }
    }

    @Test
    fun `回転の倍率は回転にだけ効き，平行移動には効かない`() {
        val r = mul(rotX(45.0), rotZ(45.0))
        val half = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 0.5))
        val a = half.update(r.toFloats(), toDevice(r, 0.0, 0.0, -1.0), null, dt)
        assertEquals(dt * 0.5, a.dx, 1e-6)

        fun slideTotal(scale: Double): Double {
            val mapper = AirMouseMapper(AirMouseMapper.Params(rotationScale = scale))
            return profile(2.0, 0.3, axis = 0)
                .sumOf { (x, y, z) -> mapper.update(r.toFloats(), floatArrayOf(0f, 0f, 0f), toDevice(r, x, y, z), dt).dx }
        }
        assertEquals(slideTotal(1.0), slideTotal(0.5), 1e-12)
    }

    @Test
    fun `正面を軸にひねってもカーソルは動かない`() {
        grips.forEach { (name, r) ->
            val mapper = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 1.0))
            // 正面（真上 × 右向き）を軸にした回転
            val (rx, ry) = rightOf(r)
            val gyro = toDevice(r, -ry, rx, 0.0)
            val a = mapper.update(r.toFloats(), gyro, null, dt)
            assertEquals(name, 0.0, a.dx, 1e-6)
            assertEquals(name, 0.0, a.dy, 1e-6)
        }
    }

    @Test
    fun `横に大きく振ったあとも，上下の軸は新しい正面に合わせて回る`() {
        val start = rotX(45.0)
        val mapper = AirMouseMapper(AirMouseMapper.Params(useTranslation = false, rotationScale = 1.0))
        // 左へ 90 度振る（人が左を向く）。端末の姿勢も一緒に回る
        val steps = 100
        val rate = PI / 2 / (steps * dt)
        repeat(steps) { i ->
            val r = mul(rotZ(90.0 * i / steps), start)
            mapper.update(r.toFloats(), toDevice(r, 0.0, 0.0, rate), null, dt)
        }
        // 新しい正面は地面の -X。その右向きは +Y なので，+Y まわりの回転が「上へ振る」になる
        val r = mul(rotZ(90.0), start)
        val a = mapper.update(r.toFloats(), toDevice(r, 0.0, 1.0, 0.0), null, dt)
        assertEquals(-dt, a.dy, 1e-6)
    }

    // 地面から見た加速度の列を与えて，合計の移動量を求める
    private fun slide(accels: List<Triple<Double, Double, Double>>, r: DoubleArray = rotX(45.0)): List<PointerAngles> {
        val mapper = AirMouseMapper()
        val zeroGyro = floatArrayOf(0f, 0f, 0f)
        return accels.map { (x, y, z) -> mapper.update(r.toFloats(), zeroGyro, toDevice(r, x, y, z), dt) }
    }

    private fun profile(peak: Double, seconds: Double, axis: Int): List<Triple<Double, Double, Double>> {
        val half = (seconds / 2 / dt).toInt()
        val rest = (0.5 / dt).toInt()
        fun v(a: Double) = when (axis) {
            0 -> Triple(a, 0.0, 0.0)
            else -> Triple(0.0, 0.0, a)
        }
        return List(half) { v(peak) } + List(half) { v(-peak) } + List(rest) { v(0.0) }
    }

    @Test
    fun `右へ平行移動すると右へ動き，止めたときに戻らない`() {
        // 2 m/s² で加速→減速（約 4.5cm 動かす）
        val steps = slide(profile(2.0, 0.3, axis = 0))
        val path = steps.runningFold(0.0) { sum, a -> sum + a.dx }
        val peak = path.max()
        assertTrue("合計 ${path.last()}", path.last() > 0.05)
        assertTrue("戻り ${peak - path.last()}", peak - path.last() < 0.01)
        assertEquals(0.0, steps.sumOf { it.dy }, 1e-9)
    }

    @Test
    fun `すばやく動かしてゆっくり止めても引き戻されない`() {
        // 0.1 秒で強く加速し，0.8 秒かけてゆっくり減速する（人の腕の動きに近い）
        val accel = List((0.1 / dt).toInt()) { Triple(4.0, 0.0, 0.0) } +
            List((0.8 / dt).toInt()) { Triple(-0.5, 0.0, 0.0) } +
            List((0.5 / dt).toInt()) { Triple(0.0, 0.0, 0.0) }
        val path = slide(accel).runningFold(0.0) { sum, a -> sum + a.dx }
        val peak = path.max()
        assertTrue("合計 ${path.last()}", path.last() > 0.0)
        assertTrue("最大 $peak から ${peak - path.last()} 戻った", peak - path.last() < peak * 0.05)
    }

    @Test
    fun `平行移動を強く効かせても引き戻されない`() {
        val accel = List((0.1 / dt).toInt()) { Triple(4.0, 0.0, 0.0) } +
            List((0.8 / dt).toInt()) { Triple(-0.5, 0.0, 0.0) } +
            List((0.5 / dt).toInt()) { Triple(0.0, 0.0, 0.0) }
        val mapper = AirMouseMapper(AirMouseMapper.Params(armLength = 0.15, accelDeadZone = 0.1, velocityTau = 1.2))
        val r = rotX(45.0)
        val path = accel.map { (x, y, z) -> mapper.update(r.toFloats(), floatArrayOf(0f, 0f, 0f), toDevice(r, x, y, z), dt) }
            .runningFold(0.0) { sum, a -> sum + a.dx }
        val peak = path.max()
        assertTrue("最大 $peak から ${peak - path.last()} 戻った", peak - path.last() < peak * 0.05)
    }

    // 線形加速度センサーは重力の推定が遅れて追いつくので，止めたあとに逆向きの加速度が尾を引く
    private fun slideWithTail(peak: Double): List<Triple<Double, Double, Double>> {
        val tail = List((1.0 / dt).toInt()) { i -> Triple(-0.6 * exp(-i * dt / 0.4), 0.0, 0.0) }
        return List((0.15 / dt).toInt()) { Triple(peak, 0.0, 0.0) } +
            List((0.15 / dt).toInt()) { Triple(-peak, 0.0, 0.0) } +
            tail +
            List((0.5 / dt).toInt()) { Triple(0.0, 0.0, 0.0) }
    }

    @Test
    fun `止めたあとに逆向きの加速度が尾を引いても引き戻されない`() {
        listOf(
            AirMouseMapper.Params(),
            // 平行移動を強く効かせた調整
            AirMouseMapper.Params(armLength = 0.15, accelDeadZone = 0.1, velocityTau = 1.2),
        ).forEach { params ->
            val mapper = AirMouseMapper(params)
            val r = rotX(45.0)
            val path = slideWithTail(2.0)
                .map { (x, y, z) -> mapper.update(r.toFloats(), floatArrayOf(0f, 0f, 0f), toDevice(r, x, y, z), dt) }
                .runningFold(0.0) { sum, a -> sum + a.dx }
            val peak = path.max()
            assertTrue("$params: 合計 ${path.last()}", path.last() > 0.0)
            assertTrue("$params: 最大 $peak から ${peak - path.last()} 戻った", peak - path.last() < peak * 0.05)
        }
    }

    @Test
    fun `手首をスナップしている最中と直後の偽の加速度では動かない`() {
        val r = rotX(45.0)
        val withAccel = AirMouseMapper()
        val gyroOnly = AirMouseMapper(AirMouseMapper.Params(useTranslation = false))
        var diffX = 0.0
        var diffY = 0.0
        // 右へ 3 rad/s で 0.2 秒スナップし，その間と止めた直後に回転由来の偽の加速度（縦横 ±2 m/s²）が出る
        val snap = (0.2 / dt).toInt()
        val after = (0.3 / dt).toInt()
        repeat(snap + after) { i ->
            val gyro = if (i < snap) toDevice(r, 0.0, 0.0, -3.0) else floatArrayOf(0f, 0f, 0f)
            val sign = if (i < snap / 2 || (i >= snap && i < snap + after / 2)) 1.0 else -1.0
            val accel = toDevice(r, -2.0 * sign, 0.0, 2.0 * sign)
            val a = withAccel.update(r.toFloats(), gyro, accel, dt)
            val b = gyroOnly.update(r.toFloats(), gyro, null, dt)
            diffX += a.dx - b.dx
            diffY += a.dy - b.dy
        }
        assertEquals(0.0, diffX, 1e-3)
        assertEquals(0.0, diffY, 1e-3)
    }

    @Test
    fun `上へ平行移動すると上へ動く`() {
        val total = slide(profile(2.0, 0.3, axis = 2)).sumOf { it.dy }
        assertTrue("dy = $total", total < -0.05)
    }

    @Test
    fun `小さな加速度の揺らぎでは動かない`() {
        val random = java.util.Random(7)
        val noise = List((2.0 / dt).toInt()) {
            Triple(random.nextGaussian() * 0.08, random.nextGaussian() * 0.08, random.nextGaussian() * 0.08)
        }
        val steps = slide(noise)
        assertEquals(0.0, steps.sumOf { kotlin.math.abs(it.dx) + kotlin.math.abs(it.dy) }, 1e-3)
    }
}
