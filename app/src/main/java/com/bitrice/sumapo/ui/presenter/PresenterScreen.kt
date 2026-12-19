package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.memo.MemoPage
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.UiEvent
import com.bitrice.sumapo.ui.control.PointerPosition
import com.bitrice.sumapo.ui.theme.SumapoColors

// 発表者画面に表示する内容
data class PresenterUiState(
    val connection: ConnectionInfo = ConnectionInfo(),
    val app: SlideApp = SlideApp.CANVA,
    val openMenu: TopBarMenu? = null,

    // 発表者メモ
    val memoPages: List<MemoPage> = emptyList(),
    val memoPageIndex: Int = 0,

    // 選択中のソフトでポインターを使えるか
    val pointerEnabled: Boolean = true,
    // ポインターを表示中
    val pointerActive: Boolean = false,
    val pointerPosition: PointerPosition = PointerPosition.RIGHT,

    // 下部タブ。null ならどれも選んでいない（メモ表示）
    val selectedTab: PresenterTab? = null,
    val cursorMode: Boolean = selectedTab == PresenterTab.CURSOR,
    // 選択中のソフトでは使えないタブ
    val disabledTabs: Set<PresenterTab> = emptySet(),
    // 開いているパネル（画面／タイマー／演出のタブを選んでいるとき）
    val panel: PanelState? = null,
)

// 発表者モードの画面
//
// 位置は HTML モック（390×844）の値をそのまま dp にしている
@Composable
fun PresenterScreen(
    state: PresenterUiState,
    onEvent: (UiEvent) -> Unit,
    modifier: Modifier = Modifier,
    stopwatch: StopwatchState = rememberStopwatchState(),
    settingsMenu: @Composable (Modifier) -> Unit = {},
    // カーソルタブを選んだとき，メモの代わりに出す操作部品
    cursorPad: @Composable (Modifier) -> Unit = {},
) {
    val cursorMode = state.cursorMode
    val panel = state.panel?.takeIf { state.selectedTab?.opensPanel == true }

    val left = state.pointerPosition == PointerPosition.LEFT
    val right = state.pointerPosition == PointerPosition.RIGHT
    val memoRight = if (right) 96.dp else 22.dp

    ScreenScaffold(modifier) {
        // メモ（カーソルタブではカーソルの操作部品）
        if (cursorMode) {
            cursorPad(
                Modifier
                    .fillMaxSize()
                    .absolutePadding(
                        left = if (left) 90.dp else 12.dp,
                        right = if (right) 90.dp else 12.dp,
                        top = 128.dp, bottom = 92.dp,
                    ),
            )
        } else {
            MemoArea(
                pages = state.memoPages,
                pageIndex = state.memoPageIndex,
                modifier = Modifier
                    .fillMaxSize()
                    .absolutePadding(
                        left = if (left) 96.dp else 22.dp,
                        right = memoRight,
                        top = 128.dp, bottom = 156.dp,
                    ),
            )
        }

        // ポインター召喚
        if (left || right) {
            PointerButton(
                enabled = state.pointerEnabled,
                active = state.pointerActive,
                onPressChange = { onEvent(UiEvent.PointerPress(it)) },
                modifier = Modifier
                    .align(if (left) AbsoluteAlignment.TopLeft else AbsoluteAlignment.TopRight)
                    .fillMaxHeight()
                    .padding(start = 14.dp, end = 14.dp, top = 128.dp, bottom = 92.dp),
            )
        }

        // メモのページ切り替え（2ページ以上あるときだけ）
        if (state.memoPages.size >= 2 && panel == null && !cursorMode) {
            MemoPageButtons(
                canPrev = state.memoPageIndex > 0,
                canNext = state.memoPageIndex < state.memoPages.lastIndex,
                onPrev = { onEvent(UiEvent.PrevMemoPage) },
                onNext = { onEvent(UiEvent.NextMemoPage) },
                modifier = Modifier
                    .align(AbsoluteAlignment.BottomRight)
                    .absolutePadding(right = memoRight, bottom = 92.dp),
            )
        }

        // ストップウォッチとポインター切替
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 68.dp)
                .height(46.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StopwatchPill(state = stopwatch)
            PointerToggleButton(
                enabled = state.pointerEnabled,
                connected = state.connection.status == ConnectionStatus.CONNECTED,
                onClick = { onEvent(UiEvent.PointerToggle) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        // パネル（外をタップしたら閉じる）
        if (panel != null) {
            DismissLayer(
                onDismiss = { onEvent(UiEvent.DismissPanel) },
                modifier = Modifier
                    .matchParentSize()
                    .background(SumapoColors.Scrim),
            )
            val tabs = PresenterTab.entries
            ShortcutPanel(
                state = panel,
                onItemClick = { onEvent(UiEvent.PanelItemClick(it)) },
                // 端のタブにつながるときは，その側の角を丸めない
                squareBottomStart = state.selectedTab == tabs.first(),
                squareBottomEnd = state.selectedTab == tabs.last(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    // 左右は下部タブの内側の端（12dp＋余白 6dp）にそろえる
                    .padding(start = 18.dp, end = 18.dp, top = 128.dp, bottom = 88.dp),
            )
        }

        // 下部タブ
        BottomTabBar(
            selected = state.selectedTab,
            cursorMode = cursorMode,
            disabled = state.disabledTabs,
            panelOpen = panel != null,
            onSelect = { onEvent(UiEvent.TabClick(it)) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
        )

        // 上部バーとメニュー（一番上に重ねる）
        TopBarLayer(
            connection = state.connection,
            app = state.app,
            openMenu = state.openMenu,
            editing = false,
            settingsMenu = settingsMenu,
            onEvent = onEvent,
        )
    }
}

@Composable
private fun MemoArea(pages: List<MemoPage>, pageIndex: Int, modifier: Modifier = Modifier) {
    val page = pages.getOrNull(pageIndex)
    if (page == null) {
        Text(
            text = "メモがありません",
            color = SumapoColors.TextSecondary,
            fontSize = 12.sp,
            modifier = modifier,
        )
        return
    }
    MemoView(
        page = page,
        pageIndex = pageIndex,
        pageCount = pages.size,
        modifier = modifier.verticalScroll(rememberScrollState()),
    )
}
