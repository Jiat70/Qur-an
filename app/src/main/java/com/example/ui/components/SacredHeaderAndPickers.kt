package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CityLocation
import com.example.data.WorldLocationsCatalog
import com.example.domain.CycleStartAnchor
import com.example.domain.MoonriseTiming
import com.example.localization.AppLocalization
import com.example.localization.LocalizedStrings
import com.example.ui.TimeFormatting
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CelestialGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.WarmParchmentCream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

@Composable
fun SacredHeaderBanner(
  modifier: Modifier = Modifier,
  contentDescription: String = "Celestial geometric sacred header",
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .border(1.dp, CelestialGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_celestial_banner_1796932802823),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .matchParentSize(),
    )
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              MidnightIndigo.copy(alpha = 0.86f),
              MidnightIndigo.copy(alpha = 0.78f),
              MidnightIndigo.copy(alpha = 0.92f),
            )
          )
        ),
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = "بسم الله الرحمن الرحيم",
          fontFamily = AmiriFontFamily,
          fontSize = 22.sp,
          lineHeight = 30.sp,
          color = CelestialGold,
          textAlign = TextAlign.Center,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "اللهم صل على سيدنا محمد واله وسلم رفيع درجة ودود",
          fontFamily = AmiriFontFamily,
          fontSize = 18.sp,
          lineHeight = 26.sp,
          color = WarmParchmentCream,
          textAlign = TextAlign.Center,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(
        color = CelestialGold.copy(alpha = 0.30f),
        thickness = 1.dp,
        modifier = Modifier.fillMaxWidth(0.75f),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Seaway technology (+2347065072691) seawayreal@gmail.com",
        style = MaterialTheme.typography.labelMedium,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.5.sp,
        color = CelestialGold.copy(alpha = 0.95f),
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun UniversalControlBar(
  strings: LocalizedStrings,
  languageCode: String,
  location: CityLocation,
  isAutoLocation: Boolean,
  isDetectingLocation: Boolean,
  isLiveMode: Boolean,
  activeInstantMillis: Long,
  darkTheme: Boolean,
  onOpenLanguagePicker: () -> Unit,
  onOpenLocationPicker: () -> Unit,
  onOpenDateTimePicker: () -> Unit,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val zoneId = remember(location.timeZoneId) {
    runCatching { ZoneId.of(location.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
  }
  val langObj = remember(languageCode) {
    AppLocalization.supportedLanguages.firstOrNull { it.code == languageCode }
      ?: AppLocalization.supportedLanguages.first()
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    FilterChip(
      selected = false,
      onClick = onOpenLanguagePicker,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("language_picker_chip"),
      leadingIcon = {
        Icon(Icons.Default.Language, contentDescription = strings.selectLanguage, modifier = Modifier.size(18.dp))
      },
      label = {
        Text(text = langObj.nativeName, maxLines = 1)
      },
      colors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.primary,
      ),
    )

    val autoLabels = remember(languageCode) { AppLocalization.autoLocationLabelsFor(languageCode) }
    FilterChip(
      selected = isAutoLocation,
      onClick = onOpenLocationPicker,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("location_picker_chip"),
      leadingIcon = {
        if (isDetectingLocation) {
          CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
        } else {
          Icon(
            imageVector = if (isAutoLocation) Icons.Default.MyLocation else Icons.Default.LocationOn,
            contentDescription = strings.selectCountryCity,
            modifier = Modifier.size(18.dp),
          )
        }
      },
      label = {
        val locText = if (isAutoLocation) {
          "${location.city}, ${location.countryCode} (${autoLabels.autoBadge})"
        } else {
          "${location.city}, ${location.countryCode}"
        }
        Text(text = locText, maxLines = 1)
      },
      colors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.secondary,
      ),
    )

    FilterChip(
      selected = !isLiveMode,
      onClick = onOpenDateTimePicker,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("datetime_picker_chip"),
      leadingIcon = {
        Icon(Icons.Default.AccessTime, contentDescription = strings.selectDateTime, modifier = Modifier.size(18.dp))
      },
      label = {
        val label = if (isLiveMode) {
          "${strings.liveNow} • ${TimeFormatting.formatTime(activeInstantMillis, zoneId, strings.languageCode)}"
        } else {
          TimeFormatting.formatShortDateTime(activeInstantMillis, zoneId, strings.languageCode)
        }
        Text(text = label, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, maxLines = 1)
      },
      colors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.primary,
      ),
    )

    IconButton(
      onClick = onToggleTheme,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("theme_toggle_button"),
    ) {
      Icon(
        imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
        contentDescription = strings.toggleThemeLabel,
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
fun CycleAnchorSelectorBar(
  strings: LocalizedStrings,
  selectedAnchor: CycleStartAnchor,
  todaySunriseMillis: Long,
  moonriseTiming: MoonriseTiming,
  zoneId: ZoneId,
  onSelectAnchor: (CycleStartAnchor) -> Unit,
  modifier: Modifier = Modifier,
) {
  val sunriseText = TimeFormatting.formatTime(todaySunriseMillis, zoneId, strings.languageCode)
  val moonriseText = moonriseTiming.todayMoonriseMillis?.let {
    TimeFormatting.formatTime(it, zoneId, strings.languageCode)
  } ?: TimeFormatting.formatShortDateTime(moonriseTiming.nextMoonriseMillis, zoneId, strings.languageCode)

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = strings.cycleStartAnchorLabel,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val sunriseSelected = selectedAnchor == CycleStartAnchor.SUNRISE
        Surface(
          color = if (sunriseSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
          border = if (sunriseSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onSelectAnchor(CycleStartAnchor.SUNRISE) }
            .testTag("anchor_sunrise_button"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.WbSunny,
              contentDescription = strings.sunriseLabel,
              tint = if (sunriseSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = strings.sunriseLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (sunriseSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = sunriseText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }

        val moonriseSelected = selectedAnchor == CycleStartAnchor.MOONRISE
        Surface(
          color = if (moonriseSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(10.dp),
          border = if (moonriseSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary) else null,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onSelectAnchor(CycleStartAnchor.MOONRISE) }
            .testTag("anchor_moonrise_button"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.NightlightRound,
              contentDescription = strings.moonriseLabel,
              tint = if (moonriseSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = strings.moonriseLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (moonriseSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = moonriseText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
  strings: LocalizedStrings,
  selectedCode: String,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  val filtered = remember(query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) AppLocalization.supportedLanguages
    else AppLocalization.supportedLanguages.filter {
      it.nativeName.lowercase().contains(q) ||
        it.englishName.lowercase().contains(q) ||
        it.code.lowercase().contains(q)
    }
  }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = strings.selectLanguage,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        placeholder = { Text(strings.searchHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(10.dp))
      LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
        items(filtered, key = { it.code }) { lang ->
          val selected = lang.code == selectedCode
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                onSelect(lang.code)
                onDismiss()
              }
              .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
              .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = lang.nativeName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = lang.englishName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (selected) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = strings.selectedLabel,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerSheet(
  strings: LocalizedStrings,
  languageCode: String,
  currentLocation: CityLocation,
  isAutoLocation: Boolean,
  isDetectingLocation: Boolean,
  permissionDenied: Boolean,
  onlineResults: List<CityLocation>,
  isSearchingOnline: Boolean,
  onlineSearchFailed: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onAutoDetectClick: () -> Unit,
  onSelectLocation: (CityLocation) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedCountry by remember { mutableStateOf(currentLocation.country) }
  var searchQuery by remember { mutableStateOf("") }
  val autoLabels = remember(languageCode) { AppLocalization.autoLocationLabelsFor(languageCode) }

  val localizedCountries = remember(languageCode) {
    WorldLocationsCatalog.countryEntries
      .map { (englishName, code) ->
        englishName to TimeFormatting.localizedCountryName(code, englishName, languageCode)
      }
      .sortedBy { it.second.lowercase(TimeFormatting.localeFor(languageCode)) }
  }

  val matchingCities = remember(searchQuery, selectedCountry, languageCode, onlineResults) {
    val q = searchQuery.trim().lowercase()
    if (q.isNotEmpty()) {
      val offlineMatches = WorldLocationsCatalog.allCities.filter { city ->
        val localCountry = WorldLocationsCatalog.displayCountry(city, languageCode)
        city.city.lowercase().contains(q) ||
          city.country.lowercase().contains(q) ||
          localCountry.lowercase().contains(q) ||
          city.countryCode.lowercase() == q ||
          (city.region?.lowercase()?.contains(q) == true)
      }
      val seenKeys = mutableSetOf<String>()
      val merged = mutableListOf<CityLocation>()
      (offlineMatches + onlineResults).forEach { item ->
        val key = "${item.city.lowercase()}_${item.countryCode.lowercase()}_${String.format(Locale.US, "%.1f_%.1f", item.latitude, item.longitude)}"
        if (seenKeys.add(key)) merged.add(item)
      }
      merged
    } else if (selectedCountry.isEmpty()) {
      WorldLocationsCatalog.allCities
    } else {
      WorldLocationsCatalog.citiesForCountry(selectedCountry)
    }
  }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = strings.selectCountryCity,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Button(
        onClick = onAutoDetectClick,
        enabled = !isDetectingLocation,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("auto_detect_location_button"),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.secondary,
          contentColor = MaterialTheme.colorScheme.onSecondary,
        ),
        shape = RoundedCornerShape(12.dp),
      ) {
        if (isDetectingLocation) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onSecondary,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(autoLabels.detectingLabel)
        } else {
          Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(autoLabels.autoDetectButton)
        }
      }

      if (isAutoLocation) {
        Spacer(modifier = Modifier.height(6.dp))
        val activeCountryLabel = WorldLocationsCatalog.displayCountry(currentLocation, languageCode)
        Text(
          text = "${autoLabels.autoBadge}: ${currentLocation.city}, $activeCountryLabel (${String.format(Locale.US, "%.2f°, %.2f°", currentLocation.latitude, currentLocation.longitude)})",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      } else if (permissionDenied) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = autoLabels.permissionHint,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = searchQuery,
        onValueChange = {
          searchQuery = it
          onSearchQueryChange(it)
        },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = {
                searchQuery = ""
                onSearchQueryChange("")
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("location_search_clear_button"),
            ) {
              Icon(Icons.Default.Close, contentDescription = strings.clearSearchLabel)
            }
          }
        },
        placeholder = { Text("${strings.searchHint} (${strings.countryLabel} / ${strings.cityLabel})") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("location_search_input"),
      )

      if (searchQuery.isBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = strings.countryLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedCountry.isEmpty(),
            onClick = { selectedCountry = "" },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("country_chip_all"),
            label = { Text(strings.allCountriesLabel) },
          )
          localizedCountries.forEach { (englishCountry, localizedLabel) ->
            FilterChip(
              selected = englishCountry == selectedCountry,
              onClick = { selectedCountry = englishCountry },
              modifier = Modifier.minimumInteractiveComponentSize(),
              label = { Text(localizedLabel) },
            )
          }
        }
      } else {
        Spacer(modifier = Modifier.height(8.dp))
        if (isSearchingOnline) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
            Text(
              text = strings.searchingLocationsLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else if (onlineSearchFailed) {
          Text(
            text = strings.onlineSearchOfflineHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else if (onlineResults.isNotEmpty()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Public,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = strings.worldwideResultsLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "${strings.cityLabel} (${matchingCities.size})",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))

      if (matchingCities.isEmpty() && !isSearchingOnline) {
        Text(
          text = strings.noLocationsFoundLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 18.dp),
        )
      } else {
        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
          items(
            matchingCities,
            key = { "${it.countryCode}_${it.city}_${it.region.orEmpty()}_${it.latitude}_${it.longitude}" },
          ) { city ->
            val isSelected = city.city == currentLocation.city && city.countryCode == currentLocation.countryCode
            val displayCountry = WorldLocationsCatalog.displayCountry(city, languageCode)
            val titleLine = if (!city.region.isNullOrBlank()) {
              "${city.city}, ${city.region}, $displayCountry"
            } else {
              "${city.city}, $displayCountry"
            }
            Surface(
              color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable {
                  onSelectLocation(city)
                  onDismiss()
                },
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = titleLine,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${city.timeZoneId} • ${String.format(Locale.US, "%.2f°, %.2f°", city.latitude, city.longitude)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (isSelected) {
                  Icon(
                    Icons.Default.Check,
                    contentDescription = strings.selectedLabel,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerFlow(
  strings: LocalizedStrings,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  isLiveMode: Boolean,
  onApplyDateTime: (LocalDate, LocalTime) -> Unit,
  onResetToLive: () -> Unit,
  onDismiss: () -> Unit,
) {
  val currentZdt = remember(activeInstantMillis, zoneId) {
    Instant.ofEpochMilli(activeInstantMillis).atZone(zoneId)
  }
  var step by remember { mutableStateOf(0) } // 0 = DatePicker, 1 = TimePicker
  var pickedDate by remember { mutableStateOf(currentZdt.toLocalDate()) }

  val initialDateUtcMillis = remember(currentZdt) {
    currentZdt.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
  }
  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateUtcMillis)
  val timePickerState = rememberTimePickerState(
    initialHour = currentZdt.hour,
    initialMinute = currentZdt.minute,
    is24Hour = true,
  )

  if (step == 0) {
    DatePickerDialog(
      onDismissRequest = onDismiss,
      confirmButton = {
        TextButton(
          onClick = {
            val ms = datePickerState.selectedDateMillis
            if (ms != null) {
              pickedDate = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
            }
            step = 1
          },
        ) {
          Text(strings.timeLabel)
        }
      },
      dismissButton = {
        Row {
          if (!isLiveMode) {
            TextButton(
              onClick = {
                onResetToLive()
                onDismiss()
              },
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(strings.resetToLive)
            }
          }
          TextButton(onClick = onDismiss) {
            Text(strings.closeLabel)
          }
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  } else {
    AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text("${strings.selectDateTime} ($pickedDate)") },
      text = {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          TimePicker(state = timePickerState)
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onApplyDateTime(pickedDate, LocalTime.of(timePickerState.hour, timePickerState.minute))
            onDismiss()
          },
        ) {
          Text(strings.applyLabel)
        }
      },
      dismissButton = {
        TextButton(onClick = { step = 0 }) {
          Text(strings.dateLabel)
        }
      },
    )
  }
}
