package com.bitrice.sumapo.memo

// 発表者メモの1ページ（「# 見出し」から次の「# 見出し」の手前まで）
data class MemoPage(
    val title: String,
    val blocks: List<MemoBlock>,
    // 元テキスト内で，このページの見出し行が始まる位置（編集画面のページ移動に使う）
    val startOffset: Int,
)

// ページの中身
sealed interface MemoBlock {
    // 「- 項目」
    data class Bullet(val text: String) : MemoBlock

    // 「## 小見出し」
    data class Subheading(val text: String) : MemoBlock

    // 記号のない行
    data class Paragraph(val text: String) : MemoBlock
}

// メモのテキストを「# 見出し」ごとのページに分ける
fun parseMemo(text: String): List<MemoPage> {
    val pages = mutableListOf<MemoPage>()
    var title: String? = null
    var blocks = mutableListOf<MemoBlock>()
    var start = 0
    var offset = 0

    fun flush() {
        // 最初の見出しより前に何も書かれていなければページにしない
        if (title != null || blocks.isNotEmpty()) {
            pages += MemoPage(title.orEmpty(), blocks, start)
        }
    }

    for (rawLine in text.split('\n')) {
        val line = rawLine.trim()
        when {
            line.startsWith("## ") -> blocks += MemoBlock.Subheading(line.removePrefix("## ").trim())
            line.startsWith("# ") -> {
                flush()
                title = line.removePrefix("# ").trim()
                blocks = mutableListOf()
                start = offset
            }
            line.startsWith("- ") -> blocks += MemoBlock.Bullet(line.removePrefix("- ").trim())
            line.isNotEmpty() -> blocks += MemoBlock.Paragraph(line)
        }
        offset += rawLine.length + 1
    }
    flush()
    return pages
}

// テキスト内の位置 offset が何ページ目にあるか（見出しより前なら 0）
fun List<MemoPage>.pageIndexAt(offset: Int): Int =
    indexOfLast { it.startOffset <= offset }.coerceAtLeast(0)
