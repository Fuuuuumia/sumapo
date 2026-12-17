package com.bitrice.sumapo.hid

object HidReports {

    enum class Key(val bit: Int){
        //→←の押下を表すキーのビット列(SDP DESCRIPTORに基づく)
        RIGHT(0b01),
        LEFT(0b10),
    }

    //キー押下時のレポートを生成
    fun keyPress(key: Key): ByteArray = byteArrayOf(key.bit.toByte())

    //キー解放時のレポートを生成
    fun keyRelease(): ByteArray = byteArrayOf(0)
}