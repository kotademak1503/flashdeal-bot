package com.flashdeal.bot.domain

import com.flashdeal.bot.data.DealEntity
import java.net.URI

data class DealInsight(
    val title: String,
    val message: String,
    val relatedDealId: Long? = null,
    val actionLabel: String? = null
)

object SmartAssistantEngine {
    private const val URGENT_WINDOW_MILLIS = 24 * 60 * 60 * 1_000L

    fun analyze(deals: List<DealEntity>, nowMillis: Long = System.currentTimeMillis()): List<DealInsight> {
        if (deals.isEmpty()) {
            return listOf(
                DealInsight(
                    title = "Mulai pantau promo",
                    message = "Belum ada promo tersimpan. Tambahkan promo manual atau simpan dari tab Promo Online agar asisten bisa menyusun pengingat."
                )
            )
        }

        val insights = mutableListOf<DealInsight>()
        val upcoming = deals.filter { it.startAtMillis > nowMillis }.sortedBy { it.startAtMillis }
        val next = upcoming.firstOrNull()
        if (next != null) {
            val hours = ((next.startAtMillis - nowMillis) / (60 * 60 * 1_000L)).coerceAtLeast(0L)
            val timing = if (hours < 1L) "Promo berikutnya segera dimulai."
                else "Promo berikutnya dimulai sekitar $hours jam lagi."
            insights += DealInsight(
                title = "Prioritas berikutnya: ${next.title}",
                message = "$timing Pastikan jadwal dan pengingatnya sudah benar.",
                relatedDealId = next.id,
                actionLabel = "Buka promo"
            )
        } else {
            insights += DealInsight(
                title = "Tidak ada promo mendatang",
                message = "Semua jadwal yang tersimpan sudah dimulai atau lewat. Perbarui jadwal atau tambahkan promo baru."
            )
        }

        upcoming.filter { it.startAtMillis - nowMillis <= URGENT_WINDOW_MILLIS }
            .take(3)
            .forEach { deal ->
                insights += DealInsight(
                    title = "Segera dimulai: ${deal.title}",
                    message = "Jadwal promo ini kurang dari 24 jam lagi. Periksa harga dan ketersediaan langsung di toko.",
                    relatedDealId = deal.id,
                    actionLabel = "Periksa toko"
                )
            }

        deals.filter { it.productUrl.isNotBlank() }
            .groupBy { normalizeUrl(it.productUrl) }
            .values.filter { it.size > 1 }
            .forEach { group ->
                val first = group.first()
                insights += DealInsight(
                    title = "Kemungkinan promo duplikat",
                    message = "${group.size} catatan memakai tautan produk yang sama. Periksa daftar promo agar tidak memantau item yang sama berulang.",
                    relatedDealId = first.id,
                    actionLabel = "Periksa duplikat"
                )
            }

        val mostFrequentStore = deals
            .map { it.store.trim().ifBlank { "Toko tidak diketahui" } }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
        if (mostFrequentStore != null && mostFrequentStore.value >= 2) {
            insights += DealInsight(
                title = "Toko yang paling sering dipantau: ${mostFrequentStore.key}",
                message = "Ada ${mostFrequentStore.value} promo dari toko ini. Periksa jadwalnya secara berkala dan bandingkan detail produk sebelum membeli."
            )
        }

        val pastCount = deals.count { it.startAtMillis <= nowMillis }
        if (pastCount > 0) {
            insights += DealInsight(
                title = "Perlu tinjau $pastCount promo lama",
                message = "Promo yang sudah melewati waktu mulai belum tentu berakhir. Periksa halaman toko untuk memastikan statusnya sebelum menghapus atau memperbarui jadwal."
            )
        }
        return insights
    }

    private fun normalizeUrl(value: String): String = runCatching {
        val uri = URI(value.trim()).normalize()
        val scheme = uri.scheme.orEmpty().lowercase()
        val host = uri.host.orEmpty().lowercase()
        val port = if ((scheme == "https" && uri.port == 443) ||
            (scheme == "http" && uri.port == 80)) -1 else uri.port
        buildString {
            append(scheme).append("://").append(host)
            if (port >= 0) append(":").append(port)
            append(uri.rawPath.orEmpty().trimEnd('/'))
            uri.rawQuery?.let { append("?").append(it) }
        }
    }.getOrElse { value.trim().lowercase().trimEnd('/') }
}
