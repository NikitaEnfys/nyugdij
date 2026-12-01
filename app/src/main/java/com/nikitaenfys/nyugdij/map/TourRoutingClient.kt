package com.nikitaenfys.nyugdij.map

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class RoutePoint(
    val latitude: Double,
    val longitude: Double,
)

data class RouteResult(
    val distanceKm: Double,
    val geometry: List<RoutePoint>,
)

object TourRoutingClient {

    suspend fun route(points: List<RoutePoint>): RouteResult? = withContext(Dispatchers.IO) {
        if (points.size < 2) return@withContext null

        val locations = JSONArray().apply {
            points.forEach { point ->
                put(
                    JSONObject()
                        .put("lat", point.latitude)
                        .put("lon", point.longitude),
                )
            }
        }

        val request = JSONObject()
            .put("locations", locations)
            .put("costing", "motorcycle")
            .put("units", "kilometers")
            .put("format", "osrm")
            .put("shape_format", "geojson")
            .put("directions_type", "none")

        val encoded = URLEncoder.encode(
            request.toString(),
            StandardCharsets.UTF_8.toString(),
        )
        val url = URL("https://valhalla1.openstreetmap.de/route?json=$encoded")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 20000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "NyugdijApp/0.1")
            setRequestProperty("X-Client-Id", "nyugdij-personal-android")
        }

        try {
            if (connection.responseCode !in 200..299) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val routes = root.optJSONArray("routes") ?: return@withContext null
            val first = routes.optJSONObject(0) ?: return@withContext null
            val distanceMeters = first.optDouble("distance", Double.NaN)
            val geometryObject = first.optJSONObject("geometry")
            val coordinates = geometryObject?.optJSONArray("coordinates")

            if (distanceMeters.isNaN() || coordinates == null) {
                return@withContext null
            }

            val geometry = buildList {
                for (i in 0 until coordinates.length()) {
                    val pair = coordinates.optJSONArray(i) ?: continue
                    if (pair.length() < 2) continue
                    val lon = pair.optDouble(0, Double.NaN)
                    val lat = pair.optDouble(1, Double.NaN)
                    if (!lat.isNaN() && !lon.isNaN()) {
                        add(RoutePoint(latitude = lat, longitude = lon))
                    }
                }
            }

            RouteResult(
                distanceKm = distanceMeters / 1000.0,
                geometry = geometry,
            )
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }
}
