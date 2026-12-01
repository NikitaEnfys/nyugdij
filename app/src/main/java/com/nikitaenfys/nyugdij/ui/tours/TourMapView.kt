package com.nikitaenfys.nyugdij.ui.tours

import android.location.Geocoder
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import java.util.Locale

data class TourMapLocation(
    val label: String,
    val query: String,
)

private data class ResolvedMapLocation(
    val label: String,
    val point: LatLng,
)

@Composable
fun TourMapView(
    locations: List<TourMapLocation>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val resolved by produceState<List<ResolvedMapLocation>?>(
        initialValue = null,
        locations,
    ) {
        value = withContext(Dispatchers.IO) {
            val geocoder = Geocoder(context, Locale.getDefault())
            locations.mapNotNull { location ->
                val query = location.query.trim()
                if (query.isBlank()) return@mapNotNull null
                @Suppress("DEPRECATION")
                val result = runCatching {
                    geocoder.getFromLocationName(query, 1)
                }.getOrNull()?.firstOrNull()
                result?.let {
                    ResolvedMapLocation(
                        label = location.label.ifBlank { query },
                        point = LatLng(it.latitude, it.longitude),
                    )
                }
            }
        }
    }

    val mapView = androidx.compose.runtime.remember {
        MapLibre.getInstance(context.applicationContext)
        MapView(context).also { it.onCreate(null) }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    LaunchedEffect(resolved) {
        val points = resolved ?: return@LaunchedEffect
        mapView.getMapAsync { map ->
            map.setStyle("https://tiles.openfreemap.org/styles/liberty") {
                map.removeAnnotations()

                points.forEach { location ->
                    map.addMarker(
                        MarkerOptions()
                            .position(location.point)
                            .title(location.label),
                    )
                }

                if (points.size >= 2) {
                    map.addPolyline(
                        PolylineOptions()
                            .addAll(points.map { it.point }),
                    )
                }

                when (points.size) {
                    0 -> Unit
                    1 -> map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(points.first().point, 11.0),
                    )
                    else -> {
                        val builder = LatLngBounds.Builder()
                        points.forEach { builder.include(it.point) }
                        map.animateCamera(
                            CameraUpdateFactory.newLatLngBounds(builder.build(), 80),
                        )
                    }
                }
            }
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
        )

        when {
            resolved == null -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            resolved!!.isEmpty() -> {
                Text(
                    "A megadott helyek közül egyet sem sikerült a térképen megtalálni.",
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}
