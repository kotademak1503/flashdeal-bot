package com.flashdeal.bot.data

import org.json.JSONArray
import org.json.JSONObject

internal object ActivityHistoryCodec {
    fun decode(raw: String?): List<ActivityHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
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

    fun encode(entries: List<ActivityHistoryEntry>): String {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("action", entry.action)
                    .put("title", entry.title)
                    .put("timestamp", entry.timestampMillis)
            )
        }
        return array.toString()
    }
}
