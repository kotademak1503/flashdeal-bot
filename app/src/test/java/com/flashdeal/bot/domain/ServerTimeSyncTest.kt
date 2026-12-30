package com.flashdeal.bot.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerTimeSyncTest {
    @Test
    fun estimatesOffsetUsingRequestMidpoint() {
        assertEquals(2_000L, SynchronizedClock.estimateOffset(12_000L, 9_000L, 11_000L))
    }

    @Test
    fun freshnessAcceptsSyncWithinTwentyFourHours() {
        assertTrue(SynchronizedClock.isFresh(1_000L, 1_000L + 86_400_000L))
        assertFalse(SynchronizedClock.isFresh(1_000L, 1_000L + 86_400_001L))
    }

    @Test
    fun rejectsMissingOrFutureSyncTimestamp() {
        assertFalse(SynchronizedClock.isFresh(0L, 10_000L))
        assertFalse(SynchronizedClock.isFresh(20_000L, 10_000L))
    }

    @Test
    fun handlesNegativeClockOffset() {
        assertEquals(-5_000L, SynchronizedClock.estimateOffset(5_000L, 9_000L, 11_000L))
    }
}
