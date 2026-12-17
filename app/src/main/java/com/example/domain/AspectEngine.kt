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
}
