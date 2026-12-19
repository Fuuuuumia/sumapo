package com.bitrice.sumapo.ui

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.text.TextRange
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

    private fun restart(): SumapoAppState {
        val memo = state.memoSnapshot()
        return SumapoAppState(false, state.app.name, memo.text, memo.page, state.cursorMode)
    }

    @Test
    fun restoresDisplayedPageAndCursorModeAfterRestart() {
        state.memo = TextFieldValue("# a\n# b\n# c")
        send(UiEvent.NextMemoPage, UiEvent.TabClick(PresenterTab.CURSOR))
        val restored = restart().presenterUiState(ConnectionInfo())
        assertEquals(1, restored.memoPageIndex)
        assertEquals(ui.memoPages, restored.memoPages)
        assertTrue(restored.cursorMode)
        send(UiEvent.TabClick(PresenterTab.CURSOR))
        assertFalse(restart().cursorMode)
    }

    @Test
    fun editingSavesCurrentPageAndAllowsClearingMemo() {
        send(UiEvent.ToggleEditMode)
        state.memo = TextFieldValue("# a\n# b", TextRange(6))
        assertEquals(1, restart().memoSnapshot().page)
        state.memo = TextFieldValue()
        assertEquals("", restart().memo.text)
        assertEquals(0, restart().memoSnapshot().page)
    }

    @Test
    fun restoredPageIsClampedToAvailablePages() {
        for ((page, expected) in listOf(-1 to 0, 99 to 1)) {
            val restored = SumapoAppState(false, initialMemo = "# a\n# b", initialPage = page)
            assertEquals(expected, restored.memoSnapshot().page)
        }
    }

    @Test
    fun restoresEachSavedProfileOnStartup() {
        SlideApp.entries.forEach { profile ->
            val restored = SumapoAppState(openHostMenu = false, savedProfile = profile.name)
            assertEquals(profile, restored.app)
        }
    }

    @Test
    fun missingOrUnknownProfileDefaultsToGoogleSlides() {
        for (saved in listOf(null, "UNKNOWN")) {
            val restored = SumapoAppState(openHostMenu = true, savedProfile = saved)
            assertEquals(SlideApp.GOOGLE_SLIDES, restored.app)
            assertEquals(TopBarMenu.HOST_SELECT, restored.openMenu)
        }
    }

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

    private val state = SumapoAppState(openHostMenu = false)
    private val sent = mutableListOf<KeyStroke>()
    private var notConnectedCount = 0
    private val ui get() = state.presenterUiState(ConnectionInfo())

    private fun send(vararg events: UiEvent, connected: Boolean = true) = events.forEach {
        state.onEvent(it, connected, { key -> sent += key }, { notConnectedCount++ })
    }

    @Test
    fun `スライド移動は表示項目に対応したキーを送る`() {
        for (app in listOf(SlideApp.POWERPOINT, SlideApp.GOOGLE_SLIDES)) {
            send(UiEvent.SelectApp(app))
            for (key in listOf(KeyCode.HOME, KeyCode.END)) {
                send(UiEvent.TabClick(PresenterTab.SLIDES))
                val index = ui.panel!!.items.indexOfFirst {
                    it.keyHint == if (key == KeyCode.HOME) "Home" else "End"
                }
                send(UiEvent.PanelItemClick(index))
                assertEquals(listOf(KeyStroke(key)), sent)
                assertNull(ui.panel)
                sent.clear()
            }
        }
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
    fun `Canvaとデスクトップではキーを送らずポインターの押下状態を更新する`() {
        for (app in listOf(SlideApp.CANVA, SlideApp.DESKTOP)) {
            send(UiEvent.SelectApp(app), UiEvent.PointerPress(true))
            assertTrue(ui.pointerActive)
            send(UiEvent.PointerPress(false))
            assertFalse(ui.pointerActive)
        }
        assertTrue(sent.isEmpty())
    }

    @Test
    fun `デスクトップではカーソルだけが使える`() {
        send(UiEvent.SelectApp(SlideApp.DESKTOP))
        val disabled = setOf(PresenterTab.SCREEN, PresenterTab.TIMER, PresenterTab.EFFECT)
        assertEquals(disabled, ui.disabledTabs)
        for (tab in disabled) {
            send(UiEvent.TabClick(tab))
            assertNull(ui.panel)
            assertNull(ui.selectedTab)
        }
        send(UiEvent.TabClick(PresenterTab.CURSOR))
        assertTrue(ui.cursorMode)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun `クワイエットはもう一度選ぶと解除になる`() {
        send(UiEvent.SelectApp(SlideApp.CANVA))
        send(UiEvent.TabClick(PresenterTab.EFFECT), UiEvent.PanelItemClick(0))
        assertNull(ui.selectedTab)

        send(UiEvent.TabClick(PresenterTab.EFFECT))
        assertTrue(ui.panel!!.items[0].active)

        send(UiEvent.PanelItemClick(0), UiEvent.TabClick(PresenterTab.EFFECT))
        assertFalse(ui.panel!!.items[0].active)
        assertEquals(List(2) { KeyStroke(KeyCode.Q) }, sent)
    }

    @Test
    fun `画面の操作は状態を持たず，押すたびに同じキーを送る`() {
        val screen = UiEvent.TabClick(PresenterTab.SCREEN)
        val keys = mapOf(
            SlideApp.POWERPOINT to listOf(KeyCode.B, KeyCode.W),
            SlideApp.GOOGLE_SLIDES to listOf(KeyCode.B, KeyCode.W),
            SlideApp.CANVA to listOf(KeyCode.B, KeyCode.U),
        )
        keys.forEach { (app, codes) ->
            send(UiEvent.SelectApp(app))
            codes.forEachIndexed { index, code ->
                sent.clear()
                repeat(2) { send(screen, UiEvent.PanelItemClick(index)) }
                assertEquals(List(2) { KeyStroke(code) }, sent)

                send(screen)
                assertTrue(ui.panel!!.items.none { it.active })
                send(UiEvent.DismissPanel)
            }
        }
    }

    @Test
    fun `切り替えは選んだ項目のキーを1回送ってパネルを閉じる`() {
        send(UiEvent.SelectApp(SlideApp.POWERPOINT))
        for ((index, code) in listOf(KeyCode.L, KeyCode.A).withIndex()) {
            sent.clear()
            send(UiEvent.TabClick(PresenterTab.SWITCH), UiEvent.PanelItemClick(index))
            assertEquals(listOf(KeyStroke(code, KeyModifier.CTRL)), sent)
            assertNull(ui.panel)
        }
    }

    @Test
    fun `切り替えは状態を持たず，2回続けて選んでも解除と表示しない`() {
        val switch = UiEvent.TabClick(PresenterTab.SWITCH)
        send(UiEvent.SelectApp(SlideApp.POWERPOINT))
        for ((index, code) in listOf(KeyCode.L, KeyCode.A).withIndex()) {
            sent.clear()
            repeat(2) { send(switch, UiEvent.PanelItemClick(index)) }
            assertEquals(List(2) { KeyStroke(code, KeyModifier.CTRL) }, sent)

            send(switch)
            assertEquals(listOf("ポインターにする", "カーソルにする"), ui.panel!!.items.map { it.label })
            assertTrue(ui.panel!!.items.none { it.active })
            send(UiEvent.DismissPanel)
        }
    }

    @Test
    fun `未接続のときは何も送らず，オンにもしない`() {
        send(UiEvent.PointerPress(true), connected = false)
        send(UiEvent.SelectApp(SlideApp.CANVA), UiEvent.TabClick(PresenterTab.EFFECT), UiEvent.PanelItemClick(0), connected = false)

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
    fun `接続したら接続先メニューを閉じ，戻るは手前から閉じる`() {
        send(UiEvent.HostClick)
        assertEquals(TopBarMenu.HOST_SELECT, state.openMenu)
        state.onConnectionChanged(connected = true)
        assertNull(state.openMenu)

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

        val saved = with(SumapoAppState.saverFor(state)) { SaverScope { true }.save(state) }!!
        val restored = SumapoAppState.saverFor(restart()).restore(saved)!!

        assertEquals(ui, restored.presenterUiState(ConnectionInfo()))
        assertEquals(state.memo, restored.memo)
    }

    @Test
    fun `スライドで選んだ行を、指を離したときに実行する`() {
        send(UiEvent.SelectApp(SlideApp.CANVA))
        send(UiEvent.Slide(PresenterTab.TIMER, null), UiEvent.Slide(PresenterTab.TIMER, 2))
        assertEquals(2, ui.panel!!.focusedIndex)
        assertEquals(emptyList<KeyStroke>(), sent)

        send(UiEvent.SlideEnd)
        assertEquals(listOf(KeyStroke(KeyCode.NUM_3)), sent)
        assertNull(ui.panel)
    }

    @Test
    fun `行を選ばずに離すか取り消されたら、何も送らずパネルを残す`() {
        send(UiEvent.SelectApp(SlideApp.CANVA))
        send(UiEvent.Slide(PresenterTab.TIMER, 0), UiEvent.Slide(PresenterTab.TIMER, null), UiEvent.SlideEnd)
        send(UiEvent.Slide(PresenterTab.TIMER, 0), UiEvent.SlideCancel, UiEvent.SlideEnd)

        assertEquals(emptyList<KeyStroke>(), sent)
        assertEquals(PresenterTab.TIMER, ui.selectedTab)
        assertNull(ui.panel!!.focusedIndex)
    }
}
