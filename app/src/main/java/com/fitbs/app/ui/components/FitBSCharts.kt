package com.fitbs.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fitbs.app.ui.theme.BlackSecondary
import com.fitbs.app.ui.theme.FitBSMotion
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import com.fitbs.app.ui.theme.OrangeSecondary

/** Animated orange ring used for weight, calories and workout goal progress. */
@Composable
fun FitBSRingProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 9.dp,
    centerContent: @Composable () -> Unit
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(FitBSMotion.SLOW_MS),
        label = "ringProgress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            drawCircle(color = trackColor, style = Stroke(width = stroke))
            if (animated > 0.001f) {
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(OrangeSecondary, OrangePrimary),
                        start = Offset(0f, 0f),
                        end = Offset(size.toPx(), size.toPx())
                    ),
                    startAngle = -90f,
                    sweepAngle = animated * 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

/** Orange horizontal macro bar with animated fill. */
@Composable
fun FitBSMacroBar(
    label: String,
    current: Double,
    target: Double,
    unit: String,
    modifier: Modifier = Modifier
) {
    val progress = (current / target.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(FitBSMotion.SLOW_MS),
        label = "macroProgress"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${current.toInt()} / ${target.toInt()} $unit",
                style = FitBSType.Chip,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(listOf(OrangeSecondary, OrangePrimary)))
            )
        }
    }
}

/** Real-data weight evolution chart with orange area fill and optional target reference. */
@Composable
fun FitBSWeightChart(
    values: List<Pair<Long, Double>>,
    targetWeight: Double? = null,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp
) {
    if (values.size < 2) return
    val sorted = values.sortedBy { it.first }
    val minValue = (sorted.minOf { it.second }).let { min ->
        if (targetWeight != null) minOf(min, targetWeight) else min
    }
    val maxValue = (sorted.maxOf { it.second }).let { max ->
        if (targetWeight != null) maxOf(max, targetWeight) else max
    }
    val range = (maxValue - minValue).takeIf { it > 0.5 } ?: 2.0
    val padding = range * 0.12
    val low = minValue - padding
    val high = maxValue + padding
    val span = (high - low).toFloat().coerceAtLeast(1f)
    val gridColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val w = size.width
            val h = size.height
            val leftPad = 6f
            val rightPad = 6f
            val usableW = (w - leftPad - rightPad).coerceAtLeast(1f)
            val xFor = { index: Int ->
                leftPad + usableW * (index.toFloat() / (sorted.size - 1).coerceAtLeast(1))
            }
            val yFor = { value: Double ->
                (h - ((value - low) / span) * h).toFloat().coerceIn(0f, h)
            }

            for (i in 0..3) {
                val y = h * i / 3f
                drawLine(
                    color = gridColor.copy(alpha = 0.35f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }

            if (targetWeight != null) {
                val ty = yFor(targetWeight)
                drawLine(
                    color = OrangeSecondary.copy(alpha = 0.55f),
                    start = Offset(0f, ty),
                    end = Offset(w, ty),
                    strokeWidth = 1.5f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            val line = Path()
            val area = Path()
            sorted.forEachIndexed { index, (_, value) ->
                val x = xFor(index)
                val y = yFor(value)
                if (index == 0) {
                    line.moveTo(x, y)
                    area.moveTo(x, h)
                    area.lineTo(x, y)
                } else {
                    line.lineTo(x, y)
                    area.lineTo(x, y)
                }
            }
            area.lineTo(xFor(sorted.lastIndex), h)
            area.close()
            drawPath(
                path = area,
                brush = Brush.linearGradient(
                    colors = listOf(OrangePrimary.copy(alpha = 0.28f), OrangePrimary.copy(alpha = 0f)),
                    start = Offset(0f, 0f),
                    end = Offset(0f, h)
                )
            )
            drawPath(
                path = line,
                color = OrangePrimary,
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )
            sorted.forEachIndexed { index, (_, value) ->
                val center = Offset(xFor(index), yFor(value))
                drawCircle(color = BlackSecondary, radius = 6f, center = center)
                drawCircle(color = OrangePrimary, radius = 4f, center = center)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Inicio: ${fmt1(sorted.first().second)} lb",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
            if (targetWeight != null) {
                Text(
                    text = "Meta: ${fmt1(targetWeight)} lb",
                    style = FitBSType.Badge,
                    color = OrangePrimary
                )
            }
            Text(
                text = "Actual: ${fmt1(sorted.last().second)} lb",
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
        }
    }
}

/** Orange bar chart for daily calorie intake from real saved logs. */
@Composable
fun FitBSBarChart(
    items: List<Pair<String, Double>>,
    target: Double? = null,
    modifier: Modifier = Modifier,
    barHeight: Dp = 110.dp
) {
    if (items.isEmpty()) return
    val maxValue = (items.maxOf { it.second }).let { max ->
        if (target != null) maxOf(max, target) else max
    }.coerceAtLeast(1.0)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEach { (label, value) ->
                val fraction = (value / maxValue).toFloat().coerceIn(0.03f, 1f)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (value > 0) value.toInt().toString() else "–",
                        style = FitBSType.Badge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.52f)
                            .height(barHeight * 0.72f * fraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .then(
                                if (value > 0) Modifier.background(Brush.verticalGradient(listOf(OrangeSecondary, OrangePrimary)))
                                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (target != null) {
            Text(
                text = "Referencia diaria: ${target.toInt()} kcal",
                style = MaterialTheme.typography.labelSmall,
                color = OrangePrimary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

/** Interactive 7-day strip with orange active pill and routine indicator dot. */
@Composable
fun FitBSWeekDayStrip(
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    daysWithRoutine: Set<Int> = emptySet(),
    todayDay: Int = java.time.LocalDate.now().dayOfWeek.value,
    modifier: Modifier = Modifier
) {
    val labels = listOf("L", "M", "X", "J", "V", "S", "D")
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val day = index + 1
            val selected = day == selectedDay
            val isToday = day == todayDay
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) OrangePrimary else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onSelectDay(day) }
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                selected -> Color.White
                                daysWithRoutine.contains(day) -> OrangePrimary
                                isToday -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> Color.Transparent
                            }
                        )
                )
            }
        }
    }
}

/** Water glass tracker: filled orange glasses reflect real saved count. */
@Composable
fun FitBSWaterGlasses(
    glasses: Int,
    target: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val count = target.coerceIn(1, 12)
            repeat(count) { index ->
                val filled = index < glasses
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                        .then(
                            if (filled) Modifier.background(Brush.verticalGradient(listOf(OrangeSecondary, OrangePrimary)))
                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        .border(
                            1.dp,
                            if (filled) OrangePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                        )
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FitBSOutlinedButton(text = "− 1 vaso", onClick = onRemove, modifier = Modifier.weight(1f))
            FitBSButton(text = "+ 1 vaso", onClick = onAdd, modifier = Modifier.weight(1f))
        }
    }
}

private fun fmt1(v: Double): String = String.format(java.util.Locale.US, "%.1f", v)
