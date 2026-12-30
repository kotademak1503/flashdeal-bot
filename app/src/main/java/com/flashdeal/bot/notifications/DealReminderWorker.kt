package com.flashdeal.bot.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.flashdeal.bot.MainActivity
import com.flashdeal.bot.domain.SynchronizedClock

class DealReminderWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {
    override fun doWork(): Result {
        val dealId = inputData.getLong(KEY_DEAL_ID, 0L)
        val title = inputData.getString(KEY_TITLE)?.takeIf { it.isNotBlank() } ?: "Promo pilihan"
        val startAtMillis = inputData.getLong(KEY_START_AT, 0L)
        val stageId = inputData.getString(KEY_STAGE_ID)?.takeIf { it in VALID_STAGES }
            ?: return Result.failure()
        val leadTime = inputData.getLong(KEY_LEAD_TIME, -1L)
        if (dealId <= 0L || startAtMillis <= 0L || leadTime < 0L) return Result.failure()

        val now = SynchronizedClock.nowMillis(applicationContext)
        // WorkManager can be delayed by Doze; discard reminders after the promo has started.
        if (now >= startAtMillis) return Result.success()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()
        val manager = NotificationManagerCompat.from(applicationContext)
        if (!manager.areNotificationsEnabled()) return Result.success()

        return try {
            val channelId = channelId(stageId)
            createNotificationChannel(channelId, stageId)
            val remaining = startAtMillis - now
            val message = "Promo dimulai dalam ${formatRemaining(remaining)}."
            val id = notificationId(dealId, stageId)
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                applicationContext, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val priority = if (stageId == "15m") NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            val notification = NotificationCompat.Builder(applicationContext, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Pengingat FlashDeal: $title")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(
                    "$message\nWaktu mulai: ${formatTime(startAtMillis)}."
                ))
                .setPriority(priority)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
            manager.notify(id, notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun createNotificationChannel(id: String, stageId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = if (stageId == "15m") NotificationManager.IMPORTANCE_HIGH
                else NotificationManager.IMPORTANCE_DEFAULT
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(NotificationChannel(
                id, "Pengingat promo $stageId", importance
            ).apply { description = "Pengingat tahap $stageId sebelum promo dimulai" })
        }
    }

    private fun channelId(stageId: String) = "flashdeal_reminder_$stageId"
    private fun notificationId(dealId: Long, stageId: String) = "deal:$dealId:$stageId".hashCode()

    private fun formatRemaining(millis: Long): String {
        val minutes = (millis / 60_000L).coerceAtLeast(1L)
        val hours = minutes / 60L
        val remainder = minutes % 60L
        return when {
            hours > 0 && remainder > 0 -> "$hours jam $remainder menit"
            hours > 0 -> "$hours jam"
            else -> "$minutes menit"
        }
    }

    private fun formatTime(millis: Long): String = java.time.Instant.ofEpochMilli(millis)
        .atZone(java.time.ZoneId.systemDefault())
        .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM, HH:mm"))

    companion object {
        const val KEY_DEAL_ID = "deal_id"
        const val KEY_TITLE = "deal_title"
        const val KEY_START_AT = "deal_start_at"
        const val KEY_STAGE_ID = "reminder_stage"
        const val KEY_LEAD_TIME = "reminder_lead_time"
        private val VALID_STAGES = setOf("24h", "1h", "15m")
    }
}
