package com.nikitaenfys.nyugdij.ui.tours

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nikitaenfys.nyugdij.map.RouteResult
import com.nikitaenfys.nyugdij.ui.components.FriendlyLoadingIndicator
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer

data class TourMapMarker(
    val label: String,
    val latitude: Double,
    val longitude: Double,
)

@Composable
fun TourMapView(
    route: RouteResult?,
    markers: List<TourMapMarker>,
    loading: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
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

    LaunchedEffect(route, markers) {
        mapView.getMapAsync { map ->
            map.setStyle("https://tiles.openfreemap.org/styles/liberty") { style ->
                localizeMapLabelsToHungarian(style.layers)
                map.removeAnnotations()

                markers.forEach { marker ->
                    map.addMarker(
                        MarkerOptions()
                            .position(LatLng(marker.latitude, marker.longitude))
                            .title(marker.label),
                    )
                }

                val routePoints = route?.geometry.orEmpty().map {
                    LatLng(it.latitude, it.longitude)
                }

                if (routePoints.size >= 2) {
                    map.addPolyline(
                        PolylineOptions()
                            .addAll(routePoints)
                            .color(android.graphics.Color.rgb(224, 166, 78))
                            .width(7f),
                    )
                }

                val cameraPoints = if (routePoints.isNotEmpty()) {
                    routePoints
                } else {
                    markers.map { LatLng(it.latitude, it.longitude) }
                }

                when (cameraPoints.size) {
                    0 -> Unit
                    1 -> map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(cameraPoints.first(), 11.0),
                    )
                    else -> {
                        val builder = LatLngBounds.Builder()
                        cameraPoints.forEach { builder.include(it) }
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

        if (loading) {
            FriendlyLoadingIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (route == null && markers.size >= 2) {
            Text(
                "Az útvonalat most nem sikerült kiszámolni.",
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}


private fun localizeMapLabelsToHungarian(
    layers: List<org.maplibre.android.style.layers.Layer>,
) {
    val localizedName = Expression.coalesce(
        arrayOf(
            Expression.get("name:hu"),
            Expression.get("name"),
            Expression.get("name:latin"),
        ),
    )

    val nameLayerHints = listOf(
        "place",
        "settlement",
        "country",
        "state",
        "poi",
        "airport",
        "water",
        "mountain",
        "park",
    )

    layers
        .filterIsInstance<SymbolLayer>()
        .filter { layer ->
            nameLayerHints.any { hint ->
                layer.id.contains(hint, ignoreCase = true)
            }
        }
        .forEach { layer ->
            runCatching {
                layer.setProperties(PropertyFactory.textField(localizedName))
            }
        }
}
