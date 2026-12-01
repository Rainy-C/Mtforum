package me.rain.mtforum.feature.forum

import androidx.compose.ui.text.LinkAnnotation
import org.jsoup.Jsoup
import org.junit.Assert.assertTrue
import org.junit.Test

class RichPostBodyLinkTest {
    @Test
    fun quotedThreadLinkBecomesAClickableAnnotation() {
        val node =
            Jsoup.parseBodyFragment(
                """<blockquote class="comiis_quote">回复 某人 发表于 2024-1-1<br>
                <a href="thread-123-1-1.html">另一个帖子</a></blockquote>"""
            ).body()
        val text = annotated(node) { _, _ -> }
        assertTrue(text.getLinkAnnotations(0, text.length).isNotEmpty())
    }

    @Test
    fun bareUrlInsideAQuoteAlsoBecomesClickable() {
        val node =
            Jsoup.parseBodyFragment(
                """<blockquote class="comiis_quote">回复 某人：详见 https://example.com/a?b=1 ，谢谢</blockquote>"""
            ).body()
        val text = annotated(node) { _, _ -> }
        val links = text.getLinkAnnotations(0, text.length)
        assertTrue(links.isNotEmpty())
        assertTrue(
            links.any {
                (it.item as? LinkAnnotation.Clickable)?.tag == "https://example.com/a?b=1"
            }
        )
    }
}
