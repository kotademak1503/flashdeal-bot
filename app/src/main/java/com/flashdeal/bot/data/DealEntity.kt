package com.flashdeal.bot.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deals")
data class DealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val store: String,
    val price: String,
    val productUrl: String,
    val startAtMillis: Long,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
