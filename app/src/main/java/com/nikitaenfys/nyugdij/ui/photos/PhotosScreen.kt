package com.nikitaenfys.nyugdij.ui.photos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nikitaenfys.nyugdij.ui.components.MechanicalPanel
import kotlin.random.Random

@Composable
fun PhotosScreen() {
    val context = LocalContext.current
    val photos = remember(context) {
        OfflinePhotoLibrary.photoPaths(context.applicationContext)
    }

    var shuffleSeed by remember { mutableIntStateOf(1) }
    val shuffledPhotos = remember(photos, shuffleSeed) {
        photos.shuffled(Random(shuffleSeed))
    }

    var selectedPath by remember { mutableStateOf<String?>(null) }

    selectedPath?.let { current ->
        val index = shuffledPhotos.indexOf(current).coerceAtLeast(0)
        PhotoViewerDialog(
            photos = shuffledPhotos,
            initialIndex = index,
            onDismiss = { selectedPath = null },
        )
    }

    if (photos.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            MechanicalPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(52.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "A fotócsomag még nincs beépítve",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "A telepített végleges APK-ban a családi képek automatikusan itt jelennek meg.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "${photos.size} kép",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
            )
            FilledTonalButton(
                onClick = {
                    shuffleSeed = (shuffleSeed + 7919) xor System.nanoTime().hashCode()
                },
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(" Keverés")
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                bottom = 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = shuffledPhotos,
                key = { it },
            ) { assetPath ->
                OfflinePhotoImage(
                    assetPath = assetPath,
                    targetSizePx = 360,
                    contentDescription = "Családi fotó",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(174.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedPath = assetPath },
                )
            }
        }
    }
}

@Composable
fun PhotoViewerDialog(
    photos: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
) {
    var index by remember(initialIndex, photos) {
        mutableIntStateOf(initialIndex.coerceIn(0, photos.lastIndex.coerceAtLeast(0)))
    }
    var controlsVisible by remember { mutableStateOf(true) }
    var scale by remember(index) { mutableFloatStateOf(1f) }
    var offset by remember(index) { mutableStateOf(Offset.Zero) }

    if (photos.isEmpty()) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(index) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 5f)
                            scale = newScale
                            offset = if (newScale <= 1.01f) {
                                Offset.Zero
                            } else {
                                offset + pan
                            }
                        }
                    }
                    .clickable {
                        controlsVisible = !controlsVisible
                    },
            ) {
                OfflinePhotoImage(
                    assetPath = photos[index],
                    targetSizePx = 2200,
                    contentScale = ContentScale.Fit,
                    contentDescription = "Családi fotó nagyítva",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                )

                if (controlsVisible) {
                    FilledIconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 10.dp, end = 14.dp),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Bezárás")
                    }

                    if (photos.size > 1) {
                        FilledIconButton(
                            onClick = {
                                index = if (index == 0) photos.lastIndex else index - 1
                                controlsVisible = true
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(14.dp),
                        ) {
                            Icon(Icons.Rounded.ArrowBack, contentDescription = "Előző kép")
                        }

                        FilledIconButton(
                            onClick = {
                                index = if (index == photos.lastIndex) 0 else index + 1
                                controlsVisible = true
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(14.dp),
                        ) {
                            Icon(Icons.Rounded.ArrowForward, contentDescription = "Következő kép")
                        }
                    }

                    Text(
                        text = "${index + 1} / ${photos.size}",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(24.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
