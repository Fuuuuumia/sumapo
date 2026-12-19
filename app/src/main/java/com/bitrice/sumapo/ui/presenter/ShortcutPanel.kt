package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.ui.theme.SumapoColors

// 1行の高さ。スライドで行を選ぶ計算（TabSlide.kt）でも使う
internal val PanelRowHeight = 44.dp

// パネルの1行
data class PanelItem(
    val label: String,
    // PC に送るキーの表示（未対応なら "?"）
    val keyHint: String,
    val active: Boolean = false,
)

// パネルの中身
data class PanelState(
    val title: String,
    // 0 番目が一番下（親指に近い側）に並ぶ
    val items: List<PanelItem>,
    // 選択中の行。下から数える。null なら選択なし
    val focusedIndex: Int? = null,
)

// 画面／タイマー／演出のショートカット一覧
@Composable
fun ShortcutPanel(
    state: PanelState,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    squareBottomStart: Boolean = false,
    squareBottomEnd: Boolean = false,
) {
    val radius = 24.dp
    val shape = RoundedCornerShape(
        topStart = radius,
        topEnd = radius,
        bottomStart = if (squareBottomStart) 0.dp else radius,
        bottomEnd = if (squareBottomEnd) 0.dp else radius,
    )
    Column(
        modifier = modifier
            .shadow(24.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(SumapoColors.Panel, shape)
            .border(1.dp, SumapoColors.White16, shape)
            .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(state.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            state.focusedIndex?.let {
                Text(
                    text = "${it + 1} / ${state.items.size}",
                    color = SumapoColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        // 項目が多くて入りきらないときはスクロール（初めは一番下を見せる）
        Column(Modifier.verticalScroll(rememberScrollState(), reverseScrolling = true)) {
            state.items.indices.reversed().forEach { index ->
                PanelRow(
                    item = state.items[index],
                    focused = index == state.focusedIndex,
                    onClick = { onItemClick(index) },
                )
            }
        }
    }
}

@Composable
private fun PanelRow(item: PanelItem, focused: Boolean, onClick: () -> Unit) {
    val background = when {
        focused -> SumapoColors.Accent
        item.active -> SumapoColors.White12
        else -> Color.Transparent
    }
    // 画面が小さくて隠れている行を選んだら，見える位置までスクロールする
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(focused) {
        if (focused) requester.bringIntoView()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .height(PanelRowHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(item.label, color = if (focused) SumapoColors.OnAccent else Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        KeyHint(item.keyHint, onAccent = focused)
    }
}

// 右端のキー表示
@Composable
private fun KeyHint(text: String, onAccent: Boolean) {
    Text(
        text = text,
        color = if (onAccent) SumapoColors.OnAccent else Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .background(if (onAccent) Color.Black.copy(alpha = 0.14f) else SumapoColors.White12, RoundedCornerShape(6.dp))
            .defaultMinSize(minWidth = 22.dp)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    )
}
