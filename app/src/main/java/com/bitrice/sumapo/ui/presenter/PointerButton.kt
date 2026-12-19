package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// 右端の縦長ボタン。押している間だけレーザーポインターを出す
//
// 押したとき onPressChange(true)，離したとき（指が画面外に出て取り消されたときも）onPressChange(false)。
// 押したまま指を動かしてもポインターは動かさない（移動はジャイロで行う）
@Composable
fun PointerButton(
    enabled: Boolean,
    active: Boolean,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnPressChange by rememberUpdatedState(onPressChange)
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .width(64.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .glass(
                shape = shape,
                fill = if (active) SumapoColors.Red.copy(alpha = 0.4f) else SumapoColors.GlassFill,
                border = if (active) SumapoColors.RedBorder else SumapoColors.GlassBorder,
            )
            .clip(shape)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        currentOnPressChange(true)
                        try {
                            awaitRelease()
                        } finally {
                            currentOnPressChange(false)
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        VerticalText(if (active) "ポインター表示中" else "ポインター召喚")
    }
}

// 縦書き（Compose には writing-mode がないので1文字ずつ縦に並べる）
@Composable
private fun VerticalText(text: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.8.dp),
    ) {
        text.forEach { ch ->
            Text(
                text = ch.toString(),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                // 長音記号は縦書きでは90度回す
                modifier = if (ch in ROTATED_IN_VERTICAL) Modifier.rotate(90f) else Modifier,
            )
        }
    }
}

private const val ROTATED_IN_VERTICAL = "ー～…"
