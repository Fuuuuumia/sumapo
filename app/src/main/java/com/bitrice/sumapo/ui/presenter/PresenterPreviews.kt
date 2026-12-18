package com.bitrice.sumapo.ui.presenter

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

// HTML モック（01〜10）と同じ状態を Android Studio のプレビューで確認するためのもの

private val sampleState = PresenterUiState(
    connection = ConnectionInfo(ConnectionStatus.CONNECTED, "MY-LAPTOP"),
)

@Composable
private fun Presenter(state: PresenterUiState) = PresenterScreen(state = state, onEvent = {})

@Preview(name = "01 発表者モード", widthDp = 390, heightDp = 844)
@Composable
private fun Preview01Presenter() = Presenter(sampleState)

@Preview(name = "未接続", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDisconnected() = Presenter(PresenterUiState())

@Preview(name = "接続中", widthDp = 390, heightDp = 844)
@Composable
private fun PreviewConnecting() =
    Presenter(PresenterUiState(connection = ConnectionInfo(ConnectionStatus.CONNECTING, "MY-LAPTOP")))
