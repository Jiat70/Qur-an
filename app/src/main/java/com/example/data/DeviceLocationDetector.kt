package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import com.example.ui.TimeFormatting
import java.time.ZoneId
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

sealed interface LocationDetectionResult {
  data class Success(val location: CityLocation) : LocationDetectionResult
  data object PermissionRequired : LocationDetectionResult
  data class Unavailable(val fallbackLocation: CityLocation) : LocationDetectionResult
}

class DeviceLocationDetector(private val context: Context) {

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(6, TimeUnit.SECONDS)
    .readTimeout(6, TimeUnit.SECONDS)
    .build()

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(
      context, android.Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
      context, android.Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  /**
   * Automatically detects the user's local location using:
   * 1. Play Services FusedLocationProviderClient (fresh + lastLocation)
   * 2. Android LocationManager active single-fix + lastKnownLocation
   * 3. HTTPS IP Geolocation fallback if GPS/Network location is disabled or unavailable
   * 4. Device TimeZone fallback if completely offline
   */
  suspend fun detectCurrentLocation(
    allowNetworkFallbackIfNoPermission: Boolean = false,
    languageCode: String = "en",
  ): LocationDetectionResult =
    withContext(Dispatchers.IO) {
      if (hasLocationPermission()) {
        val rawLocation = fetchFusedLocation()
          ?: fetchPlatformActiveOrLastLocation()
        if (rawLocation != null) {
          val resolved = resolveCityLocation(rawLocation.latitude, rawLocation.longitude, languageCode)
          return@withContext LocationDetectionResult.Success(resolved)
        }
      } else if (!allowNetworkFallbackIfNoPermission) {
        return@withContext LocationDetectionResult.PermissionRequired
      }

      // Network IP geolocation fallback when GPS has no fix / is turned off / emulator has no GPS
      val networkLocation = fetchIpGeolocationFallback()
      if (networkLocation != null) {
        return@withContext LocationDetectionResult.Success(networkLocation)
      }

      val tzFallback = WorldLocationsCatalog.findByTimeZone(ZoneId.systemDefault().id)
      if (!hasLocationPermission()) {
        LocationDetectionResult.PermissionRequired
      } else {
        LocationDetectionResult.Unavailable(tzFallback)
      }
    }

  @SuppressLint("MissingPermission")
  private suspend fun fetchFusedLocation(): Location? {
    val client = runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
      ?: return null

    // Try balanced power first (fast via Wi-Fi / cell towers indoors)
    val balanced = withTimeoutOrNull(4_500L) {
      suspendCancellableCoroutine<Location?> { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
          .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
          .addOnFailureListener { if (cont.isActive) cont.resume(null) }
      }
    }
    if (balanced != null) return balanced

    // Try high accuracy GPS
    val highAcc = withTimeoutOrNull(4_500L) {
      suspendCancellableCoroutine<Location?> { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
          .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
          .addOnFailureListener { if (cont.isActive) cont.resume(null) }
      }
    }
    if (highAcc != null) return highAcc

    // Cached last location
    return withTimeoutOrNull(2_000L) {
      suspendCancellableCoroutine<Location?> { cont ->
        client.lastLocation
          .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
          .addOnFailureListener { if (cont.isActive) cont.resume(null) }
      }
    }
  }

  @SuppressLint("MissingPermission")
  private suspend fun fetchPlatformActiveOrLastLocation(): Location? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

    // Check cached lastKnownLocation first across all providers
    val providers = listOf(
      LocationManager.GPS_PROVIDER,
      LocationManager.NETWORK_PROVIDER,
      LocationManager.PASSIVE_PROVIDER,
    )
    var bestCached: Location? = null
    for (provider in providers) {
      val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
      if (bestCached == null || loc.time > bestCached.time) {
        bestCached = loc
      }
    }
    // If cached fix is under 1 hour old, use it immediately
    if (bestCached != null && System.currentTimeMillis() - bestCached.time < 3_600_000L) {
      return bestCached
    }

    // Otherwise actively request a fresh location update from enabled Network or GPS provider
    val activeProvider = when {
      runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
        LocationManager.NETWORK_PROVIDER
      runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
        LocationManager.GPS_PROVIDER
      else -> null
    }

    if (activeProvider != null) {
      val fresh = withTimeoutOrNull(5_000L) {
        suspendCancellableCoroutine<Location?> { cont ->
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = android.os.CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            runCatching {
              lm.getCurrentLocation(
                activeProvider,
                cancellationSignal,
                context.mainExecutor,
              ) { loc ->
                if (cont.isActive) cont.resume(loc)
              }
            }.onFailure {
              if (cont.isActive) cont.resume(null)
            }
          } else {
            val listener = object : LocationListener {
              override fun onLocationChanged(location: Location) {
                runCatching { lm.removeUpdates(this) }
                if (cont.isActive) cont.resume(location)
              }
              @Deprecated("Deprecated in Java")
              override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
              override fun onProviderEnabled(provider: String) {}
              override fun onProviderDisabled(provider: String) {}
            }
            cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
            runCatching {
              lm.requestLocationUpdates(activeProvider, 0L, 0f, listener, Looper.getMainLooper())
            }.onFailure {
              if (cont.isActive) cont.resume(null)
            }
          }
        }
      }
      if (fresh != null) return fresh
    }

    return bestCached
  }

  private fun fetchIpGeolocationFallback(): CityLocation? {
    return queryGeoJs() ?: queryIpWhoIs()
  }

  private fun queryGeoJs(): CityLocation? = runCatching {
    val request = Request.Builder()
      .url("https://get.geojs.io/v1/ip/geo.json")
      .build()
    httpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) return null
      val body = response.body?.string() ?: return null
      val json = JSONObject(body)
      val lat = json.optString("latitude").toDoubleOrNull() ?: return null
      val lon = json.optString("longitude").toDoubleOrNull() ?: return null
      val nearest = WorldLocationsCatalog.findNearestCity(lat, lon)
      val city = json.optString("city").takeIf { it.isNotBlank() } ?: nearest.city
      val country = json.optString("country").takeIf { it.isNotBlank() } ?: nearest.country
      val countryCode = json.optString("country_code").takeIf { it.isNotBlank() }?.uppercase(Locale.US)
        ?: nearest.countryCode
      val tz = json.optString("timezone").takeIf { it.isNotBlank() } ?: ZoneId.systemDefault().id

      CityLocation(
        country = country,
        countryCode = countryCode,
        city = city,
        latitude = lat,
        longitude = lon,
        timeZoneId = tz,
      )
    }
  }.getOrNull()

  private fun queryIpWhoIs(): CityLocation? = runCatching {
    val request = Request.Builder()
      .url("https://ipwho.is/")
      .build()
    httpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) return null
      val body = response.body?.string() ?: return null
      val json = JSONObject(body)
      if (!json.optBoolean("success", true)) return null
      val lat = json.optDouble("latitude", Double.NaN)
      val lon = json.optDouble("longitude", Double.NaN)
      if (lat.isNaN() || lon.isNaN()) return null
      val nearest = WorldLocationsCatalog.findNearestCity(lat, lon)
      val city = json.optString("city").takeIf { it.isNotBlank() } ?: nearest.city
      val country = json.optString("country").takeIf { it.isNotBlank() } ?: nearest.country
      val countryCode = json.optString("country_code").takeIf { it.isNotBlank() }?.uppercase(Locale.US)
        ?: nearest.countryCode
      val tz = json.optJSONObject("timezone")?.optString("id")?.takeIf { it.isNotBlank() }
        ?: ZoneId.systemDefault().id

      CityLocation(
        country = country,
        countryCode = countryCode,
        city = city,
        latitude = lat,
        longitude = lon,
        timeZoneId = tz,
      )
    }
  }.getOrNull()

  private suspend fun resolveCityLocation(
    latitude: Double,
    longitude: Double,
    languageCode: String,
  ): CityLocation {
    val tzId = ZoneId.systemDefault().id
    val address = reverseGeocode(latitude, longitude, languageCode)
    val nearest = WorldLocationsCatalog.findNearestCity(latitude, longitude)
    if (address != null) {
      val cityName = address.locality
        ?: address.subAdminArea
        ?: address.adminArea
        ?: nearest.city
      val countryName = address.countryName ?: nearest.country
      val countryCode = address.countryCode?.uppercase(Locale.US) ?: nearest.countryCode

      return CityLocation(
        country = countryName,
        countryCode = countryCode,
        city = cityName,
        latitude = latitude,
        longitude = longitude,
        timeZoneId = tzId,
      )
    }

    return CityLocation(
      country = nearest.country,
      countryCode = nearest.countryCode,
      city = nearest.city,
      latitude = latitude,
      longitude = longitude,
      timeZoneId = tzId,
    )
  }

  @Suppress("DEPRECATION")
  private suspend fun reverseGeocode(
    latitude: Double,
    longitude: Double,
    languageCode: String,
  ): Address? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context, TimeFormatting.localeFor(languageCode))

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      withTimeoutOrNull(3_000L) {
        suspendCancellableCoroutine { cont ->
          runCatching {
            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
              if (cont.isActive) cont.resume(addresses.firstOrNull())
            }
          }.onFailure {
            if (cont.isActive) cont.resume(null)
          }
        }
      }
    } else {
      runCatching { geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull() }.getOrNull()
    }
  }
}
