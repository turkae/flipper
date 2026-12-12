package com.flipperdevices.info.impl.compose.elements

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.bridge.connection.feature.storageinfo.model.dataOrNull
import com.flipperdevices.bridge.connection.feature.storageinfo.model.StorageStats
import com.flipperdevices.bridge.connection.feature.storageinfo.model.flashSdStats
import com.flipperdevices.info.impl.model.DeviceStatus
import com.flipperdevices.info.impl.model.FlipperBasicInfo
import com.flipperdevices.info.impl.viewmodel.ConnectViewModel
import com.flipperdevices.rootscreen.api.LocalRootNavigation
import com.flipperdevices.rootscreen.model.RootScreenConfig
import kotlin.math.roundToInt

private val NeonGreen = Color(0xFF00FF88)
private val NeonCyan = Color(0xFF00E5FF)
private val NeonRed = Color(0xFFFF3355)
private val CyberBg = Color(0xFF06090D)
private val CyberBg2 = Color(0xFF0D131A)

/**
 * Flipper'ın varsayılan turuncu üst barının yerine geçen, tamamen koyu/neon
 * "Komuta Merkezi" başlığı: bağlantı nabzı, cihaz silüeti, segmentli pil,
 * bellenim rozeti ve SD kart doluluk çubuğu.
 */
@Composable
fun ComposableCommandCenterHeader(
    deviceStatus: DeviceStatus,
    connectViewModel: ConnectViewModel,
    deviceInfo: FlipperBasicInfo,
) {
    val rootNavigation = LocalRootNavigation.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberBg)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            text = "KOMUTA MERKEZİ",
            color = NeonGreen.copy(alpha = 0.55f),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (statusColor, statusText) = statusColorAndText(deviceStatus)
            val isOnline = deviceStatus is DeviceStatus.Connected
            FlipperSilhouette(accent = statusColor, isOnline = isOnline)
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                    text = deviceStatus.getFlipperName().ifBlank { "Flipper Zero" },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 12.sp
                )
            }
            if (deviceStatus is DeviceStatus.Connected) {
                BatteryBadge(deviceStatus.batteryLevel, deviceStatus.isCharging)
            }
        }

        TelemetryBadgeRow(deviceInfo = deviceInfo, isConnected = deviceStatus is DeviceStatus.Connected)

        when {
            deviceStatus is DeviceStatus.NoDevice -> ConnectActionButton(
                label = "📡 CİHAZ TARA",
                onClick = { rootNavigation.push(RootScreenConfig.FirstPair(null)) }
            )

            deviceStatus is DeviceStatus.NoDeviceInformation && !deviceStatus.connectInProgress ->
                ConnectActionButton(
                    label = "🔌 BAĞLAN",
                    onClick = connectViewModel::connectAndSynchronize
                )
        }
    }
}

@Composable
private fun FlipperSilhouette(accent: Color, isOnline: Boolean) {
    val pulse = rememberInfiniteTransition(label = "connection-pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isOnline) 1.6f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse-scale"
    )
    val pulseAlpha by pulse.animateFloat(
        initialValue = if (isOnline) 0.5f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse-alpha"
    )

    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val dotRadius = 4.dp.toPx()
            if (isOnline) {
                drawCircle(
                    color = accent.copy(alpha = pulseAlpha),
                    radius = dotRadius * pulseScale * 2.2f,
                    center = Offset(size.width - dotRadius - 2.dp.toPx(), dotRadius + 2.dp.toPx())
                )
            }

            // Basitleştirilmiş Flipper Zero silüeti: gövde + ekran + d-pad.
            val bodyWidth = size.width * 0.68f
            val bodyHeight = size.height * 0.82f
            val bodyLeft = (size.width - bodyWidth) / 2f
            val bodyTop = (size.height - bodyHeight) / 2f
            drawRoundRect(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx())
            )
            val screenWidth = bodyWidth * 0.62f
            val screenHeight = bodyHeight * 0.32f
            drawRoundRect(
                color = accent,
                topLeft = Offset(bodyLeft + (bodyWidth - screenWidth) / 2f, bodyTop + bodyHeight * 0.14f),
                size = Size(screenWidth, screenHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawCircle(
                color = accent.copy(alpha = 0.85f),
                radius = bodyWidth * 0.14f,
                center = Offset(bodyLeft + bodyWidth / 2f, bodyTop + bodyHeight * 0.68f),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Pulsating "online" dot drawn last so it's on top.
            drawCircle(
                color = accent,
                radius = dotRadius,
                center = Offset(size.width - dotRadius - 2.dp.toPx(), dotRadius + 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun TelemetryBadgeRow(deviceInfo: FlipperBasicInfo, isConnected: Boolean) {
    if (!isConnected) return
    val firmwareVersion = deviceInfo.firmwareVersion.dataOrNull()
    val sdStats = deviceInfo.storageInfo.flashSdStats

    if (firmwareVersion == null && sdStats !is StorageStats.Loaded) {
        return
    }

    Column(modifier = Modifier.padding(top = 12.dp)) {
        if (firmwareVersion != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                TelemetryBadge(text = firmwareVersion.version)
                val buildDate = firmwareVersion.buildDate
                if (buildDate != null) {
                    TelemetryBadge(
                        text = buildDate,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        }
        if (sdStats is StorageStats.Loaded) {
            SdCardBar(sdStats)
        }
    }
}

@Composable
private fun TelemetryBadge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(NeonCyan.copy(alpha = 0.12f), RoundedCornerShape(5.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(text = text, color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

private const val BYTES_IN_GB = 1024f * 1024f * 1024f

@Composable
private fun SdCardBar(stats: StorageStats.Loaded) {
    val usedBytes = (stats.total - stats.free).coerceAtLeast(0L)
    val usedGb = usedBytes / BYTES_IN_GB
    val totalGb = stats.total / BYTES_IN_GB
    val fraction = if (stats.total > 0) (usedBytes.toFloat() / stats.total).coerceIn(0f, 1f) else 0f

    Column {
        Text(
            text = "SD KART • %.1f / %.1f GB".format(usedGb, totalGb),
            color = NeonGreen.copy(alpha = 0.6f),
            fontSize = 10.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(CyberBg2, RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .height(5.dp)
                    .fillMaxWidth(fraction = fraction)
                    .background(
                        if (fraction > SD_FULL_WARNING_THRESHOLD) NeonRed else NeonGreen,
                        RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}

private const val SD_FULL_WARNING_THRESHOLD = 0.9f

@Composable
private fun ConnectActionButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg),
        border = BorderStroke(1.dp, NeonGreen)
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun statusColorAndText(deviceStatus: DeviceStatus): Pair<Color, String> = when (deviceStatus) {
    DeviceStatus.NoDevice -> NeonRed to "CİHAZ YOK"
    is DeviceStatus.NoDeviceInformation ->
        if (deviceStatus.connectInProgress) {
            NeonCyan to "BAĞLANIYOR…"
        } else {
            NeonRed to "BAĞLI DEĞİL"
        }

    is DeviceStatus.Connected -> NeonGreen to if (deviceStatus.isCharging) "BAĞLANDI • ŞARJ OLUYOR" else "BAĞLANDI"
}

@Composable
private fun BatteryBadge(level: Float, isCharging: Boolean) {
    val percent = (level * PERCENT).roundToInt().coerceIn(0, 100)
    val color = when {
        isCharging -> NeonCyan
        percent <= LOW_BATTERY_THRESHOLD -> NeonRed
        else -> NeonGreen
    }
    val filledSegments = ((percent / PERCENT.toFloat()) * BATTERY_SEGMENT_COUNT).roundToInt()
        .coerceIn(0, BATTERY_SEGMENT_COUNT)

    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = "$percent%",
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            repeat(BATTERY_SEGMENT_COUNT) { index ->
                Box(
                    modifier = Modifier
                        .size(width = 8.dp, height = 6.dp)
                        .background(
                            if (index < filledSegments) color else CyberBg2,
                            RoundedCornerShape(1.dp)
                        )
                )
            }
        }
    }
}

private const val PERCENT = 100
private const val LOW_BATTERY_THRESHOLD = 20
private const val BATTERY_SEGMENT_COUNT = 5
