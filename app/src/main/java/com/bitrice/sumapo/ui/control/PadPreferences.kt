package com.bitrice.sumapo.ui.control

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

internal class PadPreferences(private val store: SharedPreferences) {
    var settings by mutableStateOf(
        PadSettings(
            sensitivity = store.getFloat("sensitivity", 1f),
            natural = store.getBoolean("natural", true),
            haptics = store.getBoolean("haptics", true)
        )
    )
        private set

    fun save(value: PadSettings) {
        settings = value
        store.edit()
            .putFloat("sensitivity", value.sensitivity)
            .putBoolean("natural", value.natural)
            .putBoolean("haptics", value.haptics)
            .apply()
    }
}

@Composable
internal fun rememberPadPreferences(): PadPreferences {
    val context = LocalContext.current
    return remember(context) {
        PadPreferences(context.getSharedPreferences("trackpad", Context.MODE_PRIVATE))
    }
}
