package com.flipperdevices.info.impl.compose.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.core.ui.ktx.clickableRipple

private val TelemetryGreen = Color(0xFF00FF88)
private val SignalCyan = Color(0xFF00E5FF)
private val NeonPurple = Color(0xFFB46CFF)
private val NeonAmber = Color(0xFFFFC14D)
private val CyberBg = Color(0xFF0D131A)
private val CyberFrame = Color(0xFF1B2A38)

/**
 * Hızlı erişim ızgarası: Flipper/Momentum'un ana işlevlerine tek dokunuşla
 * erişim. Alt menüleri gezmeye gerek kalmadan doğrudan hedefe atlar;
 * hiçbir işlevsellik kaldırılmaz, sadece erişim kısayollanır.
 *
 * Başlık kasıtlı olarak yoktur: ekranın üstündeki ComposableCommandCenterHeader
 * zaten "KOMUTA MERKEZİ" etiketini taşıyor, aynı başlığı burada tekrarlamıyoruz.
 */
@Composable
fun ComposableQuickActionsCard(
    onOpenInfraredQuick: () -> Unit,
    onOpenCyberToolsQuick: () -> Unit,
    onOpenScreenStreaming: () -> Unit,
    onOpenOptions: () -> Unit,
    onOpenArchiveQuick: () -> Unit,
    onOpenDeviceManagementQuick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = CyberBg,
        border = BorderStroke(1.dp, CyberFrame)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = "HIZLI ERİŞİM",
                color = TelemetryGreen.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = TacticalIcon.INFRARED,
                    title = "KIZILÖTESİ",
                    subtitle = "Evrensel TV/Klima • Arşiv",
                    accent = TelemetryGreen,
                    onClick = onOpenInfraredQuick
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = TacticalIcon.CYBER_TOOLS,
                    title = "SİBER ARAÇLAR",
                    subtitle = "BadUSB • Marauder • RF",
                    accent = SignalCyan,
                    onClick = onOpenCyberToolsQuick
                )
            }
            Row(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = TacticalIcon.REMOTE_SCREEN,
                    title = "UZAKTAN KUMANDA",
                    subtitle = "Canlı Ekran • D-Pad",
                    accent = NeonPurple,
                    onClick = onOpenScreenStreaming
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = TacticalIcon.SETTINGS,
                    title = "AYARLAR",
                    subtitle = "HUD • Bildirim • Sistem",
                    accent = NeonAmber,
                    onClick = onOpenOptions
                )
            }
            Row(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = TacticalIcon.FILE_MANAGER,
                    title = "DOSYA YÖNETİCİSİ",
                    subtitle = "/ext SD Kart • .fap Çalıştır",
                    accent = SignalCyan,
                    onClick = onOpenArchiveQuick
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = TacticalIcon.DEVICE_MANAGEMENT,
                    title = "CİHAZ YÖNETİMİ",
                    subtitle = "Donanım • Bellenim",
                    accent = TelemetryGreen,
                    onClick = onOpenDeviceManagementQuick
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: TacticalIcon,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(accent.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
            .clickableRipple(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        ComposableTacticalIcon(
            icon = icon,
            color = accent,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = title,
            color = accent,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = subtitle,
            color = accent.copy(alpha = 0.6f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
