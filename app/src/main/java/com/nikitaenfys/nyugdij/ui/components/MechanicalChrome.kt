package com.nikitaenfys.nyugdij.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val CutCornerShape = GenericShape { size, _ ->
    val cut = 18f
    moveTo(cut, 0f)
    lineTo(size.width - cut, 0f)
    lineTo(size.width, cut)
    lineTo(size.width, size.height - cut)
    lineTo(size.width - cut, size.height)
    lineTo(cut, size.height)
    lineTo(0f, size.height - cut)
    lineTo(0f, cut)
    close()
}

@Composable
fun MechanicalPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val body: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CutCornerShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                content = content,
            )
        }
    }

    Box(
        modifier = modifier
            .animateContentSize()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        body()
        MechanicalCornerOverlay()
    }
}

@Composable
private fun BoxScope.MechanicalCornerOverlay() {
    val line = MaterialTheme.colorScheme.primary.copy(alpha = 0.90f)
    Canvas(modifier = Modifier.matchParentSize()) {
        val s = 18.dp.toPx()
        val w = 1.2.dp.toPx()
        drawLine(line, Offset(s, 0f), Offset(size.width - s, 0f), w, StrokeCap.Square)
        drawLine(line, Offset(size.width, s), Offset(size.width, size.height - s), w, StrokeCap.Square)
        drawLine(line, Offset(size.width - s, size.height), Offset(s, size.height), w, StrokeCap.Square)
        drawLine(line, Offset(0f, size.height - s), Offset(0f, s), w, StrokeCap.Square)
        drawLine(line, Offset(0f, s), Offset(s, 0f), w, StrokeCap.Square)
        drawLine(line, Offset(size.width - s, 0f), Offset(size.width, s), w, StrokeCap.Square)
        drawLine(line, Offset(size.width, size.height - s), Offset(size.width - s, size.height), w, StrokeCap.Square)
        drawLine(line, Offset(s, size.height), Offset(0f, size.height - s), w, StrokeCap.Square)
    }
}

@Composable
fun MechanicalSectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CutCornerShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (icon != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = CutCornerShape,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                trailing?.invoke()
            }
            Spacer(Modifier.height(8.dp))
            BlueprintDivider()
        }
    }
}

@Composable
fun BlueprintDivider(
    modifier: Modifier = Modifier,
) {
    val line = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp),
    ) {
        val y = size.height / 2f
        drawLine(line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        val step = 18.dp.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(
                line,
                Offset(x, y - 3.dp.toPx()),
                Offset(x, y + 3.dp.toPx()),
                1.dp.toPx(),
            )
            x += step
        }
    }
}

@Composable
fun CompactListToolbar(
    summary: String,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    addLabel: String = "+ ÚJ",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = summary,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Button(onClick = onAdd) {
            Text(addLabel)
        }
    }
}

@Composable
fun MechanicalBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = CutCornerShape,
    ) {
        Text(
            text = text.uppercase(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SpecMetric(
    label: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun RouteStrip(
    origin: String,
    destination: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RouteNode()
            Text(
                origin.ifBlank { "Indulás nincs megadva" },
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        val routeColor = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .padding(start = 5.dp)
                .height(18.dp),
        ) {
            Canvas(modifier = Modifier.size(12.dp, 18.dp)) {
                drawLine(
                    color = routeColor,
                    start = Offset(size.width / 2f, 0f),
                    end = Offset(size.width / 2f, size.height),
                    strokeWidth = 1.2.dp.toPx(),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RouteNode()
            Text(
                destination.ifBlank { "Cél nincs megadva" },
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun RouteNode() {
    val routeColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(12.dp)) {
        drawCircle(
            color = routeColor,
            radius = size.minDimension / 2f,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = routeColor,
            radius = size.minDimension / 5f,
        )
    }
}

