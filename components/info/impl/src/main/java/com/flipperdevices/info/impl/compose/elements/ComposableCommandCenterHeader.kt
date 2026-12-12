package com.flipperdevices.info.impl.compose.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.info.impl.model.DeviceStatus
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
 * "Komuta Merkezi" başlığı. Cihazın kendi maskot görseli yerine sade bir
 * durum paneli: bağlantı durumu, cihaz adı, pil.
 */
@Composable
fun ComposableCommandCenterHeader(deviceStatus: DeviceStatus, connectViewModel: ConnectViewModel) {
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
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (statusColor, statusText) = statusColorAndText(deviceStatus)
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(statusColor, CircleShape)
            )
            Column(modifier = Modifier.padding(start = 10.dp).weight(1f)) {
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
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = "$percent%",
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 6.dp)
                .background(CyberBg2, RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .fillMaxWidth(fraction = (percent / 100f).coerceIn(0f, 1f))
                    .background(color, RoundedCornerShape(3.dp))
            )
        }
    }
}

private const val PERCENT = 100
private const val LOW_BATTERY_THRESHOLD = 20
