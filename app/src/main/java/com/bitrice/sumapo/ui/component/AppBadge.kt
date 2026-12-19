package com.bitrice.sumapo.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.slide.SlideApp

// スライドソフトごとのバッジの色と文字
val SlideApp.badgeColor: Color
    get() = when (this) {
        SlideApp.CANVA -> Color(0xFF7D2AE8)
        SlideApp.POWERPOINT -> Color(0xFFC43E1C)
        SlideApp.GOOGLE_SLIDES -> Color(0xFFB45309)
        SlideApp.DESKTOP -> Color(0xFF2563EB)
    }

val SlideApp.badgeLetter: String
    get() = when (this) {
        SlideApp.CANVA -> "C"
        SlideApp.POWERPOINT -> "P"
        SlideApp.GOOGLE_SLIDES -> "G"
        SlideApp.DESKTOP -> "D"
    }

// スライドソフトを表す角丸の四角
@Composable
fun AppBadge(app: SlideApp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(22.dp)
            .background(app.badgeColor, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = app.badgeLetter,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
