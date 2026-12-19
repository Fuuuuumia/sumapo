package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.control.performPadClickFeedback
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// 下部タブ。カーソル以外はタップするとパネルが開く
enum class PresenterTab(val label: String, val icon: ImageVector) {
    CURSOR("カーソル", SumapoIcons.Cursor),
    SCREEN("画面", SumapoIcons.Screen),
    TIMER("タイマー", SumapoIcons.Timer),
    EFFECT("演出", SumapoIcons.Sparkle);

    val opensPanel: Boolean get() = this != CURSOR
}

// タブの上端からパネルの下端までの距離（パネルは下部バーの 10dp 上に置く）
internal val TabToPanelGap = 18.dp

// カプセル型のタブバー。選択中は青，使えないタブはグレーアウトして押せなくする
@Composable
fun BottomTabBar(
    selected: PresenterTab?,
    disabled: Set<PresenterTab>,
    panelOpen: Boolean,
    onSelect: (PresenterTab) -> Unit,
    // タブのパネルに並ぶ行の数
    itemCount: (PresenterTab) -> Int,
    onSlide: (PresenterTab, Int?) -> Unit,
    onSlideEnd: () -> Unit,
    onSlideCancel: () -> Unit,
    cursorMode: Boolean = selected == PresenterTab.CURSOR,
    modifier: Modifier = Modifier,
) {
    val tabs = PresenterTab.entries
    val view = LocalView.current
    // スライドの途中で再コンポーズされても，最新の値を使う
    val currentDisabled by rememberUpdatedState(disabled)
    val currentItemCount by rememberUpdatedState(itemCount)
    val currentOnSlide by rememberUpdatedState(onSlide)
    val currentOnSlideEnd by rememberUpdatedState(onSlideEnd)
    val currentOnSlideCancel by rememberUpdatedState(onSlideCancel)
    Row(
        modifier = modifier
            .height(64.dp)
            .pointerInput(view) {
                detectTabSlide(
                    disabled = { currentDisabled },
                    itemCount = { currentItemCount(it) },
                    onStep = { view.performPadClickFeedback() },
                    onSlide = { tab, item -> currentOnSlide(tab, item) },
                    onEnd = { currentOnSlideEnd() },
                    onCancel = { currentOnSlideCancel() },
                )
            }
            .glass(RoundedCornerShape(32.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = tab == selected || (tab == PresenterTab.CURSOR && cursorMode)
            TabItem(
                tab = tab,
                selected = isSelected,
                enabled = tab !in disabled,
                connectToPanel = isSelected && panelOpen && tab.opensPanel,
                isFirst = index == 0,
                isLast = index == tabs.lastIndex,
                onClick = { onSelect(tab) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TabItem(
    tab: PresenterTab,
    selected: Boolean,
    enabled: Boolean,
    connectToPanel: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = when {
        !enabled -> DisabledTabColor
        selected -> SumapoColors.Accent
        else -> Color.White
    }
    Column(
        modifier = modifier
            .height(50.dp)
            // clip より前で描くので，タブの外（上のパネル側）まで描ける
            .drawBehind {
                if (connectToPanel) {
                    drawPanelConnector(
                        color = SumapoColors.Panel,
                        drawLeftFillet = !isFirst,
                        drawRightFillet = !isLast,
                    )
                }
            }
            .clip(RoundedCornerShape(26.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Icon(tab.icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
        Text(
            text = tab.label,
            color = color,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private val DisabledTabColor = Color.White.copy(alpha = 0.3f)

// 選択中のタブと上のパネルを一続きに見せる部分。
// タブの背後をパネルの色で塗り，上に伸ばしてパネルにつなげる。
// パネルとの継ぎ目には内側に丸い角（フィレット）を付ける。
private fun DrawScope.drawPanelConnector(
    color: Color,
    drawLeftFillet: Boolean,
    drawRightFillet: Boolean,
) {
    // パネルの枠線にも 1dp 重ねて，継ぎ目の線を隠す
    val top = -(TabToPanelGap + 1.dp).toPx()
    val bottomRadius = 26.dp.toPx()
    val fillet = 10.dp.toPx()
    val w = size.width

    val body = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = top,
                right = w,
                bottom = size.height,
                topLeftCornerRadius = CornerRadius.Zero,
                topRightCornerRadius = CornerRadius.Zero,
                bottomRightCornerRadius = CornerRadius(bottomRadius),
                bottomLeftCornerRadius = CornerRadius(bottomRadius),
            ),
        )
    }
    drawPath(body, color)

    if (drawLeftFillet) {
        val left = Path().apply {
            moveTo(-fillet, top)
            lineTo(0f, top)
            lineTo(0f, top + fillet)
            arcTo(Rect(Offset(-fillet, top + fillet), fillet), 0f, -90f, false)
            close()
        }
        drawPath(left, color)
    }
    if (drawRightFillet) {
        val right = Path().apply {
            moveTo(w + fillet, top)
            lineTo(w, top)
            lineTo(w, top + fillet)
            arcTo(Rect(Offset(w + fillet, top + fillet), fillet), 180f, 90f, false)
            close()
        }
        drawPath(right, color)
    }
}
