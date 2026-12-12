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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.core.ui.ktx.clickableRipple

private val TelemetryGreen = Color(0xFF00FF88)
private val SignalCyan = Color(0xFF00E5FF)
private val NeonPurple = Color(0xFFB46CFF)
private val NeonAmber = Color(0xFFFFC14D)
private val CyberBg = Color(0xFF0D131A)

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
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        // 2 büyük "hero" operasyon kartı: en sık kullanılan iki akış.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroActionCard(
                modifier = Modifier.weight(1f),
                icon = TacticalIcon.REMOTE_SCREEN,
                title = "CANLI EKRAN & KUMANDA",
                subtitle = "D-Pad • Gerçek zamanlı yansıtma",
                accent = NeonPurple,
                onClick = onOpenScreenStreaming
            )
            HeroActionCard(
                modifier = Modifier.weight(1f),
                icon = TacticalIcon.INFRARED,
                title = "EVRENSEL IR KUMANDA",
                subtitle = "TV • Klima • Projeksiyon",
                accent = TelemetryGreen,
                onClick = onOpenInfraredQuick
            )
        }

        // 4 kompakt taktik modül kartı (2x2 ızgara).
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = TacticalIcon.CYBER_TOOLS,
                title = "SİBER ARAÇLAR",
                subtitle = "BadUSB • Sub-GHz • NFC • Marauder",
                accent = SignalCyan,
                onClick = onOpenCyberToolsQuick
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = TacticalIcon.FILE_MANAGER,
                title = "SD & .FAP",
                subtitle = "/ext Dosya Gezgini • Uygulamalar",
                accent = SignalCyan,
                onClick = onOpenArchiveQuick
            )
        }
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = TacticalIcon.DEVICE_MANAGEMENT,
                title = "CİHAZ YÖNETİMİ",
                subtitle = "Donanım • Bellenim",
                accent = TelemetryGreen,
                onClick = onOpenDeviceManagementQuick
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
    }
}

@Composable
private fun HeroActionCard(
    icon: TacticalIcon,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        backgroundColor = CyberBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .clickableRipple(onClick = onClick)
                .padding(vertical = 18.dp, horizontal = 10.dp)
                .fillMaxWidth(),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            ComposableTacticalIcon(icon = icon, color = accent, modifier = Modifier.size(30.dp))
            Text(
                text = title,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = subtitle,
                color = accent.copy(alpha = 0.6f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = subtitle,
            color = accent.copy(alpha = 0.6f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
