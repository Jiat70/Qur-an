package com.example.domain

import kotlin.math.floor
import kotlin.math.roundToInt

enum class AspectType(
  val angleDeg: Int,
  val symbol: String,
) {
  CONJUNCTION(0, "☌"),
  SEXTILE(60, "⚹"),
  SQUARE(90, "□"),
  TRINE(120, "△"),
  OPPOSITION(180, "☍"),
}

data class AspectTableRow(
  val aspect: AspectType,
  val stepOffset: Int,
  val actualAngleDeg: Double,
  val waxingIndex: Int, // Forward (+offset) in 1..totalItems
  val waningIndex: Int, // Backward (-offset) in 1..totalItems
)

object AspectEngine {
  fun wrapIndex(rawOneBased: Int, totalItems: Int): Int {
    val zeroBased = ((rawOneBased - 1) % totalItems + totalItems) % totalItems
    return zeroBased + 1
  }

  fun degreeForIndex(oneBasedIndex: Int, totalItems: Int): Double {
    val safeIdx = wrapIndex(oneBasedIndex, totalItems) - 1
    return (safeIdx * 360.0) / totalItems.toDouble()
  }

  fun computeAspectTable(
    centerIndex: Int,
    totalItems: Int,
  ): List<AspectTableRow> {
    val safeCenter = wrapIndex(centerIndex, totalItems)
    return AspectType.entries.map { aspect ->
      val offset = when (aspect) {
        AspectType.CONJUNCTION -> 0
        AspectType.SEXTILE -> (totalItems / 6.0).roundToInt()
        AspectType.SQUARE -> (totalItems / 4.0).roundToInt()
        AspectType.TRINE -> (totalItems / 3.0).roundToInt()
        AspectType.OPPOSITION -> floor(totalItems / 2.0).toInt()
      }
      val actualAngle = (offset * 360.0) / totalItems.toDouble()
      AspectTableRow(
        aspect = aspect,
        stepOffset = offset,
        actualAngleDeg = actualAngle,
        waxingIndex = wrapIndex(safeCenter + offset, totalItems),
        waningIndex = wrapIndex(safeCenter - offset, totalItems),
      )
    }
  }

  private fun canonicalEnglishName(aspect: AspectType): String = when (aspect) {
    AspectType.CONJUNCTION -> "conjunction"
    AspectType.SEXTILE -> "sextile"
    AspectType.SQUARE -> "square"
    AspectType.TRINE -> "trine"
    AspectType.OPPOSITION -> "opposition"
  }

  private fun canonicalArabicName(aspect: AspectType): String = when (aspect) {
    AspectType.CONJUNCTION -> "اقتران"
    AspectType.SEXTILE -> "تسديس"
    AspectType.SQUARE -> "تربيع"
    AspectType.TRINE -> "تثليث"
    AspectType.OPPOSITION -> "مقابلة"
  }

  fun matchesAspectQuery(
    row: AspectTableRow,
    query: String,
    localizedAspectName: String,
    extraTokens: List<String> = emptyList(),
  ): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    val angleStr = row.aspect.angleDeg.toString()
    val actualStr = String.format(java.util.Locale.US, "%.1f", row.actualAngleDeg)
    val qNoDeg = q.removeSuffix("°").trim()

    if (localizedAspectName.lowercase().contains(q)) return true
    if (canonicalEnglishName(row.aspect).contains(q)) return true
    if (canonicalArabicName(row.aspect).contains(q)) return true
    if (row.aspect.symbol.contains(q)) return true
    if (angleStr == qNoDeg || actualStr.contains(qNoDeg)) return true
    if (row.waxingIndex.toString() == q.removePrefix("#") || row.waningIndex.toString() == q.removePrefix("#")) return true
    return extraTokens.any { it.lowercase().contains(q) }
  }
}
