package com.bitrice.sumapo.ui

import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import com.bitrice.sumapo.data.MemoRepository
import com.bitrice.sumapo.data.PresenterSettings
import com.bitrice.sumapo.data.SavedMemo
import com.bitrice.sumapo.data.SettingsStore
import com.bitrice.sumapo.data.presenterMemo
import com.bitrice.sumapo.data.presenterSettings
import com.bitrice.sumapo.ui.control.PadPreferences
import java.io.IOException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.withContext

private data class InitialValues(val settings: PresenterSettings, val memo: SavedMemo)

@Composable
internal fun rememberPresenterState(connected: Boolean): Pair<SumapoAppState, PadPreferences>? {
    val context = LocalContext.current.applicationContext
    val settings = remember(context) { SettingsStore(context.presenterSettings) }
    val memos = remember(context) { MemoRepository(context.presenterMemo) }
    // 読み込み前に初期値で上書きしない。
    val loaded by produceState<InitialValues?>(null, settings, memos) {
        while (value == null) {
            try {
                value = InitialValues(settings.read(), memos.read())
            } catch (_: IOException) {
                Toast.makeText(context, "読み込みに失敗しました。再試行します", Toast.LENGTH_SHORT).show()
                delay(3000)
            }
        }
    }
    val initial = loaded
    if (initial == null) {
        Text("読み込み中…")
        return null
    }
    val restored = remember(initial) {
        SumapoAppState(
            openHostMenu = !connected,
            savedProfile = initial.settings.profile,
            initialMemo = initial.memo.text,
            initialPage = initial.memo.page,
            initialCursorMode = initial.settings.cursorMode,
        )
    }
    val state = rememberSaveable(saver = SumapoAppState.saverFor(restored)) { restored }
    val pad = remember(initial) { PadPreferences(initial.settings) }
    PersistChanges(initial.settings, { pad.snapshot(state.app.name, state.cursorMode) }, settings::save)
    PersistChanges(initial.memo, state::memoSnapshot, memos::save)
    return state to pad
}

@Composable
private fun <T> PersistChanges(initial: T, snapshot: () -> T, save: suspend (T) -> Unit) {
    val context = LocalContext.current.applicationContext
    LaunchedEffect(initial) {
        var lastSaved = initial
        suspend fun saveIfChanged(current: T) {
            if (current == lastSaved) return
            withContext(NonCancellable) { save(current) }
            lastSaved = current
        }

        try {
            // 入力が書き込みより速い場合は、次に最新の内容だけを保存する。
            snapshotFlow(snapshot).conflate().onEach { saveIfChanged(it) }
                .retryWhen { cause, attempt ->
                    if (cause !is IOException) return@retryWhen false
                    if (attempt == 0L) {
                        Toast.makeText(context, "保存に失敗しました。再試行します", Toast.LENGTH_SHORT).show()
                    }
                    delay(1500)
                    true
                }.collect {}
        } finally {
            // 画面を閉じる直前の、まだ通知されていない変更も書き込む。
            try {
                saveIfChanged(snapshot())
            } catch (_: IOException) {
                Toast.makeText(context, "変更を保存できませんでした", Toast.LENGTH_LONG).show()
            }
        }
    }
}
