package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CrossSubsidyEntity
import com.example.data.local.DateUtilsId
import com.example.data.local.FinanceCalculator
import com.example.data.local.PocketUsageEntity
import com.example.data.local.RupiahFormatter
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.HistoryFilter
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import com.example.ui.KasirUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.PocketSummaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftDivider
import com.example.ui.components.businessIcon
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.SemanticDanger
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticSuccessBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.businessPalette
import com.example.ui.theme.pocketPalette

private sealed interface BusinessActivityItem {
  val dateMillis: Long
  val createdAt: Long
  val sortKey: String

  data class Tx(val entity: TransactionEntity) : BusinessActivityItem {
    override val dateMillis: Long get() = entity.dateMillis
    override val createdAt: Long get() = entity.createdAt
    override val sortKey: String get() = "tx_${entity.id}"
  }

  data class Usage(val entity: PocketUsageEntity) : BusinessActivityItem {
    override val dateMillis: Long get() = entity.dateMillis
    override val createdAt: Long get() = entity.createdAt
    override val sortKey: String get() = "usage_${entity.id}"
  }

  data class Subsidy(val entity: CrossSubsidyEntity, val isIncoming: Boolean) : BusinessActivityItem {
    override val dateMillis: Long get() = entity.dateMillis
    override val createdAt: Long get() = entity.createdAt
    override val sortKey: String get() = "sub_${entity.id}_$isIncoming"
  }
}

@Composable
fun BusinessScreen(
  business: BusinessType,
  uiState: KasirUiState,
  onOpenSettings: () -> Unit,
  onOpenPocketUsage: (PocketType) -> Unit,
  onEditTransaction: (TransactionEntity) -> Unit,
  onDeleteTransaction: (Long) -> Unit,
  onDeletePocketUsage: (Long) -> Unit,
) {
  val palette = businessPalette(business)
  val bizState = uiState.businessStates[business]
  val config = bizState?.config ?: FinanceCalculator.defaultConfig(business)

  var selectedFilter by remember { mutableStateOf(HistoryFilter.MONTH) }
  var deletingTx by remember { mutableStateOf<TransactionEntity?>(null) }
  var deletingUsage by remember { mutableStateOf<PocketUsageEntity?>(null) }
  var inspectingTx by remember { mutableStateOf<TransactionEntity?>(null) }

  val now = System.currentTimeMillis()
  val report = remember(uiState.transactions, business, selectedFilter) {
    FinanceCalculator.computePeriodReport(business, selectedFilter, uiState.transactions, now)
  }

  val activityItems = remember(uiState.transactions, uiState.pocketUsages, uiState.crossSubsidies, business, selectedFilter) {
    val txItems = uiState.transactions
      .filter { it.businessId == business.id && DateUtilsId.matchesFilter(it.dateMillis, selectedFilter, now) }
      .map { BusinessActivityItem.Tx(it) }

    val usageItems = uiState.pocketUsages
      .filter { it.businessId == business.id && DateUtilsId.matchesFilter(it.dateMillis, selectedFilter, now) }
      .map { BusinessActivityItem.Usage(it) }

    val subsidyItems = uiState.crossSubsidies
      .filter {
        (it.fromBusinessId == business.id || it.toBusinessId == business.id) &&
          DateUtilsId.matchesFilter(it.dateMillis, selectedFilter, now)
      }
      .map {
        BusinessActivityItem.Subsidy(it, isIncoming = it.toBusinessId == business.id)
      }

    (txItems + usageItems + subsidyItems)
      .sortedWith(compareByDescending<BusinessActivityItem> { it.dateMillis }.thenByDescending { it.createdAt })
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Business Hero Card (Kas Usaha Saat Ini + Settings)
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(
            Brush.linearGradient(colors = listOf(palette.primary, palette.primaryDeep))
          ),
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = size.height * 0.6f,
            center = Offset(size.width * 0.90f, size.height * 0.15f),
          )
        }

        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = businessIcon(business),
                  contentDescription = business.displayName,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = business.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = onOpenSettings,
              modifier = Modifier.testTag("business_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Pengaturan Usaha",
                tint = Color.White,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Kas Usaha Saat Ini",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = RupiahFormatter.format(bizState?.kasUsaha ?: 0L),
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Modal Awal: ${RupiahFormatter.formatCompact(config.initialCapital)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
              )
              Text(
                text = "Modal Kembali: ${RupiahFormatter.formatCompact(bizState?.totalModalPokok ?: 0L)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
              )
            }
          }
        }
      }
    }

    // 2. Saldo 4 Kantong + Tombol Catat Pemakaian Kantong
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Saldo 4 Kantong",
          subtitle = "Ketuk kantong untuk catat pemakaian",
          actionLabel = "+ Pemakaian",
          onActionClick = { onOpenPocketUsage(PocketType.OPERASIONAL) },
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PocketSummaryCard(
            pocket = PocketType.MODAL,
            balance = bizState?.saldoModal ?: 0L,
            percentLabel = "${config.pctModal}%",
            modifier = Modifier.weight(1f),
            onClick = { onOpenPocketUsage(PocketType.MODAL) },
          )
          PocketSummaryCard(
            pocket = PocketType.HUTANG,
            balance = bizState?.saldoHutang ?: 0L,
            percentLabel = "${config.pctHutang}%",
            modifier = Modifier.weight(1f),
            onClick = { onOpenPocketUsage(PocketType.HUTANG) },
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PocketSummaryCard(
            pocket = PocketType.OPERASIONAL,
            balance = bizState?.saldoOperasional ?: 0L,
            percentLabel = "${config.pctOperasional}%",
            modifier = Modifier.weight(1f),
            onClick = { onOpenPocketUsage(PocketType.OPERASIONAL) },
          )
          PocketSummaryCard(
            pocket = PocketType.GAJI,
            balance = bizState?.saldoGaji ?: 0L,
            percentLabel = "${config.pctGaji}%",
            modifier = Modifier.weight(1f),
            onClick = { onOpenPocketUsage(PocketType.GAJI) },
          )
        }
      }
    }

    // 3. Filter Periode (Hari Ini, Minggu Ini, Bulan Ini, Semua)
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HistoryFilter.entries.forEach { filter ->
          val selected = filter == selectedFilter
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(22.dp))
              .clickable { selectedFilter = filter }
              .testTag("filter_${filter.name.lowercase()}"),
            color = if (selected) palette.primary else Color.White,
            shape = RoundedCornerShape(22.dp),
            border = if (selected) null else BorderStroke(1.dp, OutlineHairline),
          ) {
            Text(
              text = filter.label,
              style = MaterialTheme.typography.labelLarge,
              color = if (selected) Color.White else SlateMuted,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
        }
      }
    }

    // 4. Ringkasan Laporan Usaha
    item {
      Surface(
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, OutlineHairline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Laporan (${selectedFilter.label})",
              style = MaterialTheme.typography.titleMedium,
              color = SlateInk,
            )
            Surface(
              color = palette.container,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "${report.transactionCount} transaksi",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = palette.onContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ReportMetricBox(
              label = "Omzet",
              value = RupiahFormatter.formatCompact(report.omzet),
              valueColor = SlateInk,
              modifier = Modifier.weight(1f),
            )
            ReportMetricBox(
              label = "Total Modal",
              value = RupiahFormatter.formatCompact(report.totalModalPokok),
              valueColor = SlateMuted,
              modifier = Modifier.weight(1f),
            )
            ReportMetricBox(
              label = "Laba Bersih",
              value = RupiahFormatter.formatCompact(report.labaBersih),
              valueColor = SemanticSuccess,
              modifier = Modifier.weight(1f),
            )
          }

          SoftDivider()

          Text(
            text = "Total Alokasi ke 4 Kantong:",
            style = MaterialTheme.typography.labelMedium,
            color = SlateMuted,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            MiniAllocText("Modal", report.allocModal, PocketType.MODAL)
            MiniAllocText("Hutang", report.allocHutang, PocketType.HUTANG)
            MiniAllocText("Ops", report.allocOperasional, PocketType.OPERASIONAL)
            MiniAllocText("Gaji", report.allocGaji, PocketType.GAJI)
          }
        }
      }
    }

    // 5. Riwayat Transaksi & Aktivitas
    item {
      SectionHeader(
        title = "Riwayat Transaksi & Aktivitas",
        subtitle = "Ketuk transaksi untuk lihat pecahan labanya",
      )
    }

    if (activityItems.isEmpty()) {
      item {
        Surface(
          color = Color.White,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, OutlineHairline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Filled.ReceiptLong,
              contentDescription = null,
              tint = SlateMuted,
              modifier = Modifier.size(40.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Belum ada aktivitas pada periode ${selectedFilter.label}",
              style = MaterialTheme.typography.titleSmall,
              color = SlateInk,
            )
            Text(
              text = "Tekan tombol + Transaksi di bawah untuk mulai mencatat.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateMuted,
            )
          }
        }
      }
    } else {
      items(activityItems, key = { it.sortKey }) { item ->
        when (item) {
          is BusinessActivityItem.Tx -> {
            TransactionHistoryCard(
              tx = item.entity,
              accentColor = palette.primary,
              onClick = { inspectingTx = item.entity },
              onEdit = { onEditTransaction(item.entity) },
              onDelete = { deletingTx = item.entity },
            )
          }

          is BusinessActivityItem.Usage -> {
            PocketUsageHistoryCard(
              usage = item.entity,
              onDelete = { deletingUsage = item.entity },
            )
          }

          is BusinessActivityItem.Subsidy -> {
            SubsidyHistoryCard(
              subsidy = item.entity,
              isIncoming = item.isIncoming,
            )
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(80.dp)) }
  }

  inspectingTx?.let { tx ->
    AlertDialog(
      onDismissRequest = { inspectingTx = null },
      title = {
        Column {
          Text(tx.itemName, style = MaterialTheme.typography.titleLarge)
          Text(
            "${DateUtilsId.formatDateShort(tx.dateMillis)} • ${PaymentMethod.fromId(tx.paymentMethod).label}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Omzet: ${RupiahFormatter.format(tx.totalRevenue)}", style = MaterialTheme.typography.bodyMedium)
          Text("Modal Pokok: ${RupiahFormatter.format(tx.totalCost)}", style = MaterialTheme.typography.bodyMedium)
          Text(
            "Laba Bersih: ${RupiahFormatter.format(tx.profit)}",
            style = MaterialTheme.typography.titleMedium,
            color = SemanticSuccess,
          )
          SoftDivider()
          Text("Snapshot Bagi Hasil Saat Transaksi:", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
          Text("• Modal Usaha (${tx.pctModal}%): ${RupiahFormatter.format(tx.allocModal)}")
          Text("• Pembayaran Hutang (${tx.pctHutang}%): ${RupiahFormatter.format(tx.allocHutang)}")
          Text("• Operasional Toko (${tx.pctOperasional}%): ${RupiahFormatter.format(tx.allocOperasional)}")
          Text("• Gaji Owner (${tx.pctGaji}%): ${RupiahFormatter.format(tx.allocGaji)}")
        }
      },
      confirmButton = {
        Button(onClick = { inspectingTx = null }, modifier = Modifier.height(48.dp)) {
          Text("Tutup")
        }
      },
    )
  }

  deletingTx?.let { tx ->
    ConfirmActionDialog(
      title = "Hapus Transaksi?",
      message = "Menghapus transaksi \"${tx.itemName}\" akan otomatis mengurangi kembali saldo 4 kantong dan Kas Usaha.",
      confirmLabel = "Hapus",
      onConfirm = {
        onDeleteTransaction(tx.id)
        deletingTx = null
      },
      onDismiss = { deletingTx = null },
    )
  }

  deletingUsage?.let { usage ->
    ConfirmActionDialog(
      title = "Hapus Pemakaian Kantong?",
      message = "Menghapus catatan \"${usage.description}\" akan mengembalikan saldo kantong sebesar ${RupiahFormatter.format(usage.amount)}.",
      confirmLabel = "Hapus",
      onConfirm = {
        onDeletePocketUsage(usage.id)
        deletingUsage = null
      },
      onDismiss = { deletingUsage = null },
    )
  }
}

@Composable
private fun ReportMetricBox(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun MiniAllocText(
  label: String,
  amount: Long,
  pocket: PocketType,
) {
  val pal = pocketPalette(pocket)
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
    Text(
      text = RupiahFormatter.formatCompact(amount),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = pal.accent,
    )
  }
}

@Composable
private fun TransactionHistoryCard(
  tx: TransactionEntity,
  accentColor: Color,
  onClick: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val method = PaymentMethod.fromId(tx.paymentMethod)
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() },
    color = Color.White,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, OutlineHairline),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              color = accentColor.copy(alpha = 0.12f),
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = method.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
            Text(
              text = DateUtilsId.formatDateShort(tx.dateMillis),
              style = MaterialTheme.typography.labelSmall,
              color = SlateMuted,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = if (tx.quantity > 1) "${tx.itemName} (${tx.quantity} pcs)" else tx.itemName,
            style = MaterialTheme.typography.titleSmall,
            color = SlateInk,
          )
          if (tx.customerName.isNotBlank()) {
            Text(
              text = "Customer: ${tx.customerName}",
              style = MaterialTheme.typography.bodySmall,
              color = SlateMuted,
            )
          }
          if (tx.notes.isNotBlank()) {
            Text(
              text = tx.notes,
              style = MaterialTheme.typography.bodySmall,
              color = SlateMuted,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Row {
          IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_tx_${tx.id}")) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit transaksi",
              tint = SlateMuted,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_tx_${tx.id}")) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = "Hapus transaksi",
              tint = SemanticDanger,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      SoftDivider()

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text("Omzet", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
          Text(RupiahFormatter.format(tx.totalRevenue), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Column {
          Text("Modal", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
          Text(RupiahFormatter.format(tx.totalCost), style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
        }
        Column(horizontalAlignment = Alignment.End) {
          Text("Laba", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
          Text(
            text = RupiahFormatter.format(tx.profit),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (tx.profit >= 0L) SemanticSuccess else SemanticDanger,
          )
        }
      }
    }
  }
}

@Composable
private fun PocketUsageHistoryCard(
  usage: PocketUsageEntity,
  onDelete: () -> Unit,
) {
  val pocket = PocketType.fromId(usage.pocketType)
  val pal = pocketPalette(pocket)
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, OutlineHairline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(pal.bg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.AccountBalanceWallet,
          contentDescription = pocket.label,
          tint = pal.accent,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Pakai ${pocket.label}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = pal.accent,
        )
        Text(
          text = usage.description,
          style = MaterialTheme.typography.titleSmall,
          color = SlateInk,
        )
        Text(
          text = DateUtilsId.formatDateShort(usage.dateMillis),
          style = MaterialTheme.typography.labelSmall,
          color = SlateMuted,
        )
      }
      Text(
        text = "- ${RupiahFormatter.format(usage.amount)}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = SemanticDanger,
      )
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Filled.Delete,
          contentDescription = "Hapus pemakaian kantong",
          tint = SlateMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun SubsidyHistoryCard(
  subsidy: CrossSubsidyEntity,
  isIncoming: Boolean,
) {
  val otherBiz = BusinessType.fromId(if (isIncoming) subsidy.fromBusinessId else subsidy.toBusinessId)
  Surface(
    color = if (isIncoming) SemanticSuccessBg.copy(alpha = 0.5f) else Color.White,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, OutlineHairline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.SwapHoriz,
          contentDescription = "Subsidi Silang",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isIncoming) "Subsidi Masuk dari ${otherBiz.shortName}" else "Subsidi Keluar ke ${otherBiz.shortName}",
          style = MaterialTheme.typography.titleSmall,
          color = SlateInk,
        )
        Text(
          text = "${DateUtilsId.formatDateShort(subsidy.dateMillis)} • ${subsidy.description}",
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
        Text(
          text = "Transfer kas (bukan laba/pengeluaran)",
          style = MaterialTheme.typography.labelSmall,
          color = SlateMuted,
        )
      }
      Text(
        text = "${if (isIncoming) "+" else "-"} ${RupiahFormatter.format(subsidy.amount)}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = if (isIncoming) SemanticSuccess else SlateInk,
      )
    }
  }
}
