package com.nikitaenfys.nyugdij.map

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class PlaceSuggestion(
    val label: String,
    val latitude: Double,
    val longitude: Double,
)

object PlaceSearchClient {

    suspend fun search(query: String): List<PlaceSuggestion> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.toString())
        val url = URL("https://photon.komoot.io/api/?q=$encoded&limit=6&lang=hu")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 7000
            readTimeout = 7000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "NyugdijApp/0.1")
        }

        try {
            if (connection.responseCode !in 200..299) return@withContext emptyList()
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val features = JSONObject(body).optJSONArray("features") ?: return@withContext emptyList()

            buildList {
                for (i in 0 until features.length()) {
                    val feature = features.optJSONObject(i) ?: continue
                    val geometry = feature.optJSONObject("geometry") ?: continue
                    val coordinates = geometry.optJSONArray("coordinates") ?: continue
                    if (coordinates.length() < 2) continue

                    val lon = coordinates.optDouble(0, Double.NaN)
                    val lat = coordinates.optDouble(1, Double.NaN)
                    if (lat.isNaN() || lon.isNaN()) continue

                    val properties = feature.optJSONObject("properties") ?: JSONObject()
                    val label = buildLabel(properties)
                    if (label.isNotBlank()) {
                        add(
                            PlaceSuggestion(
                                label = label,
                                latitude = lat,
                                longitude = lon,
                            ),
                        )
                    }
                }
            }.distinctBy { it.label to (it.latitude to it.longitude) }
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection.disconnect()
        }
    }

    private fun buildLabel(properties: JSONObject): String {
        val name = properties.optString("name")
        val houseNumber = properties.optString("housenumber")
        val street = properties.optString("street")
        val city = properties.optString("city").ifBlank {
            properties.optString("town").ifBlank {
                properties.optString("village")
            }
        }
        val state = properties.optString("state")
        val country = properties.optString("country")

        val streetPart = listOf(street, houseNumber)
            .filter { it.isNotBlank() }
            .joinToString(" ")

        return listOf(name, streetPart, city, state, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
    }
}
