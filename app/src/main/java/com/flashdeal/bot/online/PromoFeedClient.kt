package com.flashdeal.bot.online

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.OffsetDateTime
import java.util.concurrent.TimeUnit

class PromoFeedClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()
) {
    suspend fun fetch(endpoint: String): List<OnlinePromo> = withContext(Dispatchers.IO) {
        require(isValidFeedEndpoint(endpoint)) { "Alamat feed harus berupa URL HTTPS yang valid." }
        val request = Request.Builder()
            .url(endpoint.trim())
            .header("Accept", "application/json")
            .header("User-Agent", "FlashDealBot/1.1")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Server mengembalikan HTTP ${response.code}.")
            }
            require(response.request.url.isHttps) { "Feed harus tetap menggunakan HTTPS." }
            val body = response.body ?: throw IllegalStateException("Feed tidak mengirim isi respons.")
            val length = body.contentLength()
            require(length < 0L || length <= MAX_RESPONSE_BYTES) {
                "Ukuran feed melebihi batas 1 MB."
            }
            val bytes = body.source().readByteArray(MAX_RESPONSE_BYTES + 1L)
            require(bytes.size <= MAX_RESPONSE_BYTES) { "Ukuran feed melebihi batas 1 MB." }
            val text = String(bytes, StandardCharsets.UTF_8)
            require(text.isNotBlank()) { "Feed mengirim respons kosong." }
            parse(text)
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

        val usedIds = mutableSetOf<String>()
        return buildList {
            for (index in 0 until items.length()) {
                val item = items.optJSONObject(index) ?: continue
                val title = item.optString("title").trim()
                val url = firstNonBlank(item.optString("url"), item.optString("productUrl"))
                val startAt = parseStartTime(item)
                if (title.isBlank() || !isValidProductUrl(url) || startAt == null) continue

                val store = firstNonBlank(item.optString("store"), item.optString("marketplace"))
                    .ifBlank { "Toko online" }
                val price = item.optString("price").trim().ifBlank { "Lihat harga di toko" }
                val priceAmount = parsePositiveAmount(item, "priceAmount", "currentPriceAmount")
                val baseId = item.optString("id").trim().ifBlank { url }
                var uniqueId = baseId
                var suffix = 2
                while (!usedIds.add(uniqueId)) {
                    uniqueId = "$baseId#$suffix"
                    suffix++
                }
                add(OnlinePromo(uniqueId, title, store, price, url, startAt, priceAmount))
            }
        }
    }

    private fun parseStartTime(item: JSONObject): Long? {
        val millis = item.optLong("startAtMillis", 0L)
        if (millis > 0L) return millis
        val value = firstNonBlank(item.optString("startAt"), item.optString("startsAt"))
        if (value.isBlank()) return null
        return runCatching { Instant.parse(value).toEpochMilli() }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(value).toInstant().toEpochMilli() }.getOrNull()
    }

    private fun parsePositiveAmount(item: JSONObject, vararg keys: String): Long? {
        for (key in keys) {
            if (!item.has(key) || item.isNull(key)) continue
            val value = item.opt(key)
            val amount = when (value) {
                is Number -> value.toLong()
                is String -> value.trim().toLongOrNull()
                else -> null
            }
            if (amount != null && amount > 0L) return amount
        }
        return null
    }

    private fun firstNonBlank(vararg values: String): String =
        values.firstOrNull { it.isNotBlank() }?.trim().orEmpty()

    private fun isValidProductUrl(value: String): Boolean = runCatching {
        val uri = URI(value.trim())
        uri.scheme.equals("https", true) && !uri.host.isNullOrBlank() &&
            uri.userInfo == null
    }.getOrDefault(false)

    private fun isValidFeedEndpoint(value: String): Boolean = isValidProductUrl(value)

    companion object {
        private const val MAX_RESPONSE_BYTES = 1_048_576L
    }
}
