package com.bitrice.sumapo.ui.presenter

import android.annotation.SuppressLint
import com.bitrice.sumapo.service.HidConnectionState

enum class ConnectionStatus { DISCONNECTED, CONNECTING, CONNECTED }

// 上部バーに出す接続先の情報
data class ConnectionInfo(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    // 接続中・接続済みの PC 名
    val hostName: String? = null,
)

// HidService の接続状態を上部バーの表示に変換する
@SuppressLint("MissingPermission")
fun HidConnectionState.toConnectionInfo(): ConnectionInfo = when (this) {
    HidConnectionState.NotRegistered,
    HidConnectionState.Ready -> ConnectionInfo(ConnectionStatus.DISCONNECTED)
    is HidConnectionState.Connecting ->
        ConnectionInfo(ConnectionStatus.CONNECTING, device.name ?: device.address)
    is HidConnectionState.Connected ->
        ConnectionInfo(ConnectionStatus.CONNECTED, device.name ?: device.address)
}
