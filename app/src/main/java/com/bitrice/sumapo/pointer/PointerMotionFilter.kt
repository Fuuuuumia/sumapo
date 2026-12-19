package com.bitrice.sumapo.pointer

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToInt

// マウスレポートで送る移動量（カウント）
data class MouseDelta(val dx: Int, val dy: Int) {
    companion object {
        val ZERO = MouseDelta(0, 0)
    }
}

// スマホの向きの変化（ラジアン）を，マウスの移動量（カウント）に変換する
//
// 1. 1€フィルタ（One Euro Filter）で手ぶれを取る
//    ゆっくり動かすときは強くならし（震えを消す），速く動かすときは弱くならす（遅れを出さない）
// 2. 速さに応じて倍率を変える（ポインターの加速）
//    倍率 g(s) を「速さの対数」のシグモイド関数にする。遅いときは minGain，速いときは maxGain に
//    なめらかに近づくので，ゆっくり＝細かく，速く＝大きく動かせる。途中で急に変わる段差もない
// 3. ごく遅い動きは 0 にする（不感帯）
//    センサーのわずかなずれや手の震えで，止めているつもりのカーソルが流れないようにする。
//    0 から 1 へは smoothstep でなめらかにつなぐ
// 4. 1カウント未満の端数は捨てずに次回へ持ち越す（ゆっくり動かしても止まらない）
//
// 出力の速さ s·g(s)·dead(s) は s について単調増加なので，速く振るほど必ず速く動く
class PointerMotionFilter(private val params: Params = Params()) {

    data class Params(
        // 1€フィルタ：止まっているときのカットオフ周波数（Hz）。小さいほど震えに強いが遅れる
        // 4Hz で，ゆっくり動かすときの遅れは約 40ms
        val minCutoffHz: Double = 4.0,
        // 1€フィルタ：速さ（rad/s）に応じてカットオフを上げる割合
        val beta: Double = 4.0,
        // 1€フィルタ：速さを推定するときのカットオフ周波数（Hz）
        val derivativeCutoffHz: Double = 1.0,
        // 遅いときの倍率（カウント/rad）。約 7 カウント/度
        val minGain: Double = 400.0,
        // 速いときの倍率（カウント/rad）。約 42 カウント/度
        val maxGain: Double = 2400.0,
        // 倍率がちょうど中間になる速さ（rad/s）。約 46 度/秒
        val midSpeed: Double = 0.8,
        // 倍率が切り替わる幅（速さの自然対数の単位）。小さいほど急に切り替わる
        val gainWidth: Double = 0.5,
        // これより遅い動きは 0（rad/s）。約 0.9 度/秒
        val deadSpeed: Double = 0.015,
        // これより速い動きはそのまま通す（rad/s）。約 2.9 度/秒
        val liveSpeed: Double = 0.05,
        // 1秒あたりの最大移動量（カウント）。センサーの異常値で飛ばないようにする
        val maxCountsPerSecond: Double = 20_000.0,
        // これより長い間隔は，途切れたとみなして捨てる（秒）
        val maxDtSec: Double = 0.1,
    )

    // 生の向き（変化量を足し合わせたもの）
    private var rawX = 0.0
    private var rawY = 0.0

    // ならした向き
    private var smoothX = 0.0
    private var smoothY = 0.0

    // ならした速さ（rad/s）
    private var velocityX = 0.0
    private var velocityY = 0.0

    // 持ち越している端数（カウント）
    private var remainderX = 0.0
    private var remainderY = 0.0

    private var started = false

    // 押し始めなど，前の動きを引き継がないときに呼ぶ
    fun reset() {
        rawX = 0.0
        rawY = 0.0
        smoothX = 0.0
        smoothY = 0.0
        velocityX = 0.0
        velocityY = 0.0
        remainderX = 0.0
        remainderY = 0.0
        started = false
    }

    // dxRad, dyRad: 前回からの向きの変化（右・下が正）。dtSec: 前回からの時間
    fun update(dxRad: Double, dyRad: Double, dtSec: Double): MouseDelta {
        if (!(dtSec > 0.0) || dtSec > params.maxDtSec || !dxRad.isFinite() || !dyRad.isFinite()) {
            return MouseDelta.ZERO
        }
        rawX += dxRad
        rawY += dyRad
        if (!started) {
            started = true
            smoothX = rawX
            smoothY = rawY
            return MouseDelta.ZERO
        }

        // 1€フィルタ：まず速さを推定し，それに応じてならし具合を決める
        val derivativeAlpha = alpha(params.derivativeCutoffHz, dtSec)
        velocityX += derivativeAlpha * ((rawX - smoothX) / dtSec - velocityX)
        velocityY += derivativeAlpha * ((rawY - smoothY) / dtSec - velocityY)
        val cutoff = params.minCutoffHz + params.beta * hypot(velocityX, velocityY)
        val a = alpha(cutoff, dtSec)
        val moveX = a * (rawX - smoothX)
        val moveY = a * (rawY - smoothY)
        smoothX += moveX
        smoothY += moveY

        // 速さに応じた倍率をかける
        val speed = hypot(moveX, moveY) / dtSec
        val scale = gain(speed) * liveness(speed)
        var countsX = moveX * scale
        var countsY = moveY * scale

        // 1回で動ける量に上限をかける（向きは変えない）
        val limit = params.maxCountsPerSecond * dtSec
        val counts = hypot(countsX, countsY)
        if (counts > limit) {
            countsX *= limit / counts
            countsY *= limit / counts
        }

        // 整数にして，端数は次回へ
        remainderX += countsX
        remainderY += countsY
        val outX = remainderX.roundToInt()
        val outY = remainderY.roundToInt()
        remainderX -= outX
        remainderY -= outY
        return MouseDelta(outX, outY)
    }

    // 倍率 g(s)：速さの対数に対するシグモイド関数（minGain〜maxGain の間をなめらかに動く）
    internal fun gain(speed: Double): Double {
        val t = (ln(speed.coerceAtLeast(1e-9)) - ln(params.midSpeed)) / params.gainWidth
        val sigmoid = 1.0 / (1.0 + exp(-t))
        return params.minGain + (params.maxGain - params.minGain) * sigmoid
    }

    // 不感帯：deadSpeed 以下は 0，liveSpeed 以上は 1，その間は smoothstep でつなぐ
    internal fun liveness(speed: Double): Double {
        val t = ((speed - params.deadSpeed) / (params.liveSpeed - params.deadSpeed)).coerceIn(0.0, 1.0)
        return t * t * (3 - 2 * t)
    }

    // 1次ローパスフィルタの係数（カットオフ周波数 cutoffHz，サンプル間隔 dtSec）
    private fun alpha(cutoffHz: Double, dtSec: Double): Double {
        val tau = 1.0 / (2 * PI * cutoffHz)
        return 1.0 / (1.0 + tau / dtSec)
    }
}
