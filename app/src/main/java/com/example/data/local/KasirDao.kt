package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KasirDao {
  @Query("SELECT * FROM business_configs")
  fun observeBusinessConfigs(): Flow<List<BusinessConfigEntity>>

  @Query("SELECT * FROM business_configs")
  suspend fun getBusinessConfigsOnce(): List<BusinessConfigEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBusinessConfig(config: BusinessConfigEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBusinessConfigs(configs: List<BusinessConfigEntity>)

  @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, createdAt DESC, id DESC")
  fun observeTransactions(): Flow<List<TransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(tx: TransactionEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransactions(txs: List<TransactionEntity>)

  @Update
  suspend fun updateTransaction(tx: TransactionEntity)

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteTransactionById(id: Long)

  @Query("SELECT * FROM pocket_usages ORDER BY dateMillis DESC, createdAt DESC, id DESC")
  fun observePocketUsages(): Flow<List<PocketUsageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPocketUsage(usage: PocketUsageEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPocketUsages(usages: List<PocketUsageEntity>)

  @Query("DELETE FROM pocket_usages WHERE id = :id")
  suspend fun deletePocketUsageById(id: Long)

  @Query("SELECT * FROM cross_subsidies ORDER BY dateMillis DESC, createdAt DESC, id DESC")
  fun observeCrossSubsidies(): Flow<List<CrossSubsidyEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCrossSubsidy(subsidy: CrossSubsidyEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCrossSubsidies(subsidies: List<CrossSubsidyEntity>)

  @Query("DELETE FROM cross_subsidies WHERE id = :id")
  suspend fun deleteCrossSubsidyById(id: Long)

  @Query("SELECT * FROM debts ORDER BY createdAt DESC, id DESC")
  fun observeDebts(): Flow<List<DebtEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDebt(debt: DebtEntity): Long

  @Update
  suspend fun updateDebt(debt: DebtEntity)

  @Query("DELETE FROM debts WHERE id = :id")
  suspend fun deleteDebtById(id: Long)

  @Query("SELECT value FROM app_meta WHERE `key` = :key LIMIT 1")
  suspend fun getMetaValue(key: String): String?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun setMetaValue(meta: AppMetaEntity)

  @Query("DELETE FROM transactions WHERE isSample = 1")
  suspend fun deleteSampleTransactions()

  @Query("DELETE FROM pocket_usages WHERE isSample = 1")
  suspend fun deleteSamplePocketUsages()

  @Query("DELETE FROM cross_subsidies WHERE isSample = 1")
  suspend fun deleteSampleCrossSubsidies()

  @Query("DELETE FROM debts WHERE isSample = 1")
  suspend fun deleteSampleDebts()

  @Query("DELETE FROM transactions")
  suspend fun deleteAllTransactions()

  @Query("DELETE FROM pocket_usages")
  suspend fun deleteAllPocketUsages()

  @Query("DELETE FROM cross_subsidies")
  suspend fun deleteAllCrossSubsidies()

  @Query("DELETE FROM debts")
  suspend fun deleteAllDebts()

  @Transaction
  suspend fun clearAllSampleRows() {
    deleteSampleTransactions()
    deleteSamplePocketUsages()
    deleteSampleCrossSubsidies()
    deleteSampleDebts()
  }

  @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, createdAt DESC, id DESC")
  suspend fun getAllTransactionsOnce(): List<TransactionEntity>

  @Query("SELECT * FROM pocket_usages ORDER BY dateMillis DESC, createdAt DESC, id DESC")
  suspend fun getAllPocketUsagesOnce(): List<PocketUsageEntity>

  @Query("SELECT * FROM cross_subsidies ORDER BY dateMillis DESC, createdAt DESC, id DESC")
  suspend fun getAllCrossSubsidiesOnce(): List<CrossSubsidyEntity>

  @Query("SELECT * FROM debts ORDER BY createdAt DESC, id DESC")
  suspend fun getAllDebtsOnce(): List<DebtEntity>

  @Transaction
  suspend fun wipeEverything(defaultConfigs: List<BusinessConfigEntity>) {
    deleteAllTransactions()
    deleteAllPocketUsages()
    deleteAllCrossSubsidies()
    deleteAllDebts()
    upsertBusinessConfigs(defaultConfigs)
  }

  @Transaction
  suspend fun restoreFullBackup(
    configs: List<BusinessConfigEntity>,
    transactions: List<TransactionEntity>,
    pocketUsages: List<PocketUsageEntity>,
    crossSubsidies: List<CrossSubsidyEntity>,
    debts: List<DebtEntity>,
  ) {
    deleteAllTransactions()
    deleteAllPocketUsages()
    deleteAllCrossSubsidies()
    deleteAllDebts()
    upsertBusinessConfigs(configs)
    if (debts.isNotEmpty()) {
      debts.forEach { insertDebt(it) }
    }
    if (transactions.isNotEmpty()) {
      insertTransactions(transactions)
    }
    if (pocketUsages.isNotEmpty()) {
      insertPocketUsages(pocketUsages)
    }
    if (crossSubsidies.isNotEmpty()) {
      insertCrossSubsidies(crossSubsidies)
    }
  }
}
