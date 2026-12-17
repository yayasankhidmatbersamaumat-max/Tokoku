package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditScore
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DebtWithStatus
import com.example.data.local.RupiahFormatter
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.RupiahTextField
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticSuccessBg
import com.example.ui.theme.SemanticWarning
import com.example.ui.theme.SemanticWarningBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SurfaceCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtScreen(
  debts: List<DebtWithStatus>,
  onBack: () -> Unit,
  onSaveDebt: (id: Long?, name: String, initialAmount: Long, scope: DebtScope, notes: String) -> Unit,
  onDeleteDebt: (Long) -> Unit,
  onPayDebtFromPocket: (BusinessType, Long) -> Unit,
) {
  BackHandler { onBack() }

  var showAddEditDialog by remember { mutableStateOf(false) }
  var editingDebt by remember { mutableStateOf<DebtWithStatus?>(null) }
  var deletingDebt by remember { mutableStateOf<DebtWithStatus?>(null) }

  val totalInitial = debts.sumOf { it.entity.initialAmount }
  val totalPaid = debts.sumOf { it.paidAmount }
  val totalRemaining = debts.sumOf { it.remainingAmount }

  Scaffold(
    containerColor = SurfaceCanvas,
    topBar = {
      TopAppBar(
        title = { Text("Daftar Hutang Usaha", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("debt_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Kembali",
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingDebt = null
          showAddEditDialog = true
        },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White,
        modifier = Modifier.testTag("add_debt_fab"),
      ) {
        Icon(imageVector = Icons.Filled.Add, contentDescription = "Tambah Hutang")
      }
    },
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          color = SemanticWarningBg,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, SemanticWarning.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Total Sisa Hutang",
              style = MaterialTheme.typography.labelMedium,
              color = SemanticWarning,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = RupiahFormatter.format(totalRemaining),
              style = MaterialTheme.typography.displaySmall,
              color = SlateInk,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Hutang Awal", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                Text(RupiahFormatter.format(totalInitial), style = MaterialTheme.typography.titleSmall, color = SlateInk)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Sudah Terbayar", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                Text(RupiahFormatter.format(totalPaid), style = MaterialTheme.typography.titleSmall, color = SemanticSuccess)
              }
            }
          }
        }
      }

      item {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Tips: Saat mencatat pemakaian kantong Pembayaran Hutang dan memilih hutang terkait, sisa hutang akan otomatis berkurang.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      if (debts.isEmpty()) {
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
                imageVector = Icons.Filled.CreditScore,
                contentDescription = null,
                tint = SlateMuted,
                modifier = Modifier.size(44.dp),
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text("Belum ada catatan hutang", style = MaterialTheme.typography.titleMedium, color = SlateInk)
              Text(
                "Tekan tombol + untuk mencatat hutang usaha atau modal.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted,
              )
            }
          }
        }
      } else {
        items(debts, key = { it.entity.id }) { debt ->
          val scope = DebtScope.fromId(debt.entity.scope)
          val progress = if (debt.entity.initialAmount > 0L) {
            (debt.paidAmount.toFloat() / debt.entity.initialAmount.toFloat()).coerceIn(0f, 1f)
          } else 1f
          val targetBusiness = when (scope) {
            DebtScope.PRINTING -> BusinessType.PRINTING
            DebtScope.ASYIFA -> BusinessType.ASYIFA
            DebtScope.BUKU_AGEN -> BusinessType.BUKU_AGEN
            DebtScope.GABUNGAN -> BusinessType.PRINTING
          }

          Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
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
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                      color = if (debt.isPaidOff) SemanticSuccessBg else SemanticWarningBg,
                      shape = RoundedCornerShape(6.dp),
                    ) {
                      Text(
                        text = if (debt.isPaidOff) "Lunas" else scope.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (debt.isPaidOff) SemanticSuccess else SemanticWarning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = debt.entity.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = SlateInk,
                  )
                  if (debt.entity.notes.isNotBlank()) {
                    Text(
                      text = debt.entity.notes,
                      style = MaterialTheme.typography.bodySmall,
                      color = SlateMuted,
                    )
                  }
                }
                Row {
                  IconButton(
                    onClick = {
                      editingDebt = debt
                      showAddEditDialog = true
                    },
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Edit,
                      contentDescription = "Edit hutang",
                      tint = SlateMuted,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  IconButton(onClick = { deletingDebt = debt }) {
                    Icon(
                      imageVector = Icons.Filled.Delete,
                      contentDescription = "Hapus hutang",
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }

              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = if (debt.isPaidOff) SemanticSuccess else SemanticWarning,
                trackColor = OutlineHairline,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column {
                  Text("Total Awal", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                  Text(RupiahFormatter.format(debt.entity.initialAmount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text("Sisa Hutang", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                  Text(
                    RupiahFormatter.format(debt.remainingAmount),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (debt.isPaidOff) SemanticSuccess else MaterialTheme.colorScheme.error,
                  )
                }
              }

              if (!debt.isPaidOff) {
                Button(
                  onClick = { onPayDebtFromPocket(targetBusiness, debt.entity.id) },
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Payments,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Bayar via Kantong Hutang")
                }
              } else {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SemanticSuccess,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Hutang ini sudah lunas", style = MaterialTheme.typography.labelLarge, color = SemanticSuccess)
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }

  if (showAddEditDialog) {
    AddEditDebtDialog(
      existing = editingDebt,
      onSave = { name, amount, scope, notes ->
        onSaveDebt(editingDebt?.entity?.id, name, amount, scope, notes)
        showAddEditDialog = false
      },
      onDismiss = { showAddEditDialog = false },
    )
  }

  deletingDebt?.let { debt ->
    ConfirmActionDialog(
      title = "Hapus Hutang?",
      message = "Yakin ingin menghapus catatan hutang \"${debt.entity.name}\"?",
      confirmLabel = "Hapus",
      onConfirm = {
        onDeleteDebt(debt.entity.id)
        deletingDebt = null
      },
      onDismiss = { deletingDebt = null },
    )
  }
}

@Composable
private fun AddEditDebtDialog(
  existing: DebtWithStatus?,
  onSave: (name: String, initialAmount: Long, scope: DebtScope, notes: String) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf(existing?.entity?.name ?: "") }
  var amountDigits by remember {
    mutableStateOf(existing?.entity?.initialAmount?.toString() ?: "")
  }
  var scope by remember {
    mutableStateOf(existing?.let { DebtScope.fromId(it.entity.scope) } ?: DebtScope.GABUNGAN)
  }
  var notes by remember { mutableStateOf(existing?.entity?.notes ?: "") }

  val parsedAmount = RupiahFormatter.parseDigits(amountDigits)
  val canSave = name.isNotBlank() && parsedAmount > 0L

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(if (existing == null) "Tambah Hutang Baru" else "Edit Hutang")
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nama Hutang") },
          placeholder = { Text("Contoh: Cicilan Mesin Banner") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("debt_name_input"),
        )
        RupiahTextField(
          valueDigits = amountDigits,
          onValueDigitsChange = { amountDigits = it },
          label = "Total Hutang Awal",
          testTag = "debt_amount_input",
        )
        Text(
          text = "Usaha Terkait",
          style = MaterialTheme.typography.labelMedium,
          color = SlateMuted,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          DebtScope.entries.forEach { itemScope ->
            val selected = itemScope == scope
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { scope = itemScope },
              color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary else OutlineHairline,
              ),
            ) {
              Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                  text = itemScope.label,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                  color = SlateInk,
                )
              }
            }
          }
        }
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Catatan (Opsional)") },
          singleLine = false,
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, parsedAmount, scope, notes) },
        enabled = canSave,
        modifier = Modifier
          .height(48.dp)
          .testTag("save_debt_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
        Text("Batal")
      }
    },
  )
}
