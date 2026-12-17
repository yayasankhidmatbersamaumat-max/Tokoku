package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.BusinessType
import com.example.data.model.PocketType

// Base Brand & Neutral Palette (Crisp Retail Ledger Aesthetic)
val DashboardPrimary = Color(0xFF0F4C5C)
val DashboardPrimaryDark = Color(0xFF09323D)
val DashboardContainer = Color(0xFFE3F2F5)
val DashboardOnContainer = Color(0xFF082E38)

val SlateInk = Color(0xFF0F172A)
val SlateMuted = Color(0xFF475569)
val SlateSubtle = Color(0xFF64748B)
val SurfaceCanvas = Color(0xFFF4F6F9)
val SurfaceCard = Color(0xFFFFFFFF)
val SurfaceVariantSoft = Color(0xFFEDF1F5)
val OutlineHairline = Color(0xFFDDE3EC)

val SemanticSuccess = Color(0xFF15803D)
val SemanticSuccessBg = Color(0xFFDCFCE7)
val SemanticWarning = Color(0xFFB45309)
val SemanticWarningBg = Color(0xFFFEF3C7)
val SemanticDanger = Color(0xFFDC2626)
val SemanticDangerBg = Color(0xFFFEE2E2)

data class BusinessPalette(
  val primary: Color,
  val primaryDeep: Color,
  val container: Color,
  val onContainer: Color,
  val accentSoft: Color,
)

val PrintingPalette = BusinessPalette(
  primary = Color(0xFF1565C0),
  primaryDeep = Color(0xFF0D47A1),
  container = Color(0xFFE3F2FD),
  onContainer = Color(0xFF0A3270),
  accentSoft = Color(0xFFBBDEFB),
)

val AsyifaPalette = BusinessPalette(
  primary = Color(0xFFB8255F),
  primaryDeep = Color(0xFF880E4F),
  container = Color(0xFFFCE4EC),
  onContainer = Color(0xFF6A0A3B),
  accentSoft = Color(0xFFF8BBD0),
)

val BukuAgenPalette = BusinessPalette(
  primary = Color(0xFF00796B),
  primaryDeep = Color(0xFF004D40),
  container = Color(0xFFE0F2F1),
  onContainer = Color(0xFF00382E),
  accentSoft = Color(0xFFB2DFDB),
)

fun businessPalette(type: BusinessType): BusinessPalette = when (type) {
  BusinessType.PRINTING -> PrintingPalette
  BusinessType.ASYIFA -> AsyifaPalette
  BusinessType.BUKU_AGEN -> BukuAgenPalette
}

data class PocketPalette(
  val accent: Color,
  val bg: Color,
)

fun pocketPalette(type: PocketType): PocketPalette = when (type) {
  PocketType.MODAL -> PocketPalette(Color(0xFF1D4ED8), Color(0xFFDBEAFE))
  PocketType.HUTANG -> PocketPalette(Color(0xFFB45309), Color(0xFFFEF3C7))
  PocketType.OPERASIONAL -> PocketPalette(Color(0xFF6D28D9), Color(0xFFEDE9FE))
  PocketType.GAJI -> PocketPalette(Color(0xFF047857), Color(0xFFD1FAE5))
}
