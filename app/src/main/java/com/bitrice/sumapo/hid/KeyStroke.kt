package com.bitrice.sumapo.hid

//キーボード入力のセット
data class KeyStroke (
    val keyCode: Int,
    val modifiers: Int = KeyModifier.NONE,
)