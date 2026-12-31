package com.example

import android.Manifest
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.CycleStartAnchor
import com.example.localization.AppLocalization
import com.example.ui.FalakViewModel
import com.example.ui.components.CycleAnchorSelectorBar
import com.example.ui.components.DateTimePickerFlow
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.SacredHeaderBanner
import com.example.ui.components.UniversalControlBar
import com.example.ui.components.ZoomControlBar
import com.example.ui.screens.CosmosMansionsScreen
import com.example.ui.screens.NamesAbjadScreen
import com.example.ui.screens.SurahsScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.TimeFormatting
import com.example.ui.theme.SeawayFalakTheme
import java.time.ZoneId
import java.util.Locale

private enum class AppTab {
  TODAY, SURAHS, NAMES, COSMOS
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: FalakViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()

      val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
      ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
      }

      val triggerAutoDetect = {
        if (viewModel.hasLocationPermission()) {
          viewModel.detectLocationNow()
        } else {
          permissionLauncher.launch(
            arrayOf(
              Manifest.permission.ACCESS_FINE_LOCATION,
              Manifest.permission.ACCESS_COARSE_LOCATION,
            )
          )
        }
      }

      var startupDetectionTriggered by rememberSaveable { mutableStateOf(false) }
      LaunchedEffect(state.prefsLoaded, state.settings.isAutoLocation) {
        if (state.prefsLoaded && !startupDetectionTriggered && state.settings.isAutoLocation) {
          startupDetectionTriggered = true
          triggerAutoDetect()
        }
      }

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner, state.prefsLoaded, state.settings.isAutoLocation) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_RESUME && state.prefsLoaded && state.settings.isAutoLocation) {
            if (viewModel.hasLocationPermission()) {
              viewModel.detectLocationNow(allowNetworkFallbackIfNoPermission = true)
            }
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      SeawayFalakTheme(darkTheme = state.settings.darkTheme) {
        SeawayFalakApp(
          state = state,
          onSelectLanguage = viewModel::setLanguage,
          onSelectLocation = viewModel::setLocation,
          onAutoDetectLocation = triggerAutoDetect,
          onSearchLocations = viewModel::searchLocations,
          onClearLocationSearch = viewModel::clearLocationSearch,
          onApplyDateTime = viewModel::setCustomDateTime,
          onResetToLive = viewModel::resetToLive,
          onToggleTheme = { viewModel.setDarkTheme(!state.settings.darkTheme) },
          onSelectCycleAnchor = viewModel::setCycleStartAnchor,
          onRequestLoadSurah = viewModel::ensureSurahLoaded,
          onChangeArabicFontSize = viewModel::setArabicFontSize,
          onChangeZoomScale = viewModel::setZoomScale,
          onUpdateCustomAbjad = viewModel::updateCustomAbjadInput,
        )
      }
    }
  }
}

@Composable
private fun SeawayFalakApp(
  state: com.example.ui.FalakUiState,
  onSelectLanguage: (String) -> Unit,
  onSelectLocation: (com.example.data.CityLocation) -> Unit,
  onAutoDetectLocation: () -> Unit,
  onSearchLocations: (String) -> Unit,
  onClearLocationSearch: () -> Unit,
  onApplyDateTime: (java.time.LocalDate, java.time.LocalTime) -> Unit,
  onResetToLive: () -> Unit,
  onToggleTheme: () -> Unit,
  onSelectCycleAnchor: (CycleStartAnchor) -> Unit,
  onRequestLoadSurah: (Int) -> Unit,
  onChangeArabicFontSize: (Float) -> Unit,
  onChangeZoomScale: (Float) -> Unit,
  onUpdateCustomAbjad: (String) -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }
  var showLanguageSheet by remember { mutableStateOf(false) }
  var showLocationSheet by remember { mutableStateOf(false) }
  var showDateTimePicker by remember { mutableStateOf(false) }

  if (currentTab != AppTab.TODAY) {
    BackHandler { currentTab = AppTab.TODAY }
  }

  val strings = remember(state.settings.languageCode) {
    AppLocalization.stringsFor(state.settings.languageCode)
  }
  val isRtlLang = remember(state.settings.languageCode) {
    AppLocalization.supportedLanguages.firstOrNull { it.code == state.settings.languageCode }?.isRtl == true
  }
  val zoneId = remember(state.selectedLocation.timeZoneId) {
    runCatching { ZoneId.of(state.selectedLocation.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
  }

  val targetLocale = remember(state.settings.languageCode) {
    TimeFormatting.localeFor(state.settings.languageCode).also { Locale.setDefault(it) }
  }
  val baseContext = LocalContext.current
  val baseConfig = LocalConfiguration.current
  val localizedConfig = remember(baseConfig, targetLocale) {
    Configuration(baseConfig).apply {
      setLocale(targetLocale)
      setLayoutDirection(targetLocale)
    }
  }
  val localizedContext = remember(baseContext, localizedConfig) {
    baseContext.createConfigurationContext(localizedConfig)
  }

  val navItems = remember(strings) {
    listOf(
      Triple(AppTab.TODAY, strings.tabToday, Icons.Filled.Today to Icons.Outlined.Today),
      Triple(
        AppTab.SURAHS,
        strings.tabSurahs,
        Icons.AutoMirrored.Filled.MenuBook to Icons.AutoMirrored.Outlined.MenuBook,
      ),
      Triple(AppTab.NAMES, strings.tabNames, Icons.Filled.AutoAwesome to Icons.Outlined.AutoAwesome),
      Triple(AppTab.COSMOS, strings.tabCosmos, Icons.Filled.NightsStay to Icons.Outlined.NightsStay),
    )
  }

  CompositionLocalProvider(
    LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr,
    LocalConfiguration provides localizedConfig,
    LocalContext provides localizedContext,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 680.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useNavRail) {
            NavigationBar(
              modifier = Modifier.navigationBarsPadding(),
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              navItems.forEach { (tab, label, icons) ->
                val selected = currentTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = tab },
                  modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                  icon = {
                    Icon(
                      imageVector = if (selected) icons.first else icons.second,
                      contentDescription = label,
                    )
                  },
                  label = {
                    Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  },
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useNavRail) {
            NavigationRail(
              modifier = Modifier.fillMaxHeight(),
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              Spacer(modifier = Modifier.height(16.dp))
              navItems.forEach { (tab, label, icons) ->
                val selected = currentTab == tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { currentTab = tab },
                  modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                  icon = {
                    Icon(
                      imageVector = if (selected) icons.first else icons.second,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, maxLines = 1) },
                )
              }
            }
          }

          val baseDensity = LocalDensity.current
          val zoomedDensity = remember(baseDensity, state.settings.zoomScale) {
            Density(
              density = baseDensity.density,
              fontScale = baseDensity.fontScale * state.settings.zoomScale,
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          ) {
            CompositionLocalProvider(LocalDensity provides zoomedDensity) {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .verticalScroll(rememberScrollState())
                  .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  SacredHeaderBanner(contentDescription = strings.sacredHeaderDesc)

                  UniversalControlBar(
                    strings = strings,
                    languageCode = state.settings.languageCode,
                    location = state.selectedLocation,
                    isAutoLocation = state.settings.isAutoLocation,
                    isDetectingLocation = state.isDetectingLocation,
                    isLiveMode = state.isLiveMode,
                    activeInstantMillis = state.activeInstantMillis,
                    darkTheme = state.settings.darkTheme,
                    onOpenLanguagePicker = { showLanguageSheet = true },
                    onOpenLocationPicker = { showLocationSheet = true },
                    onOpenDateTimePicker = { showDateTimePicker = true },
                    onToggleTheme = onToggleTheme,
                  )

                  CycleAnchorSelectorBar(
                    strings = strings,
                    selectedAnchor = state.settings.cycleStartAnchor,
                    todaySunriseMillis = state.todaySolarSunriseMillis,
                    moonriseTiming = state.moonriseTiming,
                    zoneId = zoneId,
                    onSelectAnchor = onSelectCycleAnchor,
                  )

                  when (currentTab) {
                    AppTab.TODAY -> TodayDashboardScreen(
                      state = state,
                      strings = strings,
                      zoneId = zoneId,
                      onRequestLoadSurah = onRequestLoadSurah,
                      onChangeArabicFontSize = onChangeArabicFontSize,
                    )

                    AppTab.SURAHS -> SurahsScreen(
                      state = state,
                      strings = strings,
                      zoneId = zoneId,
                      onRequestLoadSurah = onRequestLoadSurah,
                      onChangeArabicFontSize = onChangeArabicFontSize,
                    )

                    AppTab.NAMES -> NamesAbjadScreen(
                      state = state,
                      strings = strings,
                      zoneId = zoneId,
                      onUpdateCustomAbjad = onUpdateCustomAbjad,
                    )

                    AppTab.COSMOS -> CosmosMansionsScreen(
                      state = state,
                      strings = strings,
                      zoneId = zoneId,
                    )
                  }

                  Spacer(modifier = Modifier.height(80.dp))
                }
              }
            }

            ZoomControlBar(
              zoomScale = state.settings.zoomScale,
              strings = strings,
              onZoomChange = onChangeZoomScale,
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
        }
      }
    }

    if (showLanguageSheet) {
      LanguagePickerSheet(
        strings = strings,
        selectedCode = state.settings.languageCode,
        onSelect = onSelectLanguage,
        onDismiss = { showLanguageSheet = false },
      )
    }

    if (showLocationSheet) {
      LocationPickerSheet(
        strings = strings,
        languageCode = state.settings.languageCode,
        currentLocation = state.selectedLocation,
        isAutoLocation = state.settings.isAutoLocation,
        isDetectingLocation = state.isDetectingLocation,
        permissionDenied = state.locationPermissionDenied,
        onlineResults = state.locationSearchResults,
        isSearchingOnline = state.isSearchingLocations,
        onlineSearchFailed = state.locationSearchFailed,
        onSearchQueryChange = onSearchLocations,
        onAutoDetectClick = onAutoDetectLocation,
        onSelectLocation = { city ->
          onSelectLocation(city)
          onClearLocationSearch()
        },
        onDismiss = {
          onClearLocationSearch()
          showLocationSheet = false
        },
      )
    }

    if (showDateTimePicker) {
      DateTimePickerFlow(
        strings = strings,
        activeInstantMillis = state.activeInstantMillis,
        zoneId = zoneId,
        isLiveMode = state.isLiveMode,
        onApplyDateTime = onApplyDateTime,
        onResetToLive = onResetToLive,
        onDismiss = { showDateTimePicker = false },
      )
    }
  }
}
