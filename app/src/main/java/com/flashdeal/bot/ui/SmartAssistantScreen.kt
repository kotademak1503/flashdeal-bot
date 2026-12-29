package com.flashdeal.bot.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.flashdeal.bot.data.DealEntity
import com.flashdeal.bot.domain.SmartAssistantEngine
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val assistantMuted = Color(0xFFB0B0B0)
private val assistantAccent = Color(0xFFFFB74D)

@Composable
fun SmartAssistantScreen(deals: List<DealEntity>) {
    val uriHandler = LocalUriHandler.current
    val insights = SmartAssistantEngine.analyze(deals)
    val upcomingCount = deals.count { it.startAtMillis > System.currentTimeMillis() }
    val formatter = DateTimeFormatter.ofPattern("dd MMM, HH:mm")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Smart Assistant", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Analisis promo berjalan langsung di perangkat. Data promo tidak dikirim ke server.",
            color = assistantMuted,
            style = MaterialTheme.typography.bodySmall
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard("Dipantau", deals.size.toString(), Modifier.weight(1f))
            MetricCard("Akan datang", upcomingCount.toString(), Modifier.weight(1f))
            MetricCard("Perlu tinjau", deals.count { it.startAtMillis <= System.currentTimeMillis() }.toString(), Modifier.weight(1f))
        }
        Text("Rekomendasi", style = MaterialTheme.typography.titleLarge)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(insights) { insight ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(insight.title, style = MaterialTheme.typography.titleMedium)
                        Text(insight.message, color = assistantMuted, style = MaterialTheme.typography.bodySmall)
                        val deal = deals.firstOrNull { it.id == insight.relatedDealId }
                        if (deal != null && insight.actionLabel != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Mulai " + Instant.ofEpochMilli(deal.startAtMillis)
                                        .atZone(ZoneId.systemDefault())
                                        .format(formatter),
                                    color = assistantMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Spacer(Modifier.width(8.dp))
                                TextButton(onClick = {
                                    runCatching { uriHandler.openUri(deal.productUrl) }
                                }) {
                                    Text(insight.actionLabel, color = assistantAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, color = assistantAccent, style = MaterialTheme.typography.headlineMedium)
            Text(title, color = assistantMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
