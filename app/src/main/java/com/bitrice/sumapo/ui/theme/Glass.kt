package com.bitrice.sumapo.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ガラス風の下地（半透明の塗り＋上辺が明るい枠＋影）
//
// HTML の backdrop-filter（背景のぼかし）は Compose では再現できないので省いている。
// 塗りと枠は drawBehind で描くので，子要素（タブの接続部など）が枠の上に重なる。
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(50),
    fill: Color = SumapoColors.GlassFill,
    border: Color = SumapoColors.GlassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 8.dp,
): Modifier = this
    .shadow(elevation, shape, clip = false, ambientColor = Color.Black, spotColor = Color.Black)
    .drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(outline, fill)
        // 上辺だけ明るくして，光が当たっているように見せる
        drawOutline(
            outline,
            Brush.verticalGradient(
                0f to SumapoColors.GlassHighlight,
                0.35f to border,
                1f to border,
            ),
            style = Stroke(borderWidth.toPx()),
        )
    }

// メニュー（ドロップダウン）用の下地
fun Modifier.menuSurface(shape: Shape = RoundedCornerShape(20.dp)): Modifier =
    glass(
        shape = shape,
        fill = SumapoColors.MenuFill,
        border = SumapoColors.MenuBorder,
        elevation = 16.dp,
    )
