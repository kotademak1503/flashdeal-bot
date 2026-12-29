package com.flashdeal.bot.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.flashdeal.bot.data.DealEntity
import com.flashdeal.bot.domain.ReminderTiming
import java.util.concurrent.TimeUnit

class DealReminderScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun schedule(deal: DealEntity, nowMillis: Long = System.currentTimeMillis()) {
        if (!ReminderTiming.shouldSchedule(deal.startAtMillis, nowMillis)) {
            cancel(deal.id)
            return
        }

        val input = Data.Builder()
            .putLong(DealReminderWorker.KEY_DEAL_ID, deal.id)
            .putString(DealReminderWorker.KEY_TITLE, deal.title)
            .putLong(DealReminderWorker.KEY_START_AT, deal.startAtMillis)
            .build()

        val request = OneTimeWorkRequestBuilder<DealReminderWorker>()
            .setInputData(input)
            .setInitialDelay(
                ReminderTiming.initialDelayMillis(deal.startAtMillis, nowMillis),
                TimeUnit.MILLISECONDS
            )
            .build()

        workManager.enqueueUniqueWork(
            workName(deal.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(dealId: Long) {
        workManager.cancelUniqueWork(workName(dealId))
    }

    private fun workName(dealId: Long) = "deal-reminder-$dealId"
}
