package com.nikitaenfys.nyugdij.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.R
import kotlin.math.cos
import kotlin.math.sin

enum class MechanicalBackgroundStyle {
    GENERAL,
    TOURS,
}

@Composable
fun ThemedBackground(
    style: MechanicalBackgroundStyle,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val brass = MaterialTheme.colorScheme.primary
    val verdigris = MaterialTheme.colorScheme.secondary
    val copper = MaterialTheme.colorScheme.tertiary
    val background = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        background,
                        surface.copy(alpha = 0.96f),
                        background,
                    ),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val fine = 1.dp.toPx()

            // Fine coordinate grid
            val grid = 42.dp.toPx()
            var x = 0f
            while (x <= w) {
                drawLine(
                    color = verdigris.copy(alpha = 0.026f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = fine,
                )
                x += grid
            }
            var y = 0f
            while (y <= h) {
                drawLine(
                    color = brass.copy(alpha = 0.022f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = fine,
                )
                y += grid
            }

            // Precision instrument ring, top right
            val gaugeCenter = Offset(w * 0.84f, h * 0.13f)
            val gaugeRadius = minOf(w, h) * 0.105f
            drawCircle(
                color = brass.copy(alpha = 0.16f),
                radius = gaugeRadius,
                center = gaugeCenter,
                style = Stroke(width = 1.2.dp.toPx()),
            )
            drawCircle(
                color = verdigris.copy(alpha = 0.13f),
                radius = gaugeRadius * 0.73f,
                center = gaugeCenter,
                style = Stroke(width = fine),
            )
            repeat(16) { i ->
                val angle = Math.toRadians(i * 22.5)
                val inner = gaugeRadius * if (i % 4 == 0) 0.76f else 0.84f
                val outer = gaugeRadius * 0.95f
                drawLine(
                    color = if (i % 4 == 0) {
                        brass.copy(alpha = 0.24f)
                    } else {
                        brass.copy(alpha = 0.10f)
                    },
                    start = Offset(
                        gaugeCenter.x + cos(angle).toFloat() * inner,
                        gaugeCenter.y + sin(angle).toFloat() * inner,
                    ),
                    end = Offset(
                        gaugeCenter.x + cos(angle).toFloat() * outer,
                        gaugeCenter.y + sin(angle).toFloat() * outer,
                    ),
                    strokeWidth = if (i % 4 == 0) 1.5.dp.toPx() else fine,
                    cap = StrokeCap.Round,
                )
            }

            // Route / compass arc, lower left
            val routeCenter = Offset(w * 0.09f, h * 0.77f)
            val routeRadius = minOf(w, h) * 0.19f
            drawArc(
                color = verdigris.copy(alpha = 0.13f),
                startAngle = -70f,
                sweepAngle = 168f,
                useCenter = false,
                topLeft = Offset(routeCenter.x - routeRadius, routeCenter.y - routeRadius),
                size = androidx.compose.ui.geometry.Size(routeRadius * 2, routeRadius * 2),
                style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round),
            )
            drawCircle(
                color = copper.copy(alpha = 0.20f),
                radius = 4.dp.toPx(),
                center = Offset(routeCenter.x + routeRadius * 0.76f, routeCenter.y - routeRadius * 0.28f),
            )
            drawCircle(
                color = brass.copy(alpha = 0.22f),
                radius = 3.dp.toPx(),
                center = Offset(routeCenter.x - routeRadius * 0.13f, routeCenter.y + routeRadius * 0.62f),
            )

            // Instrument baseline
            val baseY = h * 0.91f
            drawLine(
                color = outlineVariant.copy(alpha = 0.25f),
                start = Offset(w * 0.18f, baseY),
                end = Offset(w * 0.82f, baseY),
                strokeWidth = fine,
            )
            repeat(11) { i ->
                val px = w * 0.18f + (w * 0.64f) * (i / 10f)
                drawLine(
                    color = if (i % 5 == 0) brass.copy(alpha = 0.26f) else verdigris.copy(alpha = 0.14f),
                    start = Offset(px, baseY - if (i % 5 == 0) 6.dp.toPx() else 3.dp.toPx()),
                    end = Offset(px, baseY + 3.dp.toPx()),
                    strokeWidth = fine,
                )
            }

            if (style == MechanicalBackgroundStyle.TOURS) {
                // Topographic route ribbons
                repeat(3) { band ->
                    val yy = h * (0.32f + band * 0.032f)
                    drawArc(
                        color = verdigris.copy(alpha = 0.06f + band * 0.012f),
                        startAngle = 8f,
                        sweepAngle = 118f,
                        useCenter = false,
                        topLeft = Offset(w * 0.26f - band * 8.dp.toPx(), yy),
                        size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.24f),
                        style = Stroke(width = fine),
                    )
                }
            }

            // Rivet marks
            listOf(
                Offset(18.dp.toPx(), 18.dp.toPx()),
                Offset(w - 18.dp.toPx(), 18.dp.toPx()),
                Offset(18.dp.toPx(), h - 18.dp.toPx()),
                Offset(w - 18.dp.toPx(), h - 18.dp.toPx()),
            ).forEachIndexed { index, p ->
                drawCircle(
                    color = if (index % 2 == 0) brass.copy(alpha = 0.20f) else copper.copy(alpha = 0.18f),
                    radius = 3.dp.toPx(),
                    center = p,
                    style = Stroke(width = fine),
                )
            }
        }

        Icon(
            painter = painterResource(R.drawable.cane_corso_etched),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-28).dp, y = 18.dp)
                .size(width = 168.dp, height = 254.dp),
            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.065f),
        )

        Icon(
            painter = painterResource(R.drawable.cruiser_etched),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 28.dp, y = (-42).dp)
                .size(
                    width = if (style == MechanicalBackgroundStyle.TOURS) 342.dp else 282.dp,
                    height = if (style == MechanicalBackgroundStyle.TOURS) 196.dp else 162.dp,
                ),
            tint = MaterialTheme.colorScheme.tertiary.copy(
                alpha = if (style == MechanicalBackgroundStyle.TOURS) 0.10f else 0.055f,
            ),
        )

        content()
    }
}
