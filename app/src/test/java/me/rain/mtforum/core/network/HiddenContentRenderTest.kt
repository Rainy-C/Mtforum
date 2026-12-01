package me.rain.mtforum.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HiddenContentRenderTest {
    private fun longLines(count: Int = 120): String =
        (1..count).joinToString("<br>") { "第${it}行隐藏内容" }

    @Test
    fun longShowhideBlockKeepsEveryLineAndStaysOneHiddenBlock() {
        val blocks = PostBodyParser.parse(
            """<div class="showhide"><h4>本帖隐藏的内容</h4>${longLines()}</div>"""
        )
        assertEquals(1, blocks.size)
        assertEquals("hide", blocks.single().kind)
        val text = blocks.single().node.text()
        assertTrue(text.contains("第1行隐藏内容"))
        assertTrue(text.contains("第120行隐藏内容"))
    }

    @Test
    fun longComiisQuoteHiddenContentIsNotReducedToAQuotePreview() {
        val blocks = PostBodyParser.parse(
            """<div class="comiis_quote bg_h f_c">本帖隐藏的内容<br>${longLines()}</div>"""
        )
        assertEquals(1, blocks.size)
        assertEquals("hide", blocks.single().kind)
        assertTrue(blocks.single().node.text().contains("第120行隐藏内容"))
    }

    @Test
    fun anOrdinaryQuoteWithALinkStaysAQuote() {
        val blocks = PostBodyParser.parse(
            """<blockquote class="comiis_quote">回复 某人 发表于 2024-1-1<br>
            <a href="thread-123-1-1.html">另一个帖子</a></blockquote>"""
        )
        assertEquals(1, blocks.size)
        assertEquals("quote", blocks.single().kind)
        assertTrue(blocks.single().node.selectFirst("a[href]") != null)
    }

    @Test
    fun aMessageWrapperIsNotASecondHiddenBlock() {
        val blocks = PostBodyParser.parse(
            """<div class="comiis_messages"><div class="showhide">
            <h4>本帖隐藏的内容</h4>只有一层隐藏块</div></div>"""
        )
        assertEquals(1, blocks.size)
        assertEquals("hide", blocks.single().kind)
        assertTrue(blocks.single().node.hasClass("showhide"))
    }

    @Test
    fun innerHiddenHeadingIsNotClassifiedAgainInsideAHiddenBlock() {
        val blocks = PostBodyParser.parse(
            """<h4>本帖隐藏的内容</h4>正文内容""",
            allowGatedBlocks = false,
        )
        assertTrue(blocks.none { it.kind == "hide" })
        assertTrue(blocks.any { it.node.text().contains("正文内容") })
    }
}
