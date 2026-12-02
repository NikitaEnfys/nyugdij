package com.nikitaenfys.nyugdij.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
            val accent = bronze.copy(alpha = 0.34f)
            val faint = bronze.copy(alpha = 0.13f)
            val strong = bronze.copy(alpha = 0.56f)

            drawTechnicalFrame(edge, strong, medium)
            drawBlueprintMarks(edge, accent, faint, fine)
            drawGauge(
                center = Offset(w * 0.78f, h * 0.10f),
                radius = minOf(w, h) * 0.072f,
                accent = accent,
                strong = strong,
                fine = fine,
                medium = medium,
            )
            drawDetailedCaneCorso(
                origin = Offset(w * 0.035f, h * 0.022f),
                width = w * 0.30f,
                height = h * 0.20f,
                color = strong,
                detail = accent,
                faint = faint,
                fine = fine,
                medium = 2.dp.toPx(),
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
                scale = 0.85f,
            )

            if (style == MechanicalBackgroundStyle.GENERAL) {
                drawPistonAssembly(
                    center = Offset(w * 0.085f, h * 0.47f),
                    color = accent,
                    faint = faint,
                    fine = fine,
                    medium = medium,
                )
                drawDetailedCruiser(
                    origin = Offset(w * 0.55f, h * 0.79f),
                    width = w * 0.41f,
                    height = h * 0.13f,
                    color = bronze.copy(alpha = 0.24f),
                    detail = bronze.copy(alpha = 0.34f),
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
                drawDetailedCruiser(
                    origin = Offset(w * 0.43f, h * 0.76f),
                    width = w * 0.53f,
                    height = h * 0.17f,
                    color = bronze.copy(alpha = 0.29f),
                    detail = bronze.copy(alpha = 0.40f),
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

private fun DrawScope.drawDetailedCaneCorso(
    origin: Offset,
    width: Float,
    height: Float,
    color: Color,
    detail: Color,
    faint: Color,
    fine: Float,
    medium: Float,
) {
    fun p(x: Float, y: Float) = Offset(origin.x + width * x, origin.y + height * y)

    val head = Path().apply {
        moveTo(p(0.10f, 0.28f).x, p(0.10f, 0.28f).y)
        lineTo(p(0.17f, 0.02f).x, p(0.17f, 0.02f).y)
        lineTo(p(0.29f, 0.25f).x, p(0.29f, 0.25f).y)
        cubicTo(
            p(0.39f, 0.17f).x, p(0.39f, 0.17f).y,
            p(0.53f, 0.18f).x, p(0.53f, 0.18f).y,
            p(0.63f, 0.28f).x, p(0.63f, 0.28f).y,
        )
        lineTo(p(0.73f, 0.06f).x, p(0.73f, 0.06f).y)
        lineTo(p(0.80f, 0.36f).x, p(0.80f, 0.36f).y)
        cubicTo(
            p(0.86f, 0.42f).x, p(0.86f, 0.42f).y,
            p(0.92f, 0.50f).x, p(0.92f, 0.50f).y,
            p(0.98f, 0.58f).x, p(0.98f, 0.58f).y,
        )
        lineTo(p(0.91f, 0.67f).x, p(0.91f, 0.67f).y)
        lineTo(p(0.80f, 0.70f).x, p(0.80f, 0.70f).y)
        cubicTo(
            p(0.76f, 0.84f).x, p(0.76f, 0.84f).y,
            p(0.63f, 0.91f).x, p(0.63f, 0.91f).y,
            p(0.48f, 0.88f).x, p(0.48f, 0.88f).y,
        )
        lineTo(p(0.40f, 1.00f).x, p(0.40f, 1.00f).y)
        lineTo(p(0.22f, 0.91f).x, p(0.22f, 0.91f).y)
        lineTo(p(0.14f, 0.67f).x, p(0.14f, 0.67f).y)
        close()
    }
    drawPath(head, color, style = Stroke(width = medium, cap = StrokeCap.Round))

    // Brow and eyes.
    drawLine(detail, p(0.26f, 0.39f), p(0.40f, 0.35f), medium, StrokeCap.Round)
    drawLine(detail, p(0.58f, 0.35f), p(0.72f, 0.39f), medium, StrokeCap.Round)
    drawCircle(detail, 2.4.dp.toPx(), p(0.37f, 0.43f))
    drawCircle(detail, 2.4.dp.toPx(), p(0.62f, 0.43f))

    // Nose bridge, muzzle and jowls.
    drawLine(detail, p(0.50f, 0.36f), p(0.52f, 0.57f), fine)
    val muzzle = Path().apply {
        moveTo(p(0.36f, 0.58f).x, p(0.36f, 0.58f).y)
        cubicTo(
            p(0.42f, 0.53f).x, p(0.42f, 0.53f).y,
            p(0.61f, 0.53f).x, p(0.61f, 0.53f).y,
            p(0.69f, 0.59f).x, p(0.69f, 0.59f).y,
        )
        lineTo(p(0.65f, 0.67f).x, p(0.65f, 0.67f).y)
        cubicTo(
            p(0.57f, 0.72f).x, p(0.57f, 0.72f).y,
            p(0.45f, 0.72f).x, p(0.45f, 0.72f).y,
            p(0.37f, 0.66f).x, p(0.37f, 0.66f).y,
        )
        close()
    }
    drawPath(muzzle, detail, style = Stroke(fine))
    drawOval(
        color = detail,
        topLeft = p(0.45f, 0.53f),
        size = Size(width * 0.13f, height * 0.065f),
    )
    drawLine(detail, p(0.51f, 0.60f), p(0.51f, 0.68f), fine)
    drawLine(detail, p(0.43f, 0.70f), p(0.60f, 0.70f), fine)

    // Cheek / neck construction lines.
    drawLine(faint, p(0.18f, 0.53f), p(0.34f, 0.62f), fine)
    drawLine(faint, p(0.82f, 0.54f), p(0.69f, 0.63f), fine)
    drawLine(faint, p(0.27f, 0.85f), p(0.15f, 0.98f), fine)
    drawLine(faint, p(0.70f, 0.85f), p(0.84f, 0.98f), fine)
}

private fun DrawScope.drawDetailedCruiser(
    origin: Offset,
    width: Float,
    height: Float,
    color: Color,
    detail: Color,
    fine: Float,
    medium: Float,
) {
    fun p(x: Float, y: Float) = Offset(origin.x + width * x, origin.y + height * y)

    val rearWheel = p(0.18f, 0.72f)
    val frontWheel = p(0.83f, 0.72f)
    val wheelR = height * 0.24f

    listOf(rearWheel, frontWheel).forEach { center ->
        drawCircle(color, wheelR, center, style = Stroke(2.2.dp.toPx()))
        drawCircle(detail, wheelR * 0.78f, center, style = Stroke(fine))
        repeat(8) { i ->
            val a = Math.toRadians(i * 45.0)
            drawLine(
                detail,
                center,
                Offset(
                    center.x + kotlin.math.cos(a).toFloat() * wheelR * 0.70f,
                    center.y + kotlin.math.sin(a).toFloat() * wheelR * 0.70f,
                ),
                fine,
            )
        }
    }

    // Frame.
    drawLine(color, rearWheel, p(0.43f, 0.48f), medium)
    drawLine(color, p(0.43f, 0.48f), p(0.62f, 0.69f), medium)
    drawLine(color, p(0.62f, 0.69f), rearWheel, medium)
    drawLine(color, p(0.43f, 0.48f), p(0.59f, 0.42f), medium)
    drawLine(color, p(0.59f, 0.42f), p(0.70f, 0.64f), medium)

    // Front fork and handlebar.
    drawLine(color, p(0.69f, 0.30f), frontWheel, 2.dp.toPx())
    drawLine(detail, p(0.70f, 0.29f), p(0.76f, 0.18f), fine)
    drawLine(detail, p(0.75f, 0.18f), p(0.84f, 0.20f), fine)
    drawLine(detail, p(0.76f, 0.18f), p(0.71f, 0.12f), fine)

    // Fuel tank.
    val tank = Path().apply {
        moveTo(p(0.42f, 0.34f).x, p(0.42f, 0.34f).y)
        cubicTo(
            p(0.47f, 0.22f).x, p(0.47f, 0.22f).y,
            p(0.59f, 0.22f).x, p(0.59f, 0.22f).y,
            p(0.64f, 0.33f).x, p(0.64f, 0.33f).y,
        )
        lineTo(p(0.58f, 0.44f).x, p(0.58f, 0.44f).y)
        lineTo(p(0.45f, 0.43f).x, p(0.45f, 0.43f).y)
        close()
    }
    drawPath(tank, color, style = Stroke(2.dp.toPx()))

    // Seat and rear fender.
    val seat = Path().apply {
        moveTo(p(0.32f, 0.34f).x, p(0.32f, 0.34f).y)
        cubicTo(
            p(0.37f, 0.30f).x, p(0.37f, 0.30f).y,
            p(0.44f, 0.31f).x, p(0.44f, 0.31f).y,
            p(0.48f, 0.36f).x, p(0.48f, 0.36f).y,
        )
    }
    drawPath(seat, detail, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    drawArc(
        color = detail,
        startAngle = 195f,
        sweepAngle = 135f,
        useCenter = false,
        topLeft = Offset(rearWheel.x - wheelR * 1.18f, rearWheel.y - wheelR * 1.18f),
        size = Size(wheelR * 2.36f, wheelR * 2.36f),
        style = Stroke(medium),
    )

    // V-twin engine.
    val engineCenter = p(0.51f, 0.60f)
    drawCircle(detail, height * 0.10f, engineCenter, style = Stroke(fine))
    drawLine(detail, engineCenter, p(0.46f, 0.47f), 2.dp.toPx())
    drawLine(detail, engineCenter, p(0.57f, 0.47f), 2.dp.toPx())
    drawRect(
        detail,
        topLeft = p(0.43f, 0.43f),
        size = Size(width * 0.065f, height * 0.08f),
        style = Stroke(fine),
    )
    drawRect(
        detail,
        topLeft = p(0.55f, 0.43f),
        size = Size(width * 0.065f, height * 0.08f),
        style = Stroke(fine),
    )
    repeat(3) { i ->
        val yy = engineCenter.y + i * 4.dp.toPx()
        drawLine(
            detail.copy(alpha = 0.8f),
            Offset(engineCenter.x - 12.dp.toPx(), yy),
            Offset(engineCenter.x + 12.dp.toPx(), yy),
            fine,
        )
    }

    // Exhaust.
    val exhaust = Path().apply {
        moveTo(p(0.55f, 0.64f).x, p(0.55f, 0.64f).y)
        cubicTo(
            p(0.60f, 0.72f).x, p(0.60f, 0.72f).y,
            p(0.69f, 0.78f).x, p(0.69f, 0.78f).y,
            p(0.78f, 0.80f).x, p(0.78f, 0.80f).y,
        )
    }
    drawPath(exhaust, detail, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    drawLine(detail, p(0.61f, 0.68f), p(0.79f, 0.71f), medium, StrokeCap.Round)

    // Headlamp and small details.
    drawCircle(detail, height * 0.055f, p(0.72f, 0.29f), style = Stroke(fine))
    drawLine(detail, p(0.33f, 0.37f), p(0.25f, 0.47f), fine)
    drawLine(detail, p(0.25f, 0.47f), p(0.20f, 0.58f), fine)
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
    drawLine(color, Offset(center.x, center.y - 7.dp.toPx()), Offset(center.x, center.y + 35.dp.toPx()), medium)
    drawCircle(color, 11.dp.toPx(), Offset(center.x, center.y + 46.dp.toPx()), style = Stroke(medium))
    drawCircle(faint, 4.dp.toPx(), Offset(center.x, center.y + 46.dp.toPx()), style = Stroke(fine))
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
            topLeft = Offset(w * 0.70f - i * 7.dp.toPx(), h * 0.20f - i * 4.dp.toPx()),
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
        drawLine(color, Offset(x, y - 4.dp.toPx()), Offset(x, y + 4.dp.toPx()), fine)
    }
}
