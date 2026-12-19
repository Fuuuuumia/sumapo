package com.bitrice.sumapo.stopwatch

import java.util.Locale

// 発表の経過時間を測るストップウォッチ（スマホの中だけで動き，PC には何も送らない）
//
// 時刻は呼び出し側から渡す（ミリ秒。SystemClock.elapsedRealtime() など）
data class Stopwatch(
    // 一時停止するまでに測った時間
    val accumulatedMillis: Long = 0,
    // 動いているときの開始時刻。止まっていれば null
    val startedAt: Long? = null,
) {
    val isRunning: Boolean get() = startedAt != null

    // 一度も動かしていない（またはリセットした）状態
    val isIdle: Boolean get() = !isRunning && accumulatedMillis == 0L

    // リセットできるのは，止まっていて時間が残っているときだけ（計測中の誤操作を防ぐ）
    val canReset: Boolean get() = !isRunning && accumulatedMillis > 0

    fun elapsedMillis(now: Long): Long =
        accumulatedMillis + (startedAt?.let { (now - it).coerceAtLeast(0) } ?: 0)

    // スタートと一時停止を切り替える
    fun toggle(now: Long): Stopwatch =
        if (isRunning) Stopwatch(accumulatedMillis = elapsedMillis(now))
        else copy(startedAt = now)

    fun reset(): Stopwatch = Stopwatch()
}

// 経過時間を 分:秒:1/100秒 にする（60分を超えたら分の桁が増える）
fun formatStopwatch(millis: Long): String {
    val m = millis.coerceAtLeast(0)
    return String.format(Locale.ROOT, "%02d:%02d:%02d", m / 60_000, m / 1000 % 60, m / 10 % 100)
}
