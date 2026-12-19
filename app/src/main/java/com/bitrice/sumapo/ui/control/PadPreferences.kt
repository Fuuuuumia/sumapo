package com.bitrice.sumapo.ui.control

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bitrice.sumapo.data.PresenterSettings

enum class PointerPosition(val label: String) {
    NONE("なし"), LEFT("左"), RIGHT("右")
}

internal class PadPreferences(initial: PresenterSettings) {
    var pointerPosition by mutableStateOf(
        PointerPosition.entries.find { it.name == initial.pointerPosition } ?: PointerPosition.RIGHT
    )
    var hidePointerInCursorMode by mutableStateOf(initial.hidePointer)
    var settings by mutableStateOf(PadSettings(initial.sensitivity, initial.natural, initial.haptics))

    fun snapshot(profile: String, cursorMode: Boolean) = PresenterSettings(
        profile = profile,
        cursorMode = cursorMode,
        pointerPosition = pointerPosition.name,
        hidePointer = hidePointerInCursorMode,
        sensitivity = settings.sensitivity,
        natural = settings.natural,
        haptics = settings.haptics,
    )
}
