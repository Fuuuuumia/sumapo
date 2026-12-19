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
            assertEquals(setOf(PresenterTab.EFFECT), app.disabledTabs())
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
