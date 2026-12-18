package com.bitrice.sumapo.ui.control

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

import gg.padkit.PadKit
import gg.padkit.controls.ControlAnalog
import gg.padkit.ids.Id

@Composable
fun JoystickPad(
    modifier: Modifier = Modifier,
    onMouseMove: (Int, Int) -> Unit = { _, _ -> }
) {
    val stickId = Id.ContinuousDirection(0)
    val direction = remember { mutableStateOf(Offset.Zero) }

    val currentOnMouseMove by rememberUpdatedState(onMouseMove)

    val speed = 16f

    // スティックを倒している間、移動量を送信
    LaunchedEffect(direction.value != Offset.Zero) {
        while (isActive && direction.value != Offset.Zero) {
            val axis = direction.value

            val dx = (axis.x * speed).roundToInt()
            val dy = (-axis.y * speed).roundToInt()
            currentOnMouseMove(dx, dy)


            delay(10L)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PadKit(
            modifier = Modifier.size(220.dp),

            onInputStateUpdated = { input ->
                direction.value = input.getContinuousDirection(
                    stickId,
                    default = Offset.Zero
                )
            }
        ) {
            ControlAnalog(
                id = stickId,
                foregroundSize = 0.45f,
                //背景
                background = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            )
                            .border(
                                3.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                CircleShape
                            )
                    )
                },
                //joystick本体
                foreground = { pressed ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(8.dp, CircleShape)
                            .background(
                                if (pressed.value)
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                else
                                    MaterialTheme.colorScheme.primary,
                                CircleShape
                            )
                    )
                }
            )
        }

        val axis = direction.value
    }
}