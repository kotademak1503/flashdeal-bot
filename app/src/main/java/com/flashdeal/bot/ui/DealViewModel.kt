package com.flashdeal.bot.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flashdeal.bot.data.DealDatabase
import com.flashdeal.bot.data.DealEntity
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
            runCatching {
                val old = if (id == 0L) null else deals.value.firstOrNull { it.id == id }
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
                reminderScheduler.schedule(deal.copy(id = savedId))
            }.onSuccess { onResult(null) }
                .onFailure { onResult("Promo gagal disimpan: ${it.message ?: "kesalahan tidak diketahui"}") }
        }
    }

    fun delete(deal: DealEntity) {
        viewModelScope.launch {
            reminderScheduler.cancel(deal.id)
            repository.delete(deal)
        }
    }
}
