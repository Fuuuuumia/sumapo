package com.bitrice.sumapo.ui.edit

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.text.input.TextFieldValue

// 編集画面を開いている間だけ、本文と選択位置を一緒に戻せるようにする。
internal class MemoHistory {
    private val past = mutableStateListOf<TextFieldValue>()
    private val future = mutableStateListOf<TextFieldValue>()
    private var composing = false

    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()

    fun record(before: TextFieldValue, after: TextFieldValue, formatting: Boolean = false) {
        if (before.text != after.text) {
            // 日本語の入力から変換確定までを一つの変更として扱う。
            if (!composing || formatting) {
                if (past.size >= 100) past.removeAt(0)
                past.add(before.copy(composition = null))
            }
            future.clear()
            composing = after.composition != null
        }
        if (after.composition == null) composing = false
    }

    fun undo(current: TextFieldValue): TextFieldValue {
        if (!canUndo) return current
        composing = false
        future.add(current.copy(composition = null))
        return past.removeAt(past.lastIndex)
    }

    fun redo(current: TextFieldValue): TextFieldValue {
        if (!canRedo) return current
        composing = false
        past.add(current.copy(composition = null))
        return future.removeAt(future.lastIndex)
    }
}
