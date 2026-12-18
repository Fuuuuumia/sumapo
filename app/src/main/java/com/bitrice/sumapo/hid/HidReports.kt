package com.bitrice.sumapo.hid

object HidReports {

    enum class Key(val bit: Int){
        //PageDown，PageUpの押下を表すキーのビット列(SDP DESCRIPTORに基づく)
        PAGE_DOWN(0b01),
        PAGE_UP(0b10),
    }

    //キー押下時のレポートを生成
    fun keyPress(key: Key): ByteArray = byteArrayOf(key.bit.toByte())

    //キー解放時のレポートを生成
    fun keyRelease(): ByteArray = byteArrayOf(0)

    // マウスの移動レポートを生成
    fun mouseMove(dx: Int, dy: Int): ByteArray {
        return byteArrayOf(
            0, // ボタンは押していない
            dx.coerceIn(-127, 127).toByte(),
            dy.coerceIn(-127, 127).toByte()
        )
    }
}
