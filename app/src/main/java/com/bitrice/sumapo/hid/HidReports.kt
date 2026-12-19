package com.bitrice.sumapo.hid



object HidReports {

    //キー押下時のレポートを生成
    fun keyPress(stroke: KeyStroke): ByteArray =
        byteArrayOf(stroke.modifiers.toByte(), 0, stroke.keyCode.toByte(), 0,0,0,0,0)

    //キー解放時のレポートを生成
    fun keyRelease(): ByteArray = ByteArray(8)

    // 左Ctrlは修飾キー領域の最下位ビット。
    fun ctrlPress(): ByteArray = ByteArray(8).apply { this[0] = 1 }

    fun rightPress(): ByteArray = byteArrayOf(2, 0, 0)

    fun leftPress(): ByteArray = byteArrayOf(1, 0, 0)

    fun scroll(vertical: Int, horizontal: Int): ByteArray = byteArrayOf(
        vertical.coerceIn(-127, 127).toByte(),
        horizontal.coerceIn(-127, 127).toByte(),
        0
    )

    // マウスの移動レポートを生成
    fun mouseMove(dx: Int, dy: Int, held: Boolean = false): ByteArray {
        return byteArrayOf(
            if (held) 1 else 0,
            dx.coerceIn(-127, 127).toByte(),
            dy.coerceIn(-127, 127).toByte()
        )
    }
}
