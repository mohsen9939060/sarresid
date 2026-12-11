package ir.sarresid.app.ui.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

data class ChartSlice(val value: Float, val color: Color)

data class ChartBar(val value: Float, val highlight: Boolean)

/** نمودار حلقوی با Canvas؛ [center] وسط حلقه کشیده می‌شود. */
@Composable
fun DonutChart(
    slices: List<ChartSlice>,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 26.dp,
    center: @Composable () -> Unit = {}
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val diameter = minOf(size.width, size.height) - stroke
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val total = slices.sumOf { it.value.toDouble() }.toFloat()
            if (total <= 0f) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke)
                )
            } else {
                val gap = if (slices.size > 1) 2f else 0f
                var start = -90f
                for (slice in slices) {
                    val sweep = slice.value / total * 360f
                    drawArc(
                        color = slice.color,
                        startAngle = start,
                        sweepAngle = maxOf(sweep - gap, 0.5f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )
                    start += sweep
                }
            }
        }
        center()
    }
}

/**
 * نمودار میله‌ای با Canvas. در راست‌به‌چپ، میله‌ی اول سمت راست است تا با ردیف برچسب‌ها هم‌خوان باشد.
 */
@Composable
fun BarChart(
    bars: List<ChartBar>,
    barColor: Color,
    highlightColor: Color,
    baselineColor: Color,
    modifier: Modifier = Modifier
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        val count = bars.size
        if (count == 0) return@Canvas
        val slot = size.width / count
        val barWidth = slot * 0.56f
        val maxValue = maxOf(bars.maxOf { it.value }, 1f)
        val baseY = size.height
        val usable = size.height - 4.dp.toPx()
        val radius = CornerRadius(barWidth / 4f, barWidth / 4f)
        drawLine(
            color = baselineColor,
            start = Offset(0f, baseY),
            end = Offset(size.width, baseY),
            strokeWidth = 2.dp.toPx()
        )
        for ((index, bar) in bars.withIndex()) {
            if (bar.value <= 0f) continue
            val height = maxOf(bar.value / maxValue * usable, 3.dp.toPx())
            val slotIndex = if (rtl) count - 1 - index else index
            val x = slotIndex * slot + (slot - barWidth) / 2f
            drawRoundRect(
                color = if (bar.highlight) highlightColor else barColor,
                topLeft = Offset(x, baseY - height),
                size = Size(barWidth, height),
                cornerRadius = radius
            )
        }
    }
}
