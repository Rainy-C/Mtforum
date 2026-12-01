package me.rain.mtforum.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailySignInPolicyTest {
    @Test
    fun `no previous record is due`() {
        assertTrue(dailySignInIsDue(null, "2026-11-24"))
    }

    @Test
    fun `same local day is not due`() {
        assertFalse(dailySignInIsDue("2026-11-24", "2026-11-24"))
    }

    @Test
    fun `previous day is due again`() {
        assertTrue(dailySignInIsDue("2026-11-23", "2026-11-24"))
    }

    @Test
    fun `future or malformed record still allows a retry`() {
        assertTrue(dailySignInIsDue("not-a-date", "2026-11-24"))
        assertTrue(dailySignInIsDue("2026-11-25", "2026-11-24"))
    }

    @Test
    fun `summary shows the successful local time`() {
        val status = DailySignInStatus(
            signedToday = true,
            successTime = "08:12",
            lastAttemptToday = true,
            lastAttemptSuccess = true,
            lastAttemptMessage = "签到成功",
        )
        assertEquals("今日已签到 · 08:12", dailySignInSummary(status))
    }

    @Test
    fun `summary surfaces a failed attempt today`() {
        val status = DailySignInStatus(
            signedToday = false,
            successTime = null,
            lastAttemptToday = true,
            lastAttemptSuccess = false,
            lastAttemptMessage = "暂时无法连接论坛",
        )
        assertEquals("自动签到失败，点击重试", dailySignInSummary(status))
    }

    @Test
    fun `summary stays neutral without an attempt today`() {
        assertEquals("打开应用自动签到", dailySignInSummary(null))
        assertEquals(
            "打开应用自动签到",
            dailySignInSummary(
                DailySignInStatus(
                    signedToday = false,
                    successTime = null,
                    lastAttemptToday = false,
                    lastAttemptSuccess = true,
                    lastAttemptMessage = "签到成功",
                )
            ),
        )
    }
}
