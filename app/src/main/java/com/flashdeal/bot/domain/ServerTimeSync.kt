package com.flashdeal.bot.domain

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SynchronizedClock {
    private const val PREFS = "server_time_sync"
    private const val KEY_OFFSET = "offset_millis"
    private const val KEY_SYNCED_AT = "synced_at_device_millis"
    private const val MAX_AGE_MILLIS = 24L * 60L * 60L * 1_000L

    fun nowMillis(context: Context, deviceNowMillis: Long = System.currentTimeMillis()): Long {
        val preferences = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val syncedAt = preferences.getLong(KEY_SYNCED_AT, 0L)
        if (!isFresh(syncedAt, deviceNowMillis)) return deviceNowMillis
        return deviceNowMillis + preferences.getLong(KEY_OFFSET, 0L)
    }

    internal fun estimateOffset(serverMillis: Long, requestStartedAt: Long, responseReceivedAt: Long): Long {
        val midpoint = requestStartedAt + (responseReceivedAt - requestStartedAt) / 2L
        return serverMillis - midpoint
    }

    internal fun isFresh(syncedAt: Long, now: Long): Boolean =
        syncedAt > 0L && now >= syncedAt && now - syncedAt <= MAX_AGE_MILLIS
}

class ServerTimeSync(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .callTimeout(8, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()
) {
    suspend fun sync(context: Context): Boolean = withContext(Dispatchers.IO) {
        val startedAt = System.currentTimeMillis()
        val request = Request.Builder().url(TIME_ENDPOINT).head().build()
        val serverMillis = runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val date = response.header("Date") ?: return@use null
                runCatching {
                    ZonedDateTime.parse(date, DateTimeFormatter.RFC_1123_DATE_TIME)
                        .toInstant().toEpochMilli()
                }.getOrNull()
            }
        }.getOrNull() ?: return@withContext false
        val receivedAt = System.currentTimeMillis()
        if (receivedAt < startedAt) return@withContext false

        val offset = SynchronizedClock.estimateOffset(serverMillis, startedAt, receivedAt)
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(KEY_OFFSET, offset).putLong(KEY_SYNCED_AT, receivedAt).apply()
        true
    }

    companion object {
        private const val TIME_ENDPOINT = "https://www.google.com/generate_204"
        private const val PREFS = "server_time_sync"
        private const val KEY_OFFSET = "offset_millis"
        private const val KEY_SYNCED_AT = "synced_at_device_millis"
    }
}
