package com.flashdeal.bot.online

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

internal object PriceObservationCodec {
    const val MAX_ENTRIES = 200

    fun decode(raw: String?): LinkedHashMap<String, Long> {
        if (raw.isNullOrBlank()) return linkedMapOf()
        return runCatching {
            val array = JSONArray(raw)
            val values = linkedMapOf<String, Long>()
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id").trim()
                val amount = item.optLong("amount", 0L)
                if (id.isNotBlank() && amount > 0L) values[id] = amount
            }
            LinkedHashMap(values.entries.toList().takeLast(MAX_ENTRIES).associate { it.toPair() })
        }.getOrDefault(linkedMapOf())
    }

    fun encode(values: Map<String, Long>): String {
        val array = JSONArray()
        values.entries.toList().takeLast(MAX_ENTRIES).forEach { (id, amount) ->
            if (id.isNotBlank() && amount > 0L) {
                array.put(JSONObject().put("id", id).put("amount", amount))
            }
        }
        return array.toString()
    }
}

object PriceObservationStore {
    private const val PREFS = "price_observation_store"
    private const val KEY_SNAPSHOTS = "snapshots"
    private val lock = Any()

    fun observe(context: Context, promos: List<OnlinePromo>): List<OnlinePromo> =
        synchronized(lock) {
            val preferences = context.applicationContext
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val previous = PriceObservationCodec.decode(preferences.getString(KEY_SNAPSHOTS, null))
            val updated = LinkedHashMap(previous)

            val observed = promos.map { promo ->
                val amount = promo.priceAmount?.takeIf { it > 0L }
                val previousAmount = if (amount != null) previous[promo.id] else null
                if (amount != null && promo.id.isNotBlank()) updated[promo.id] = amount
                promo.copy(previousObservedPriceAmount = previousAmount)
            }

            while (updated.size > PriceObservationCodec.MAX_ENTRIES) {
                val oldestId = updated.keys.firstOrNull() ?: break
                updated.remove(oldestId)
            }
            preferences.edit()
                .putString(KEY_SNAPSHOTS, PriceObservationCodec.encode(updated))
                .apply()
            observed
        }
}
