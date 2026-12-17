package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditScore
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CrossSubsidyEntity
import com.example.data.local.DateUtilsId
import com.example.data.local.RupiahFormatter
import com.example.data.model.BusinessType
import com.example.data.model.PocketType
import com.example.ui.KasirUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.PocketSummaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftDivider
import com.example.ui.components.businessIcon
import com.example.ui.theme.DashboardPrimary
import com.example.ui.theme.DashboardPrimaryDark
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.SemanticDanger
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning
import com.example.ui.theme.SemanticWarningBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.businessPalette

@Composable
fun DashboardScreen(
  uiState: KasirUiState,
  onNavigateToBusiness: (BusinessType) -> Unit,
  onOpenQuickAddTx: () -> Unit,
  onOpenCrossSubsidy: () -> Unit,
  onOpenPocketUsage: () -> Unit,
  onOpenDebtScreen: () -> Unit,
  onDeleteCrossSubsidy: (Long) -> Unit,
  onOpenAppSettings: () -> Unit,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
  onExportCsv: () -> Unit,
  onClearSampleData: () -> Unit,
  onResetAllData: () -> Unit,
) {
  var chartModeMonth by remember { mutableStateOf(true) }
  var showClearSampleConfirm by remember { mutableStateOf(false) }
  var showResetAllConfirm by remember { mutableStateOf(false) }
  var deletingSubsidy by remember { mutableStateOf<CrossSubsidyEntity?>(null) }

  val dashboard = uiState.dashboard

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Kasir 3 Usaha",
            style = MaterialTheme.typography.headlineMedium,
            color = SlateInk,
          )
          Text(
            text = DateUtilsId.formatDateFull(System.currentTimeMillis()),
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (uiState.hasSampleData) {
            Surface(
              color = SemanticWarningBg,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { showClearSampleConfirm = true },
            ) {
              Text(
                text = "Data Contoh",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SemanticWarning,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
          IconButton(
            onClick = onOpenAppSettings,
            modifier = Modifier.testTag("dashboard_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Settings,
              contentDescription = "Pengaturan & Backup",
              tint = SlateInk,
            )
          }
        }
      }
    }

    // 2. Hero Card: Total Kas Gabungan + Total Laba Hari Ini & Bulan Ini
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(DashboardPrimary, DashboardPrimaryDark)
            )
          ),
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = size.height * 0.65f,
            center = Offset(size.width * 0.92f, size.height * 0.12f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.04f),
            radius = size.height * 0.45f,
            center = Offset(size.width * 0.10f, size.height * 0.95f),
          )
        }

        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = "Total Kas Gabungan (3 Usaha)",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = RupiahFormatter.format(dashboard.totalKasGabungan),
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              color = Color.White.copy(alpha = 0.14f),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "Laba Hari Ini",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = RupiahFormatter.format(dashboard.totalLabaHariIni),
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Surface(
              color = Color.White.copy(alpha = 0.14f),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "Laba Bulan Ini",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = RupiahFormatter.format(dashboard.totalLabaBulanIni),
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    // 3. Quick Action Buttons (Tombol Cepat)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        QuickActionTile(
          label = "Tambah\nTransaksi",
          icon = Icons.Filled.Add,
          tint = BusinessType.PRINTING.let { businessPalette(it).primary },
          bg = BusinessType.PRINTING.let { businessPalette(it).container },
          onClick = onOpenQuickAddTx,
          modifier = Modifier
            .weight(1f)
            .testTag("quick_add_tx_button"),
        )
        QuickActionTile(
          label = "Subsidi\nSilang",
          icon = Icons.Filled.SwapHoriz,
          tint = BusinessType.BUKU_AGEN.let { businessPalette(it).primary },
          bg = BusinessType.BUKU_AGEN.let { businessPalette(it).container },
          onClick = onOpenCrossSubsidy,
          modifier = Modifier
            .weight(1f)
            .testTag("quick_subsidy_button"),
        )
        QuickActionTile(
          label = "Pemakaian\nKantong",
          icon = Icons.Filled.AccountBalanceWallet,
          tint = BusinessType.ASYIFA.let { businessPalette(it).primary },
          bg = BusinessType.ASYIFA.let { businessPalette(it).container },
          onClick = onOpenPocketUsage,
          modifier = Modifier
            .weight(1f)
            .testTag("quick_usage_button"),
        )
      }
    }

    // 4. Laba per Usaha (Hari Ini & Bulan Ini) + Kas per Usaha
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Ringkasan 3 Usaha",
          subtitle = "Ketuk kartu usaha untuk buka kasir & riwayat",
        )
        BusinessType.entries.forEach { type ->
          val state = uiState.businessStates[type]
          val palette = businessPalette(type)
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable { onNavigateToBusiness(type) }
              .testTag("dashboard_biz_card_${type.id.lowercase()}"),
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, OutlineHairline),
            shadowElevation = 1.dp,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(palette.container),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = businessIcon(type),
                  contentDescription = type.displayName,
                  tint = palette.primary,
                  modifier = Modifier.size(24.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = type.displayName,
                  style = MaterialTheme.typography.titleSmall,
                  color = SlateInk,
                )
                Text(
                  text = "Kas: ${RupiahFormatter.format(state?.kasUsaha ?: 0L)}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                  color = palette.primary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Text(
                    text = "Hari ini: ${RupiahFormatter.formatCompact(state?.labaHariIni ?: 0L)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                  )
                  Text(
                    text = "Bulan ini: ${RupiahFormatter.formatCompact(state?.labaBulanIni ?: 0L)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SemanticSuccess,
                  )
                }
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Buka ${type.shortName}",
                tint = SlateMuted,
              )
            }
          }
        }
      }
    }

    // 5. Grafik Sederhana Perbandingan Laba 3 Usaha
    item {
      Surface(
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, OutlineHairline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Perbandingan Laba",
              style = MaterialTheme.typography.titleMedium,
              color = SlateInk,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              ChartPeriodPill(
                label = "Hari Ini",
                selected = !chartModeMonth,
                onClick = { chartModeMonth = false },
              )
              ChartPeriodPill(
                label = "Bulan Ini",
                selected = chartModeMonth,
                onClick = { chartModeMonth = true },
              )
            }
          }

          val values = BusinessType.entries.map { type ->
            val st = uiState.businessStates[type]
            val amt = if (chartModeMonth) (st?.labaBulanIni ?: 0L) else (st?.labaHariIni ?: 0L)
            Triple(type, amt.coerceAtLeast(0L), businessPalette(type).primary)
          }
          val maxVal = values.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            values.forEach { (type, amount, color) ->
              val fraction = if (amount <= 0L) 0f else (amount.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = type.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = SlateInk,
                  )
                  Text(
                    text = RupiahFormatter.format(amount),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = color,
                  )
                }
                Canvas(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp),
                ) {
                  drawRoundRect(
                    color = color.copy(alpha = 0.14f),
                    size = size,
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                  )
                  if (fraction > 0f) {
                    drawRoundRect(
                      color = color,
                      size = Size(width = size.width * fraction, height = size.height),
                      cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 6. Saldo 4 Kantong Gabungan
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Saldo 4 Kantong Gabungan",
          subtitle = "Total alokasi dikurangi pemakaian dari semua usaha",
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PocketSummaryCard(
            pocket = PocketType.MODAL,
            balance = dashboard.totalSaldoModal,
            modifier = Modifier.weight(1f),
          )
          PocketSummaryCard(
            pocket = PocketType.HUTANG,
            balance = dashboard.totalSaldoHutang,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PocketSummaryCard(
            pocket = PocketType.OPERASIONAL,
            balance = dashboard.totalSaldoOperasional,
            modifier = Modifier.weight(1f),
          )
          PocketSummaryCard(
            pocket = PocketType.GAJI,
            balance = dashboard.totalSaldoGaji,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 7. Total Sisa Hutang & Shortcut Menu Hutang
    item {
      val activeCount = uiState.debts.count { !it.isPaidOff }
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .clickable { onOpenDebtScreen() }
          .testTag("open_debt_menu_card"),
        color = SemanticWarningBg,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SemanticWarning.copy(alpha = 0.3f)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(SemanticWarning.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.CreditScore,
              contentDescription = "Hutang",
              tint = SemanticWarning,
              modifier = Modifier.size(24.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Total Sisa Hutang ($activeCount aktif)",
              style = MaterialTheme.typography.labelMedium,
              color = SemanticWarning,
            )
            Text(
              text = RupiahFormatter.format(dashboard.totalSisaHutang),
              style = MaterialTheme.typography.headlineSmall,
              color = SlateInk,
            )
          }
          Button(
            onClick = onOpenDebtScreen,
            colors = ButtonDefaults.buttonColors(containerColor = SemanticWarning),
            modifier = Modifier.height(48.dp),
          ) {
            Text("Kelola")
          }
        }
      }
    }

    // 8. Riwayat Subsidi Silang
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
          SectionHeader(
            title = "Riwayat Subsidi Silang",
            subtitle = "Transfer kas antar usaha",
            actionLabel = "+ Transfer",
            onActionClick = onOpenCrossSubsidy,
          )
          if (uiState.crossSubsidies.isEmpty()) {
            Text(
              text = "Belum ada transfer subsidi silang antar usaha.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateMuted,
              modifier = Modifier.padding(vertical = 8.dp),
            )
          } else {
            uiState.crossSubsidies.take(8).forEachIndexed { idx, sub ->
              if (idx > 0) SoftDivider()
              val from = BusinessType.fromId(sub.fromBusinessId)
              val to = BusinessType.fromId(sub.toBusinessId)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${from.shortName} → ${to.shortName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = SlateInk,
                  )
                  Text(
                    text = "${DateUtilsId.formatDateShort(sub.dateMillis)} • ${sub.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = RupiahFormatter.format(sub.amount),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = DashboardPrimary,
                )
                IconButton(onClick = { deletingSubsidy = sub }) {
                  Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Hapus transfer",
                    tint = SlateMuted,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 9. Pengaturan, Backup & Laporan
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
          SectionHeader(
            title = "Pengaturan, Backup & Laporan",
            subtitle = "Semua data tersimpan otomatis di HP Anda",
            actionLabel = "Buka",
            onActionClick = onOpenAppSettings,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onExportBackup,
              colors = ButtonDefaults.buttonColors(containerColor = DashboardPrimary),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("export_backup_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Download,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Export Backup", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
              onClick = onImportBackup,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("import_backup_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.UploadFile,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Import Backup", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
          OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("export_csv_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.TableView,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export Laporan Excel / CSV", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          SoftDivider()
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { showClearSampleConfirm = true },
              enabled = uiState.hasSampleData,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("clear_sample_data_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (uiState.hasSampleData) "Hapus Contoh" else "Contoh Terhapus",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            OutlinedButton(
              onClick = { showResetAllConfirm = true },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = SemanticDanger),
              border = BorderStroke(1.dp, SemanticDanger.copy(alpha = 0.5f)),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("reset_all_data_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Reset Semua", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  if (showClearSampleConfirm) {
    ConfirmActionDialog(
      title = "Hapus Data Contoh?",
      message = "Semua transaksi, pemakaian kantong, subsidi silang, hutang, dan modal awal contoh awal akan dihapus. Transaksi yang Anda buat sendiri tetap aman.",
      confirmLabel = "Hapus Data Contoh",
      isDestructive = true,
      onConfirm = {
        onClearSampleData()
        showClearSampleConfirm = false
      },
      onDismiss = { showClearSampleConfirm = false },
    )
  }

  if (showResetAllConfirm) {
    ConfirmActionDialog(
      title = "Reset Semua Data?",
      message = "Tindakan ini akan menghapus SEMUA transaksi, pemakaian kantong, subsidi silang, hutang, serta mengembalikan Modal Awal ke Rp 0 dan persentase ke default. Tidak bisa dibatalkan.",
      confirmLabel = "Ya, Reset Semua",
      isDestructive = true,
      onConfirm = {
        onResetAllData()
        showResetAllConfirm = false
      },
      onDismiss = { showResetAllConfirm = false },
    )
  }

  deletingSubsidy?.let { sub ->
    ConfirmActionDialog(
      title = "Hapus Subsidi Silang?",
      message = "Menghapus transfer Rp ${RupiahFormatter.format(sub.amount)} akan mengoreksi kembali kas kedua usaha.",
      confirmLabel = "Hapus",
      onConfirm = {
        onDeleteCrossSubsidy(sub.id)
        deletingSubsidy = null
      },
      onDismiss = { deletingSubsidy = null },
    )
  }
}

@Composable
private fun QuickActionTile(
  label: String,
  icon: ImageVector,
  tint: Color,
  bg: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() },
    color = Color.White,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, OutlineHairline),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 14.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(bg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = tint,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = SlateInk,
        lineHeight = MaterialTheme.typography.labelMedium.lineHeight,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      )
    }
  }
}

@Composable
private fun ChartPeriodPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .clip(RoundedCornerShape(20.dp))
      .clickable { onClick() },
    color = if (selected) DashboardPrimary else MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(20.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = if (selected) Color.White else SlateMuted,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}
