package com.example

import com.example.data.local.BackupAndExportManager
import com.example.data.local.BusinessConfigEntity
import com.example.data.local.CrossSubsidyEntity
import com.example.data.local.DebtEntity
import com.example.data.local.PocketUsageEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupAndExportTest {

  @Test
  fun backupFileName_matchesExpectedPattern() {
    val fileName = BackupAndExportManager.generateBackupFileName(1_797_497_143_000L)
    assertTrue(fileName.startsWith("kasir-3-usaha-"))
    assertTrue(fileName.endsWith(".json"))
  }

  @Test
  fun backupJsonRoundTrip_preservesAllEntities() {
    val cfg = BusinessConfigEntity(BusinessType.PRINTING.id, 3_500_000L, 40, 25, 20, 15)
    val tx = TransactionEntity(
      id = 7L,
      businessId = BusinessType.PRINTING.id,
      dateMillis = 1_700_000_000_000L,
      createdAt = 1_700_000_000_000L,
      itemName = "Banner, \"Promo\"",
      customerName = "Pak Budi",
      totalCost = 50_000L,
      totalRevenue = 150_000L,
      profit = 100_000L,
      paymentMethod = PaymentMethod.QRIS.id,
      notes = "Catatan, penting",
      pctModal = 40,
      pctHutang = 25,
      pctOperasional = 20,
      pctGaji = 15,
      allocModal = 40_000L,
      allocHutang = 25_000L,
      allocOperasional = 20_000L,
      allocGaji = 15_000L,
    )
    val usage = PocketUsageEntity(
      id = 2L,
      businessId = BusinessType.PRINTING.id,
      pocketType = PocketType.HUTANG.id,
      dateMillis = 1_700_000_000_000L,
      createdAt = 1_700_000_000_000L,
      amount = 20_000L,
      description = "Bayar cicilan",
      debtId = 5L,
    )
    val subsidy = CrossSubsidyEntity(
      id = 3L,
      fromBusinessId = BusinessType.BUKU_AGEN.id,
      toBusinessId = BusinessType.PRINTING.id,
      dateMillis = 1_700_000_000_000L,
      createdAt = 1_700_000_000_000L,
      amount = 100_000L,
      description = "Bantu modal",
    )
    val debt = DebtEntity(
      id = 5L,
      name = "Cicilan Mesin",
      initialAmount = 1_000_000L,
      scope = DebtScope.PRINTING.id,
      createdAt = 1_700_000_000_000L,
    )

    val json = BackupAndExportManager.toJson(
      configs = listOf(cfg),
      transactions = listOf(tx),
      pocketUsages = listOf(usage),
      crossSubsidies = listOf(subsidy),
      debts = listOf(debt),
    )

    val parsed = BackupAndExportManager.fromJson(json)
    assertEquals(1, parsed.configs.size)
    assertEquals(3_500_000L, parsed.configs.first().initialCapital)
    assertEquals(1, parsed.transactions.size)
    assertEquals(100_000L, parsed.transactions.first().profit)
    assertEquals(5L, parsed.pocketUsages.first().debtId)
    assertEquals(1, parsed.crossSubsidies.size)
    assertEquals(1, parsed.debts.size)

    val csv = BackupAndExportManager.transactionsToCsv(listOf(tx))
    assertTrue(csv.contains("Tanggal,Usaha,Keterangan,Omzet,Modal,Laba,Alokasi Modal,Alokasi Hutang,Alokasi Operasional,Alokasi Gaji Owner"))
    assertTrue(csv.contains("Al-Fatih Printing"))
    assertTrue(csv.contains("\"Banner, \"\"Promo\"\" - Customer: Pak Budi - QRIS - Catatan, penting\""))
    assertTrue(csv.contains("150000,50000,100000,40000,25000,20000,15000"))
  }

  @Test(expected = IllegalArgumentException::class)
  fun fromJson_invalidContentThrows() {
    BackupAndExportManager.fromJson("{\"hello\":\"world\"}")
  }
}
