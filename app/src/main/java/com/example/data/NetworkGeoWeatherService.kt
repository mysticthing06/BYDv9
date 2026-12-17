package com.example.data

import com.example.model.ChargingStop
import com.example.model.PlaceSearchResult
import com.example.model.estimateDriveMinutes
import com.example.model.haversineKm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class LiveWeatherInfo(
    val temperatureC: Int,
    val conditionLabel: String
)

class NetworkGeoWeatherService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val userAgent = "SealUDiLinkCockpit/1.0 (Android Automotive Companion)"

    suspend fun fetchLiveWeather(lat: Double, lon: Double): LiveWeatherInfo? =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = String.format(
                    Locale.US,
                    "https://api.open-meteo.com/v1/forecast?latitude=%.5f&longitude=%.5f&current=temperature_2m,weather_code&timezone=auto",
                    lat,
                    lon
                )
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val body = resp.body?.string() ?: return@withContext null
                    val json = JSONObject(body)
                    val current = json.optJSONObject("current") ?: return@withContext null
                    val temp = current.optDouble("temperature_2m", Double.NaN)
                    if (temp.isNaN()) return@withContext null
                    val code = current.optInt("weather_code", -1)
                    LiveWeatherInfo(
                        temperatureC = temp.roundToInt(),
                        conditionLabel = weatherCodeToTurkish(code)
                    )
                }
            }.getOrNull()
        }

    suspend fun reverseGeocode(lat: Double, lon: Double): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = String.format(
                    Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?lat=%.5f&lon=%.5f&format=jsonv2&accept-language=tr",
                    lat,
                    lon
                )
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val body = resp.body?.string() ?: return@withContext null
                    val json = JSONObject(body)
                    val addr = json.optJSONObject("address")
                    if (addr != null) {
                        val district = addr.optString("suburb")
                            .ifBlank { addr.optString("town") }
                            .ifBlank { addr.optString("city_district") }
                            .ifBlank { addr.optString("county") }
                        val city = addr.optString("province")
                            .ifBlank { addr.optString("city") }
                            .ifBlank { addr.optString("state") }
                        listOf(district, city).filter { it.isNotBlank() }.distinct().joinToString(", ")
                            .ifBlank { json.optString("display_name").take(42) }
                    } else {
                        json.optString("display_name").take(42).ifBlank { null }
                    }
                }
            }.getOrNull()
        }

    suspend fun searchPlaces(query: String, nearLat: Double, nearLon: Double): List<PlaceSearchResult> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()
            runCatching {
                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val url = "https://nominatim.openstreetmap.org/search?q=$encoded&format=jsonv2&limit=8&accept-language=tr"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string() ?: return@withContext emptyList()
                    val arr = JSONArray(body)
                    val results = mutableListOf<PlaceSearchResult>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                        val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                        val displayName = obj.optString("display_name")
                        val shortName = obj.optString("name").ifBlank {
                            displayName.substringBefore(",").trim()
                        }
                        val subtitle = displayName.substringAfter(",", "").trim()
                        val distKm = haversineKm(nearLat, nearLon, lat, lon)
                        results += PlaceSearchResult(
                            id = obj.optString("place_id", "place_$i"),
                            name = shortName,
                            subtitle = subtitle.ifBlank { "Harita Konumu" },
                            latitude = lat,
                            longitude = lon,
                            distanceKm = distKm,
                            etaMinutes = estimateDriveMinutes(distKm)
                        )
                    }
                    results.sortedBy { it.distanceKm }
                }
            }.getOrDefault(emptyList())
        }

    suspend fun fetchNearbyChargingStations(lat: Double, lon: Double): List<ChargingStop> =
        withContext(Dispatchers.IO) {
            runCatching {
                val query = String.format(
                    Locale.US,
                    """
                    [out:json][timeout:10];
                    (
                      node["amenity"="charging_station"](around:15000,%.5f,%.5f);
                      way["amenity"="charging_station"](around:15000,%.5f,%.5f);
                    );
                    out center 20;
                    """.trimIndent(),
                    lat, lon, lat, lon
                )
                val req = Request.Builder()
                    .url("https://overpass-api.de/api/interpreter")
                    .header("User-Agent", userAgent)
                    .post(query.toRequestBody("text/plain; charset=utf-8".toMediaType()))
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string() ?: return@withContext emptyList()
                    val json = JSONObject(body)
                    val elements = json.optJSONArray("elements") ?: return@withContext emptyList()
                    val stops = mutableListOf<ChargingStop>()
                    for (i in 0 until elements.length()) {
                        val el = elements.optJSONObject(i) ?: continue
                        val tags = el.optJSONObject("tags") ?: JSONObject()
                        val center = el.optJSONObject("center")
                        val elLat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: continue
                        val elLon = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: continue
                        if (elLat.isNaN() || elLon.isNaN()) continue

                        val operator = tags.optString("operator")
                            .ifBlank { tags.optString("brand") }
                            .ifBlank { tags.optString("network") }
                            .ifBlank { "EV Şarj" }
                        val rawName = tags.optString("name")
                            .ifBlank { "$operator Şarj İstasyonu" }
                        val capacity = tags.optString("capacity").toIntOrNull()?.coerceIn(1, 24) ?: 2
                        val powerKw = parsePowerKw(tags)
                        val distKm = haversineKm(lat, lon, elLat, elLon)
                        stops += ChargingStop(
                            id = "osm_${el.optLong("id", i.toLong())}",
                            name = rawName,
                            operator = operator,
                            powerKw = powerKw,
                            distanceKm = distKm,
                            availableSockets = capacity,
                            totalSockets = capacity,
                            latitude = elLat,
                            longitude = elLon,
                            isAddedToRoute = false,
                            isLiveOsm = true
                        )
                    }
                    stops.sortedBy { it.distanceKm }.take(12)
                }
            }.getOrDefault(emptyList())
        }

    private fun parsePowerKw(tags: JSONObject): Int {
        val output = tags.optString("socket:type2_combo:output")
            .ifBlank { tags.optString("socket:chademo:output") }
            .ifBlank { tags.optString("maxpower") }
            .ifBlank { tags.optString("output") }
        val numeric = Regex("(\\d+)").find(output)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (numeric != null && numeric in 7..400) return numeric
        val op = (tags.optString("operator") + " " + tags.optString("brand")).lowercase()
        return when {
            op.contains("trugo") -> 180
            op.contains("zes") -> 120
            op.contains("eşarj") || op.contains("esarj") -> 120
            op.contains("voltrun") -> 60
            else -> 60
        }
    }

    private fun weatherCodeToTurkish(code: Int): String = when (code) {
        0 -> "Açık"
        1, 2 -> "Az Bulutlu"
        3 -> "Bulutlu"
        45, 48 -> "Sisli"
        51, 53, 55, 61, 63, 65 -> "Yağmurlu"
        71, 73, 75 -> "Karlı"
        80, 81, 82 -> "Sağanak"
        95, 96, 99 -> "Fırtınalı"
        else -> "Canlı Hava"
    }
}
