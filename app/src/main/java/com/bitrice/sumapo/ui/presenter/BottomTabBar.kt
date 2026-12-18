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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.ui.component.SumapoIcons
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

// カプセル型のタブバー。選択中は青，使えないタブはグレーアウトして押せなくする
@Composable
fun BottomTabBar(
    selected: PresenterTab?,
    disabled: Set<PresenterTab>,
    onSelect: (PresenterTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(64.dp)
            .glass(RoundedCornerShape(32.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PresenterTab.entries.forEach { tab ->
            TabItem(
                tab = tab,
                selected = tab == selected,
                enabled = tab !in disabled,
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
