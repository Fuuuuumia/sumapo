package com.bitrice.sumapo.ui

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.text.input.TextFieldValue
import com.bitrice.sumapo.hid.KeyCode
import com.bitrice.sumapo.hid.KeyModifier
import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.presenter.ConnectionInfo
import com.bitrice.sumapo.ui.presenter.PresenterTab
import com.bitrice.sumapo.ui.presenter.TopBarMenu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SumapoAppStateTest {

    @Test
    fun cursorTabTogglesTrackpadAndKeepsItAfterSettings() {
        val cursor = UiEvent.TabClick(PresenterTab.CURSOR)
        send(cursor)
        assertEquals(PresenterTab.CURSOR, ui.selectedTab)
        assertNull(ui.panel)
        send(UiEvent.MoreClick, UiEvent.SettingsClick)
        assertEquals(TopBarMenu.SETTINGS, ui.openMenu)
        state.goBack()
        assertNull(ui.openMenu)
        assertEquals(PresenterTab.CURSOR, ui.selectedTab)
        send(cursor)
        assertNull(ui.selectedTab)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun cursorStaysOnAcrossPanelChangesAndDismissals() {
        val cursor = UiEvent.TabClick(PresenterTab.CURSOR)
        val screen = UiEvent.TabClick(PresenterTab.SCREEN)
        send(cursor, screen)
        assertTrue(ui.cursorMode)
        assertEquals(PresenterTab.SCREEN, ui.selectedTab)
        send(UiEvent.TabClick(PresenterTab.TIMER), UiEvent.DismissPanel)
        assertEquals(PresenterTab.CURSOR, ui.selectedTab)
        send(screen, screen)
        assertEquals(PresenterTab.CURSOR, ui.selectedTab)
        send(screen)
        state.goBack()
        assertTrue(ui.cursorMode)
        assertNull(ui.panel)
        send(screen, UiEvent.PanelItemClick(0))
        assertEquals(PresenterTab.CURSOR, ui.selectedTab)
        assertTrue(ui.cursorMode)
        assertNull(ui.panel)
        send(cursor)
        assertFalse(ui.cursorMode)
        assertNull(ui.selectedTab)
    }

    private val state = SumapoAppState(hostListOpen = false)
    private val sent = mutableListOf<KeyStroke>()
    private var notConnectedCount = 0
    private val ui get() = state.presenterUiState(ConnectionInfo())

    private fun send(vararg events: UiEvent, connected: Boolean = true) = events.forEach {
        state.onEvent(it, connected, { key -> sent += key }, { notConnectedCount++ })
    }

    @Test
    fun `ポインターは押している間だけ出す`() {
        send(UiEvent.SelectApp(SlideApp.POWERPOINT), UiEvent.PointerPress(true))
        assertTrue(ui.pointerActive)

        send(UiEvent.PointerPress(false))
        assertFalse(ui.pointerActive)
        assertEquals(
            listOf(KeyStroke(KeyCode.L, KeyModifier.CTRL), KeyStroke(KeyCode.A, KeyModifier.CTRL)),
            sent,
        )
    }

    @Test
    fun `押している間に切断したら，離しても解除キーを送らない`() {
        send(UiEvent.PointerPress(true))
        state.onConnectionChanged(connected = false)
        send(UiEvent.PointerPress(false), connected = false)

        assertEquals(listOf(KeyStroke(KeyCode.L)), sent)
    }

    @Test
    fun `ポインターのキーがないソフトでは使えない`() {
        send(UiEvent.SelectApp(SlideApp.CANVA), UiEvent.PointerPress(true), UiEvent.PointerPress(false))

        assertFalse(ui.pointerEnabled)
        assertEquals(emptyList<KeyStroke>(), sent)
    }

    @Test
    fun `ぼかしはもう一度選ぶと解除になる`() {
        send(UiEvent.SelectApp(SlideApp.CANVA))
        send(UiEvent.TabClick(PresenterTab.EFFECT), UiEvent.PanelItemClick(0))
        assertNull(ui.selectedTab)

        send(UiEvent.TabClick(PresenterTab.EFFECT))
        assertTrue(ui.panel!!.items[0].active)

        send(UiEvent.PanelItemClick(0), UiEvent.TabClick(PresenterTab.EFFECT))
        assertFalse(ui.panel!!.items[0].active)
        assertEquals(List(2) { KeyStroke(KeyCode.B) }, sent)
    }

    @Test
    fun `黒画面と白画面は同時にオンにならない`() {
        send(UiEvent.TabClick(PresenterTab.SCREEN), UiEvent.PanelItemClick(0))
        send(UiEvent.TabClick(PresenterTab.SCREEN), UiEvent.PanelItemClick(1))
        send(UiEvent.TabClick(PresenterTab.SCREEN))

        assertEquals(listOf(false, true), ui.panel!!.items.map { it.active })
    }

    @Test
    fun `未接続のときは何も送らず，オンにもしない`() {
        send(UiEvent.TabClick(PresenterTab.SCREEN), UiEvent.PanelItemClick(0), UiEvent.PointerPress(true), connected = false)

        assertEquals(emptyList<KeyStroke>(), sent)
        assertEquals(2, notConnectedCount)
        assertFalse(ui.panel!!.items[0].active)
        assertFalse(ui.pointerActive)
    }

    @Test
    fun `メモのページは範囲内で動き，キーを送らない`() {
        state.memo = TextFieldValue("# a\n# b\n# c")
        send(UiEvent.NextMemoPage, UiEvent.NextMemoPage, UiEvent.NextMemoPage)
        assertEquals(2, ui.memoPageIndex)

        state.memo = TextFieldValue("# a")
        assertEquals(0, ui.memoPageIndex)
        assertEquals(emptyList<KeyStroke>(), sent)
    }

    @Test
    fun `接続したら一覧を閉じ，戻るは手前から閉じる`() {
        send(UiEvent.HostClick)
        state.onConnectionChanged(connected = true)
        assertFalse(state.hostListOpen)

        send(UiEvent.ToggleEditMode, UiEvent.MoreClick)
        assertEquals(TopBarMenu.MORE, state.openMenu)
        state.goBack()
        assertNull(state.openMenu)
        state.goBack()
        assertFalse(state.editing)
        assertFalse(state.canGoBack)
    }

    @Test
    fun `保存して復元できる`() {
        state.memo = TextFieldValue("# a\n# b")
        send(UiEvent.SelectApp(SlideApp.CANVA), UiEvent.NextMemoPage, UiEvent.TabClick(PresenterTab.CURSOR))
        send(UiEvent.TabClick(PresenterTab.EFFECT), UiEvent.PanelItemClick(0), UiEvent.TabClick(PresenterTab.EFFECT))

        val saved = with(SumapoAppState.Saver) { SaverScope { true }.save(state) }!!
        val restored = SumapoAppState.Saver.restore(saved)!!

        assertEquals(ui, restored.presenterUiState(ConnectionInfo()))
        assertEquals(state.memo, restored.memo)
    }

    @Test
    fun `ポインター切替は PowerPoint では Ctrl+L を1回送る`() {
        send(UiEvent.SelectApp(SlideApp.POWERPOINT), UiEvent.PointerToggle)

        assertEquals(listOf(KeyStroke(KeyCode.L, KeyModifier.CTRL)), sent)
        assertEquals(0, notConnectedCount)
    }

    @Test
    fun `ポインター切替は Google Slides では L を1回送る`() {
        send(UiEvent.SelectApp(SlideApp.GOOGLE_SLIDES), UiEvent.PointerToggle)

        assertEquals(listOf(KeyStroke(KeyCode.L)), sent)
        assertEquals(0, notConnectedCount)
    }

    @Test
    fun `ポインター切替は Canva では何も送らない`() {
        send(UiEvent.SelectApp(SlideApp.CANVA), UiEvent.PointerToggle)

        assertEquals(emptyList<KeyStroke>(), sent)
    }

    @Test
    fun `未接続でポインター切替を押すと，何も送らず未接続を知らせる`() {
        send(UiEvent.PointerToggle, connected = false)

        assertEquals(emptyList<KeyStroke>(), sent)
        assertEquals(1, notConnectedCount)
    }

    @Test
    fun `ポインター切替の前後で画面の状態は変わらない`() {
        SlideApp.entries.forEach { app ->
            send(UiEvent.SelectApp(app))
            val before = ui
            send(UiEvent.PointerToggle)
            assertEquals(before, ui)
            assertFalse(ui.pointerActive)
        }

        // 縦長のボタンでポインターを出している間に押しても，表示中のまま変わらない
        send(UiEvent.SelectApp(SlideApp.POWERPOINT), UiEvent.PointerPress(true))
        val pressed = ui
        send(UiEvent.PointerToggle)
        assertEquals(pressed, ui)
        assertTrue(ui.pointerActive)
    }

    @Test
    fun `切替がオンの間は，縦長のボタンを押しても離してもポインターを出したままにする`() {
        SlideApp.entries.filter { it != SlideApp.CANVA }.forEach { app ->
            send(UiEvent.SelectApp(app), UiEvent.PointerToggle)
            sent.clear()

            send(UiEvent.PointerPress(true))
            assertTrue(ui.pointerActive)
            send(UiEvent.PointerPress(false))
            assertFalse(ui.pointerActive)
            assertEquals(emptyList<KeyStroke>(), sent)

            send(UiEvent.PointerToggle)
        }
    }

    @Test
    fun `切替をオフに戻すと，縦長のボタンは押している間だけ出す`() {
        send(UiEvent.SelectApp(SlideApp.POWERPOINT), UiEvent.PointerToggle, UiEvent.PointerToggle)
        send(UiEvent.PointerPress(true), UiEvent.PointerPress(false))

        val on = KeyStroke(KeyCode.L, KeyModifier.CTRL)
        val off = KeyStroke(KeyCode.A, KeyModifier.CTRL)
        assertEquals(listOf(on, off, on, off), sent)
    }

    @Test
    fun `縦長のボタンを押している間に切り替えると，離したときに反映する`() {
        send(UiEvent.SelectApp(SlideApp.POWERPOINT))
        send(UiEvent.PointerPress(true), UiEvent.PointerToggle, UiEvent.PointerPress(false))
        assertEquals(listOf(KeyStroke(KeyCode.L, KeyModifier.CTRL)), sent)

        send(UiEvent.PointerPress(true), UiEvent.PointerToggle)
        assertEquals(1, sent.size)
        send(UiEvent.PointerPress(false))
        assertEquals(KeyStroke(KeyCode.A, KeyModifier.CTRL), sent.last())
        assertEquals(2, sent.size)
    }

    @Test
    fun `ソフトを変えると，切替で出したポインターを消してオフに戻す`() {
        send(UiEvent.SelectApp(SlideApp.POWERPOINT), UiEvent.PointerToggle)
        // 同じソフトを選び直しても変わらない
        send(UiEvent.SelectApp(SlideApp.POWERPOINT))
        assertEquals(1, sent.size)

        send(UiEvent.SelectApp(SlideApp.GOOGLE_SLIDES))
        assertEquals(KeyStroke(KeyCode.A, KeyModifier.CTRL), sent.last())
        sent.clear()

        send(UiEvent.PointerPress(true), UiEvent.PointerPress(false))
        assertEquals(List(2) { KeyStroke(KeyCode.L) }, sent)
    }

    @Test
    fun `切断したら切替もオフに戻す`() {
        send(UiEvent.PointerToggle)
        state.onConnectionChanged(connected = false)
        sent.clear()

        send(UiEvent.PointerPress(true), UiEvent.PointerPress(false))
        assertEquals(List(2) { KeyStroke(KeyCode.L) }, sent)
    }
}
