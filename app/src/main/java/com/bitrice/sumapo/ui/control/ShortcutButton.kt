package com.bitrice.sumapo.ui.control

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.bitrice.sumapo.hid.KeyStroke
import com.bitrice.sumapo.slide.SlideAction
import com.bitrice.sumapo.slide.SlideApp

// 選択中のソフトが対応している操作をボタンとして並べる
@Composable
fun ShortcutButton(
    app: SlideApp,
    onPress: (KeyStroke) -> Unit,
    modifier: Modifier = Modifier,
) {
    // SlideAction の定義順で，対応している操作だけを取り出す
    val actions = SlideAction.entries.filter { it in app.shortcuts }

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // 3個ずつ1行に並べる
        actions.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                row.forEach { action ->
                    FilledTonalButton(
                        onClick = { onPress(app.shortcuts.getValue(action).on) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(action.label)
                    }
                }
                // 3個に満たない行は空白で埋めて幅をそろえる
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}