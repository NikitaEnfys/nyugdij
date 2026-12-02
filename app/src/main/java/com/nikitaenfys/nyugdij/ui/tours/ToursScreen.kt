package com.nikitaenfys.nyugdij.ui.tours

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.data.tour.TourCompanionEntity
import com.nikitaenfys.nyugdij.data.tour.TourDao
import com.nikitaenfys.nyugdij.data.tour.TourEntity
import com.nikitaenfys.nyugdij.data.tour.TourPlaceEntity
import com.nikitaenfys.nyugdij.map.PlaceSuggestion
import com.nikitaenfys.nyugdij.map.RoutePoint
import com.nikitaenfys.nyugdij.map.RouteResult
import com.nikitaenfys.nyugdij.map.TourRoutingClient
import com.nikitaenfys.nyugdij.ui.components.MechanicalCard
import com.nikitaenfys.nyugdij.ui.components.CompactListToolbar
import com.nikitaenfys.nyugdij.ui.components.SpecMetric
import com.nikitaenfys.nyugdij.ui.components.SubpageHeader
import com.nikitaenfys.nyugdij.ui.components.RouteStrip
import com.nikitaenfys.nyugdij.ui.components.MechanicalBadge
import com.nikitaenfys.nyugdij.ui.components.MechanicalSectionHeader
import com.nikitaenfys.nyugdij.ui.components.MechanicalPanel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private const val KIND_STOP = "STOP"
private const val KIND_ACCOMMODATION = "ACCOMMODATION"
private const val KIND_PROGRAM = "PROGRAM"

private enum class TourPage {
    LIST,
    DETAIL,
    MAP,
}

@Composable
fun ToursScreen(
    dao: TourDao,
    defaultFuelConsumption: Double?,
    defaultFuelPrice: Double?,
) {
    var selectedTourId by remember { mutableStateOf<Long?>(null) }
    var page by remember { mutableStateOf(TourPage.LIST) }

    when (page) {
        TourPage.LIST -> TourListScreen(
            dao = dao,
            defaultFuelConsumption = defaultFuelConsumption,
            defaultFuelPrice = defaultFuelPrice,
            onOpenTour = {
                selectedTourId = it
                page = TourPage.DETAIL
            },
        )

        TourPage.DETAIL -> {
            val id = selectedTourId
            if (id == null) {
                page = TourPage.LIST
            } else {
                TourDetailScreen(
                    dao = dao,
                    tourId = id,
                    defaultFuelConsumption = defaultFuelConsumption,
                    defaultFuelPrice = defaultFuelPrice,
                    onBack = { page = TourPage.LIST },
                    onOpenMap = { page = TourPage.MAP },
                )
            }
        }

        TourPage.MAP -> {
            val id = selectedTourId
            if (id == null) {
                page = TourPage.LIST
            } else {
                TourMapScreen(
                    dao = dao,
                    tourId = id,
                    onBack = { page = TourPage.DETAIL },
                )
            }
        }
    }
}

@Composable
private fun TourListScreen(
    dao: TourDao,
    defaultFuelConsumption: Double?,
    defaultFuelPrice: Double?,
    onOpenTour: (Long) -> Unit,
) {
    val tours by dao.observeTours().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }

    if (creating) {
        TourEditorDialog(
            initial = null,
            onDismiss = { creating = false },
            onSave = { tour ->
                scope.launch {
                    val directRoute = routeForTour(tour, emptyList())
                    dao.insertTour(
                        tour.copy(distanceKm = directRoute?.distanceKm),
                    )
                    creating = false
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CompactListToolbar(
                summary = if (tours.isEmpty()) {
                    "Még nincs mentett túra"
                } else {
                    "${tours.size} mentett túra"
                },
                onAdd = { creating = true },
            )
        }

        if (tours.isEmpty()) {
            item {
                MechanicalPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Még nincs túra",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Keress ki létező indulási és célhelyet, az útvonalat és a kilométert az app számolja.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(18.dp))
                        FilledTonalButton(onClick = { creating = true }) {
                            Text("Első túra létrehozása")
                        }
                    }
                }
            }
        } else {
            items(tours, key = { it.id }) { tour ->
                TourListMechanicalCard(
                    tour = tour,
                    defaultFuelConsumption = defaultFuelConsumption,
                    defaultFuelPrice = defaultFuelPrice,
                    onClick = { onOpenTour(tour.id) },
                )
            }
        }
    }
}

@Composable
private fun TourListMechanicalCard(
    tour: TourEntity,
    defaultFuelConsumption: Double?,
    defaultFuelPrice: Double?,
    onClick: () -> Unit,
) {
    val distance = tour.distanceKm
    val liters = calculateFuelLiters(distance, defaultFuelConsumption)
    val cost = calculateFuelCost(distance, defaultFuelConsumption, defaultFuelPrice)

    MechanicalPanel(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                tour.title.ifBlank { "Névtelen túra" },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            MechanicalBadge(
                if (tour.distanceKm == null) "TERVEZÉS" else "KÉSZ",
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                displayCity(tour.origin),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                displayCity(tour.destination),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (distance != null || liters != null || cost != null) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                distance?.let {
                    TourCardMetric(
                        label = "Táv",
                        value = formatKm(it),
                        modifier = Modifier.weight(1f),
                    )
                }
                liters?.let {
                    TourCardMetric(
                        label = "Benzin",
                        value = formatLiters(it),
                        modifier = Modifier.weight(1f),
                    )
                }
                cost?.let {
                    TourCardMetric(
                        label = "Költség",
                        value = formatForint(it),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TourCardMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun TourDetailScreen(
    dao: TourDao,
    tourId: Long,
    defaultFuelConsumption: Double?,
    defaultFuelPrice: Double?,
    onBack: () -> Unit,
    onOpenMap: () -> Unit,
) {
    val tour by dao.observeTour(tourId).collectAsState(initial = null)
    val places by dao.observePlaces(tourId).collectAsState(initial = emptyList())
    val companions by dao.observeCompanions(tourId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var editingTour by remember { mutableStateOf(false) }
    var deletingTour by remember { mutableStateOf(false) }
    var creatingKind by remember { mutableStateOf<String?>(null) }
    var editingPlace by remember { mutableStateOf<TourPlaceEntity?>(null) }
    var creatingCompanion by remember { mutableStateOf(false) }
    var editingCompanion by remember { mutableStateOf<TourCompanionEntity?>(null) }
    var routing by remember { mutableStateOf(false) }
    var routeFailed by remember { mutableStateOf(false) }

    val current = tour
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Túra betöltése…")
        }
        return
    }

    val routePoints = remember(current.originLat, current.originLon, current.destinationLat, current.destinationLon, places) {
        buildRoutePoints(current, places)
    }

    LaunchedEffect(routePoints) {
        if (routePoints.size < 2) {
            if (current.distanceKm != null) {
                dao.updateTour(current.copy(distanceKm = null))
            }
            routeFailed = false
            return@LaunchedEffect
        }

        routing = true
        val result = TourRoutingClient.route(routePoints)
        routing = false
        routeFailed = result == null

        if (result != null && (
                current.distanceKm == null ||
                    abs(current.distanceKm - result.distanceKm) > 0.05
                )
        ) {
            dao.updateTour(
                current.copy(
                    distanceKm = result.distanceKm,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    if (editingTour) {
        TourEditorDialog(
            initial = current,
            onDismiss = { editingTour = false },
            onSave = {
                scope.launch {
                    dao.updateTour(it.copy(distanceKm = null))
                    editingTour = false
                }
            },
        )
    }

    if (deletingTour) {
        AlertDialog(
            onDismissRequest = { deletingTour = false },
            title = { Text("Túra törlése?") },
            text = { Text("A túra minden megállóval, programmal és utastárssal együtt törlődik.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            dao.deleteTour(current)
                            deletingTour = false
                            onBack()
                        }
                    },
                ) { Text("Törlés") }
            },
            dismissButton = {
                TextButton(onClick = { deletingTour = false }) { Text("Mégse") }
            },
        )
    }

    if (creatingKind != null || editingPlace != null) {
        PlaceEditorDialog(
            kind = editingPlace?.kind ?: creatingKind ?: KIND_STOP,
            initial = editingPlace,
            onDismiss = {
                creatingKind = null
                editingPlace = null
            },
            onSave = { place ->
                scope.launch {
                    if (place.id == 0L) {
                        dao.insertPlace(
                            place.copy(
                                tourId = tourId,
                                orderIndex = places.size,
                            ),
                        )
                    } else {
                        dao.updatePlace(place)
                    }
                    creatingKind = null
                    editingPlace = null
                }
            },
            onDelete = editingPlace?.let { place ->
                {
                    scope.launch {
                        dao.deletePlace(place)
                        editingPlace = null
                    }
                }
            },
        )
    }

    if (creatingCompanion || editingCompanion != null) {
        CompanionDialog(
            initial = editingCompanion,
            onDismiss = {
                creatingCompanion = false
                editingCompanion = null
            },
            onSave = { companion ->
                scope.launch {
                    if (companion.id == 0L) {
                        dao.insertCompanion(companion.copy(tourId = tourId))
                    } else {
                        dao.updateCompanion(companion)
                    }
                    creatingCompanion = false
                    editingCompanion = null
                }
            },
            onDelete = editingCompanion?.let { companion ->
                {
                    scope.launch {
                        dao.deleteCompanion(companion)
                        editingCompanion = null
                    }
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SubpageHeader(
                title = current.title.ifBlank { "Túra részletei" },
                onBack = onBack,
            )
        }

        item {
            MechanicalPanel(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        current.title.ifBlank { "Névtelen túra" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(Modifier.height(12.dp))
                    RouteStrip(
                        origin = current.origin,
                        destination = current.destination,
                    )

                    Spacer(Modifier.height(12.dp))
                    when {
                        routing -> Text(
                            "Útvonal újraszámítása…",
                            color = MaterialTheme.colorScheme.primary,
                        )
                        routeFailed -> Text(
                            "Az útvonalat most nem sikerült kiszámolni.",
                            color = MaterialTheme.colorScheme.error,
                        )
                        current.distanceKm != null -> InfoRow(
                            "Valós útvonal",
                            formatKm(current.distanceKm),
                        )
                    }

                    defaultFuelConsumption?.let {
                        InfoRow("Beállított fogyasztás", formatConsumption(it))
                    }
                    defaultFuelPrice?.let {
                        InfoRow("Beállított benzinár", formatForint(it) + " / l")
                    }

                    calculateFuelLiters(
                        current.distanceKm,
                        defaultFuelConsumption,
                    )?.let {
                        InfoRow("Becsült üzemanyag", formatLiters(it))
                    }

                    calculateFuelCost(
                        current.distanceKm,
                        defaultFuelConsumption,
                        defaultFuelPrice,
                    )?.let {
                        InfoRow("Becsült benzinköltség", formatForint(it))
                    }

                    if (defaultFuelConsumption == null || defaultFuelPrice == null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "A benzinköltséghez állítsd be egyszer a fogyasztást és a benzinárat a ⚙️ Beállításokban.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (current.notes.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            current.notes,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenMap,
                            enabled = routePoints.size >= 2,
                        ) {
                            Text("🗺️ Térkép")
                        }
                        OutlinedButton(onClick = { editingTour = true }) {
                            Text("Szerkesztés")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { deletingTour = true }) {
                        Text("Túra törlése")
                    }
                }
            }
        }

        item {
            PlaceSection(
                title = "Megállók",
                emptyText = "Nincs még megálló.",
                places = places.filter { it.kind == KIND_STOP },
                onAdd = { creatingKind = KIND_STOP },
                onEdit = { editingPlace = it },
            )
        }

        item {
            PlaceSection(
                title = "Szállások",
                emptyText = "Nincs még szállás.",
                places = places.filter { it.kind == KIND_ACCOMMODATION },
                onAdd = { creatingKind = KIND_ACCOMMODATION },
                onEdit = { editingPlace = it },
            )
        }

        item {
            PlaceSection(
                title = "Programok",
                emptyText = "Nincs még program.",
                places = places.filter { it.kind == KIND_PROGRAM },
                onAdd = { creatingKind = KIND_PROGRAM },
                onEdit = { editingPlace = it },
            )
        }

        item {
            MechanicalCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Utastársak",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        FilledTonalButton(onClick = { creatingCompanion = true }) {
                            Text("+ Hozzáadás")
                        }
                    }

                    if (companions.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Nincs még utastárs.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        companions.forEach { companion ->
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        companion.name.ifBlank { "Névtelen utastárs" },
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (companion.notes.isNotBlank()) {
                                        Text(
                                            companion.notes,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                TextButton(onClick = { editingCompanion = companion }) {
                                    Text("Szerkesztés")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceSection(
    title: String,
    emptyText: String,
    places: List<TourPlaceEntity>,
    onAdd: () -> Unit,
    onEdit: (TourPlaceEntity) -> Unit,
) {
    MechanicalCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                FilledTonalButton(onClick = onAdd) {
                    Text("+ Hozzáadás")
                }
            }

            if (places.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    emptyText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                places.forEach { place ->
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                place.name.ifBlank {
                                    place.address.ifBlank { "Névtelen hely" }
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (place.address.isNotBlank() && place.address != place.name) {
                                Text(
                                    place.address,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (place.notes.isNotBlank()) {
                                Text(
                                    place.notes,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        TextButton(onClick = { onEdit(place) }) {
                            Text("Szerkesztés")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TourMapScreen(
    dao: TourDao,
    tourId: Long,
    onBack: () -> Unit,
) {
    val tour by dao.observeTour(tourId).collectAsState(initial = null)
    val places by dao.observePlaces(tourId).collectAsState(initial = emptyList())
    var route by remember { mutableStateOf<RouteResult?>(null) }
    var loading by remember { mutableStateOf(false) }

    val current = tour
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Térkép betöltése…")
        }
        return
    }

    val routePoints = remember(current.originLat, current.originLon, current.destinationLat, current.destinationLon, places) {
        buildRoutePoints(current, places)
    }

    LaunchedEffect(routePoints) {
        if (routePoints.size >= 2) {
            loading = true
            route = TourRoutingClient.route(routePoints)
            loading = false
        } else {
            route = null
        }
    }

    val markers = buildMapMarkers(current, places)

    Column(modifier = Modifier.fillMaxSize()) {
        SubpageHeader(
            title = current.title.ifBlank { "Túratérkép" },
            subtitle = route?.let { formatKm(it.distanceKm) } ?: "Útvonal betöltése…",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )

        if (routePoints.size < 2) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Legalább két kiválasztott hely szükséges az útvonalhoz.",
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            TourMapView(
                route = route,
                markers = markers,
                loading = loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

@Composable
private fun TourEditorDialog(
    initial: TourEntity?,
    onDismiss: () -> Unit,
    onSave: (TourEntity) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var originText by remember(initial) { mutableStateOf(initial?.origin.orEmpty()) }
    var destinationText by remember(initial) { mutableStateOf(initial?.destination.orEmpty()) }
    var originSelection by remember(initial) {
        mutableStateOf(
            if (initial?.originLat != null && initial.originLon != null) {
                PlaceSuggestion(
                    label = initial.origin,
                    latitude = initial.originLat,
                    longitude = initial.originLon,
                )
            } else {
                null
            },
        )
    }
    var destinationSelection by remember(initial) {
        mutableStateOf(
            if (initial?.destinationLat != null && initial.destinationLon != null) {
                PlaceSuggestion(
                    label = initial.destination,
                    latitude = initial.destinationLat,
                    longitude = initial.destinationLon,
                )
            } else {
                null
            },
        )
    }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    val locationsValid =
        (originText.isBlank() || originSelection != null) &&
            (destinationText.isBlank() || destinationSelection != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új túra" else "Túra szerkesztése") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        "Minden mező opcionális. Helyet csak a találati listából lehet kiválasztani.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Túra neve") },
                    )
                }
                item {
                    PlaceAutocompleteField(
                        label = "Honnan",
                        text = originText,
                        selected = originSelection,
                        onTextChange = { originText = it },
                        onSelected = { originSelection = it },
                    )
                }
                item {
                    PlaceAutocompleteField(
                        label = "Hova",
                        text = destinationText,
                        selected = destinationSelection,
                        onTextChange = { destinationText = it },
                        onSelected = { destinationSelection = it },
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Megjegyzés") },
                        minLines = 2,
                        maxLines = 4,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = locationsValid,
                onClick = {
                    onSave(
                        (initial ?: TourEntity()).copy(
                            title = title.trim(),
                            origin = originSelection?.label.orEmpty(),
                            destination = destinationSelection?.label.orEmpty(),
                            distanceKm = null,
                            fuelConsumptionL100Km = null,
                            fuelPricePerLiter = null,
                            notes = notes.trim(),
                            updatedAt = System.currentTimeMillis(),
                            originLat = originSelection?.latitude,
                            originLon = originSelection?.longitude,
                            destinationLat = destinationSelection?.latitude,
                            destinationLon = destinationSelection?.longitude,
                        ),
                    )
                },
            ) { Text("Mentés") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Mégse") }
        },
    )
}

@Composable
private fun PlaceEditorDialog(
    kind: String,
    initial: TourPlaceEntity?,
    onDismiss: () -> Unit,
    onSave: (TourPlaceEntity) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var addressText by remember(initial) { mutableStateOf(initial?.address.orEmpty()) }
    var placeSelection by remember(initial) {
        mutableStateOf(
            if (initial?.latitude != null && initial.longitude != null) {
                PlaceSuggestion(
                    label = initial.address,
                    latitude = initial.latitude,
                    longitude = initial.longitude,
                )
            } else {
                null
            },
        )
    }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    val heading = when (kind) {
        KIND_ACCOMMODATION -> "Szállás"
        KIND_PROGRAM -> "Program"
        else -> "Megálló"
    }

    val locationValid = addressText.isBlank() || placeSelection != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új $heading" else "$heading szerkesztése") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        "Minden mező opcionális. A helyet a találatok közül válaszd ki.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Név") },
                    )
                }
                item {
                    PlaceAutocompleteField(
                        label = "Hely / cím",
                        text = addressText,
                        selected = placeSelection,
                        onTextChange = { addressText = it },
                        onSelected = { placeSelection = it },
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Megjegyzés") },
                        minLines = 2,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = locationValid,
                onClick = {
                    onSave(
                        (initial ?: TourPlaceEntity(tourId = 0, kind = kind)).copy(
                            kind = kind,
                            name = name.trim(),
                            address = placeSelection?.label.orEmpty(),
                            notes = notes.trim(),
                            latitude = placeSelection?.latitude,
                            longitude = placeSelection?.longitude,
                        ),
                    )
                },
            ) { Text("Mentés") }
        },
        dismissButton = {
            Row {
                onDelete?.let {
                    TextButton(onClick = it) { Text("Törlés") }
                }
                TextButton(onClick = onDismiss) { Text("Mégse") }
            }
        },
    )
}

@Composable
private fun CompanionDialog(
    initial: TourCompanionEntity?,
    onDismiss: () -> Unit,
    onSave: (TourCompanionEntity) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új utastárs" else "Utastárs szerkesztése") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Minden mező opcionális.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Név") },
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Megjegyzés") },
                    minLines = 2,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: TourCompanionEntity(tourId = 0)).copy(
                            name = name.trim(),
                            notes = notes.trim(),
                        ),
                    )
                },
            ) { Text("Mentés") }
        },
        dismissButton = {
            Row {
                onDelete?.let {
                    TextButton(onClick = it) { Text("Törlés") }
                }
                TextButton(onClick = onDismiss) { Text("Mégse") }
            }
        },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    SpecMetric(label = label, value = value)
}

private fun buildRoutePoints(
    tour: TourEntity,
    places: List<TourPlaceEntity>,
): List<RoutePoint> = buildList {
    if (tour.originLat != null && tour.originLon != null) {
        add(RoutePoint(tour.originLat, tour.originLon))
    }

    places
        .sortedWith(compareBy<TourPlaceEntity> { it.orderIndex }.thenBy { it.id })
        .forEach { place ->
            if (place.latitude != null && place.longitude != null) {
                add(RoutePoint(place.latitude, place.longitude))
            }
        }

    if (tour.destinationLat != null && tour.destinationLon != null) {
        add(RoutePoint(tour.destinationLat, tour.destinationLon))
    }
}

private fun buildMapMarkers(
    tour: TourEntity,
    places: List<TourPlaceEntity>,
): List<TourMapMarker> = buildList {
    if (tour.originLat != null && tour.originLon != null) {
        add(
            TourMapMarker(
                label = "Indulás: ${tour.origin}",
                latitude = tour.originLat,
                longitude = tour.originLon,
            ),
        )
    }

    places
        .sortedWith(compareBy<TourPlaceEntity> { it.orderIndex }.thenBy { it.id })
        .forEach { place ->
            if (place.latitude != null && place.longitude != null) {
                val fallback = place.address.ifBlank { "Hely" }
                val label = when (place.kind) {
                    KIND_ACCOMMODATION -> "Szállás: ${place.name.ifBlank { fallback }}"
                    KIND_PROGRAM -> "Program: ${place.name.ifBlank { fallback }}"
                    else -> "Megálló: ${place.name.ifBlank { fallback }}"
                }
                add(
                    TourMapMarker(
                        label = label,
                        latitude = place.latitude,
                        longitude = place.longitude,
                    ),
                )
            }
        }

    if (tour.destinationLat != null && tour.destinationLon != null) {
        add(
            TourMapMarker(
                label = "Cél: ${tour.destination}",
                latitude = tour.destinationLat,
                longitude = tour.destinationLon,
            ),
        )
    }
}

private suspend fun routeForTour(
    tour: TourEntity,
    places: List<TourPlaceEntity>,
): RouteResult? = TourRoutingClient.route(buildRoutePoints(tour, places))

private fun calculateFuelLiters(
    distanceKm: Double?,
    consumption: Double?,
): Double? {
    val distance = distanceKm ?: return null
    val litersPer100 = consumption ?: return null
    return distance / 100.0 * litersPer100
}

private fun calculateFuelCost(
    distanceKm: Double?,
    consumption: Double?,
    fuelPrice: Double?,
): Double? {
    val liters = calculateFuelLiters(distanceKm, consumption) ?: return null
    val price = fuelPrice ?: return null
    return liters * price
}

private fun displayCity(label: String): String {
    if (label.isBlank()) return "Nincs megadva"

    val parts = label
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (parts.isEmpty()) return label.trim()
    if (parts.size == 1) return parts.first()

    val secondLooksLikePostalCode = parts.getOrNull(1)
        ?.let { part ->
            part.any(Char::isDigit) &&
                part.length <= 10 &&
                part.none { it == '/' }
        } == true

    return when {
        secondLooksLikePostalCode && parts.size >= 3 -> parts[2]
        parts.first().any(Char::isDigit) && parts.size >= 2 -> parts[1]
        else -> parts.first()
    }
}

private fun formatKm(value: Double): String = formatNumber(value, 1) + " km"
private fun formatLiters(value: Double): String = formatNumber(value, 1) + " l"
private fun formatConsumption(value: Double): String =
    formatNumber(value, 1) + " l / 100 km"

private fun formatForint(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("hu", "HU"))
    formatter.maximumFractionDigits = 0
    return formatter.format(value) + " Ft"
}

private fun formatNumber(value: Double, digits: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("hu", "HU"))
    formatter.maximumFractionDigits = digits
    return formatter.format(value)
}
