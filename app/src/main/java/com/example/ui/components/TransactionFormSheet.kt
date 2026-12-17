package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessConfigEntity
import com.example.data.local.ProfitSplitter
import com.example.data.local.RupiahFormatter
import com.example.data.local.TransactionEntity
import com.example.data.model.AgenTxType
import com.example.data.model.BusinessType
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.SemanticDanger
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.businessPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormSheet(
  business: BusinessType,
  config: BusinessConfigEntity,
  editingTransaction: TransactionEntity? = null,
  onSaveNew: (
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
  ) -> Unit,
  onUpdateExisting: (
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
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val palette = businessPalette(business)
  val isEditing = editingTransaction != null

  var dateMillis by remember {
    mutableLongStateOf(editingTransaction?.dateMillis ?: System.currentTimeMillis())
  }
  var paymentMethod by remember {
    mutableStateOf(
      editingTransaction?.let { PaymentMethod.fromId(it.paymentMethod) } ?: PaymentMethod.TUNAI
    )
  }
  var notes by remember { mutableStateOf(editingTransaction?.notes ?: "") }

  // Printing state
  var printingService by remember { mutableStateOf(editingTransaction?.itemName ?: "") }
  var printingCustomer by remember { mutableStateOf(editingTransaction?.customerName ?: "") }
  var printingRevenueDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.PRINTING) {
        editingTransaction.totalRevenue.toString()
      } else ""
    )
  }
  var printingCostDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.PRINTING) {
        editingTransaction.totalCost.toString()
      } else ""
    )
  }

  // Asyifa state
  var asyifaItemName by remember { mutableStateOf(editingTransaction?.itemName ?: "") }
  var asyifaQtyText by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.ASYIFA) {
        editingTransaction.quantity.coerceAtLeast(1).toString()
      } else "1"
    )
  }
  var asyifaUnitCostDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.ASYIFA) {
        editingTransaction.unitCost.toString()
      } else ""
    )
  }
  var asyifaUnitSellDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.ASYIFA) {
        editingTransaction.unitSellPrice.toString()
      } else ""
    )
  }

  // Buku Agen state
  var agenType by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.BUKU_AGEN) {
        AgenTxType.fromLabel(editingTransaction.agenType)
      } else AgenTxType.PULSA
    )
  }
  var agenNominalDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.BUKU_AGEN) {
        editingTransaction.nominalAmount.toString()
      } else ""
    )
  }
  var agenCostDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.BUKU_AGEN) {
        editingTransaction.totalCost.toString()
      } else ""
    )
  }
  var agenFeeDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.BUKU_AGEN) {
        editingTransaction.profit.toString()
      } else ""
    )
  }
  var agenReceivedDigits by remember {
    mutableStateOf(
      if (editingTransaction != null && business == BusinessType.BUKU_AGEN) {
        editingTransaction.totalRevenue.toString()
      } else ""
    )
  }
  var agenReceivedManuallyEdited by remember { mutableStateOf(isEditing) }

  // Live computed totals
  val computedTotalCost: Long
  val computedTotalRevenue: Long
  val computedProfit: Long
  val canSave: Boolean

  when (business) {
    BusinessType.PRINTING -> {
      computedTotalRevenue = RupiahFormatter.parseDigits(printingRevenueDigits)
      computedTotalCost = RupiahFormatter.parseDigits(printingCostDigits)
      computedProfit = computedTotalRevenue - computedTotalCost
      canSave = printingService.isNotBlank() && computedTotalRevenue > 0L
    }

    BusinessType.ASYIFA -> {
      val qty = (asyifaQtyText.toIntOrNull() ?: 0).coerceAtLeast(0)
      val uCost = RupiahFormatter.parseDigits(asyifaUnitCostDigits)
      val uSell = RupiahFormatter.parseDigits(asyifaUnitSellDigits)
      computedTotalCost = qty.toLong() * uCost
      computedTotalRevenue = qty.toLong() * uSell
      computedProfit = computedTotalRevenue - computedTotalCost
      canSave = asyifaItemName.isNotBlank() && qty > 0 && uSell > 0L
    }

    BusinessType.BUKU_AGEN -> {
      val nominal = RupiahFormatter.parseDigits(agenNominalDigits)
      val modalSaldo = RupiahFormatter.parseDigits(agenCostDigits)
      val fee = RupiahFormatter.parseDigits(agenFeeDigits)
      val received = RupiahFormatter.parseDigits(agenReceivedDigits)
      computedTotalCost = modalSaldo
      computedProfit = fee
      computedTotalRevenue = if (received > 0L) received else (modalSaldo + fee)
      canSave = (nominal > 0L || modalSaldo > 0L || computedTotalRevenue > 0L) && fee >= 0L
    }
  }

  val activePctModal = editingTransaction?.pctModal ?: config.pctModal
  val activePctHutang = editingTransaction?.pctHutang ?: config.pctHutang
  val activePctOps = editingTransaction?.pctOperasional ?: config.pctOperasional
  val activePctGaji = editingTransaction?.pctGaji ?: config.pctGaji
  val previewSplit = ProfitSplitter.splitProfit(
    profit = computedProfit,
    pctModal = activePctModal,
    pctHutang = activePctHutang,
    pctOperasional = activePctOps,
    pctGaji = activePctGaji,
  )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = palette.container,
        shape = RoundedCornerShape(10.dp),
      ) {
        Text(
          text = business.displayName,
          style = MaterialTheme.typography.labelLarge,
          color = palette.onContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }

      Text(
        text = if (isEditing) "Edit Transaksi" else "Transaksi Baru",
        style = MaterialTheme.typography.headlineSmall,
        color = SlateInk,
      )

      DatePickerField(dateMillis = dateMillis, onDateChange = { dateMillis = it })

      when (business) {
        BusinessType.PRINTING -> {
          OutlinedTextField(
            value = printingService,
            onValueChange = { printingService = it },
            label = { Text("Nama Layanan / Pesanan") },
            placeholder = { Text("Contoh: Cetak Banner 3x1m") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("printing_service_input"),
          )
          OutlinedTextField(
            value = printingCustomer,
            onValueChange = { printingCustomer = it },
            label = { Text("Nama Customer (Opsional)") },
            placeholder = { Text("Contoh: Pak Budi") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          RupiahTextField(
            valueDigits = printingRevenueDigits,
            onValueDigitsChange = { printingRevenueDigits = it },
            label = "Total Bayar Customer",
            testTag = "printing_revenue_input",
          )
          RupiahTextField(
            valueDigits = printingCostDigits,
            onValueDigitsChange = { printingCostDigits = it },
            label = "Biaya Bahan / Modal",
            testTag = "printing_cost_input",
          )
        }

        BusinessType.ASYIFA -> {
          OutlinedTextField(
            value = asyifaItemName,
            onValueChange = { asyifaItemName = it },
            label = { Text("Nama Barang") },
            placeholder = { Text("Contoh: Tas Totebag Kanvas") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("asyifa_item_input"),
          )
          OutlinedTextField(
            value = asyifaQtyText,
            onValueChange = { asyifaQtyText = it.filter(Char::isDigit).take(5) },
            label = { Text("Jumlah (pcs)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("asyifa_qty_input"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            RupiahTextField(
              valueDigits = asyifaUnitCostDigits,
              onValueDigitsChange = { asyifaUnitCostDigits = it },
              label = "Modal / pcs",
              modifier = Modifier.weight(1f),
              testTag = "asyifa_unit_cost_input",
            )
            RupiahTextField(
              valueDigits = asyifaUnitSellDigits,
              onValueDigitsChange = { asyifaUnitSellDigits = it },
              label = "Jual / pcs",
              modifier = Modifier.weight(1f),
              testTag = "asyifa_unit_sell_input",
            )
          }
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Total Modal", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                Text(
                  RupiahFormatter.format(computedTotalCost),
                  style = MaterialTheme.typography.titleSmall,
                  color = SlateInk,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Total Jual", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                Text(
                  RupiahFormatter.format(computedTotalRevenue),
                  style = MaterialTheme.typography.titleSmall,
                  color = palette.primary,
                )
              }
            }
          }
        }

        BusinessType.BUKU_AGEN -> {
          Text(
            text = "Jenis Transaksi",
            style = MaterialTheme.typography.labelMedium,
            color = SlateMuted,
          )
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AgenTxType.entries.forEach { type ->
              val selected = type == agenType
              Surface(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { agenType = type },
                color = if (selected) palette.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                border = if (selected) null else BorderStroke(1.dp, OutlineHairline),
              ) {
                Text(
                  text = type.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) Color.White else SlateInk,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
              }
            }
          }

          RupiahTextField(
            valueDigits = agenNominalDigits,
            onValueDigitsChange = { raw ->
              agenNominalDigits = raw
              if (agenCostDigits.isEmpty() && !agenReceivedManuallyEdited) {
                // Keep manual cost distinct unless user wants to type
              }
            },
            label = "Nominal Transaksi",
            testTag = "agen_nominal_input",
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            RupiahTextField(
              valueDigits = agenCostDigits,
              onValueDigitsChange = { raw ->
                agenCostDigits = raw
                if (!agenReceivedManuallyEdited) {
                  val autoSum = RupiahFormatter.parseDigits(raw) + RupiahFormatter.parseDigits(agenFeeDigits)
                  agenReceivedDigits = if (autoSum > 0L) autoSum.toString() else ""
                }
              },
              label = "Modal Saldo Terpakai",
              modifier = Modifier.weight(1f),
              testTag = "agen_cost_input",
            )
            RupiahTextField(
              valueDigits = agenFeeDigits,
              onValueDigitsChange = { raw ->
                agenFeeDigits = raw
                if (!agenReceivedManuallyEdited) {
                  val autoSum = RupiahFormatter.parseDigits(agenCostDigits) + RupiahFormatter.parseDigits(raw)
                  agenReceivedDigits = if (autoSum > 0L) autoSum.toString() else ""
                }
              },
              label = "Fee / Komisi (Laba)",
              modifier = Modifier.weight(1f),
              testTag = "agen_fee_input",
            )
          }
          RupiahTextField(
            valueDigits = agenReceivedDigits,
            onValueDigitsChange = { raw ->
              agenReceivedDigits = raw
              agenReceivedManuallyEdited = true
            },
            label = "Total Diterima dari Customer",
            supportingText = "Yang dibagi ke 4 kantong hanya Fee/Komisi",
            testTag = "agen_received_input",
          )
        }
      }

      // Live Profit + 4-Pocket Preview Card
      Surface(
        color = if (computedProfit >= 0L) palette.container else MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (business == BusinessType.BUKU_AGEN) "Laba (Fee/Komisi)" else "Laba Otomatis",
              style = MaterialTheme.typography.labelLarge,
              color = if (computedProfit >= 0L) palette.onContainer else SemanticDanger,
            )
            Text(
              text = RupiahFormatter.format(computedProfit),
              style = MaterialTheme.typography.titleLarge,
              color = if (computedProfit > 0L) SemanticSuccess else if (computedProfit < 0L) SemanticDanger else SlateInk,
            )
          }
          if (computedProfit > 0L) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Modal ${activePctModal}% (${RupiahFormatter.formatCompact(previewSplit.modal)}) • " +
                "Hutang ${activePctHutang}% (${RupiahFormatter.formatCompact(previewSplit.hutang)}) • " +
                "Ops ${activePctOps}% (${RupiahFormatter.formatCompact(previewSplit.operasional)}) • " +
                "Gaji ${activePctGaji}% (${RupiahFormatter.formatCompact(previewSplit.gaji)})",
              style = MaterialTheme.typography.labelSmall,
              color = palette.onContainer,
            )
          } else if (computedProfit < 0L) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Catatan: Laba negatif, tidak ada alokasi masuk ke 4 kantong.",
              style = MaterialTheme.typography.labelSmall,
              color = SemanticDanger,
            )
          }
        }
      }

      PaymentMethodSelector(
        selected = paymentMethod,
        onSelect = { paymentMethod = it },
        accentColor = palette.primary,
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Catatan (Opsional)") },
        singleLine = false,
        maxLines = 2,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
        ) {
          Text("Batal")
        }
        Button(
          onClick = {
            val itemName = when (business) {
              BusinessType.PRINTING -> printingService
              BusinessType.ASYIFA -> asyifaItemName
              BusinessType.BUKU_AGEN -> agenType.label
            }
            val customer = if (business == BusinessType.PRINTING) printingCustomer else ""
            val qty = if (business == BusinessType.ASYIFA) (asyifaQtyText.toIntOrNull() ?: 1).coerceAtLeast(1) else 1
            val uCost = if (business == BusinessType.ASYIFA) RupiahFormatter.parseDigits(asyifaUnitCostDigits) else 0L
            val uSell = if (business == BusinessType.ASYIFA) RupiahFormatter.parseDigits(asyifaUnitSellDigits) else 0L
            val aType = if (business == BusinessType.BUKU_AGEN) agenType.label else ""
            val nominal = if (business == BusinessType.BUKU_AGEN) RupiahFormatter.parseDigits(agenNominalDigits) else 0L

            if (editingTransaction != null) {
              onUpdateExisting(
                editingTransaction,
                dateMillis,
                itemName,
                customer,
                qty,
                uCost,
                uSell,
                aType,
                nominal,
                computedTotalCost,
                computedTotalRevenue,
                computedProfit,
                paymentMethod,
                notes,
              )
            } else {
              onSaveNew(
                dateMillis,
                itemName,
                customer,
                qty,
                uCost,
                uSell,
                aType,
                nominal,
                computedTotalCost,
                computedTotalRevenue,
                computedProfit,
                paymentMethod,
                notes,
              )
            }
            onDismiss()
          },
          enabled = canSave,
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
          modifier = Modifier
            .weight(1.4f)
            .height(50.dp)
            .testTag("save_transaction_button"),
        ) {
          Text(if (isEditing) "Simpan Perubahan" else "Simpan Transaksi")
        }
      }
    }
  }
}
