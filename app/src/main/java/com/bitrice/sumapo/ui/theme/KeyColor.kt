package com.bitrice.sumapo.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// 「…」→「カラー」で選べるキーカラー。どれも黒の背景で読みやすい明るさにそろえている
enum class KeyColor(val label: String, val color: Color) {
    BLUE("ブルー", Color(0xFF6A9BE0)),
    ORANGE("オレンジ", Color(0xFFFF9330)),
    GREEN("グリーン", Color(0xFF3DD68C)),
    LAVENDER("ラベンダー", Color(0xFFA99CF5)),
    PINK("ピンク", Color(0xFFFF7EA8)),
}

// 選択中のキーカラー。Compose の状態なので、変えると使っている画面が描き直される
internal var currentKeyColor by mutableStateOf(KeyColor.BLUE)
