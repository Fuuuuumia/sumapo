package com.bitrice.sumapo.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.bitrice.sumapo.data.SavedMemo
import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.memo.pageIndexAt
import com.bitrice.sumapo.memo.parseMemo
import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.presenter.ConnectionInfo
import com.bitrice.sumapo.ui.presenter.PresenterTab
import com.bitrice.sumapo.ui.presenter.PresenterUiState
import com.bitrice.sumapo.ui.presenter.TopBarMenu
import com.bitrice.sumapo.ui.presenter.disabledTabs
import com.bitrice.sumapo.ui.presenter.isToggle
import com.bitrice.sumapo.ui.presenter.panelActions
import com.bitrice.sumapo.ui.presenter.panelState

// アプリ全体の画面の状態。UiEvent を受け取って状態を変え，必要ならキーを送る
@Stable
class SumapoAppState(
    openHostMenu: Boolean,
    savedProfile: String? = null,
    initialMemo: String = "",
    initialPage: Int = 0,
    initialCursorMode: Boolean = false,
) {

    // 編集モード
    var editing by mutableStateOf(false)
        private set

    // 選択中のスライドソフト
    var app by mutableStateOf(
        SlideApp.entries.find { it.name == savedProfile } ?: SlideApp.GOOGLE_SLIDES,
    )
        private set

    // 未接続で起動したときは，接続先メニューを開いた状態から始める
    var openMenu by mutableStateOf(if (openHostMenu) TopBarMenu.HOST_SELECT else null)
        private set

    // 発表者メモ（Markdown）
    var memo by mutableStateOf(TextFieldValue(initialMemo))

    private val memoPages by derivedStateOf { parseMemo(memo.text) }
    private var requestedPage by mutableIntStateOf(initialPage.coerceIn(0, memoPages.lastIndex.coerceAtLeast(0)))

    // 編集でページが減っても範囲からはみ出さないようにする
    private val memoPageIndex get() = requestedPage.coerceIn(0, memoPages.lastIndex.coerceAtLeast(0))

    internal fun memoSnapshot() = SavedMemo(
        text = memo.text,
        page = if (editing) memoPages.pageIndexAt(memo.selection.start) else memoPageIndex,
    )

    var cursorMode by mutableStateOf(initialCursorMode)
        private set
    private var panelTab by mutableStateOf<PresenterTab?>(null)
    private var focusedItem by mutableStateOf<Int?>(null)
    // ポインター召喚ボタンを押している（この間だけジャイロでカーソルを動かす）
    var pointerActive by mutableStateOf(false)
        private set

    private var activeActions by mutableStateOf(emptySet<SlideAction>())

    fun presenterUiState(connection: ConnectionInfo) = PresenterUiState(
        connection = connection,
        app = app,
        openMenu = openMenu,
        memoPages = memoPages,
        memoPageIndex = memoPageIndex,
        pointerActive = pointerActive,
        selectedTab = panelTab ?: PresenterTab.CURSOR.takeIf { cursorMode },
        cursorMode = cursorMode,
        disabledTabs = app.disabledTabs(),
        panel = panelTab?.let { app.panelState(it, activeActions)?.copy(focusedIndex = focusedItem) },
    )

    // connected: PC に接続済みか。未接続のときにキーを送ろうとしたら onNotConnected を呼ぶ
    fun onEvent(
        event: UiEvent,
        connected: Boolean,
        sendKey: (KeyStroke) -> Unit,
        onNotConnected: () -> Unit,
    ) {
        when (event) {
            UiEvent.HostClick -> toggleMenu(TopBarMenu.HOST_SELECT)
            UiEvent.AppMenuClick -> toggleMenu(TopBarMenu.APP_SELECT)
            UiEvent.MoreClick -> toggleMenu(TopBarMenu.MORE)
            UiEvent.SettingsClick -> openMenu = TopBarMenu.SETTINGS
            UiEvent.DismissMenu -> openMenu = null
            is UiEvent.SelectApp -> {
                // 前のソフトのポインターを出したままにしない
                releasePointer(sendKey)
                if (event.app != app) activeActions = emptySet()
                app = event.app
                panelTab = null
                openMenu = null
            }
            UiEvent.ToggleEditMode -> {
                if (editing) {
                    finishEditing()
                } else {
                    if (memoPages.pageIndexAt(memo.selection.start) != memoPageIndex) {
                        memo = memo.copy(selection = TextRange(memoPages[memoPageIndex].startOffset))
                    }
                    editing = true
                }
                openMenu = null
            }

            UiEvent.PrevMemoPage -> requestedPage = (memoPageIndex - 1).coerceAtLeast(0)
            UiEvent.NextMemoPage -> requestedPage = (memoPageIndex + 1).coerceAtMost(memoPages.lastIndex.coerceAtLeast(0))

            is UiEvent.PointerPress -> when {
                !event.pressed -> releasePointer(sendKey)
                !connected -> onNotConnected()
                else -> {
                    app.shortcuts[SlideAction.LASER]?.on?.let(sendKey)
                    pointerActive = true
                }
            }

            is UiEvent.TabClick -> {
                if (event.tab == PresenterTab.CURSOR) {
                    cursorMode = !cursorMode
                    panelTab = null
                } else {
                    panelTab = event.tab.takeIf { it != panelTab && app.panelActions(it).isNotEmpty() }
                }
            }
            is UiEvent.Slide -> {
                panelTab = event.tab
                focusedItem = event.item
            }
            UiEvent.SlideEnd -> {
                val index = focusedItem ?: return
                focusedItem = null
                runPanelItem(index, connected, sendKey, onNotConnected)
            }
            UiEvent.SlideCancel -> focusedItem = null
            is UiEvent.PanelItemClick -> runPanelItem(event.index, connected, sendKey, onNotConnected)
            UiEvent.DismissPanel -> panelTab = null
        }
    }

    // 接続状態が変わったとき
    fun onConnectionChanged(connected: Boolean) {
        if (connected) {
            // つながったら接続先メニューを閉じる
            if (openMenu == TopBarMenu.HOST_SELECT) openMenu = null
        } else {
            pointerActive = false
            activeActions = emptySet()
        }
    }

    val canGoBack: Boolean
        get() = openMenu != null || editing || panelTab != null

    fun goBack() {
        when {
            openMenu != null -> openMenu = null
            editing -> finishEditing()
            else -> panelTab = null
        }
    }

    private fun finishEditing() {
        requestedPage = memoPages.pageIndexAt(memo.selection.start)
        memo = memo.copy(composition = null)
        editing = false
    }

    private fun toggleMenu(menu: TopBarMenu) {
        openMenu = menu.takeIf { it != openMenu }
        // パネルとメニューが重ならないようにする
        panelTab = null
    }

    private fun releasePointer(sendKey: (KeyStroke) -> Unit) {
        if (!pointerActive) return
        pointerActive = false
        app.shortcuts[SlideAction.LASER]?.off?.let(sendKey)
    }

    private fun runPanelItem(
        index: Int,
        connected: Boolean,
        sendKey: (KeyStroke) -> Unit,
        onNotConnected: () -> Unit,
    ) {
        val action = panelTab?.let { app.panelActions(it).getOrNull(index) } ?: return
        if (!connected) return onNotConnected()
        runAction(action, sendKey)
        panelTab = null
    }

    private fun runAction(action: SlideAction, sendKey: (KeyStroke) -> Unit) {
        val shortcut = app.shortcuts.getValue(action)
        if (!action.isToggle) {
            sendKey(shortcut.on)
            return
        }
        if (action in activeActions) {
            // 解除用のキーがなければ，同じキーをもう一度送って元に戻す
            sendKey(shortcut.off ?: shortcut.on)
            activeActions -= action
        } else {
            sendKey(shortcut.on)
            activeActions += action
        }
    }

    companion object {
        // 本文は DataStore から取得し、サイズ制限のある Bundle には入れない。
        internal fun saverFor(initial: SumapoAppState) = listSaver<SumapoAppState, Any>(
            save = {
                listOf(
                    it.editing,
                    it.memo.selection.start,
                    it.memo.selection.end,
                    it.panelTab?.name.orEmpty(),
                    it.activeActions.joinToString(",") { action -> action.name },
                )
            },
            restore = { saved ->
                initial.apply {
                    openMenu = null
                    editing = saved[0] as Boolean
                    memo = memo.copy(selection = TextRange(saved[1] as Int, saved[2] as Int))
                    panelTab = PresenterTab.entries.find {
                        it.name == saved[3] && app.panelActions(it).isNotEmpty()
                    }
                    val active = (saved[4] as String).split(",")
                    activeActions = SlideAction.entries.filter { it.name in active }.toSet()
                }
            },
        )
    }
}
