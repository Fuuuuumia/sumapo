package com.bitrice.sumapo.ui.presenter

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.bitrice.sumapo.memo.parseMemo
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.stopwatch.Stopwatch

// HTML モック（01〜10）と同じ状態を Android Studio のプレビューで確認するためのもの

private val sampleMemo = """
    # つかみ
    - 自己紹介（名前・学年）
    - 「発表中、PCまで戻ってスライドを送ったことありますか？」と問いかける

    # デモ
    - 音量ボタンでスライド送り
    - ポインター召喚で図を指す

    ## 締め
    - 最後に演出（紙吹雪）

    # まとめ
    - 専用ソフト不要（標準のBluetooth入力機器として認識）
    - 今後：ジャイロ操作、ショートカットの拡充
""".trimIndent()

private val sampleState = PresenterUiState(
    connection = ConnectionInfo(ConnectionStatus.CONNECTED, "MY-LAPTOP"),
    app = SlideApp.CANVA,
    memoPages = parseMemo(sampleMemo),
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

@Preview(name = "02 発表者モード メモ2", widthDp = 390, heightDp = 844)
@Composable
private fun Preview02PresenterMemo2() =
    Presenter(sampleState.copy(memoPageIndex = 1), elapsedMillis = 310_320, running = true)

@Preview(name = "未接続", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDisconnected() = Presenter(PresenterUiState())

@Preview(name = "接続中", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewConnecting() =
    Presenter(PresenterUiState(connection = ConnectionInfo(ConnectionStatus.CONNECTING, "MY-LAPTOP")))

@Preview(name = "使えないタブ（グレーアウト）", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDisabledTab() =
    Presenter(sampleState.copy(selectedTab = PresenterTab.TIMER, disabledTabs = setOf(PresenterTab.SCREEN)))

@Preview(name = "07 ポインター召喚中", widthDp = 390, heightDp = 844)
@Composable
private fun Preview07Pointer() =
    Presenter(sampleState.copy(pointerActive = true), elapsedMillis = 204_570, running = true)

@Preview(name = "08 メニュー", widthDp = 390, heightDp = 844)
@Composable
private fun Preview08Menu() = Presenter(sampleState.copy(openMenu = TopBarMenu.MORE))

@Preview(name = "09 ソフト選択", widthDp = 390, heightDp = 844)
@Composable
private fun Preview09AppSelect() = Presenter(sampleState.copy(openMenu = TopBarMenu.APP_SELECT))
