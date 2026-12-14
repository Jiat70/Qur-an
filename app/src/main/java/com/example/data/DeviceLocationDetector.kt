package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.ZoneId
import java.util.Locale
import kotlin.coroutines.resume

sealed interface LocationDetectionResult {
  data class Success(val location: CityLocation) : LocationDetectionResult
  data object PermissionRequired : LocationDetectionResult
  data class Unavailable(val fallbackLocation: CityLocation) : LocationDetectionResult
}

class DeviceLocationDetector(private val context: Context) {

  fun hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(
      context, android.Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
      context, android.Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  suspend fun detectCurrentLocation(): LocationDetectionResult = withContext(Dispatchers.IO) {
    if (!hasLocationPermission()) {
      return@withContext LocationDetectionResult.PermissionRequired
    }

    val rawLocation = fetchFusedLocation() ?: fetchPlatformLastKnownLocation()
    if (rawLocation == null) {
      val tzFallback = WorldLocationsCatalog.findByTimeZone(ZoneId.systemDefault().id)
      return@withContext LocationDetectionResult.Unavailable(tzFallback)
    }

    val resolved = resolveCityLocation(rawLocation.latitude, rawLocation.longitude)
    LocationDetectionResult.Success(resolved)
  }

  @SuppressLint("MissingPermission")
  private suspend fun fetchFusedLocation(): Location? {
    val client = runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
      ?: return null

    val fresh = withTimeoutOrNull(5_000L) {
      suspendCancellableCoroutine<Location?> { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
          .addOnSuccessListener { loc ->
            if (cont.isActive) cont.resume(loc)
          }
          .addOnFailureListener {
            if (cont.isActive) cont.resume(null)
          }
      }
    }
    if (fresh != null) return fresh

    return withTimeoutOrNull(2_000L) {
      suspendCancellableCoroutine<Location?> { cont ->
        client.lastLocation
          .addOnSuccessListener { loc ->
            if (cont.isActive) cont.resume(loc)
          }
          .addOnFailureListener {
            if (cont.isActive) cont.resume(null)
          }
      }
    }
  }

  @SuppressLint("MissingPermission")
  private fun fetchPlatformLastKnownLocation(): Location? {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val providers = listOf(
      LocationManager.GPS_PROVIDER,
      LocationManager.NETWORK_PROVIDER,
      LocationManager.PASSIVE_PROVIDER,
    )
    var best: Location? = null
    for (provider in providers) {
      val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
      if (best == null || loc.time > best.time) {
        best = loc
      }
    }
    return best
  }

  private suspend fun resolveCityLocation(latitude: Double, longitude: Double): CityLocation {
    val tzId = ZoneId.systemDefault().id
    val address = reverseGeocode(latitude, longitude)
    if (address != null) {
      val cityName = address.locality
        ?: address.subAdminArea
        ?: address.adminArea
        ?: WorldLocationsCatalog.findNearestCity(latitude, longitude).city
      val countryName = address.countryName
        ?: WorldLocationsCatalog.findNearestCity(latitude, longitude).country
      val countryCode = address.countryCode?.uppercase(Locale.US)
        ?: WorldLocationsCatalog.findNearestCity(latitude, longitude).countryCode

      return CityLocation(
        country = countryName,
        countryCode = countryCode,
        city = cityName,
        latitude = latitude,
        longitude = longitude,
        timeZoneId = tzId,
      )
    }

    val nearest = WorldLocationsCatalog.findNearestCity(latitude, longitude)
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
  private suspend fun reverseGeocode(latitude: Double, longitude: Double): Address? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context, Locale.ENGLISH)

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
