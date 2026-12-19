package com.bitrice.sumapo.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bitrice.sumapo.slide.SlideApp

@Composable
fun AppBadge(app: SlideApp, modifier: Modifier = Modifier) {
    val icon = when (app) {
        SlideApp.CANVA -> SumapoIcons.Design
        SlideApp.POWERPOINT -> SumapoIcons.Presentation
        SlideApp.GOOGLE_SLIDES -> SumapoIcons.SlideDeck
        SlideApp.DESKTOP -> SumapoIcons.Desktop
    }
    Image(
        imageVector = icon,
        contentDescription = null,
        modifier = modifier.size(22.dp),
    )
}
