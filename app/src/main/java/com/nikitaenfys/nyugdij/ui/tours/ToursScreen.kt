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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private const val KIND_STOP = "STOP"
private const val KIND_ACCOMMODATION = "ACCOMMODATION"
private const val KIND_PROGRAM = "PROGRAM"

private enum class TourPage {
    LIST,
    DETAIL,
    MAP,
}

@Composable
fun ToursScreen(dao: TourDao) {
    var selectedTourId by remember { mutableStateOf<Long?>(null) }
    var page by remember { mutableStateOf(TourPage.LIST) }

    when (page) {
        TourPage.LIST -> TourListScreen(
            dao = dao,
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
                    dao.insertTour(tour)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Motorostúrák",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Útvonalak, megállók, programok és költségek.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = { creating = true }) {
                    Text("+ Új")
                }
            }
        }

        if (tours.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("🏍️", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Még nincs túra",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Tervezd meg az első motoros utat. Egyetlen mező kitöltése sem kötelező.",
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
                TourListCard(
                    tour = tour,
                    onClick = { onOpenTour(tour.id) },
                )
            }
        }
    }
}

@Composable
private fun TourListCard(
    tour: TourEntity,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                tour.title.ifBlank { "Névtelen túra" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            val route = listOf(tour.origin, tour.destination)
                .filter { it.isNotBlank() }
                .joinToString(" → ")

            if (route.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(route)
            }

            val summary = buildList {
                tour.distanceKm?.let { add(formatKm(it)) }
                calculateFuelLiters(tour)?.let { add(formatLiters(it)) }
                calculateFuelCost(tour)?.let { add(formatForint(it)) }
            }

            if (summary.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    summary.joinToString(" • "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TourDetailScreen(
    dao: TourDao,
    tourId: Long,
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

    val current = tour
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Túra betöltése…")
        }
        return
    }

    if (editingTour) {
        TourEditorDialog(
            initial = current,
            onDismiss = { editingTour = false },
            onSave = {
                scope.launch {
                    dao.updateTour(it)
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
            TextButton(onClick = onBack) {
                Text("← Vissza a túrákhoz")
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        current.title.ifBlank { "Névtelen túra" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )

                    val route = listOf(current.origin, current.destination)
                        .filter { it.isNotBlank() }
                        .joinToString(" → ")
                    if (route.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(route)
                    }

                    current.distanceKm?.let {
                        Spacer(Modifier.height(10.dp))
                        InfoRow("Távolság", formatKm(it))
                    }
                    current.fuelConsumptionL100Km?.let {
                        InfoRow("Fogyasztás", formatConsumption(it))
                    }
                    current.fuelPricePerLiter?.let {
                        InfoRow("Benzinár", formatForint(it) + " / l")
                    }
                    calculateFuelLiters(current)?.let {
                        InfoRow("Becsült üzemanyag", formatLiters(it))
                    }
                    calculateFuelCost(current)?.let {
                        InfoRow("Becsült benzinköltség", formatForint(it))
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
                        Button(onClick = onOpenMap) {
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
            Card(modifier = Modifier.fillMaxWidth()) {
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
    Card(modifier = Modifier.fillMaxWidth()) {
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

    val current = tour
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Térkép betöltése…")
        }
        return
    }

    val locations = buildList {
        if (current.origin.isNotBlank()) {
            add(TourMapLocation("Indulás: ${current.origin}", current.origin))
        }
        places.sortedBy { it.orderIndex }.forEach { place ->
            val query = place.address.ifBlank { place.name }
            if (query.isNotBlank()) {
                add(
                    TourMapLocation(
                        label = when (place.kind) {
                            KIND_ACCOMMODATION -> "Szállás: ${place.name.ifBlank { query }}"
                            KIND_PROGRAM -> "Program: ${place.name.ifBlank { query }}"
                            else -> "Megálló: ${place.name.ifBlank { query }}"
                        },
                        query = query,
                    ),
                )
            }
        }
        if (current.destination.isNotBlank()) {
            add(TourMapLocation("Cél: ${current.destination}", current.destination))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("← Vissza")
            }
            Text(
                current.title.ifBlank { "Túratérkép" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        if (locations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Adj meg indulási/célhelyet vagy címet a megállóknál, hogy legyen mit megjeleníteni.",
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            TourMapView(
                locations = locations,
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
    var origin by remember(initial) { mutableStateOf(initial?.origin.orEmpty()) }
    var destination by remember(initial) { mutableStateOf(initial?.destination.orEmpty()) }
    var distance by remember(initial) { mutableStateOf(numberText(initial?.distanceKm)) }
    var consumption by remember(initial) {
        mutableStateOf(numberText(initial?.fuelConsumptionL100Km))
    }
    var fuelPrice by remember(initial) {
        mutableStateOf(numberText(initial?.fuelPricePerLiter))
    }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    val distanceNumber = parseNumber(distance)
    val consumptionNumber = parseNumber(consumption)
    val fuelPriceNumber = parseNumber(fuelPrice)

    val valid = (distance.isBlank() || distanceNumber != null) &&
        (consumption.isBlank() || consumptionNumber != null) &&
        (fuelPrice.isBlank() || fuelPriceNumber != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új túra" else "Túra szerkesztése") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        "Minden mező opcionális.",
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
                    OutlinedTextField(
                        value = origin,
                        onValueChange = { origin = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Honnan") },
                    )
                }
                item {
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { destination = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Hova") },
                    )
                }
                item {
                    NumberField(distance, { distance = it }, "Távolság (km)")
                }
                item {
                    NumberField(consumption, { consumption = it }, "Fogyasztás (l / 100 km)")
                }
                item {
                    NumberField(fuelPrice, { fuelPrice = it }, "Benzinár (Ft / l)")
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
                enabled = valid,
                onClick = {
                    onSave(
                        (initial ?: TourEntity()).copy(
                            title = title.trim(),
                            origin = origin.trim(),
                            destination = destination.trim(),
                            distanceKm = distanceNumber,
                            fuelConsumptionL100Km = consumptionNumber,
                            fuelPricePerLiter = fuelPriceNumber,
                            notes = notes.trim(),
                            updatedAt = System.currentTimeMillis(),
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
    var address by remember(initial) { mutableStateOf(initial?.address.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    val heading = when (kind) {
        KIND_ACCOMMODATION -> "Szállás"
        KIND_PROGRAM -> "Program"
        else -> "Megálló"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új $heading" else "$heading szerkesztése") },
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
                    value = address,
                    onValueChange = { address = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Hely / cím") },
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
                        (initial ?: TourPlaceEntity(tourId = 0, kind = kind)).copy(
                            kind = kind,
                            name = name.trim(),
                            address = address.trim(),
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
private fun NumberField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            onChange(input.filter { it.isDigit() || it == ',' || it == '.' })
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

private fun parseNumber(value: String): Double? =
    value.replace(',', '.').toDoubleOrNull()

private fun numberText(value: Double?): String =
    value?.let {
        if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
    }.orEmpty()

private fun calculateFuelLiters(tour: TourEntity): Double? {
    val distance = tour.distanceKm ?: return null
    val consumption = tour.fuelConsumptionL100Km ?: return null
    return distance / 100.0 * consumption
}

private fun calculateFuelCost(tour: TourEntity): Double? {
    val liters = calculateFuelLiters(tour) ?: return null
    val price = tour.fuelPricePerLiter ?: return null
    return liters * price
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
