package com.flashdeal.bot.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.flashdeal.bot.data.DealEntity
import com.flashdeal.bot.domain.SmartReminderPlan
import com.flashdeal.bot.domain.SynchronizedClock
import java.util.concurrent.TimeUnit

class DealReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)

    fun schedule(deal: DealEntity, nowMillis: Long = SynchronizedClock.nowMillis(appContext)) {
        cancel(deal.id)
        SmartReminderPlan.create(deal.startAtMillis, nowMillis).forEach { stage ->
            val input = Data.Builder()
                .putLong(DealReminderWorker.KEY_DEAL_ID, deal.id)
                .putString(DealReminderWorker.KEY_TITLE, deal.title)
                .putLong(DealReminderWorker.KEY_START_AT, deal.startAtMillis)
                .putString(DealReminderWorker.KEY_STAGE_ID, stage.stageId)
                .putLong(DealReminderWorker.KEY_LEAD_TIME, stage.leadTimeMillis)
                .build()
            val request = OneTimeWorkRequestBuilder<DealReminderWorker>()
                .setInputData(input)
                .setInitialDelay(stage.delayMillis, TimeUnit.MILLISECONDS)
                .build()
            workManager.enqueueUniqueWork(
                workName(deal.id, stage.stageId),
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    fun cancel(dealId: Long) {
        SmartReminderPlan.STAGES.forEach {
            workManager.cancelUniqueWork(workName(dealId, it.stageId))
        }
    }

    private fun workName(dealId: Long, stageId: String) = "deal-reminder-$dealId-$stageId"
}
