package com.flashdeal.bot.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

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
            .getString(KEY_ENTRIES, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val action = item.optString("action").takeIf { it.isNotBlank() } ?: continue
                    val title = item.optString("title")
                    val timestamp = item.optLong("timestamp", 0L)
                    if (timestamp > 0L) add(ActivityHistoryEntry(action, title, timestamp))
                }
            }.sortedByDescending { it.timestampMillis }
        }.getOrDefault(emptyList())
    }

    fun append(context: Context, action: String, title: String) {
        val entries = (listOf(ActivityHistoryEntry(action, title, System.currentTimeMillis())) +
            read(context)).take(MAX_ENTRIES)
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("action", entry.action)
                    .put("title", entry.title)
                    .put("timestamp", entry.timestampMillis)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ENTRIES, array.toString())
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ENTRIES)
            .apply()
    }
}
