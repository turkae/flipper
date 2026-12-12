package com.flipperdevices.info.impl.compose.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.bridge.connection.feature.storageinfo.model.dataOrNull
import com.flipperdevices.bridge.synchronization.api.SynchronizationState
import com.flipperdevices.info.impl.model.DeviceStatus
import com.flipperdevices.info.impl.model.FlipperBasicInfo
import kotlin.math.roundToInt

private val TerminalBg = Color(0xFF05080A)
private val TerminalGreen = Color(0xFF00FF88)

private const val MAX_LOG_LINES = 12
private const val VISIBLE_LOG_LINES = 2
private const val PERCENT = 100

/**
 * Komuta Merkezi'nin alt kısmındaki 2 satırlık canlı terminal şeridi.
 * Satırlar gerçek bağlantı/senkronizasyon/RPC durum değişikliklerinden
 * türetilir; sabit/kurgu metin değildir.
 */
@Composable
fun ComposableTerminalTicker(
    deviceStatus: DeviceStatus,
    synchronizationState: SynchronizationState,
    deviceInfo: FlipperBasicInfo,
    modifier: Modifier = Modifier,
) {
    val log = remember { mutableStateListOf("[BLE] Oturum başlatılıyor…") }

    fun push(line: String) {
        if (log.lastOrNull() == line) return
        log.add(line)
        while (log.size > MAX_LOG_LINES) log.removeAt(0)
    }

    LaunchedEffect(deviceStatus) {
        push(
            when (deviceStatus) {
                DeviceStatus.NoDevice -> "[BLE] Flipper Zero bekleniyor…"
                is DeviceStatus.NoDeviceInformation -> if (deviceStatus.connectInProgress) {
                    "[BLE] Bağlantı kuruluyor…"
                } else {
                    "[BLE] Bağlantı kesildi"
                }

                is DeviceStatus.Connected ->
                    "[BLE] Bağlandı • ${deviceStatus.getFlipperName().ifBlank { "Flipper Zero" }}"
            }
        )
    }

    LaunchedEffect(synchronizationState) {
        when (synchronizationState) {
            SynchronizationState.NotStarted -> Unit
            is SynchronizationState.InProgress -> push(
                "[SYNC] Senkronizasyon • %${(synchronizationState.progress * PERCENT).roundToInt()}"
            )

            SynchronizationState.Finished -> push("[SYNC] Senkronizasyon tamamlandı")
        }
    }

    LaunchedEffect(deviceInfo.firmwareVersion) {
        val firmwareVersion = deviceInfo.firmwareVersion.dataOrNull()
        if (firmwareVersion != null) {
            push("[RPC] Oturum aktif • Bellenim ${firmwareVersion.version}")
        }
    }

    LaunchedEffect(deviceInfo.storageInfo) {
        val sdStats = deviceInfo.storageInfo.externalStorageStatus.dataOrNull()
        if (sdStats != null) {
            push("[RPC] /ext SD kart bilgisi alındı")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TerminalBg)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        log.takeLast(VISIBLE_LOG_LINES).forEach { line ->
            Text(
                text = line,
                color = TerminalGreen.copy(alpha = 0.75f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        }
    }
}
