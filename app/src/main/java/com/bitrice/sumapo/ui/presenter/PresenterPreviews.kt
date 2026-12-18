package com.bitrice.sumapo.ui.presenter

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.stopwatch.Stopwatch

// HTML モック（01〜10）と同じ状態を Android Studio のプレビューで確認するためのもの

private val sampleState = PresenterUiState(
    connection = ConnectionInfo(ConnectionStatus.CONNECTED, "MY-LAPTOP"),
    app = SlideApp.CANVA,
)

// running: 動いている途中の表示にする（モック 01〜07）
@Composable
private fun Presenter(state: PresenterUiState, elapsedMillis: Long = 0, running: Boolean = false) {
    val now = SystemClock.elapsedRealtime()
    val stopwatch = if (running) Stopwatch(startedAt = now - elapsedMillis) else Stopwatch(accumulatedMillis = elapsedMillis)
    PresenterScreen(state = state, onEvent = {}, stopwatch = rememberStopwatchState(stopwatch))
}

@Preview(name = "01 発表者モード", widthDp = 390, heightDp = 844)
@Composable
private fun Preview01Presenter() = Presenter(sampleState, elapsedMillis = 204_570, running = true)

@Preview(name = "未接続", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDisconnected() = Presenter(PresenterUiState())

@Preview(name = "接続中", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewConnecting() =
    Presenter(PresenterUiState(connection = ConnectionInfo(ConnectionStatus.CONNECTING, "MY-LAPTOP")))

@Preview(name = "08 メニュー", widthDp = 390, heightDp = 844)
@Composable
private fun Preview08Menu() = Presenter(sampleState.copy(openMenu = TopBarMenu.MORE))

@Preview(name = "09 ソフト選択", widthDp = 390, heightDp = 844)
@Composable
private fun Preview09AppSelect() = Presenter(sampleState.copy(openMenu = TopBarMenu.APP_SELECT))
