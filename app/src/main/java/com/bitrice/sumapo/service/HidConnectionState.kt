package com.bitrice.sumapo.service

import android.bluetooth.BluetoothDevice

// HIDの接続状態を表す. 必ず下の4状態のいずれかになる
sealed interface HidConnectionState{
    data object NotRegistered : HidConnectionState //HID未登録
    data object Ready : HidConnectionState  //HID登録済み・接続待ち
    data class Connecting(val device: BluetoothDevice) : HidConnectionState //deviceに接続処理中
    data class Connected(val device: BluetoothDevice) : HidConnectionState  //deviceに接続済み
}