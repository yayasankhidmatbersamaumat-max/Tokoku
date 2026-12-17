package com.example.data.local

import com.example.data.model.BusinessType
import com.example.data.model.DebtScope
import com.example.data.model.HistoryFilter
import com.example.data.model.PocketType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class PocketAllocation(
  val modal: Long,
  val hutang: Long,
  val operasional: Long,
  val gaji: Long,
) {
  val total: Long get() = modal + hutang + operasional + gaji
}

object ProfitSplitter {
  fun splitProfit(
    profit: Long,
    pctModal: Int,
    pctHutang: Int,
    pctOperasional: Int,
    pctGaji: Int,
  ): PocketAllocation {
    if (profit <= 0L) {
      return PocketAllocation(0L, 0L, 0L, 0L)
    }
    var modal = (profit * pctModal) / 100L
    var hutang = (profit * pctHutang) / 100L
    var operasional = (profit * pctOperasional) / 100L
    var gaji = (profit * pctGaji) / 100L

    val remainder = profit - (modal + hutang + operasional + gaji)
    if (remainder != 0L) {
      // Assign integer rounding remainder to the largest non-zero bucket
      val maxIndex = listOf(pctModal, pctHutang, pctOperasional, pctGaji)
        .withIndex()
        .maxByOrNull { it.value }
        ?.index ?: 0
      when (maxIndex) {
        0 -> modal += remainder
        1 -> hutang += remainder
        2 -> operasional += remainder
        else -> gaji += remainder
      }
    }
    return PocketAllocation(modal, hutang, operasional, gaji)
  }
}

data class PeriodReportSummary(
  val omzet: Long,
  val totalModalPokok: Long,
  val labaBersih: Long,
  val allocModal: Long,
  val allocHutang: Long,
  val allocOperasional: Long,
  val allocGaji: Long,
  val transactionCount: Int,
)

data class BusinessComputedState(
  val business: BusinessType,
  val config: BusinessConfigEntity,
  val kasUsaha: Long,
  val totalModalPokok: Long,
  val saldoModal: Long,
  val saldoHutang: Long,
  val saldoOperasional: Long,
  val saldoGaji: Long,
  val totalSubsidiMasuk: Long,
  val totalSubsidiKeluar: Long,
  val labaHariIni: Long,
  val labaBulanIni: Long,
  val omzetHariIni: Long,
  val omzetBulanIni: Long,
) {
  fun pocketBalance(pocket: PocketType): Long = when (pocket) {
    PocketType.MODAL -> saldoModal
    PocketType.HUTANG -> saldoHutang
    PocketType.OPERASIONAL -> saldoOperasional
    PocketType.GAJI -> saldoGaji
  }
}

data class DebtWithStatus(
  val entity: DebtEntity,
  val paidAmount: Long,
  val remainingAmount: Long,
) {
  val isPaidOff: Boolean get() = remainingAmount <= 0L
}

data class DashboardSummary(
  val totalKasGabungan: Long,
  val totalLabaHariIni: Long,
  val totalLabaBulanIni: Long,
  val totalSaldoModal: Long,
  val totalSaldoHutang: Long,
  val totalSaldoOperasional: Long,
  val totalSaldoGaji: Long,
  val totalSisaHutang: Long,
)

object DateUtilsId {
  private val localeId = Locale("in", "ID")

  fun startOfTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = nowMillis
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun endOfTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = startOfTodayMillis(nowMillis)
    cal.add(Calendar.DAY_OF_YEAR, 1)
    cal.add(Calendar.MILLISECOND, -1)
    return cal.timeInMillis
  }

  fun startOfWeekMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = nowMillis
    cal.firstDayOfWeek = Calendar.MONDAY
    cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    // If today is Sunday and Calendar shifted forward in some locales, normalize back 7 days
    if (cal.timeInMillis > nowMillis) {
      cal.add(Calendar.DAY_OF_YEAR, -7)
    }
    return cal.timeInMillis
  }

  fun startOfMonthMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = nowMillis
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  fun matchesFilter(
    dateMillis: Long,
    filter: HistoryFilter,
    nowMillis: Long = System.currentTimeMillis(),
  ): Boolean {
    return when (filter) {
      HistoryFilter.TODAY -> dateMillis in startOfTodayMillis(nowMillis)..endOfTodayMillis(nowMillis)
      HistoryFilter.WEEK -> dateMillis >= startOfWeekMillis(nowMillis) && dateMillis <= endOfTodayMillis(nowMillis)
      HistoryFilter.MONTH -> dateMillis >= startOfMonthMillis(nowMillis) && dateMillis <= endOfTodayMillis(nowMillis)
      HistoryFilter.ALL -> true
    }
  }

  fun formatDateShort(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", localeId)
    return sdf.format(Date(millis))
  }

  fun formatDateFull(millis: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", localeId)
    return sdf.format(Date(millis))
  }

  fun daysAgoMillis(days: Int, nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = startOfTodayMillis(nowMillis)
    cal.add(Calendar.DAY_OF_YEAR, -days)
    cal.set(Calendar.HOUR_OF_DAY, 10)
    return cal.timeInMillis
  }
}

object RupiahFormatter {
  private val nf = NumberFormat.getIntegerInstance(Locale("in", "ID"))

  fun format(amount: Long): String {
    val prefix = if (amount < 0L) "-Rp " else "Rp "
    return prefix + nf.format(abs(amount))
  }

  fun formatCompact(amount: Long): String {
    val sign = if (amount < 0L) "-" else ""
    val v = abs(amount)
    return when {
      v >= 1_000_000_000L -> "${sign}Rp ${String.format(Locale("in", "ID"), "%.1f", v / 1_000_000_000.0)}M"
      v >= 1_000_000L -> "${sign}Rp ${String.format(Locale("in", "ID"), "%.1f", v / 1_000_000.0)}jt"
      v >= 1_000L -> "${sign}Rp ${v / 1_000L}rb"
      else -> "${sign}Rp $v"
    }
  }

  fun parseDigits(input: String): Long {
    val digits = input.filter { it.isDigit() }
    return digits.toLongOrNull() ?: 0L
  }
}

object FinanceCalculator {
  fun defaultConfig(type: BusinessType, initialCapital: Long = 0L): BusinessConfigEntity =
    BusinessConfigEntity(
      businessId = type.id,
      initialCapital = initialCapital,
      pctModal = type.defaultPctModal,
      pctHutang = type.defaultPctHutang,
      pctOperasional = type.defaultPctOperasional,
      pctGaji = type.defaultPctGaji,
    )

  fun computeBusinessState(
    type: BusinessType,
    config: BusinessConfigEntity,
    allTransactions: List<TransactionEntity>,
    allUsages: List<PocketUsageEntity>,
    allSubsidies: List<CrossSubsidyEntity>,
    nowMillis: Long = System.currentTimeMillis(),
  ): BusinessComputedState {
    val txs = allTransactions.filter { it.businessId == type.id }
    val usages = allUsages.filter { it.businessId == type.id }

    val allocModalTotal = txs.sumOf { it.allocModal }
    val allocHutangTotal = txs.sumOf { it.allocHutang }
    val allocOpsTotal = txs.sumOf { it.allocOperasional }
    val allocGajiTotal = txs.sumOf { it.allocGaji }

    val usedModal = usages.filter { it.pocketType == PocketType.MODAL.id }.sumOf { it.amount }
    val usedHutang = usages.filter { it.pocketType == PocketType.HUTANG.id }.sumOf { it.amount }
    val usedOps = usages.filter { it.pocketType == PocketType.OPERASIONAL.id }.sumOf { it.amount }
    val usedGaji = usages.filter { it.pocketType == PocketType.GAJI.id }.sumOf { it.amount }

    val saldoModal = allocModalTotal - usedModal
    val saldoHutang = allocHutangTotal - usedHutang
    val saldoOps = allocOpsTotal - usedOps
    val saldoGaji = allocGajiTotal - usedGaji

    val totalModalPokok = txs.sumOf { it.totalCost }
    val subsidiMasuk = allSubsidies.filter { it.toBusinessId == type.id }.sumOf { it.amount }
    val subsidiKeluar = allSubsidies.filter { it.fromBusinessId == type.id }.sumOf { it.amount }

    // Kas Usaha = Modal Awal + Modal Pokok kembali utuh ke kas + Saldo Kantong Modal Usaha (alokasi modal - pemakaian modal) + Subsidi Masuk - Subsidi Keluar
    val kasUsaha = config.initialCapital + totalModalPokok + saldoModal + subsidiMasuk - subsidiKeluar

    val todayTxs = txs.filter { DateUtilsId.matchesFilter(it.dateMillis, HistoryFilter.TODAY, nowMillis) }
    val monthTxs = txs.filter { DateUtilsId.matchesFilter(it.dateMillis, HistoryFilter.MONTH, nowMillis) }

    return BusinessComputedState(
      business = type,
      config = config,
      kasUsaha = kasUsaha,
      totalModalPokok = totalModalPokok,
      saldoModal = saldoModal,
      saldoHutang = saldoHutang,
      saldoOperasional = saldoOps,
      saldoGaji = saldoGaji,
      totalSubsidiMasuk = subsidiMasuk,
      totalSubsidiKeluar = subsidiKeluar,
      labaHariIni = todayTxs.sumOf { it.profit },
      labaBulanIni = monthTxs.sumOf { it.profit },
      omzetHariIni = todayTxs.sumOf { it.totalRevenue },
      omzetBulanIni = monthTxs.sumOf { it.totalRevenue },
    )
  }

  fun computePeriodReport(
    business: BusinessType,
    filter: HistoryFilter,
    allTransactions: List<TransactionEntity>,
    nowMillis: Long = System.currentTimeMillis(),
  ): PeriodReportSummary {
    val filtered = allTransactions.filter {
      it.businessId == business.id && DateUtilsId.matchesFilter(it.dateMillis, filter, nowMillis)
    }
    return PeriodReportSummary(
      omzet = filtered.sumOf { it.totalRevenue },
      totalModalPokok = filtered.sumOf { it.totalCost },
      labaBersih = filtered.sumOf { it.profit },
      allocModal = filtered.sumOf { it.allocModal },
      allocHutang = filtered.sumOf { it.allocHutang },
      allocOperasional = filtered.sumOf { it.allocOperasional },
      allocGaji = filtered.sumOf { it.allocGaji },
      transactionCount = filtered.size,
    )
  }

  fun computeDebts(
    debts: List<DebtEntity>,
    usages: List<PocketUsageEntity>,
  ): List<DebtWithStatus> {
    return debts.map { debt ->
      val paid = usages.filter { it.debtId == debt.id }.sumOf { it.amount }
      val remaining = (debt.initialAmount - paid).coerceAtLeast(0L)
      DebtWithStatus(
        entity = debt,
        paidAmount = paid,
        remainingAmount = remaining,
      )
    }
  }

  fun computeDashboard(
    businessStates: Map<BusinessType, BusinessComputedState>,
    debts: List<DebtWithStatus>,
  ): DashboardSummary {
    val list = businessStates.values
    return DashboardSummary(
      totalKasGabungan = list.sumOf { it.kasUsaha },
      totalLabaHariIni = list.sumOf { it.labaHariIni },
      totalLabaBulanIni = list.sumOf { it.labaBulanIni },
      totalSaldoModal = list.sumOf { it.saldoModal },
      totalSaldoHutang = list.sumOf { it.saldoHutang },
      totalSaldoOperasional = list.sumOf { it.saldoOperasional },
      totalSaldoGaji = list.sumOf { it.saldoGaji },
      totalSisaHutang = debts.sumOf { it.remainingAmount },
    )
  }

  fun eligibleDebtsForBusiness(
    business: BusinessType,
    debts: List<DebtWithStatus>,
  ): List<DebtWithStatus> {
    return debts.filter {
      !it.isPaidOff && (it.entity.scope == business.id || it.entity.scope == DebtScope.GABUNGAN.id)
    }
  }
}
