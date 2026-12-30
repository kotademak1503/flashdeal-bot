package com.flashdeal.bot.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderTimingTest {
    @Test
    fun plansAllThreeStagesForPromoMoreThanOneDayAway() {
        val now = 1_000_000L
        val start = now + 48 * 60 * 60 * 1_000L
        val plan = SmartReminderPlan.create(start, now)
        assertEquals(listOf("24h", "1h", "15m"), plan.map { it.stageId })
        assertEquals(listOf(24L, 47L, 47L), plan.map { it.delayMillis / 3_600_000L })
    }

    @Test
    fun skipsReminderStagesWhoseLeadTimeHasPassed() {
        val now = 1_000_000L
        val start = now + 30 * 60 * 1_000L
        val plan = SmartReminderPlan.create(start, now)
        assertEquals(listOf("15m"), plan.map { it.stageId })
        assertEquals(15 * 60 * 1_000L, plan.single().delayMillis)
    }

    @Test
    fun schedulesNearestStageImmediatelyWhenThresholdHasPassed() {
        val now = 1_000_000L
        val start = now + 10 * 60 * 1_000L
        val plan = SmartReminderPlan.create(start, now)
        assertEquals(listOf("15m"), plan.map { it.stageId })
        assertEquals(0L, plan.single().delayMillis)
    }

    @Test
    fun doesNotScheduleStartedOrPastPromo() {
        val now = 10_000L
        assertTrue(SmartReminderPlan.create(now, now).isEmpty())
        assertTrue(SmartReminderPlan.create(now - 1L, now).isEmpty())
    }

    @Test
    fun reminderStagesAreOrderedAndHaveUniqueIds() {
        assertEquals(listOf("24h", "1h", "15m"), SmartReminderPlan.STAGES.map { it.stageId })
        assertEquals(3, SmartReminderPlan.STAGES.map { it.stageId }.distinct().size)
    }
}
