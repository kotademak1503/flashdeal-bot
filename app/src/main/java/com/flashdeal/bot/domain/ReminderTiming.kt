package com.flashdeal.bot.domain

object ReminderTiming {
    const val LEAD_TIME_MILLIS = 15 * 60 * 1_000L

    fun shouldSchedule(startAtMillis: Long, nowMillis: Long): Boolean =
        startAtMillis > nowMillis

    fun initialDelayMillis(startAtMillis: Long, nowMillis: Long): Long =
        (startAtMillis - LEAD_TIME_MILLIS - nowMillis).coerceAtLeast(0L)
}
