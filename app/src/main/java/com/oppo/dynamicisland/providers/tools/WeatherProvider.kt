package com.oppo.dynamicisland.providers.tools

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.oppo.dynamicisland.BuildConfig
import com.oppo.dynamicisland.core.model.WeatherCondition
import com.oppo.dynamicisland.core.model.WeatherSnapshot
import com.oppo.dynamicisland.core.model.WeatherSource
import com.oppo.dynamicisland.core.util.IslandLogger
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Calendar
import kotlin.math.roundToInt

data class WeatherCityCandidate(
    val displayName: String,
    val subtitle: String,
    val lat: Float,
    val lon: Float
)

/**
 * Zero-background-drain Hybrid Weather Provider (v4.1.0):
 * 1. Priority 1 (Passive): Parses live weather from an active Weather app notification
 *    (ColorOS Weather, Google Weather, Breezy Weather, AccuWeather, etc.) -> 0% network, 0% location.
 * 2. Priority 2 (On-Demand Open-Meteo): Free, zero-API-key WMO weather forecast fetched ONLY
 *    when the Controls panel is opened and cache (> 45 min) is stale. Uses passive cached
 *    getLastKnownLocation() (never wakes GPS!) if granted + enabled, or user's selected city.
 * 3. Instant Disk Cache: Persists last snapshot in cacheDir/weather_cache.json for 0ms startup display.
 */
class WeatherProvider(private val context: Context) {

    companion object {
        private const val CACHE_TTL_MS = 45L * 60L * 1000L
        private const val NOTIF_FRESH_TTL_MS = 90L * 60L * 1000L

        private val WEATHER_PACKAGES = setOf(
            "com.coloros.weather2",
            "com.coloros.weather.service",
            "com.heytap.weather",
            "com.oplus.weather",
            "com.oneplus.weather",
            "org.breezyweather",
            "wangdaye.com.geometricweather",
            "com.accuweather.android",
            "com.weather.Weather",
            "com.yahoo.mobile.client.android.weather",
            "com.samsung.android.weather",
            "com.miui.weather2",
            "com.windyty.android",
            "com.droid27.transparentclockweather"
        )

        /**
         * Pure JVM-testable parser for temperature (°C) and sky condition from notification text.
         */
        internal fun parseTempAndCondition(
            combined: String,
            hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        ): Pair<Int, WeatherCondition>? {
            if (combined.isBlank()) return null

            val tempMatch = Regex("""(-?\d{1,2})\s*°\s*([CFcf])?""").find(combined) ?: return null
            val rawVal = tempMatch.groupValues[1].toIntOrNull() ?: return null
            val unit = tempMatch.groupValues[2].uppercase()
            val tempC = when {
                unit == "F" -> ((rawVal - 32f) * 5f / 9f).roundToInt()
                rawVal > 52 -> ((rawVal - 32f) * 5f / 9f).roundToInt()
                else -> rawVal
            }.coerceIn(-50, 60)

            val lower = combined.lowercase()
            val isNight = hourOfDay < 6 || hourOfDay >= 18

            val condition = when {
                lower.contains("storm") || lower.contains("thunder") || lower.contains("dông") || lower.contains("sấm") || lower.contains("gewitter") ->
                    WeatherCondition.STORM
                lower.contains("snow") || lower.contains("sleet") || lower.contains("tuyết") || lower.contains("schnee") ->
                    WeatherCondition.SNOW
                lower.contains("drizzle") || lower.contains("mưa phùn") || lower.contains("niesel") ->
                    WeatherCondition.DRIZZLE
                lower.contains("rain") || lower.contains("shower") || lower.contains("mưa") || lower.contains("regen") ->
                    WeatherCondition.RAIN
                lower.contains("fog") || lower.contains("mist") || lower.contains("haze") || lower.contains("sương") || lower.contains("nebel") ->
                    WeatherCondition.FOG
                lower.contains("partly") || lower.contains("mostly clear") || lower.contains("ít mây") || lower.contains("mây rải rác") || lower.contains("heiter") ->
                    WeatherCondition.PARTLY_CLOUDY
                lower.contains("cloud") || lower.contains("overcast") || lower.contains("nhiều mây") || lower.contains("u ám") || lower.contains("bewölkt") ->
                    WeatherCondition.CLOUDY
                lower.contains("sun") || lower.contains("clear") || lower.contains("nắng") || lower.contains("quang") || lower.contains("sonnig") || lower.contains("klar") ->
                    if (isNight) WeatherCondition.CLEAR_NIGHT else WeatherCondition.CLEAR_DAY
                else -> if (isNight) WeatherCondition.CLEAR_NIGHT else WeatherCondition.PARTLY_CLOUDY
            }
            return tempC to condition
        }
    }

    private val cacheFile: File by lazy { File(context.cacheDir, "weather_cache.json") }

    @Volatile
    private var latestNotifSnapshot: WeatherSnapshot? = null

    fun loadCachedSnapshot(): WeatherSnapshot? {
        return try {
            if (!cacheFile.exists()) return null
            val obj = JSONObject(cacheFile.readText(Charsets.UTF_8))
            val tempC = obj.getInt("tempC")
            val cond = WeatherCondition.entries.firstOrNull { it.name == obj.optString("condition") }
                ?: WeatherCondition.PARTLY_CLOUDY
            val loc = obj.optString("locationLabel", "")
            val src = WeatherSource.entries.firstOrNull { it.name == obj.optString("source") }
                ?: WeatherSource.OPEN_METEO
            val updatedAt = obj.optLong("updatedAtMs", 0L)
            WeatherSnapshot(tempC, cond, loc, src, updatedAt)
        } catch (_: Exception) {
            null
        }
    }

    private fun saveCachedSnapshot(snap: WeatherSnapshot) {
        try {
            val obj = JSONObject().apply {
                put("tempC", snap.tempC)
                put("condition", snap.condition.name)
                put("locationLabel", snap.locationLabel)
                put("source", snap.source.name)
                put("updatedAtMs", snap.updatedAtMs)
            }
            cacheFile.writeText(obj.toString(), Charsets.UTF_8)
        } catch (e: Exception) {
            IslandLogger.warn("WeatherProvider", "Failed to save weather cache", e)
        }
    }

    fun isKnownWeatherPackage(pkg: String, channelId: String?): Boolean {
        if (pkg in WEATHER_PACKAGES) return true
        val pl = pkg.lowercase()
        if (pl.contains("weather")) return true
        if (pkg == "com.google.android.googlequicksearchbox") {
            val ch = channelId?.lowercase().orEmpty()
            if (ch.contains("weather")) return true
        }
        return false
    }

    /**
     * Passively extracts temperature (°C) and sky condition from a Weather app's status notification.
     */
    fun parseWeatherNotification(
        pkg: String,
        channelId: String?,
        title: String,
        text: String,
        subText: String
    ): WeatherSnapshot? {
        if (!isKnownWeatherPackage(pkg, channelId)) return null
        val combined = "$title $text $subText".trim()
        val (tempC, condition) = parseTempAndCondition(combined) ?: return null

        val snap = WeatherSnapshot(
            tempC = tempC,
            condition = condition,
            locationLabel = subText.ifBlank { title.take(18) },
            source = WeatherSource.WEATHER_APP_NOTIF,
            updatedAtMs = System.currentTimeMillis()
        )
        latestNotifSnapshot = snap
        saveCachedSnapshot(snap)
        return snap
    }

    fun getFreshPassiveNotificationSnapshot(): WeatherSnapshot? {
        val snap = latestNotifSnapshot ?: return null
        return if ((System.currentTimeMillis() - snap.updatedAtMs) <= NOTIF_FRESH_TTL_MS) snap else null
    }

    /**
     * Blocking on-demand fetch — call from Dispatchers.IO ONLY when Controls panel opens or user refreshes.
     */
    fun resolveWeatherOnDemand(
        useDeviceLocation: Boolean,
        fallbackCityName: String,
        fallbackLat: Float,
        fallbackLon: Float,
        forceRefresh: Boolean = false
    ): WeatherSnapshot? {
        // 1. Prefer fresh passive weather app notification (0% network, synced directly with Weather app!)
        if (!forceRefresh) {
            getFreshPassiveNotificationSnapshot()?.let { return it }
            loadCachedSnapshot()?.let { cached ->
                if ((System.currentTimeMillis() - cached.updatedAtMs) <= CACHE_TTL_MS) {
                    return cached
                }
            }
        }

        // 2. Resolve coordinates (passive last-known network location without waking GPS, or user city)
        var lat = fallbackLat.toDouble()
        var lon = fallbackLon.toDouble()
        var label = fallbackCityName.ifBlank { "Local" }

        if (useDeviceLocation) {
            readPassiveLastKnownLocation()?.let { loc ->
                lat = loc.latitude
                lon = loc.longitude
                label = "GPS"
            }
        }

        // 3. Fetch Open-Meteo (free, no API key, ~280 bytes JSON)
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code,is_day&timezone=auto"
        val body = httpGet(url) ?: return getFreshPassiveNotificationSnapshot() ?: loadCachedSnapshot()
        return try {
            val root = JSONObject(body)
            val current = root.optJSONObject("current") ?: return loadCachedSnapshot()
            val tempC = current.getDouble("temperature_2m").roundToInt()
            val wmoCode = current.optInt("weather_code", 0)
            val isDay = current.optInt("is_day", 1) == 1
            val cond = mapWmoToCondition(wmoCode, isDay)
            val snap = WeatherSnapshot(
                tempC = tempC,
                condition = cond,
                locationLabel = label,
                source = WeatherSource.OPEN_METEO,
                updatedAtMs = System.currentTimeMillis()
            )
            saveCachedSnapshot(snap)
            snap
        } catch (_: Exception) {
            loadCachedSnapshot()
        }
    }

    /**
     * Searches cities via Open-Meteo Geocoding API (free, no API key). Call from Dispatchers.IO.
     */
    fun searchCities(query: String): List<WeatherCityCandidate> {
        val clean = query.trim()
        if (clean.length < 2) return emptyList()
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val body = httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=en&format=json")
            ?: return emptyList()
        return try {
            val arr = JSONObject(body).optJSONArray("results") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").trim()
                    if (name.isBlank()) continue
                    val admin = obj.optString("admin1", "").trim()
                    val country = obj.optString("country", "").trim()
                    val lat = obj.optDouble("latitude", Double.NaN)
                    val lon = obj.optDouble("longitude", Double.NaN)
                    if (lat.isNaN() || lon.isNaN()) continue
                    val sub = listOf(admin, country).filter { it.isNotBlank() }.joinToString(", ")
                    add(WeatherCityCandidate(name, sub, lat.toFloat(), lon.toFloat()))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun buildOpenWeatherAppIntent(): Intent? {
        val pm = context.packageManager
        val candidates = listOf(
            "com.coloros.weather2",
            "com.heytap.weather",
            "com.oplus.weather",
            "org.breezyweather",
            "com.google.android.apps.weather",
            "com.accuweather.android",
            "com.weather.Weather"
        )
        for (pkg in candidates) {
            pm.getLaunchIntentForPackage(pkg)?.let { return it }
        }
        return null
    }

    @SuppressLint("MissingPermission")
    private fun readPassiveLastKnownLocation(): Location? {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (p in providers) {
            try {
                val loc = lm.getLastKnownLocation(p) ?: continue
                if (best == null || loc.time > best.time) {
                    best = loc
                }
            } catch (e: Exception) {
                IslandLogger.warn("WeatherProvider", "Failed to read passive location from $p", e)
            }
        }
        return best
    }

    private fun mapWmoToCondition(code: Int, isDay: Boolean): WeatherCondition = when (code) {
        0 -> if (isDay) WeatherCondition.CLEAR_DAY else WeatherCondition.CLEAR_NIGHT
        1, 2 -> WeatherCondition.PARTLY_CLOUDY
        3 -> WeatherCondition.CLOUDY
        45, 48 -> WeatherCondition.FOG
        51, 53, 55, 56, 57 -> WeatherCondition.DRIZZLE
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
        95, 96, 99 -> WeatherCondition.STORM
        else -> if (isDay) WeatherCondition.PARTLY_CLOUDY else WeatherCondition.CLEAR_NIGHT
    }

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("User-Agent", "DynamicIslandOppo/${BuildConfig.VERSION_NAME} (Android)")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                IslandLogger.warn("WeatherProvider", "Open-Meteo HTTP ${conn.responseCode}")
                return null
            }
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        } catch (e: Exception) {
            IslandLogger.warn("WeatherProvider", "Open-Meteo request failed", e)
            null
        } finally {
            conn?.disconnect()
        }
    }
}
