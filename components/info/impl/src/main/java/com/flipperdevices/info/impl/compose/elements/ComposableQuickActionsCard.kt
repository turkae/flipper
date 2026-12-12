package com.flipperdevices.info.impl.compose.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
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

private val NeonGreen = Color(0xFF39FF88)
private val NeonCyan = Color(0xFF32E8FF)
private val CyberBg = Color(0xFF0B0F10)

/**
 * Ana ekrandaki "tek dokunuş" hızlı eylemler kartı:
 * Kızılötesi (TV/Klima kumandaları) ve Siber Araçlar (BadUSB/WiFi Marauder)
 * için doğrudan ilgili ekrana atlar.
 */
@Composable
fun ComposableQuickActionsCard(
    onOpenInfraredQuick: () -> Unit,
    onOpenCyberToolsQuick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = CyberBg,
        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f))
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = "HIZLI EYLEMLER",
                color = NeonGreen.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    emoji = "📡",
                    title = "KIZILÖTESİ",
                    subtitle = "TV • Klima • Kumanda",
                    accent = NeonGreen,
                    onClick = onOpenInfraredQuick
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    emoji = "⚡",
                    title = "SİBER ARAÇLAR",
                    subtitle = "BadUSB • Marauder",
                    accent = NeonCyan,
                    onClick = onOpenCyberToolsQuick
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    emoji: String,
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
        Text(text = emoji, fontSize = 26.sp)
        Text(
            text = title,
            color = accent,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = subtitle,
            color = accent.copy(alpha = 0.6f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
