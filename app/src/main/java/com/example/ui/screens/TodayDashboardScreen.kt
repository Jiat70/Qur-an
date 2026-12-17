package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.localization.LocalizedStrings
import com.example.ui.FalakUiState
import com.example.ui.components.DivineNameMovementCard
import com.example.ui.components.NamesAspectTableCard
import com.example.ui.components.PlanetaryRulerCard
import com.example.ui.components.SiderealMansionCard
import com.example.ui.components.SurahAspectTableCard
import com.example.ui.components.SurahMovementCard
import java.time.ZoneId

@Composable
fun TodayDashboardScreen(
  state: FalakUiState,
  strings: LocalizedStrings,
  zoneId: ZoneId,
  onRequestLoadSurah: (Int) -> Unit,
  onChangeArabicFontSize: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var dailySurahExpanded by rememberSaveable { mutableStateOf(false) }
  var yearlySurahExpanded by rememberSaveable { mutableStateOf(false) }
  var surahAspectExpanded by rememberSaveable { mutableStateOf(false) }
  var namesAspectExpanded by rememberSaveable { mutableStateOf(false) }
  var surahAspectYearly by rememberSaveable { mutableStateOf(false) }
  var namesAspectYearly by rememberSaveable { mutableStateOf(false) }
  var mansionsExpanded by rememberSaveable { mutableStateOf(false) }

  val anchor = state.settings.cycleStartAnchor
  val dailyOrigin = strings.dailyOriginLabel(anchor)
  val yearlyOrigin = strings.yearlyOriginLabel(
    state.hijriYearBounds.hijriYear,
    state.hijriYearBounds.startDate.toString(),
    anchor,
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SurahMovementCard(
      title = strings.dailySurahMovement,
      surah = state.dailySurah,
      slice = state.dailySurahSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = false,
      isExpanded = dailySurahExpanded,
      surahTextState = state.surahTextStates[state.dailySurah.number],
      arabicFontSizeSp = state.settings.arabicFontSizeSp,
      onToggleExpand = { dailySurahExpanded = !dailySurahExpanded },
      onRequestLoadSurah = { onRequestLoadSurah(state.dailySurah.number) },
      onChangeArabicFontSize = onChangeArabicFontSize,
      testTagPrefix = "today_daily_surah",
      cycleOriginLabel = dailyOrigin,
    )

    SurahMovementCard(
      title = strings.yearlySurahMovement,
      surah = state.yearlySurah,
      slice = state.yearlySurahSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = true,
      isExpanded = yearlySurahExpanded,
      surahTextState = state.surahTextStates[state.yearlySurah.number],
      arabicFontSizeSp = state.settings.arabicFontSizeSp,
      onToggleExpand = { yearlySurahExpanded = !yearlySurahExpanded },
      onRequestLoadSurah = { onRequestLoadSurah(state.yearlySurah.number) },
      onChangeArabicFontSize = onChangeArabicFontSize,
      testTagPrefix = "today_yearly_surah",
      cycleOriginLabel = yearlyOrigin,
    )

    DivineNameMovementCard(
      title = strings.dailyNameMovement,
      name = state.dailyName,
      slice = state.dailyNameSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = false,
      cycleOriginLabel = dailyOrigin,
    )

    DivineNameMovementCard(
      title = strings.yearlyNameMovement,
      name = state.yearlyName,
      slice = state.yearlyNameSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = true,
      cycleOriginLabel = yearlyOrigin,
    )

    SurahAspectTableCard(
      dailySurah = state.dailySurah,
      yearlySurah = state.yearlySurah,
      dailyAspects = state.dailySurahAspects,
      yearlyAspects = state.yearlySurahAspects,
      dailyWindows = state.dailySurahWindows,
      yearlyWindows = state.yearlySurahWindows,
      isYearlySelected = surahAspectYearly,
      onSelectCycle = { surahAspectYearly = it },
      isExpanded = surahAspectExpanded,
      onToggleExpand = { surahAspectExpanded = !surahAspectExpanded },
      zoneId = zoneId,
      strings = strings,
      testTagPrefix = "today_surah_aspect",
    )

    NamesAspectTableCard(
      dailyName = state.dailyName,
      yearlyName = state.yearlyName,
      dailyAspects = state.dailyNameAspects,
      yearlyAspects = state.yearlyNameAspects,
      dailyWindows = state.dailyNameWindows,
      yearlyWindows = state.yearlyNameWindows,
      isYearlySelected = namesAspectYearly,
      onSelectCycle = { namesAspectYearly = it },
      isExpanded = namesAspectExpanded,
      onToggleExpand = { namesAspectExpanded = !namesAspectExpanded },
      zoneId = zoneId,
      strings = strings,
      testTagPrefix = "today_names_aspect",
    )

    PlanetaryRulerCard(
      timing = state.planetaryTiming,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      moonriseTiming = state.moonriseTiming,
      cycleAnchor = anchor,
      todaySolarSunriseMillis = state.todaySolarSunriseMillis,
      todaySolarSunsetMillis = state.todaySolarSunsetMillis,
    )

    SiderealMansionCard(
      moonState = state.siderealMoon,
      mansion = state.currentMansion,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isDropdownExpanded = mansionsExpanded,
      onToggleDropdown = { mansionsExpanded = !mansionsExpanded },
      moonriseTiming = state.moonriseTiming,
    )
  }
}
