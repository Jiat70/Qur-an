package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CycleStartAnchor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

private val Context.dataStore by preferencesDataStore(name = "seaway_falak_prefs")

data class UserSettings(
  val languageCode: String = "en",
  val country: String = WorldLocationsCatalog.defaultCity.country,
  val countryCode: String = WorldLocationsCatalog.defaultCity.countryCode,
  val city: String = WorldLocationsCatalog.defaultCity.city,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val timeZoneId: String? = null,
  val isAutoLocation: Boolean = true,
  val arabicFontSizeSp: Float = 26f,
  val zoomScale: Float = 1.0f,
  val darkTheme: Boolean = true,
  val cycleStartAnchor: CycleStartAnchor = CycleStartAnchor.SUNRISE,
)

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val COUNTRY = stringPreferencesKey("country")
    val COUNTRY_CODE = stringPreferencesKey("country_code")
    val CITY = stringPreferencesKey("city")
    val LATITUDE = doublePreferencesKey("latitude")
    val LONGITUDE = doublePreferencesKey("longitude")
    val TIMEZONE_ID = stringPreferencesKey("timezone_id")
    val IS_AUTO_LOCATION = booleanPreferencesKey("is_auto_location")
    val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
    val ZOOM_SCALE = floatPreferencesKey("zoom_scale")
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val CYCLE_START_ANCHOR = stringPreferencesKey("cycle_start_anchor")
  }

  val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
    val anchorName = prefs[Keys.CYCLE_START_ANCHOR] ?: CycleStartAnchor.SUNRISE.name
    val anchor = runCatching { CycleStartAnchor.valueOf(anchorName) }.getOrDefault(CycleStartAnchor.SUNRISE)
    UserSettings(
      languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
      country = prefs[Keys.COUNTRY] ?: WorldLocationsCatalog.defaultCity.country,
      countryCode = prefs[Keys.COUNTRY_CODE] ?: WorldLocationsCatalog.defaultCity.countryCode,
      city = prefs[Keys.CITY] ?: WorldLocationsCatalog.defaultCity.city,
      latitude = prefs[Keys.LATITUDE],
      longitude = prefs[Keys.LONGITUDE],
      timeZoneId = prefs[Keys.TIMEZONE_ID],
      isAutoLocation = prefs[Keys.IS_AUTO_LOCATION] ?: true,
      arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
      zoomScale = (prefs[Keys.ZOOM_SCALE] ?: 1.0f).coerceIn(0.8f, 1.8f),
      darkTheme = prefs[Keys.DARK_THEME] ?: true,
      cycleStartAnchor = anchor,
    )
  }

  suspend fun setLanguage(code: String) {
    context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
  }

  suspend fun setManualLocation(location: CityLocation) {
    context.dataStore.edit {
      it[Keys.IS_AUTO_LOCATION] = false
      it[Keys.COUNTRY] = location.country
      it[Keys.COUNTRY_CODE] = location.countryCode
      it[Keys.CITY] = location.city
      it[Keys.LATITUDE] = location.latitude
      it[Keys.LONGITUDE] = location.longitude
      it[Keys.TIMEZONE_ID] = location.timeZoneId
    }
  }

  suspend fun setAutoDetectedLocation(location: CityLocation) {
    context.dataStore.edit {
      it[Keys.IS_AUTO_LOCATION] = true
      it[Keys.COUNTRY] = location.country
      it[Keys.COUNTRY_CODE] = location.countryCode
      it[Keys.CITY] = location.city
      it[Keys.LATITUDE] = location.latitude
      it[Keys.LONGITUDE] = location.longitude
      it[Keys.TIMEZONE_ID] = location.timeZoneId
    }
  }

  suspend fun setAutoLocationEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.IS_AUTO_LOCATION] = enabled }
  }

  suspend fun setArabicFontSize(sizeSp: Float) {
    context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
  }

  suspend fun setZoomScale(scale: Float) {
    val snapped = ((scale * 10f).roundToInt() / 10f).coerceIn(0.8f, 1.8f)
    context.dataStore.edit { it[Keys.ZOOM_SCALE] = snapped }
  }

  suspend fun setDarkTheme(dark: Boolean) {
    context.dataStore.edit { it[Keys.DARK_THEME] = dark }
  }

  suspend fun setCycleStartAnchor(anchor: CycleStartAnchor) {
    context.dataStore.edit { it[Keys.CYCLE_START_ANCHOR] = anchor.name }
  }
}
