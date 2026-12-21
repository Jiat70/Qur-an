package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.time.ZoneId
import java.util.Locale
import java.util.concurrent.TimeUnit

data class LocationSearchOutcome(
  val results: List<CityLocation>,
  val networkFailed: Boolean = false,
)

/**
 * Live worldwide geocoding search powered by the free, zero-API-key
 * Open-Meteo Geocoding API (covers virtually every city, town, and village globally).
 */
class UniversalLocationSearchRepository(
  private val httpClient: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(6, TimeUnit.SECONDS)
    .readTimeout(6, TimeUnit.SECONDS)
    .build(),
) {
  suspend fun searchWorldwide(query: String, languageCode: String): LocationSearchOutcome =
    withContext(Dispatchers.IO) {
      val trimmed = query.trim()
      if (trimmed.length < 2) {
        return@withContext LocationSearchOutcome(results = emptyList(), networkFailed = false)
      }

      val apiLang = when (languageCode) {
        "ar", "fr", "es", "tr", "zh" -> languageCode
        else -> "en"
      }
      val encoded = runCatching { URLEncoder.encode(trimmed, "UTF-8") }.getOrDefault(trimmed)
      val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=25&language=$apiLang&format=json"

      runCatching {
        val request = Request.Builder().url(url).build()
        httpClient.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            return@withContext LocationSearchOutcome(results = emptyList(), networkFailed = true)
          }
          val body = response.body?.string()
            ?: return@withContext LocationSearchOutcome(results = emptyList(), networkFailed = false)
          val json = JSONObject(body)
          val arr = json.optJSONArray("results")
            ?: return@withContext LocationSearchOutcome(results = emptyList(), networkFailed = false)

          val parsed = mutableListOf<CityLocation>()
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val name = item.optString("name").takeIf { it.isNotBlank() } ?: continue
            val lat = item.optDouble("latitude", Double.NaN)
            val lon = item.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN()) continue
            val countryCode = item.optString("country_code").trim().uppercase(Locale.US)
            val country = item.optString("country").takeIf { it.isNotBlank() } ?: countryCode.ifBlank { "Global" }
            val region = item.optString("admin1").takeIf { it.isNotBlank() && !it.equals(name, ignoreCase = true) }
            val tz = item.optString("timezone").takeIf { it.isNotBlank() } ?: ZoneId.systemDefault().id

            parsed.add(
              CityLocation(
                country = country,
                countryCode = countryCode,
                city = name,
                latitude = lat,
                longitude = lon,
                timeZoneId = tz,
                region = region,
              )
            )
          }
          LocationSearchOutcome(results = parsed, networkFailed = false)
        }
      }.getOrElse {
        LocationSearchOutcome(results = emptyList(), networkFailed = true)
      }
    }
}
