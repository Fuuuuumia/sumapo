package com.bitrice.sumapo.memo

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoTest {

    private val sample = """
        # つかみ
        - 自己紹介
        - 問いかける

        # デモ
        - スライド送り

        ## 締め
        - 紙吹雪
    """.trimIndent()

    @Test
    fun `見出しごとにページを分ける`() {
        val pages = parseMemo(sample)

        assertEquals(listOf("つかみ", "デモ"), pages.map { it.title })
        assertEquals(
            listOf(MemoBlock.Bullet("自己紹介"), MemoBlock.Bullet("問いかける")),
            pages[0].blocks,
        )
        assertEquals(
            listOf(
                MemoBlock.Bullet("スライド送り"),
                MemoBlock.Subheading("締め"),
                MemoBlock.Bullet("紙吹雪"),
            ),
            pages[1].blocks,
        )
    }

    @Test
    fun `見出しより前の文章は無題のページになる`() {
        val pages = parseMemo("はじめに\n# 本題\n- a")

        assertEquals(listOf("", "本題"), pages.map { it.title })
        assertEquals(listOf(MemoBlock.Paragraph("はじめに")), pages[0].blocks)
    }

    @Test
    fun `空のテキストはページなし`() {
        assertEquals(emptyList<MemoPage>(), parseMemo(""))
        assertEquals(emptyList<MemoPage>(), parseMemo("\n\n"))
    }
}
