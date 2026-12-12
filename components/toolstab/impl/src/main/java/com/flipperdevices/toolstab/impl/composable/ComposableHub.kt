package com.flipperdevices.toolstab.impl.composable

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.core.ui.ktx.clickableRipple
import com.flipperdevices.toolstab.impl.R
import com.flipperdevices.toolstab.impl.composable.elements.CyberToolsComposable

private val CyberBg = Color(0xFF06090D)
private val CyberPanel = Color(0xFF0B1118)
private val NeonGreen = Color(0xFF00FF88)
private val NeonCyan = Color(0xFF00E5FF)
private val NeonRed = Color(0xFFFF3355)

@Composable
fun ComposableHub(
    hasNotification: Boolean,
    onOpenMfKey32: () -> Unit,
    onOpenRemoteControls: () -> Unit,
    onOpenCyberTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CyberBg)
            .padding(bottom = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.toolstab_title).uppercase(),
            color = NeonGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
        )

        TacticalToolRow(
            badge = "NFC",
            badgeColor = NeonCyan,
            title = stringResource(R.string.nfcattack_mifare_classic_mfkey32_title),
            description = stringResource(R.string.nfcattack_mifare_classic_mfkey32_desc),
            hasNotification = hasNotification,
            onClick = onOpenMfKey32
        )
        TacticalToolRow(
            badge = "IR • BETA",
            badgeColor = NeonGreen,
            title = stringResource(R.string.remotes_library_title),
            description = stringResource(R.string.remotes_library_desc),
            hasNotification = false,
            onClick = onOpenRemoteControls
        )
        CyberToolsComposable(onOpenCyberTools = onOpenCyberTools)
    }
}

@Composable
private fun TacticalToolRow(
    badge: String,
    badgeColor: Color,
    title: String,
    description: String,
    hasNotification: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clickableRipple(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        backgroundColor = CyberPanel,
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = badge, color = badgeColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = description, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
            }
            if (hasNotification) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(NeonRed, CircleShape)
                )
            }
        }
    }
}
