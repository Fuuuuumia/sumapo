package com.bitrice.sumapo.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch

import android.bluetooth.BluetoothDevice

import android.annotation.SuppressLint

import com.bitrice.sumapo.service.HidConnectionState

//ホスト選択ダイアログ
@SuppressLint("MissingPermission")
@Composable
fun HostListScreen (
    hosts: List<BluetoothDevice>,
    state: HidConnectionState,
    autoConnectAddress: String?,
    onToggleAutoConnect: (BluetoothDevice) -> Unit,
    onSelect: (BluetoothDevice) -> Unit,
    onPairRequest: () -> Unit,
    modifier: Modifier = Modifier
    ){
    LazyColumn(modifier = modifier) {
        // ペアリング済みのPCがない場合
        if (hosts.isEmpty()) {
            item { Text("ペアリング済みのPCがありません", modifier = Modifier.padding(16.dp)) }
        }
        //候補PCを列挙
        items(hosts, key = {it.address}) { device ->
            //ホストの接続状況に応じた表示
            val status = when {
                state is HidConnectionState.Connected && state.device == device -> "接続済み"
                state is HidConnectionState.Connecting && state.device == device -> "接続中⋯"
                else -> ""
            }
            ListItem(
                //PC名
                headlineContent = {
                    Text(device.name ?: device.address)
                },
                //接続状態を表示
                supportingContent = {
                    Text(status)
                },
                //自動接続設定のトグル
                trailingContent = {
                    Switch(
                        checked = device.address == autoConnectAddress,
                        onCheckedChange = {
                            onToggleAutoConnect(device)
                        }
                    )
                },
                //デバイスが選択されたら処理を実行
                modifier = Modifier.clickable{
                    onSelect(device)
                }
            )
        }
        //ペアリング用ボタンの表示
        item{
            Button( onClick = onPairRequest ){
                Text("＋ PCとベアリング")
            }
        }
    }
}