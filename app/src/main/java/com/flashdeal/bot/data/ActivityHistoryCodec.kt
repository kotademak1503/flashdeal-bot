package com.flashdeal.bot.data

import org.json.JSONArray
import org.json.JSONObject

internal object ActivityHistoryCodec {
    const val MAX_ENTRIES = 50
    private const val MAX_ACTION_LENGTH = 80
    private const val MAX_TITLE_LENGTH = 200

    fun decode(raw: String?): List<ActivityHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val action = item.optString("action").trim()
                        .take(MAX_ACTION_LENGTH)
                        .takeIf { it.isNotBlank() } ?: continue
                    val title = item.optString("title").trim().take(MAX_TITLE_LENGTH)
                    val timestamp = item.optLong("timestamp", 0L)
                    if (timestamp > 0L && title.isNotBlank()) {
                        add(ActivityHistoryEntry(action, title, timestamp))
                    }
                }
            }.sortedByDescending { it.timestampMillis }.take(MAX_ENTRIES)
        }.getOrDefault(emptyList())
    }

    fun encode(entries: List<ActivityHistoryEntry>): String {
        val array = JSONArray()
        entries.take(MAX_ENTRIES).forEach { entry ->
            val action = entry.action.trim().take(MAX_ACTION_LENGTH)
            val title = entry.title.trim().take(MAX_TITLE_LENGTH)
            if (action.isNotBlank() && title.isNotBlank() && entry.timestampMillis > 0L) {
                array.put(
                    JSONObject()
                        .put("action", action)
                        .put("title", title)
                        .put("timestamp", entry.timestampMillis)
                )
            }
        }
        return array.toString()
    }
}
