package com.bitrice.sumapo.input

import android.view.KeyEvent

class VolumeKeyHandler(
    //プライマリコンストラクタでプロパティを設定
    private val onNext: () -> Unit,
    private val onPrev: () -> Unit
) {
    //キー押下の判定と処理の実行．
    fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean = when(keyCode){
        KeyEvent.KEYCODE_VOLUME_UP -> {
            //連続入力を防ぐため初回入力かを確認
            if(event.repeatCount == 0) onNext()
            true
        }
        KeyEvent.KEYCODE_VOLUME_DOWN -> {
            if(event.repeatCount == 0) onPrev()
            true
        }
        else -> false
    }


}