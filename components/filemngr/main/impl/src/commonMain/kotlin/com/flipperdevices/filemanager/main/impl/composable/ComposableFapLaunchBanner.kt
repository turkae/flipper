package com.flipperdevices.filemanager.main.impl.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.flipperdevices.filemanager.main.impl.viewmodel.FapLaunchViewModel.FapLaunchState
import kotlinx.coroutines.delay

private val SuccessColor = Color(0xFF00FF88)
private val ErrorColor = Color(0xFFFF3355)
private val LoadingColor = Color(0xFF00E5FF)

@Composable
fun ComposableFapLaunchBanner(
    state: FapLaunchState,
    onConsumed: () -> Unit
) {
    if (state is FapLaunchState.Success || state is FapLaunchState.Error) {
        LaunchedEffect(state) {
            delay(2500)
            onConsumed()
        }
    }

    AnimatedVisibility(visible = state !is FapLaunchState.Idle) {
        val (text, color) = when (state) {
            is FapLaunchState.Idle -> "" to Color.Transparent
            is FapLaunchState.Loading -> "${state.appName} başlatılıyor..." to LoadingColor
            is FapLaunchState.Success -> "${state.appName} Flipper'da başlatıldı" to SuccessColor
            is FapLaunchState.Error -> "${state.appName} başlatılamadı" to ErrorColor
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .background(color.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(text = text, color = color)
            }
        }
    }
}
