package com.flipperdevices.info.impl.compose.elements

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Sade, köşeli taktik HUD ikon seti: dashboard'daki kısayol kartlarında
 * emoji yerine kullanılır. Her ikon yalnızca çizgilerle (Canvas) çizilir,
 * böylece telefon/üretici emoji setine bağımlı kalınmaz.
 */
enum class TacticalIcon {
    INFRARED,
    CYBER_TOOLS,
    REMOTE_SCREEN,
    SETTINGS,
    FILE_MANAGER,
    DEVICE_MANAGEMENT
}

private const val STROKE_FRACTION = 0.09f

@Composable
fun ComposableTacticalIcon(
    icon: TacticalIcon,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * STROKE_FRACTION)
        when (icon) {
            TacticalIcon.INFRARED -> drawInfrared(color, stroke)
            TacticalIcon.CYBER_TOOLS -> drawBolt(color)
            TacticalIcon.REMOTE_SCREEN -> drawMonitor(color, stroke)
            TacticalIcon.SETTINGS -> drawGear(color, stroke)
            TacticalIcon.FILE_MANAGER -> drawFolder(color, stroke)
            TacticalIcon.DEVICE_MANAGEMENT -> drawSatellite(color, stroke)
        }
    }
}

private fun DrawScope.drawInfrared(color: Color, stroke: Stroke) {
    val cx = size.width / 2f
    val cy = size.height * 0.68f
    drawCircle(color = color, radius = size.minDimension * 0.08f, center = Offset(cx, cy))
    listOf(0.55f, 0.75f, 0.95f).forEachIndexed { index, radiusFraction ->
        val radius = size.minDimension * radiusFraction / 2f
        val sweepHalf = 40 - index * 4
        drawArc(
            color = color,
            startAngle = -90f - sweepHalf,
            sweepAngle = sweepHalf * 2f,
            useCenter = false,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2, radius * 2),
            style = stroke
        )
    }
}

private fun DrawScope.drawBolt(color: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.58f, 0f)
        lineTo(w * 0.18f, h * 0.58f)
        lineTo(w * 0.46f, h * 0.58f)
        lineTo(w * 0.42f, h)
        lineTo(w * 0.86f, h * 0.40f)
        lineTo(w * 0.56f, h * 0.40f)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawMonitor(color: Color, stroke: Stroke) {
    val w = size.width
    val h = size.height
    drawRect(
        color = color,
        topLeft = Offset(w * 0.08f, h * 0.12f),
        size = Size(w * 0.84f, h * 0.56f),
        style = stroke
    )
    drawLine(color, Offset(w * 0.5f, h * 0.68f), Offset(w * 0.5f, h * 0.86f), strokeWidth = stroke.width)
    drawLine(color, Offset(w * 0.28f, h * 0.9f), Offset(w * 0.72f, h * 0.9f), strokeWidth = stroke.width)
}

private fun DrawScope.drawGear(color: Color, stroke: Stroke) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.minDimension * 0.42f
    val inner = size.minDimension * 0.18f
    drawCircle(color = color, radius = inner, center = Offset(cx, cy), style = stroke)
    val teeth = 8
    repeat(teeth) { index ->
        val angle = Math.toRadians(index * (360.0 / teeth))
        val x1 = cx + (outer * 0.7f * kotlin.math.cos(angle)).toFloat()
        val y1 = cy + (outer * 0.7f * kotlin.math.sin(angle)).toFloat()
        val x2 = cx + (outer * kotlin.math.cos(angle)).toFloat()
        val y2 = cy + (outer * kotlin.math.sin(angle)).toFloat()
        drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = stroke.width)
    }
}

private fun DrawScope.drawFolder(color: Color, stroke: Stroke) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.08f, h * 0.28f)
        lineTo(w * 0.08f, h * 0.82f)
        lineTo(w * 0.92f, h * 0.82f)
        lineTo(w * 0.92f, h * 0.38f)
        lineTo(w * 0.46f, h * 0.38f)
        lineTo(w * 0.36f, h * 0.28f)
        close()
    }
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawSatellite(color: Color, stroke: Stroke) {
    val w = size.width
    val h = size.height
    drawLine(color, Offset(w * 0.5f, h * 0.95f), Offset(w * 0.5f, h * 0.6f), strokeWidth = stroke.width)
    drawRect(
        color = color,
        topLeft = Offset(w * 0.32f, h * 0.38f),
        size = Size(w * 0.36f, h * 0.26f),
        style = stroke
    )
    drawLine(color, Offset(w * 0.08f, h * 0.08f), Offset(w * 0.34f, h * 0.44f), strokeWidth = stroke.width)
    drawLine(color, Offset(w * 0.08f, h * 0.24f), Offset(w * 0.26f, h * 0.46f), strokeWidth = stroke.width)
}
