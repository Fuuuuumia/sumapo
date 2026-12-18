package com.bitrice.sumapo.memo

// 発表者メモの1ページ（「# 見出し」から次の「# 見出し」の手前まで）
data class MemoPage(
    val title: String,
    val blocks: List<MemoBlock>,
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

    fun flush() {
        // 最初の見出しより前に何も書かれていなければページにしない
        if (title != null || blocks.isNotEmpty()) {
            pages += MemoPage(title.orEmpty(), blocks)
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
            }
            line.startsWith("- ") -> blocks += MemoBlock.Bullet(line.removePrefix("- ").trim())
            line.isNotEmpty() -> blocks += MemoBlock.Paragraph(line)
        }
    }
    flush()
    return pages
}
