package com.flashdeal.bot.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderTimingTest {
    @Test
    fun schedulesReminderFifteenMinutesBeforePromo() {
        val now = 1_000_000L
        val start = now + 60 * 60 * 1_000L

        assertEquals(45 * 60 * 1_000L, ReminderTiming.initialDelayMillis(start, now))
        assertTrue(ReminderTiming.shouldSchedule(start, now))
    }

    @Test
    fun schedulesImmediatelyWhenPromoStartsWithinFifteenMinutes() {
        val now = 1_000_000L
        val start = now + 5 * 60 * 1_000L

        assertEquals(0L, ReminderTiming.initialDelayMillis(start, now))
    }

    @Test
    fun doesNotScheduleReminderForStartedOrPastPromo() {
        val now = 10_000L

        assertFalse(ReminderTiming.shouldSchedule(now, now))
        assertFalse(ReminderTiming.shouldSchedule(now - 1L, now))
    }
}
