package com.bitrice.sumapo.slide

import com.bitrice.sumapo.hid.KeyStroke

//ショートカット(押下時，解放時のKeyStoreのセット)
data class Shortcut(
    val on: KeyStroke,
    val off: KeyStroke? = null,
)