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

        val days = remaining / DAY_MILLIS
        val hours = (remaining % DAY_MILLIS) / HOUR_MILLIS
        val minutes = (remaining % HOUR_MILLIS) / MINUTE_MILLIS
        val seconds = (remaining % MINUTE_MILLIS) / SECOND_MILLIS

        return CountdownSnapshot(CountdownPhase.UPCOMING, days, hours, minutes, seconds)
    }
}
