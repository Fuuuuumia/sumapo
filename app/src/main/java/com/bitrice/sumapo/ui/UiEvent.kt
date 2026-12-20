package com.bitrice.sumapo.ui

import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.presenter.PresenterTab

// 発表者画面・編集画面で起きる操作。画面は状態を持たず，これを呼び出し元に渡すだけ
sealed interface UiEvent {
    // 上部バー
    data object HostClick : UiEvent
    data object AppMenuClick : UiEvent
    data object MoreClick : UiEvent
    data object SettingsClick : UiEvent
    data object ColorClick : UiEvent
    data object DismissMenu : UiEvent
    data class SelectApp(val app: SlideApp) : UiEvent
    // 発表者モード ⇔ 編集モード
    data object ToggleEditMode : UiEvent

    // 発表者メモのページ切り替え（PC には何も送らない）
    data object PrevMemoPage : UiEvent
    data object NextMemoPage : UiEvent

    // ポインター召喚ボタンを押した（true）・離した（false）
    data class PointerPress(val pressed: Boolean) : UiEvent

    // 下部タブとパネル
    data class TabClick(val tab: PresenterTab) : UiEvent

    // 下部タブからのスライド
    data class Slide(val tab: PresenterTab, val item: Int?) : UiEvent
    data object SlideEnd : UiEvent
    data object SlideCancel : UiEvent

    // パネル（画面／タイマー／演出）
    data class PanelItemClick(val index: Int) : UiEvent
    data object DismissPanel : UiEvent
}
