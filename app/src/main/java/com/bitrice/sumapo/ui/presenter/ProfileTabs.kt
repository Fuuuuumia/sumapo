package com.bitrice.sumapo.ui.presenter

import androidx.compose.ui.graphics.vector.ImageVector
import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.component.SumapoIcons

// 選択状態の保存には、表示名や並び順に依存しない識別子を使う。
enum class PresenterTab {
    CURSOR, SCREEN, TIMER, SLIDES, EFFECT, SWITCH;

    val opensPanel: Boolean get() = this != CURSOR
}

internal data class TabSpec(
    val id: PresenterTab,
    val label: String,
    val icon: ImageVector,
    val panelTitle: String? = null,
    // パネルは下から順に描画する。
    val actions: List<SlideAction> = emptyList(),
)

private val cursor = TabSpec(PresenterTab.CURSOR, "パッド", SumapoIcons.Touchpad)
private val screen = TabSpec(
    PresenterTab.SCREEN, "画面", SumapoIcons.Screen,
    actions = listOf(
        SlideAction.BLACK_SCREEN, SlideAction.WHITE_SCREEN,
        SlideAction.BLUR, SlideAction.CURTAIN_CALL,
    ),
)
private val timer = TabSpec(
    PresenterTab.TIMER, "タイマー", SumapoIcons.Timer,
    panelTitle = "タイマー（Canva標準）",
    actions = listOf(
        SlideAction.TIMER_1, SlideAction.TIMER_2, SlideAction.TIMER_3,
        SlideAction.TIMER_4, SlideAction.TIMER_5, SlideAction.TIMER_6,
        SlideAction.TIMER_7, SlideAction.TIMER_8, SlideAction.TIMER_9,
    ),
)
private val slides = TabSpec(
    PresenterTab.SLIDES, "スライド", SumapoIcons.Slides,
    actions = listOf(SlideAction.LAST, SlideAction.FIRST),
)
private val effect = TabSpec(
    PresenterTab.EFFECT, "演出", SumapoIcons.Sparkle,
    panelTitle = "演出（マジックショートカット）",
    actions = listOf(
        SlideAction.QUIET, SlideAction.BUBBLES, SlideAction.CONFETTI,
        SlideAction.DRUMROLL, SlideAction.MIC_DROP,
    ),
)
private val switch = TabSpec(
    PresenterTab.SWITCH, "切り替え", SumapoIcons.Swap,
    // パネルは下から並ぶので，タブに近い下側がポインター
    actions = listOf(SlideAction.POINTER_MODE, SlideAction.CURSOR_MODE),
)

// プロファイルごとの並び。個別の表示変更は各タブの copy(label = ..., icon = ...) で指定する。
private val standardTabs = listOf(cursor, screen, timer, effect)
private val slideTabs = listOf(cursor, screen, slides, switch)

internal val SlideApp.tabs: List<TabSpec>
    get() = when (this) {
        SlideApp.CANVA -> standardTabs
        SlideApp.POWERPOINT -> slideTabs
        SlideApp.GOOGLE_SLIDES -> slideTabs
        SlideApp.DESKTOP -> standardTabs
    }
