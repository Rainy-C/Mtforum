package me.rain.mtforum.core.data

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate
import java.time.LocalTime

/** Last automatic sign-in attempt for one account, including failures. */
data class DailySignInStatus(
    val signedToday: Boolean,
    val successTime: String?,
    val lastAttemptToday: Boolean,
    val lastAttemptSuccess: Boolean?,
    val lastAttemptMessage: String,
)

/**
 * Remembers the last successful daily sign-in per forum account.
 *
 * Only local dates, times and the server's short confirmation are stored; no
 * credentials, formhash or cookie values are ever written here.
 */
class DailySignInStore(context: Context) {
    private val preferences = preferences(context)

    fun lastDate(uid: String): String? = preferences.getString(dateKey(uid), null)

    fun lastMessage(uid: String): String? = preferences.getString(messageKey(uid), null)

    fun status(uid: String?): DailySignInStatus? {
        if (uid.isNullOrBlank()) return null
        val today = today()
        val successDate = lastDate(uid)
        val attemptDate = preferences.getString(resultDateKey(uid), null)
        val attemptSuccess =
            if (preferences.contains(resultSuccessKey(uid)))
                preferences.getBoolean(resultSuccessKey(uid), false)
            else null
        return DailySignInStatus(
            signedToday = successDate == today,
            successTime = preferences.getString(successTimeKey(uid), null)
                ?.takeIf { successDate == today },
            lastAttemptToday = attemptDate == today,
            lastAttemptSuccess = attemptSuccess,
            lastAttemptMessage = preferences.getString(resultMessageKey(uid), "").orEmpty(),
        )
    }

    fun recordSuccess(uid: String, date: String, time: String, message: String) {
        val confirmation = message.take(120)
        preferences.edit()
            .putString(dateKey(uid), date)
            .putString(messageKey(uid), confirmation)
            .putString(successTimeKey(uid), time)
            .putString(resultDateKey(uid), date)
            .putString(resultTimeKey(uid), time)
            .putBoolean(resultSuccessKey(uid), true)
            .putString(resultMessageKey(uid), confirmation)
            .apply()
    }

    /** A failed attempt keeps [lastDate] unchanged so a later launch can retry. */
    fun recordFailure(uid: String, date: String, time: String, message: String) {
        preferences.edit()
            .putString(resultDateKey(uid), date)
            .putString(resultTimeKey(uid), time)
            .putBoolean(resultSuccessKey(uid), false)
            .putString(resultMessageKey(uid), message.take(160))
            .apply()
    }

    private fun dateKey(uid: String) = "$DatePrefix$uid"

    private fun messageKey(uid: String) = "$MessagePrefix$uid"

    private fun resultDateKey(uid: String) = "$ResultDatePrefix$uid"

    private fun successTimeKey(uid: String) = "$SuccessTimePrefix$uid"

    private fun resultTimeKey(uid: String) = "$ResultTimePrefix$uid"

    private fun resultSuccessKey(uid: String) = "$ResultSuccessPrefix$uid"

    private fun resultMessageKey(uid: String) = "$ResultMessagePrefix$uid"

    companion object {
        const val KeyAuto = "auto"
        private const val PreferencesName = "daily-sign-in"
        private const val DatePrefix = "date-"
        private const val MessagePrefix = "message-"
        private const val ResultDatePrefix = "result-date-"
        private const val SuccessTimePrefix = "success-time-"
        private const val ResultTimePrefix = "result-time-"
        private const val ResultSuccessPrefix = "result-success-"
        private const val ResultMessagePrefix = "result-message-"

        internal fun preferences(context: Context): SharedPreferences =
            context.applicationContext.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)

        fun today(): String = LocalDate.now().toString()

        fun nowTime(): String {
            val now = LocalTime.now()
            return String.format(java.util.Locale.US, "%02d:%02d", now.hour, now.minute)
        }
    }
}

/** A sign-in is due again as soon as the local calendar day changes. */
internal fun dailySignInIsDue(lastDate: String?, today: String): Boolean = lastDate != today

/** Compact status shown on the profile's daily sign-in card. */
internal fun dailySignInSummary(status: DailySignInStatus?): String =
    when {
        status?.signedToday == true ->
            "今日已签到" + (status.successTime?.let { " · $it" } ?: "")
        status?.lastAttemptToday == true && status?.lastAttemptSuccess == false ->
            "自动签到失败，点击重试"
        else -> "打开应用自动签到"
    }
