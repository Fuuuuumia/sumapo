package com.bitrice.sumapo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.bitrice.sumapo.hid.KeyStroke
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
class SumapoAppState(hostListOpen: Boolean) {

    // 接続先の一覧を開いている
    var hostListOpen by mutableStateOf(hostListOpen)
        private set

    // 編集モード
    var editing by mutableStateOf(false)
        private set

    // 選択中のスライドソフト
    var app by mutableStateOf(SlideApp.GOOGLE_SLIDES)
        private set

    var openMenu by mutableStateOf<TopBarMenu?>(null)
        private set

    // 発表者メモ（Markdown）
    var memo by mutableStateOf(TextFieldValue())

    private val memoPages by derivedStateOf { parseMemo(memo.text) }
    private var requestedPage by mutableIntStateOf(0)

    // 編集でページが減っても範囲からはみ出さないようにする
    private val memoPageIndex get() = requestedPage.coerceIn(0, memoPages.lastIndex.coerceAtLeast(0))

    private var cursorMode by mutableStateOf(false)
    private var panelTab by mutableStateOf<PresenterTab?>(null)

    // ポインター召喚ボタンを押している
    var pointerActive by mutableStateOf(false)
        private set

    // 切替ボタンでポインターを出したままにしている。PC 側の状態は分からないので，送ったキーから推測している
    private var pointerToggled = false

    // オンにしている操作（ぼかしなど）。PC 側の状態は分からないので，送ったキーから推測している
    private var activeActions by mutableStateOf(emptySet<SlideAction>())

    fun presenterUiState(connection: ConnectionInfo) = PresenterUiState(
        connection = connection,
        app = app,
        openMenu = openMenu,
        memoPages = memoPages,
        memoPageIndex = memoPageIndex,
        pointerEnabled = SlideAction.LASER in app.shortcuts,
        pointerActive = pointerActive,
        selectedTab = panelTab ?: PresenterTab.CURSOR.takeIf { cursorMode },
        cursorMode = cursorMode,
        disabledTabs = app.disabledTabs(),
        panel = panelTab?.let { app.panelState(it, activeActions) },
    )

    // connected: PC に接続済みか。未接続のときにキーを送ろうとしたら onNotConnected を呼ぶ
    fun onEvent(
        event: UiEvent,
        connected: Boolean,
        sendKey: (KeyStroke) -> Unit,
        onNotConnected: () -> Unit,
    ) {
        when (event) {
            UiEvent.HostClick -> {
                openMenu = null
                hostListOpen = true
            }
            UiEvent.AppMenuClick -> toggleMenu(TopBarMenu.APP_SELECT)
            UiEvent.MoreClick -> toggleMenu(TopBarMenu.MORE)
            UiEvent.SettingsClick -> openMenu = TopBarMenu.SETTINGS
            UiEvent.DismissMenu -> openMenu = null
            is UiEvent.SelectApp -> {
                // 前のソフトのポインターを出したままにしない
                releasePointer(sendKey)
                if (event.app != app) {
                    if (pointerToggled) togglePointer(sendKey)
                    activeActions = emptySet()
                }
                app = event.app
                openMenu = null
            }
            UiEvent.ToggleEditMode -> {
                editing = !editing
                openMenu = null
            }

            UiEvent.PrevMemoPage -> requestedPage = memoPageIndex - 1
            UiEvent.NextMemoPage -> requestedPage = memoPageIndex + 1

            is UiEvent.PointerPress -> when {
                !event.pressed -> releasePointer(sendKey)
                !connected -> onNotConnected()
                else -> app.shortcuts[SlideAction.LASER]?.let {
                    // ON と OFF が同じキーのソフトがあるので，すでに出ているときに送ると消えてしまう
                    if (!pointerToggled) sendKey(it.on)
                    pointerActive = true
                }
            }

            UiEvent.PointerToggle -> when {
                !connected -> onNotConnected()
                else -> togglePointer(sendKey)
            }

            is UiEvent.TabClick -> {
                if (event.tab == PresenterTab.CURSOR) {
                    cursorMode = !cursorMode
                    panelTab = null
                } else {
                    panelTab = event.tab.takeIf { it != panelTab }
                }
            }
            is UiEvent.PanelItemClick -> {
                val action = panelTab?.let { app.panelActions(it).getOrNull(event.index) } ?: return
                if (!connected) return onNotConnected()
                runAction(action, sendKey)
                panelTab = null
            }
            UiEvent.DismissPanel -> panelTab = null
        }
    }

    // 接続状態が変わったとき
    fun onConnectionChanged(connected: Boolean) {
        if (connected) {
            hostListOpen = false
        } else {
            pointerActive = false
            pointerToggled = false
            activeActions = emptySet()
        }
    }

    // 「戻る」で閉じるものがあるか
    val canGoBack: Boolean
        get() = openMenu != null || hostListOpen || editing || panelTab != null

    // 手前にあるものから1つ閉じる
    fun goBack() {
        when {
            openMenu != null -> openMenu = null
            hostListOpen -> hostListOpen = false
            editing -> editing = false
            else -> panelTab = null
        }
    }

    private fun toggleMenu(menu: TopBarMenu) {
        openMenu = menu.takeIf { it != openMenu }
        // パネルとメニューが重ならないようにする
        panelTab = null
    }

    private fun releasePointer(sendKey: (KeyStroke) -> Unit) {
        if (!pointerActive) return
        pointerActive = false
        // 切替ボタンで出しているなら，離しても出したままにする
        if (!pointerToggled) app.shortcuts[SlideAction.LASER]?.off?.let(sendKey)
    }

    private fun togglePointer(sendKey: (KeyStroke) -> Unit) {
        val laser = app.shortcuts[SlideAction.LASER] ?: return
        pointerToggled = !pointerToggled
        // 縦長のボタンを押している間は出たままなので，キーは離したときに必要なら送る
        if (pointerActive) return
        sendKey(if (pointerToggled) laser.on else laser.off ?: laser.on)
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
            // 黒画面と白画面は同時にはオンにならない
            if (action in ScreenActions) activeActions -= ScreenActions
            activeActions += action
        }
    }

    companion object {
        private val ScreenActions = setOf(SlideAction.BLACK_SCREEN, SlideAction.WHITE_SCREEN)

        // 画面が作り直されても（ダークモードの切り替えなど）メモや表示を失わないように保存する
        val Saver = listSaver<SumapoAppState, Any>(
            save = {
                listOf(
                    it.hostListOpen,
                    it.editing,
                    it.app.name,
                    it.memo.text,
                    it.memo.selection.start,
                    it.memo.selection.end,
                    it.requestedPage,
                    it.panelTab?.name.orEmpty(),
                    it.activeActions.joinToString(",") { action -> action.name },
                    it.cursorMode,
                )
            },
            restore = { saved ->
                SumapoAppState(hostListOpen = saved[0] as Boolean).apply {
                    editing = saved[1] as Boolean
                    app = SlideApp.valueOf(saved[2] as String)
                    memo = TextFieldValue(
                        text = saved[3] as String,
                        selection = TextRange(saved[4] as Int, saved[5] as Int),
                    )
                    requestedPage = saved[6] as Int
                    panelTab = PresenterTab.entries.find { it.opensPanel && it.name == saved[7] }
                    cursorMode = saved.getOrNull(9) as? Boolean ?: (saved[7] == PresenterTab.CURSOR.name)
                    val active = (saved[8] as String).split(",")
                    activeActions = SlideAction.entries.filter { it.name in active }.toSet()
                }
            },
        )
    }
}

@Composable
fun rememberSumapoAppState(connected: Boolean): SumapoAppState =
    rememberSaveable(saver = SumapoAppState.Saver) {
        // まだ接続していなければ，接続先の一覧から始める
        SumapoAppState(hostListOpen = !connected)
    }
