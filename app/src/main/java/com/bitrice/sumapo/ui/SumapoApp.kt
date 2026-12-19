package com.bitrice.sumapo.ui

import android.bluetooth.BluetoothDevice
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.service.HidConnectionState
import com.bitrice.sumapo.ui.presenter.SettingsMenu
import com.bitrice.sumapo.ui.control.Trackpad
import com.bitrice.sumapo.ui.control.rememberPadPreferences
import com.bitrice.sumapo.ui.edit.EditModeScreen
import com.bitrice.sumapo.ui.presenter.PresenterScreen
import com.bitrice.sumapo.ui.presenter.rememberStopwatchState
import com.bitrice.sumapo.ui.presenter.toConnectionInfo

// アプリの画面全体。接続先の一覧・発表者モード・編集モードを切り替える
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
) {
    val context = LocalContext.current
    val connected = connectionState is HidConnectionState.Connected
    val connection = remember(connectionState) { connectionState.toConnectionInfo() }
    val state = rememberSumapoAppState(connected)
    // 画面を切り替えても計測が続くように，ここで持つ
    val stopwatch = rememberStopwatchState()
    val padPreferences = rememberPadPreferences()

    LaunchedEffect(connectionState) { state.onConnectionChanged(connected) }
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

    val settingsMenu: @Composable (Modifier) -> Unit = { modifier ->
        SettingsMenu(
            padSettings = padPreferences.settings,
            onPadChange = padPreferences::save,
            pointerPosition = padPreferences.pointerPosition,
            onPointerPositionChange = padPreferences::savePointerPosition,
            modifier = modifier,
        )
    }

    when {
        state.hostListOpen -> Scaffold(
            topBar = {
                TextButton(onClick = state::goBack, modifier = Modifier.statusBarsPadding()) {
                    Text("← 発表者画面へ")
                }
            },
        ) { innerPadding ->
            HostListScreen(
                hosts = remember(connectionState) { hostCandidates() },
                state = connectionState,
                autoConnectAddress = autoConnectAddress,
                onToggleAutoConnect = onToggleAutoConnect,
                onSelect = onConnect,
                onPairRequest = onPairRequest,
                modifier = Modifier.padding(innerPadding),
            )
        }

        state.editing -> EditModeScreen(
            connection = connection,
            app = state.app,
            openMenu = state.openMenu,
            memo = state.memo,
            onMemoChange = { state.memo = it },
            onEvent = onEvent,
            settingsMenu = settingsMenu,
        )

        else -> {
            val presenter = state.presenterUiState(connection).copy(
                pointerPosition = padPreferences.pointerPosition,
            )
            PresenterScreen(
                state = presenter,
                onEvent = onEvent,
                settingsMenu = settingsMenu,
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
