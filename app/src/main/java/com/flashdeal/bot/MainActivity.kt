package com.flashdeal.bot

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flashdeal.bot.data.DealEntity
import com.flashdeal.bot.data.ActivityHistoryStore
import com.flashdeal.bot.domain.DealValidation
import com.flashdeal.bot.domain.ServerTimeSync
import com.flashdeal.bot.domain.SynchronizedClock
import com.flashdeal.bot.ui.DealViewModel
import com.flashdeal.bot.ui.CountdownDisplay
import com.flashdeal.bot.ui.OnlinePromoScreen
import com.flashdeal.bot.ui.SmartAssistantScreen
import android.widget.Toast
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val DealOrange = Color(0xFFFF6D00)
private val DealAmber = Color(0xFFFFB74D)
private val MutedText = Color(0xFFB0B0B0)

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        lifecycleScope.launch { ServerTimeSync().sync(applicationContext) }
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
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) return

        val preferences = getSharedPreferences("flashdeal_settings", MODE_PRIVATE)
        if (!preferences.getBoolean("notification_permission_requested", false)) {
            preferences.edit().putBoolean("notification_permission_requested", true).apply()
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashDealBotApp(dealViewModel: DealViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Beranda", "Promo Saya", "Online", "Asisten", "Jadwal", "Pengaturan")
    val deals by dealViewModel.deals.collectAsState()
    val appContext = LocalContext.current
    var editingDeal by remember { mutableStateOf<DealEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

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
                                text = listOf("⌂", "％", "◎", "✦", "◷", "⚙")[index],
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(onClick = { editingDeal = null; showCreateDialog = true }) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
    ) { padding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(padding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (selectedTab) {
                0 -> DashboardHome(
                    deals = deals,
                    onOpenDeals = { selectedTab = 1 },
                    onOpenSchedule = { selectedTab = 4 },
                    onShopeeConnect = {
                        runCatching {
                            appContext.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://shopee.co.id/")
                                )
                            )
                        }.onFailure {
                            Toast.makeText(appContext, "Tidak dapat membuka Shopee. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                1 -> DealsScreen(
                    deals = deals,
                    onAdd = { editingDeal = null; showCreateDialog = true },
                    onEdit = { editingDeal = it },
                    onDelete = dealViewModel::delete
                )
                2 -> OnlinePromoScreen { promo ->
                    dealViewModel.save(
                        id = 0L,
                        title = promo.title,
                        store = promo.store,
                        price = promo.price,
                        url = promo.productUrl,
                        schedule = DealValidation.formatSchedule(promo.startAtMillis),
                        notes = "Disimpan dari feed promo online"
                    ) { error ->
                        Toast.makeText(
                            appContext,
                            error ?: "Promo berhasil disimpan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                3 -> SmartAssistantScreen(deals)
                4 -> ScheduleScreen(deals)
                else -> SettingsScreen(appContext)
            }
        }
    }

    if (showCreateDialog || editingDeal != null) {
        DealFormDialog(
            deal = editingDeal,
            onDismiss = { showCreateDialog = false; editingDeal = null },
            onSave = { id, title, store, price, url, schedule, notes, result ->
                dealViewModel.save(id, title, store, price, url, schedule, notes) { error ->
                    result(error)
                    if (error == null) {
                        showCreateDialog = false
                        editingDeal = null
                    }
                }
            }
        )
    }
}

@Composable
private fun DashboardHome(
    deals: List<DealEntity>,
    onOpenDeals: () -> Unit,
    onOpenSchedule: () -> Unit,
    onShopeeConnect: () -> Unit
) {
    val now = SynchronizedClock.nowMillis(LocalContext.current)
    val upcoming = deals.filter { it.startAtMillis >= now }.sortedBy { it.startAtMillis }
    val started = deals.count { it.startAtMillis < now }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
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
                ActionPill("Tambah promo", onOpenDeals)
            }
        }

        ShopeeAccountCard(onConnect = onShopeeConnect)

        Text("Ringkasan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SummaryCard("Promo tersimpan", deals.size.toString(), Modifier.weight(1f))
            SummaryCard("Akan datang", upcoming.size.toString(), Modifier.weight(1f))
            SummaryCard("Sudah dimulai", started.toString(), Modifier.weight(1f))
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Promo berikutnya", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Lihat semua", color = DealAmber, modifier = Modifier.clickable(onClick = onOpenDeals))
        }
        if (upcoming.isEmpty()) {
            EmptyState("Belum ada promo mendatang", "Tambahkan promo dan atur jadwalnya.")
        } else {
            upcoming.take(3).forEach { DealCard(it) }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSchedule)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("◷", color = DealAmber, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Jadwal promo", fontWeight = FontWeight.Bold)
                    Text("Lihat semua promo berdasarkan waktu.", color = MutedText, style = MaterialTheme.typography.bodySmall)
                }
                Text("›", color = DealAmber, style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

@Composable
private fun ShopeeAccountCard(onConnect: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Akun Shopee", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(
                "Buka Shopee untuk masuk menggunakan akun pembeli kamu. Login dan transaksi tetap dilakukan di aplikasi atau situs resmi Shopee.",
                color = MutedText,
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = onConnect, modifier = Modifier.fillMaxWidth()) {
                Text("Hubungkan Shopee")
            }
        }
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
    Surface(color = DealOrange, shape = RoundedCornerShape(50), modifier = Modifier.clickable(onClick = onClick)) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp))
    }
}

@Composable
private fun DealsScreen(
    deals: List<DealEntity>,
    onAdd: () -> Unit,
    onEdit: (DealEntity) -> Unit,
    onDelete: (DealEntity) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<DealEntity?>(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Daftar Promo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${deals.size} promo tersimpan di perangkat", color = MutedText, style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onAdd) { Text("Tambah") }
        }
        if (deals.isEmpty()) {
            EmptyState("Belum ada promo", "Tekan Tambah untuk menyimpan promo pertamamu.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(deals, key = { it.id }) { deal ->
                    DealCard(
                        deal = deal,
                        showActions = true,
                        onEdit = { onEdit(deal) },
                        onDelete = { pendingDelete = deal }
                    )
                }
            }
        }
    }
    pendingDelete?.let { deal ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus promo?") },
            text = { Text("Promo '${deal.title}' akan dihapus dari perangkat.") },
            confirmButton = {
                TextButton(onClick = { onDelete(deal); pendingDelete = null }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DealCard(
    deal: DealEntity,
    showActions: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFF382719), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(46.dp)) {
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("％", color = DealAmber, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(deal.title, fontWeight = FontWeight.SemiBold)
                    Text(deal.store, color = MutedText, style = MaterialTheme.typography.bodySmall)
                    Text(deal.price, color = DealAmber, fontWeight = FontWeight.Bold)
                }
            }
            Text("Mulai: ${DealValidation.formatSchedule(deal.startAtMillis)}", color = MutedText, style = MaterialTheme.typography.labelSmall)
            CountdownDisplay(startAtMillis = deal.startAtMillis)
            if (deal.notes.isNotBlank()) Text(deal.notes, color = MutedText, style = MaterialTheme.typography.bodySmall)
            val isShopeeLink = runCatching {
                val host = android.net.Uri.parse(deal.productUrl).host?.lowercase().orEmpty()
                host == "shopee.co.id" || host.endsWith(".shopee.co.id") || host == "shope.ee"
            }.getOrDefault(false)
            Text(
                if (isShopeeLink) "Buka di Shopee" else "Buka tautan produk",
                color = DealAmber,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clickable { runCatching { uriHandler.openUri(deal.productUrl) } }
            )
            if (showActions) {
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onDelete) { Text("Hapus", color = Color(0xFFFF8A80)) }
                }
            }
        }
    }
}

@Composable
private fun ScheduleScreen(deals: List<DealEntity>) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Jadwal Promo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (deals.isEmpty()) {
            EmptyState("Jadwal masih kosong", "Promo yang kamu simpan akan muncul di sini.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(deals.sortedBy { it.startAtMillis }, key = { it.id }) { DealCard(it) }
            }
        }
        Text("Hitung mundur diperbarui otomatis setiap detik. Pengingat pintar dijadwalkan bertahap 24 jam, 1 jam, dan 15 menit sebelum promo dimulai.", color = MutedText, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SettingsScreen(context: android.content.Context) {
    var history by remember(context) { mutableStateOf(ActivityHistoryStore.read(context)) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SettingsRow("Penyimpanan promo", "Data promo disimpan secara lokal di perangkat menggunakan Room Database.")
        SettingsRow("Smart Promo Notifications", "Pengingat bertahap otomatis: 24 jam, 1 jam, dan 15 menit sebelum promo. Tahap yang sudah terlewati dilewati; promo yang sudah dimulai tidak diberi notifikasi terlambat.")
        androidx.compose.material3.Button(onClick = {
            val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            runCatching { context.startActivity(intent) }
        }) { Text("Buka pengaturan notifikasi") }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Riwayat aktivitas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(
                enabled = history.isNotEmpty(),
                onClick = {
                    ActivityHistoryStore.clear(context)
                    history = emptyList()
                }
            ) { Text("Hapus riwayat") }
        }
        if (history.isEmpty()) {
            SettingsRow("Belum ada aktivitas", "Aktivitas tambah, ubah, dan hapus promo akan dicatat di sini.")
        } else {
            history.take(20).forEach { entry ->
                SettingsRow(
                    entry.action,
                    entry.title + " • " + java.time.Instant.ofEpochMilli(entry.timestampMillis)
                        .atZone(java.time.ZoneId.systemDefault())
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                )
            }
        }
        SettingsRow("Tentang aplikasi", "FlashDeal Bot • Versi 1.3.0")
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

@Composable
private fun EmptyState(title: String, description: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("％", color = DealAmber, style = MaterialTheme.typography.displaySmall)
        Text(title, fontWeight = FontWeight.Bold)
        Text(description, color = MutedText, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DealFormDialog(
    deal: DealEntity?,
    onDismiss: () -> Unit,
    onSave: (
        Long, String, String, String, String, String, String, (String?) -> Unit
    ) -> Unit
) {
    val initialSchedule = remember(deal?.id) {
        deal?.let { DealValidation.formatSchedule(it.startAtMillis) }
            ?: LocalDateTime.now().plusHours(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    }
    var title by remember(deal?.id) { mutableStateOf(deal?.title.orEmpty()) }
    var store by remember(deal?.id) { mutableStateOf(deal?.store.orEmpty()) }
    var price by remember(deal?.id) { mutableStateOf(deal?.price.orEmpty()) }
    var url by remember(deal?.id) { mutableStateOf(deal?.productUrl.orEmpty()) }
    var schedule by remember(deal?.id) { mutableStateOf(initialSchedule) }
    var notes by remember(deal?.id) { mutableStateOf(deal?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (deal == null) "Tambah Promo" else "Edit Promo") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().height(480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Nama produk *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(store, { store = it }, label = { Text("Toko / marketplace") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(price, { price = it }, label = { Text("Harga promo *") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(url, { url = it }, label = { Text("Tautan produk *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(schedule, { schedule = it }, label = { Text("Waktu mulai *") }, singleLine = true, supportingText = { Text("Format: 2027-01-15 20:30") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Catatan (opsional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    saving = true
                    onSave(
                        deal?.id ?: 0L, title, store, price, url, schedule, notes
                    ) { message ->
                        saving = false
                        error = message
                    }
                }
            ) { Text(if (saving) "Menyimpan..." else "Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
