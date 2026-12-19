package com.bitrice.sumapo.ui.presenter

import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PanelContentsTest {

    @Test
    fun `使えるキーがないタブだけを無効にする`() {
        assertEquals(setOf(PresenterTab.SCREEN), SlideApp.CANVA.disabledTabs())
        assertEquals(setOf(PresenterTab.TIMER, PresenterTab.EFFECT), SlideApp.POWERPOINT.disabledTabs())
        assertNull(SlideApp.CANVA.panelState(PresenterTab.SCREEN, emptySet()))
    }

    @Test
    fun `タイマーは下から1分の順に並び，数字キーを使う`() {
        val items = SlideApp.CANVA.panelState(PresenterTab.TIMER, emptySet())!!.items

        assertEquals((1..9).map { PanelItem("$it 分", "$it") }, items)
    }

    @Test
    fun `オンの操作は解除と表示する`() {
        val items = SlideApp.CANVA.panelState(PresenterTab.EFFECT, setOf(SlideAction.BLUR))!!.items

        assertEquals(PanelItem("ぼかし（解除）", "B", active = true), items.first())
        assertEquals(PanelItem("クワイエット", "Q"), items[1])
    }
}
