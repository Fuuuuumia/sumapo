package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// 画面端の縦長ボタン。押している間だけレーザーポインターを出す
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
        PointerIndicator(
            color = if (active) SumapoColors.Red else SumapoColors.TextPrimary,
            modifier = Modifier.size(24.dp).semantics { contentDescription = "レーザーを長押しで表示" },
        )
    }
}

@Composable
internal fun PointerIndicator(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val unit = size.minDimension / 24f
        drawCircle(color, radius = 9 * unit, style = Stroke(1.6f * unit))
        drawCircle(color, radius = 3 * unit)
    }
}
