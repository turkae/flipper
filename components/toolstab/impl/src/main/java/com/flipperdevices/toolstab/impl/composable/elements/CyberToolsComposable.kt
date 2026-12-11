package com.flipperdevices.toolstab.impl.composable.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.core.ui.ktx.clickableRipple

/**
 * Cyberpunk-styled entry card: launches the quick-action screen for
 * BadUSB (USB/BLE) and WiFi Marauder.
 */
private val NeonGreen = Color(0xFF39FF88)
private val CyberBg = Color(0xFF0B0F10)

@Composable
fun CyberToolsComposable(
    onOpenCyberTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .padding(14.dp)
            .clickableRipple(onClick = onOpenCyberTools),
        shape = RoundedCornerShape(10.dp),
        backgroundColor = CyberBg,
        border = BorderStroke(1.dp, NeonGreen)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⚡",
                color = NeonGreen,
                fontSize = 26.sp,
                modifier = Modifier.size(28.dp)
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text(
                    text = "SİBER ARAÇLAR",
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "BadUSB (USB/BT) • WiFi Marauder",
                    color = NeonGreen.copy(alpha = 0.6f),
                )
            }
        }
    }
}
