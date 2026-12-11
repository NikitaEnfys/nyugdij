package com.nikitaenfys.nyugdij.ui.intro

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class IntroStep(
    val eyebrow: String,
    val title: String,
    val body: String,
    val icon: ImageVector,
)

private val introSteps = listOf(
    IntroStep(
        eyebrow = "EGY ÚJ FEJEZET",
        title = "A tervek most kezdődnek.",
        body = "Egy helyen lesznek az emlékek, a túrák, a projektek és a nyugdíjig hátralévő idő.",
        icon = Icons.Rounded.Timer,
    ),
    IntroStep(
        eyebrow = "EMLÉKEK",
        title = "Minden nap egy másik kép.",
        body = "A családi fotók már az alkalmazásban vannak. Internet sem kell hozzájuk.",
        icon = Icons.Rounded.PhotoLibrary,
    ),
    IntroStep(
        eyebrow = "PROJEKTEK",
        title = "Az MZ már vár.",
        body = "Az MZ ETZ 250 felújítása induló projektként bent van, és minden részlete szerkeszthető.",
        icon = Icons.Rounded.Construction,
    ),
    IntroStep(
        eyebrow = "TÚRÁK",
        title = "Sándorfalvától Sopronig.",
        body = "Az első motoros túraterv is készen áll. Megállókkal, programokkal és útvonallal bővíthető.",
        icon = Icons.Rounded.TwoWheeler,
    ),
    IntroStep(
        eyebrow = "INDULHATUNK",
        title = "Ez már a te alkalmazásod.",
        body = "Nyomj még egyet, és kinyílik a kezdőlap.",
        icon = Icons.Rounded.Checklist,
    ),
)

@Composable
fun FirstRunIntro(
    onFinished: () -> Unit,
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    var leaving by remember { mutableStateOf(false) }
    val step = introSteps[stepIndex]
    val infiniteTransition = rememberInfiniteTransition(label = "intro-pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "intro-target-pulse",
    )

    val introAlpha by animateFloatAsState(
        targetValue = if (leaving) 0f else 1f,
        animationSpec = tween(420),
        label = "intro-exit-alpha",
    )
    val introScale by animateFloatAsState(
        targetValue = if (leaving) 1.08f else 1f,
        animationSpec = tween(420),
        label = "intro-exit-scale",
    )

    LaunchedEffect(leaving) {
        if (leaving) {
            delay(430L)
            onFinished()
        }
    }

    val targetAlignment = when (stepIndex) {
        0 -> Alignment.BottomCenter
        1 -> Alignment.CenterEnd
        2 -> Alignment.BottomStart
        3 -> Alignment.CenterStart
        else -> Alignment.BottomCenter
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .graphicsLayer {
                alpha = introAlpha
                scaleX = introScale
                scaleY = introScale
            }
            .padding(horizontal = 26.dp, vertical = 22.dp),
    ) {
        IntroTechnicalBackdrop()

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            introSteps.indices.forEach { index ->
                Surface(
                    modifier = Modifier.size(if (index == stepIndex) 9.dp else 7.dp),
                    shape = CircleShape,
                    color = if (index == stepIndex) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                    },
                ) {}
            }
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.align(Alignment.Center),
            transitionSpec = {
                fadeIn(tween(420)) togetherWith fadeOut(tween(260))
            },
            label = "intro-step",
        ) { current ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.size((116 * pulse).dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    shadowElevation = 12.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = current.icon,
                            contentDescription = null,
                            modifier = Modifier.size(58.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                Spacer(Modifier.height(34.dp))

                Text(
                    current.eyebrow,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    current.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    current.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(targetAlignment)
                .padding(14.dp)
                .clickable(enabled = !leaving) {
                    if (stepIndex == introSteps.lastIndex) {
                        leaving = true
                    } else {
                        stepIndex += 1
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size((58 * pulse).dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 10.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        if (stepIndex == introSteps.lastIndex) "✓" else "→",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(
                if (stepIndex == introSteps.lastIndex) {
                    "Nyisd ki"
                } else {
                    "Érints ide"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun IntroTechnicalBackdrop() {
    val bronze = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
    val faint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 34.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = faint,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            y += step
        }

        drawCircle(
            color = bronze,
            radius = size.minDimension * 0.34f,
            center = Offset(size.width * 0.82f, size.height * 0.18f),
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = bronze,
            radius = size.minDimension * 0.18f,
            center = Offset(size.width * 0.82f, size.height * 0.18f),
            style = Stroke(width = 1.dp.toPx()),
        )
        drawLine(
            color = bronze,
            start = Offset(size.width * 0.08f, size.height * 0.82f),
            end = Offset(size.width * 0.92f, size.height * 0.68f),
            strokeWidth = 1.dp.toPx(),
        )
    }
}
