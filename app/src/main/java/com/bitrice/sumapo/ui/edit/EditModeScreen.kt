package com.bitrice.sumapo.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.memo.parseMemo
import com.bitrice.sumapo.memo.pageIndexAt
import com.bitrice.sumapo.slide.SlideApp
import com.bitrice.sumapo.ui.UiEvent
import com.bitrice.sumapo.ui.presenter.ConnectionInfo
import com.bitrice.sumapo.ui.presenter.ScreenScaffold
import com.bitrice.sumapo.ui.presenter.MemoPageButtons
import com.bitrice.sumapo.ui.presenter.TopBarLayer
import com.bitrice.sumapo.ui.presenter.TopBarMenu
import com.bitrice.sumapo.ui.theme.SumapoColors
import com.bitrice.sumapo.ui.theme.glass

// 編集モードの画面：発表者メモを Markdown で書く（「# 見出し」でページを分ける）
@Composable
fun EditModeScreen(
    connection: ConnectionInfo,
    app: SlideApp,
    openMenu: TopBarMenu?,
    memo: TextFieldValue,
    onMemoChange: (TextFieldValue) -> Unit,
    onEvent: (UiEvent) -> Unit,
    modifier: Modifier = Modifier,
    settingsMenu: @Composable (Modifier) -> Unit = {},
) {
    val pages = remember(memo.text) { parseMemo(memo.text) }
    val pageIndex = pages.pageIndexAt(memo.selection.start)

    // 前後のページの見出しにカーソルを移す
    fun moveToPage(index: Int) {
        val page = pages.getOrNull(index) ?: return
        onMemoChange(memo.copy(selection = TextRange(page.startOffset)))
    }

    ScreenScaffold(modifier) {
        val shape = RoundedCornerShape(30.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 12.dp, top = 68.dp, bottom = 14.dp)
                .glass(shape, border = SumapoColors.Green.copy(alpha = 0.75f), borderWidth = 2.dp)
                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 今カーソルがあるページ
            Row(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .defaultMinSize(minHeight = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (pages.isNotEmpty()) {
                    Text(
                        text = "${pageIndex + 1}/${pages.size}",
                        color = SumapoColors.Green,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = pages[pageIndex].title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            MemoEditor(
                value = memo,
                onValueChange = onMemoChange,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = SumapoColors.Green, fontWeight = FontWeight.SemiBold)) {
                            append("# 見出し")
                        }
                        append(" でページを分けます")
                    },
                    color = SumapoColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 1.5.em,
                )
                Spacer(Modifier.weight(1f))
                MemoPageButtons(
                    canPrev = pageIndex > 0,
                    canNext = pageIndex < pages.lastIndex,
                    onPrev = { moveToPage(pageIndex - 1) },
                    onNext = { moveToPage(pageIndex + 1) },
                    buttonSize = 44.dp,
                )
            }
        }

        TopBarLayer(
            connection = connection,
            app = app,
            openMenu = openMenu,
            editing = true,
            settingsMenu = settingsMenu,
            onEvent = onEvent,
        )
    }
}

// メモの入力欄
@Composable
private fun MemoEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            color = SumapoColors.TextPrimary,
            fontSize = 17.sp,
            lineHeight = 1.7.em,
        ),
        cursorBrush = SolidColor(SumapoColors.Green),
        modifier = modifier
            .background(SumapoColors.White04, shape)
            .border(1.dp, SumapoColors.White12, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    )
}
