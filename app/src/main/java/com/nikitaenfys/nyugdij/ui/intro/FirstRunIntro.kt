package com.nikitaenfys.nyugdij.ui.intro

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.hypot

private data class IntroStep(
    val eyebrow: String,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val holdMillis: Long? = null,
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
        holdMillis = 1_150L,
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
        holdMillis = 1_350L,
    ),
    IntroStep(
        eyebrow = "INDULHATUNK",
        title = "Ez már a te alkalmazásod.",
        body = "Tartsd nyomva még egyszer, és kinyílik a kezdőlap.",
        icon = Icons.Rounded.Checklist,
        holdMillis = 1_500L,
    ),
)

@Composable
fun FirstRunIntro(
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vibrator = remember(context) { context.introVibrator() }

    var stepIndex by remember { mutableIntStateOf(0) }
    var leaving by remember { mutableStateOf(false) }
    var interactionLocked by remember { mutableStateOf(false) }

    val step = introSteps[stepIndex]
    val revealProgress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "intro-pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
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

    fun completeCurrentStep() {
        if (stepIndex == introSteps.lastIndex) {
            leaving = true
        } else {
            stepIndex += 1
        }
    }

    fun playQuickRevealAndAdvance() {
        if (interactionLocked || leaving) return
        interactionLocked = true
        scope.launch {
            revealProgress.snapTo(0f)
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(360, easing = LinearEasing),
            )
            completeCurrentStep()
            revealProgress.snapTo(0f)
            interactionLocked = false
        }
    }

    CompositionLocalProvider(
        LocalContentColor provides MaterialTheme.colorScheme.onBackground,
    ) {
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
                },
        ) {
            IntroRadialReveal(
                progress = revealProgress.value,
                stepIndex = stepIndex,
            )
    
            Box(
                modifier = Modifier
                    .fillMaxSize()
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
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                        .pointerInput(stepIndex, leaving) {
                            detectTapGestures(
                                onTap = {
                                    if (step.holdMillis == null) {
                                        playQuickRevealAndAdvance()
                                    }
                                },
                                onPress = {
                                    val holdMillis = step.holdMillis ?: return@detectTapGestures
                                    if (interactionLocked || leaving) return@detectTapGestures
    
                                    interactionLocked = true
                                    revealProgress.snapTo(0f)
                                    vibrator.startIntroBuzz()
    
                                    val animationJob = scope.launch {
                                        revealProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(
                                                durationMillis = holdMillis.toInt(),
                                                easing = LinearEasing,
                                            ),
                                        )
                                    }
    
                                    val releasedBeforeTimeout = withTimeoutOrNull(holdMillis) {
                                        tryAwaitRelease()
                                    } != null
    
                                    vibrator.cancel()
                                    animationJob.cancel()
    
                                    if (releasedBeforeTimeout) {
                                        revealProgress.animateTo(
                                            targetValue = 0f,
                                            animationSpec = tween(180),
                                        )
                                        interactionLocked = false
                                    } else {
                                        revealProgress.snapTo(1f)
                                        completeCurrentStep()
                                        revealProgress.snapTo(0f)
                                        interactionLocked = false
                                    }
                                },
                            )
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
                                if (step.holdMillis != null) "●" else "→",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        when {
                            stepIndex == introSteps.lastIndex -> "Tartsd nyomva"
                            step.holdMillis != null -> "Tartsd nyomva"
                            else -> "Érints ide"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun IntroRadialReveal(
    progress: Float,
    stepIndex: Int,
) {
    val revealColor = when (stepIndex % 3) {
        0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
        1 -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
        else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val maxRadius = hypot(size.width / 2f, size.height / 2f)
        drawCircle(
            color = revealColor,
            radius = maxRadius * progress.coerceIn(0f, 1f),
            center = center,
        )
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

private fun Context.introVibrator(): Vibrator {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
}

private fun Vibrator.startIntroBuzz() {
    if (!hasVibrator()) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrate(
            VibrationEffect.createWaveform(
                longArrayOf(0L, 34L, 72L),
                intArrayOf(0, 85, 0),
                1,
            ),
        )
    } else {
        @Suppress("DEPRECATION")
        vibrate(longArrayOf(0L, 34L, 72L), 1)
    }
}
