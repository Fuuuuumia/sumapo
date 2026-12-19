package com.bitrice.sumapo.ui.presenter

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.stopwatch.Stopwatch
import com.bitrice.sumapo.stopwatch.formatStopwatch
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// ストップウォッチの状態を画面に持たせるためのもの
@Stable
class StopwatchState(initial: Stopwatch, private val clock: () -> Long) {
    var value by mutableStateOf(initial)
        private set

    fun now(): Long = clock()

    fun toggle() {
        value = value.toggle(clock())
    }

    fun reset() {
        if (!value.canReset) return
        value = value.reset()
    }
}

@Composable
fun rememberStopwatchState(initial: Stopwatch = Stopwatch()): StopwatchState =
    rememberSaveable(saver = StopwatchSaver) { StopwatchState(initial, SystemClock::elapsedRealtime) }

// 画面が作り直されても計測を続けられるように保存する（-1 は止まっている）
private val StopwatchSaver = listSaver<StopwatchState, Long>(
    save = { listOf(it.value.accumulatedMillis, it.value.startedAt ?: -1L) },
    restore = { (accumulated, startedAt) ->
        StopwatchState(Stopwatch(accumulated, startedAt.takeIf { it >= 0 }), SystemClock::elapsedRealtime)
    },
)

// 経過時間の表示（左端にスタート／一時停止，右端にリセットボタン）
//
// 押し間違えないように，2つのボタンは時間を挟んで両端に離す
@Composable
fun StopwatchPill(state: StopwatchState, modifier: Modifier = Modifier) {
    val stopwatch = state.value
    var now by remember { mutableLongStateOf(state.now()) }

    // 動いている間は画面の更新ごとに時刻を取り直す
    LaunchedEffect(stopwatch.isRunning) {
        while (stopwatch.isRunning) {
            withFrameMillis { }
            now = state.now()
        }
    }

    Row(
        modifier = modifier
            .height(56.dp)
            .glass(CircleShape)
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        RoundIconButton(
            icon = if (stopwatch.isRunning) SumapoIcons.Pause else SumapoIcons.Play,
            contentDescription = if (stopwatch.isRunning) "一時停止" else "スタート",
            iconSize = 18.dp,
            background = if (stopwatch.isRunning) SumapoColors.White10 else SumapoColors.Accent.copy(alpha = 0.22f),
            tint = if (stopwatch.isRunning) Color.White else SumapoColors.Accent,
            onClick = {
                now = state.now()
                state.toggle()
            },
        )
        Text(
            text = formatStopwatch(stopwatch.elapsedMillis(now)),
            color = if (stopwatch.isRunning) Color.White else SumapoColors.TextSecondary,
            fontSize = 30.sp,
            fontWeight = FontWeight.SemiBold,
            // 数字の幅をそろえて，桁が変わっても表示が揺れないようにする
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
        RoundIconButton(
            icon = SumapoIcons.Reset,
            contentDescription = "リセット",
            iconSize = 20.dp,
            background = SumapoColors.White10,
            tint = Color.White,
            enabled = stopwatch.canReset,
            onClick = state::reset,
        )
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    iconSize: Dp,
    background: Color,
    tint: Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(iconSize))
    }
}
