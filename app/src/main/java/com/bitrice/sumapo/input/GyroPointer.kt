package com.bitrice.sumapo.input

import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import com.bitrice.sumapo.pointer.MouseDelta
import com.bitrice.sumapo.pointer.PointerMotionFilter

// ボタンを押している間だけ，スマホの向きの変化でカーソルを動かす
//
// ジャイロ（GyroListener）→ 向きの変化（ラジアン）→ PointerMotionFilter → 移動量（カウント）→ onMove
// マウスは相対移動なので，PC 側の今のカーソル位置から動き始める
class GyroPointer(
    private val sensorManager: SensorManager,
    private val onMove: (dx: Int, dy: Int) -> Unit,
) {
    // 画面の描画で止まらないように，センサーの処理は専用のスレッドで行う
    private val thread = HandlerThread("GyroPointer").apply { start() }
    private val handler = Handler(thread.looper)

    private val filter = PointerMotionFilter()
    private val listener = GyroListener { dxRad, dyRad, dtSec ->
        // 離した直後に届いた残りのサンプルでは動かさない
        if (!active) return@GyroListener
        val delta = filter.update(dxRad.toDouble(), dyRad.toDouble(), dtSec.toDouble())
        if (delta != MouseDelta.ZERO) {
            Log.d("POINTER", "rad=($dxRad, $dyRad) dt=$dtSec -> (${delta.dx}, ${delta.dy})")
            onMove(delta.dx, delta.dy)
        }
    }

    @Volatile
    private var active = false

    // ボタンを押した（true）・離した（false）。メインスレッドから呼ぶ
    fun setActive(value: Boolean) {
        if (value == active) return
        if (value) {
            val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
            if (gyro == null) {
                Log.w("gyro", "ジャイロセンサの読み込み失敗")
                return
            }
            // 押した瞬間の向きを基準にする（サンプルより先に処理されるよう，同じスレッドに積む）
            handler.post {
                listener.reset()
                filter.reset()
            }
            active = true
            sensorManager.registerListener(listener, gyro, SAMPLING_PERIOD_US, handler)
        } else {
            active = false
            sensorManager.unregisterListener(listener)
        }
    }

    // Activity を閉じるとき
    fun release() {
        setActive(false)
        thread.quitSafely()
    }

    private companion object {
        // 200Hz。これより速くするには HIGH_SAMPLING_RATE_SENSORS の権限が要る
        const val SAMPLING_PERIOD_US = 5_000
    }
}
