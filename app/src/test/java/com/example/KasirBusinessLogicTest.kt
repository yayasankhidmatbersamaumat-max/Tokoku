package com.example

import com.example.data.local.BusinessConfigEntity
import com.example.data.local.CrossSubsidyEntity
import com.example.data.local.DebtEntity
import com.example.data.local.FinanceCalculator
import com.example.data.local.PocketUsageEntity
import com.example.data.local.ProfitSplitter
import com.example.data.local.TransactionEntity
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType
import org.junit.Assert.assertEquals
import org.junit.Test

class KasirBusinessLogicTest {

  @Test
  fun profitSplitter_exactSumForOddProfit() {
    val split = ProfitSplitter.splitProfit(
      profit = 1_333L,
      pctModal = 40,
      pctHutang = 25,
      pctOperasional = 20,
      pctGaji = 15,
    )
    assertEquals(1_333L, split.total)
  }

  @Test
  fun profitSplitter_zeroOrNegativeProfitProducesZeroAllocations() {
    val split = ProfitSplitter.splitProfit(
      profit = -5_000L,
      pctModal = 40,
      pctHutang = 25,
      pctOperasional = 20,
      pctGaji = 15,
    )
    assertEquals(0L, split.modal)
    assertEquals(0L, split.hutang)
    assertEquals(0L, split.operasional)
    assertEquals(0L, split.gaji)
  }

  @Test
  fun financeCalculator_computesKasPocketsSubsidyAndDebtCorrectly() {
    val now = 1_700_000_000_000L
    val printingConfig = BusinessConfigEntity(
      businessId = BusinessType.PRINTING.id,
      initialCapital = 1_000_000L,
      pctModal = 40,
      pctHutang = 25,
      pctOperasional = 20,
      pctGaji = 15,
    )
    val agenConfig = FinanceCalculator.defaultConfig(BusinessType.BUKU_AGEN, 2_000_000L)

    val tx = TransactionEntity(
      id = 1L,
      businessId = BusinessType.PRINTING.id,
      dateMillis = now,
      createdAt = now,
      itemName = "Banner",
      totalCost = 50_000L,
      totalRevenue = 150_000L,
      profit = 100_000L,
      paymentMethod = PaymentMethod.TUNAI.id,
      pctModal = 40,
      pctHutang = 25,
      pctOperasional = 20,
      pctGaji = 15,
      allocModal = 40_000L,
      allocHutang = 25_000L,
      allocOperasional = 20_000L,
      allocGaji = 15_000L,
    )

    val debt = DebtEntity(
      id = 10L,
      name = "Cicilan Mesin",
      initialAmount = 200_000L,
      scope = DebtScope.PRINTING.id,
      createdAt = now,
    )

    val usage = PocketUsageEntity(
      id = 20L,
      businessId = BusinessType.PRINTING.id,
      pocketType = PocketType.HUTANG.id,
      dateMillis = now,
      createdAt = now,
      amount = 15_000L,
      description = "Bayar cicilan",
      debtId = 10L,
    )

    val subsidy = CrossSubsidyEntity(
      id = 30L,
      fromBusinessId = BusinessType.BUKU_AGEN.id,
      toBusinessId = BusinessType.PRINTING.id,
      dateMillis = now,
      createdAt = now,
      amount = 300_000L,
      description = "Bantu modal",
    )

    val printingState = FinanceCalculator.computeBusinessState(
      type = BusinessType.PRINTING,
      config = printingConfig,
      allTransactions = listOf(tx),
      allUsages = listOf(usage),
      allSubsidies = listOf(subsidy),
      nowMillis = now,
    )
    val agenState = FinanceCalculator.computeBusinessState(
      type = BusinessType.BUKU_AGEN,
      config = agenConfig,
      allTransactions = listOf(tx),
      allUsages = listOf(usage),
      allSubsidies = listOf(subsidy),
      nowMillis = now,
    )

    // Printing Kas = 1.000.000 + 50.000 (modal pokok kembali) + 40.000 (alloc modal) + 300.000 (subsidi masuk) = 1.390.000
    assertEquals(1_390_000L, printingState.kasUsaha)
    assertEquals(40_000L, printingState.saldoModal)
    assertEquals(10_000L, printingState.saldoHutang)
    assertEquals(20_000L, printingState.saldoOperasional)
    assertEquals(15_000L, printingState.saldoGaji)

    // Agen Kas = 2.000.000 - 300.000 (subsidi keluar) = 1.700.000, profit untouched = 0
    assertEquals(1_700_000L, agenState.kasUsaha)
    assertEquals(0L, agenState.labaHariIni)

    // Debt remaining = 200.000 - 15.000 = 185.000
    val debts = FinanceCalculator.computeDebts(listOf(debt), listOf(usage))
    assertEquals(185_000L, debts.first().remainingAmount)
  }
}
