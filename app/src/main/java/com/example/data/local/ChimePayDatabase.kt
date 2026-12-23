package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PaymentAlertEntity::class, AlertRuleEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ChimePayDatabase : RoomDatabase() {
    abstract fun chimePayDao(): ChimePayDao

    companion object {
        @Volatile
        private var instance: ChimePayDatabase? = null

        fun getInstance(context: Context): ChimePayDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChimePayDatabase::class.java,
                    "chimepay_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
