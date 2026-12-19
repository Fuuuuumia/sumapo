package com.bitrice.sumapo.ui.control

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

enum class PointerPosition(val label: String) {
    NONE("なし"), LEFT("左"), RIGHT("右")
}

internal class PadPreferences(private val store: SharedPreferences) {
    var pointerPosition by mutableStateOf(
        store.getString("pointerPosition", null)?.let { saved ->
            PointerPosition.entries.find { it.name == saved }
        } ?: PointerPosition.RIGHT
    )
        private set

    fun savePointerPosition(position: PointerPosition) {
        pointerPosition = position
        store.edit().putString("pointerPosition", position.name).apply()
    }

    // ポインター召喚ボタンでスマホを振ったときのカーソルの速度（倍率）
    var pointerSpeed by mutableStateOf(store.getFloat("pointerSpeed", 1f))
        private set

    fun savePointerSpeed(speed: Float) {
        pointerSpeed = speed
        store.edit().putFloat("pointerSpeed", speed).apply()
    }

    var hidePointerInCursorMode by mutableStateOf(store.getBoolean("hidePointerInCursorMode", true))
        private set

    fun saveHidePointerInCursorMode(enabled: Boolean) {
        hidePointerInCursorMode = enabled
        store.edit().putBoolean("hidePointerInCursorMode", enabled).apply()
    }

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
