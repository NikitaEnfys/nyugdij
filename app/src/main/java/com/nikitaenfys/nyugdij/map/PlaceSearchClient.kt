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

data class PlaceSearchResult(
    val suggestions: List<PlaceSuggestion> = emptyList(),
    val error: String? = null,
)

object PlaceSearchClient {

    suspend fun search(query: String): PlaceSearchResult = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            return@withContext PlaceSearchResult()
        }

        val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.toString())
        val url = URL("https://photon.komoot.io/api?q=$encoded&limit=8")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "NyugdijApp/0.1")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Accept-Language", "hu,en;q=0.8")
        }

        try {
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                return@withContext PlaceSearchResult(
                    error = "A helykereső nem elérhető (HTTP $responseCode).",
                )
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val features = JSONObject(body).optJSONArray("features")
                ?: return@withContext PlaceSearchResult()

            val suggestions = buildList {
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

            PlaceSearchResult(suggestions = suggestions)
        } catch (e: Exception) {
            PlaceSearchResult(
                error = "Nem sikerült kapcsolódni a helykeresőhöz.",
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun buildLabel(properties: JSONObject): String {
        val name = properties.optString("name")
        val houseNumber = properties.optString("housenumber")
        val street = properties.optString("street")
        val postcode = properties.optString("postcode")
        val city = properties.optString("city").ifBlank {
            properties.optString("town").ifBlank {
                properties.optString("village").ifBlank {
                    properties.optString("locality")
                }
            }
        }
        val state = properties.optString("state")
        val country = properties.optString("country")

        val streetPart = listOf(street, houseNumber)
            .filter { it.isNotBlank() }
            .joinToString(" ")

        return listOf(name, streetPart, postcode, city, state, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
    }
}
