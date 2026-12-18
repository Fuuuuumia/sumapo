package com.bitrice.sumapo.hid



object HidReports {

    //キー押下時のレポートを生成
    fun keyPress(stroke: KeyStroke): ByteArray =
        byteArrayOf(stroke.modifiers.toByte(), 0, stroke.keyCode.toByte(), 0,0,0,0,0)

    //キー解放時のレポートを生成
    fun keyRelease(): ByteArray = ByteArray(8)

    // マウスの移動レポートを生成
    fun mouseMove(dx: Int, dy: Int): ByteArray {
        return byteArrayOf(
            0, // ボタンは押していない
            dx.coerceIn(-127, 127).toByte(),
            dy.coerceIn(-127, 127).toByte()
        )
    }
}
