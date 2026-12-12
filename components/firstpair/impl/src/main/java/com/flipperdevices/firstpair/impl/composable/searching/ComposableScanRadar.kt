package com.flipperdevices.firstpair.impl.composable.searching

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RadarGreen = Color(0xFF00FF88)
private val RadarCyan = Color(0xFF00E5FF)
private val RadarBg = Color(0xFF0B1118)

/**
 * Taranan cihaz sayısı ve en güçlü sinyal (dBm) ile birlikte gösterilen
 * dekoratif siber radar animasyonu. Gerçek yön/mesafe bilgisi BLE taramasından
 * gelmez; bu yalnızca "tarama aktif" durumunu görsel olarak vurgular.
 */
@Composable
fun ComposableScanRadar(deviceCount: Int, strongestRssi: Int?, modifier: Modifier = Modifier) {
    val sweep = rememberInfiniteTransition(label = "radar-sweep")
    val angle by sweep.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar-angle"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(64.dp)) {
                val radius = size.minDimension / 2f
                listOf(0.35f, 0.65f, 1f).forEach { fraction ->
                    drawCircle(
                        color = RadarGreen.copy(alpha = 0.25f),
                        radius = radius * fraction,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                }
                rotate(degrees = angle, pivot = center) {
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(RadarCyan, RadarCyan.copy(alpha = 0f)),
                            start = center,
                            end = Offset(center.x, center.y - radius)
                        ),
                        start = center,
                        end = Offset(center.x, center.y - radius),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                drawCircle(color = RadarGreen, radius = 3.dp.toPx(), center = center)
            }
        }
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = "TARAMA AKTİF",
                color = RadarGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                text = "$deviceCount cihaz bulundu" +
                    (strongestRssi?.let { " • en iyi sinyal $it dBm" } ?: ""),
                color = RadarCyan.copy(alpha = 0.75f),
                fontSize = 11.sp
            )
        }
    }
}
