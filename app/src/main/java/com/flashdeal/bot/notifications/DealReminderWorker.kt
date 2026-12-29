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

class DealReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val dealId = inputData.getLong(KEY_DEAL_ID, 0L)
        val title = inputData.getString(KEY_TITLE)?.takeIf { it.isNotBlank() } ?: "Promo pilihan"
        val startAtMillis = inputData.getLong(KEY_START_AT, 0L)
        if (dealId <= 0L || startAtMillis <= 0L) return Result.failure()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        val notificationManager = NotificationManagerCompat.from(applicationContext)
        if (!notificationManager.areNotificationsEnabled()) return Result.success()

        return try {
            createNotificationChannel()
            val remaining = (startAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            val message = if (remaining == 0L) {
                "Jadwal promo dimulai sekarang."
            } else {
                "Promo dijadwalkan mulai dalam ${formatRemaining(remaining)}."
            }

            val notificationId = dealId.hashCode()
            val openAppIntent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                applicationContext,
                notificationId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Pengingat FlashDeal: $title")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(notificationId, notification)
            Result.success()
        } catch (_: SecurityException) {
            // Permission can be revoked while this worker is running.
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat promo",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Pengingat sebelum jadwal promo dimulai"
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun formatRemaining(millis: Long): String {
        val totalMinutes = (millis / 60_000L).coerceAtLeast(1L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0 && minutes > 0 -> "$hours jam $minutes menit"
            hours > 0 -> "$hours jam"
            else -> "$minutes menit"
        }
    }

    companion object {
        const val CHANNEL_ID = "flashdeal_promo_reminders"
        const val KEY_DEAL_ID = "deal_id"
        const val KEY_TITLE = "deal_title"
        const val KEY_START_AT = "deal_start_at"
    }
}
