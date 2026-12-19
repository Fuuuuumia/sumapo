package com.bitrice.sumapo.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.memo.pageIndexAt
import com.bitrice.sumapo.memo.parseMemo
import com.bitrice.sumapo.ui.component.SumapoIcons
import com.bitrice.sumapo.ui.presenter.ScreenScaffold
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

@Composable
fun EditModeScreen(
    memo: TextFieldValue,
    onMemoChange: (TextFieldValue) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = remember(memo.text) { parseMemo(memo.text) }
    val index = pages.pageIndexAt(memo.selection.start)
    val history = remember { MemoHistory() }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    fun change(next: TextFieldValue, formatting: Boolean = false) {
        history.record(memo, next, formatting)
        onMemoChange(next)
    }

    fun moveToPage(target: Int) {
        val page = pages.getOrNull(target) ?: return
        change(memo.copy(selection = TextRange(page.startOffset), composition = null))
    }

    ScreenScaffold(modifier) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 10.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${index + 1}/${pages.size.coerceAtLeast(1)}",
                    color = SumapoColors.Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                )
                Text(
                    pages.getOrNull(index)?.title.orEmpty().ifBlank { "無題" },
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = { moveToPage(index - 1) }, enabled = index > 0) {
                    Icon(SumapoIcons.ChevronLeft, "前のページ",
                        tint = if (index > 0) Color.White else SumapoColors.White25)
                }
                IconButton(onClick = { moveToPage(index + 1) }, enabled = index < pages.lastIndex) {
                    Icon(SumapoIcons.ChevronRight, "次のページ",
                        tint = if (index < pages.lastIndex) Color.White else SumapoColors.White25)
                }
                IconButton(onClick = {
                    keyboard?.hide()
                    onDone()
                }) {
                    Icon(
                        SumapoIcons.Check, "編集を完了",
                        Modifier.size(40.dp).background(SumapoColors.Accent, CircleShape).padding(8.dp),
                        tint = SumapoColors.OnAccent,
                    )
                }
            }
            Spacer(Modifier.padding(horizontal = 10.dp).fillMaxWidth().height(1.dp).background(SumapoColors.White12))
            BasicTextField(
                value = memo,
                onValueChange = { change(memo.continueBullet(it)) },
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp)
                    .focusRequester(focus),
                textStyle = TextStyle(color = SumapoColors.TextPrimary, fontSize = 17.sp, lineHeight = 1.7.em),
                cursorBrush = SolidColor(SumapoColors.Accent),
                decorationBox = { field ->
                    Box {
                        if (memo.text.isEmpty()) {
                            Text("# 見出し でページを分けます", color = SumapoColors.TextSecondary, fontSize = 16.sp)
                        }
                        field()
                    }
                },
            )
            EditToolbar(
                format = memo.lineFormat(),
                onFormat = { change(memo.toggleFormat(it), formatting = true) },
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                onUndo = { onMemoChange(history.undo(memo)) },
                onRedo = { onMemoChange(history.redo(memo)) },
                keyboardVisible = keyboardVisible,
                onToggleKeyboard = {
                    if (keyboardVisible) {
                        keyboard?.hide()
                    } else {
                        focus.requestFocus()
                        keyboard?.show()
                    }
                },
            )
        }
    }
    LaunchedEffect(focus) { focus.requestFocus() }
}

@Composable
private fun EditToolbar(
    format: MemoFormat?,
    onFormat: (MemoFormat) -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    keyboardVisible: Boolean,
    onToggleKeyboard: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = if (keyboardVisible) 6.dp else 14.dp)
            .glass(CircleShape).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MemoFormat.entries.forEach { item ->
            val (icon, label) = when (item) {
                MemoFormat.PAGE -> SumapoIcons.PageHeading to "ページ見出し"
                MemoFormat.SUBHEADING -> SumapoIcons.Subheading to "小見出し"
                MemoFormat.BULLET -> SumapoIcons.BulletList to "箇条書き"
            }
            IconButton(
                onClick = { onFormat(item) },
                modifier = Modifier.weight(1f).semantics { selected = format == item },
            ) {
                Icon(icon, label, tint = if (format == item) SumapoColors.Accent else Color.White)
            }
        }
        Spacer(Modifier.size(1.dp, 24.dp).background(SumapoColors.White18))
        IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.weight(1f)) {
            Icon(SumapoIcons.Undo, "元に戻す", tint = if (canUndo) Color.White else SumapoColors.White25)
        }
        IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.weight(1f)) {
            Icon(SumapoIcons.Redo, "やり直す", tint = if (canRedo) Color.White else SumapoColors.White25)
        }
        IconButton(onClick = onToggleKeyboard, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (keyboardVisible) SumapoIcons.HideKeyboard else SumapoIcons.ShowKeyboard,
                contentDescription = if (keyboardVisible) "キーボードを閉じる" else "キーボードを開く",
                tint = Color.White,
            )
        }
    }
}
