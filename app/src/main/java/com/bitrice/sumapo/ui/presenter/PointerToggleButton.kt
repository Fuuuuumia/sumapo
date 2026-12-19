package com.bitrice.sumapo.ui.presenter

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.control.performPadClickFeedback
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass
import kotlinx.coroutines.launch

// 選択中のソフトで使えないときの色
private val DisabledColor = Color.White.copy(alpha = 0.3f)

// タップするたびに PC 側のポインターの表示を切り替えるボタン
//
// PC 側の ON/OFF は分からないので，表示はしない（送ったキーからの推測は SumapoAppState が持つ）。
// キーを送ったときだけ，背景を一瞬赤く光らせて振動させる
@Composable
fun PointerToggleButton(
    enabled: Boolean,
    connected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val flash = remember { Animatable(0f) }

    Row(
        modifier = modifier
            .glass(
                shape = CircleShape,
                fill = lerp(SumapoColors.GlassFill, SumapoColors.Red.copy(alpha = 0.4f), flash.value),
                border = lerp(SumapoColors.GlassBorder, SumapoColors.RedBorder, flash.value),
            )
            .clip(CircleShape)
            .clickable(role = Role.Button) {
                if (!enabled) {
                    Toast.makeText(context, "Canvaではカーソルを動かして指せます", Toast.LENGTH_SHORT).show()
                    return@clickable
                }
                onClick()
                if (connected) {
                    view.performPadClickFeedback()
                    scope.launch {
                        flash.snapTo(1f)
                        flash.animateTo(0f, tween(durationMillis = 400))
                    }
                }
            }
            .semantics {
                contentDescription = if (enabled) "ポインター切替" else "ポインター切替（Canvaでは使えません）"
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        PointerIndicator(
            color = if (enabled) SumapoColors.Red else DisabledColor,
            modifier = Modifier
                .size(18.dp)
                .drawBehind {
                    // 背後に薄い円を重ねて，光って見えるようにする
                    if (enabled) {
                        drawCircle(SumapoColors.Red.copy(alpha = 0.25f), radius = size.minDimension * 0.7f)
                    }
                },
        )
        Text(
            text = "ポインター",
            color = if (enabled) SumapoColors.TextPrimary else DisabledColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            // 幅が足りないときは文字だけを縮め，⇄ は残す
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(
            SumapoIcons.Swap,
            contentDescription = null,
            tint = if (enabled) SumapoColors.TextSecondary else DisabledColor,
            modifier = Modifier.size(16.dp),
        )
    }
}
