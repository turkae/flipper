package com.flipperdevices.firstpair.impl.composable.searching

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CardBg = Color(0xFF0B1118)
private val NeonGreen = Color(0xFF00FF88)
private val NeonCyan = Color(0xFF00E5FF)

@Composable
fun ComposableSearchItem(
    text: String,
    rssi: Int,
    isConnecting: Boolean,
    modifier: Modifier = Modifier,
    onConnectionClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        shape = RoundedCornerShape(10.dp),
        backgroundColor = CardBg,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "FLIPPER ZERO • ${signalLabel(rssi)} ($rssi dBm)",
                    color = signalColor(rssi),
                    fontSize = 11.sp
                )
            }

            if (isConnecting) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(start = 12.dp),
                    color = NeonGreen,
                    strokeWidth = 2.dp
                )
            } else {
                Button(
                    onClick = onConnectionClick,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CardBg)
                ) {
                    Text("BAĞLAN", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

private fun signalColor(rssi: Int): Color = when {
    rssi >= -60 -> NeonGreen
    rssi >= -80 -> NeonCyan
    else -> Color(0xFFFF3355)
}

private fun signalLabel(rssi: Int): String = when {
    rssi >= -60 -> "GÜÇLÜ SİNYAL"
    rssi >= -80 -> "ORTA SİNYAL"
    else -> "ZAYIF SİNYAL"
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ComposableSearchItemPreview() {
    Column {
        ComposableSearchItem(text = "Anmach0n", rssi = -55, isConnecting = true, onConnectionClick = {})
    }
}
