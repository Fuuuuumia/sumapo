package com.bitrice.sumapo.ui.control

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import kotlin.math.roundToInt

internal class PadPreferences(private val store: SharedPreferences) {
    var open by mutableStateOf(false)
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
        open = false
    }
}

@Composable
internal fun rememberPadPreferences(): PadPreferences {
    val context = LocalContext.current
    return remember(context) {
        PadPreferences(context.getSharedPreferences("trackpad", Context.MODE_PRIVATE))
    }
}

@Composable
internal fun PadSettingsButton(preferences: PadPreferences, modifier: Modifier) {
    TextButton(onClick = { preferences.open = true }, modifier = modifier) {
        Text("設定")
    }
    if (!preferences.open) return
    var draft by remember { mutableStateOf(preferences.settings) }
    AlertDialog(
        onDismissRequest = { preferences.open = false },
        title = { Text("トラックパッド設定") },
        text = {
            val view = LocalView.current
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("ポインター感度 ${(draft.sensitivity * 100).roundToInt()}%")
                Slider(
                    value = draft.sensitivity,
                    onValueChange = { draft = draft.copy(sensitivity = it) },
                    valueRange = 0.5f..2f,
                    steps = 14
                )
                PadToggle("ナチュラルスクロール", draft.natural) { draft = draft.copy(natural = it) }
                PadToggle("クリック時の振動", draft.haptics) { enabled ->
                    draft = draft.copy(haptics = enabled)
                    if (enabled) view.performPadClickFeedback()
                }
                Text("ドラッグするには、ダブルタップの2回目で指を離さずに動かします。")
            }
        },
        confirmButton = { TextButton(onClick = { preferences.save(draft) }) { Text("保存") } },
        dismissButton = { TextButton(onClick = { preferences.open = false }) { Text("キャンセル") } }
    )
}

@Composable
private fun PadToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onCheckedChange = null)
    }
}
