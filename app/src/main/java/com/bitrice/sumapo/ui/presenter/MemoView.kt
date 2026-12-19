package com.bitrice.sumapo.ui.presenter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bitrice.sumapo.memo.MemoBlock
import com.bitrice.sumapo.memo.MemoPage
import com.bitrice.sumapo.ui.theme.SumapoColors

// 発表者メモの1ページ分を表示する
@Composable
fun MemoView(
    page: MemoPage,
    pageIndex: Int,
    pageCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${pageIndex + 1}/$pageCount",
                color = SumapoColors.Accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = page.title,
                color = Color.White,
                fontSize = 10.2.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        key(pageIndex) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                page.blocks.forEach { block ->
                    when (block) {
                        is MemoBlock.Bullet -> BulletLine(block.text)
                        is MemoBlock.Paragraph -> MemoText(block.text)
                        is MemoBlock.Subheading -> Text(
                            text = block.text,
                            color = SumapoColors.Accent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 13.dp, bottom = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        MemoText("•", color = SumapoColors.TextTertiary)
        MemoText(text)
    }
}

@Composable
private fun MemoText(text: String, color: Color = SumapoColors.TextPrimary) {
    Text(text = text, color = color, fontSize = 11.4.sp, lineHeight = 1.7.em)
}
