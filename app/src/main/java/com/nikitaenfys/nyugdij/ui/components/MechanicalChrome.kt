package com.nikitaenfys.nyugdij.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val InstrumentPanelShape = RoundedCornerShape(24.dp)

@Composable
fun MechanicalPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val surface = MaterialTheme.colorScheme.surface
    val variant = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .animateContentSize()
            .then(clickableModifier)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        surface.copy(alpha = 0.99f),
                        variant.copy(alpha = 0.94f),
                        surface.copy(alpha = 0.98f),
                    ),
                ),
                shape = InstrumentPanelShape,
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f),
                shape = InstrumentPanelShape,
            ),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                content = content,
            )
        }

        Canvas(modifier = Modifier.matchParentSize()) {
            val r = 5.dp.toPx()
            val inset = 11.dp.toPx()
            val lineW = 1.dp.toPx()

            drawCircle(
                color = secondary.copy(alpha = 0.65f),
                radius = r,
                center = Offset(inset, inset),
                style = Stroke(width = lineW),
            )
            drawCircle(
                color = primary.copy(alpha = 0.75f),
                radius = r,
                center = Offset(size.width - inset, size.height - inset),
                style = Stroke(width = lineW),
            )

            drawLine(
                color = primary.copy(alpha = 0.75f),
                start = Offset(20.dp.toPx(), 0f),
                end = Offset(82.dp.toPx(), 0f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )

            drawLine(
                color = secondary.copy(alpha = 0.5f),
                start = Offset(size.width - 68.dp.toPx(), size.height),
                end = Offset(size.width - 20.dp.toPx(), size.height),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.13f),
                contentColor = MaterialTheme.colorScheme.secondary,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.32f),
                ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        trailing?.invoke()
    }
}

@Composable
fun BlueprintDivider(
    modifier: Modifier = Modifier,
) {
    val faint = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val brass = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
    val verdigris = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp),
    ) {
        val y = size.height / 2f
        drawLine(faint, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        drawLine(brass, Offset(0f, y), Offset(size.width * 0.12f, y), 2.dp.toPx(), StrokeCap.Round)
        drawCircle(
            color = verdigris,
            radius = 2.5.dp.toPx(),
            center = Offset(size.width * 0.16f, y),
        )
    }
}

@Composable
fun CompactListToolbar(
    summary: String,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    addLabel: String = "Új",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = summary,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
        FilledTonalButton(onClick = onAdd) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.size(5.dp))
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
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        contentColor = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
        ),
    ) {
        Text(
            text = text.uppercase(),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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
            Surface(
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                contentColor = MaterialTheme.colorScheme.secondary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun RouteStrip(
    origin: String,
    destination: String,
    modifier: Modifier = Modifier,
) {
    val routeLineColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.58f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RouteNode(active = false)
            Text(
                origin.ifBlank { "Indulás nincs megadva" },
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        Box(
            modifier = Modifier
                .padding(start = 5.dp)
                .height(18.dp),
        ) {
            Canvas(modifier = Modifier.size(12.dp, 18.dp)) {
                drawLine(
                    color = routeLineColor,
                    start = Offset(size.width / 2f, 0f),
                    end = Offset(size.width / 2f, size.height),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RouteNode(active = true)
            Text(
                destination.ifBlank { "Cél nincs megadva" },
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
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
private fun RouteNode(active: Boolean) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Canvas(modifier = Modifier.size(12.dp)) {
        drawCircle(
            color = color,
            radius = size.minDimension / 2f,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        if (active) {
            drawCircle(
                color = color,
                radius = size.minDimension / 4f,
            )
        }
    }
}
