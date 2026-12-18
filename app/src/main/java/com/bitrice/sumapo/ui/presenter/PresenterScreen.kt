package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.memo.MemoPage
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.UiEvent
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// 発表者画面に表示する内容
data class PresenterUiState(
    val connection: ConnectionInfo = ConnectionInfo(),
    val app: SlideApp = SlideApp.CANVA,
    val openMenu: TopBarMenu? = null,

    // 発表者メモ
    val memoPages: List<MemoPage> = emptyList(),
    val memoPageIndex: Int = 0,

    // ポインターを表示中
    val pointerActive: Boolean = false,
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
) {
    ScreenScaffold(modifier) {
        // メモ
        MemoArea(
            pages = state.memoPages,
            pageIndex = state.memoPageIndex,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 22.dp, end = 96.dp, top = 128.dp, bottom = 156.dp),
        )

        // ポインター召喚
        PointerButton(
            active = state.pointerActive,
            onPressChange = { onEvent(UiEvent.PointerPress(it)) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxHeight()
                .padding(end = 14.dp, top = 128.dp, bottom = 150.dp),
        )

        // メモのページ切り替え（2ページ以上あるときだけ）
        if (state.memoPages.size >= 2) {
            MemoPageButtons(
                canPrev = state.memoPageIndex > 0,
                canNext = state.memoPageIndex < state.memoPages.lastIndex,
                onPrev = { onEvent(UiEvent.PrevMemoPage) },
                onNext = { onEvent(UiEvent.NextMemoPage) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 92.dp),
            )
        }

        // ストップウォッチ
        StopwatchPill(
            state = stopwatch,
            modifier = Modifier.padding(start = 12.dp, top = 68.dp),
        )

        // 下部タブ
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
                .height(64.dp)
                .glass(RoundedCornerShape(32.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf("カーソル", "画面", "タイマー", "演出").forEach { label ->
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text(label, color = SumapoColors.TextPrimary, fontSize = 10.sp)
                }
            }
        }

        // 上部バーとメニュー（一番上に重ねる）
        TopBarLayer(
            connection = state.connection,
            app = state.app,
            openMenu = state.openMenu,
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
