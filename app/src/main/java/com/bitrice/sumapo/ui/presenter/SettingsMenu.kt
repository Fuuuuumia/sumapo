package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.control.PadSettings
import com.bitrice.sumapo.ui.control.performPadClickFeedback
import com.bitrice.sumapo.ui.control.PointerPosition
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.menuSurface
import kotlin.math.roundToInt

@Composable
internal fun SettingsMenu(
    padSettings: PadSettings,
    onPadChange: (PadSettings) -> Unit,
    modifier: Modifier = Modifier,
    pointerPosition: PointerPosition = PointerPosition.RIGHT,
    onPointerPositionChange: (PointerPosition) -> Unit = {},
    pointerSpeed: Float = 1f,
    onPointerSpeedChange: (Float) -> Unit = {},
    hidePointerInPadMode: Boolean = true,
    onHidePointerChange: (Boolean) -> Unit = {},
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .width(308.dp)
            .menuSurface(shape)
            .padding(8.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            "設定",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(SumapoColors.White12))
        PointerSection(pointerPosition, onPointerPositionChange, pointerSpeed, onPointerSpeedChange)
        TrackpadSection(padSettings, onPadChange, hidePointerInPadMode, onHidePointerChange)
    }
}

@Composable
private fun PointerSection(
    position: PointerPosition,
    onChange: (PointerPosition) -> Unit,
    speed: Float,
    onSpeedChange: (Float) -> Unit,
) {
    Row(
        Modifier.padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PointerIndicator(SumapoColors.Accent, Modifier.size(18.dp))
        Text("ポインター", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
    Row(
        Modifier.fillMaxWidth().selectableGroup()
            .background(SumapoColors.White10, RoundedCornerShape(12.dp))
            .padding(4.dp),
    ) {
        PointerPosition.entries.forEach { option ->
            val selected = position == option
            Box(
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) SumapoColors.Accent else Color.Transparent)
                    .selectable(selected, role = Role.RadioButton) { onChange(option) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    option.label,
                    color = if (selected) SumapoColors.OnAccent else Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
    Box(Modifier.height(8.dp))
    // ボタンを押してスマホを振ったときのカーソルの速さ（20%〜300%，10%刻み）
    PercentSlider(
        label = "ポインター速度",
        value = speed,
        onChange = onSpeedChange,
        range = 0.2f..3f,
        steps = 27,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrackpadSection(
    settings: PadSettings,
    onChange: (PadSettings) -> Unit,
    fullScreen: Boolean,
    onFullScreenChange: (Boolean) -> Unit,
) {
    val view = LocalView.current
    Row(
        Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(SumapoIcons.Touchpad, null, Modifier.size(18.dp), tint = SumapoColors.Accent)
        Text("パッド", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
    PercentSlider(
        label = "カーソル感度",
        value = settings.sensitivity,
        onChange = { onChange(settings.copy(sensitivity = it)) },
        range = 0.1f..2f,
        steps = 18,
    )
    PadToggle("常に全画面", fullScreen, onFullScreenChange)
    PadToggle("ナチュラルスクロール", settings.natural) { onChange(settings.copy(natural = it)) }
    PadToggle("クリック時の振動", settings.haptics) {
        onChange(settings.copy(haptics = it))
        if (it) view.performPadClickFeedback()
    }
}

// 倍率をパーセントで表示するスライダー（カーソル感度・ポインター速度で共通）
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PercentSlider(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
) {
    val percent = "${(value * 100).roundToInt()}%"
    Column(
        Modifier.background(SumapoColors.White10, RoundedCornerShape(12.dp))
            .padding(start = 12.dp, end = 12.dp, top = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), color = SumapoColors.TextPrimary, fontSize = 14.sp)
            Text(percent, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.background(SumapoColors.White12, RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp))
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            modifier = Modifier.semantics {
                contentDescription = label
                stateDescription = percent
            },
            thumb = {
                Box(Modifier.size(22.dp).background(Color.White, CircleShape))
            },
            track = {
                val fraction = (value - range.start) / (range.endInclusive - range.start)
                Box(Modifier.fillMaxWidth().height(6.dp).background(SumapoColors.White18, CircleShape)) {
                    Box(Modifier.fillMaxWidth(fraction).height(6.dp).background(SumapoColors.Accent, CircleShape))
                }
            },
        )
    }
}

@Composable
private fun PadToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), color = SumapoColors.TextPrimary, fontSize = 14.sp)
        Box(
            Modifier.size(42.dp, 26.dp)
                .background(if (checked) SumapoColors.Accent else SumapoColors.White18, CircleShape)
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(20.dp).background(Color.White, CircleShape))
        }
    }
}
