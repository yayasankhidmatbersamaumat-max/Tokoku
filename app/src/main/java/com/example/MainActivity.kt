package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.BackupAndExportManager
import com.example.data.local.BackupPayload
import com.example.data.local.FinanceCalculator
import com.example.data.local.KasirDatabase
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.PocketType
import com.example.data.repository.KasirRepository
import com.example.ui.KasirViewModel
import com.example.ui.components.AppSettingsSheet
import com.example.ui.components.BusinessSettingsSheet
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.CrossSubsidySheet
import com.example.ui.components.PocketUsageSheet
import com.example.ui.components.ProfitSplitResultDialog
import com.example.ui.components.QuickBusinessPickerDialog
import com.example.ui.components.TransactionFormSheet
import com.example.ui.screens.BusinessScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DebtScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.theme.DashboardContainer
import com.example.ui.theme.DashboardPrimary
import com.example.ui.theme.Kasir3UsahaTheme
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.businessPalette

private enum class MainTab(
  val label: String,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
  val business: BusinessType? = null,
) {
  DASHBOARD("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, null),
  PRINTING("Printing", Icons.Filled.Print, Icons.Outlined.Print, BusinessType.PRINTING),
  ASYIFA("Asyifa", Icons.Filled.Storefront, Icons.Outlined.Storefront, BusinessType.ASYIFA),
  BUKU_AGEN("Buku Agen", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz, BusinessType.BUKU_AGEN),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = KasirDatabase.getInstance(applicationContext)
    val repository = KasirRepository(database.kasirDao())

    setContent {
      Kasir3UsahaTheme {
        val viewModel: KasirViewModel = viewModel(factory = KasirViewModel.Factory(repository))
        KasirAppRoot(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun KasirAppRoot(viewModel: KasirViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val lastSavedTx by viewModel.lastSavedTransaction.collectAsStateWithLifecycle()
  val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(snackbarMsg) {
    snackbarMsg?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }
  var showDebtScreen by remember { mutableStateOf(false) }

  // Modals state
  var showQuickBusinessPicker by remember { mutableStateOf(false) }
  var txFormBusiness by remember { mutableStateOf<BusinessType?>(null) }
  var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
  var showCrossSubsidySheet by remember { mutableStateOf(false) }
  var settingsBusiness by remember { mutableStateOf<BusinessType?>(null) }
  var showAppSettingsSheet by remember { mutableStateOf(false) }
  var pendingRestorePayload by remember { mutableStateOf<BackupPayload?>(null) }

  var pocketUsageRequest by remember {
    mutableStateOf<Triple<BusinessType, PocketType, Long?>?>(null)
  }
  var lockPocketUsageBusiness by remember { mutableStateOf(false) }

  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  val exportBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null) {
      coroutineScope.launch {
        runCatching {
          val json = viewModel.buildBackupJson()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
              stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Gagal membuka file tujuan")
          }
        }.onSuccess {
          viewModel.showMessage("Backup JSON berhasil disimpan")
        }.onFailure { err ->
          viewModel.showMessage("Gagal export backup: ${err.message ?: "Terjadi kesalahan"}")
        }
      }
    }
  }

  val importBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      coroutineScope.launch {
        val textResult = runCatching {
          withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
              stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Gagal membaca file")
          }
        }
        textResult.onSuccess { rawJson ->
          viewModel.validateBackupJson(rawJson)
            .onSuccess { payload -> pendingRestorePayload = payload }
            .onFailure { err ->
              viewModel.showMessage(err.message ?: "File backup tidak valid")
            }
        }.onFailure { err ->
          viewModel.showMessage("Gagal membaca file: ${err.message ?: "Terjadi kesalahan"}")
        }
      }
    }
  }

  val exportCsvLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri ->
    if (uri != null) {
      coroutineScope.launch {
        runCatching {
          val csv = viewModel.buildReportCsv()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
              stream.write(csv.toByteArray(Charsets.UTF_8))
            } ?: error("Gagal membuka file tujuan")
          }
        }.onSuccess {
          viewModel.showMessage("Laporan CSV berhasil diekspor")
        }.onFailure { err ->
          viewModel.showMessage("Gagal export CSV: ${err.message ?: "Terjadi kesalahan"}")
        }
      }
    }
  }

  val triggerExportBackup = {
    exportBackupLauncher.launch(BackupAndExportManager.generateBackupFileName())
  }
  val triggerImportBackup = {
    importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
  }
  val triggerExportCsv = {
    exportCsvLauncher.launch(BackupAndExportManager.generateCsvFileName())
  }

  if (!uiState.isLoaded) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  if (showDebtScreen) {
    DebtScreen(
      debts = uiState.debts,
      onBack = { showDebtScreen = false },
      onSaveDebt = { id, name, amount, scope, notes ->
        viewModel.saveDebt(id, name, amount, scope, notes)
      },
      onDeleteDebt = { viewModel.deleteDebt(it) },
      onPayDebtFromPocket = { targetBiz, debtId ->
        lockPocketUsageBusiness = false
        pocketUsageRequest = Triple(targetBiz, PocketType.HUTANG, debtId)
      },
    )
  } else {
    Scaffold(
      containerColor = SurfaceCanvas,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        NavigationBar(
          containerColor = Color.White,
        ) {
          MainTab.entries.forEach { tab ->
            val selected = tab == currentTab
            val activeColor = tab.business?.let { businessPalette(it).primary } ?: DashboardPrimary
            val indicatorColor = tab.business?.let { businessPalette(it).container } ?: DashboardContainer

            NavigationBarItem(
              selected = selected,
              onClick = { currentTab = tab },
              icon = {
                Icon(
                  imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                  contentDescription = tab.label,
                )
              },
              label = {
                Text(
                  text = tab.label,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = activeColor,
                selectedTextColor = activeColor,
                indicatorColor = indicatorColor,
                unselectedIconColor = SlateMuted,
                unselectedTextColor = SlateMuted,
              ),
              modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
            )
          }
        }
      },
      floatingActionButton = {
        val activeBusiness = currentTab.business
        if (activeBusiness != null) {
          val pal = businessPalette(activeBusiness)
          ExtendedFloatingActionButton(
            onClick = {
              editingTx = null
              txFormBusiness = activeBusiness
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Transaksi", fontWeight = FontWeight.Bold) },
            containerColor = pal.primary,
            contentColor = Color.White,
            modifier = Modifier.testTag("fab_add_tx"),
          )
        }
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        when (currentTab) {
          MainTab.DASHBOARD -> {
            DashboardScreen(
              uiState = uiState,
              onNavigateToBusiness = { biz ->
                currentTab = when (biz) {
                  BusinessType.PRINTING -> MainTab.PRINTING
                  BusinessType.ASYIFA -> MainTab.ASYIFA
                  BusinessType.BUKU_AGEN -> MainTab.BUKU_AGEN
                }
              },
              onOpenQuickAddTx = { showQuickBusinessPicker = true },
              onOpenCrossSubsidy = { showCrossSubsidySheet = true },
              onOpenPocketUsage = {
                lockPocketUsageBusiness = false
                pocketUsageRequest = Triple(BusinessType.PRINTING, PocketType.OPERASIONAL, null)
              },
              onOpenDebtScreen = { showDebtScreen = true },
              onDeleteCrossSubsidy = { viewModel.deleteCrossSubsidy(it) },
              onOpenAppSettings = { showAppSettingsSheet = true },
              onExportBackup = triggerExportBackup,
              onImportBackup = triggerImportBackup,
              onExportCsv = triggerExportCsv,
              onClearSampleData = { viewModel.clearSampleData() },
              onResetAllData = { viewModel.resetAllData() },
            )
          }

          MainTab.PRINTING,
          MainTab.ASYIFA,
          MainTab.BUKU_AGEN -> {
            val biz = currentTab.business!!
            BusinessScreen(
              business = biz,
              uiState = uiState,
              onOpenSettings = { settingsBusiness = biz },
              onOpenPocketUsage = { pocket ->
                lockPocketUsageBusiness = true
                pocketUsageRequest = Triple(biz, pocket, null)
              },
              onEditTransaction = { tx ->
                editingTx = tx
                txFormBusiness = biz
              },
              onDeleteTransaction = { viewModel.deleteTransaction(it) },
              onDeletePocketUsage = { viewModel.deletePocketUsage(it) },
            )
          }
        }
      }
    }
  }

  // Modal Dialogs & Bottom Sheets
  if (showQuickBusinessPicker) {
    QuickBusinessPickerDialog(
      onSelectBusiness = { biz ->
        showQuickBusinessPicker = false
        editingTx = null
        txFormBusiness = biz
      },
      onDismiss = { showQuickBusinessPicker = false },
    )
  }

  txFormBusiness?.let { biz ->
    val cfg = uiState.businessStates[biz]?.config ?: FinanceCalculator.defaultConfig(biz)
    TransactionFormSheet(
      business = biz,
      config = cfg,
      editingTransaction = editingTx,
      onSaveNew = { date, item, cust, qty, uCost, uSell, aType, nom, tCost, tRev, profit, method, notes ->
        viewModel.addTransaction(
          business = biz,
          dateMillis = date,
          itemName = item,
          customerName = cust,
          quantity = qty,
          unitCost = uCost,
          unitSellPrice = uSell,
          agenType = aType,
          nominalAmount = nom,
          totalCost = tCost,
          totalRevenue = tRev,
          profit = profit,
          paymentMethod = method,
          notes = notes,
        )
      },
      onUpdateExisting = { existing, date, item, cust, qty, uCost, uSell, aType, nom, tCost, tRev, profit, method, notes ->
        viewModel.updateTransaction(
          existing = existing,
          dateMillis = date,
          itemName = item,
          customerName = cust,
          quantity = qty,
          unitCost = uCost,
          unitSellPrice = uSell,
          agenType = aType,
          nominalAmount = nom,
          totalCost = tCost,
          totalRevenue = tRev,
          profit = profit,
          paymentMethod = method,
          notes = notes,
        )
      },
      onDismiss = {
        txFormBusiness = null
        editingTx = null
      },
    )
  }

  pocketUsageRequest?.let { (biz, pocket, debtId) ->
    PocketUsageSheet(
      initialBusiness = biz,
      lockBusiness = lockPocketUsageBusiness,
      initialPocket = pocket,
      initialDebtId = debtId,
      businessStates = uiState.businessStates,
      debts = uiState.debts,
      onSave = { selectedBiz, selectedPocket, date, amount, desc, selectedDebtId ->
        viewModel.recordPocketUsage(selectedBiz, selectedPocket, date, amount, desc, selectedDebtId)
      },
      onDismiss = { pocketUsageRequest = null },
    )
  }

  if (showCrossSubsidySheet) {
    CrossSubsidySheet(
      businessStates = uiState.businessStates,
      onSave = { from, to, date, amount, desc ->
        viewModel.recordCrossSubsidy(from, to, date, amount, desc)
      },
      onDismiss = { showCrossSubsidySheet = false },
    )
  }

  settingsBusiness?.let { biz ->
    val cfg = uiState.businessStates[biz]?.config ?: FinanceCalculator.defaultConfig(biz)
    BusinessSettingsSheet(
      business = biz,
      currentConfig = cfg,
      onSave = { newCfg -> viewModel.updateBusinessConfig(newCfg) },
      onDismiss = { settingsBusiness = null },
    )
  }

  lastSavedTx?.let { tx ->
    ProfitSplitResultDialog(
      transaction = tx,
      onDismiss = { viewModel.clearLastSavedTransaction() },
    )
  }

  if (showAppSettingsSheet) {
    AppSettingsSheet(
      hasSampleData = uiState.hasSampleData,
      transactionCount = uiState.transactions.size,
      onExportBackup = triggerExportBackup,
      onImportBackup = triggerImportBackup,
      onExportCsv = triggerExportCsv,
      onClearSampleData = { viewModel.clearSampleData() },
      onResetAllData = { viewModel.resetAllData() },
      onDismiss = { showAppSettingsSheet = false },
    )
  }

  pendingRestorePayload?.let { payload ->
    ConfirmActionDialog(
      title = "Timpa Data Saat Ini?",
      message = "File backup berisi ${payload.transactions.size} transaksi, ${payload.pocketUsages.size} pemakaian kantong, ${payload.crossSubsidies.size} subsidi silang, dan ${payload.debts.size} catatan hutang. Data saat ini akan diganti sepenuhnya.",
      confirmLabel = "Ya, Pulihkan",
      isDestructive = true,
      onConfirm = {
        viewModel.restoreBackup(payload)
        pendingRestorePayload = null
      },
      onDismiss = { pendingRestorePayload = null },
    )
  }
}
