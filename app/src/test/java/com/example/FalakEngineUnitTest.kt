package com.example

import com.example.data.AsmaUlHusnaCatalog
import com.example.data.LunarMansionsCatalog
import com.example.data.SurahCatalog
import com.example.domain.AbjadCalculator
import com.example.domain.AstronomyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class FalakEngineUnitTest {
  @Test
  fun abjadExcludesDefiniteArticleAlAccurately() {
    assertEquals(298, AbjadCalculator.calculate("الرحمن").totalValue)
    assertEquals(258, AbjadCalculator.calculate("الرحيم").totalValue)
    assertEquals(129, AbjadCalculator.calculate("اللطيف").totalValue)
    assertEquals(20, AbjadCalculator.calculate("الودود").totalValue)
    assertEquals(360, AbjadCalculator.calculate("الرفيع").totalValue)
    assertEquals(37, AbjadCalculator.calculate("الأول").totalValue)
    assertEquals(1038, AbjadCalculator.calculate("ذو الجلال والإكرام").totalValue)
    assertEquals(99, AsmaUlHusnaCatalog.allNames.size)
    assertTrue(AsmaUlHusnaCatalog.allNames.all { it.abjad.totalValue > 0 })
  }

  @Test
  fun surahAndMansionCatalogsAreComplete() {
    assertEquals(114, SurahCatalog.allSurahs.size)
    assertEquals(28, LunarMansionsCatalog.allMansions.size)
  }

  @Test
  fun planetaryTimingProducesContiguous24HoursAndCycles() {
    val zone = ZoneId.of("Asia/Riyadh")
    val zdt = ZonedDateTime.of(LocalDate.of(2026, 12, 10), LocalTime.of(13, 15), zone)
    val instant = zdt.toInstant().toEpochMilli()

    val timing = AstronomyEngine.computePlanetaryTiming(
      instantMillis = instant,
      latitude = 21.4225,
      longitude = 39.8262,
      zoneId = zone,
    )

    assertEquals(24, timing.all24Hours.size)
    assertTrue(timing.sunriseMillis < timing.sunsetMillis)
    assertTrue(timing.sunsetMillis < timing.nextSunriseMillis)
    assertEquals(timing.sunriseMillis, timing.all24Hours.first().startTimeMillis)
    assertEquals(timing.nextSunriseMillis, timing.all24Hours.last().endTimeMillis)

    val hijriBounds = AstronomyEngine.computeHijriYearBounds(instant, 21.4225, 39.8262, zone)
    val dailySurah = AstronomyEngine.computeDailyCycle(instant, timing.sunriseMillis, timing.nextSunriseMillis, 114)
    val yearlySurah = AstronomyEngine.computeYearlyCycle(instant, hijriBounds.startMillis, hijriBounds.endMillis, 114)
    val dailyName = AstronomyEngine.computeDailyCycle(instant, timing.sunriseMillis, timing.nextSunriseMillis, 99)
    val yearlyName = AstronomyEngine.computeYearlyCycle(instant, hijriBounds.startMillis, hijriBounds.endMillis, 99)

    assertTrue(dailySurah.index in 1..114)
    assertTrue(yearlySurah.index in 1..114)
    assertTrue(dailyName.index in 1..99)
    assertTrue(yearlyName.index in 1..99)
  }

  @Test
  fun firstAlMuharramAtSunriseStartsBothDailyAndYearlyAtOne() {
    val zone = ZoneId.of("Asia/Riyadh")
    val muharram1Date = AstronomyEngine.hijriToGregorian(1448, 1, 1)
    val muharram1Sunrise = AstronomyEngine.computeSunriseSunset(muharram1Date, 21.4225, 39.8262, zone).first

    // 1 minute after Sunrise on 1st Al-Muharram 1448 AH
    val justAfterSunrise = muharram1Sunrise + 60_000L
    val timing = AstronomyEngine.computePlanetaryTiming(justAfterSunrise, 21.4225, 39.8262, zone)
    val hijriBounds = AstronomyEngine.computeHijriYearBounds(justAfterSunrise, 21.4225, 39.8262, zone)

    assertEquals(1448, hijriBounds.hijriYear)
    assertEquals(muharram1Date, hijriBounds.startDate)
    assertEquals(1, AstronomyEngine.computeDailyCycle(justAfterSunrise, timing.sunriseMillis, timing.nextSunriseMillis, 114).index)
    assertEquals(1, AstronomyEngine.computeYearlyCycle(justAfterSunrise, hijriBounds.startMillis, hijriBounds.endMillis, 114).index)
    assertEquals(1, AstronomyEngine.computeDailyCycle(justAfterSunrise, timing.sunriseMillis, timing.nextSunriseMillis, 99).index)
    assertEquals(1, AstronomyEngine.computeYearlyCycle(justAfterSunrise, hijriBounds.startMillis, hijriBounds.endMillis, 99).index)

    // 1 minute before Sunrise on 1st Al-Muharram -> still closing 1447 AH (#114 and #99)
    val justBeforeSunrise = muharram1Sunrise - 60_000L
    val prevTiming = AstronomyEngine.computePlanetaryTiming(justBeforeSunrise, 21.4225, 39.8262, zone)
    val prevHijriBounds = AstronomyEngine.computeHijriYearBounds(justBeforeSunrise, 21.4225, 39.8262, zone)

    assertEquals(1447, prevHijriBounds.hijriYear)
    assertEquals(114, AstronomyEngine.computeDailyCycle(justBeforeSunrise, prevTiming.sunriseMillis, prevTiming.nextSunriseMillis, 114).index)
    assertEquals(114, AstronomyEngine.computeYearlyCycle(justBeforeSunrise, prevHijriBounds.startMillis, prevHijriBounds.endMillis, 114).index)
    assertEquals(99, AstronomyEngine.computeDailyCycle(justBeforeSunrise, prevTiming.sunriseMillis, prevTiming.nextSunriseMillis, 99).index)
    assertEquals(99, AstronomyEngine.computeYearlyCycle(justBeforeSunrise, prevHijriBounds.startMillis, prevHijriBounds.endMillis, 99).index)
  }

  @Test
  fun siderealMoonCalculatesValidMansionAndBounds() {
    val instant = ZonedDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()
    val moon = AstronomyEngine.computeSiderealMoon(instant)

    assertTrue(moon.siderealLongitudeDeg in 0.0..360.0)
    assertTrue(moon.mansionIndex in 1..28)
    assertTrue(moon.estimatedStartMillis < instant)
    assertTrue(moon.estimatedEndMillis > instant)
    assertTrue(moon.illuminationPercent in 0..100)
  }

  @Test
  fun autoLocationCatalogResolvesNearestCityAndTimeZone() {
    val lagosNearest = com.example.data.WorldLocationsCatalog.findNearestCity(6.50, 3.40)
    assertEquals("Lagos", lagosNearest.city)
    assertEquals("Nigeria", lagosNearest.country)

    val byTz = com.example.data.WorldLocationsCatalog.findByTimeZone("Africa/Lagos")
    assertEquals("Nigeria", byTz.country)
  }
}
