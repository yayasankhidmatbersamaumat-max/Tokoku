package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_configs")
data class BusinessConfigEntity(
  @PrimaryKey val businessId: String,
  val initialCapital: Long,
  val pctModal: Int,
  val pctHutang: Int,
  val pctOperasional: Int,
  val pctGaji: Int,
)

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val businessId: String,
  val dateMillis: Long,
  val createdAt: Long,
  val itemName: String,
  val customerName: String = "",
  val quantity: Int = 1,
  val unitCost: Long = 0,
  val unitSellPrice: Long = 0,
  val agenType: String = "",
  val nominalAmount: Long = 0,
  val totalCost: Long,
  val totalRevenue: Long,
  val profit: Long,
  val paymentMethod: String,
  val notes: String = "",
  val pctModal: Int,
  val pctHutang: Int,
  val pctOperasional: Int,
  val pctGaji: Int,
  val allocModal: Long,
  val allocHutang: Long,
  val allocOperasional: Long,
  val allocGaji: Long,
  val isSample: Boolean = false,
)

@Entity(tableName = "pocket_usages")
data class PocketUsageEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val businessId: String,
  val pocketType: String,
  val dateMillis: Long,
  val createdAt: Long,
  val amount: Long,
  val description: String,
  val debtId: Long? = null,
  val isSample: Boolean = false,
)

@Entity(tableName = "cross_subsidies")
data class CrossSubsidyEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val fromBusinessId: String,
  val toBusinessId: String,
  val dateMillis: Long,
  val createdAt: Long,
  val amount: Long,
  val description: String,
  val isSample: Boolean = false,
)

@Entity(tableName = "debts")
data class DebtEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val initialAmount: Long,
  val scope: String,
  val notes: String = "",
  val createdAt: Long,
  val isSample: Boolean = false,
)

@Entity(tableName = "app_meta")
data class AppMetaEntity(
  @PrimaryKey val key: String,
  val value: String,
)
