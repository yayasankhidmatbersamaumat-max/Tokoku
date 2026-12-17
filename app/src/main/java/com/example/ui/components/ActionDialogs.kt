package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessComputedState
import com.example.data.local.BusinessConfigEntity
import com.example.data.local.DebtWithStatus
import com.example.data.local.FinanceCalculator
import com.example.data.local.RupiahFormatter
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.PocketType
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticSuccessBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.businessPalette
import com.example.ui.theme.pocketPalette

@Composable
fun QuickBusinessPickerDialog(
  onSelectBusiness: (BusinessType) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Pilih Usaha",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Catat transaksi baru untuk usaha mana?",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateMuted,
        )
        BusinessType.entries.forEach { business ->
          val palette = businessPalette(business)
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectBusiness(business) }
              .testTag("pick_business_${business.id.lowercase()}"),
            color = palette.container,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f)),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(palette.primary),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = businessIcon(business),
                  contentDescription = business.displayName,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = business.displayName,
                  style = MaterialTheme.typography.titleSmall,
                  color = palette.onContainer,
                )
                Text(
                  text = "Ketuk untuk input transaksi",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.primaryDeep,
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = palette.primary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      OutlinedButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("Tutup")
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketUsageSheet(
  initialBusiness: BusinessType,
  lockBusiness: Boolean = false,
  initialPocket: PocketType = PocketType.OPERASIONAL,
  initialDebtId: Long? = null,
  businessStates: Map<BusinessType, BusinessComputedState>,
  debts: List<DebtWithStatus>,
  onSave: (
    business: BusinessType,
    pocket: PocketType,
    dateMillis: Long,
    amount: Long,
    description: String,
    debtId: Long?,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedBusiness by remember { mutableStateOf(initialBusiness) }
  var selectedPocket by remember { mutableStateOf(initialPocket) }
  var selectedDebtId by remember { mutableStateOf(initialDebtId) }
  var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var amountDigits by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }

  val currentBizState = businessStates[selectedBusiness]
  val availableBalance = currentBizState?.pocketBalance(selectedPocket) ?: 0L
  val parsedAmount = RupiahFormatter.parseDigits(amountDigits)
  val isInsufficient = parsedAmount > availableBalance
  val eligibleDebts = remember(selectedBusiness, debts) {
    FinanceCalculator.eligibleDebtsForBusiness(selectedBusiness, debts)
  }

  val canSave = parsedAmount > 0L && description.isNotBlank() && !isInsufficient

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Catat Pemakaian Kantong",
        style = MaterialTheme.typography.headlineSmall,
        color = SlateInk,
      )

      if (!lockBusiness) {
        Text(
          text = "Pilih Usaha",
          style = MaterialTheme.typography.labelMedium,
          color = SlateMuted,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BusinessType.entries.forEach { biz ->
            val pal = businessPalette(biz)
            val active = biz == selectedBusiness
            Surface(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  selectedBusiness = biz
                  selectedDebtId = null
                },
              color = if (active) pal.primary else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 12.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = biz.shortName,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) Color.White else SlateInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      } else {
        val pal = businessPalette(selectedBusiness)
        Surface(
          color = pal.container,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = selectedBusiness.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = pal.onContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      Text(
        text = "Kantong yang Dipakai",
        style = MaterialTheme.typography.labelMedium,
        color = SlateMuted,
      )
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PocketType.entries.chunked(2).forEach { rowPockets ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowPockets.forEach { pocket ->
              val pal = pocketPalette(pocket)
              val isSelected = pocket == selectedPocket
              val bal = currentBizState?.pocketBalance(pocket) ?: 0L
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { selectedPocket = pocket }
                  .testTag("usage_pocket_${pocket.id.lowercase()}"),
                color = if (isSelected) pal.bg else Color.White,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = if (isSelected) pal.accent else OutlineHairline,
                ),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = pocket.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) pal.accent else SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = RupiahFormatter.format(bal),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SlateInk,
                  )
                }
              }
            }
          }
        }
      }

      if (selectedPocket == PocketType.HUTANG && eligibleDebts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Potong Sisa Hutang (Opsional)",
            style = MaterialTheme.typography.labelMedium,
            color = SlateMuted,
          )
          eligibleDebts.forEach { debt ->
            val picked = selectedDebtId == debt.entity.id
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  selectedDebtId = if (picked) null else debt.entity.id
                  if (!picked && description.isBlank()) {
                    description = "Bayar ${debt.entity.name}"
                  }
                },
              color = if (picked) SemanticSuccessBg else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, if (picked) SemanticSuccess else OutlineHairline),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = debt.entity.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SlateInk,
                  )
                  Text(
                    text = "Sisa: ${RupiahFormatter.format(debt.remainingAmount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                  )
                }
                if (picked) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Dipilih",
                    tint = SemanticSuccess,
                  )
                }
              }
            }
          }
        }
      }

      DatePickerField(dateMillis = dateMillis, onDateChange = { dateMillis = it })

      RupiahTextField(
        valueDigits = amountDigits,
        onValueDigitsChange = { amountDigits = it },
        label = "Nominal Pemakaian",
        supportingText = "Saldo ${selectedPocket.label}: ${RupiahFormatter.format(availableBalance)}",
        isError = isInsufficient,
        testTag = "usage_amount_input",
      )

      if (isInsufficient) {
        WarningBanner(
          message = "Saldo kantong ${selectedPocket.label} tidak cukup! Tersedia ${RupiahFormatter.format(availableBalance)}, kurang ${RupiahFormatter.format(parsedAmount - availableBalance)}."
        )
      }

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Keterangan Pemakaian") },
        placeholder = { Text(selectedPocket.usageHint) },
        singleLine = false,
        maxLines = 2,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("usage_desc_input"),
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
            onSave(selectedBusiness, selectedPocket, dateMillis, parsedAmount, description, selectedDebtId)
            onDismiss()
          },
          enabled = canSave,
          modifier = Modifier
            .weight(1.4f)
            .height(50.dp)
            .testTag("save_usage_button"),
        ) {
          Text("Simpan Pemakaian")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrossSubsidySheet(
  businessStates: Map<BusinessType, BusinessComputedState>,
  onSave: (
    from: BusinessType,
    to: BusinessType,
    dateMillis: Long,
    amount: Long,
    description: String,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var fromBusiness by remember { mutableStateOf(BusinessType.BUKU_AGEN) }
  var toBusiness by remember { mutableStateOf(BusinessType.PRINTING) }
  var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var amountDigits by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }

  val fromCash = businessStates[fromBusiness]?.kasUsaha ?: 0L
  val parsedAmount = RupiahFormatter.parseDigits(amountDigits)
  val sameBusiness = fromBusiness == toBusiness
  val isInsufficient = parsedAmount > fromCash
  val canSave = !sameBusiness && parsedAmount > 0L && !isInsufficient && description.isNotBlank()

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.SwapHoriz,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Subsidi Silang Antar Usaha",
          style = MaterialTheme.typography.headlineSmall,
          color = SlateInk,
        )
      }

      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Transfer kas antar usaha tercatat di riwayat kedua usaha, namun TIDAK dihitung sebagai laba atau pengeluaran.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(12.dp),
        )
      }

      Text(
        text = "Dari Usaha Asal",
        style = MaterialTheme.typography.labelMedium,
        color = SlateMuted,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BusinessType.entries.forEach { biz ->
          val pal = businessPalette(biz)
          val selected = biz == fromBusiness
          Surface(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                fromBusiness = biz
                if (toBusiness == biz) {
                  toBusiness = BusinessType.entries.first { it != biz }
                }
              },
            color = if (selected) pal.primary else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = biz.shortName,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else SlateInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = RupiahFormatter.formatCompact(businessStates[biz]?.kasUsaha ?: 0L),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White.copy(alpha = 0.85f) else SlateMuted,
              )
            }
          }
        }
      }

      Text(
        text = "Ke Usaha Tujuan",
        style = MaterialTheme.typography.labelMedium,
        color = SlateMuted,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BusinessType.entries.forEach { biz ->
          val pal = businessPalette(biz)
          val selected = biz == toBusiness
          val disabled = biz == fromBusiness
          Surface(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .clickable(enabled = !disabled) { toBusiness = biz },
            color = when {
              disabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
              selected -> pal.primary
              else -> MaterialTheme.colorScheme.surfaceVariant
            },
            shape = RoundedCornerShape(12.dp),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = biz.shortName,
                style = MaterialTheme.typography.labelMedium,
                color = when {
                  disabled -> SlateMuted.copy(alpha = 0.5f)
                  selected -> Color.White
                  else -> SlateInk
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = RupiahFormatter.formatCompact(businessStates[biz]?.kasUsaha ?: 0L),
                style = MaterialTheme.typography.labelSmall,
                color = when {
                  disabled -> SlateMuted.copy(alpha = 0.4f)
                  selected -> Color.White.copy(alpha = 0.85f)
                  else -> SlateMuted
                },
              )
            }
          }
        }
      }

      DatePickerField(dateMillis = dateMillis, onDateChange = { dateMillis = it })

      RupiahTextField(
        valueDigits = amountDigits,
        onValueDigitsChange = { amountDigits = it },
        label = "Nominal Transfer",
        supportingText = "Kas ${fromBusiness.shortName}: ${RupiahFormatter.format(fromCash)}",
        isError = isInsufficient,
        testTag = "subsidy_amount_input",
      )

      if (isInsufficient) {
        WarningBanner(
          message = "Kas ${fromBusiness.shortName} tidak cukup! Tersedia ${RupiahFormatter.format(fromCash)}."
        )
      }

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Keterangan Transfer") },
        placeholder = { Text("Contoh: Bantu modal beli bahan") },
        singleLine = false,
        maxLines = 2,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("subsidy_desc_input"),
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
            onSave(fromBusiness, toBusiness, dateMillis, parsedAmount, description)
            onDismiss()
          },
          enabled = canSave,
          modifier = Modifier
            .weight(1.4f)
            .height(50.dp)
            .testTag("save_subsidy_button"),
        ) {
          Text("Transfer Kas")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessSettingsSheet(
  business: BusinessType,
  currentConfig: BusinessConfigEntity,
  onSave: (BusinessConfigEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val palette = businessPalette(business)

  var initialCapDigits by remember {
    mutableStateOf(if (currentConfig.initialCapital > 0L) currentConfig.initialCapital.toString() else "")
  }
  var pctModalText by remember { mutableStateOf(currentConfig.pctModal.toString()) }
  var pctHutangText by remember { mutableStateOf(currentConfig.pctHutang.toString()) }
  var pctOpsText by remember { mutableStateOf(currentConfig.pctOperasional.toString()) }
  var pctGajiText by remember { mutableStateOf(currentConfig.pctGaji.toString()) }

  val pctModal = pctModalText.toIntOrNull() ?: 0
  val pctHutang = pctHutangText.toIntOrNull() ?: 0
  val pctOps = pctOpsText.toIntOrNull() ?: 0
  val pctGaji = pctGajiText.toIntOrNull() ?: 0
  val totalPct = pctModal + pctHutang + pctOps + pctGaji
  val isValid = totalPct == 100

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Pengaturan ${business.displayName}",
        style = MaterialTheme.typography.headlineSmall,
        color = palette.primaryDeep,
      )

      RupiahTextField(
        valueDigits = initialCapDigits,
        onValueDigitsChange = { initialCapDigits = it },
        label = "Modal Awal Usaha",
        supportingText = "Modal awal yang menjadi dasar Kas Usaha saat ini",
        testTag = "settings_initial_capital_input",
      )

      SoftDivider()

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Persentase Bagi Hasil Laba",
            style = MaterialTheme.typography.titleMedium,
            color = SlateInk,
          )
          Text(
            text = "Perubahan hanya berlaku untuk transaksi baru",
            style = MaterialTheme.typography.bodySmall,
            color = SlateMuted,
          )
        }
        Surface(
          color = if (isValid) SemanticSuccessBg else MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "Total: $totalPct%",
            style = MaterialTheme.typography.labelLarge,
            color = if (isValid) SemanticSuccess else MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      if (!isValid) {
        WarningBanner(
          message = "Total persentase saat ini $totalPct%. Wajib tepat 100% agar bisa disimpan."
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PercentField(
          label = "Modal Usaha (%)",
          value = pctModalText,
          onValueChange = { pctModalText = it.filter(Char::isDigit).take(3) },
          modifier = Modifier.weight(1f),
          testTag = "pct_modal_input",
        )
        PercentField(
          label = "Hutang (%)",
          value = pctHutangText,
          onValueChange = { pctHutangText = it.filter(Char::isDigit).take(3) },
          modifier = Modifier.weight(1f),
          testTag = "pct_hutang_input",
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PercentField(
          label = "Operasional (%)",
          value = pctOpsText,
          onValueChange = { pctOpsText = it.filter(Char::isDigit).take(3) },
          modifier = Modifier.weight(1f),
          testTag = "pct_ops_input",
        )
        PercentField(
          label = "Gaji Owner (%)",
          value = pctGajiText,
          onValueChange = { pctGajiText = it.filter(Char::isDigit).take(3) },
          modifier = Modifier.weight(1f),
          testTag = "pct_gaji_input",
        )
      }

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
            onSave(
              BusinessConfigEntity(
                businessId = business.id,
                initialCapital = RupiahFormatter.parseDigits(initialCapDigits),
                pctModal = pctModal,
                pctHutang = pctHutang,
                pctOperasional = pctOps,
                pctGaji = pctGaji,
              )
            )
            onDismiss()
          },
          enabled = isValid,
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
          modifier = Modifier
            .weight(1.4f)
            .height(50.dp)
            .testTag("save_settings_button"),
        ) {
          Text("Simpan Pengaturan")
        }
      }
    }
  }
}

@Composable
private fun PercentField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    suffix = { Text("%", fontWeight = FontWeight.Bold) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    modifier = modifier.then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSettingsSheet(
  hasSampleData: Boolean,
  transactionCount: Int,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
  onExportCsv: () -> Unit,
  onClearSampleData: () -> Unit,
  onResetAllData: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showClearSampleConfirm by remember { mutableStateOf(false) }
  var showResetAllConfirm by remember { mutableStateOf(false) }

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Pengaturan & Backup",
        style = MaterialTheme.typography.headlineSmall,
        color = SlateInk,
      )

      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Backup & Restore Data (JSON)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = "Simpan seluruh data kasir (transaksi, kantong, modal, hutang, subsidi silang, dan persentase) ke file JSON untuk pindah HP atau cadangan.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = {
            onDismiss()
            onExportBackup()
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("settings_export_backup_button"),
        ) {
          Text("Export Backup", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = {
            onDismiss()
            onImportBackup()
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("settings_import_backup_button"),
        ) {
          Text("Import Backup", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      SoftDivider()

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Export Laporan Excel / CSV",
          style = MaterialTheme.typography.titleSmall,
          color = SlateInk,
        )
        Text(
          text = "Unduh riwayat $transactionCount transaksi semua usaha beserta omzet, modal, laba, dan alokasi 4 kantong ke format CSV siap buka di Excel.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
        OutlinedButton(
          onClick = {
            onDismiss()
            onExportCsv()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("settings_export_csv_button"),
        ) {
          Text("Export Laporan Excel / CSV")
        }
      }

      SoftDivider()

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Kelola Data",
          style = MaterialTheme.typography.titleSmall,
          color = SlateInk,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { showClearSampleConfirm = true },
            enabled = hasSampleData,
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
          ) {
            Text(
              text = if (hasSampleData) "Hapus Contoh" else "Contoh Terhapus",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = { showResetAllConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
          ) {
            Text("Reset Semua", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }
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
        onDismiss()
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
        onDismiss()
      },
      onDismiss = { showResetAllConfirm = false },
    )
  }
}

