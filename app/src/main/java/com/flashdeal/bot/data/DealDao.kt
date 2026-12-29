package com.flashdeal.bot.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {
    @Query("SELECT * FROM deals ORDER BY startAtMillis ASC")
    fun observeAll(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): DealEntity?

    @Insert
    suspend fun insert(deal: DealEntity): Long

    @Update
    suspend fun update(deal: DealEntity)

    @Delete
    suspend fun delete(deal: DealEntity)

    @Query("SELECT COUNT(*) FROM deals")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM deals WHERE startAtMillis >= :now")
    fun observeUpcomingCount(now: Long): Flow<Int>
}
