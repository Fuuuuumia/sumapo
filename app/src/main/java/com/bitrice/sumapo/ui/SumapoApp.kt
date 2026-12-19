package com.bitrice.sumapo.ui

import android.bluetooth.BluetoothDevice
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.service.HidConnectionState
import com.bitrice.sumapo.ui.control.PointerPosition
import com.bitrice.sumapo.ui.control.Trackpad
import com.bitrice.sumapo.ui.control.rememberPadPreferences
import com.bitrice.sumapo.ui.edit.EditModeScreen
import com.bitrice.sumapo.ui.presenter.HostSelectMenu
import com.bitrice.sumapo.ui.presenter.PresenterScreen
import com.bitrice.sumapo.ui.presenter.SettingsMenu
import com.bitrice.sumapo.ui.presenter.rememberStopwatchState
import com.bitrice.sumapo.ui.presenter.toConnectionInfo

// アプリの画面全体。発表者モード・編集モードを切り替える
@Composable
fun SumapoApp(
    connectionState: HidConnectionState,
    hostCandidates: () -> List<BluetoothDevice>,
    autoConnectAddress: String?,
    onToggleAutoConnect: (BluetoothDevice) -> Unit,
    onConnect: (BluetoothDevice) -> Unit,
    onPairRequest: () -> Unit,
    onSendKey: (KeyStroke) -> Unit,
    onClick: () -> Unit,
    onRightClick: () -> Unit,
    onMouseMove: (Int, Int, Boolean) -> Unit,
    onWheel: (Int, Int, Boolean) -> Unit,
    // ポインター召喚ボタンを押した（true）・離した（false）
    onPointerHold: (Boolean) -> Unit = {},
    // ポインター速度（設定画面の倍率）が決まった・変わった
    onPointerSpeedChange: (Float) -> Unit = {},
) {
    val context = LocalContext.current
    val connected = connectionState is HidConnectionState.Connected
    val connection = remember(connectionState) { connectionState.toConnectionInfo() }
    val state = rememberSumapoAppState(connected)
    // 画面を切り替えても計測が続くように，ここで持つ
    val stopwatch = rememberStopwatchState()
    val padPreferences = rememberPadPreferences()

    LaunchedEffect(connectionState) { state.onConnectionChanged(connected) }
    // レーザーを出している間（ボタンを押している間）だけ，ジャイロでカーソルを動かす
    // 未接続・ソフトの切り替え・接続が切れたときも pointerActive が false になるので，ここに合わせれば止まる
    LaunchedEffect(state.pointerActive) { onPointerHold(state.pointerActive) }
    // 保存してあるポインター速度を起動時に反映し，設定画面で変えたらすぐ反映する
    LaunchedEffect(padPreferences.pointerSpeed) { onPointerSpeedChange(padPreferences.pointerSpeed) }
    BackHandler(enabled = state.canGoBack) { state.goBack() }

    val onEvent: (UiEvent) -> Unit = { event ->
        state.onEvent(
            event = event,
            connected = connected,
            sendKey = onSendKey,
            onNotConnected = {
                Toast.makeText(context, "PCに接続していません", Toast.LENGTH_SHORT).show()
            },
        )
    }

    // 接続先メニューの中身。データと HidService の関数はここにしかないので，ここで作る
    val hostMenu: @Composable (Modifier) -> Unit = { modifier ->
        HostSelectMenu(
            hosts = remember(connectionState) { hostCandidates() },
            state = connectionState,
            autoConnectAddress = autoConnectAddress,
            onSelect = onConnect,
            onToggleAutoConnect = onToggleAutoConnect,
            onPairRequest = {
                onEvent(UiEvent.DismissMenu)
                onPairRequest()
            },
            modifier = modifier,
        )
    }

    when {
        state.editing -> EditModeScreen(
            memo = state.memo,
            onMemoChange = { state.memo = it },
            onDone = { onEvent(UiEvent.ToggleEditMode) },
        )

        else -> {
            val presenter = state.presenterUiState(connection)
            val position = if (presenter.cursorMode && padPreferences.hidePointerInCursorMode) {
                PointerPosition.NONE
            } else {
                padPreferences.pointerPosition
            }
            PresenterScreen(
                state = presenter.copy(pointerPosition = position),
                onEvent = onEvent,
                settingsMenu = { modifier ->
                    SettingsMenu(
                        padSettings = padPreferences.settings,
                        onPadChange = padPreferences::save,
                        pointerPosition = padPreferences.pointerPosition,
                        onPointerPositionChange = padPreferences::savePointerPosition,
                        pointerSpeed = padPreferences.pointerSpeed,
                        onPointerSpeedChange = padPreferences::savePointerSpeed,
                        hidePointerInCursorMode = padPreferences.hidePointerInCursorMode,
                        onHidePointerChange = padPreferences::saveHidePointerInCursorMode,
                        modifier = modifier,
                    )
                },
                hostMenu = hostMenu,
                stopwatch = stopwatch,
                cursorPad = { modifier ->
                    Trackpad(
                        modifier = modifier,
                        settings = padPreferences.settings,
                        enabled = presenter.openMenu == null && presenter.panel == null,
                        onClick = onClick,
                        onRightClick = onRightClick,
                        onMouseMove = onMouseMove,
                        onWheel = onWheel,
                    )
                },
            )
        }
    }
}
