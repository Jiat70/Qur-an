package com.example.ui

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatting {
  fun localeFor(languageCode: String): Locale = when (languageCode) {
    "ar" -> Locale.forLanguageTag("ar")
    "fr" -> Locale.FRENCH
    "es" -> Locale.forLanguageTag("es")
    "tr" -> Locale.forLanguageTag("tr")
    "ms" -> Locale.forLanguageTag("ms")
    "ur" -> Locale.forLanguageTag("ur")
    "ha" -> Locale.forLanguageTag("ha")
    "yo" -> Locale.forLanguageTag("yo")
    "zh" -> Locale.SIMPLIFIED_CHINESE
    else -> Locale.US
  }

  fun localizedCountryName(countryCode: String, fallback: String, languageCode: String): String {
    val cleanCode = countryCode.trim().uppercase(Locale.US)
    if (cleanCode.length != 2) return fallback
    return runCatching {
      val display = Locale.Builder().setRegion(cleanCode).build().getDisplayCountry(localeFor(languageCode))
      if (display.isNotBlank() && !display.equals(cleanCode, ignoreCase = true)) display else fallback
    }.getOrDefault(fallback)
  }

  fun formatTime(millis: Long, zoneId: ZoneId, languageCode: String = "en"): String {
    val fmt = DateTimeFormatter.ofPattern("HH:mm:ss", localeFor(languageCode))
    return Instant.ofEpochMilli(millis).atZone(zoneId).format(fmt)
  }

  fun formatDateTime(millis: Long, zoneId: ZoneId, languageCode: String = "en"): String {
    val fmt = DateTimeFormatter.ofPattern("MMM dd, HH:mm:ss", localeFor(languageCode))
    return Instant.ofEpochMilli(millis).atZone(zoneId).format(fmt)
  }

  fun formatShortDateTime(millis: Long, zoneId: ZoneId, languageCode: String = "en"): String {
    val fmt = DateTimeFormatter.ofPattern("MMM dd HH:mm", localeFor(languageCode))
    return Instant.ofEpochMilli(millis).atZone(zoneId).format(fmt)
  }

  fun formatFullDateTime(millis: Long, zoneId: ZoneId, languageCode: String = "en"): String {
    val fmt = DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy • HH:mm:ss", localeFor(languageCode))
    return Instant.ofEpochMilli(millis).atZone(zoneId).format(fmt)
  }

  fun formatCountdown(remainingMillis: Long, daySuffix: String = "d"): String {
    val totalSec = (remainingMillis / 1000L).coerceAtLeast(0L)
    val days = totalSec / 86400L
    val hours = (totalSec % 86400L) / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (days > 0) {
      String.format(Locale.US, "%d%s %02d:%02d:%02d", days, daySuffix, hours, minutes, seconds)
    } else {
      String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
  }

  fun formatDegreeMin(deg: Double): String {
    val whole = deg.toInt()
    val min = ((deg - whole) * 60.0).toInt().coerceIn(0, 59)
    return String.format(Locale.US, "%d° %02d'", whole, min)
  }

  fun toArabicIndicDigits(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
      if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
  }
}
