package com.example.data.local

import com.example.data.model.BusinessType
import com.example.data.model.PaymentMethod
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupPayload(
  val version: Int,
  val exportedAt: Long,
  val configs: List<BusinessConfigEntity>,
  val transactions: List<TransactionEntity>,
  val pocketUsages: List<PocketUsageEntity>,
  val crossSubsidies: List<CrossSubsidyEntity>,
  val debts: List<DebtEntity>,
)

object BackupAndExportManager {
  private const val BACKUP_VERSION = 1

  fun generateBackupFileName(nowMillis: Long = System.currentTimeMillis()): String {
    val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    return "kasir-3-usaha-$dateStr.json"
  }

  fun generateCsvFileName(nowMillis: Long = System.currentTimeMillis()): String {
    val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    return "laporan-kasir-3-usaha-$dateStr.csv"
  }

  fun toJson(
    configs: List<BusinessConfigEntity>,
    transactions: List<TransactionEntity>,
    pocketUsages: List<PocketUsageEntity>,
    crossSubsidies: List<CrossSubsidyEntity>,
    debts: List<DebtEntity>,
    nowMillis: Long = System.currentTimeMillis(),
  ): String {
    val root = JSONObject().apply {
      put("app", "Kasir 3 Usaha")
      put("version", BACKUP_VERSION)
      put("exportedAt", nowMillis)

      put("configs", JSONArray().apply {
        configs.forEach { c ->
          put(JSONObject().apply {
            put("businessId", c.businessId)
            put("initialCapital", c.initialCapital)
            put("pctModal", c.pctModal)
            put("pctHutang", c.pctHutang)
            put("pctOperasional", c.pctOperasional)
            put("pctGaji", c.pctGaji)
          })
        }
      })

      put("transactions", JSONArray().apply {
        transactions.forEach { t ->
          put(JSONObject().apply {
            put("id", t.id)
            put("businessId", t.businessId)
            put("dateMillis", t.dateMillis)
            put("createdAt", t.createdAt)
            put("itemName", t.itemName)
            put("customerName", t.customerName)
            put("quantity", t.quantity)
            put("unitCost", t.unitCost)
            put("unitSellPrice", t.unitSellPrice)
            put("agenType", t.agenType)
            put("nominalAmount", t.nominalAmount)
            put("totalCost", t.totalCost)
            put("totalRevenue", t.totalRevenue)
            put("profit", t.profit)
            put("paymentMethod", t.paymentMethod)
            put("notes", t.notes)
            put("pctModal", t.pctModal)
            put("pctHutang", t.pctHutang)
            put("pctOperasional", t.pctOperasional)
            put("pctGaji", t.pctGaji)
            put("allocModal", t.allocModal)
            put("allocHutang", t.allocHutang)
            put("allocOperasional", t.allocOperasional)
            put("allocGaji", t.allocGaji)
            put("isSample", t.isSample)
          })
        }
      })

      put("pocketUsages", JSONArray().apply {
        pocketUsages.forEach { u ->
          put(JSONObject().apply {
            put("id", u.id)
            put("businessId", u.businessId)
            put("pocketType", u.pocketType)
            put("dateMillis", u.dateMillis)
            put("createdAt", u.createdAt)
            put("amount", u.amount)
            put("description", u.description)
            if (u.debtId != null) put("debtId", u.debtId) else put("debtId", JSONObject.NULL)
            put("isSample", u.isSample)
          })
        }
      })

      put("crossSubsidies", JSONArray().apply {
        crossSubsidies.forEach { s ->
          put(JSONObject().apply {
            put("id", s.id)
            put("fromBusinessId", s.fromBusinessId)
            put("toBusinessId", s.toBusinessId)
            put("dateMillis", s.dateMillis)
            put("createdAt", s.createdAt)
            put("amount", s.amount)
            put("description", s.description)
            put("isSample", s.isSample)
          })
        }
      })

      put("debts", JSONArray().apply {
        debts.forEach { d ->
          put(JSONObject().apply {
            put("id", d.id)
            put("name", d.name)
            put("initialAmount", d.initialAmount)
            put("scope", d.scope)
            put("notes", d.notes)
            put("createdAt", d.createdAt)
            put("isSample", d.isSample)
          })
        }
      })
    }
    return root.toString(2)
  }

  fun fromJson(jsonString: String): BackupPayload {
    val trimmed = jsonString.trim()
    if (trimmed.isEmpty()) {
      throw IllegalArgumentException("File backup kosong.")
    }
    val root = try {
      JSONObject(trimmed)
    } catch (e: Exception) {
      throw IllegalArgumentException("Format file bukan JSON yang valid.")
    }

    if (!root.has("configs") || !root.has("transactions")) {
      throw IllegalArgumentException("File JSON bukan backup Kasir 3 Usaha yang valid.")
    }

    val version = root.optInt("version", 1)
    val exportedAt = root.optLong("exportedAt", System.currentTimeMillis())

    val configsArr = root.getJSONArray("configs")
    val configs = mutableListOf<BusinessConfigEntity>()
    for (i in 0 until configsArr.length()) {
      val obj = configsArr.getJSONObject(i)
      val bizId = obj.getString("businessId")
      val pctModal = obj.getInt("pctModal")
      val pctHutang = obj.getInt("pctHutang")
      val pctOps = obj.getInt("pctOperasional")
      val pctGaji = obj.getInt("pctGaji")
      if (pctModal + pctHutang + pctOps + pctGaji != 100) {
        throw IllegalArgumentException("Persentase konfigurasi pada backup tidak berjumlah 100%.")
      }
      configs.add(
        BusinessConfigEntity(
          businessId = bizId,
          initialCapital = obj.getLong("initialCapital"),
          pctModal = pctModal,
          pctHutang = pctHutang,
          pctOperasional = pctOps,
          pctGaji = pctGaji,
        )
      )
    }

    val txArr = root.getJSONArray("transactions")
    val transactions = mutableListOf<TransactionEntity>()
    for (i in 0 until txArr.length()) {
      val obj = txArr.getJSONObject(i)
      transactions.add(
        TransactionEntity(
          id = obj.optLong("id", 0L),
          businessId = obj.getString("businessId"),
          dateMillis = obj.getLong("dateMillis"),
          createdAt = obj.optLong("createdAt", obj.getLong("dateMillis")),
          itemName = obj.getString("itemName"),
          customerName = obj.optString("customerName", ""),
          quantity = obj.optInt("quantity", 1),
          unitCost = obj.optLong("unitCost", 0L),
          unitSellPrice = obj.optLong("unitSellPrice", 0L),
          agenType = obj.optString("agenType", ""),
          nominalAmount = obj.optLong("nominalAmount", 0L),
          totalCost = obj.getLong("totalCost"),
          totalRevenue = obj.getLong("totalRevenue"),
          profit = obj.getLong("profit"),
          paymentMethod = obj.optString("paymentMethod", PaymentMethod.TUNAI.id),
          notes = obj.optString("notes", ""),
          pctModal = obj.getInt("pctModal"),
          pctHutang = obj.getInt("pctHutang"),
          pctOperasional = obj.getInt("pctOperasional"),
          pctGaji = obj.getInt("pctGaji"),
          allocModal = obj.getLong("allocModal"),
          allocHutang = obj.getLong("allocHutang"),
          allocOperasional = obj.getLong("allocOperasional"),
          allocGaji = obj.getLong("allocGaji"),
          isSample = obj.optBoolean("isSample", false),
        )
      )
    }

    val usagesArr = root.optJSONArray("pocketUsages") ?: JSONArray()
    val pocketUsages = mutableListOf<PocketUsageEntity>()
    for (i in 0 until usagesArr.length()) {
      val obj = usagesArr.getJSONObject(i)
      val debtId = if (obj.isNull("debtId")) null else obj.optLong("debtId").takeIf { it > 0L }
      pocketUsages.add(
        PocketUsageEntity(
          id = obj.optLong("id", 0L),
          businessId = obj.getString("businessId"),
          pocketType = obj.getString("pocketType"),
          dateMillis = obj.getLong("dateMillis"),
          createdAt = obj.optLong("createdAt", obj.getLong("dateMillis")),
          amount = obj.getLong("amount"),
          description = obj.getString("description"),
          debtId = debtId,
          isSample = obj.optBoolean("isSample", false),
        )
      )
    }

    val subsidiesArr = root.optJSONArray("crossSubsidies") ?: JSONArray()
    val crossSubsidies = mutableListOf<CrossSubsidyEntity>()
    for (i in 0 until subsidiesArr.length()) {
      val obj = subsidiesArr.getJSONObject(i)
      crossSubsidies.add(
        CrossSubsidyEntity(
          id = obj.optLong("id", 0L),
          fromBusinessId = obj.getString("fromBusinessId"),
          toBusinessId = obj.getString("toBusinessId"),
          dateMillis = obj.getLong("dateMillis"),
          createdAt = obj.optLong("createdAt", obj.getLong("dateMillis")),
          amount = obj.getLong("amount"),
          description = obj.getString("description"),
          isSample = obj.optBoolean("isSample", false),
        )
      )
    }

    val debtsArr = root.optJSONArray("debts") ?: JSONArray()
    val debts = mutableListOf<DebtEntity>()
    for (i in 0 until debtsArr.length()) {
      val obj = debtsArr.getJSONObject(i)
      debts.add(
        DebtEntity(
          id = obj.optLong("id", 0L),
          name = obj.getString("name"),
          initialAmount = obj.getLong("initialAmount"),
          scope = obj.getString("scope"),
          notes = obj.optString("notes", ""),
          createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
          isSample = obj.optBoolean("isSample", false),
        )
      )
    }

    return BackupPayload(
      version = version,
      exportedAt = exportedAt,
      configs = configs,
      transactions = transactions,
      pocketUsages = pocketUsages,
      crossSubsidies = crossSubsidies,
      debts = debts,
    )
  }

  fun transactionsToCsv(transactions: List<TransactionEntity>): String {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("in", "ID"))
    val sb = StringBuilder()
    // UTF-8 BOM for clean Excel opening
    sb.append('\uFEFF')
    sb.append("Tanggal,Usaha,Keterangan,Omzet,Modal,Laba,Alokasi Modal,Alokasi Hutang,Alokasi Operasional,Alokasi Gaji Owner\n")

    transactions
      .sortedWith(compareByDescending<TransactionEntity> { it.dateMillis }.thenByDescending { it.createdAt })
      .forEach { tx ->
        val tanggal = dateFormat.format(Date(tx.dateMillis))
        val usaha = BusinessType.fromId(tx.businessId).displayName
        val detailParts = buildList {
          val qtySuffix = if (tx.quantity > 1) " (${tx.quantity} pcs)" else ""
          add("${tx.itemName}$qtySuffix")
          if (tx.customerName.isNotBlank()) add("Customer: ${tx.customerName}")
          add(PaymentMethod.fromId(tx.paymentMethod).label)
          if (tx.notes.isNotBlank()) add(tx.notes)
        }
        val keterangan = detailParts.joinToString(" - ")

        sb.append(csvEscape(tanggal)).append(',')
        sb.append(csvEscape(usaha)).append(',')
        sb.append(csvEscape(keterangan)).append(',')
        sb.append(tx.totalRevenue).append(',')
        sb.append(tx.totalCost).append(',')
        sb.append(tx.profit).append(',')
        sb.append(tx.allocModal).append(',')
        sb.append(tx.allocHutang).append(',')
        sb.append(tx.allocOperasional).append(',')
        sb.append(tx.allocGaji).append('\n')
      }

    return sb.toString()
  }

  private fun csvEscape(raw: String): String {
    val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
    val escaped = raw.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
  }
}
