package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    BusinessConfigEntity::class,
    TransactionEntity::class,
    PocketUsageEntity::class,
    CrossSubsidyEntity::class,
    DebtEntity::class,
    AppMetaEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class KasirDatabase : RoomDatabase() {
  abstract fun kasirDao(): KasirDao

  companion object {
    @Volatile
    private var INSTANCE: KasirDatabase? = null

    fun getInstance(context: Context): KasirDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          KasirDatabase::class.java,
          "kasir_3_usaha.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
