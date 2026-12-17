package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BusinessComputedState
import com.example.data.local.BusinessConfigEntity
import com.example.data.local.CrossSubsidyEntity
import com.example.data.local.DashboardSummary
import com.example.data.local.DebtWithStatus
import com.example.data.local.FinanceCalculator
import com.example.data.local.PocketUsageEntity
import com.example.data.local.SampleDataSeeder
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import com.example.data.repository.KasirRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KasirUiState(
  val isLoaded: Boolean = false,
  val hasSampleData: Boolean = false,
  val businessStates: Map<BusinessType, BusinessComputedState> = emptyMap(),
  val dashboard: DashboardSummary = DashboardSummary(0, 0, 0, 0, 0, 0, 0, 0),
  val transactions: List<TransactionEntity> = emptyList(),
  val pocketUsages: List<PocketUsageEntity> = emptyList(),
  val crossSubsidies: List<CrossSubsidyEntity> = emptyList(),
  val debts: List<DebtWithStatus> = emptyList(),
)

class KasirViewModel(private val repository: KasirRepository) : ViewModel() {

  private val hasSampleFlow = MutableStateFlow(false)
  private val initializedFlow = MutableStateFlow(false)

  private val _lastSavedTransaction = MutableStateFlow<TransactionEntity?>(null)
  val lastSavedTransaction: StateFlow<TransactionEntity?> = _lastSavedTransaction

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage

  init {
    viewModelScope.launch {
      repository.ensureInitialized()
      refreshSampleFlag()
      initializedFlow.value = true
    }
  }

  private suspend fun refreshSampleFlag() {
    hasSampleFlow.value = repository.hasSampleDataMeta()
  }

  val uiState: StateFlow<KasirUiState> = combine(
    repository.businessConfigs,
    repository.transactions,
    repository.pocketUsages,
    repository.crossSubsidies,
    repository.debts,
    hasSampleFlow,
    initializedFlow,
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val configs = values[0] as List<BusinessConfigEntity>
    @Suppress("UNCHECKED_CAST")
    val txs = values[1] as List<TransactionEntity>
    @Suppress("UNCHECKED_CAST")
    val usages = values[2] as List<PocketUsageEntity>
    @Suppress("UNCHECKED_CAST")
    val subsidies = values[3] as List<CrossSubsidyEntity>
    @Suppress("UNCHECKED_CAST")
    val rawDebts = values[4] as List<com.example.data.local.DebtEntity>
    val hasSample = values[5] as Boolean
    val isReady = values[6] as Boolean

    val now = System.currentTimeMillis()
    val configMap = configs.associateBy { BusinessType.fromId(it.businessId) }
    val businessStates = BusinessType.entries.associateWith { type ->
      val cfg = configMap[type] ?: FinanceCalculator.defaultConfig(type)
      FinanceCalculator.computeBusinessState(
        type = type,
        config = cfg,
        allTransactions = txs,
        allUsages = usages,
        allSubsidies = subsidies,
        nowMillis = now,
      )
    }

    val computedDebts = FinanceCalculator.computeDebts(rawDebts, usages)
    val dashboard = FinanceCalculator.computeDashboard(businessStates, computedDebts)
    val stillHasSample = hasSample && (
      txs.any { it.isSample } ||
        usages.any { it.isSample } ||
        subsidies.any { it.isSample } ||
        rawDebts.any { it.isSample }
      )

    KasirUiState(
      isLoaded = isReady,
      hasSampleData = stillHasSample,
      businessStates = businessStates,
      dashboard = dashboard,
      transactions = txs,
      pocketUsages = usages,
      crossSubsidies = subsidies,
      debts = computedDebts,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = KasirUiState(),
  )

  fun clearLastSavedTransaction() {
    _lastSavedTransaction.value = null
  }

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  fun addTransaction(
    business: BusinessType,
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
  ) {
    viewModelScope.launch {
      val cfg = uiState.value.businessStates[business]?.config
        ?: FinanceCalculator.defaultConfig(business)
      val saved = repository.addTransaction(
        business = business,
        config = cfg,
        dateMillis = dateMillis,
        itemName = itemName,
        customerName = customerName,
        quantity = quantity,
        unitCost = unitCost,
        unitSellPrice = unitSellPrice,
        agenType = agenType,
        nominalAmount = nominalAmount,
        totalCost = totalCost,
        totalRevenue = totalRevenue,
        profit = profit,
        paymentMethod = paymentMethod,
        notes = notes,
      )
      _lastSavedTransaction.value = saved
    }
  }

  fun updateTransaction(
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
  ) {
    viewModelScope.launch {
      val updated = repository.updateTransaction(
        existing = existing,
        dateMillis = dateMillis,
        itemName = itemName,
        customerName = customerName,
        quantity = quantity,
        unitCost = unitCost,
        unitSellPrice = unitSellPrice,
        agenType = agenType,
        nominalAmount = nominalAmount,
        totalCost = totalCost,
        totalRevenue = totalRevenue,
        profit = profit,
        paymentMethod = paymentMethod,
        notes = notes,
      )
      _lastSavedTransaction.value = updated
      _snackbarMessage.value = "Transaksi diperbarui & saldo kantong dikoreksi"
    }
  }

  fun deleteTransaction(id: Long) {
    viewModelScope.launch {
      repository.deleteTransaction(id)
      _snackbarMessage.value = "Transaksi dihapus & saldo otomatis dikoreksi"
    }
  }

  fun recordPocketUsage(
    business: BusinessType,
    pocket: PocketType,
    dateMillis: Long,
    amount: Long,
    description: String,
    debtId: Long?,
  ) {
    viewModelScope.launch {
      repository.savePocketUsage(business, pocket, dateMillis, amount, description, debtId)
      _snackbarMessage.value = "Pemakaian kantong ${pocket.label} dicatat"
    }
  }

  fun deletePocketUsage(id: Long) {
    viewModelScope.launch {
      repository.deletePocketUsage(id)
      _snackbarMessage.value = "Catatan pemakaian kantong dihapus"
    }
  }

  fun recordCrossSubsidy(
    fromBusiness: BusinessType,
    toBusiness: BusinessType,
    dateMillis: Long,
    amount: Long,
    description: String,
  ) {
    viewModelScope.launch {
      repository.saveCrossSubsidy(fromBusiness, toBusiness, dateMillis, amount, description)
      _snackbarMessage.value = "Subsidi silang ${fromBusiness.shortName} → ${toBusiness.shortName} berhasil"
    }
  }

  fun deleteCrossSubsidy(id: Long) {
    viewModelScope.launch {
      repository.deleteCrossSubsidy(id)
      _snackbarMessage.value = "Catatan subsidi silang dihapus"
    }
  }

  fun updateBusinessConfig(config: BusinessConfigEntity) {
    viewModelScope.launch {
      val ok = repository.saveBusinessConfig(config)
      _snackbarMessage.value = if (ok) {
        "Pengaturan ${BusinessType.fromId(config.businessId).shortName} disimpan"
      } else {
        "Total persentase wajib tepat 100%"
      }
    }
  }

  fun saveDebt(
    id: Long?,
    name: String,
    initialAmount: Long,
    scope: DebtScope,
    notes: String,
  ) {
    viewModelScope.launch {
      repository.saveDebt(id, name, initialAmount, scope, notes)
      _snackbarMessage.value = if (id == null) "Hutang baru ditambahkan" else "Data hutang diperbarui"
    }
  }

  fun deleteDebt(id: Long) {
    viewModelScope.launch {
      repository.deleteDebt(id)
      _snackbarMessage.value = "Catatan hutang dihapus"
    }
  }

  fun clearSampleData() {
    viewModelScope.launch {
      repository.clearSampleData()
      refreshSampleFlag()
      _snackbarMessage.value = "Data contoh awal berhasil dihapus"
    }
  }

  fun resetAllData() {
    viewModelScope.launch {
      repository.resetAllData()
      refreshSampleFlag()
      _snackbarMessage.value = "Semua data telah direset ke nol"
    }
  }

  suspend fun buildBackupJson(): String = repository.exportBackupJson()

  suspend fun buildReportCsv(): String = repository.exportTransactionsCsv()

  fun validateBackupJson(json: String): Result<com.example.data.local.BackupPayload> {
    return runCatching { com.example.data.local.BackupAndExportManager.fromJson(json) }
  }

  fun restoreBackup(payload: com.example.data.local.BackupPayload) {
    viewModelScope.launch {
      repository.restoreFromBackup(payload)
      refreshSampleFlag()
      _snackbarMessage.value = "Backup berhasil dipulihkan (${payload.transactions.size} transaksi)"
    }
  }

  fun showMessage(message: String) {
    _snackbarMessage.value = message
  }

  class Factory(private val repository: KasirRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return KasirViewModel(repository) as T
    }
  }
}
