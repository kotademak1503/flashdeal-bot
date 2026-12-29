package com.flashdeal.bot.domain

import java.net.URI
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

object DealValidation {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun validate(title: String, price: String, url: String, schedule: String): String? {
        if (title.isBlank()) return "Nama produk wajib diisi."
        if (price.isBlank()) return "Harga promo wajib diisi."
        if (!isValidProductUrl(url)) return "Tautan harus berupa URL http atau https yang valid."
        if (!isValidSchedule(schedule)) return "Jadwal harus memakai format YYYY-MM-DD HH:MM."
        return null
    }

    fun isValidProductUrl(value: String): Boolean = try {
        val uri = URI(value.trim())
        (uri.scheme.equals("https", true) || uri.scheme.equals("http", true)) &&
            !uri.host.isNullOrBlank() && uri.host!!.contains(".")
    } catch (_: Exception) {
        false
    }

    fun isValidSchedule(value: String): Boolean = try {
        LocalDateTime.parse(value.trim(), formatter)
        true
    } catch (_: DateTimeParseException) {
        false
    }

    fun scheduleToMillis(value: String): Long =
        LocalDateTime.parse(value.trim(), formatter)
            .atZone(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    fun formatSchedule(millis: Long): String =
        java.time.Instant.ofEpochMilli(millis)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDateTime()
            .format(formatter)

    fun storeFromUrl(value: String): String = try {
        URI(value.trim()).host?.removePrefix("www.")?.substringBefore(".")?.replaceFirstChar { it.uppercase() }
            ?: "Toko online"
    } catch (_: Exception) {
        "Toko online"
    }
}
