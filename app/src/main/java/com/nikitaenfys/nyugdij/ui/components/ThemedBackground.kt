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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.R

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
            val accent = bronze.copy(alpha = 0.26f)
            val faint = bronze.copy(alpha = 0.10f)
            val strong = bronze.copy(alpha = 0.45f)

            drawTechnicalFrame(edge, strong, medium)
            drawBlueprintMarks(edge, accent, faint, fine)
            drawGauge(
                center = Offset(w * 0.79f, h * 0.11f),
                radius = minOf(w, h) * 0.068f,
                accent = accent,
                strong = strong,
                fine = fine,
                medium = medium,
            )
            drawGearCluster(
                center = Offset(w * 0.02f, h * 0.84f),
                color = faint,
                fine = fine,
            )
            drawGearCluster(
                center = Offset(w * 0.985f, h * 0.055f),
                color = faint,
                fine = fine,
                scale = 0.82f,
            )

            if (style == MechanicalBackgroundStyle.GENERAL) {
                drawPistonAssembly(
                    center = Offset(w * 0.085f, h * 0.48f),
                    color = accent,
                    faint = faint,
                    fine = fine,
                    medium = medium,
                )
            } else {
                drawTouringMotifs(
                    accent = accent,
                    faint = faint,
                    strong = strong,
                    fine = fine,
                    medium = medium,
                )
            }

            drawCalibrationStrip(
                y = h * 0.93f,
                startX = w * 0.15f,
                endX = w * 0.47f,
                color = faint,
                fine = fine,
            )
        }

        Icon(
            painter = painterResource(R.drawable.cane_corso_etched),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-22).dp, y = 8.dp)
                .size(width = 178.dp, height = 270.dp),
            tint = bronze.copy(alpha = 0.18f),
        )

        Icon(
            painter = painterResource(R.drawable.cruiser_etched),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 18.dp, y = (-34).dp)
                .size(
                    width = if (style == MechanicalBackgroundStyle.TOURS) 330.dp else 270.dp,
                    height = if (style == MechanicalBackgroundStyle.TOURS) 190.dp else 155.dp,
                ),
            tint = bronze.copy(alpha = if (style == MechanicalBackgroundStyle.TOURS) 0.22f else 0.14f),
        )

        content()
    }
}

private fun DrawScope.drawTechnicalFrame(
    edge: Float,
    color: Color,
    width: Float,
) {
    val cut = 22.dp.toPx()
    val frame = Path().apply {
        moveTo(edge + cut, edge)
        lineTo(size.width - edge - cut, edge)
        lineTo(size.width - edge, edge + cut)
        lineTo(size.width - edge, size.height - edge - cut)
        lineTo(size.width - edge - cut, size.height - edge)
        lineTo(edge + cut, size.height - edge)
        lineTo(edge, size.height - edge - cut)
        lineTo(edge, edge + cut)
        close()
    }
    drawPath(frame, color, style = Stroke(width = width))

    listOf(
        Offset(edge + 8.dp.toPx(), edge + 8.dp.toPx()),
        Offset(size.width - edge - 8.dp.toPx(), edge + 8.dp.toPx()),
        Offset(edge + 8.dp.toPx(), size.height - edge - 8.dp.toPx()),
        Offset(size.width - edge - 8.dp.toPx(), size.height - edge - 8.dp.toPx()),
    ).forEach { p ->
        drawCircle(color, 3.2.dp.toPx(), p, style = Stroke(1.dp.toPx()))
        drawLine(
            color,
            p + Offset(-2.dp.toPx(), -2.dp.toPx()),
            p + Offset(2.dp.toPx(), 2.dp.toPx()),
            1.dp.toPx(),
        )
    }
}

private fun DrawScope.drawBlueprintMarks(
    edge: Float,
    accent: Color,
    faint: Color,
    fine: Float,
) {
    var y = size.height * 0.31f
    while (y < size.height * 0.72f) {
        val major = ((y / 18.dp.toPx()).toInt() % 3 == 0)
        drawLine(
            accent,
            Offset(edge, y),
            Offset(edge + if (major) 22.dp.toPx() else 12.dp.toPx(), y),
            fine,
        )
        y += 14.dp.toPx()
    }

    listOf(
        Offset(size.width * 0.82f, size.height * 0.18f),
        Offset(size.width * 0.16f, size.height * 0.28f),
        Offset(size.width * 0.83f, size.height * 0.58f),
        Offset(size.width * 0.19f, size.height * 0.80f),
    ).forEach { p ->
        drawLine(faint, p - Offset(16.dp.toPx(), 0f), p + Offset(16.dp.toPx(), 0f), fine)
        drawLine(faint, p - Offset(0f, 16.dp.toPx()), p + Offset(0f, 16.dp.toPx()), fine)
        drawCircle(faint, 10.dp.toPx(), p, style = Stroke(fine))
    }
}

private fun DrawScope.drawGauge(
    center: Offset,
    radius: Float,
    accent: Color,
    strong: Color,
    fine: Float,
    medium: Float,
) {
    drawCircle(accent, radius, center, style = Stroke(medium))
    drawCircle(accent.copy(alpha = 0.55f), radius * 0.82f, center, style = Stroke(fine))
    for (i in 0 until 16) {
        val angle = Math.toRadians((i * 22.5) - 90.0)
        val inner = radius * if (i % 4 == 0) 0.66f else 0.73f
        val outer = radius * 0.91f
        drawLine(
            accent,
            Offset(
                center.x + kotlin.math.cos(angle).toFloat() * inner,
                center.y + kotlin.math.sin(angle).toFloat() * inner,
            ),
            Offset(
                center.x + kotlin.math.cos(angle).toFloat() * outer,
                center.y + kotlin.math.sin(angle).toFloat() * outer,
            ),
            if (i % 4 == 0) medium else fine,
        )
    }
    drawLine(
        strong,
        center,
        Offset(center.x + radius * 0.58f, center.y - radius * 0.30f),
        2.dp.toPx(),
        StrokeCap.Round,
    )
    drawCircle(strong, 3.5.dp.toPx(), center)
}

private fun DrawScope.drawGearCluster(
    center: Offset,
    color: Color,
    fine: Float,
    scale: Float = 1f,
) {
    val r1 = 44.dp.toPx() * scale
    val r2 = 28.dp.toPx() * scale
    drawCircle(color, r1, center, style = Stroke(4.dp.toPx()))
    drawCircle(color, r2, center, style = Stroke(fine))
    repeat(10) { i ->
        val a = Math.toRadians(i * 36.0)
        val inner = r1 * 0.78f
        val outer = r1 * 1.08f
        drawLine(
            color,
            Offset(
                center.x + kotlin.math.cos(a).toFloat() * inner,
                center.y + kotlin.math.sin(a).toFloat() * inner,
            ),
            Offset(
                center.x + kotlin.math.cos(a).toFloat() * outer,
                center.y + kotlin.math.sin(a).toFloat() * outer,
            ),
            3.dp.toPx(),
        )
    }
}

private fun DrawScope.drawPistonAssembly(
    center: Offset,
    color: Color,
    faint: Color,
    fine: Float,
    medium: Float,
) {
    drawRect(
        color,
        topLeft = Offset(center.x - 14.dp.toPx(), center.y - 28.dp.toPx()),
        size = Size(28.dp.toPx(), 21.dp.toPx()),
        style = Stroke(medium),
    )
    repeat(3) { i ->
        drawLine(
            faint,
            Offset(center.x - 14.dp.toPx(), center.y - 23.dp.toPx() + i * 5.dp.toPx()),
            Offset(center.x + 14.dp.toPx(), center.y - 23.dp.toPx() + i * 5.dp.toPx()),
            fine,
        )
    }
    drawLine(
        color,
        Offset(center.x, center.y - 7.dp.toPx()),
        Offset(center.x, center.y + 35.dp.toPx()),
        medium,
    )
    drawCircle(
        color,
        11.dp.toPx(),
        Offset(center.x, center.y + 46.dp.toPx()),
        style = Stroke(medium),
    )
    drawCircle(
        faint,
        4.dp.toPx(),
        Offset(center.x, center.y + 46.dp.toPx()),
        style = Stroke(fine),
    )
}

private fun DrawScope.drawTouringMotifs(
    accent: Color,
    faint: Color,
    strong: Color,
    fine: Float,
    medium: Float,
) {
    val w = size.width
    val h = size.height

    val mountains = Path().apply {
        moveTo(w * 0.48f, h * 0.17f)
        lineTo(w * 0.57f, h * 0.11f)
        lineTo(w * 0.64f, h * 0.145f)
        lineTo(w * 0.73f, h * 0.085f)
        lineTo(w * 0.87f, h * 0.17f)
    }
    drawPath(mountains, accent, style = Stroke(medium))

    val route = Path().apply {
        moveTo(w * 0.92f, h * 0.28f)
        cubicTo(
            w * 0.80f, h * 0.36f,
            w * 0.98f, h * 0.43f,
            w * 0.87f, h * 0.52f,
        )
        cubicTo(
            w * 0.79f, h * 0.60f,
            w * 0.97f, h * 0.67f,
            w * 0.88f, h * 0.76f,
        )
    }
    drawPath(route, strong, style = Stroke(width = medium, cap = StrokeCap.Round))

    listOf(
        Offset(w * 0.92f, h * 0.28f),
        Offset(w * 0.87f, h * 0.52f),
        Offset(w * 0.88f, h * 0.76f),
    ).forEach { p ->
        drawCircle(strong, 6.dp.toPx(), p, style = Stroke(medium))
        drawCircle(strong, 2.dp.toPx(), p)
    }

    repeat(5) { i ->
        drawArc(
            faint,
            startAngle = 195f,
            sweepAngle = 118f,
            useCenter = false,
            topLeft = Offset(
                w * 0.70f - i * 7.dp.toPx(),
                h * 0.20f - i * 4.dp.toPx(),
            ),
            size = Size(
                100.dp.toPx() + i * 14.dp.toPx(),
                74.dp.toPx() + i * 10.dp.toPx(),
            ),
            style = Stroke(fine),
        )
    }
}

private fun DrawScope.drawCalibrationStrip(
    y: Float,
    startX: Float,
    endX: Float,
    color: Color,
    fine: Float,
) {
    drawLine(color, Offset(startX, y), Offset(endX, y), fine)
    repeat(7) { i ->
        val x = startX + (endX - startX) * (i / 6f)
        drawLine(
            color,
            Offset(x, y - 4.dp.toPx()),
            Offset(x, y + 4.dp.toPx()),
            fine,
        )
    }
}
