package com.flashdeal.bot.domain

data class ReminderStage(
    val stageId: String,
    val leadTimeMillis: Long,
    val delayMillis: Long
)

object SmartReminderPlan {
    private const val HOUR = 60L * 60L * 1_000L
    private const val MINUTE = 60L * 1_000L

    data class StageDefinition(val stageId: String, val leadTimeMillis: Long)

    val STAGES = listOf(
        StageDefinition("24h", 24L * HOUR),
        StageDefinition("1h", HOUR),
        StageDefinition("15m", 15L * MINUTE)
    )

    fun create(startAtMillis: Long, nowMillis: Long): List<ReminderStage> {
        if (startAtMillis <= nowMillis) return emptyList()
        val remaining = startAtMillis - nowMillis
        val eligible = STAGES.filter { remaining >= it.leadTimeMillis }
        return if (eligible.isEmpty()) {
            listOf(STAGES.last()).map { ReminderStage(it.stageId, it.leadTimeMillis, 0L) }
        } else {
            eligible.map { ReminderStage(it.stageId, it.leadTimeMillis, remaining - it.leadTimeMillis) }
        }
    }
}
