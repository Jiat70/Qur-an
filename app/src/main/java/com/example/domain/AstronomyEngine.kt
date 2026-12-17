package com.example.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class Planet(
  val englishName: String,
  val arabicName: String,
  val symbol: String,
  val element: String,
  val weekdayIndex: Int, // 0=Sunday .. 6=Saturday
) {
  SUN("Sun", "الشمس", "☉", "Fire", 0),
  MOON("Moon", "القمر", "☽", "Water", 1),
  MARS("Mars", "المريخ", "♂", "Fire", 2),
  MERCURY("Mercury", "عطارد", "☿", "Air / Earth", 3),
  JUPITER("Jupiter", "المشتري", "♃", "Air", 4),
  VENUS("Venus", "الزهرة", "♀", "Water / Earth", 5),
  SATURN("Saturn", "زحل", "♄", "Earth", 6);

  companion object {
    // Traditional Chaldean descending planetary order
    val chaldeanOrder = listOf(SATURN, JUPITER, MARS, SUN, VENUS, MERCURY, MOON)

    fun forDayOfWeek(javaDayOfWeekValue: Int): Planet {
      // java.time.DayOfWeek: 1=Monday .. 7=Sunday
      return when (javaDayOfWeekValue) {
        7 -> SUN
        1 -> MOON
        2 -> MARS
        3 -> MERCURY
        4 -> JUPITER
        5 -> VENUS
        6 -> SATURN
        else -> SUN
      }
    }
  }
}

data class PlanetaryHourInfo(
  val hourNumber: Int, // 1..24 (1..12 Day, 13..24 Night)
  val isDayHour: Boolean,
  val planet: Planet,
  val startTimeMillis: Long,
  val endTimeMillis: Long,
)

data class PlanetaryTiming(
  val dayRuler: Planet,
  val planetaryDayDate: LocalDate,
  val sunriseMillis: Long,
  val sunsetMillis: Long,
  val nextSunriseMillis: Long,
  val currentHour: PlanetaryHourInfo,
  val all24Hours: List<PlanetaryHourInfo>,
)

data class SiderealMoonState(
  val tropicalLongitudeDeg: Double,
  val lahiriAyanamsaDeg: Double,
  val siderealLongitudeDeg: Double,
  val mansionIndex: Int, // 1..28
  val degreeInMansion: Double,
  val progressInMansion: Float, // 0f..1f
  val estimatedStartMillis: Long,
  val estimatedEndMillis: Long,
  val illuminationPercent: Int,
  val isWaxing: Boolean,
)

enum class CycleStartAnchor {
  SUNRISE,
  MOONRISE,
}

data class MoonriseTiming(
  val todayMoonriseMillis: Long?,
  val todayMoonsetMillis: Long?,
  val nextMoonriseMillis: Long,
)

data class MoonriseDayBounds(
  val startMoonriseMillis: Long,
  val moonsetBetweenMillis: Long,
  val nextMoonriseMillis: Long,
  val originDate: LocalDate,
)

data class CycleSlice(
  val index: Int, // 1-based (1..114 or 1..99)
  val startTimeMillis: Long,
  val endTimeMillis: Long,
  val progress: Float,
)

object AstronomyEngine {
  private const val DEG_TO_RAD = PI / 180.0
  private const val RAD_TO_DEG = 180.0 / PI
  private const val MANSION_SPAN_DEG = 360.0 / 28.0 // 12.857142857142858°
  const val MANSION_START_DEG = 35.0 // 5° Taurus (30° Aries + 5°)

  fun normalizeDeg(deg: Double): Double {
    var d = deg % 360.0
    if (d < 0.0) d += 360.0
    return d
  }

  fun toJulianDay(instantMillis: Long): Double {
    return instantMillis / 86_400_000.0 + 2440587.5
  }

  /**
   * Computes Sunrise & Sunset UTC epoch millis for a given local date and geographic coordinate.
   * Uses NOAA solar declination and equation of time formulas.
   */
  fun computeSunriseSunset(
    date: LocalDate,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
  ): Pair<Long, Long> {
    val noonUtc = ZonedDateTime.of(date, LocalTime.NOON, zoneId).toInstant().toEpochMilli()
    val dayStart = ZonedDateTime.of(date, LocalTime.MIN, zoneId).toInstant().toEpochMilli()
    val jd = toJulianDay(noonUtc)
    val n = jd - 2451545.0
    val jc = n / 36525.0

    val geomMeanLongSun = normalizeDeg(280.46646 + jc * (36000.76983 + jc * 0.0003032))
    val geomMeanAnomSun = 357.52911 + jc * (35999.05029 - 0.0001537 * jc)
    val eccentEarthOrbit = 0.016708634 - jc * (0.000042037 + 0.0000001267 * jc)

    val mRad = geomMeanAnomSun * DEG_TO_RAD
    val sunEqOfCtr = sin(mRad) * (1.914602 - jc * (0.004817 + 0.000014 * jc)) +
      sin(2 * mRad) * (0.019993 - 0.000101 * jc) +
      sin(3 * mRad) * 0.000289

    val sunTrueLong = geomMeanLongSun + sunEqOfCtr
    val sunAppLong = sunTrueLong - 0.00569 - 0.00478 * sin((125.04 - 1934.136 * jc) * DEG_TO_RAD)

    val meanObliqEcliptic = 23.0 + (26.0 + (21.448 - jc * (46.815 + jc * (0.00059 - jc * 0.001813))) / 60.0) / 60.0
    val obliqCorr = meanObliqEcliptic + 0.00256 * cos((125.04 - 1934.136 * jc) * DEG_TO_RAD)

    val sunDeclin = asin(sin(obliqCorr * DEG_TO_RAD) * sin(sunAppLong * DEG_TO_RAD))
    val y = tan((obliqCorr / 2.0) * DEG_TO_RAD).let { it * it }
    val l0Rad = geomMeanLongSun * DEG_TO_RAD
    val eqOfTimeMin = 4.0 * RAD_TO_DEG * (
      y * sin(2 * l0Rad) -
        2 * eccentEarthOrbit * sin(mRad) +
        4 * eccentEarthOrbit * y * sin(mRad) * cos(2 * l0Rad) -
        0.5 * y * y * sin(4 * l0Rad) -
        1.25 * eccentEarthOrbit * eccentEarthOrbit * sin(2 * mRad)
      )

    val latRad = latitude.coerceIn(-89.0, 89.0) * DEG_TO_RAD
    val cosHa = (cos(90.833 * DEG_TO_RAD) / (cos(latRad) * cos(sunDeclin))) -
      tan(latRad) * tan(sunDeclin)

    // Fallback for polar day/night
    if (cosHa > 1.0 || cosHa < -1.0) {
      val sixAm = dayStart + 6 * 3_600_000L
      val sixPm = dayStart + 18 * 3_600_000L
      return sixAm to sixPm
    }

    val haDeg = acos(cosHa) * RAD_TO_DEG
    val offsetHours = zoneId.rules.getOffset(Instant.ofEpochMilli(noonUtc)).totalSeconds / 3600.0
    val solarNoonMin = 720.0 - 4.0 * longitude - eqOfTimeMin + offsetHours * 60.0
    val sunriseMin = solarNoonMin - haDeg * 4.0
    val sunsetMin = solarNoonMin + haDeg * 4.0

    val sunriseMillis = dayStart + (sunriseMin * 60_000.0).toLong()
    val sunsetMillis = dayStart + (sunsetMin * 60_000.0).toLong()
    return sunriseMillis to sunsetMillis
  }

  /**
   * Computes Planetary Day Ruler & all 24 Planetary Hours (12 Day + 12 Night)
   * anchored strictly to either Sunrise-to-Sunrise or Moonrise-to-Moonrise containing [instantMillis].
   */
  fun computePlanetaryTiming(
    instantMillis: Long,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
    anchor: CycleStartAnchor = CycleStartAnchor.SUNRISE,
  ): PlanetaryTiming {
    val zdt = Instant.ofEpochMilli(instantMillis).atZone(zoneId)
    val civilDate = zdt.toLocalDate()

    val planetaryDate: LocalDate
    val dayStartMillis: Long
    val dayEndMillis: Long
    val nextDayStartMillis: Long

    if (anchor == CycleStartAnchor.MOONRISE) {
      val moonBounds = computeMoonriseDayBounds(instantMillis, latitude, longitude, zoneId)
      planetaryDate = moonBounds.originDate
      dayStartMillis = moonBounds.startMoonriseMillis
      dayEndMillis = moonBounds.moonsetBetweenMillis
      nextDayStartMillis = moonBounds.nextMoonriseMillis
    } else {
      val (todayRise, todaySet) = computeSunriseSunset(civilDate, latitude, longitude, zoneId)
      if (instantMillis < todayRise) {
        // Before Sunrise -> still in yesterday's Planetary Day!
        planetaryDate = civilDate.minusDays(1)
        val (prevRise, prevSet) = computeSunriseSunset(planetaryDate, latitude, longitude, zoneId)
        dayStartMillis = prevRise
        dayEndMillis = prevSet
        nextDayStartMillis = todayRise
      } else {
        planetaryDate = civilDate
        dayStartMillis = todayRise
        dayEndMillis = todaySet
        val (tomorrowRise, _) = computeSunriseSunset(civilDate.plusDays(1), latitude, longitude, zoneId)
        nextDayStartMillis = tomorrowRise
      }
    }

    val dayRuler = Planet.forDayOfWeek(planetaryDate.dayOfWeek.value)
    val startChaldeanIdx = Planet.chaldeanOrder.indexOf(dayRuler)

    val dayHourDuration = (dayEndMillis - dayStartMillis) / 12.0
    val nightHourDuration = (nextDayStartMillis - dayEndMillis) / 12.0

    val all24 = ArrayList<PlanetaryHourInfo>(24)
    for (i in 0 until 24) {
      val isDay = i < 12
      val start = if (isDay) {
        dayStartMillis + (i * dayHourDuration).toLong()
      } else {
        dayEndMillis + ((i - 12) * nightHourDuration).toLong()
      }
      val end = if (isDay) {
        if (i == 11) dayEndMillis else dayStartMillis + ((i + 1) * dayHourDuration).toLong()
      } else {
        if (i == 23) nextDayStartMillis else dayEndMillis + ((i - 11) * nightHourDuration).toLong()
      }
      val planet = Planet.chaldeanOrder[(startChaldeanIdx + i) % 7]
      all24.add(
        PlanetaryHourInfo(
          hourNumber = i + 1,
          isDayHour = isDay,
          planet = planet,
          startTimeMillis = start,
          endTimeMillis = end,
        )
      )
    }

    val currentHour = all24.firstOrNull {
      instantMillis >= it.startTimeMillis && instantMillis < it.endTimeMillis
    } ?: all24.last()

    return PlanetaryTiming(
      dayRuler = dayRuler,
      planetaryDayDate = planetaryDate,
      sunriseMillis = dayStartMillis,
      sunsetMillis = dayEndMillis,
      nextSunriseMillis = nextDayStartMillis,
      currentHour = currentHour,
      all24Hours = all24,
    )
  }

  data class HijriYearBounds(
    val hijriYear: Int,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val startMillis: Long,
    val endMillis: Long,
  )

  /**
   * Converts Gregorian [LocalDate] to Hijri (year, month, day) using Umm al-Qura (HijrahDate)
   * with a pure-Kotlin tabular Islamic fallback for out-of-range dates.
   */
  fun gregorianToHijri(date: LocalDate): Triple<Int, Int, Int> {
    val ummAlQura = runCatching {
      val h = java.time.chrono.HijrahDate.from(date)
      Triple(
        h.get(java.time.temporal.ChronoField.YEAR),
        h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),
        h.get(java.time.temporal.ChronoField.DAY_OF_MONTH),
      )
    }.getOrNull()
    if (ummAlQura != null) return ummAlQura

    // Pure-Kotlin Kuwaiti / Tabular Islamic Calendar fallback
    val jd = date.toEpochDay() + 2440588L
    val l = jd - 1948440L + 10632L
    val n = (l - 1L) / 10631L
    val l2 = l - 10631L * n + 354L
    val j = ((10985L - l2) / 5316L) * ((50L * l2) / 17719L) + (l2 / 5670L) * ((43L * l2) / 15238L)
    val l3 = l2 - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
    val month = ((24L * l3) / 709L).toInt()
    val day = (l3 - (709L * month) / 24L).toInt()
    val year = (30L * n + j - 30L).toInt()
    return Triple(year, month, day)
  }

  /**
   * Converts Hijri (year, month, day) to Gregorian [LocalDate] using Umm al-Qura (HijrahDate)
   * with a pure-Kotlin tabular Islamic fallback.
   */
  fun hijriToGregorian(hijriYear: Int, hijriMonth: Int, hijriDay: Int): LocalDate {
    val ummAlQura = runCatching {
      val h = java.time.chrono.HijrahDate.of(hijriYear, hijriMonth, hijriDay)
      LocalDate.from(h)
    }.getOrNull()
    if (ummAlQura != null) return ummAlQura

    val jd = ((11L * hijriYear + 3L) / 30L) +
      354L * hijriYear +
      30L * hijriMonth -
      ((hijriMonth - 1L) / 2L) +
      hijriDay + 1948440L - 385L
    return LocalDate.ofEpochDay(jd - 2440588L)
  }

  /**
   * Computes Hijri Year bounds starting strictly from 1st Al-Muharram at local Sunrise or Moonrise
   * to the next year's 1st Al-Muharram at local Sunrise or Moonrise.
   */
  fun computeHijriYearBounds(
    instantMillis: Long,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
    anchor: CycleStartAnchor = CycleStartAnchor.SUNRISE,
  ): HijriYearBounds {
    val planetary = computePlanetaryTiming(instantMillis, latitude, longitude, zoneId, anchor)
    var hijriYear = gregorianToHijri(planetary.planetaryDayDate).first

    fun firstMoonriseOnOrAfter(date: LocalDate): Long {
      val startMs = ZonedDateTime.of(date, LocalTime.MIN, zoneId).toInstant().toEpochMilli()
      return findNextMoonCrossing(startMs, 48 * 3_600_000L, latitude, longitude, rising = true)
        ?: computeSunriseSunset(date, latitude, longitude, zoneId).first
    }

    fun boundsFor(y: Int): HijriYearBounds {
      val startDate = hijriToGregorian(y, 1, 1)
      val endDate = hijriToGregorian(y + 1, 1, 1)
      val startMs = if (anchor == CycleStartAnchor.MOONRISE) {
        firstMoonriseOnOrAfter(startDate)
      } else {
        computeSunriseSunset(startDate, latitude, longitude, zoneId).first
      }
      val endMs = if (anchor == CycleStartAnchor.MOONRISE) {
        firstMoonriseOnOrAfter(endDate)
      } else {
        computeSunriseSunset(endDate, latitude, longitude, zoneId).first
      }
      return HijriYearBounds(y, startDate, endDate, startMs, endMs)
    }

    var bounds = boundsFor(hijriYear)
    while (instantMillis < bounds.startMillis) {
      hijriYear -= 1
      bounds = boundsFor(hijriYear)
    }
    while (instantMillis >= bounds.endMillis) {
      hijriYear += 1
      bounds = boundsFor(hijriYear)
    }
    return bounds
  }

  /**
   * Computes Daily & Yearly equal-slice cycles (e.g. 114 Surahs or 99 Names).
   * Daily cycle is anchored to the astronomical Sunrise-to-Sunrise day.
   * Yearly cycle spans 1st Al-Muharram (Sunrise) to next 1st Al-Muharram (Sunrise).
   */
  fun computeDailyCycle(
    instantMillis: Long,
    dayStartSunriseMillis: Long,
    nextSunriseMillis: Long,
    totalItems: Int,
  ): CycleSlice {
    val span = (nextSunriseMillis - dayStartSunriseMillis).coerceAtLeast(1L)
    val elapsed = (instantMillis - dayStartSunriseMillis).coerceIn(0L, span - 1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    val zeroIdx = floor(elapsed / sliceMs).toInt().coerceIn(0, totalItems - 1)
    val start = dayStartSunriseMillis + (zeroIdx * sliceMs).toLong()
    val end = if (zeroIdx == totalItems - 1) nextSunriseMillis else dayStartSunriseMillis + ((zeroIdx + 1) * sliceMs).toLong()
    val progress = ((instantMillis - start).toDouble() / (end - start).coerceAtLeast(1L).toDouble())
      .toFloat().coerceIn(0f, 1f)
    return CycleSlice(
      index = zeroIdx + 1,
      startTimeMillis = start,
      endTimeMillis = end,
      progress = progress,
    )
  }

  fun computeYearlyCycle(
    instantMillis: Long,
    yearStartMillis: Long,
    yearEndMillis: Long,
    totalItems: Int,
  ): CycleSlice {
    val span = (yearEndMillis - yearStartMillis).coerceAtLeast(1L)
    val elapsed = (instantMillis - yearStartMillis).coerceIn(0L, span - 1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    val zeroIdx = floor(elapsed / sliceMs).toInt().coerceIn(0, totalItems - 1)
    val start = yearStartMillis + (zeroIdx * sliceMs).toLong()
    val end = if (zeroIdx == totalItems - 1) yearEndMillis else yearStartMillis + ((zeroIdx + 1) * sliceMs).toLong()
    val progress = ((instantMillis - start).toDouble() / (end - start).coerceAtLeast(1L).toDouble())
      .toFloat().coerceIn(0f, 1f)
    return CycleSlice(
      index = zeroIdx + 1,
      startTimeMillis = start,
      endTimeMillis = end,
      progress = progress,
    )
  }

  /**
   * Computes all [totalItems] start/end windows for a given day or Hijri year (used for dropdown schedules).
   */
  fun computeAllDailyWindows(
    dayStartSunriseMillis: Long,
    nextSunriseMillis: Long,
    totalItems: Int,
  ): List<Pair<Long, Long>> {
    val span = (nextSunriseMillis - dayStartSunriseMillis).coerceAtLeast(1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    return (0 until totalItems).map { idx ->
      val start = dayStartSunriseMillis + (idx * sliceMs).toLong()
      val end = if (idx == totalItems - 1) nextSunriseMillis else dayStartSunriseMillis + ((idx + 1) * sliceMs).toLong()
      start to end
    }
  }

  fun computeAllYearlyWindows(
    yearStartMillis: Long,
    yearEndMillis: Long,
    totalItems: Int,
  ): List<Pair<Long, Long>> {
    val span = (yearEndMillis - yearStartMillis).coerceAtLeast(1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    return (0 until totalItems).map { idx ->
      val start = yearStartMillis + (idx * sliceMs).toLong()
      val end = if (idx == totalItems - 1) yearEndMillis else yearStartMillis + ((idx + 1) * sliceMs).toLong()
      start to end
    }
  }

  private fun moonAltitudeDiffDeg(
    tMs: Long,
    latitude: Double,
    longitude: Double,
  ): Double {
    val (moonLon, moonLat, parallaxDeg, _) = computeLunarPosition(tMs)
    val jd = toJulianDay(tMs)
    val t = (jd - 2451545.0) / 36525.0
    val eps = (23.4392911 - 0.0130042 * t) * DEG_TO_RAD
    val lam = moonLon * DEG_TO_RAD
    val bet = moonLat * DEG_TO_RAD

    val sinDec = sin(bet) * cos(eps) + cos(bet) * sin(eps) * sin(lam)
    val dec = asin(sinDec.coerceIn(-1.0, 1.0))
    val raRad = atan2(sin(lam) * cos(eps) - tan(bet) * sin(eps), cos(lam))
    val raDeg = normalizeDeg(raRad * RAD_TO_DEG)

    val d0 = jd - 2451545.0
    val gmst = normalizeDeg(280.46061837 + 360.98564736629 * d0 + 0.000387933 * t * t - t * t * t / 38710000.0)
    val lstDeg = normalizeDeg(gmst + longitude)
    val hourAngleRad = (lstDeg - raDeg) * DEG_TO_RAD
    val latRad = latitude.coerceIn(-89.0, 89.0) * DEG_TO_RAD

    val sinAlt = sin(latRad) * sin(dec) + cos(latRad) * cos(dec) * cos(hourAngleRad)
    val altDeg = asin(sinAlt.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
    val h0Deg = 0.7275 * parallaxDeg - 0.566667
    return altDeg - h0Deg
  }

  private fun bisectMoonCrossing(
    tLow: Long,
    tHigh: Long,
    latitude: Double,
    longitude: Double,
    rising: Boolean,
  ): Long {
    var a = tLow
    var b = tHigh
    repeat(16) {
      val mid = (a + b) / 2L
      val valMid = moonAltitudeDiffDeg(mid, latitude, longitude)
      if (rising) {
        if (valMid < 0.0) a = mid else b = mid
      } else {
        if (valMid >= 0.0) a = mid else b = mid
      }
    }
    return (a + b) / 2L
  }

  private fun findNextMoonCrossing(
    startMillis: Long,
    maxWindowMs: Long,
    latitude: Double,
    longitude: Double,
    rising: Boolean,
    stepMs: Long = 20 * 60_000L,
  ): Long? {
    var scanT = startMillis
    var prevVal = moonAltitudeDiffDeg(scanT, latitude, longitude)
    val limit = startMillis + maxWindowMs
    while (scanT < limit) {
      val nextT = (scanT + stepMs).coerceAtMost(limit)
      val currVal = moonAltitudeDiffDeg(nextT, latitude, longitude)
      if (rising && prevVal < 0.0 && currVal >= 0.0) {
        return bisectMoonCrossing(scanT, nextT, latitude, longitude, rising = true)
      }
      if (!rising && prevVal >= 0.0 && currVal < 0.0) {
        return bisectMoonCrossing(scanT, nextT, latitude, longitude, rising = false)
      }
      scanT = nextT
      prevVal = currVal
    }
    return null
  }

  private fun findPreviousMoonCrossing(
    endMillis: Long,
    maxWindowMs: Long,
    latitude: Double,
    longitude: Double,
    rising: Boolean,
    stepMs: Long = 20 * 60_000L,
  ): Long? {
    var scanT = endMillis
    var nextVal = moonAltitudeDiffDeg(scanT, latitude, longitude)
    val limit = endMillis - maxWindowMs
    while (scanT > limit) {
      val prevT = (scanT - stepMs).coerceAtLeast(limit)
      val prevVal = moonAltitudeDiffDeg(prevT, latitude, longitude)
      if (rising && prevVal < 0.0 && nextVal >= 0.0) {
        return bisectMoonCrossing(prevT, scanT, latitude, longitude, rising = true)
      }
      if (!rising && prevVal >= 0.0 && nextVal < 0.0) {
        return bisectMoonCrossing(prevT, scanT, latitude, longitude, rising = false)
      }
      scanT = prevT
      nextVal = prevVal
    }
    return null
  }

  /**
   * Computes the enclosing Moonrise-to-Moonrise cycle bounds containing [instantMillis].
   */
  fun computeMoonriseDayBounds(
    instantMillis: Long,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
  ): MoonriseDayBounds {
    val searchSpan = 36 * 3_600_000L
    val prevRise = findPreviousMoonCrossing(instantMillis, searchSpan, latitude, longitude, rising = true)
      ?: (instantMillis - 12 * 3_600_000L)
    val nextRise = findNextMoonCrossing(instantMillis + 1_000L, searchSpan, latitude, longitude, rising = true)
      ?: (prevRise + 24 * 3_600_000L + 50 * 60_000L)
    val moonset = findNextMoonCrossing(prevRise + 60_000L, (nextRise - prevRise).coerceAtLeast(3_600_000L), latitude, longitude, rising = false)
      ?: ((prevRise + nextRise) / 2L)
    val originDate = Instant.ofEpochMilli(prevRise).atZone(zoneId).toLocalDate()
    return MoonriseDayBounds(
      startMoonriseMillis = prevRise,
      moonsetBetweenMillis = moonset.coerceIn(prevRise + 60_000L, nextRise - 60_000L),
      nextMoonriseMillis = nextRise,
      originDate = originDate,
    )
  }

  /**
   * Computes topocentric Moonrise and Moonset for the local civil [date] plus the next
   * upcoming Moonrise starting from [referenceInstantMillis].
   */
  fun computeMoonriseTiming(
    date: LocalDate,
    referenceInstantMillis: Long,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
  ): MoonriseTiming {
    val dayStart = ZonedDateTime.of(date, LocalTime.MIN, zoneId).toInstant().toEpochMilli()
    val dayEnd = ZonedDateTime.of(date.plusDays(1), LocalTime.MIN, zoneId).toInstant().toEpochMilli()

    val stepMs = 15 * 60_000L // 15-minute resolution
    var moonrise: Long? = null
    var moonset: Long? = null
    var prevT = dayStart
    var prevVal = moonAltitudeDiffDeg(prevT, latitude, longitude)
    var tCursor = dayStart + stepMs

    while (tCursor <= dayEnd) {
      val currVal = moonAltitudeDiffDeg(tCursor, latitude, longitude)
      if (moonrise == null && prevVal < 0.0 && currVal >= 0.0) {
        moonrise = bisectMoonCrossing(prevT, tCursor, latitude, longitude, rising = true)
      }
      if (moonset == null && prevVal >= 0.0 && currVal < 0.0) {
        moonset = bisectMoonCrossing(prevT, tCursor, latitude, longitude, rising = false)
      }
      if (moonrise != null && moonset != null) break
      prevT = tCursor
      prevVal = currVal
      tCursor += stepMs
    }

    val nextRise = if (moonrise != null && moonrise >= referenceInstantMillis) {
      moonrise
    } else {
      findNextMoonCrossing(referenceInstantMillis, 48 * 3_600_000L, latitude, longitude, rising = true)
    }

    return MoonriseTiming(
      todayMoonriseMillis = moonrise,
      todayMoonsetMillis = moonset,
      nextMoonriseMillis = nextRise ?: (moonrise ?: (dayStart + 12 * 3_600_000L)),
    )
  }

  /**
   * Computes Tropical Lunar & Solar longitudes (Jean Meeus) and applies Lahiri Ayanamsa
   * to obtain Sidereal Lunar Longitude & exact 28-Mansion position starting from 5° Taurus (35.0°).
   */
  fun computeSiderealMoon(instantMillis: Long): SiderealMoonState {
    val (tropMoon, _, _, tropSun) = computeLunarPosition(instantMillis)
    val jd = toJulianDay(instantMillis)
    val t = (jd - 2451545.0) / 36525.0

    // Lahiri (Chitra Paksha) Ayanamsa: 23° 51' 11" at J2000.0 + precession
    val lahiri = 23.85305556 + 1.39697128 * t + 0.000308 * t * t
    val sidereal = normalizeDeg(tropMoon - lahiri)

    // 28 Lunar Mansions start from 5° Taurus (35.0° ecliptic longitude)
    val shiftedSidereal = normalizeDeg(sidereal - MANSION_START_DEG)
    val mansionZeroIdx = floor(shiftedSidereal / MANSION_SPAN_DEG).toInt().coerceIn(0, 27)
    val degInMansion = shiftedSidereal - mansionZeroIdx * MANSION_SPAN_DEG
    val progress = (degInMansion / MANSION_SPAN_DEG).toFloat().coerceIn(0f, 1f)

    // Estimate instantaneous lunar angular velocity (deg/hour) around instantMillis
    val stepMs = 3_600_000L
    val moonNext = computeLunarPosition(instantMillis + stepMs).moonLongitudeDeg
    var deltaDegPerHour = moonNext - tropMoon
    if (deltaDegPerHour < -180.0) deltaDegPerHour += 360.0
    if (deltaDegPerHour > 180.0) deltaDegPerHour -= 360.0
    val safeRateDegPerHour = deltaDegPerHour.coerceAtLeast(0.42)

    val hoursSinceEntry = degInMansion / safeRateDegPerHour
    val hoursUntilExit = (MANSION_SPAN_DEG - degInMansion) / safeRateDegPerHour
    val startMillis = instantMillis - (hoursSinceEntry * 3_600_000.0).toLong()
    val endMillis = instantMillis + (hoursUntilExit * 3_600_000.0).toLong()

    // Moon phase illumination
    val elongation = normalizeDeg(tropMoon - tropSun)
    val illumination = ((1.0 - cos(elongation * DEG_TO_RAD)) * 50.0).toInt().coerceIn(0, 100)
    val isWaxing = elongation < 180.0

    return SiderealMoonState(
      tropicalLongitudeDeg = tropMoon,
      lahiriAyanamsaDeg = lahiri,
      siderealLongitudeDeg = sidereal,
      mansionIndex = mansionZeroIdx + 1,
      degreeInMansion = degInMansion,
      progressInMansion = progress,
      estimatedStartMillis = startMillis,
      estimatedEndMillis = endMillis,
      illuminationPercent = illumination,
      isWaxing = isWaxing,
    )
  }

  private data class LunarPosition(
    val moonLongitudeDeg: Double,
    val moonLatitudeDeg: Double,
    val horizontalParallaxDeg: Double,
    val sunLongitudeDeg: Double,
  )

  private fun computeLunarPosition(instantMillis: Long): LunarPosition {
    val jd = toJulianDay(instantMillis)
    val t = (jd - 2451545.0) / 36525.0
    val t2 = t * t
    val t3 = t2 * t
    val t4 = t3 * t

    // Moon's mean longitude L', mean elongation D, Sun anomaly M, Moon anomaly M', arg latitude F
    val lp = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0)
    val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0)
    val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0)
    val mp = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0)
    val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0)

    val e = 1.0 - 0.002516 * t - 0.0000074 * t2
    val e2 = e * e

    val dR = d * DEG_TO_RAD
    val mR = m * DEG_TO_RAD
    val mpR = mp * DEG_TO_RAD
    val fR = f * DEG_TO_RAD

    // Principal Meeus periodic terms for lunar longitude (in 10^-6 degrees)
    var sumL = 0.0
    sumL += 6288774.0 * sin(mpR)
    sumL += 1274027.0 * sin(2 * dR - mpR)
    sumL += 658314.0 * sin(2 * dR)
    sumL += 213618.0 * sin(2 * mpR)
    sumL += -185116.0 * e * sin(mR)
    sumL += -114332.0 * sin(2 * fR)
    sumL += 58793.0 * sin(2 * dR - 2 * mpR)
    sumL += 57066.0 * e * sin(2 * dR - mR - mpR)
    sumL += 53322.0 * sin(2 * dR + mpR)
    sumL += 45758.0 * e * sin(2 * dR - mR)
    sumL += -40923.0 * e * sin(mR - mpR)
    sumL += -34720.0 * sin(dR)
    sumL += -30383.0 * e * sin(mR + mpR)
    sumL += 15327.0 * sin(2 * dR - 2 * fR)
    sumL += -12528.0 * sin(mpR + 2 * fR)
    sumL += 10980.0 * sin(mpR - 2 * fR)
    sumL += 10675.0 * sin(4 * dR - mpR)
    sumL += 10034.0 * sin(3 * mpR)
    sumL += 8548.0 * sin(4 * dR - 2 * mpR)
    sumL += -7888.0 * e * sin(2 * dR + mR - mpR)
    sumL += -6766.0 * e * sin(2 * dR + mR)
    sumL += -5163.0 * sin(dR - mpR)
    sumL += 4987.0 * e * sin(dR + mR)
    sumL += 4036.0 * e * sin(2 * dR - mR + mpR)
    sumL += 3994.0 * sin(2 * dR + 2 * mpR)
    sumL += 3861.0 * sin(4 * dR)
    sumL += 3665.0 * sin(2 * dR - 3 * mpR)
    sumL += -2689.0 * e * sin(mR - 2 * mpR)
    sumL += -2602.0 * sin(2 * dR - mpR + 2 * fR)
    sumL += 2390.0 * e * sin(2 * dR - mR - 2 * mpR)
    sumL += -2348.0 * sin(dR + mpR)
    sumL += 2236.0 * e2 * sin(2 * dR - 2 * mR)
    sumL += -2120.0 * e * sin(mR + 2 * mpR)
    sumL += -2069.0 * e2 * sin(2 * mR)
    sumL += 2048.0 * e2 * sin(2 * dR - 2 * mR - mpR)

    val tropMoon = normalizeDeg(lp + sumL / 1_000_000.0)

    // Principal Meeus periodic terms for lunar ecliptic latitude (in 10^-6 degrees)
    var sumB = 0.0
    sumB += 5128122.0 * sin(fR)
    sumB += 280602.0 * sin(mpR + fR)
    sumB += 277693.0 * sin(mpR - fR)
    sumB += 173237.0 * sin(2 * dR - fR)
    sumB += 55413.0 * sin(2 * dR - mpR + fR)
    sumB += 46271.0 * sin(2 * dR - mpR - fR)
    sumB += 32573.0 * sin(2 * dR + fR)
    sumB += 17198.0 * sin(2 * mpR + fR)
    sumB += 9266.0 * sin(2 * dR + mpR - fR)
    sumB += 8822.0 * sin(2 * mpR - fR)
    sumB += 8216.0 * e * sin(2 * dR - mR - fR)
    sumB += 4324.0 * sin(2 * dR - 2 * mpR - fR)
    sumB += 4200.0 * sin(2 * dR + mpR + fR)
    val moonLatDeg = sumB / 1_000_000.0

    // Principal Meeus terms for Earth-Moon distance (km) -> equatorial horizontal parallax
    var sumR = 0.0
    sumR += -20905355.0 * cos(mpR)
    sumR += -3699111.0 * cos(2 * dR - mpR)
    sumR += -2955968.0 * cos(2 * dR)
    sumR += -569925.0 * cos(2 * mpR)
    sumR += 48888.0 * e * cos(mR)
    sumR += -3149.0 * cos(2 * fR)
    sumR += 246158.0 * cos(2 * dR - 2 * mpR)
    val distKm = 385000.56 + sumR / 1000.0
    val parallaxDeg = asin((6378.14 / distKm).coerceIn(0.01, 0.05)) * RAD_TO_DEG

    // Tropical Sun Longitude
    val sunMeanLong = normalizeDeg(280.46646 + t * (36000.76983 + t * 0.0003032))
    val sunEq = sin(mR) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
      sin(2 * mR) * (0.019993 - 0.000101 * t) +
      sin(3 * mR) * 0.000289
    val tropSun = normalizeDeg(sunMeanLong + sunEq)

    return LunarPosition(
      moonLongitudeDeg = tropMoon,
      moonLatitudeDeg = moonLatDeg,
      horizontalParallaxDeg = parallaxDeg,
      sunLongitudeDeg = tropSun,
    )
  }
}
