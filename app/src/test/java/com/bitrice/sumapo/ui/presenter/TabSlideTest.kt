package com.bitrice.sumapo.ui.presenter

import com.bitrice.sumapo.slide.SlideApp
import org.junit.Assert.assertEquals
import org.junit.Test

class TabSlideTest {

    // バーの幅 400（1タブ 100），一番下の行まで 18，1行 44，選択肢は 3 つ
    private fun SlideSelection.to(
        x: Float,
        y: Float,
        app: SlideApp = SlideApp.CANVA,
        disabled: Set<PresenterTab> = emptySet(),
    ) = moveTo(
        x = x,
        y = y,
        barWidth = 400f,
        tabs = app.tabs.map { it.id },
        firstRow = 18f,
        rowHeight = 44f,
        disabled = disabled,
        itemCount = { 3 },
    )

    @Test
    fun `バーの中では横の位置でタブを選ぶ`() {
        assertEquals(SlideSelection(PresenterTab.SCREEN), SlideSelection().to(150f, 30f))
        assertEquals(SlideSelection(PresenterTab.EFFECT), SlideSelection().to(999f, 30f))
    }

    @Test
    fun `ソフトごとのタブの並びに合わせて選ぶ`() {
        assertEquals(SlideSelection(PresenterTab.TIMER), SlideSelection().to(250f, 30f, SlideApp.CANVA))
        assertEquals(SlideSelection(PresenterTab.SLIDES), SlideSelection().to(250f, 30f, SlideApp.POWERPOINT))
    }

    @Test
    fun `カーソルと使えないタブでは選択を変えない`() {
        val screen = SlideSelection(PresenterTab.SCREEN)
        assertEquals(screen, screen.to(50f, 30f))
        assertEquals(screen, screen.to(250f, 30f, disabled = setOf(PresenterTab.TIMER)))
    }

    @Test
    fun `バーより上では横に動いてもタブを変えず，縦の位置で行を選ぶ`() {
        val timer = SlideSelection(PresenterTab.TIMER)
        assertEquals(timer, timer.to(250f, -10f))
        assertEquals(timer.copy(item = 0), timer.to(50f, -20f))
        assertEquals(timer.copy(item = 1), timer.to(250f, -80f))
        assertEquals(timer.copy(item = 2), timer.to(250f, -900f))
    }

    @Test
    fun `境目で少し戻っても行を変えない`() {
        val second = SlideSelection(PresenterTab.TIMER, item = 1)
        assertEquals(second, second.to(250f, -60f))
        assertEquals(second.copy(item = 0), second.to(250f, -50f))
    }

    @Test
    fun `バーまで戻ると行の選択を外す`() {
        assertEquals(
            SlideSelection(PresenterTab.TIMER),
            SlideSelection(PresenterTab.TIMER, item = 1).to(250f, 10f),
        )
    }
}
