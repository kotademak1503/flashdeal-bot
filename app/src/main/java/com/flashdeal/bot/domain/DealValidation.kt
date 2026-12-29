package com.flashdeal.bot.domain

import java.net.URI
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

object DealValidation {
    private val formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
        .withResolverStyle(ResolverStyle.STRICT)

    fun validate(title: String, price: String, url: String, schedule: String): String? {
        if (title.isBlank()) return "Nama produk wajib diisi."
        if (price.isBlank()) return "Harga promo wajib diisi."
        if (!isValidProductUrl(url)) return "Tautan harus berupa URL http atau https yang valid."
        if (!isValidSchedule(schedule)) return "Jadwal harus memakai format YYYY-MM-DD HH:MM."
        return null
    }

    fun isValidProductUrl(value: String): Boolean = runCatching {
        val uri = URI(value.trim())
        val schemeAllowed = uri.scheme.equals("https", true) || uri.scheme.equals("http", true)
        schemeAllowed && !uri.host.isNullOrBlank() && uri.userInfo == null &&
            uri.host!!.contains(".") && uri.port in -1..65535
    }.getOrDefault(false)

    fun isValidSchedule(value: String): Boolean = try {
        LocalDateTime.parse(value.trim(), formatter)
        true
    } catch (_: DateTimeParseException) {
        false
    }

    fun scheduleToMillis(value: String): Long =
        LocalDateTime.parse(value.trim(), formatter)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    fun formatSchedule(millis: Long): String =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(formatter)

    fun storeFromUrl(value: String): String = runCatching {
        URI(value.trim()).host?.removePrefix("www.")?.substringBefore(".")
            ?.replaceFirstChar { it.uppercase() } ?: "Toko online"
    }.getOrDefault("Toko online")
}
