package me.rain.mtforum.core.network

import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecommendStateTest {
    private val base = ForumRepository.BaseUrl

    private fun state(markup: String) =
        ContentParser.recommendState(
            Jsoup.parse("""<div class="comiis_dzhan_img">$markup</div>""")
        )

    @Test
    fun filledFooterMeansRecommended() {
        assertEquals(
            true,
            state("""<i class="comiis_font comiis_recommend_color f_a">&#xe654;</i>"""),
        )
    }

    @Test
    fun outlineFooterMeansNotRecommended() {
        assertEquals(
            false,
            state("""<i class="comiis_font comiis_recommend_color f_b">&#xe63b;</i>"""),
        )
    }

    @Test
    fun missingMarkerStaysUnknown() {
        assertNull(state("""<i class="comiis_font">&#xe63b;</i>"""))
    }

    @Test
    fun detailCarriesServerRecommendedState() {
        val html =
            """
            <html><body><div class="comiis_bodybox">
            <h2 class="comiis_thread_title">测试</h2>
            <div id="postmessage_1"><div class="t_f">内容</div></div>
            <div class="comiis_dzhan_img">
              <i class="comiis_recommend_color f_a"></i>
            </div>
            </div></body></html>
            """.trimIndent()
        val detail = ContentParser.detail(html, "$base/thread-123-1-1.html")
        assertEquals(true, detail.recommendState)
    }
}
