package com.example.data.model

enum class BusinessType(
  val id: String,
  val displayName: String,
  val shortName: String,
  val defaultPctModal: Int,
  val defaultPctHutang: Int,
  val defaultPctOperasional: Int,
  val defaultPctGaji: Int,
) {
  PRINTING(
    id = "PRINTING",
    displayName = "Al-Fatih Printing",
    shortName = "Printing",
    defaultPctModal = 40,
    defaultPctHutang = 25,
    defaultPctOperasional = 20,
    defaultPctGaji = 15,
  ),
  ASYIFA(
    id = "ASYIFA",
    displayName = "Asyifa Collection and Craft",
    shortName = "Asyifa",
    defaultPctModal = 50,
    defaultPctHutang = 20,
    defaultPctOperasional = 15,
    defaultPctGaji = 15,
  ),
  BUKU_AGEN(
    id = "BUKU_AGEN",
    displayName = "Buku Agen",
    shortName = "Buku Agen",
    defaultPctModal = 60,
    defaultPctHutang = 20,
    defaultPctOperasional = 10,
    defaultPctGaji = 10,
  );

  companion object {
    fun fromId(id: String): BusinessType =
      entries.firstOrNull { it.id == id } ?: PRINTING
  }
}

enum class PocketType(val id: String, val label: String, val usageHint: String) {
  MODAL("MODAL", "Modal Usaha", "Beli bahan, stok barang, atau top-up saldo"),
  HUTANG("HUTANG", "Pembayaran Hutang", "Bayar cicilan atau hutang usaha"),
  OPERASIONAL("OPERASIONAL", "Operasional Toko", "Listrik, WiFi, sewa, kemasan, transportasi"),
  GAJI("GAJI", "Gaji Owner", "Ambil gaji atau keperluan owner");

  companion object {
    fun fromId(id: String): PocketType =
      entries.firstOrNull { it.id == id } ?: MODAL
  }
}

enum class PaymentMethod(val id: String, val label: String) {
  TUNAI("TUNAI", "Tunai"),
  TRANSFER("TRANSFER", "Transfer"),
  QRIS("QRIS", "QRIS");

  companion object {
    fun fromId(id: String): PaymentMethod =
      entries.firstOrNull { it.id == id } ?: TUNAI
  }
}

enum class AgenTxType(val label: String) {
  PULSA("Pulsa"),
  PAKET_DATA("Paket Data"),
  TOKEN_PLN("Token PLN"),
  TRANSFER("Transfer"),
  TARIK_TUNAI("Tarik Tunai"),
  TOPUP_EWALLET("Top Up E-Wallet"),
  PPOB("PPOB"),
  LAINNYA("Lainnya");

  companion object {
    fun fromLabel(label: String): AgenTxType =
      entries.firstOrNull { it.label == label } ?: PULSA
  }
}

enum class DebtScope(val id: String, val label: String) {
  PRINTING("PRINTING", "Al-Fatih Printing"),
  ASYIFA("ASYIFA", "Asyifa Collection and Craft"),
  BUKU_AGEN("BUKU_AGEN", "Buku Agen"),
  GABUNGAN("GABUNGAN", "Gabungan");

  companion object {
    fun fromId(id: String): DebtScope =
      entries.firstOrNull { it.id == id } ?: GABUNGAN
  }
}

enum class HistoryFilter(val label: String) {
  TODAY("Hari Ini"),
  WEEK("Minggu Ini"),
  MONTH("Bulan Ini"),
  ALL("Semua"),
}
