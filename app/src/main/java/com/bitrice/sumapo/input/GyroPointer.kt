package com.bitrice.sumapo.input

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import com.bitrice.sumapo.pointer.AirMouseMapper
import com.bitrice.sumapo.pointer.PointerMotionFilter
import kotlin.math.roundToInt

// ボタンを押している間だけ，スマホの動きでカーソルを動かす
//
// 使うセンサー
// - ジャイロ：回転の速さ（端末から見た向き）
// - ゲーム用回転ベクトル：端末の姿勢（重力を基準にする。方位磁針は使わないので磁気に乱されない）
// - 線形加速度：重力を除いた加速度（平行移動を拾う）
//
// ジャイロ → AirMouseMapper（地面から見た回転＋平行移動に直す）→ PointerMotionFilter（手ぶれ除去・加速）→ onMove
// マウスは相対移動なので，PC 側の今のカーソル位置から動き始める
class GyroPointer(
    private val sensorManager: SensorManager,
    private val onMove: (dx: Int, dy: Int) -> Unit,
) {
    // 画面の描画で止まらないように，センサーの処理は専用のスレッドで行う
    private val thread = HandlerThread("GyroPointer").apply { start() }
    private val handler = Handler(thread.looper)

    private val mapper = AirMouseMapper()
    private val filter = PointerMotionFilter()

    // 以下はセンサーのスレッドだけで触る
    private val rotation = FloatArray(9)
    private var hasRotation = false
    private val linearAccel = FloatArray(3)
    private var hasLinearAccel = false
    private var lastGyroNs = 0L

    // まだ送っていない移動量（速度の倍率をかけたあと．端数も持つ）と，最後に送った時刻
    private var pendingX = 0.0
    private var pendingY = 0.0
    private var lastSendNs = 0L

    @Volatile
    private var active = false

    // ポインターの速度（設定画面で変える倍率）。1 で調整した値そのまま
    @Volatile
    private var speed = 1.0

    fun setSpeed(value: Float) {
        speed = value.toDouble()
    }

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            // 離した直後に届いた残りのサンプルでは動かさない
            if (!active) return
            when (event.sensor.type) {
                Sensor.TYPE_GAME_ROTATION_VECTOR -> {
                    SensorManager.getRotationMatrixFromVector(rotation, event.values)
                    hasRotation = true
                }
                Sensor.TYPE_LINEAR_ACCELERATION -> {
                    event.values.copyInto(linearAccel, endIndex = 3)
                    hasLinearAccel = true
                }
                Sensor.TYPE_GYROSCOPE -> onGyro(event)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private fun onGyro(event: SensorEvent) {
        val previous = lastGyroNs
        lastGyroNs = event.timestamp
        // 姿勢がまだ分からないうちは動かさない（押してから最初の数ミリ秒）
        if (previous == 0L || !hasRotation) return
        val dtSec = (event.timestamp - previous) * 1e-9

        val angles = mapper.update(rotation, event.values, if (hasLinearAccel) linearAccel else null, dtSec)
        val delta = filter.update(angles.dx, angles.dy, dtSec)
        // 処理した移動量に，送る直前で速度の倍率をかける（手ぶれ除去や加速の調整はそのまま）
        pendingX += delta.dx * speed
        pendingY += delta.dy * speed

        // Bluetooth が届けられる回数より多く送ると待ち行列が伸びて遅れるので，一定間隔にまとめて送る
        if (event.timestamp - lastSendNs < SEND_INTERVAL_NS) return
        val sendX = pendingX.roundToInt()
        val sendY = pendingY.roundToInt()
        if (sendX == 0 && sendY == 0) return
        lastSendNs = event.timestamp
        Log.d("POINTER", "send ($sendX, $sendY)")
        onMove(sendX, sendY)
        // 1カウント未満の端数は次に回す（遅くしても細かい動きが消えない）
        pendingX -= sendX
        pendingY -= sendY
    }

    // ボタンを押した（true）・離した（false）。メインスレッドから呼ぶ
    fun setActive(value: Boolean) {
        if (value == active) return
        if (!value) {
            active = false
            sensorManager.unregisterListener(listener)
            return
        }
        val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        if (gyro == null) {
            Log.w("gyro", "ジャイロセンサの読み込み失敗")
            return
        }
        val orientation = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        val linear = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)

        // 押した瞬間から測り直す（サンプルより先に処理されるよう，同じスレッドに積む）
        handler.post {
            mapper.reset()
            filter.reset()
            lastGyroNs = 0L
            pendingX = 0.0
            pendingY = 0.0
            lastSendNs = 0L
            hasLinearAccel = false
            if (orientation == null) {
                // 姿勢が分からない端末では補正をあきらめ，端末から見た回転をそのまま使う
                Log.w("gyro", "姿勢センサがないため，持ち方の補正なしで動かします")
                rotation.fill(0f)
                rotation[0] = 1f
                rotation[4] = 1f
                rotation[8] = 1f
                hasRotation = true
            } else {
                hasRotation = false
            }
        }
        active = true
        sensorManager.registerListener(listener, gyro, SAMPLING_PERIOD_US, handler)
        orientation?.let { sensorManager.registerListener(listener, it, SAMPLING_PERIOD_US, handler) }
        linear?.let { sensorManager.registerListener(listener, it, SAMPLING_PERIOD_US, handler) }
    }

    // Activity を閉じるとき
    fun release() {
        setActive(false)
        thread.quitSafely()
    }

    private companion object {
        // 200Hz。これより速くするには HIGH_SAMPLING_RATE_SENSORS の権限が要る
        const val SAMPLING_PERIOD_US = 5_000

        // マウスレポートを送る間隔。12ms ≒ 80回/秒（Bluetooth HID が無理なく届けられる回数）
        const val SEND_INTERVAL_NS = 12_000_000L
    }
}
