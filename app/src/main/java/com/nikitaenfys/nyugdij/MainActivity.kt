package com.nikitaenfys.nyugdij

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nikitaenfys.nyugdij.data.AppDatabase
import com.nikitaenfys.nyugdij.data.AppPreferences
import com.nikitaenfys.nyugdij.data.InitialContentSeeder
import com.nikitaenfys.nyugdij.ui.bucket.BucketListScreen
import com.nikitaenfys.nyugdij.ui.components.AnimatedNumber
import com.nikitaenfys.nyugdij.ui.components.AnimatedTextNumber
import com.nikitaenfys.nyugdij.ui.components.ExpandableCard
import com.nikitaenfys.nyugdij.ui.components.ThemedBackground
import com.nikitaenfys.nyugdij.ui.components.BlueprintDivider
import com.nikitaenfys.nyugdij.ui.components.MechanicalBadge
import com.nikitaenfys.nyugdij.ui.components.MechanicalBackgroundStyle
import com.nikitaenfys.nyugdij.ui.components.MechanicalSectionHeader
import com.nikitaenfys.nyugdij.ui.components.MechanicalPanel
import com.nikitaenfys.nyugdij.ui.projects.ProjectsScreen
import com.nikitaenfys.nyugdij.ui.photos.OfflinePhotoImage
import com.nikitaenfys.nyugdij.ui.photos.OfflinePhotoLibrary
import com.nikitaenfys.nyugdij.ui.photos.PhotosScreen
import com.nikitaenfys.nyugdij.ui.photos.PhotoViewerDialog
import com.nikitaenfys.nyugdij.ui.intro.FirstRunIntro
import com.nikitaenfys.nyugdij.ui.theme.NyugdijTheme
import com.nikitaenfys.nyugdij.ui.tours.ToursScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            NyugdijTheme {
                RetirementApp()
            }
        }
    }
}

private enum class MainTab(
    val label: String,
    val navLabel: String,
    val icon: ImageVector,
) {
    HOME("Kezdőlap", "Kezdőlap", Icons.Rounded.Home),
    TOURS("Túrák", "Túrák", Icons.Rounded.TwoWheeler),
    PROJECTS("Projektek", "Projektek", Icons.Rounded.Construction),
    PHOTOS("Képek", "Képek", Icons.Rounded.PhotoLibrary),
    BUCKET_LIST("Bakancslista", "Lista", Icons.Rounded.Checklist),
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

    val tourCount by database.tourDao()
        .observeTourCount()
        .collectAsState(initial = 0)
    val activeProjectCount by database.projectDao()
        .observeActiveProjectCount()
        .collectAsState(initial = 0)
    val completedBucketCount by database.bucketListDao()
        .observeCompletedCount()
        .collectAsState(initial = 0)

    val scope = rememberCoroutineScope()
    var introCompleted by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(database, preferences) {
        InitialContentSeeder.seedIfNeeded(
            database = database,
            preferences = preferences,
        )
        introCompleted = preferences.isIntroCompleted()
    }

    if (introCompleted == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        )
        return
    }

    if (introCompleted == false) {
        FirstRunIntro(
            onFinished = {
                introCompleted = true
                scope.launch {
                    preferences.markIntroCompleted()
                }
            },
        )
        return
    }

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var settingsOpen by remember { mutableStateOf(false) }
    var settingsTurn by remember { mutableIntStateOf(0) }
    var launchGiftDismissed by remember { mutableStateOf(false) }

    val settingsRotation by animateFloatAsState(
        targetValue = settingsTurn * 120f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 520f,
        ),
        label = "settings-gear-rotation",
    )

    val backgroundStyle = if (!settingsOpen && selectedTab == MainTab.TOURS) {
        MechanicalBackgroundStyle.TOURS
    } else {
        MechanicalBackgroundStyle.GENERAL
    }

    ThemedBackground(
        style = backgroundStyle,
    ) {
        Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f),
                    ),
                    shadowElevation = 6.dp,
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            settingsTurn += 1
                            settingsOpen = !settingsOpen
                        },
                    ) {
                        Icon(
                            imageVector = if (settingsOpen) Icons.Rounded.Home else Icons.Rounded.Settings,
                            contentDescription = if (settingsOpen) "Vissza" else "Beállítások",
                            modifier = Modifier.graphicsLayer {
                                rotationZ = if (settingsOpen) 0f else settingsRotation
                            },
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (!settingsOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.92f),
                        ),
                        shadowElevation = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 7.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = selectedTab == tab

                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected) 1.12f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = 0.74f,
                                        stiffness = 590f,
                                    ),
                                    label = "nav-icon-scale-${tab.name}",
                                )
                                val iconLift by animateFloatAsState(
                                    targetValue = if (selected) -2.5f else 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.8f,
                                        stiffness = 620f,
                                    ),
                                    label = "nav-icon-lift-${tab.name}",
                                )

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedTab = tab },
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.13f)
                                    } else {
                                        androidx.compose.ui.graphics.Color.Transparent
                                    },
                                    contentColor = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    border = if (selected) {
                                        BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.26f),
                                        )
                                    } else {
                                        null
                                    },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .height(3.dp)
                                                .fillMaxWidth(0.42f)
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else androidx.compose.ui.graphics.Color.Transparent,
                                                    RoundedCornerShape(99.dp),
                                                ),
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                    translationY = iconLift
                                                },
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            tab.navLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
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
            AnimatedContent(
                targetState = settingsOpen to selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "main-navigation",
            ) { (isSettings, tab) ->
                if (isSettings) {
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
                    when (tab) {
                        MainTab.HOME -> HomeScreen(
                            retirementDate = retirementDate,
                            tourCount = tourCount,
                            activeProjectCount = activeProjectCount,
                            completedBucketCount = completedBucketCount,
                            onOpenSettings = { settingsOpen = true },
                            showLaunchGift = !launchGiftDismissed,
                            onLaunchGiftDismissed = { launchGiftDismissed = true },
                        )

                        MainTab.TOURS -> ToursScreen(
                            dao = database.tourDao(),
                            defaultFuelConsumption = defaultFuelConsumption,
                            defaultFuelPrice = defaultFuelPrice,
                        )

                        MainTab.PROJECTS -> ProjectsScreen(database.projectDao())
                        MainTab.PHOTOS -> PhotosScreen()
                        MainTab.BUCKET_LIST -> BucketListScreen(database.bucketListDao())
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun HomeScreen(
    retirementDate: LocalDate?,
    tourCount: Int,
    activeProjectCount: Int,
    completedBucketCount: Int,
    onOpenSettings: () -> Unit,
    showLaunchGift: Boolean,
    onLaunchGiftDismissed: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            RetirementCountdownCard(
                retirementDate = retirementDate,
                onOpenSettings = onOpenSettings,
            )
        }

        item {
            DailyPhotoCard(
                showLaunchGift = showLaunchGift,
                onLaunchGiftDismissed = onLaunchGiftDismissed,
            )
        }

        item {
            MechanicalSectionHeader(
                title = "Ami már vár rád",
                subtitle = "Élő állapot a tervekről",
                icon = Icons.Rounded.Construction,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DashboardStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.TwoWheeler,
                    value = tourCount,
                    label = "Túrák",
                )
                DashboardStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Construction,
                    value = activeProjectCount,
                    label = "Projektek",
                )
                DashboardStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Checklist,
                    value = completedBucketCount,
                    label = "Teljesítve",
                )
            }
        }
    }
}

@Composable
private fun RetirementCountdownCard(
    retirementDate: LocalDate?,
    onOpenSettings: () -> Unit,
) {
    MechanicalPanel(
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (retirementDate == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.padding(14.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Mikor kezdődik a nyugdíj?",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Állítsd be a dátumot, és elindul a másodperc-pontos visszaszámlálás.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(18.dp))
                Button(onClick = onOpenSettings) {
                    Text("Dátum beállítása")
                }
            }
            return@MechanicalPanel
        }

        var secondsLeft by remember(retirementDate) { mutableLongStateOf(0L) }

        LaunchedEffect(retirementDate) {
            val target = retirementDate
                .atStartOfDay(java.time.ZoneId.systemDefault())

            while (true) {
                val now = ZonedDateTime.now()
                secondsLeft = Duration
                    .between(now, target)
                    .seconds
                    .coerceAtLeast(0)
                delay(1_000L)
            }
        }

        val days = (secondsLeft / 86_400L).toInt()
        val hours = ((secondsLeft % 86_400L) / 3_600L).toInt()
        val minutes = ((secondsLeft % 3_600L) / 60L).toInt()
        val seconds = (secondsLeft % 60L).toInt()
        val formatter = remember {
            DateTimeFormatter.ofPattern("yyyy. MMMM d.", Locale("hu", "HU"))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (secondsLeft == 0L) "Eljött a nap! 🎉" else "Már csak",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
            ) {
                AnimatedNumber(target = days)
                Spacer(Modifier.size(8.dp))
                Text(
                    "nap",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                CountdownUnit(hours, "óra")
                CountdownUnit(minutes, "perc")
                CountdownUnit(seconds, "mp")
            }

            Spacer(Modifier.height(18.dp))

            Text(
                retirementDate.format(formatter),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CountdownUnit(
    value: Int,
    label: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            AnimatedTextNumber(
                text = value.toString().padStart(2, '0'),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DailyPhotoCard(
    showLaunchGift: Boolean,
    onLaunchGiftDismissed: () -> Unit,
) {
    val context = LocalContext.current
    val photos = remember(context) {
        OfflinePhotoLibrary.photoPaths(context.applicationContext)
    }
    val todayPhoto = remember(photos, LocalDate.now()) {
        OfflinePhotoLibrary.dailyPhotoPath(photos)
    }
    var showViewer by remember { mutableStateOf(false) }

    val photo = todayPhoto
    if (showViewer && photo != null) {
        PhotoViewerDialog(
            photos = listOf(photo),
            initialIndex = 0,
            onDismiss = { showViewer = false },
        )
    }

    if (photo == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "A napi fotó itt jelenik meg",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(20.dp)),
        ) {
            OfflinePhotoImage(
                assetPath = photo,
                targetSizePx = 1500,
                contentScale = ContentScale.Crop,
                contentDescription = "A nap családi képe",
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showViewer = true },
            )

            if (showLaunchGift) {
                LaunchGiftOverlay(
                    modifier = Modifier.fillMaxSize(),
                    onDismissed = onLaunchGiftDismissed,
                )
            }
        }
    }
}

@Composable
private fun LaunchGiftOverlay(
    modifier: Modifier = Modifier,
    onDismissed: () -> Unit,
) {
    var falling by remember { mutableStateOf(false) }
    val currentOnDismissed by rememberUpdatedState(onDismissed)
    val giftPulseTransition = rememberInfiniteTransition(label = "gift-pulse")
    val giftPulse by giftPulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "gift-pulse-scale",
    )

    val fallOffset by animateFloatAsState(
        targetValue = if (falling) 1000f else 0f,
        animationSpec = tween(durationMillis = 720),
        label = "gift-fall",
    )
    val rotation by animateFloatAsState(
        targetValue = if (falling) 46f else 0f,
        animationSpec = tween(durationMillis = 720),
        label = "gift-rotation",
    )
    val giftAlpha by animateFloatAsState(
        targetValue = if (falling) 0f else 1f,
        animationSpec = tween(durationMillis = 620),
        label = "gift-alpha",
    )
    val overlayAlpha by animateFloatAsState(
        targetValue = if (falling) 0f else 0.98f,
        animationSpec = tween(durationMillis = 560),
        label = "gift-overlay-alpha",
    )

    LaunchedEffect(falling) {
        if (falling) {
            delay(740L)
            currentOnDismissed()
        }
    }

    Surface(
        modifier = modifier
            .clickable(enabled = !falling) { falling = true },
        color = MaterialTheme.colorScheme.background.copy(alpha = overlayAlpha),
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GiftPackageGraphic(
                    modifier = Modifier
                        .size(190.dp)
                        .graphicsLayer {
                            translationY = fallOffset
                            rotationZ = rotation
                            alpha = giftAlpha
                            scaleX = giftPulse
                            scaleY = giftPulse
                        },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Minden nap új kép",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.graphicsLayer {
                        translationY = fallOffset
                        alpha = giftAlpha
                    },
                )
            }
        }
    }
}

@Composable
private fun GiftPackageGraphic(
    modifier: Modifier = Modifier,
) {
    val bronze = MaterialTheme.colorScheme.primary
    val bronzeBright = MaterialTheme.colorScheme.tertiary
    val dark = MaterialTheme.colorScheme.background
    val ivory = MaterialTheme.colorScheme.onSurface

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val boxTop = h * 0.34f
        val boxBottom = h * 0.88f
        val left = w * 0.13f
        val right = w * 0.87f
        val ribbonW = w * 0.16f

        drawRoundRect(
            color = bronze.copy(alpha = 0.18f),
            topLeft = androidx.compose.ui.geometry.Offset(left, boxTop),
            size = androidx.compose.ui.geometry.Size(right - left, boxBottom - boxTop),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
        )
        drawRoundRect(
            color = bronze,
            topLeft = androidx.compose.ui.geometry.Offset(left, boxTop),
            size = androidx.compose.ui.geometry.Size(right - left, boxBottom - boxTop),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.2f),
        )

        drawRect(
            color = bronzeBright,
            topLeft = androidx.compose.ui.geometry.Offset(w / 2f - ribbonW / 2f, boxTop),
            size = androidx.compose.ui.geometry.Size(ribbonW, boxBottom - boxTop),
        )
        drawRect(
            color = bronzeBright,
            topLeft = androidx.compose.ui.geometry.Offset(left, h * 0.49f),
            size = androidx.compose.ui.geometry.Size(right - left, h * 0.12f),
        )

        drawLine(
            color = ivory.copy(alpha = 0.8f),
            start = androidx.compose.ui.geometry.Offset(left + 7f, boxTop + 8f),
            end = androidx.compose.ui.geometry.Offset(right - 7f, boxTop + 8f),
            strokeWidth = 1.5f,
        )

        val bowCenter = androidx.compose.ui.geometry.Offset(w / 2f, h * 0.29f)
        drawOval(
            color = bronze,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.08f),
            size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.28f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f),
        )
        drawOval(
            color = bronze,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.08f),
            size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.28f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f),
        )
        drawCircle(
            color = bronzeBright,
            radius = w * 0.07f,
            center = bowCenter,
        )
        drawLine(
            color = dark.copy(alpha = 0.55f),
            start = androidx.compose.ui.geometry.Offset(w / 2f, boxTop),
            end = androidx.compose.ui.geometry.Offset(w / 2f, boxBottom),
            strokeWidth = 2f,
        )
    }
}

@Composable
private fun DashboardStatCard(
    modifier: Modifier,
    icon: ImageVector,
    value: Int,
    label: String,
) {
    MechanicalPanel(
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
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
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ExpandableCard(
                title = "Visszaszámlálás",
                icon = Icons.Rounded.Home,
            ) {
                SettingRow(
                    title = "Nyugdíj dátuma",
                    value = retirementDate?.format(formatter) ?: "Nincs még beállítva",
                    onClick = openRetirementDatePicker,
                )
            }
        }

        item {
            ExpandableCard(
                title = "Motor és üzemanyag",
                icon = Icons.Rounded.LocalGasStation,
            ) {
                SettingRow(
                    title = "Alapértelmezett fogyasztás",
                    value = defaultFuelConsumption?.let {
                        formatDecimal(it) + " l / 100 km"
                    } ?: "Nincs beállítva",
                    onClick = { editingConsumption = true },
                )
                Spacer(Modifier.height(10.dp))
                SettingRow(
                    title = "Üzemanyagár",
                    value = defaultFuelPrice?.let {
                        formatDecimal(it) + " Ft / l"
                    } ?: "Nincs beállítva",
                    onClick = { editingFuelPrice = true },
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    value: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                value,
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
