package com.nikitaenfys.nyugdij

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nikitaenfys.nyugdij.data.AppDatabase
import com.nikitaenfys.nyugdij.data.AppPreferences
import com.nikitaenfys.nyugdij.ui.bucket.BucketListScreen
import com.nikitaenfys.nyugdij.ui.projects.ProjectsScreen
import com.nikitaenfys.nyugdij.ui.theme.NyugdijTheme
import com.nikitaenfys.nyugdij.ui.tours.ToursScreen
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NyugdijTheme {
                RetirementApp()
            }
        }
    }
}

private enum class MainTab(val label: String, val icon: String) {
    HOME("Kezdőlap", "🏠"),
    TOURS("Túrák", "🏍️"),
    PROJECTS("Projektek", "🛠️"),
    BUCKET_LIST("Bakancslista", "✅"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RetirementApp() {
    val context = LocalContext.current
    val preferences = remember(context) { AppPreferences(context.applicationContext) }
    val database = remember(context) { AppDatabase.getInstance(context.applicationContext) }
    val retirementDate by preferences.retirementDate.collectAsState(initial = null)
    val defaultFuelConsumption by preferences.defaultFuelConsumption.collectAsState(initial = null)
    val defaultFuelPrice by preferences.defaultFuelPrice.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var settingsOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (settingsOpen) "Beállítások" else selectedTab.label,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                actions = {
                    FilledTonalButton(
                        onClick = { settingsOpen = !settingsOpen },
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Text(if (settingsOpen) "Vissza" else "⚙️")
                    }
                },
            )
        },
        bottomBar = {
            if (!settingsOpen) {
                NavigationBar {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Text(tab.icon, fontSize = 20.sp) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (settingsOpen) {
                SettingsScreen(
                    retirementDate = retirementDate,
                    defaultFuelConsumption = defaultFuelConsumption,
                    defaultFuelPrice = defaultFuelPrice,
                    onRetirementDateChange = { date ->
                        scope.launch {
                            preferences.setRetirementDate(date)
                        }
                    },
                    onFuelConsumptionChange = { value ->
                        scope.launch {
                            preferences.setDefaultFuelConsumption(value)
                        }
                    },
                    onFuelPriceChange = { value ->
                        scope.launch {
                            preferences.setDefaultFuelPrice(value)
                        }
                    },
                )
            } else {
                when (selectedTab) {
                    MainTab.HOME -> HomeScreen(
                        retirementDate = retirementDate,
                        onOpenSettings = { settingsOpen = true },
                    )
                    MainTab.TOURS -> ToursScreen(
                        dao = database.tourDao(),
                        defaultFuelConsumption = defaultFuelConsumption,
                        defaultFuelPrice = defaultFuelPrice,
                    )
                    MainTab.PROJECTS -> ProjectsScreen(database.projectDao())
                    MainTab.BUCKET_LIST -> BucketListScreen(database.bucketListDao())
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    retirementDate: LocalDate?,
    onOpenSettings: () -> Unit,
) {
    val today = LocalDate.now()
    val formatter = remember {
        DateTimeFormatter.ofPattern("yyyy. MMMM d.", Locale("hu", "HU"))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            if (retirementDate == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("⏳", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Mikor kezdődik a nyugdíj?",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Állítsd be a dátumot, és innen indul a visszaszámlálás.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = onOpenSettings) {
                            Text("Dátum beállítása")
                        }
                    }
                }
            } else {
                val daysLeft = ChronoUnit.DAYS
                    .between(today, retirementDate)
                    .coerceAtLeast(0)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Már csak", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = daysLeft.toString(),
                            fontSize = 64.sp,
                            lineHeight = 68.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = if (daysLeft == 0L) "nap — eljött a nap! 🎉" else "nap a nyugdíjig",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            retirementDate.format(formatter),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }

        item { DailyPhotoCard() }

        item {
            Text(
                "Mi jöhet utána?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SmallStatCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "tervezett túra",
                )
                SmallStatCard(
                    modifier = Modifier.weight(1f),
                    value = "0",
                    label = "aktív projekt",
                )
            }
        }

        item {
            SmallStatCard(
                modifier = Modifier.fillMaxWidth(),
                value = "0",
                label = "bakancslistás álom teljesítve",
            )
        }
    }
}

@Composable
private fun DailyPhotoCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📷", fontSize = 56.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Ide kerül a mai válogatott kép",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                Text(
                    "A nap képe",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Minden nap egy másik, általad kiválasztott fotó fogadja majd.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun FeaturePlaceholder(
    emoji: String,
    title: String,
    description: String,
    button: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(emoji, fontSize = 72.sp)
        Spacer(Modifier.height(20.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = { }) {
            Text("+  $button")
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "A gomb a következő fejlesztési körben kap adattárolást.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsScreen(
    retirementDate: LocalDate?,
    defaultFuelConsumption: Double?,
    defaultFuelPrice: Double?,
    onRetirementDateChange: (LocalDate) -> Unit,
    onFuelConsumptionChange: (Double?) -> Unit,
    onFuelPriceChange: (Double?) -> Unit,
) {
    val context = LocalContext.current
    val formatter = remember {
        DateTimeFormatter.ofPattern("yyyy. MMMM d.", Locale("hu", "HU"))
    }
    var editingConsumption by remember { mutableStateOf(false) }
    var editingFuelPrice by remember { mutableStateOf(false) }

    if (editingConsumption) {
        NumberSettingDialog(
            title = "Alapértelmezett fogyasztás",
            suffix = "l / 100 km",
            initialValue = defaultFuelConsumption,
            onDismiss = { editingConsumption = false },
            onSave = {
                onFuelConsumptionChange(it)
                editingConsumption = false
            },
        )
    }

    if (editingFuelPrice) {
        NumberSettingDialog(
            title = "Üzemanyagár",
            suffix = "Ft / l",
            initialValue = defaultFuelPrice,
            onDismiss = { editingFuelPrice = false },
            onSave = {
                onFuelPriceChange(it)
                editingFuelPrice = false
            },
        )
    }

    val openRetirementDatePicker = {
        val initialDate = retirementDate ?: LocalDate.now().plusYears(1)
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                onRetirementDateChange(
                    LocalDate.of(year, month + 1, dayOfMonth),
                )
            },
            initialDate.year,
            initialDate.monthValue - 1,
            initialDate.dayOfMonth,
        ).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SettingCard(
                title = "Nyugdíj dátuma",
                value = retirementDate?.format(formatter) ?: "Nincs még beállítva",
                onClick = openRetirementDatePicker,
            )
        }
        item {
            SettingCard(
                "Alapértelmezett fogyasztás",
                defaultFuelConsumption?.let { formatDecimal(it) + " l / 100 km" }
                    ?: "Nincs beállítva",
                onClick = { editingConsumption = true },
            )
        }
        item {
            SettingCard(
                "Üzemanyagár",
                defaultFuelPrice?.let { formatDecimal(it) + " Ft / l" }
                    ?: "Nincs beállítva",
                onClick = { editingFuelPrice = true },
            )
        }
        item { SettingCard("Téma", "A telefon rendszerbeállítása szerint") }
        item {
            Text(
                "A nyugdíjdátum, a fogyasztás és a benzinár tartósan mentődik ezen a telefonon. A túrák mind ezeket a közös értékeket használják.",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingCard(
    title: String,
    value: String,
    onClick: (() -> Unit)? = null,
) {
    val modifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }

    Card(modifier = modifier) {
        Column(Modifier.padding(18.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NumberSettingDialog(
    title: String,
    suffix: String,
    initialValue: Double?,
    onDismiss: () -> Unit,
    onSave: (Double?) -> Unit,
) {
    var text by remember(initialValue) {
        mutableStateOf(
            initialValue?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString().replace('.', ',')
            }.orEmpty(),
        )
    }
    val parsed = text.replace(',', '.').toDoubleOrNull()
    val valid = text.isBlank() || parsed != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { value ->
                    text = value.filter { it.isDigit() || it == ',' || it == '.' }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(suffix) },
                supportingText = { Text("Hagyd üresen a beállítás törléséhez.") },
                isError = !valid,
                singleLine = true,
            )
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = { onSave(parsed) },
            ) {
                Text("Mentés")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Mégse")
            }
        },
    )
}

private fun formatDecimal(value: Double): String {
    val formatter = java.text.NumberFormat.getNumberInstance(Locale("hu", "HU"))
    formatter.maximumFractionDigits = 2
    return formatter.format(value)
}

@Composable
private fun SmallStatCard(
    modifier: Modifier,
    value: String,
    label: String,
) {
    Card(modifier = modifier) {
        Column(Modifier.padding(18.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
