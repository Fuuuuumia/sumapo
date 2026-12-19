package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.component.AppBadge
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// 画面上部のバー：接続先とスライドソフトを示すピル＋「…」ボタン
@Composable
fun TopBar(
    connection: ConnectionInfo,
    app: SlideApp,
    onHostClick: () -> Unit,
    onAppClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .glass(CircleShape)
                .clip(CircleShape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HostLabel(
                connection = connection,
                onClick = onHostClick,
                modifier = Modifier.weight(1f),
            )
            // 区切り線
            Spacer(
                Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(SumapoColors.White18),
            )
            AppSelector(app = app, onClick = onAppClick)
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .glass(CircleShape)
                .clip(CircleShape)
                .clickable(onClick = onMoreClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(SumapoIcons.More, contentDescription = "メニュー", tint = SumapoColors.TextPrimary, modifier = Modifier.size(18.dp))
        }
    }
}

// 接続状態の点と PC 名。押すと接続先を選ぶ
@Composable
private fun HostLabel(
    connection: ConnectionInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dotColor = when (connection.status) {
        ConnectionStatus.CONNECTED -> SumapoColors.Green
        ConnectionStatus.CONNECTING -> SumapoColors.Orange
        ConnectionStatus.DISCONNECTED -> SumapoColors.Gray
    }
    val label = when (connection.status) {
        ConnectionStatus.CONNECTED -> connection.hostName.orEmpty()
        ConnectionStatus.CONNECTING -> "${connection.hostName.orEmpty()} に接続中…"
        ConnectionStatus.DISCONNECTED -> "未接続"
    }
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(dotColor, CircleShape),
        )
        Icon(SumapoIcons.Laptop, contentDescription = null, tint = SumapoColors.TextPrimary, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            color = if (connection.status == ConnectionStatus.DISCONNECTED) SumapoColors.TextSecondary else SumapoColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// 使用中のスライドソフト。押すとソフトを選ぶメニューが開く
@Composable
private fun AppSelector(app: SlideApp, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AppBadge(app)
        Box {
            SlideApp.entries.forEach {
                Text(
                    text = it.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier
                        .alpha(0f)
                        .clearAndSetSemantics {},
                )
            }
            Text(
                text = app.label,
                color = SumapoColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
        Icon(SumapoIcons.ChevronDown, contentDescription = "プロファイルを選択", tint = SumapoColors.TextPrimary, modifier = Modifier.size(12.dp))
    }
}
