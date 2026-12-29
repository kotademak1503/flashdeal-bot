package com.flashdeal.bot.domain

enum class CountdownPhase {
    UPCOMING,
    STARTED
}

data class CountdownSnapshot(
    val phase: CountdownPhase,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long
) {
    val isStarted: Boolean get() = phase == CountdownPhase.STARTED
}

object CountdownEngine {
    private const val SECOND_MILLIS = 1_000L
    private const val MINUTE_MILLIS = 60 * SECOND_MILLIS
    private const val HOUR_MILLIS = 60 * MINUTE_MILLIS
    private const val DAY_MILLIS = 24 * HOUR_MILLIS

    fun calculate(startAtMillis: Long, nowMillis: Long): CountdownSnapshot {
        val remaining = (startAtMillis - nowMillis).coerceAtLeast(0L)
        if (remaining == 0L) {
            return CountdownSnapshot(CountdownPhase.STARTED, 0, 0, 0, 0)
        }

        // Round up so a promo less than one second away never displays 00 seconds.
        val totalSeconds = remaining / SECOND_MILLIS +
            if (remaining % SECOND_MILLIS == 0L) 0L else 1L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L

        return CountdownSnapshot(CountdownPhase.UPCOMING, days, hours, minutes, seconds)
    }
}
