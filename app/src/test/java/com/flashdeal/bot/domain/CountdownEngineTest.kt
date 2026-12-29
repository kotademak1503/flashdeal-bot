package com.flashdeal.bot.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownEngineTest {
    @Test
    fun calculatesDaysHoursMinutesAndSeconds() {
        val result = CountdownEngine.calculate(
            startAtMillis = 2 * 24 * 60 * 60 * 1_000L + 3 * 60 * 60 * 1_000L +
                4 * 60 * 1_000L + 5 * 1_000L,
            nowMillis = 0L
        )
        assertEquals(CountdownPhase.UPCOMING, result.phase)
        assertEquals(2L, result.days)
        assertEquals(3L, result.hours)
        assertEquals(4L, result.minutes)
        assertEquals(5L, result.seconds)
    }

    @Test
    fun marksPromoStartedAtExactStartTime() {
        val result = CountdownEngine.calculate(10_000L, 10_000L)
        assertEquals(CountdownPhase.STARTED, result.phase)
        assertTrue(result.isStarted)
        assertEquals(0L, result.seconds)
    }

    @Test
    fun keepsStartedStateAfterStartTimePassed() {
        val result = CountdownEngine.calculate(10_000L, 12_500L)
        assertEquals(CountdownPhase.STARTED, result.phase)
        assertEquals(0L, result.days)
    }

    @Test
    fun roundsUpWhenLessThanOneSecondRemains() {
        val result = CountdownEngine.calculate(500L, 0L)
        assertEquals(CountdownPhase.UPCOMING, result.phase)
        assertEquals(1L, result.seconds)
    }

    @Test
    fun carriesRoundedSecondsIntoNextMinute() {
        val result = CountdownEngine.calculate(60_001L, 0L)
        assertEquals(1L, result.minutes)
        assertEquals(1L, result.seconds)
    }
}
