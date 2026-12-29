package com.flashdeal.bot.data

class DealRepository(private val dao: DealDao) {
    val deals = dao.observeAll()

    suspend fun save(deal: DealEntity) {
        if (deal.id == 0L) dao.insert(deal) else dao.update(deal)
    }

    suspend fun delete(deal: DealEntity) = dao.delete(deal)
}
