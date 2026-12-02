package com.kharcha.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Animated donut / ring chart */
@Composable
fun DonutChart(
    slices: List<Pair<Color, Double>>,
    modifier: Modifier = Modifier,
    thickness: Dp = 22.dp,
    center: @Composable () -> Unit = {}
) {
    val total = slices.sumOf { it.second }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    val track = MaterialTheme.colorScheme.surfaceVariant

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = thickness.toPx()
            val d = size.minDimension - strokePx
            val arcSize = Size(d, d)
            val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            drawArc(
                color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = topLeft, size = arcSize, style = Stroke(width = strokePx)
            )
            if (total > 0) {
                var start = -90f
                val gap = if (slices.size > 1) 1.5f else 0f
                slices.forEach { (color, value) ->
                    val sweep = (value / total * 360.0).toFloat() * progress.value
                    if (sweep > gap) {
                        drawArc(
                            color = color, startAngle = start + gap / 2f, sweepAngle = sweep - gap,
                            useCenter = false, topLeft = topLeft, size = arcSize,
                            style = Stroke(width = strokePx)
                        )
                    }
                    start += sweep
                }
            }
        }
        center()
    }
}

/**
 * Bar chart — ek ya zyada series (jaise Income vs Expense).
 * Kisi bhi bar par tap karo to uski value dikhegi.
 */
@Composable
fun BarChart(
    series: List<List<Double>>,
    colors: List<Color>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    highlightIndex: Int = -1,
    labelEvery: Int = 1,
    valueLabel: (Double) -> String
) {
    val count = labels.size
    val maxValue = series.flatten().maxOrNull()?.takeIf { it > 0 } ?: 1.0
    val progress = remember { Animatable(0f) }
    LaunchedEffect(series) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    var selected by remember(series) { mutableIntStateOf(-1) }

    val measurer = rememberTextMeasurer()
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val tooltipBg = MaterialTheme.colorScheme.inverseSurface
    val tooltipFg = MaterialTheme.colorScheme.inverseOnSurface
    val labelStyle = TextStyle(fontSize = 10.sp, color = axisColor)
    val tipStyle = TextStyle(fontSize = 11.sp, color = tooltipFg, fontWeight = FontWeight.SemiBold)

    Canvas(
        modifier.pointerInput(series) {
            detectTapGestures { pos ->
                val leftPad = 40.dp.toPx()
                val w = size.width - leftPad
                if (count > 0 && pos.x >= leftPad) {
                    val idx = ((pos.x - leftPad) / (w / count)).toInt().coerceIn(0, count - 1)
                    selected = if (selected == idx) -1 else idx
                }
            }
        }
    ) {
        if (count == 0) return@Canvas
        val leftPad = 40.dp.toPx()
        val bottomPad = 20.dp.toPx()
        val topPad = 26.dp.toPx()
        val chartW = size.width - leftPad
        val chartH = size.height - bottomPad - topPad

        // grid lines + axis values
        for (i in 0..3) {
            val y = topPad + chartH * (1f - i / 3f)
            drawLine(
                gridColor, Offset(leftPad, y), Offset(size.width, y), strokeWidth = 1f,
                pathEffect = if (i == 0) null else PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
            val layout = measurer.measure(valueLabel(maxValue * i / 3.0), labelStyle)
            drawText(layout, topLeft = Offset(0f, y - layout.size.height / 2f))
        }

        val groupW = chartW / count
        val seriesCount = series.size
        val barW = (groupW * 0.62f / seriesCount).coerceAtMost(28.dp.toPx())
        val groupBarsW = barW * seriesCount
        val radius = CornerRadius(barW / 3f, barW / 3f)

        for (i in 0 until count) {
            val groupLeft = leftPad + groupW * i + (groupW - groupBarsW) / 2f
            series.forEachIndexed { s, values ->
                val v = values.getOrElse(i) { 0.0 }
                val h = (v / maxValue).toFloat() * chartH * progress.value
                val faded = (highlightIndex >= 0 && i != highlightIndex && selected < 0) ||
                        (selected >= 0 && i != selected)
                val color = colors[s].copy(alpha = if (faded) 0.45f else 1f)
                if (h > 0f) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(groupLeft + barW * s, topPad + chartH - h),
                        size = Size(barW, h),
                        cornerRadius = radius
                    )
                }
            }
            if (i % labelEvery == 0 || i == highlightIndex) {
                val layout = measurer.measure(labels[i], labelStyle)
                drawText(
                    layout,
                    topLeft = Offset(
                        leftPad + groupW * i + groupW / 2f - layout.size.width / 2f,
                        size.height - layout.size.height
                    )
                )
            }
        }

        // tooltip
        if (selected in 0 until count) {
            val text = series.joinToString("  ·  ") { valueLabel(it.getOrElse(selected) { 0.0 }) }
            val layout = measurer.measure(text, tipStyle)
            val padX = 8.dp.toPx()
            val padY = 4.dp.toPx()
            val boxW = layout.size.width + padX * 2
            val boxH = layout.size.height + padY * 2
            val cx = leftPad + groupW * selected + groupW / 2f
            val x = (cx - boxW / 2f).coerceIn(0f, size.width - boxW)
            drawRoundRect(
                tooltipBg, topLeft = Offset(x, 0f), size = Size(boxW, boxH),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            drawText(layout, topLeft = Offset(x + padX, padY))
        }
    }
}
