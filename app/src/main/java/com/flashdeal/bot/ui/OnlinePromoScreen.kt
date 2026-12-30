package com.flashdeal.bot.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.flashdeal.bot.online.OnlinePromo
import com.flashdeal.bot.online.PriceObservationStore
import com.flashdeal.bot.online.PromoFeedClient
import com.flashdeal.bot.online.PromoFeedSettings
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val onlineMuted = androidx.compose.ui.graphics.Color(0xFFB0B0B0)
private val onlineAccent = androidx.compose.ui.graphics.Color(0xFFFFB74D)

@Composable
fun OnlinePromoScreen(onSave: (OnlinePromo) -> Unit) {
    val context = LocalContext.current
    val settings = remember { PromoFeedSettings(context) }
    val client = remember { PromoFeedClient() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var endpoint by remember { mutableStateOf(settings.endpoint()) }
    var promos by remember { mutableStateOf<List<OnlinePromo>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Masukkan alamat feed JSON HTTPS dari penyedia promo yang mengizinkan akses.") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Promo Online", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Hubungkan feed JSON publik dari API resmi atau penyedia yang memberi izin akses. FlashDeal Bot tidak mengambil data dengan scraping.",
            color = onlineMuted,
            style = MaterialTheme.typography.bodySmall
        )
        OutlinedTextField(
            value = endpoint,
            onValueChange = { endpoint = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("URL feed JSON (HTTPS)") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !loading && endpoint.startsWith("https://", ignoreCase = true),
                onClick = {
                    settings.saveEndpoint(endpoint)
                    loading = true
                    message = "Mengambil data promo..."
                    scope.launch {
                        runCatching { client.fetch(endpoint.trim()) }
                            .onSuccess { fetched ->
                                promos = PriceObservationStore.observe(context, fetched)
                                message = if (fetched.isEmpty()) {
                                    "Feed berhasil dibaca, tetapi belum ada promo valid. Periksa format dan waktu mulai."
                                } else {
                                    "${fetched.size} promo ditemukan. Perubahan harga dibanding pemeriksaan sebelumnya ditampilkan jika feed menyediakan nominal numerik."
                                }
                            }
                            .onFailure {
                                promos = emptyList()
                                message = it.message ?: "Gagal mengambil feed."
                            }
                        loading = false
                    }
                }
            ) { Text(if (loading) "Memuat..." else "Simpan & Muat") }
            TextButton(onClick = { endpoint = ""; settings.saveEndpoint(""); promos = emptyList() }) {
                Text("Hapus URL")
            }
        }
        Text(message, color = onlineMuted, style = MaterialTheme.typography.bodySmall)
        if (promos.isNotEmpty()) {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(promos, key = { it.id }) { promo ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(promo.title, style = MaterialTheme.typography.titleMedium)
                            Text(promo.store, color = onlineMuted)
                            Text(promo.price, color = onlineAccent)
                            priceChangeText(promo)?.let {
                                Text(it, color = if (it.startsWith("Harga turun")) onlineAccent else onlineMuted,
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "Mulai: " + Instant.ofEpochMilli(promo.startAtMillis)
                                    .atZone(ZoneId.systemDefault())
                                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")),
                                color = onlineMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Buka produk",
                                    color = onlineAccent,
                                    modifier = Modifier.clickable {
                                        runCatching { uriHandler.openUri(promo.productUrl) }
                                    }
                                )
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { onSave(promo) }) { Text("Simpan promo") }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun priceChangeText(promo: OnlinePromo): String? {
    val current = promo.priceAmount ?: return null
    val previous = promo.previousObservedPriceAmount ?: return null
    if (current == previous) return "Harga tidak berubah sejak pemeriksaan sebelumnya."
    val difference = kotlin.math.abs(current - previous)
    val amount = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(difference)
    return if (current < previous) {
        "Harga turun $amount sejak pemeriksaan sebelumnya."
    } else {
        "Harga naik $amount sejak pemeriksaan sebelumnya."
    }
}
