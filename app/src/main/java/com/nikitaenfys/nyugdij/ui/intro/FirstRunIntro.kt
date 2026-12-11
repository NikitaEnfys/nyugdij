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
        eyebrow = "ENNYI ÉV EGYÜTT",
        title = "Egy család. Rengeteg történet.",
        body = "Évek teltek el, közben gyűltek a közös pillanatok, a nevetések és azok az emlékek, amikből tényleg egy élet áll össze.",
        icon = Icons.Rounded.PhotoLibrary,
    ),
    IntroStep(
        eyebrow = "MEGANNYI MOTOROZÁS",
        title = "Utak, amik nem csak kilométerek voltak.",
        body = "Kanyarok, túrák, váratlan kitérők és hosszú napok két keréken. Megannyi kaland, ami végül történetté vált.",
        icon = Icons.Rounded.TwoWheeler,
        holdMillis = 1_150L,
    ),
    IntroStep(
        eyebrow = "MOST MÁR TÉNYLEG SZÁMOLJUK",
        title = "2028. szeptember 2.",
        body = "Most először tényleg vissza tudunk számolni. Napról napra közelebb ahhoz az időhöz, amikor több hely marad arra, ami igazán számít.",
        icon = Icons.Rounded.Timer,
    ),
    IntroStep(
        eyebrow = "AMI MÉG ELŐTTED ÁLL",
        title = "Projektekből sem lesz hiány.",
        body = "Ott az MZ ETZ 250 felújítása, és jöhet mellé minden új ötlet, beszerzés, műhelymunka és terv, amit végre lesz idő rendesen végigvinni.",
        icon = Icons.Rounded.Construction,
        holdMillis = 1_350L,
    ),
    IntroStep(
        eyebrow = "A KÖVETKEZŐ KALANDOK",
        title = "Van mit megtervezni.",
        body = "Sándorfalvától Sopronig, aztán bármerre tovább. Túrák, megállók, programok és új közös történetek — most már egy helyen.",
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

    val iconMotion by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "intro-icon-motion",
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
                                    modifier = Modifier
                                        .size(58.dp)
                                        .graphicsLayer {
                                            when (current.icon) {
                                                Icons.Rounded.TwoWheeler -> {
                                                    translationX = iconMotion * 5f
                                                    rotationZ = iconMotion * 1.8f
                                                }
                                                Icons.Rounded.Construction -> {
                                                    rotationZ = iconMotion * 4f
                                                }
                                                Icons.Rounded.Timer -> {
                                                    scaleX = 1f + (iconMotion + 1f) * 0.015f
                                                    scaleY = 1f + (iconMotion + 1f) * 0.015f
                                                }
                                                else -> {
                                                    translationY = iconMotion * 3f
                                                }
                                            }
                                        },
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
    val brass = MaterialTheme.colorScheme.primary
    val verdigris = MaterialTheme.colorScheme.secondary
    val copper = MaterialTheme.colorScheme.tertiary
    val faint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.045f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val fine = 1.dp.toPx()

        val grid = 46.dp.toPx()
        var y = 0f
        while (y < h) {
            drawLine(
                color = faint,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = fine,
            )
            y += grid
        }

        val center = Offset(w * 0.78f, h * 0.18f)
        val radius = size.minDimension * 0.19f

        drawCircle(
            color = brass.copy(alpha = 0.14f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx()),
        )
        drawCircle(
            color = verdigris.copy(alpha = 0.12f),
            radius = radius * 0.67f,
            center = center,
            style = Stroke(width = fine),
        )

        repeat(12) { i ->
            val angle = Math.toRadians(i * 30.0)
            val inner = radius * 0.78f
            val outer = radius * 0.94f
            drawLine(
                color = if (i % 3 == 0) {
                    brass.copy(alpha = 0.22f)
                } else {
                    verdigris.copy(alpha = 0.12f)
                },
                start = Offset(
                    center.x + kotlin.math.cos(angle).toFloat() * inner,
                    center.y + kotlin.math.sin(angle).toFloat() * inner,
                ),
                end = Offset(
                    center.x + kotlin.math.cos(angle).toFloat() * outer,
                    center.y + kotlin.math.sin(angle).toFloat() * outer,
                ),
                strokeWidth = fine,
            )
        }

        drawArc(
            color = copper.copy(alpha = 0.11f),
            startAngle = 205f,
            sweepAngle = 112f,
            useCenter = false,
            topLeft = Offset(w * -0.08f, h * 0.63f),
            size = androidx.compose.ui.geometry.Size(w * 0.78f, w * 0.78f),
            style = Stroke(width = 1.4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )

        drawLine(
            color = verdigris.copy(alpha = 0.12f),
            start = Offset(w * 0.15f, h * 0.86f),
            end = Offset(w * 0.86f, h * 0.72f),
            strokeWidth = fine,
        )

        drawCircle(
            color = brass.copy(alpha = 0.24f),
            radius = 3.dp.toPx(),
            center = Offset(w * 0.31f, h * 0.825f),
        )
        drawCircle(
            color = copper.copy(alpha = 0.22f),
            radius = 3.dp.toPx(),
            center = Offset(w * 0.69f, h * 0.752f),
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
