package com.bitrice.sumapo.ui.presenter

import com.bitrice.sumapo.hid.KeyCode
import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp

// 各タブのパネルに並べる操作（下から順）
private val PresenterTab.actions: List<SlideAction>
    get() = when (this) {
        PresenterTab.CURSOR -> emptyList()
        PresenterTab.SCREEN -> listOf(SlideAction.BLACK_SCREEN, SlideAction.WHITE_SCREEN)
        PresenterTab.TIMER -> listOf(
            SlideAction.TIMER_1, SlideAction.TIMER_2, SlideAction.TIMER_3,
            SlideAction.TIMER_4, SlideAction.TIMER_5, SlideAction.TIMER_6,
            SlideAction.TIMER_7, SlideAction.TIMER_8, SlideAction.TIMER_9,
        )
        PresenterTab.EFFECT -> listOf(
            SlideAction.BLUR, SlideAction.QUIET, SlideAction.BUBBLES, SlideAction.CONFETTI,
            SlideAction.DRUMROLL, SlideAction.CURTAIN_CALL, SlideAction.MIC_DROP,
        )
    }

// もう一度選ぶと元に戻る操作
val SlideAction.isToggle: Boolean
    get() = this in setOf(
        SlideAction.BLACK_SCREEN, SlideAction.WHITE_SCREEN,
        SlideAction.BLUR, SlideAction.QUIET,
    )

// このソフトで使える，タブのパネルの操作（下から順）
fun SlideApp.panelActions(tab: PresenterTab): List<SlideAction> =
    tab.actions.filter { it in shortcuts }

// 使える操作が1つもないタブ（グレーアウトする）
fun SlideApp.disabledTabs(): Set<PresenterTab> =
    PresenterTab.entries.filter { it.opensPanel && panelActions(it).isEmpty() }.toSet()

// パネルの表示内容。active はオンになっている操作
fun SlideApp.panelState(tab: PresenterTab, active: Set<SlideAction>): PanelState? {
    val actions = panelActions(tab)
    if (actions.isEmpty()) return null
    return PanelState(
        title = when (tab) {
            PresenterTab.TIMER -> "タイマー（Canva標準）"
            PresenterTab.EFFECT -> "演出（マジックショートカット）"
            else -> tab.label
        },
        items = actions.map { action ->
            val isActive = action in active
            PanelItem(
                label = if (isActive) "${action.label}（解除）" else action.label,
                keyHint = shortcuts.getValue(action).on.hint,
                active = isActive,
            )
        },
    )
}

// パネルの右端に出すキーの名前（英字と数字だけ使う）
private val KeyStroke.hint: String
    get() = when (keyCode) {
        in KeyCode.A..KeyCode.Z -> ('A' + (keyCode - KeyCode.A)).toString()
        in KeyCode.NUM_1..KeyCode.NUM_9 -> (keyCode - KeyCode.NUM_1 + 1).toString()
        else -> "?"
    }
