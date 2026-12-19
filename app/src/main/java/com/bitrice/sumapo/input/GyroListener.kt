package com.bitrice.sumapo.input

import com.bitrice.sumapo.pointer.DisplacementConverter
import com.bitrice.sumapo.calc.ThreeDimVector
import com.bitrice.sumapo.calc.Quaternion

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// onDisplacement: ポインターの向きの変化（ラジアン，右・下が正）と経過時間（秒）を受け取る
class GyroListener(
    private val onDisplacement: (dxRad: Float, dyRad: Float, dtSec: Float) -> Unit = { _, _, _ -> },
) : SensorEventListener {

    // T_{i-1} の時間記録用
    private var previousTime = 0L

    override fun onAccuracyChanged(sonsor: Sensor?, accuracy: Int) = Unit

    /* 使用する変数 */
    // nano seconds to seconds ナノ秒を秒に変換
    private val NS_to_S = 1e-9f

    // 微小回転ベクトルを表現する1 * 4の行列を0で初期化
    private val deltaRotationVector = FloatArray(4) { 0f }

    // 経過時間
    private var timestamp: Float = 0f

    // 閾値
    private val EPSILON: Float = 1e-6f

    // 倍率は PointerMotionFilter でかけるので，ここではラジアンのまま出す
    private val displacementConverter = DisplacementConverter(sensitivityX = 1f, sensitivityY = 1f)
    private var currentPosition = Quaternion.IDENTITY

    // 今の向きを基準にし直す（ボタンを押し始めたときなど）
    fun reset() {
        previousTime = 0L
        currentPosition = Quaternion.IDENTITY
    }

    /* ジャイロスコープの値を読み取り，整形する関数 */
    override fun onSensorChanged(event: SensorEvent) {

        val previous = previousTime
        previousTime = event.timestamp

        // 微小時間の回転 と 現時点の回転（姿勢？状態？）の積を求める．合成する．
        if (previous != 0L) {

            // 微小時間を算出し秒に変換
            val dT = (event.timestamp - previous) * NS_to_S
            timestamp = dT

            // 角速度ベクトルの向き（角度）
            var axisX: Float = event.values[0]
            var axisY: Float = event.values[1]
            var axisZ: Float = event.values[2]

            // 角速度ベクトルのノルムを計算
            val omegaMagnitude: Float = sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ)

            // 角速度ベクトルを正規化
            if (omegaMagnitude >= EPSILON) {
                axisX /= omegaMagnitude
                axisY /= omegaMagnitude
                axisZ /= omegaMagnitude
            }

            val thetaOverTwo: Float = omegaMagnitude * dT / 2.0f
            val sinThetaOverTwo: Float = sin(thetaOverTwo)
            val cosThetaOverTwo: Float = cos(thetaOverTwo)
            deltaRotationVector[0] = sinThetaOverTwo * axisX
            deltaRotationVector[1] = sinThetaOverTwo * axisY
            deltaRotationVector[2] = sinThetaOverTwo * axisZ
            deltaRotationVector[3] = cosThetaOverTwo

        } else {
            return
        }

        // 微小回転クォータニオン
        val deltaQuaternion = Quaternion(
            deltaRotationVector[0].toDouble(),
            deltaRotationVector[1].toDouble(),
            deltaRotationVector[2].toDouble(),
            deltaRotationVector[3].toDouble()
        )

        // 前回の姿勢を保持
        val previousPosition = currentPosition
        // 微小回転を合成して姿勢を更新
        currentPosition = (previousPosition * deltaQuaternion).normalized()
        // 正規化前の角速度ベクトル
        val angularVelocity = ThreeDimVector.fromArray(event.values)
        // ポインタ移動量の算出
        val displacement = displacementConverter.mapRotation(
            previousPosition,
            currentPosition,
            angularVelocity
        )
        onDisplacement(displacement.dx, displacement.dy, timestamp)
    }
}