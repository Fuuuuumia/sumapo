package com.bitrice.sumapo.ui.presenter

import android.os.SystemClock
import androidx.compose.runtime.Composable
import com.bitrice.sumapo.ui.control.PadSettings
import com.bitrice.sumapo.ui.control.Trackpad
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import com.bitrice.sumapo.memo.parseMemo
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.stopwatch.Stopwatch
import com.bitrice.sumapo.ui.edit.EditModeScreen

// HTML モック（01〜10）と同じ状態を Android Studio のプレビューで確認するためのもの

private val sampleMemo = """
    # つかみ
    - 自己紹介（名前・学年）
    - 「発表中、PCまで戻ってスライドを送ったことありますか？」と問いかける

    # デモ
    - 音量ボタンでスライド送り
    - 図を指す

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
// パネルの項目は下から順に並べる
private val screenPanel = PanelState(
    title = "画面",
    items = listOf(
        PanelItem("ぼかし", "B"),
        PanelItem("カーテンコール", "U"),
    ),
    focusedIndex = 0,
)

private val timerPanel = PanelState(
    title = "タイマー（Canva標準）",
    items = (1..9).map { PanelItem("$it 分", "$it") },
    focusedIndex = 4,
)

private val effectPanel = PanelState(
    title = "演出（マジックショートカット）",
    items = listOf(
        PanelItem("クワイエット（解除）", "Q", active = true),
        PanelItem("バブル", "O"),
        PanelItem("紙吹雪", "C"),
        PanelItem("ドラムロール", "D"),
        PanelItem("マイクドロップ", "M"),
        PanelItem("ジングルベル", "?"),
    ),
    focusedIndex = 2,
)

@Composable
private fun Presenter(state: PresenterUiState, elapsedMillis: Long = 0, running: Boolean = false) {
    val now = SystemClock.elapsedRealtime()
    val stopwatch = if (running) Stopwatch(startedAt = now - elapsedMillis) else Stopwatch(accumulatedMillis = elapsedMillis)
    PresenterScreen(
        state = state,
        onEvent = {},
        stopwatch = rememberStopwatchState(stopwatch),
        settingsMenu = { SettingsMenu(PadSettings(), {}, it) },
        trackpad = { Trackpad(modifier = it) },
    )
}

@Preview(name = "設定", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewSettings() =
    Presenter(sampleState.copy(selectedTab = PresenterTab.PAD, openMenu = TopBarMenu.SETTINGS))

@Preview(name = "パッド", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewPad() = Presenter(sampleState.copy(selectedTab = PresenterTab.PAD))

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

@Preview(name = "03 画面パネル", widthDp = 390, heightDp = 844)
@Composable
private fun Preview03PanelScreen() = Presenter(
    sampleState.copy(selectedTab = PresenterTab.SCREEN, panel = screenPanel),
    elapsedMillis = 204_570,
    running = true,
)

@Preview(name = "04 タイマーパネル", widthDp = 390, heightDp = 844)
@Composable
private fun Preview04PanelTimer() = Presenter(
    sampleState.copy(selectedTab = PresenterTab.TIMER, panel = timerPanel),
    elapsedMillis = 204_570,
    running = true,
)

@Preview(name = "05 演出パネル", widthDp = 390, heightDp = 844)
@Composable
private fun Preview05PanelEffect() = Presenter(
    sampleState.copy(selectedTab = PresenterTab.EFFECT, panel = effectPanel),
    elapsedMillis = 204_570,
    running = true,
)

@Preview(name = "スライド移動", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewSlideNavigation() = Presenter(
    sampleState.copy(
        app = SlideApp.POWERPOINT,
        disabledTabs = SlideApp.POWERPOINT.disabledTabs(),
        selectedTab = PresenterTab.SLIDES,
        panel = SlideApp.POWERPOINT.panelState(PresenterTab.SLIDES, emptySet()),
    ),
)

@Preview(name = "切り替え", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewSwitch() = Presenter(
    sampleState.copy(
        app = SlideApp.POWERPOINT,
        disabledTabs = SlideApp.POWERPOINT.disabledTabs(),
        selectedTab = PresenterTab.SWITCH,
        panel = SlideApp.POWERPOINT.panelState(PresenterTab.SWITCH, emptySet()),
    ),
)

@Preview(name = "使えないタブ（グレーアウト）", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDisabledTab() =
    Presenter(sampleState.copy(app = SlideApp.POWERPOINT, disabledTabs = SlideApp.POWERPOINT.disabledTabs()))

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

@Preview(name = "カラー選択", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewColorSelect() = Presenter(sampleState.copy(openMenu = TopBarMenu.COLOR))

@Preview(name = "10 編集モード", widthDp = 390, heightDp = 844)
@Composable
private fun Preview10Edit() = EditModeScreen(
    memo = TextFieldValue(sampleMemo),
    onMemoChange = {},
    onDone = {},
)
