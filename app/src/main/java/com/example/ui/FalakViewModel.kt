package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AsmaUlHusnaCatalog
import com.example.data.CityLocation
import com.example.data.DeviceLocationDetector
import com.example.data.DivineName
import com.example.data.LocationDetectionResult
import com.example.data.LunarMansionInfo
import com.example.data.LunarMansionsCatalog
import com.example.data.QuranApiService
import com.example.data.QuranRepository
import com.example.data.SurahCatalog
import com.example.data.SurahInfo
import com.example.data.SurahTextState
import com.example.data.UniversalLocationSearchRepository
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.data.WorldLocationsCatalog
import com.example.data.local.SurahCacheDatabase
import com.example.domain.AbjadCalculator
import com.example.domain.AbjadResult
import com.example.domain.AspectEngine
import com.example.domain.AspectTableRow
import com.example.domain.AstronomyEngine
import com.example.domain.CycleSlice
import com.example.domain.CycleStartAnchor
import com.example.domain.MoonriseTiming
import com.example.domain.PlanetaryTiming
import com.example.domain.SiderealMoonState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class FalakUiState(
  val settings: UserSettings = UserSettings(),
  val selectedLocation: CityLocation = WorldLocationsCatalog.defaultCity,
  val isLiveMode: Boolean = true,
  val activeInstantMillis: Long = System.currentTimeMillis(),
  val hijriYearBounds: AstronomyEngine.HijriYearBounds,
  val planetaryTiming: PlanetaryTiming,
  val dailySurahSlice: CycleSlice,
  val dailySurah: SurahInfo,
  val yearlySurahSlice: CycleSlice,
  val yearlySurah: SurahInfo,
  val dailyNameSlice: CycleSlice,
  val dailyName: DivineName,
  val yearlyNameSlice: CycleSlice,
  val yearlyName: DivineName,
  val siderealMoon: SiderealMoonState,
  val todaySolarSunriseMillis: Long,
  val todaySolarSunsetMillis: Long,
  val moonriseTiming: MoonriseTiming,
  val currentMansion: LunarMansionInfo,
  val dailySurahWindows: List<Pair<Long, Long>>,
  val yearlySurahWindows: List<Pair<Long, Long>>,
  val dailyNameWindows: List<Pair<Long, Long>>,
  val yearlyNameWindows: List<Pair<Long, Long>>,
  val dailySurahAspects: List<AspectTableRow>,
  val yearlySurahAspects: List<AspectTableRow>,
  val dailyNameAspects: List<AspectTableRow>,
  val yearlyNameAspects: List<AspectTableRow>,
  val surahTextStates: Map<Int, SurahTextState> = emptyMap(),
  val customAbjadInput: String = "رفيع درجة ودود",
  val customAbjadResult: AbjadResult = AbjadCalculator.calculate("رفيع درجة ودود", includeAl = true),
  val isDetectingLocation: Boolean = false,
  val locationPermissionDenied: Boolean = false,
  val locationSearchResults: List<CityLocation> = emptyList(),
  val isSearchingLocations: Boolean = false,
  val locationSearchFailed: Boolean = false,
  val prefsLoaded: Boolean = false,
)

class FalakViewModel(application: Application) : AndroidViewModel(application) {
  private val prefsRepo = UserPreferencesRepository(application)
  private val locationDetector = DeviceLocationDetector(application)
  private val locationSearchRepo = UniversalLocationSearchRepository()
  private var locationSearchJob: Job? = null
  private val quranRepo = QuranRepository(
    api = QuranApiService.create(),
    dao = SurahCacheDatabase.getInstance(application).surahCacheDao(),
  )

  private var cachedSettings = UserSettings()
  private var cachedLocation = WorldLocationsCatalog.findByTimeZone(ZoneId.systemDefault().id)
  private var isLiveMode = true
  private var customInstantMillis = System.currentTimeMillis()
  private var lastScheduleKey: String = ""
  private var cachedDailySurahWindows: List<Pair<Long, Long>> = emptyList()
  private var cachedYearlySurahWindows: List<Pair<Long, Long>> = emptyList()
  private var cachedDailyNameWindows: List<Pair<Long, Long>> = emptyList()
  private var cachedYearlyNameWindows: List<Pair<Long, Long>> = emptyList()
  private var lastMoonriseKey: String = ""
  private var cachedMoonriseTiming: MoonriseTiming? = null
  private var lastPlanetaryKey: String = ""
  private var cachedPlanetaryTiming: PlanetaryTiming? = null
  private var lastHijriKey: String = ""
  private var cachedHijriBounds: AstronomyEngine.HijriYearBounds? = null
  private var isDetectingLocationFlag = false
  private var locationPermissionDeniedFlag = false
  private var prefsLoadedFlag = false

  private val _uiState = MutableStateFlow(
    computeState(
      settings = UserSettings(),
      location = WorldLocationsCatalog.findByTimeZone(ZoneId.systemDefault().id),
      isLive = true,
      instantMillis = System.currentTimeMillis(),
    )
  )
  val uiState: StateFlow<FalakUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      prefsRepo.settingsFlow.collect { settings ->
        prefsLoadedFlag = true
        cachedSettings = settings
        cachedLocation = if (settings.latitude != null && settings.longitude != null && settings.timeZoneId != null) {
          CityLocation(
            country = settings.country,
            countryCode = settings.countryCode,
            city = settings.city,
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneId = settings.timeZoneId,
          )
        } else if (settings.isAutoLocation) {
          WorldLocationsCatalog.findByTimeZone(ZoneId.systemDefault().id)
        } else {
          WorldLocationsCatalog.allCities.firstOrNull {
            it.country == settings.country && it.city == settings.city
          } ?: WorldLocationsCatalog.defaultCity
        }
        refreshNow()
      }
    }

    viewModelScope.launch {
      while (true) {
        if (isLiveMode) {
          refreshNow()
        }
        delay(1000L)
      }
    }
  }

  private fun refreshNow() {
    val instant = if (isLiveMode) System.currentTimeMillis() else customInstantMillis
    val current = _uiState.value
    val next = computeState(
      settings = cachedSettings,
      location = cachedLocation,
      isLive = isLiveMode,
      instantMillis = instant,
      existingTextStates = current.surahTextStates,
      customInput = current.customAbjadInput,
      customResult = current.customAbjadResult,
      locationSearchResults = current.locationSearchResults,
      isSearchingLocations = current.isSearchingLocations,
      locationSearchFailed = current.locationSearchFailed,
    )
    _uiState.value = next
  }

  private fun computeState(
    settings: UserSettings,
    location: CityLocation,
    isLive: Boolean,
    instantMillis: Long,
    existingTextStates: Map<Int, SurahTextState> = emptyMap(),
    customInput: String = "رفيع درجة ودود",
    customResult: AbjadResult = AbjadCalculator.calculate("رفيع درجة ودود", includeAl = true),
    locationSearchResults: List<CityLocation> = emptyList(),
    isSearchingLocations: Boolean = false,
    locationSearchFailed: Boolean = false,
  ): FalakUiState {
    val zoneId = runCatching { ZoneId.of(location.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
    val anchor = settings.cycleStartAnchor

    val planetaryCacheKey = "${location.city}_${location.latitude}_${location.longitude}_${anchor.name}"
    val existingPlanetary = cachedPlanetaryTiming
    val planetary = if (
      planetaryCacheKey == lastPlanetaryKey &&
      existingPlanetary != null &&
      instantMillis >= existingPlanetary.sunriseMillis &&
      instantMillis < existingPlanetary.nextSunriseMillis
    ) {
      val updatedHour = existingPlanetary.all24Hours.firstOrNull {
        instantMillis >= it.startTimeMillis && instantMillis < it.endTimeMillis
      } ?: existingPlanetary.all24Hours.last()
      existingPlanetary.copy(currentHour = updatedHour)
    } else {
      lastPlanetaryKey = planetaryCacheKey
      AstronomyEngine.computePlanetaryTiming(
        instantMillis = instantMillis,
        latitude = location.latitude,
        longitude = location.longitude,
        zoneId = zoneId,
        anchor = anchor,
      ).also { cachedPlanetaryTiming = it }
    }

    val existingHijri = cachedHijriBounds
    val hijriBounds = if (
      planetaryCacheKey == lastHijriKey &&
      existingHijri != null &&
      instantMillis >= existingHijri.startMillis &&
      instantMillis < existingHijri.endMillis
    ) {
      existingHijri
    } else {
      lastHijriKey = planetaryCacheKey
      AstronomyEngine.computeHijriYearBounds(
        instantMillis = instantMillis,
        latitude = location.latitude,
        longitude = location.longitude,
        zoneId = zoneId,
        anchor = anchor,
      ).also { cachedHijriBounds = it }
    }

    val dailySurahSlice = AstronomyEngine.computeDailyCycle(
      instantMillis = instantMillis,
      dayStartSunriseMillis = planetary.sunriseMillis,
      nextSunriseMillis = planetary.nextSunriseMillis,
      totalItems = 114,
    )
    val yearlySurahSlice = AstronomyEngine.computeYearlyCycle(
      instantMillis = instantMillis,
      yearStartMillis = hijriBounds.startMillis,
      yearEndMillis = hijriBounds.endMillis,
      totalItems = 114,
    )

    val dailyNameSlice = AstronomyEngine.computeDailyCycle(
      instantMillis = instantMillis,
      dayStartSunriseMillis = planetary.sunriseMillis,
      nextSunriseMillis = planetary.nextSunriseMillis,
      totalItems = 99,
    )
    val yearlyNameSlice = AstronomyEngine.computeYearlyCycle(
      instantMillis = instantMillis,
      yearStartMillis = hijriBounds.startMillis,
      yearEndMillis = hijriBounds.endMillis,
      totalItems = 99,
    )

    val moon = AstronomyEngine.computeSiderealMoon(instantMillis)
    val currentMansion = LunarMansionsCatalog.getByIndex(moon.mansionIndex)

    val civilDate = Instant.ofEpochMilli(instantMillis).atZone(zoneId).toLocalDate()
    val (todaySolarRise, todaySolarSet) = AstronomyEngine.computeSunriseSunset(
      date = civilDate,
      latitude = location.latitude,
      longitude = location.longitude,
      zoneId = zoneId,
    )
    val moonriseKey = "${location.city}_${location.latitude}_${location.longitude}_$civilDate"
    val existingMoonrise = cachedMoonriseTiming
    val moonriseTiming = if (
      moonriseKey == lastMoonriseKey &&
      existingMoonrise != null &&
      instantMillis < existingMoonrise.nextMoonriseMillis
    ) {
      existingMoonrise
    } else {
      lastMoonriseKey = moonriseKey
      AstronomyEngine.computeMoonriseTiming(
        date = civilDate,
        referenceInstantMillis = instantMillis,
        latitude = location.latitude,
        longitude = location.longitude,
        zoneId = zoneId,
      ).also { cachedMoonriseTiming = it }
    }

    val scheduleKey = "${location.city}_${planetary.planetaryDayDate}_${hijriBounds.hijriYear}_${anchor.name}"
    if (scheduleKey != lastScheduleKey) {
      lastScheduleKey = scheduleKey
      cachedDailySurahWindows = AstronomyEngine.computeAllDailyWindows(
        planetary.sunriseMillis, planetary.nextSunriseMillis, 114
      )
      cachedYearlySurahWindows = AstronomyEngine.computeAllYearlyWindows(
        hijriBounds.startMillis, hijriBounds.endMillis, 114
      )
      cachedDailyNameWindows = AstronomyEngine.computeAllDailyWindows(
        planetary.sunriseMillis, planetary.nextSunriseMillis, 99
      )
      cachedYearlyNameWindows = AstronomyEngine.computeAllYearlyWindows(
        hijriBounds.startMillis, hijriBounds.endMillis, 99
      )
    }

    val dailySurahAspects = AspectEngine.computeAspectTable(dailySurahSlice.index, 114)
    val yearlySurahAspects = AspectEngine.computeAspectTable(yearlySurahSlice.index, 114)
    val dailyNameAspects = AspectEngine.computeAspectTable(dailyNameSlice.index, 99)
    val yearlyNameAspects = AspectEngine.computeAspectTable(yearlyNameSlice.index, 99)

    return FalakUiState(
      settings = settings,
      selectedLocation = location,
      isLiveMode = isLive,
      activeInstantMillis = instantMillis,
      hijriYearBounds = hijriBounds,
      planetaryTiming = planetary,
      dailySurahSlice = dailySurahSlice,
      dailySurah = SurahCatalog.getByNumber(dailySurahSlice.index),
      yearlySurahSlice = yearlySurahSlice,
      yearlySurah = SurahCatalog.getByNumber(yearlySurahSlice.index),
      dailyNameSlice = dailyNameSlice,
      dailyName = AsmaUlHusnaCatalog.getByNumber(dailyNameSlice.index),
      yearlyNameSlice = yearlyNameSlice,
      yearlyName = AsmaUlHusnaCatalog.getByNumber(yearlyNameSlice.index),
      siderealMoon = moon,
      todaySolarSunriseMillis = todaySolarRise,
      todaySolarSunsetMillis = todaySolarSet,
      moonriseTiming = moonriseTiming,
      currentMansion = currentMansion,
      dailySurahWindows = cachedDailySurahWindows,
      yearlySurahWindows = cachedYearlySurahWindows,
      dailyNameWindows = cachedDailyNameWindows,
      yearlyNameWindows = cachedYearlyNameWindows,
      dailySurahAspects = dailySurahAspects,
      yearlySurahAspects = yearlySurahAspects,
      dailyNameAspects = dailyNameAspects,
      yearlyNameAspects = yearlyNameAspects,
      surahTextStates = existingTextStates,
      customAbjadInput = customInput,
      customAbjadResult = customResult,
      isDetectingLocation = isDetectingLocationFlag,
      locationPermissionDenied = locationPermissionDeniedFlag,
      locationSearchResults = locationSearchResults,
      isSearchingLocations = isSearchingLocations,
      locationSearchFailed = locationSearchFailed,
      prefsLoaded = prefsLoadedFlag,
    )
  }

  fun hasLocationPermission(): Boolean = locationDetector.hasLocationPermission()

  fun detectLocationNow(allowNetworkFallbackIfNoPermission: Boolean = true) {
    if (isDetectingLocationFlag) return
    viewModelScope.launch {
      isDetectingLocationFlag = true
      locationPermissionDeniedFlag = !locationDetector.hasLocationPermission()
      refreshNow()
      when (
        val result = locationDetector.detectCurrentLocation(
          allowNetworkFallbackIfNoPermission = allowNetworkFallbackIfNoPermission,
          languageCode = cachedSettings.languageCode,
        )
      ) {
        is LocationDetectionResult.Success -> {
          prefsRepo.setAutoDetectedLocation(result.location)
        }
        is LocationDetectionResult.Unavailable -> {
          prefsRepo.setAutoDetectedLocation(result.fallbackLocation)
        }
        is LocationDetectionResult.PermissionRequired -> {
          locationPermissionDeniedFlag = true
        }
      }
      isDetectingLocationFlag = false
      refreshNow()
    }
  }

  fun onLocationPermissionResult(granted: Boolean) {
    locationPermissionDeniedFlag = !granted
    detectLocationNow(allowNetworkFallbackIfNoPermission = true)
  }

  fun searchLocations(query: String) {
    locationSearchJob?.cancel()
    val trimmed = query.trim()
    if (trimmed.length < 2) {
      _uiState.update {
        it.copy(
          locationSearchResults = emptyList(),
          isSearchingLocations = false,
          locationSearchFailed = false,
        )
      }
      return
    }
    locationSearchJob = viewModelScope.launch {
      _uiState.update { it.copy(isSearchingLocations = true, locationSearchFailed = false) }
      delay(350L)
      val outcome = locationSearchRepo.searchWorldwide(trimmed, cachedSettings.languageCode)
      _uiState.update {
        it.copy(
          locationSearchResults = outcome.results,
          isSearchingLocations = false,
          locationSearchFailed = outcome.networkFailed,
        )
      }
    }
  }

  fun clearLocationSearch() {
    locationSearchJob?.cancel()
    _uiState.update {
      it.copy(
        locationSearchResults = emptyList(),
        isSearchingLocations = false,
        locationSearchFailed = false,
      )
    }
  }

  fun setLanguage(code: String) {
    viewModelScope.launch { prefsRepo.setLanguage(code) }
  }

  fun setLocation(city: CityLocation) {
    viewModelScope.launch { prefsRepo.setManualLocation(city) }
  }

  fun setArabicFontSize(sizeSp: Float) {
    viewModelScope.launch { prefsRepo.setArabicFontSize(sizeSp) }
  }

  fun setZoomScale(scale: Float) {
    viewModelScope.launch { prefsRepo.setZoomScale(scale) }
  }

  fun setDarkTheme(dark: Boolean) {
    viewModelScope.launch { prefsRepo.setDarkTheme(dark) }
  }

  fun setCycleStartAnchor(anchor: CycleStartAnchor) {
    viewModelScope.launch { prefsRepo.setCycleStartAnchor(anchor) }
  }

  fun setCustomDateTime(date: LocalDate, time: LocalTime) {
    val zoneId = runCatching { ZoneId.of(cachedLocation.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
    customInstantMillis = ZonedDateTime.of(date, time, zoneId).toInstant().toEpochMilli()
    isLiveMode = false
    refreshNow()
  }

  fun resetToLive() {
    isLiveMode = true
    refreshNow()
  }

  fun ensureSurahLoaded(surahNumber: Int, forceReload: Boolean = false) {
    val current = _uiState.value.surahTextStates[surahNumber]
    if (!forceReload && (current is SurahTextState.Success || current is SurahTextState.Loading)) {
      return
    }
    _uiState.update { state ->
      state.copy(surahTextStates = state.surahTextStates + (surahNumber to SurahTextState.Loading))
    }
    viewModelScope.launch {
      val result = quranRepo.loadSurahArabicText(surahNumber)
      _uiState.update { state ->
        state.copy(surahTextStates = state.surahTextStates + (surahNumber to result))
      }
    }
  }

  fun updateCustomAbjadInput(input: String) {
    val result = AbjadCalculator.calculate(input, includeAl = true)
    _uiState.update { it.copy(customAbjadInput = input, customAbjadResult = result) }
  }
}
