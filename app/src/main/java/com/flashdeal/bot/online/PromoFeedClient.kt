package com.flashdeal.bot.online

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.OffsetDateTime
import java.util.concurrent.TimeUnit

class PromoFeedClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetch(endpoint: String): List<OnlinePromo> = withContext(Dispatchers.IO) {
        require(endpoint.startsWith("https://", ignoreCase = true)) {
            "Alamat feed harus menggunakan HTTPS."
        }
        val request = Request.Builder()
            .url(endpoint)
            .header("Accept", "application/json")
            .header("User-Agent", "FlashDealBot/0.6")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Server mengembalikan HTTP ${response.code}.")
            }
            val body = response.body?.string().orEmpty()
            require(body.isNotBlank()) { "Feed mengirim respons kosong." }
            parse(body)
        }
    }

    internal fun parse(json: String): List<OnlinePromo> {
        val root = json.trim()
        val items = when {
            root.startsWith("[") -> JSONArray(root)
            root.startsWith("{") -> {
                val obj = JSONObject(root)
                when {
                    obj.opt("deals") is JSONArray -> obj.getJSONArray("deals")
                    obj.opt("items") is JSONArray -> obj.getJSONArray("items")
                    obj.opt("data") is JSONArray -> obj.getJSONArray("data")
                    else -> throw IllegalArgumentException(
                        "Format feed tidak dikenal. Gunakan array JSON atau properti deals/items/data."
                    )
                }
            }
            else -> throw IllegalArgumentException("Respons bukan JSON yang valid.")
        }

        return buildList {
            for (index in 0 until items.length()) {
                val item = items.optJSONObject(index) ?: continue
                val title = item.optString("title").trim()
                val url = item.optString("url", item.optString("productUrl")).trim()
                val startAt = parseStartTime(item)
                if (title.isBlank() || !url.startsWith("https://", ignoreCase = true) || startAt == null) {
                    continue
                }
                val store = item.optString("store", item.optString("marketplace", "Toko online"))
                    .ifBlank { "Toko online" }
                val price = item.optString("price").ifBlank { "Lihat harga di toko" }
                val id = item.optString("id").ifBlank { url }
                add(OnlinePromo(id, title, store, price, url, startAt))
            }
        }
    }

    private fun parseStartTime(item: JSONObject): Long? {
        val millis = item.optLong("startAtMillis", 0L)
        if (millis > 0L) return millis
        val value = item.optString("startAt", item.optString("startsAt")).trim()
        if (value.isBlank()) return null
        return runCatching { Instant.parse(value).toEpochMilli() }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(value).toInstant().toEpochMilli() }.getOrNull()
    }
}
