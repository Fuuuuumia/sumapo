package com.bitrice.sumapo.ui

// 発表者画面・編集画面で起きる操作。画面は状態を持たず，これを呼び出し元に渡すだけ
sealed interface UiEvent {
    // 上部バー
    data object HostClick : UiEvent
}
