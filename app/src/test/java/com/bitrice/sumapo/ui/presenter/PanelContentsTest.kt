package com.bitrice.sumapo.ui.presenter

import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PanelContentsTest {

    @Test
    fun `使えるキーがないタブだけを無効にする`() {
        assertEquals(emptySet<PresenterTab>(), SlideApp.CANVA.disabledTabs())
        for (app in listOf(SlideApp.POWERPOINT, SlideApp.GOOGLE_SLIDES)) {
            assertEquals(emptySet<PresenterTab>(), app.disabledTabs())
            assertNull(app.panelState(PresenterTab.TIMER, emptySet()))
        }
    }

    @Test
    fun `3番目のタブはプロファイルに応じて表示と操作が切り替わる`() {
        val timer = SlideApp.CANVA.tabs[2]
        assertEquals("タイマー", timer.label)
        assertEquals(PresenterTab.TIMER, timer.id)
        for (app in listOf(SlideApp.POWERPOINT, SlideApp.GOOGLE_SLIDES)) {
            val tab = app.tabs[2]
            assertEquals(PresenterTab.SLIDES, tab.id)
            assertEquals("スライド", tab.label)
            org.junit.Assert.assertNotSame(timer.icon, tab.icon)
            val panel = app.panelState(tab.id, emptySet())!!
            assertEquals("スライド", panel.title)
            assertEquals(
                listOf(PanelItem("最初のスライド", "Home"), PanelItem("最後のスライド", "End")),
                panel.items.reversed(),
            )
        }
    }

    @Test
    fun `4番目のタブはプロファイルに応じて切り替えか演出になる`() {
        for (app in listOf(SlideApp.POWERPOINT, SlideApp.GOOGLE_SLIDES)) {
            assertEquals(PresenterTab.SWITCH, app.tabs[3].id)
            assertEquals("切り替え", app.tabs[3].label)
        }
        assertEquals(PresenterTab.EFFECT, SlideApp.CANVA.tabs[3].id)
    }

    @Test
    fun `左端のタブはどのプロファイルでもパッドと表示する`() {
        for (app in SlideApp.entries) {
            assertEquals("パッド", app.tabs.first().label)
        }
    }

    @Test
    fun `切り替えパネルは下からポインター，カーソルの順に並べる`() {
        val hints = mapOf(
            SlideApp.POWERPOINT to listOf("Ctrl+L", "Ctrl+A"),
            SlideApp.GOOGLE_SLIDES to listOf("L", "L"),
        )
        hints.forEach { (app, keys) ->
            val panel = app.panelState(PresenterTab.SWITCH, emptySet())!!
            assertEquals("切り替え", panel.title)
            assertEquals(
                listOf(PanelItem("ポインターにする", keys[0]), PanelItem("カーソルにする", keys[1])),
                panel.items,
            )
        }
    }

    @Test
    fun `Canvaの画面タブにはぼかしとカーテンコールを並べる`() {
        val items = SlideApp.CANVA.panelState(PresenterTab.SCREEN, emptySet())!!.items

        assertEquals(listOf(PanelItem("ぼかし", "B"), PanelItem("カーテンコール", "U")), items)
    }

    @Test
    fun `タイマーは下から1分の順に並び，数字キーを使う`() {
        val items = SlideApp.CANVA.panelState(PresenterTab.TIMER, emptySet())!!.items

        assertEquals((1..9).map { PanelItem("$it 分", "$it") }, items)
    }

    @Test
    fun `オンの操作は解除と表示する`() {
        val items = SlideApp.CANVA.panelState(PresenterTab.EFFECT, setOf(SlideAction.QUIET))!!.items

        assertEquals(PanelItem("クワイエット（解除）", "Q", active = true), items.first())
        assertEquals(PanelItem("バブル", "O"), items[1])
    }
}
