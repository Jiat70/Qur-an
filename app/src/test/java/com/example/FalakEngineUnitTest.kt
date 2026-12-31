package com.example

import com.example.data.AsmaUlHusnaCatalog
import com.example.data.LunarMansionsCatalog
import com.example.data.SurahCatalog
import com.example.domain.AbjadCalculator
import com.example.domain.AspectEngine
import com.example.domain.AspectType
import com.example.domain.AstronomyEngine
import com.example.domain.CycleStartAnchor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class FalakEngineUnitTest {
  @Test
  fun abjadExcludesAlForNamesAndIncludesAlInCalculator() {
    // 99 Names exclude ال (includeAl = false)
    assertEquals(298, AbjadCalculator.calculate("الرحمن", includeAl = false).totalValue)
    assertEquals(258, AbjadCalculator.calculate("الرحيم", includeAl = false).totalValue)
    assertEquals(129, AbjadCalculator.calculate("اللطيف", includeAl = false).totalValue)
    assertEquals(20, AbjadCalculator.calculate("الودود", includeAl = false).totalValue)
    assertEquals(360, AbjadCalculator.calculate("الرفيع", includeAl = false).totalValue)
    assertEquals(37, AbjadCalculator.calculate("الأول", includeAl = false).totalValue)
    assertEquals(1038, AbjadCalculator.calculate("ذو الجلال والإكرام", includeAl = false).totalValue)

    // Standalone Abjad calculator includes ال (includeAl = true): ا(1) + ل(30) + رحمن(298) = 329
    assertEquals(329, AbjadCalculator.calculate("الرحمن", includeAl = true).totalValue)
    assertEquals(289, AbjadCalculator.calculate("الرحيم", includeAl = true).totalValue)

    // 99 Names start from 1. الرحمن and end at 99. الصبور
    assertEquals(99, AsmaUlHusnaCatalog.allNames.size)
    assertEquals("الرحمن", AsmaUlHusnaCatalog.allNames.first().arabic)
    assertEquals("الصبور", AsmaUlHusnaCatalog.allNames.last().arabic)
    assertTrue(AsmaUlHusnaCatalog.allNames.all { it.abjad.totalValue > 0 })
  }

  @Test
  fun surahAndMansionCatalogsAreComplete() {
    assertEquals(114, SurahCatalog.allSurahs.size)
    assertEquals(28, LunarMansionsCatalog.allMansions.size)
    assertTrue(SurahCatalog.allSurahs.all { it.surahValue > 0L })
    assertEquals(10143L, SurahCatalog.getByNumber(1).surahValue)
    assertEquals(1824306L, SurahCatalog.getByNumber(2).surahValue)
    assertEquals(360696L, SurahCatalog.getByNumber(40).surahValue)
    assertEquals(13371L, SurahCatalog.getByNumber(100).surahValue)
    assertEquals(1002L, SurahCatalog.getByNumber(112).surahValue)
    assertEquals(4901L, SurahCatalog.getByNumber(114).surahValue)
  }

  @Test
  fun bismillahDeduplicationAndArabicLocalizationWorkCorrectly() {
    // Surah 1 keeps Bismillah as Ayah 1
    val fatihah = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    assertEquals(fatihah, com.example.data.QuranRepository.stripLeadingBismillahIfNeeded(1, 1, fatihah))

    // Surah 2 Ayah 1 strips API-prepended Bismillah so it doesn't display twice
    val baqarahApi = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الم"
    assertEquals("الم", com.example.data.QuranRepository.stripLeadingBismillahIfNeeded(2, 1, baqarahApi))

    // Surah 112 Ayah 1 strips API-prepended Bismillah
    val ikhlasApi = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ هُوَ ٱللَّهُ أَحَدٌ"
    assertEquals("قُلْ هُوَ ٱللَّهُ أَحَدٌ", com.example.data.QuranRepository.stripLeadingBismillahIfNeeded(112, 1, ikhlasApi))

    // Surah 27 Ayah 30 keeps middle Bismillah intact
    val naml30 = "إِنَّهُ مِن سُلَيْمَانَ وَإِنَّهُ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    assertEquals(naml30, com.example.data.QuranRepository.stripLeadingBismillahIfNeeded(27, 30, naml30))

    // Arabic localization covers planets, elements, zodiac signs, and Surah values
    val ar = com.example.localization.AppLocalization.stringsFor("ar")
    assertEquals("الشمس", ar.planetName(com.example.domain.Planet.SUN))
    assertEquals("ناري", ar.elementName("Fire"))
    assertEquals("الحمل", ar.zodiacSignName("Aries"))
    assertEquals("سورة الفاتحة", ar.surahHeaderTitle(SurahCatalog.getByNumber(1)))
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

  @Test
  fun lunarMansionsStartFrom5DegreesTaurusAndComputeMoonrise() {
    assertEquals(35.0, AstronomyEngine.MANSION_START_DEG, 1e-6)
    val firstMansion = LunarMansionsCatalog.getByIndex(1)
    val lastMansion = LunarMansionsCatalog.getByIndex(28)
    assertEquals(35.0, firstMansion.startDegree, 1e-6)
    assertEquals("Taurus", firstMansion.siderealSign)
    assertEquals(35.0, lastMansion.endDegree, 1e-4)

    val makkahZone = ZoneId.of("Asia/Riyadh")
    val date = LocalDate.of(2026, 12, 16)
    val instant = ZonedDateTime.of(date, LocalTime.of(10, 0), makkahZone).toInstant().toEpochMilli()
    val moonriseMakkah = AstronomyEngine.computeMoonriseTiming(
      date = date,
      referenceInstantMillis = instant,
      latitude = 21.4225,
      longitude = 39.8262,
      zoneId = makkahZone,
    )
    assertTrue(moonriseMakkah.nextMoonriseMillis >= instant)
    assertTrue(moonriseMakkah.todayMoonriseMillis != null || moonriseMakkah.nextMoonriseMillis > instant)

    val lagosZone = ZoneId.of("Africa/Lagos")
    val lagosInstant = ZonedDateTime.of(date, LocalTime.of(9, 0), lagosZone).toInstant().toEpochMilli()
    val moonriseLagos = AstronomyEngine.computeMoonriseTiming(
      date = date,
      referenceInstantMillis = lagosInstant,
      latitude = 6.5244,
      longitude = 3.3792,
      zoneId = lagosZone,
    )
    assertTrue(moonriseLagos.nextMoonriseMillis >= lagosInstant)
  }

  @Test
  fun separateAspectTablesComputeConjunctionSextileSquareTrineOpposition() {
    // 114 Qur'an Surahs centered on Surah 1 (Al-Fatihah)
    val surahAspects = AspectEngine.computeAspectTable(centerIndex = 1, totalItems = 114)
    assertEquals(5, surahAspects.size)

    val sConj = surahAspects.first { it.aspect == AspectType.CONJUNCTION }
    assertEquals(1, sConj.waxingIndex)
    assertEquals(1, sConj.waningIndex)

    val sSext = surahAspects.first { it.aspect == AspectType.SEXTILE }
    assertEquals(20, sSext.waxingIndex) // 1 + 19
    assertEquals(96, sSext.waningIndex) // 114 + 1 - 19 = 96
    assertEquals(60.0, sSext.actualAngleDeg, 1e-6)

    val sSquare = surahAspects.first { it.aspect == AspectType.SQUARE }
    assertEquals(30, sSquare.waxingIndex) // 1 + 29
    assertEquals(86, sSquare.waningIndex) // 114 + 1 - 29 = 86

    val sTrine = surahAspects.first { it.aspect == AspectType.TRINE }
    assertEquals(39, sTrine.waxingIndex) // 1 + 38
    assertEquals(77, sTrine.waningIndex) // 114 + 1 - 38 = 77
    assertEquals(120.0, sTrine.actualAngleDeg, 1e-6)

    val sOpp = surahAspects.first { it.aspect == AspectType.OPPOSITION }
    assertEquals(58, sOpp.waxingIndex) // 1 + 57
    assertEquals(58, sOpp.waningIndex)
    assertEquals(180.0, sOpp.actualAngleDeg, 1e-6)

    // 99 Names of Allah centered on Name 1 (الرحمن)
    val nameAspects = AspectEngine.computeAspectTable(centerIndex = 1, totalItems = 99)
    assertEquals(5, nameAspects.size)

    val nConj = nameAspects.first { it.aspect == AspectType.CONJUNCTION }
    assertEquals(1, nConj.waxingIndex)
    assertEquals(1, nConj.waningIndex)

    val nSext = nameAspects.first { it.aspect == AspectType.SEXTILE }
    assertEquals(18, nSext.waxingIndex) // 1 + 17
    assertEquals(83, nSext.waningIndex) // 99 + 1 - 17 = 83

    val nSquare = nameAspects.first { it.aspect == AspectType.SQUARE }
    assertEquals(26, nSquare.waxingIndex) // 1 + 25
    assertEquals(75, nSquare.waningIndex) // 99 + 1 - 25 = 75

    val nTrine = nameAspects.first { it.aspect == AspectType.TRINE }
    assertEquals(34, nTrine.waxingIndex) // 1 + 33
    assertEquals(67, nTrine.waningIndex) // 99 + 1 - 33 = 67
    assertEquals(120.0, nTrine.actualAngleDeg, 1e-6)

    val nOpp = nameAspects.first { it.aspect == AspectType.OPPOSITION }
    assertEquals(50, nOpp.waxingIndex) // 1 + 49
    assertEquals(51, nOpp.waningIndex) // 99 + 1 - 49 = 51

    // Arabic localization check for new strings
    val ar = com.example.localization.AppLocalization.stringsFor("ar")
    assertEquals("اقتران", ar.aspectName(AspectType.CONJUNCTION))
    assertEquals("تثليث", ar.aspectName(AspectType.TRINE))
    assertEquals("مقابلة", ar.aspectName(AspectType.OPPOSITION))
    assertEquals("شروق القمر", ar.moonriseLabel)
  }

  @Test
  fun selectableSunriseAndMoonriseAnchorsProduceValidCycleBounds() {
    val zone = ZoneId.of("Africa/Lagos")
    val instant = ZonedDateTime.of(2026, 12, 16, 14, 0, 0, 0, zone).toInstant().toEpochMilli()

    val sunriseTiming = AstronomyEngine.computePlanetaryTiming(
      instantMillis = instant,
      latitude = 6.5244,
      longitude = 3.3792,
      zoneId = zone,
      anchor = CycleStartAnchor.SUNRISE,
    )
    val moonriseTiming = AstronomyEngine.computePlanetaryTiming(
      instantMillis = instant,
      latitude = 6.5244,
      longitude = 3.3792,
      zoneId = zone,
      anchor = CycleStartAnchor.MOONRISE,
    )

    assertEquals(24, sunriseTiming.all24Hours.size)
    assertEquals(24, moonriseTiming.all24Hours.size)
    assertTrue(instant in moonriseTiming.sunriseMillis until moonriseTiming.nextSunriseMillis)
    assertTrue(moonriseTiming.sunriseMillis != sunriseTiming.sunriseMillis)

    val moonYearBounds = AstronomyEngine.computeHijriYearBounds(
      instantMillis = instant,
      latitude = 6.5244,
      longitude = 3.3792,
      zoneId = zone,
      anchor = CycleStartAnchor.MOONRISE,
    )
    assertTrue(instant in moonYearBounds.startMillis until moonYearBounds.endMillis)

    val en = com.example.localization.AppLocalization.stringsFor("en")
    assertTrue(en.dailyOriginLabel(CycleStartAnchor.SUNRISE).contains(en.sunriseLabel))
    assertTrue(en.dailyOriginLabel(CycleStartAnchor.MOONRISE).contains(en.moonriseLabel))
  }

  @Test
  fun aspectSearchMatchesNamesAnglesArabicAndExtraTokens() {
    val rows = AspectEngine.computeAspectTable(centerIndex = 1, totalItems = 114)
    val trine = rows.first { it.aspect == AspectType.TRINE }
    val square = rows.first { it.aspect == AspectType.SQUARE }

    val ar = com.example.localization.AppLocalization.stringsFor("ar")
    val fr = com.example.localization.AppLocalization.stringsFor("fr")

    assertTrue(AspectEngine.matchesAspectQuery(trine, "trine", "Trine"))
    assertTrue(AspectEngine.matchesAspectQuery(trine, "120°", "Trine"))
    assertTrue(AspectEngine.matchesAspectQuery(trine, "تثليث", ar.aspectName(AspectType.TRINE)))
    assertTrue(AspectEngine.matchesAspectQuery(trine, "trigone", fr.aspectName(AspectType.TRINE)))
    assertTrue(AspectEngine.matchesAspectQuery(trine, "baqarah", "Trine", listOf("Al-Baqarah", "1824306")))
    assertTrue(AspectEngine.matchesAspectQuery(trine, "298", "Trine", listOf("الرحمن", "298")))
    assertTrue(!AspectEngine.matchesAspectQuery(square, "trine", "Square", listOf("Yasin")))
    assertTrue(!AspectEngine.matchesAspectQuery(square, "180", "Square"))
  }

  @Test
  fun universalLocationsAndAllTenLanguagesAreLocalized() {
    val countries = com.example.data.WorldLocationsCatalog.countries
    assertTrue("Expected >= 100 countries, got ${countries.size}", countries.size >= 100)
    assertTrue(
      "Expected >= 180 cities, got ${com.example.data.WorldLocationsCatalog.allCities.size}",
      com.example.data.WorldLocationsCatalog.allCities.size >= 180,
    )

    // Country name localization via ISO code
    val ngAr = com.example.ui.TimeFormatting.localizedCountryName("NG", "Nigeria", "ar")
    val ngEn = com.example.ui.TimeFormatting.localizedCountryName("NG", "Nigeria", "en")
    assertEquals("Nigeria", ngEn)
    assertTrue("Expected Arabic name for Nigeria, got $ngAr", ngAr.isNotBlank() && ngAr != "Nigeria")

    // Ensure all 10 supported languages populate the new localization fields
    val langs = com.example.localization.AppLocalization.supportedLanguages
    assertEquals(10, langs.size)
    langs.forEach { lang ->
      val s = com.example.localization.AppLocalization.stringsFor(lang.code)
      assertTrue("${lang.code} searchAspectHint blank", s.searchAspectHint.isNotBlank())
      assertTrue("${lang.code} inspectAnyLabel blank", s.inspectAnyLabel.isNotBlank())
      assertTrue("${lang.code} resetToActiveLabel blank", s.resetToActiveLabel.isNotBlank())
      assertTrue("${lang.code} noMatchingAspectsLabel blank", s.noMatchingAspectsLabel.isNotBlank())
      assertTrue("${lang.code} searchingLocationsLabel blank", s.searchingLocationsLabel.isNotBlank())
      assertTrue("${lang.code} worldwideResultsLabel blank", s.worldwideResultsLabel.isNotBlank())
      assertTrue("${lang.code} noLocationsFoundLabel blank", s.noLocationsFoundLabel.isNotBlank())
      assertTrue("${lang.code} allCountriesLabel blank", s.allCountriesLabel.isNotBlank())
      assertTrue("${lang.code} loadSurahErrorLabel blank", s.loadSurahErrorLabel.isNotBlank())
      assertTrue("${lang.code} emptySurahResponseLabel blank", s.emptySurahResponseLabel.isNotBlank())
      assertTrue("${lang.code} meaningLabel blank", s.meaningLabel.isNotBlank())
      assertTrue("${lang.code} functionalityLabel blank", s.functionalityLabel.isNotBlank())
      assertTrue("${lang.code} favorableForLabel blank", s.favorableForLabel.isNotBlank())
      assertTrue("${lang.code} cautionLabel blank", s.cautionLabel.isNotBlank())
      assertTrue("${lang.code} zoomInLabel blank", s.zoomInLabel.isNotBlank())
      assertTrue("${lang.code} zoomOutLabel blank", s.zoomOutLabel.isNotBlank())
      assertTrue("${lang.code} resetZoomLabel blank", s.resetZoomLabel.isNotBlank())
    }
  }

  @Test
  fun zoomControlConfigClampsAndStepsCleanly() {
    assertEquals("100%", com.example.ui.components.ZoomControlConfig.percentLabel(1.0f))
    assertEquals(1.1f, com.example.ui.components.ZoomControlConfig.step(1.0f, 0.1f), 1e-4f)
    assertEquals(0.9f, com.example.ui.components.ZoomControlConfig.step(1.0f, -0.1f), 1e-4f)
    assertEquals(
      com.example.ui.components.ZoomControlConfig.MAX_SCALE,
      com.example.ui.components.ZoomControlConfig.step(1.8f, 0.2f),
      1e-4f,
    )
    assertEquals(
      com.example.ui.components.ZoomControlConfig.MIN_SCALE,
      com.example.ui.components.ZoomControlConfig.step(0.8f, -0.2f),
      1e-4f,
    )
    assertEquals("110%", com.example.ui.components.ZoomControlConfig.percentLabel(1.0999f))
  }

  @Test
  fun divineNamesMeaningsAndLunarMansionFunctionsAreComplete() {
    assertTrue(AsmaUlHusnaCatalog.allNames.all { it.meaningEn.isNotBlank() && it.meaningAr.isNotBlank() })
    assertTrue(
      LunarMansionsCatalog.allMansions.all {
        it.functionalityEn.isNotBlank() &&
          it.functionalityAr.isNotBlank() &&
          it.cautionEn.isNotBlank() &&
          it.cautionAr.isNotBlank()
      }
    )

    val ar = com.example.localization.AppLocalization.stringsFor("ar")
    val en = com.example.localization.AppLocalization.stringsFor("en")
    val ha = com.example.localization.AppLocalization.stringsFor("ha")
    val rahman = AsmaUlHusnaCatalog.getByNumber(1)
    assertEquals(rahman.meaningAr, ar.divineNameMeaning(rahman))
    assertEquals(rahman.meaningEn, en.divineNameMeaning(rahman))
    assertTrue(ha.divineNameMeaning(rahman).contains("Rahama"))

    AsmaUlHusnaCatalog.allNames.forEach { name ->
      val hausaMeaning = ha.divineNameMeaning(name)
      assertTrue("Blank Hausa meaning for #${name.number}", hausaMeaning.isNotBlank())
      assertTrue(
        "Hausa meaning for #${name.number} should differ from English",
        hausaMeaning != name.meaningEn,
      )
    }

    val firstMansion = LunarMansionsCatalog.getByIndex(1)
    assertEquals(firstMansion.functionalityAr, ar.mansionFunctionality(firstMansion))
    assertEquals(firstMansion.functionalityEn, en.mansionFunctionality(firstMansion))
  }
}
