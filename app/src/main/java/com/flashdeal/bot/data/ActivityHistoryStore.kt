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
    private const val MAX_ENTRIES = 50

    fun read(context: Context): List<ActivityHistoryEntry> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, "[]")
        return ActivityHistoryCodec.decode(raw)
    }

    fun append(context: Context, action: String, title: String) {
        val entries = (listOf(ActivityHistoryEntry(action, title, System.currentTimeMillis())) +
            read(context)).take(MAX_ENTRIES)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ENTRIES, ActivityHistoryCodec.encode(entries))
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ENTRIES)
            .apply()
    }
}
