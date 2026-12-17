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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditScore
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DateUtilsId
import com.example.data.local.RupiahFormatter
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticSuccessBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.businessPalette
import com.example.ui.theme.pocketPalette

fun businessIcon(type: BusinessType): ImageVector = when (type) {
  BusinessType.PRINTING -> Icons.Filled.Print
  BusinessType.ASYIFA -> Icons.Filled.Storefront
  BusinessType.BUKU_AGEN -> Icons.Filled.SwapHoriz
}

fun pocketIcon(type: PocketType): ImageVector = when (type) {
  PocketType.MODAL -> Icons.Filled.AccountBalanceWallet
  PocketType.HUTANG -> Icons.Filled.CreditScore
  PocketType.OPERASIONAL -> Icons.Filled.Build
  PocketType.GAJI -> Icons.Filled.Payments
}

@Composable
fun RupiahTextField(
  valueDigits: String,
  onValueDigitsChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String = "0",
  supportingText: String? = null,
  isError: Boolean = false,
  testTag: String = "",
) {
  val parsed = RupiahFormatter.parseDigits(valueDigits)
  OutlinedTextField(
    value = valueDigits,
    onValueChange = { raw ->
      val cleaned = raw.filter { it.isDigit() }.take(12)
      onValueDigitsChange(cleaned)
    },
    label = { Text(label) },
    placeholder = { Text(placeholder) },
    prefix = { Text("Rp ", fontWeight = FontWeight.SemiBold) },
    supportingText = {
      if (supportingText != null) {
        Text(supportingText)
      } else if (parsed > 0L) {
        Text(RupiahFormatter.format(parsed), color = SlateMuted)
      }
    },
    isError = isError,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    modifier = modifier
      .fillMaxWidth()
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
  dateMillis: Long,
  onDateChange: (Long) -> Unit,
  label: String = "Tanggal",
  modifier: Modifier = Modifier,
) {
  var showPicker by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { showPicker = true },
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, OutlineHairline),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = SlateMuted,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = DateUtilsId.formatDateFull(dateMillis),
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = SlateInk,
        )
      }
      Icon(
        imageVector = Icons.Filled.CalendarMonth,
        contentDescription = "Pilih tanggal",
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }

  if (showPicker) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
    DatePickerDialog(
      onDismissRequest = { showPicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { selected ->
              onDateChange(selected)
            }
            showPicker = false
          }
        ) {
          Text("Pilih")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPicker = false }) {
          Text("Batal")
        }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@Composable
fun PaymentMethodSelector(
  selected: PaymentMethod,
  onSelect: (PaymentMethod) -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = "Metode Bayar",
      style = MaterialTheme.typography.labelMedium,
      color = SlateMuted,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PaymentMethod.entries.forEach { method ->
        val isSelected = method == selected
        Surface(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelect(method) }
            .testTag("payment_${method.id.lowercase()}"),
          shape = RoundedCornerShape(12.dp),
          color = if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant,
          border = if (isSelected) null else BorderStroke(1.dp, OutlineHairline),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = method.label,
              style = MaterialTheme.typography.labelLarge,
              color = if (isSelected) Color.White else SlateInk,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PocketSummaryCard(
  pocket: PocketType,
  balance: Long,
  percentLabel: String? = null,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  val palette = pocketPalette(pocket)
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
    shape = RoundedCornerShape(16.dp),
    color = Color.White,
    border = BorderStroke(1.dp, OutlineHairline),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(palette.bg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = pocketIcon(pocket),
            contentDescription = pocket.label,
            tint = palette.accent,
            modifier = Modifier.size(18.dp),
          )
        }
        if (percentLabel != null) {
          Surface(
            color = palette.bg,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = percentLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = palette.accent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = pocket.label,
        style = MaterialTheme.typography.bodySmall,
        color = SlateMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = RupiahFormatter.format(balance),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = SlateInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ProfitSplitResultDialog(
  transaction: TransactionEntity,
  onDismiss: () -> Unit,
) {
  val business = BusinessType.fromId(transaction.businessId)
  val palette = businessPalette(business)

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(SemanticSuccessBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Berhasil",
          tint = SemanticSuccess,
          modifier = Modifier.size(30.dp),
        )
      }
    },
    title = {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "Laba Berhasil Dipecah!",
          style = MaterialTheme.typography.titleLarge,
          color = SlateInk,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "${business.displayName} • ${transaction.itemName}",
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          color = palette.container,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Total Laba Transaksi",
              style = MaterialTheme.typography.labelMedium,
              color = palette.onContainer,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = RupiahFormatter.format(transaction.profit),
              style = MaterialTheme.typography.headlineMedium,
              color = palette.primaryDeep,
            )
            if (transaction.totalCost > 0L) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Modal pokok ${RupiahFormatter.format(transaction.totalCost)} kembali utuh ke Kas",
                style = MaterialTheme.typography.labelSmall,
                color = palette.onContainer,
              )
            }
          }
        }

        Text(
          text = "Rincian Alokasi ke 4 Kantong:",
          style = MaterialTheme.typography.labelMedium,
          color = SlateMuted,
        )

        AllocationRow(PocketType.MODAL, transaction.pctModal, transaction.allocModal)
        AllocationRow(PocketType.HUTANG, transaction.pctHutang, transaction.allocHutang)
        AllocationRow(PocketType.OPERASIONAL, transaction.pctOperasional, transaction.allocOperasional)
        AllocationRow(PocketType.GAJI, transaction.pctGaji, transaction.allocGaji)
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("close_split_dialog_button"),
      ) {
        Text("Oke, Selesai")
      }
    },
  )
}

@Composable
private fun AllocationRow(
  pocket: PocketType,
  percent: Int,
  amount: Long,
) {
  val pal = pocketPalette(pocket)
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, OutlineHairline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(pal.accent),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "${pocket.label} ($percent%)",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "+ ${RupiahFormatter.format(amount)}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = pal.accent,
      )
    }
  }
}

@Composable
fun WarningBanner(
  message: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.errorContainer,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Warning,
        contentDescription = "Peringatan",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onErrorContainer,
      )
    }
  }
}

@Composable
fun ConfirmActionDialog(
  title: String,
  message: String,
  confirmLabel: String,
  isDestructive: Boolean = true,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = SlateMuted) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.height(48.dp),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("Batal")
      }
    },
  )
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = SlateInk,
      )
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = SlateMuted,
        )
      }
    }
    if (actionLabel != null && onActionClick != null) {
      TextButton(onClick = onActionClick) {
        Text(actionLabel, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun SoftDivider() {
  HorizontalDivider(color = OutlineHairline, thickness = 1.dp)
}
