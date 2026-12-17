package com.example.data.repository

import com.example.data.local.AppMetaEntity
import com.example.data.local.BusinessConfigEntity
import com.example.data.local.CrossSubsidyEntity
import com.example.data.local.DebtEntity
import com.example.data.local.KasirDao
import com.example.data.local.PocketUsageEntity
import com.example.data.local.ProfitSplitter
import com.example.data.local.SampleDataSeeder
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import kotlinx.coroutines.flow.Flow

class KasirRepository(private val dao: KasirDao) {
  val businessConfigs: Flow<List<BusinessConfigEntity>> = dao.observeBusinessConfigs()
  val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
  val pocketUsages: Flow<List<PocketUsageEntity>> = dao.observePocketUsages()
  val crossSubsidies: Flow<List<CrossSubsidyEntity>> = dao.observeCrossSubsidies()
  val debts: Flow<List<DebtEntity>> = dao.observeDebts()

  suspend fun ensureInitialized() {
    val seededFlag = dao.getMetaValue(META_SEEDED_V1)
    if (seededFlag == null) {
      val now = System.currentTimeMillis()
      dao.upsertBusinessConfigs(SampleDataSeeder.defaultConfigs(withSampleInitialCapital = true))
      dao.insertTransactions(SampleDataSeeder.sampleTransactions(now))
      val sampleDebts = SampleDataSeeder.sampleDebts(now)
      var printingDebtId: Long? = null
      sampleDebts.forEachIndexed { idx, debt ->
        val insertedId = dao.insertDebt(debt)
        if (idx == 0) printingDebtId = insertedId
      }
      dao.insertPocketUsages(SampleDataSeeder.samplePocketUsages(printingDebtId, now))
      dao.insertCrossSubsidies(SampleDataSeeder.sampleCrossSubsidies(now))
      dao.setMetaValue(AppMetaEntity(META_SEEDED_V1, "true"))
      dao.setMetaValue(AppMetaEntity(META_HAS_SAMPLE, "true"))
    } else if (dao.getBusinessConfigsOnce().isEmpty()) {
      dao.upsertBusinessConfigs(SampleDataSeeder.defaultConfigs(withSampleInitialCapital = false))
    }
  }

  suspend fun hasSampleDataMeta(): Boolean = dao.getMetaValue(META_HAS_SAMPLE) == "true"

  suspend fun addTransaction(
    business: BusinessType,
    config: BusinessConfigEntity,
    dateMillis: Long,
    itemName: String,
    customerName: String,
    quantity: Int,
    unitCost: Long,
    unitSellPrice: Long,
    agenType: String,
    nominalAmount: Long,
    totalCost: Long,
    totalRevenue: Long,
    profit: Long,
    paymentMethod: PaymentMethod,
    notes: String,
  ): TransactionEntity {
    val split = ProfitSplitter.splitProfit(
      profit = profit,
      pctModal = config.pctModal,
      pctHutang = config.pctHutang,
      pctOperasional = config.pctOperasional,
      pctGaji = config.pctGaji,
    )
    val entity = TransactionEntity(
      businessId = business.id,
      dateMillis = dateMillis,
      createdAt = System.currentTimeMillis(),
      itemName = itemName.trim(),
      customerName = customerName.trim(),
      quantity = quantity,
      unitCost = unitCost,
      unitSellPrice = unitSellPrice,
      agenType = agenType,
      nominalAmount = nominalAmount,
      totalCost = totalCost,
      totalRevenue = totalRevenue,
      profit = profit,
      paymentMethod = paymentMethod.id,
      notes = notes.trim(),
      pctModal = config.pctModal,
      pctHutang = config.pctHutang,
      pctOperasional = config.pctOperasional,
      pctGaji = config.pctGaji,
      allocModal = split.modal,
      allocHutang = split.hutang,
      allocOperasional = split.operasional,
      allocGaji = split.gaji,
      isSample = false,
    )
    val newId = dao.insertTransaction(entity)
    return entity.copy(id = newId)
  }

  suspend fun updateTransaction(
    existing: TransactionEntity,
    dateMillis: Long,
    itemName: String,
    customerName: String,
    quantity: Int,
    unitCost: Long,
    unitSellPrice: Long,
    agenType: String,
    nominalAmount: Long,
    totalCost: Long,
    totalRevenue: Long,
    profit: Long,
    paymentMethod: PaymentMethod,
    notes: String,
  ): TransactionEntity {
    // Preserve snapshot percentages stored in the transaction; recompute allocations on edited profit
    val split = ProfitSplitter.splitProfit(
      profit = profit,
      pctModal = existing.pctModal,
      pctHutang = existing.pctHutang,
      pctOperasional = existing.pctOperasional,
      pctGaji = existing.pctGaji,
    )
    val updated = existing.copy(
      dateMillis = dateMillis,
      itemName = itemName.trim(),
      customerName = customerName.trim(),
      quantity = quantity,
      unitCost = unitCost,
      unitSellPrice = unitSellPrice,
      agenType = agenType,
      nominalAmount = nominalAmount,
      totalCost = totalCost,
      totalRevenue = totalRevenue,
      profit = profit,
      paymentMethod = paymentMethod.id,
      notes = notes.trim(),
      allocModal = split.modal,
      allocHutang = split.hutang,
      allocOperasional = split.operasional,
      allocGaji = split.gaji,
    )
    dao.updateTransaction(updated)
    return updated
  }

  suspend fun deleteTransaction(id: Long) {
    dao.deleteTransactionById(id)
  }

  suspend fun savePocketUsage(
    business: BusinessType,
    pocket: PocketType,
    dateMillis: Long,
    amount: Long,
    description: String,
    debtId: Long?,
  ) {
    dao.insertPocketUsage(
      PocketUsageEntity(
        businessId = business.id,
        pocketType = pocket.id,
        dateMillis = dateMillis,
        createdAt = System.currentTimeMillis(),
        amount = amount,
        description = description.trim(),
        debtId = if (pocket == PocketType.HUTANG) debtId else null,
        isSample = false,
      )
    )
  }

  suspend fun deletePocketUsage(id: Long) {
    dao.deletePocketUsageById(id)
  }

  suspend fun saveCrossSubsidy(
    fromBusiness: BusinessType,
    toBusiness: BusinessType,
    dateMillis: Long,
    amount: Long,
    description: String,
  ) {
    dao.insertCrossSubsidy(
      CrossSubsidyEntity(
        fromBusinessId = fromBusiness.id,
        toBusinessId = toBusiness.id,
        dateMillis = dateMillis,
        createdAt = System.currentTimeMillis(),
        amount = amount,
        description = description.trim(),
        isSample = false,
      )
    )
  }

  suspend fun deleteCrossSubsidy(id: Long) {
    dao.deleteCrossSubsidyById(id)
  }

  suspend fun saveBusinessConfig(config: BusinessConfigEntity): Boolean {
    val totalPct = config.pctModal + config.pctHutang + config.pctOperasional + config.pctGaji
    if (totalPct != 100) return false
    dao.upsertBusinessConfig(config)
    return true
  }

  suspend fun saveDebt(
    id: Long?,
    name: String,
    initialAmount: Long,
    scope: DebtScope,
    notes: String,
  ) {
    if (id == null || id == 0L) {
      dao.insertDebt(
        DebtEntity(
          name = name.trim(),
          initialAmount = initialAmount,
          scope = scope.id,
          notes = notes.trim(),
          createdAt = System.currentTimeMillis(),
          isSample = false,
        )
      )
    } else {
      dao.updateDebt(
        DebtEntity(
          id = id,
          name = name.trim(),
          initialAmount = initialAmount,
          scope = scope.id,
          notes = notes.trim(),
          createdAt = System.currentTimeMillis(),
          isSample = false,
        )
      )
    }
  }

  suspend fun deleteDebt(id: Long) {
    dao.deleteDebtById(id)
  }

  suspend fun clearSampleData() {
    dao.clearAllSampleRows()
    val configs = dao.getBusinessConfigsOnce()
    configs.forEach { cfg ->
      val type = BusinessType.fromId(cfg.businessId)
      if (cfg.initialCapital == SampleDataSeeder.sampleInitialCapitalFor(type)) {
        dao.upsertBusinessConfig(cfg.copy(initialCapital = 0L))
      }
    }
    dao.setMetaValue(AppMetaEntity(META_HAS_SAMPLE, "false"))
  }

  suspend fun resetAllData() {
    dao.wipeEverything(SampleDataSeeder.defaultConfigs(withSampleInitialCapital = false))
    dao.setMetaValue(AppMetaEntity(META_HAS_SAMPLE, "false"))
  }

  suspend fun exportBackupJson(): String {
    val configs = dao.getBusinessConfigsOnce()
    val txs = dao.getAllTransactionsOnce()
    val usages = dao.getAllPocketUsagesOnce()
    val subsidies = dao.getAllCrossSubsidiesOnce()
    val debtsList = dao.getAllDebtsOnce()
    return com.example.data.local.BackupAndExportManager.toJson(
      configs = configs,
      transactions = txs,
      pocketUsages = usages,
      crossSubsidies = subsidies,
      debts = debtsList,
    )
  }

  suspend fun restoreFromBackup(payload: com.example.data.local.BackupPayload) {
    val mergedConfigs = BusinessType.entries.map { biz ->
      payload.configs.firstOrNull { it.businessId == biz.id }
        ?: SampleDataSeeder.defaultConfigs(withSampleInitialCapital = false).first { it.businessId == biz.id }
    }
    dao.restoreFullBackup(
      configs = mergedConfigs,
      transactions = payload.transactions,
      pocketUsages = payload.pocketUsages,
      crossSubsidies = payload.crossSubsidies,
      debts = payload.debts,
    )
    val hasSample = payload.transactions.any { it.isSample } ||
      payload.pocketUsages.any { it.isSample } ||
      payload.crossSubsidies.any { it.isSample } ||
      payload.debts.any { it.isSample }
    dao.setMetaValue(AppMetaEntity(META_SEEDED_V1, "true"))
    dao.setMetaValue(AppMetaEntity(META_HAS_SAMPLE, if (hasSample) "true" else "false"))
  }

  suspend fun exportTransactionsCsv(): String {
    val txs = dao.getAllTransactionsOnce()
    return com.example.data.local.BackupAndExportManager.transactionsToCsv(txs)
  }

  companion object {
    private const val META_SEEDED_V1 = "seeded_v1"
    private const val META_HAS_SAMPLE = "has_sample_data"
  }
}
