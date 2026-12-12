package com.flipperdevices.remotecontrols.impl.universal.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.core.ui.ktx.clickableRipple
import com.flipperdevices.remotecontrols.impl.universal.model.UniversalButton
import com.flipperdevices.remotecontrols.impl.universal.model.UniversalSource
import com.flipperdevices.remotecontrols.impl.universal.viewmodel.UniversalRemoteViewModel.SendingProgress
import com.flipperdevices.remotecontrols.impl.universal.viewmodel.UniversalRemoteViewModel.State
import com.flipperdevices.rootscreen.api.LocalRootNavigation
import com.flipperdevices.rootscreen.model.RootScreenConfig

private val CyberBg = Color(0xFF06090D)
private val CyberPanel = Color(0xFF0D131A)
private val CyberFrame = Color(0xFF1B2A38)
private val TelemetryGreen = Color(0xFF00FF88)
private val CriticalRed = Color(0xFFFF3355)
private val SignalCyan = Color(0xFF00E5FF)

@Composable
fun ComposableUniversalRemoteScreen(
    state: State,
    sendingProgress: SendingProgress?,
    onBack: () -> Unit,
    onButtonPress: (UniversalSource, UniversalButton) -> Unit,
    onCancelSending: () -> Unit,
    onRetry: () -> Unit,
    onOpenAdvancedWizard: () -> Unit
) {
    val rootNavigation = LocalRootNavigation.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg)
            .statusBarsPadding()
    ) {
        TopBar(onBack = onBack, onOpenAdvancedWizard = onOpenAdvancedWizard)
        when (state) {
            State.Loading -> ScanningKeypadContent()
            State.NotConnected -> OfflineContent(
                onConnect = { rootNavigation.push(RootScreenConfig.FirstPair(null)) }
            )

            State.NoUniversalFiles -> NoUniversalFilesContent(onOpenAdvancedWizard = onOpenAdvancedWizard)

            is State.Loaded -> LoadedContent(
                state = state,
                sendingProgress = sendingProgress,
                onButtonPress = onButtonPress,
                onCancelSending = onCancelSending
            )
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit, onOpenAdvancedWizard: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "‹ GERİ",
            color = SignalCyan,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickableRipple(onClick = onBack)
        )
        Text(
            text = "EVRENSEL KUMANDA",
            color = TelemetryGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = "MARKA SEÇ",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.clickableRipple(onClick = onOpenAdvancedWizard)
        )
    }
}

private val OFFLINE_KEYPAD_LABELS = listOf(
    "GÜÇ", "SES +", "SES -", "KANAL +", "KANAL -", "SESSİZ", "KAYNAK"
)

@Composable
private fun OfflineContent(onConnect: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CriticalRed.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "⚠ OFFLINE MOD — Bağlantı bekleniyor",
                color = CriticalRed,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Button(
                onClick = onConnect,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = CriticalRed, contentColor = CyberBg)
            ) {
                Text("BAĞLAN", fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = "TUŞ TAKIMI (ÖNİZLEME)",
            color = TelemetryGreen.copy(alpha = 0.45f),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 10.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(OFFLINE_KEYPAD_LABELS) { label ->
                RemoteButton(label = label, enabled = false, onClick = {})
            }
        }
    }
}

@Composable
private fun ScanningKeypadContent() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SignalCyan.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(color = SignalCyan, modifier = Modifier.height(16.dp))
            Text(
                text = "Flipper SD kartı taranıyor… (en fazla 4 sn)",
                color = SignalCyan,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
        Text(
            text = "EVRENSEL TUŞ TAKIMI",
            color = TelemetryGreen.copy(alpha = 0.45f),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 10.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(OFFLINE_KEYPAD_LABELS) { label ->
                RemoteButton(label = label, enabled = false, onClick = {})
            }
        }
    }
}

@Composable
private fun NoUniversalFilesContent(onOpenAdvancedWizard: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SignalCyan.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "Bu Flipper'da evrensel kumanda dosyası (tv.ir/ac.ir) bulunamadı.",
                color = SignalCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = "Markanıza göre kurulumu yapan yerleşik IR kütüphanesini kullanarak hemen " +
                    "kontrol kurabilirsiniz.",
                color = SignalCyan.copy(alpha = 0.7f),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            Button(
                onClick = onOpenAdvancedWizard,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = SignalCyan, contentColor = CyberBg)
            ) {
                Text("MARKA SEÇ VE KUR", fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = "TUŞ TAKIMI (ÖNİZLEME)",
            color = TelemetryGreen.copy(alpha = 0.45f),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 10.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(OFFLINE_KEYPAD_LABELS) { label ->
                RemoteButton(label = label, enabled = false, onClick = {})
            }
        }
    }
}

@Composable
private fun LoadedContent(
    state: State.Loaded,
    sendingProgress: SendingProgress?,
    onButtonPress: (UniversalSource, UniversalButton) -> Unit,
    onCancelSending: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (sendingProgress != null) {
            SendingBanner(progress = sendingProgress, onCancel = onCancelSending)
        }
        state.buttonsBySource.forEach { (source, buttons) ->
            Text(
                text = source.displayName,
                color = TelemetryGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 10.dp)
            )
            RemoteButtonsGrid(
                buttons = buttons.toList(),
                isSending = sendingProgress != null,
                onButtonPress = { button -> onButtonPress(source, button) }
            )
        }
    }
}

@Composable
private fun SendingBanner(progress: SendingProgress, onCancel: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SignalCyan.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            color = SignalCyan,
            modifier = Modifier.height(16.dp)
        )
        Text(
            text = "${progress.buttonName}: ${progress.sent}/${progress.total} sinyal",
            color = SignalCyan,
            modifier = Modifier.padding(start = 10.dp)
        )
        Text(
            text = "DURDUR",
            color = CriticalRed,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickableRipple(onClick = onCancel)
        )
    }
}

@Composable
private fun RemoteButtonsGrid(
    buttons: List<UniversalButton>,
    isSending: Boolean,
    onButtonPress: (UniversalButton) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(buttons) { button ->
            RemoteButton(
                label = buttonLabel(button.name),
                enabled = !isSending,
                onClick = { onButtonPress(button) }
            )
        }
    }
}

@Composable
private fun RemoteButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(CyberPanel, CircleShape)
            .clickableRipple(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) TelemetryGreen else CyberFrame,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

private fun buttonLabel(name: String): String = when (name.lowercase()) {
    "power" -> "GÜÇ"
    "mute" -> "SESSİZ"
    "vol_up" -> "SES +"
    "vol_dn", "vol_down" -> "SES -"
    "ch_next" -> "KANAL +"
    "ch_prev" -> "KANAL -"
    else -> name.uppercase()
}
