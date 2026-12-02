package com.nikitaenfys.nyugdij.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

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
    val bronze = MaterialTheme.colorScheme.primary
    val background = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val edge = 12.dp.toPx()
            val fine = 1.dp.toPx()
            val medium = 1.5.dp.toPx()
            val accent = bronze.copy(alpha = 0.30f)
            val faint = bronze.copy(alpha = 0.14f)
            val strong = bronze.copy(alpha = 0.46f)

            // Technical frame, deliberately inset so it always fits the device.
            val cut = 22.dp.toPx()
            val frame = Path().apply {
                moveTo(edge + cut, edge)
                lineTo(w - edge - cut, edge)
                lineTo(w - edge, edge + cut)
                lineTo(w - edge, h - edge - cut)
                lineTo(w - edge - cut, h - edge)
                lineTo(edge + cut, h - edge)
                lineTo(edge, h - edge - cut)
                lineTo(edge, edge + cut)
                close()
            }
            drawPath(frame, strong, style = Stroke(width = medium))

            // Corner bolts.
            listOf(
                Offset(edge + 8.dp.toPx(), edge + 8.dp.toPx()),
                Offset(w - edge - 8.dp.toPx(), edge + 8.dp.toPx()),
                Offset(edge + 8.dp.toPx(), h - edge - 8.dp.toPx()),
                Offset(w - edge - 8.dp.toPx(), h - edge - 8.dp.toPx()),
            ).forEach { p ->
                drawCircle(strong, 3.dp.toPx(), p, style = Stroke(fine))
                drawLine(
                    strong,
                    p + Offset(-2.dp.toPx(), -2.dp.toPx()),
                    p + Offset(2.dp.toPx(), 2.dp.toPx()),
                    fine,
                )
            }

            // Blueprint rulers.
            var y = h * 0.32f
            while (y < h * 0.72f) {
                val long = ((y / 18.dp.toPx()).toInt() % 3 == 0)
                drawLine(
                    accent,
                    Offset(edge, y),
                    Offset(edge + if (long) 20.dp.toPx() else 11.dp.toPx(), y),
                    fine,
                )
                y += 14.dp.toPx()
            }

            // Crosshairs distributed around the empty content zone.
            listOf(
                Offset(w * 0.78f, h * 0.15f),
                Offset(w * 0.18f, h * 0.27f),
                Offset(w * 0.82f, h * 0.58f),
                Offset(w * 0.20f, h * 0.80f),
            ).forEach { p ->
                drawLine(faint, p - Offset(16.dp.toPx(), 0f), p + Offset(16.dp.toPx(), 0f), fine)
                drawLine(faint, p - Offset(0f, 16.dp.toPx()), p + Offset(0f, 16.dp.toPx()), fine)
                drawCircle(faint, 10.dp.toPx(), p, style = Stroke(fine))
            }

            // Gauge cluster.
            val gaugeCenter = Offset(w * 0.73f, h * 0.095f)
            val gaugeR = minOf(w, h) * 0.075f
            drawCircle(accent, gaugeR, gaugeCenter, style = Stroke(medium))
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30.0) - 90.0)
                val inner = gaugeR * 0.78f
                val outer = gaugeR * 0.92f
                drawLine(
                    accent,
                    Offset(
                        gaugeCenter.x + kotlin.math.cos(angle).toFloat() * inner,
                        gaugeCenter.y + kotlin.math.sin(angle).toFloat() * inner,
                    ),
                    Offset(
                        gaugeCenter.x + kotlin.math.cos(angle).toFloat() * outer,
                        gaugeCenter.y + kotlin.math.sin(angle).toFloat() * outer,
                    ),
                    fine,
                )
            }
            drawLine(
                strong,
                gaugeCenter,
                Offset(gaugeCenter.x + gaugeR * 0.55f, gaugeCenter.y - gaugeR * 0.35f),
                medium,
                StrokeCap.Round,
            )
            drawCircle(strong, 3.dp.toPx(), gaugeCenter)

            // Angular Cane Corso head motif: intentionally schematic, not raster art.
            val dog = Path().apply {
                moveTo(w * 0.07f, h * 0.055f)
                lineTo(w * 0.10f, h * 0.015f) // left ear
                lineTo(w * 0.14f, h * 0.060f)
                lineTo(w * 0.20f, h * 0.020f) // right ear
                lineTo(w * 0.23f, h * 0.090f)
                lineTo(w * 0.31f, h * 0.125f) // muzzle top
                lineTo(w * 0.27f, h * 0.155f)
                lineTo(w * 0.21f, h * 0.150f)
                lineTo(w * 0.18f, h * 0.205f)
                lineTo(w * 0.11f, h * 0.170f)
                lineTo(w * 0.075f, h * 0.115f)
                close()
            }
            drawPath(dog, accent, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(strong, 2.3.dp.toPx(), Offset(w * 0.205f, h * 0.100f))
            drawLine(
                accent,
                Offset(w * 0.22f, h * 0.125f),
                Offset(w * 0.285f, h * 0.135f),
                medium,
            )

            // Gears / mechanical arcs near corners.
            drawCircle(faint, 46.dp.toPx(), Offset(w * 0.04f, h * 0.86f), style = Stroke(5.dp.toPx()))
            drawCircle(faint, 30.dp.toPx(), Offset(w * 0.04f, h * 0.86f), style = Stroke(fine))
            drawCircle(faint, 42.dp.toPx(), Offset(w * 0.97f, h * 0.04f), style = Stroke(5.dp.toPx()))
            drawCircle(faint, 27.dp.toPx(), Offset(w * 0.97f, h * 0.04f), style = Stroke(fine))

            // Piston / workshop detail on general screens.
            if (style == MechanicalBackgroundStyle.GENERAL) {
                val px = w * 0.10f
                val py = h * 0.43f
                drawRect(
                    accent,
                    topLeft = Offset(px - 13.dp.toPx(), py - 22.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(26.dp.toPx(), 18.dp.toPx()),
                    style = Stroke(medium),
                )
                drawLine(
                    accent,
                    Offset(px, py - 4.dp.toPx()),
                    Offset(px, py + 34.dp.toPx()),
                    medium,
                )
                drawCircle(accent, 10.dp.toPx(), Offset(px, py + 43.dp.toPx()), style = Stroke(medium))
            }

            // Touring-specific mountain + route graphics.
            if (style == MechanicalBackgroundStyle.TOURS) {
                val mountains = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.60f, h * 0.105f)
                    lineTo(w * 0.67f, h * 0.14f)
                    lineTo(w * 0.75f, h * 0.085f)
                    lineTo(w * 0.88f, h * 0.16f)
                }
                drawPath(mountains, accent, style = Stroke(medium))

                val route = Path().apply {
                    moveTo(w * 0.91f, h * 0.28f)
                    cubicTo(
                        w * 0.82f, h * 0.36f,
                        w * 0.98f, h * 0.43f,
                        w * 0.88f, h * 0.52f,
                    )
                    cubicTo(
                        w * 0.80f, h * 0.60f,
                        w * 0.96f, h * 0.67f,
                        w * 0.88f, h * 0.76f,
                    )
                }
                drawPath(route, strong, style = Stroke(width = medium, cap = StrokeCap.Round))
                listOf(0.28f, 0.52f, 0.76f).forEach { fy ->
                    drawCircle(strong, 5.dp.toPx(), Offset(w * if (fy == 0.52f) 0.88f else 0.91f, h * fy), style = Stroke(medium))
                    drawCircle(strong, 2.dp.toPx(), Offset(w * if (fy == 0.52f) 0.88f else 0.91f, h * fy))
                }

                // Topographic contour accents.
                repeat(4) { i ->
                    drawArc(
                        faint,
                        startAngle = 195f,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = Offset(w * 0.74f - i * 6.dp.toPx(), h * 0.20f - i * 4.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(95.dp.toPx() + i * 12.dp.toPx(), 70.dp.toPx() + i * 9.dp.toPx()),
                        style = Stroke(fine),
                    )
                }
            }

            // Small calibration marks toward the bottom.
            val by = h * 0.90f
            drawLine(faint, Offset(w * 0.17f, by), Offset(w * 0.48f, by), fine)
            repeat(6) { i ->
                val x = w * 0.17f + i * w * 0.05f
                drawLine(faint, Offset(x, by - 4.dp.toPx()), Offset(x, by + 4.dp.toPx()), fine)
            }
        }

        // Vector motorcycle motif remains perfectly sharp at every density.
        Icon(
            imageVector = Icons.Rounded.TwoWheeler,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-22).dp, y = (-34).dp)
                .size(if (style == MechanicalBackgroundStyle.TOURS) 118.dp else 92.dp),
            tint = bronze.copy(alpha = if (style == MechanicalBackgroundStyle.TOURS) 0.24f else 0.16f),
        )

        content()
    }
}
