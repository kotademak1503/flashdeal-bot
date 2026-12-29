package com.flashdeal.bot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val DealOrange = Color(0xFFFF6D00)
private val DealAmber = Color(0xFFFFB74D)
private val MutedText = Color(0xFFB0B0B0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = DealOrange,
                    secondary = DealAmber,
                    background = Color(0xFF101010),
                    surface = Color(0xFF1D1D1D)
                )
            ) {
                FlashDealBotApp()
            }
        }
    }
}

private data class SampleDeal(
    val title: String,
    val store: String,
    val price: String,
    val schedule: String,
    val tag: String
)

private val sampleDeals = listOf(
    SampleDeal("Promo Gadget Pilihan", "Contoh • Marketplace", "Harga promo", "Hari ini, 20.00", "SEGERA"),
    SampleDeal("Perlengkapan Rumah", "Contoh • Marketplace", "Harga promo", "Besok, 10.00", "TERJADWAL"),
    SampleDeal("Aksesori Harian", "Contoh • Marketplace", "Harga promo", "Besok, 21.00", "TERJADWAL")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashDealBotApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Beranda", "Promo", "Jadwal", "Pengaturan")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("FlashDeal Bot", fontWeight = FontWeight.Bold)
                        Text("Pantau promo favoritmu", style = MaterialTheme.typography.labelSmall, color = MutedText)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Text(
                                text = listOf("⌂", "％", "◷", "⚙")[index],
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (selectedTab) {
                0 -> DashboardHome(onOpenDeals = { selectedTab = 1 }, onOpenSchedule = { selectedTab = 2 })
                1 -> DealsScreen()
                2 -> ScheduleScreen()
                else -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun DashboardHome(onOpenDeals: () -> Unit, onOpenSchedule: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF3A210F)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("JANGAN LEWATKAN PROMO", color = DealAmber, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Semua jadwal promo dalam satu tempat.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Simpan tautan produk dan siapkan pengingat sebelum promo dimulai.", color = MutedText)
                Spacer(Modifier.height(16.dp))
                ActionPill("Lihat daftar promo", onOpenDeals)
            }
        }

        Text("Ringkasan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SummaryCard("Promo tersimpan", "3", Modifier.weight(1f))
            SummaryCard("Akan datang", "2", Modifier.weight(1f))
            SummaryCard("Selesai", "0", Modifier.weight(1f))
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Promo berikutnya", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Lihat semua", color = DealAmber, modifier = Modifier.clickable(onClick = onOpenDeals))
        }
        sampleDeals.take(2).forEach { DealCard(it) }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSchedule)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("◷", color = DealAmber, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Jadwal pengingat", fontWeight = FontWeight.Bold)
                    Text("Atur waktu agar tidak melewatkan promo.", color = MutedText, style = MaterialTheme.typography.bodySmall)
                }
                Text("›", color = DealAmber, style = MaterialTheme.typography.headlineMedium)
            }
        }
        Text("Data promo yang tampil saat ini hanya contoh antarmuka, belum berasal dari marketplace.", color = MutedText, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp)) {
            Text(value, color = DealAmber, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(title, color = MutedText, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ActionPill(label: String, onClick: () -> Unit) {
    Surface(
        color = DealOrange,
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp))
    }
}

@Composable
private fun DealCard(deal: SampleDeal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFF382719), shape = RoundedCornerShape(14.dp), modifier = Modifier.size(58.dp)) {
                BoxPlaceholder()
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(deal.title, fontWeight = FontWeight.SemiBold)
                Text(deal.store, color = MutedText, style = MaterialTheme.typography.bodySmall)
                Text(deal.price, color = DealAmber, fontWeight = FontWeight.Bold)
                Text(deal.schedule, color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
            Text(deal.tag, color = DealAmber, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BoxPlaceholder() {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("％", color = DealAmber, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun DealsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Daftar Promo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Contoh tampilan daftar. Fitur tambah, edit, dan hapus promo akan dibuat pada fase berikutnya.", color = MutedText)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sampleDeals) { DealCard(it) }
        }
    }
}

@Composable
private fun ScheduleScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Jadwal Promo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Agenda promo yang sudah disimpan akan ditampilkan di sini.", color = MutedText)
        sampleDeals.forEach { DealCard(it) }
        Text("Countdown dan notifikasi otomatis belum aktif; akan dikerjakan pada fase khusus.", color = MutedText, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SettingsRow("Notifikasi promo", "Pengaturan izin dan pengingat akan ditambahkan.")
        SettingsRow("Sumber promo", "Integrasi sumber resmi akan dibahas pada fase integrasi.")
        SettingsRow("Tentang aplikasi", "FlashDeal Bot • Versi 0.2.0")
    }
}

@Composable
private fun SettingsRow(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(description, color = MutedText, style = MaterialTheme.typography.bodySmall)
        }
    }
}
