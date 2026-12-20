package com.bitrice.sumapo.ui.presenter

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.service.HidConnectionState
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.component.AppBadge
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.theme.KeyColor
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.currentKeyColor
import com.bitrice.sumapo.ui.theme.menuSurface

// 上部バーから開くメニューの種類
enum class TopBarMenu { HOST_SELECT, MORE, APP_SELECT, SETTINGS, COLOR }

// 接続ホストの選択メニュー
@SuppressLint("MissingPermission")
@Composable
fun HostSelectMenu(
    hosts: List<BluetoothDevice>,
    state: HidConnectionState,
    autoConnectAddress: String?,
    onSelect: (BluetoothDevice) -> Unit,
    onToggleAutoConnect: (BluetoothDevice) -> Unit,
    onPairRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(280.dp)
            .menuSurface()
            .padding(6.dp),
    ) {
        Text(
            text = "接続先のPC",
            color = SumapoColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
        )
        if (hosts.isEmpty()) {
            Text(
                text = "ペアリング済みのPCがありません",
                color = SumapoColors.TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(12.dp),
            )
        }
        hosts.forEach { device ->
            // 接続状態に応じた表示（関係ない PC は null）
            val status = when {
                state is HidConnectionState.Connected && state.device == device -> "接続済み"
                state is HidConnectionState.Connecting && state.device == device -> "接続中…"
                else -> null
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (status != null) SumapoColors.White12 else Color.Transparent)
                    .clickable { onSelect(device) }
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(SumapoIcons.Laptop, contentDescription = null, tint = SumapoColors.TextPrimary, modifier = Modifier.size(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = device.name ?: device.address,
                        color = SumapoColors.TextPrimary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (status != null) {
                        Text(
                            text = status,
                            color = if (state is HidConnectionState.Connected) SumapoColors.Green else SumapoColors.Orange,
                            fontSize = 11.sp,
                        )
                    }
                }
                Text("自動", color = SumapoColors.TextSecondary, fontSize = 11.sp)
                Switch(
                    checked = device.address == autoConnectAddress,
                    onCheckedChange = { onToggleAutoConnect(device) },
                )
            }
        }
        // 区切り線
        Spacer(
            Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(SumapoColors.White12),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onPairRequest)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("＋ PCとペアリング", color = SumapoColors.Accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// 「…」ボタンから開くメニュー
@Composable
fun MoreMenu(
    editing: Boolean,
    onToggleEditMode: () -> Unit,
    onSettings: () -> Unit,
    onColor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(260.dp)
            .menuSurface()
            .padding(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SumapoColors.White10)
                .clickable(onClick = onToggleEditMode)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(SumapoIcons.Pencil, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(
                text = if (editing) "発表者モードに戻る" else "編集モードに切り替え",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(
            Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(SumapoColors.White12),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onSettings)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("設定", color = SumapoColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Icon(SumapoIcons.ChevronRight, null, Modifier.size(16.dp), tint = SumapoColors.TextSecondary)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onColor)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("カラー", color = SumapoColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Box(Modifier.size(14.dp).background(currentKeyColor.color, CircleShape))
            Text(currentKeyColor.label, color = SumapoColors.TextSecondary, fontSize = 12.sp)
            Icon(SumapoIcons.ChevronRight, null, Modifier.size(16.dp), tint = SumapoColors.TextSecondary)
        }
    }
}

// スライドソフトの選択メニュー
@Composable
fun AppSelectMenu(
    selected: SlideApp,
    onSelect: (SlideApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(220.dp)
            .menuSurface()
            .padding(6.dp),
    ) {
        Text(
            text = "プロファイル",
            color = SumapoColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
        )
        menuOrder.forEach { app ->
            val isSelected = app == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) SumapoColors.White12 else Color.Transparent)
                    .clickable { onSelect(app) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppBadge(app)
                Text(app.label, color = SumapoColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                if (isSelected) {
                    Icon(SumapoIcons.Check, contentDescription = "選択中", tint = SumapoColors.Accent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// キーカラーの選択メニュー
@Composable
fun ColorSelectMenu(
    selected: KeyColor,
    onSelect: (KeyColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(220.dp)
            .menuSurface()
            .padding(6.dp),
    ) {
        Text(
            text = "カラー",
            color = SumapoColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
        )
        KeyColor.entries.forEach { keyColor ->
            val isSelected = keyColor == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) SumapoColors.White12 else Color.Transparent)
                    .clickable { onSelect(keyColor) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.size(20.dp).background(keyColor.color, CircleShape))
                Text(keyColor.label, color = SumapoColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                if (isSelected) {
                    Icon(SumapoIcons.Check, contentDescription = "選択中", tint = SumapoColors.Accent, modifier = Modifier.size(16.dp))
                }
            }
        }
        Text(
            text = "接続済みの表示は、どのカラーでも緑のままです",
            color = SumapoColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 12.dp, top = 6.dp, end = 12.dp, bottom = 8.dp),
        )
    }
}

// モックの並び順
private val menuOrder = listOf(SlideApp.CANVA, SlideApp.POWERPOINT, SlideApp.GOOGLE_SLIDES, SlideApp.DESKTOP)

// メニューの外側をタップしたら閉じるための透明な面
@Composable
fun DismissLayer(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clickable(
            interactionSource = null,
            indication = null,
            onClick = onDismiss,
        ),
    )
}
