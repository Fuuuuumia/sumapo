package com.bitrice.sumapo.ui.edit

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

internal enum class MemoFormat(val prefix: String) {
    PAGE("# "), SUBHEADING("## "), BULLET("- ")
}

private fun TextFieldValue.lineStart() = text.lastIndexOf('\n', selection.start - 1) + 1

private fun TextFieldValue.contentStart(): Int {
    var index = lineStart()
    while (index < text.length && (text[index] == ' ' || text[index] == '\t')) index++
    return index
}

internal fun TextFieldValue.lineFormat(): MemoFormat? {
    val start = contentStart()
    return MemoFormat.entries.find { text.startsWith(it.prefix, start) }
}

internal fun TextFieldValue.toggleFormat(format: MemoFormat): TextFieldValue {
    val start = contentStart()
    val old = lineFormat()
    val end = start + (old?.prefix?.length ?: 0)
    val prefix = if (old == format) "" else format.prefix
    fun move(offset: Int) = when {
        offset < start -> offset
        offset <= end -> start + prefix.length
        else -> offset + prefix.length - (end - start)
    }
    return TextFieldValue(
        text.replaceRange(start, end, prefix),
        TextRange(move(selection.start), move(selection.end)),
    )
}

// 改行だけが入力されたときに限定し、変換中の文字列や複数行の貼り付けはそのまま通す。
internal fun TextFieldValue.continueBullet(next: TextFieldValue): TextFieldValue {
    val at = selection.start
    if (!selection.collapsed || next.selection != TextRange(at + 1) ||
        next.composition != null || next.text.length != text.length + 1 ||
        next.text.getOrNull(at) != '\n' || lineFormat() != MemoFormat.BULLET ||
        next.text != text.replaceRange(at, at, "\n")
    ) return next

    val start = lineStart()
    val prefixEnd = contentStart() + MemoFormat.BULLET.prefix.length
    if (at < prefixEnd) return next
    val end = text.indexOf('\n', at).let { if (it < 0) text.length else it }
    if (text.substring(prefixEnd, end).isBlank()) {
        return TextFieldValue(text.removeRange(start, end), TextRange(start))
    }
    val prefix = text.substring(start, prefixEnd)
    return TextFieldValue(
        next.text.replaceRange(at + 1, at + 1, prefix),
        TextRange(at + 1 + prefix.length),
    )
}
