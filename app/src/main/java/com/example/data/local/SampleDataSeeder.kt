package com.example.data.local

import com.example.data.model.AgenTxType
import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.PaymentMethod
import com.example.data.model.PocketType

object SampleDataSeeder {
  const val SAMPLE_INITIAL_PRINTING = 3_500_000L
  const val SAMPLE_INITIAL_ASYIFA = 2_500_000L
  const val SAMPLE_INITIAL_AGEN = 5_000_000L

  fun defaultConfigs(withSampleInitialCapital: Boolean): List<BusinessConfigEntity> = listOf(
    FinanceCalculator.defaultConfig(
      BusinessType.PRINTING,
      if (withSampleInitialCapital) SAMPLE_INITIAL_PRINTING else 0L
    ),
    FinanceCalculator.defaultConfig(
      BusinessType.ASYIFA,
      if (withSampleInitialCapital) SAMPLE_INITIAL_ASYIFA else 0L
    ),
    FinanceCalculator.defaultConfig(
      BusinessType.BUKU_AGEN,
      if (withSampleInitialCapital) SAMPLE_INITIAL_AGEN else 0L
    ),
  )

  fun sampleInitialCapitalFor(business: BusinessType): Long = when (business) {
    BusinessType.PRINTING -> SAMPLE_INITIAL_PRINTING
    BusinessType.ASYIFA -> SAMPLE_INITIAL_ASYIFA
    BusinessType.BUKU_AGEN -> SAMPLE_INITIAL_AGEN
  }

  fun sampleTransactions(nowMillis: Long = System.currentTimeMillis()): List<TransactionEntity> {
    val today = DateUtilsId.startOfTodayMillis(nowMillis) + 9 * 3600_000L
    val todayAfternoon = DateUtilsId.startOfTodayMillis(nowMillis) + 13 * 3600_000L
    val oneDayAgo = DateUtilsId.daysAgoMillis(1, nowMillis)
    val twoDaysAgo = DateUtilsId.daysAgoMillis(2, nowMillis)
    val threeDaysAgo = DateUtilsId.daysAgoMillis(3, nowMillis)
    val fourDaysAgo = DateUtilsId.daysAgoMillis(4, nowMillis)

    fun makeTx(
      business: BusinessType,
      dateMillis: Long,
      itemName: String,
      customerName: String = "",
      quantity: Int = 1,
      unitCost: Long = 0,
      unitSellPrice: Long = 0,
      agenType: String = "",
      nominalAmount: Long = 0,
      totalCost: Long,
      totalRevenue: Long,
      profit: Long,
      paymentMethod: PaymentMethod,
      notes: String,
    ): TransactionEntity {
      val split = ProfitSplitter.splitProfit(
        profit = profit,
        pctModal = business.defaultPctModal,
        pctHutang = business.defaultPctHutang,
        pctOperasional = business.defaultPctOperasional,
        pctGaji = business.defaultPctGaji,
      )
      return TransactionEntity(
        businessId = business.id,
        dateMillis = dateMillis,
        createdAt = dateMillis,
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
        paymentMethod = paymentMethod.id,
        notes = notes,
        pctModal = business.defaultPctModal,
        pctHutang = business.defaultPctHutang,
        pctOperasional = business.defaultPctOperasional,
        pctGaji = business.defaultPctGaji,
        allocModal = split.modal,
        allocHutang = split.hutang,
        allocOperasional = split.operasional,
        allocGaji = split.gaji,
        isSample = true,
      )
    }

    return listOf(
      // Al-Fatih Printing
      makeTx(
        business = BusinessType.PRINTING,
        dateMillis = today,
        itemName = "Cetak Banner 3x1m",
        customerName = "Pak Budi",
        totalCost = 55_000L,
        totalRevenue = 135_000L,
        profit = 80_000L,
        paymentMethod = PaymentMethod.QRIS,
        notes = "Spanduk warung makan",
      ),
      makeTx(
        business = BusinessType.PRINTING,
        dateMillis = todayAfternoon,
        itemName = "Print Warna & Jilid Softcover",
        customerName = "Rina",
        totalCost = 25_000L,
        totalRevenue = 85_000L,
        profit = 60_000L,
        paymentMethod = PaymentMethod.TUNAI,
        notes = "2 rangkap laporan",
      ),
      makeTx(
        business = BusinessType.PRINTING,
        dateMillis = threeDaysAgo,
        itemName = "Stiker Vinyl Potong 100 pcs",
        customerName = "Bu Siti",
        totalCost = 100_000L,
        totalRevenue = 250_000L,
        profit = 150_000L,
        paymentMethod = PaymentMethod.TRANSFER,
        notes = "Label kemasan kue",
      ),

      // Asyifa Collection and Craft
      makeTx(
        business = BusinessType.ASYIFA,
        dateMillis = today,
        itemName = "Gantungan Kunci Rajut",
        quantity = 5,
        unitCost = 8_000L,
        unitSellPrice = 18_000L,
        totalCost = 40_000L,
        totalRevenue = 90_000L,
        profit = 50_000L,
        paymentMethod = PaymentMethod.TUNAI,
        notes = "Motif bunga pastel",
      ),
      makeTx(
        business = BusinessType.ASYIFA,
        dateMillis = oneDayAgo,
        itemName = "Tas Totebag Kanvas Lukis",
        quantity = 3,
        unitCost = 35_000L,
        unitSellPrice = 75_000L,
        totalCost = 105_000L,
        totalRevenue = 225_000L,
        profit = 120_000L,
        paymentMethod = PaymentMethod.QRIS,
        notes = "Order seragam pengajian",
      ),
      makeTx(
        business = BusinessType.ASYIFA,
        dateMillis = fourDaysAgo,
        itemName = "Buket Bunga Satin",
        quantity = 2,
        unitCost = 45_000L,
        unitSellPrice = 110_000L,
        totalCost = 90_000L,
        totalRevenue = 220_000L,
        profit = 130_000L,
        paymentMethod = PaymentMethod.TRANSFER,
        notes = "Hadiah wisuda",
      ),

      // Buku Agen
      makeTx(
        business = BusinessType.BUKU_AGEN,
        dateMillis = today,
        itemName = AgenTxType.TOKEN_PLN.label,
        agenType = AgenTxType.TOKEN_PLN.label,
        nominalAmount = 100_000L,
        totalCost = 100_500L,
        totalRevenue = 103_500L,
        profit = 3_000L,
        paymentMethod = PaymentMethod.TUNAI,
        notes = "ID Pel 5412xxxx",
      ),
      makeTx(
        business = BusinessType.BUKU_AGEN,
        dateMillis = todayAfternoon,
        itemName = AgenTxType.TOPUP_EWALLET.label,
        agenType = AgenTxType.TOPUP_EWALLET.label,
        nominalAmount = 200_000L,
        totalCost = 200_000L,
        totalRevenue = 204_000L,
        profit = 4_000L,
        paymentMethod = PaymentMethod.TUNAI,
        notes = "Top up DANA",
      ),
      makeTx(
        business = BusinessType.BUKU_AGEN,
        dateMillis = twoDaysAgo,
        itemName = AgenTxType.TRANSFER.label,
        agenType = AgenTxType.TRANSFER.label,
        nominalAmount = 1_000_000L,
        totalCost = 1_000_000L,
        totalRevenue = 1_010_000L,
        profit = 10_000L,
        paymentMethod = PaymentMethod.TUNAI,
        notes = "Transfer BRI",
      ),
      makeTx(
        business = BusinessType.BUKU_AGEN,
        dateMillis = fourDaysAgo,
        itemName = AgenTxType.PAKET_DATA.label,
        agenType = AgenTxType.PAKET_DATA.label,
        nominalAmount = 55_000L,
        totalCost = 53_000L,
        totalRevenue = 58_000L,
        profit = 5_000L,
        paymentMethod = PaymentMethod.QRIS,
        notes = "Telkomsel 15GB",
      ),
    )
  }

  fun sampleDebts(nowMillis: Long = System.currentTimeMillis()): List<DebtEntity> = listOf(
    DebtEntity(
      name = "Cicilan Mesin Cetak Banner",
      initialAmount = 2_500_000L,
      scope = DebtScope.PRINTING.id,
      notes = "Angsuran bulanan peralatan cetak",
      createdAt = DateUtilsId.daysAgoMillis(10, nowMillis),
      isSample = true,
    ),
    DebtEntity(
      name = "Kulakan Bahan Craft & Benang",
      initialAmount = 800_000L,
      scope = DebtScope.ASYIFA.id,
      notes = "Tempo supplier grosir",
      createdAt = DateUtilsId.daysAgoMillis(7, nowMillis),
      isSample = true,
    ),
    DebtEntity(
      name = "Tambahan Saldo Agen",
      initialAmount = 1_500_000L,
      scope = DebtScope.GABUNGAN.id,
      notes = "Pinjaman modal kerja keluarga",
      createdAt = DateUtilsId.daysAgoMillis(12, nowMillis),
      isSample = true,
    ),
  )

  fun samplePocketUsages(
    printingDebtId: Long?,
    nowMillis: Long = System.currentTimeMillis(),
  ): List<PocketUsageEntity> = listOf(
    PocketUsageEntity(
      businessId = BusinessType.PRINTING.id,
      pocketType = PocketType.OPERASIONAL.id,
      dateMillis = DateUtilsId.daysAgoMillis(1, nowMillis),
      createdAt = DateUtilsId.daysAgoMillis(1, nowMillis),
      amount = 30_000L,
      description = "Patungan listrik & WiFi toko",
      debtId = null,
      isSample = true,
    ),
    PocketUsageEntity(
      businessId = BusinessType.PRINTING.id,
      pocketType = PocketType.HUTANG.id,
      dateMillis = DateUtilsId.startOfTodayMillis(nowMillis) + 10 * 3600_000L,
      createdAt = DateUtilsId.startOfTodayMillis(nowMillis) + 10 * 3600_000L,
      amount = 50_000L,
      description = "Cicilan mesin cetak banner",
      debtId = printingDebtId,
      isSample = true,
    ),
    PocketUsageEntity(
      businessId = BusinessType.ASYIFA.id,
      pocketType = PocketType.GAJI.id,
      dateMillis = DateUtilsId.startOfTodayMillis(nowMillis) + 12 * 3600_000L,
      createdAt = DateUtilsId.startOfTodayMillis(nowMillis) + 12 * 3600_000L,
      amount = 25_000L,
      description = "Ambil gaji owner",
      debtId = null,
      isSample = true,
    ),
  )

  fun sampleCrossSubsidies(nowMillis: Long = System.currentTimeMillis()): List<CrossSubsidyEntity> = listOf(
    CrossSubsidyEntity(
      fromBusinessId = BusinessType.BUKU_AGEN.id,
      toBusinessId = BusinessType.PRINTING.id,
      dateMillis = DateUtilsId.daysAgoMillis(2, nowMillis),
      createdAt = DateUtilsId.daysAgoMillis(2, nowMillis),
      amount = 300_000L,
      description = "Bantu modal beli bahan banner & kertas",
      isSample = true,
    ),
  )
}
