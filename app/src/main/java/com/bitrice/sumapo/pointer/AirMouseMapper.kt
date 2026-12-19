package com.bitrice.sumapo.pointer

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sign
import kotlin.math.sin

// カーソルを動かす量（ラジアン相当．右・下が正）
data class PointerAngles(val dx: Double, val dy: Double) {
    companion object {
        val ZERO = PointerAngles(0.0, 0.0)
    }
}

// スマホの動きを「地面に立っている人から見た」カーソルの動きに変換する
//
// ■ 回転（手首のスナップ）
//   ジャイロは端末から見た回転なので，持ち方（傾き・左右の利き手）によって軸がずれる。
//   そこで端末の姿勢（重力を基準にした回転行列）を使って，地面から見た回転に直してから使う。
//   - 横：鉛直軸（重力の向き）まわりの回転 → 持ち方に関係なく「真横に振った分」だけ横に動く
//   - 縦：「正面」に直交する水平軸まわりの回転 → 上下に振った分だけ縦に動く
//   正面（heading）は押した瞬間に決め，横に振ったらそれに合わせて回す
//
// ■ 平行移動（腕ごと動かす・肘で弧を描く）
//   重力を除いた加速度を地面から見た向きに直し，横（正面に直交する水平方向）と縦（鉛直方向）を積分して速度にする。
//   速度は armLength で割って角度に換算し，回転の分に足す（10cm 動かす ≒ 0.1/armLength rad 振る）。
//   加速度の積分はずれが溜まるので，
//   - 小さい加速度は無視する（不感帯）
//   - 速度は時間とともに 0 に戻す（止まっているときは速く戻す）
//   - 動きの終わりの減速で逆向きに戻ってしまわないよう，向きが反転したら少しの間その向きを止める
class AirMouseMapper(private val params: Params = Params()) {

    data class Params(
        // 平行移動を角度に換算する距離（m）。小さいほど平行移動がよく効く
        val armLength: Double = 0.35,
        // 平行移動を使うか
        val useTranslation: Boolean = true,
        // これより小さい加速度は無視する（m/s²）
        val accelDeadZone: Double = 0.25,
        // 動いているときに速度が 0 に戻る時定数（秒）
        val velocityTau: Double = 0.6,
        // 加速度がないときに速度が 0 に戻る時定数（秒）
        val stillVelocityTau: Double = 0.12,
        // 速度の向きが反転したあと，逆向きを止めておく時間（秒）
        val reverseHoldSec: Double = 0.25,
    )

    // 正面の向き（水平面の単位ベクトル）
    private var headingX = 0.0
    private var headingY = 1.0
    private var hasHeading = false

    private val lateral = AxisVelocity()
    private val vertical = AxisVelocity()

    fun reset() {
        hasHeading = false
        headingX = 0.0
        headingY = 1.0
        lateral.reset()
        vertical.reset()
    }

    // rotation: 端末座標 → 地面座標の回転行列（3×3，行優先．SensorManager.getRotationMatrixFromVector の結果）
    //           地面座標は Z が真上
    // gyro: 端末座標の角速度（rad/s）
    // linearAccel: 端末座標の重力を除いた加速度（m/s²）。ないときは null
    fun update(rotation: FloatArray, gyro: FloatArray, linearAccel: FloatArray?, dtSec: Double): PointerAngles {
        if (!(dtSec > 0.0)) return PointerAngles.ZERO
        if (!hasHeading) initHeading(rotation)

        // 角速度を地面から見た向きに直す
        val wx = mulX(rotation, gyro)
        val wy = mulY(rotation, gyro)
        val wz = mulZ(rotation, gyro)

        // 正面に直交する右向きの水平ベクトル（正面 × 真上）
        val rightX = headingY
        val rightY = -headingX

        val yawRate = wz                              // 上から見て反時計回り（左向き）が正
        val pitchRate = wx * rightX + wy * rightY     // 正面が上を向く向きが正

        var dx = -yawRate * dtSec
        var dy = -pitchRate * dtSec

        // 横に振ったら正面も一緒に回す
        rotateHeading(yawRate * dtSec)

        if (params.useTranslation && linearAccel != null) {
            val ax = mulX(rotation, linearAccel)
            val ay = mulY(rotation, linearAccel)
            val az = mulZ(rotation, linearAccel)
            val vRight = lateral.update(ax * rightX + ay * rightY, dtSec, params)
            val vUp = vertical.update(az, dtSec, params)
            dx += vRight * dtSec / params.armLength
            dy -= vUp * dtSec / params.armLength
        }
        return PointerAngles(dx, dy)
    }

    // 正面を決める
    // 基本は端末の背面（-Z）の向き。画面に沿って傾けても（左右の利き手の持ち方）変わらないため。
    // 画面を真上に向けて持っていると背面は下を向いて決まらないので，そのときは端末の上端（Y）の向きを使う
    private fun initHeading(r: FloatArray) {
        val backX = -r[2].toDouble()
        val backY = -r[5].toDouble()
        val topX = r[1].toDouble()
        val topY = r[4].toDouble()
        val backLen = hypot(backX, backY)
        val topLen = hypot(topX, topY)
        val t = ((backLen - 0.15) / (0.4 - 0.15)).coerceIn(0.0, 1.0)
        val w = t * t * (3 - 2 * t)
        var fx = 0.0
        var fy = 0.0
        if (backLen > 1e-6) {
            fx += w * backX / backLen
            fy += w * backY / backLen
        }
        if (topLen > 1e-6) {
            fx += (1 - w) * topX / topLen
            fy += (1 - w) * topY / topLen
        }
        val len = hypot(fx, fy)
        if (len > 1e-6) {
            headingX = fx / len
            headingY = fy / len
        }
        hasHeading = true
    }

    private fun rotateHeading(angle: Double) {
        val c = cos(angle)
        val s = sin(angle)
        val x = headingX * c - headingY * s
        val y = headingX * s + headingY * c
        val len = hypot(x, y)
        headingX = x / len
        headingY = y / len
    }

    private fun mulX(r: FloatArray, v: FloatArray) = (r[0] * v[0] + r[1] * v[1] + r[2] * v[2]).toDouble()
    private fun mulY(r: FloatArray, v: FloatArray) = (r[3] * v[0] + r[4] * v[1] + r[5] * v[2]).toDouble()
    private fun mulZ(r: FloatArray, v: FloatArray) = (r[6] * v[0] + r[7] * v[1] + r[8] * v[2]).toDouble()

    // 1方向の加速度を積分して速度を求める（ずれが溜まらない工夫つき）
    private class AxisVelocity {
        private var velocity = 0.0
        private var lockSign = 0.0
        private var lockLeft = 0.0

        fun reset() {
            velocity = 0.0
            lockSign = 0.0
            lockLeft = 0.0
        }

        fun update(accel: Double, dtSec: Double, p: Params): Double {
            // 不感帯：しきい値を引いた分だけ使う（しきい値の前後で段差が出ない）
            val over = abs(accel) - p.accelDeadZone
            val effective = if (over > 0) sign(accel) * over else 0.0

            val previous = velocity
            velocity += effective * dtSec
            val tau = if (effective == 0.0) p.stillVelocityTau else p.velocityTau
            velocity *= exp(-dtSec / tau)

            if (lockLeft > 0) lockLeft -= dtSec
            // 向きが反転した ＝ 動きの終わりの減速。ここで 0 にして，しばらく逆向きを止める
            if (previous != 0.0 && velocity != 0.0 && sign(previous) != sign(velocity)) {
                lockSign = sign(previous)
                lockLeft = p.reverseHoldSec
                velocity = 0.0
            }
            if (lockLeft > 0 && sign(velocity) == -lockSign) velocity = 0.0
            return velocity
        }
    }
}
