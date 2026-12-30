package com.flashdeal.bot.data

import android.content.Context

data class ActivityHistoryEntry(
    val action: String,
    val title: String,
    val timestampMillis: Long
)

object ActivityHistoryStore {
    private const val PREFS = "flashdeal_activity_history"
    private const val KEY_ENTRIES = "entries"
    private val lock = Any()

    fun read(context: Context): List<ActivityHistoryEntry> = synchronized(lock) {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, "[]")
        ActivityHistoryCodec.decode(raw)
    }

    fun append(context: Context, action: String, title: String) {
        val safeAction = action.trim().take(80)
        val safeTitle = title.trim().take(200)
        if (safeAction.isBlank() || safeTitle.isBlank()) return

        synchronized(lock) {
            val entries = (
                listOf(ActivityHistoryEntry(safeAction, safeTitle, System.currentTimeMillis())) +
                    read(context)
                ).take(ActivityHistoryCodec.MAX_ENTRIES)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ENTRIES, ActivityHistoryCodec.encode(entries))
                .apply()
        }
    }

    fun clear(context: Context) {
        synchronized(lock) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_ENTRIES)
                .apply()
        }
    }
}
