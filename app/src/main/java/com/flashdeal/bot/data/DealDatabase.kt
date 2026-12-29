package com.flashdeal.bot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DealEntity::class], version = 1, exportSchema = false)
abstract class DealDatabase : RoomDatabase() {
    abstract fun dealDao(): DealDao

    companion object {
        @Volatile private var INSTANCE: DealDatabase? = null

        fun getInstance(context: Context): DealDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DealDatabase::class.java,
                    "flashdeal_database"
                ).build().also { INSTANCE = it }
            }
    }
}
