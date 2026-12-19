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
        assertEquals(setOf(PresenterTab.TIMER, PresenterTab.EFFECT), SlideApp.POWERPOINT.disabledTabs())
        assertNull(SlideApp.POWERPOINT.panelState(PresenterTab.TIMER, emptySet()))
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
