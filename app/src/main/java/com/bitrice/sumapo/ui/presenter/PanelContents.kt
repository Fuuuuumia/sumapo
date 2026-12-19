package com.bitrice.sumapo.ui.presenter

import com.bitrice.sumapo.hid.KeyCode
import com.bitrice.sumapo.hid.KeyModifier
import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp

// オン・オフの状態を覚えておく操作（「画面」の操作は状態を持たず，押すたびにキーを送るだけ）
val SlideAction.isToggle: Boolean
    get() = this == SlideAction.QUIET

private fun SlideApp.tabSpec(tab: PresenterTab) = tabs.find { it.id == tab }

fun SlideApp.panelActions(tab: PresenterTab): List<SlideAction> =
    tabSpec(tab)?.actions.orEmpty().filter { it in shortcuts }

// 表示中のタブのうち、対応するショートカットがないものを無効にする。
fun SlideApp.disabledTabs(): Set<PresenterTab> =
    tabs.filter { it.id.opensPanel && it.actions.none(shortcuts::containsKey) }
        .mapTo(mutableSetOf()) { it.id }

fun SlideApp.panelState(tab: PresenterTab, active: Set<SlideAction>): PanelState? {
    val spec = tabSpec(tab) ?: return null
    val actions = panelActions(tab)
    if (actions.isEmpty()) return null
    return PanelState(
        title = spec.panelTitle ?: spec.label,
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

// パネルの右端に出すキーの名前
private val KeyStroke.hint: String
    get() = (if (modifiers and KeyModifier.CTRL != 0) "Ctrl+" else "") + when (keyCode) {
        KeyCode.HOME -> "Home"
        KeyCode.END -> "End"
        in KeyCode.A..KeyCode.Z -> ('A' + (keyCode - KeyCode.A)).toString()
        in KeyCode.NUM_1..KeyCode.NUM_9 -> (keyCode - KeyCode.NUM_1 + 1).toString()
        else -> "?"
    }
