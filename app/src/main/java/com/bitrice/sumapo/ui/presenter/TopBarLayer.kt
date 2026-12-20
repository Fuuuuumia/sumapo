package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.UiEvent
import com.bitrice.sumapo.ui.theme.currentKeyColor

// 上部バーと，そこから開くメニュー。画面の一番上に重ねる
@Composable
fun BoxScope.TopBarLayer(
    connection: ConnectionInfo,
    app: SlideApp,
    openMenu: TopBarMenu?,
    editing: Boolean,
    onEvent: (UiEvent) -> Unit,
    settingsMenu: @Composable (Modifier) -> Unit,
    // 接続先メニューの中身（SumapoApp で作って渡す）
    hostMenu: @Composable (Modifier) -> Unit = {},
) {
    if (openMenu != null) {
        DismissLayer(onDismiss = { onEvent(UiEvent.DismissMenu) }, modifier = Modifier.matchParentSize())
    }
    TopBar(
        connection = connection,
        app = app,
        onHostClick = { onEvent(UiEvent.HostClick) },
        onAppClick = { onEvent(UiEvent.AppMenuClick) },
        onMoreClick = { onEvent(UiEvent.MoreClick) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 14.dp),
    )
    when (openMenu) {

        //ホスト選択ドロップダウンの出現位置
        TopBarMenu.HOST_SELECT -> hostMenu(
            Modifier
                .align(Alignment.TopStart)
                .padding(top = MenuTop, start = 12.dp),
        )

        TopBarMenu.MORE -> MoreMenu(
            editing = editing,
            onSettings = { onEvent(UiEvent.SettingsClick) },
            onColor = { onEvent(UiEvent.ColorClick) },
            onToggleEditMode = { onEvent(UiEvent.ToggleEditMode) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = MenuTop, end = 12.dp),
        )
        // 「…」ボタン（44dp＋間隔 8dp）の左にそろえる
        TopBarMenu.APP_SELECT -> AppSelectMenu(
            selected = app,
            onSelect = { onEvent(UiEvent.SelectApp(it)) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = MenuTop, end = 64.dp),
        )
        TopBarMenu.SETTINGS -> settingsMenu(
            Modifier.align(Alignment.TopEnd).padding(start = 12.dp, top = MenuTop, end = 12.dp, bottom = 12.dp),
        )
        // 「…」メニューと同じ位置
        TopBarMenu.COLOR -> ColorSelectMenu(
            selected = currentKeyColor,
            onSelect = {
                currentKeyColor = it
                onEvent(UiEvent.DismissMenu)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = MenuTop, end = 12.dp),
        )
        null -> Unit
    }
}

// 上部バーの上端 14dp ＋ バーの高さ 44dp ＋ 間隔 8dp
private val MenuTop = 66.dp
