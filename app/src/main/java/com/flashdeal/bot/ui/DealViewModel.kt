package com.flashdeal.bot.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flashdeal.bot.data.DealDatabase
import com.flashdeal.bot.data.DealEntity
import com.flashdeal.bot.data.ActivityHistoryStore
import com.flashdeal.bot.data.DealRepository
import com.flashdeal.bot.domain.DealValidation
import com.flashdeal.bot.notifications.DealReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DealViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DealRepository(DealDatabase.getInstance(application).dealDao())
    private val reminderScheduler = DealReminderScheduler(application)
    val deals = repository.deals.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun save(
        id: Long,
        title: String,
        store: String,
        price: String,
        url: String,
        schedule: String,
        notes: String,
        onResult: (String?) -> Unit
    ) {
        val validation = DealValidation.validate(title, price, url, schedule)
        if (validation != null) {
            onResult(validation)
            return
        }
        viewModelScope.launch {
            try {
                val old = if (id == 0L) null else repository.findById(id)
                val deal = DealEntity(
                    id = id,
                    title = title.trim(),
                    store = store.trim().ifBlank { DealValidation.storeFromUrl(url) },
                    price = price.trim(),
                    productUrl = url.trim(),
                    startAtMillis = DealValidation.scheduleToMillis(schedule),
                    notes = notes.trim(),
                    createdAtMillis = old?.createdAtMillis ?: System.currentTimeMillis()
                )
                val savedId = repository.save(deal)
                ActivityHistoryStore.append(
                    getApplication(),
                    if (old == null) "Promo ditambahkan" else "Promo diperbarui",
                    deal.title
                )
                // The database is authoritative. A WorkManager failure must not tell
                // the user that a successfully saved promo was lost.
                runCatching { reminderScheduler.schedule(deal.copy(id = savedId)) }
                    .onFailure { Log.e(TAG, "Promo tersimpan tetapi pengingat gagal dijadwalkan.", it) }
                onResult(null)
            } catch (error: Exception) {
                Log.e(TAG, "Gagal menyimpan promo.", error)
                onResult("Promo gagal disimpan: ${error.message ?: "kesalahan tidak diketahui"}")
            }
        }
    }

    fun delete(deal: DealEntity) {
        viewModelScope.launch {
            try {
                repository.delete(deal)
                ActivityHistoryStore.append(getApplication(), "Promo dihapus", deal.title)
                runCatching { reminderScheduler.cancel(deal.id) }
                    .onFailure { Log.e(TAG, "Promo terhapus tetapi pembatalan pengingat gagal.", it) }
            } catch (error: Exception) {
                Log.e(TAG, "Gagal menghapus promo.", error)
            }
        }
    }

    companion object {
        private const val TAG = "DealViewModel"
    }
}
