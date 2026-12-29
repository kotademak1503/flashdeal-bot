package com.flashdeal.bot.data

class DealRepository(private val dao: DealDao) {
    val deals = dao.observeAll()

    suspend fun findById(id: Long): DealEntity? = dao.findById(id)

    suspend fun save(deal: DealEntity): Long {
        return if (deal.id == 0L) dao.insert(deal) else {
            dao.update(deal)
            deal.id
        }
    }

    suspend fun delete(deal: DealEntity) = dao.delete(deal)
}
