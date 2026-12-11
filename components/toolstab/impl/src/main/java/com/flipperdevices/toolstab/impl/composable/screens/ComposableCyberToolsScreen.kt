package com.flipperdevices.toolstab.impl.composable.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private val NeonGreen = Color(0xFF39FF88)
private val NeonCyan = Color(0xFF32E8FF)
private val CyberBg = Color(0xFF0B0F10)
private val CyberCard = Color(0xFF11181A)

/**
 * Tek dokunuşla BadUSB (USB/BT) ve WiFi Marauder başlatma ekranı.
 *
 * BadUSB: Flipper'daki "Bad KB" uygulamasını, önceden kayıtlı bir script
 * dosyasıyla uzaktan başlatır (RPC app-start). BLE modu kullanmak için
 * Flipper üzerinde önceden bir kez eşleştirme (pairing) yapılmış olmalı.
 *
 * WiFi Marauder: Flipper'a takılı WiFi Dev Board'da çalışan companion
 * uygulamasını başlatır. Uygulamanın tam adı, yüklediğiniz companion
 * sürümüne göre değişebilir; varsayılanı deneyin, çalışmazsa düzenleyin.
 */
@Composable
fun ComposableCyberToolsScreen(
    onBack: () -> Unit,
    onLaunch: suspend (appName: String, args: String) -> Result<Unit>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CyberBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        CyberTopBar(onBack = onBack)

        BadUsbSection(onLaunch = onLaunch)

        Divider(color = NeonGreen.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 16.dp))

        MarauderSection(onLaunch = onLaunch)
    }
}

@Composable
private fun CyberTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("‹ GERİ", color = NeonGreen)
        }
    }
    Text(
        text = "SİBER ARAÇLAR",
        color = NeonGreen,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Text(
        text = "Tek dokunuşla BadUSB ve WiFi Marauder başlat",
        color = NeonGreen.copy(alpha = 0.55f),
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
private fun CyberSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        backgroundColor = CyberCard,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = NeonCyan, fontWeight = FontWeight.Bold)
            Text(subtitle, color = NeonCyan.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 12.dp))
            content()
        }
    }
}

@Composable
private fun cyberTextFieldColors() = TextFieldDefaults.outlinedTextFieldColors(
    textColor = NeonGreen,
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = NeonGreen.copy(alpha = 0.4f),
    cursorColor = NeonGreen,
    focusedLabelColor = NeonGreen,
    unfocusedLabelColor = NeonGreen.copy(alpha = 0.5f),
)

@Composable
private fun BadUsbSection(
    onLaunch: suspend (String, String) -> Result<Unit>,
) {
    var scriptPath by remember { mutableStateOf("/ext/badusb/script.txt") }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    CyberSectionCard(
        title = "⚡ BADUSB (USB / BT)",
        subtitle = "Flipper'daki Bad KB uygulamasını çalıştırır. BLE modu için önce Flipper'da eşleştirme yapın."
    ) {
        OutlinedTextField(
            value = scriptPath,
            onValueChange = { scriptPath = it },
            label = { Text("Script yolu (Flipper SD kartında)") },
            singleLine = true,
            colors = cyberTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        status = "Başlatılıyor…"
                        val result = onLaunch("Bad KB", scriptPath)
                        status = if (result.isSuccess) "Başlatıldı ✔" else "Hata: ${result.exceptionOrNull()?.message}"
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
            ) { Text("▶ ÇALIŞTIR") }
        }
        status?.let {
            Text(it, color = NeonGreen.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun MarauderSection(
    onLaunch: suspend (String, String) -> Result<Unit>,
) {
    var appName by remember { mutableStateOf("WiFi Marauder") }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    CyberSectionCard(
        title = "📡 WIFI MARAUDER",
        subtitle = "WiFi Dev Board'daki companion uygulamasını başlatır. Uygulama adı sürüme göre değişebilir."
    ) {
        OutlinedTextField(
            value = appName,
            onValueChange = { appName = it },
            label = { Text("Uygulama adı (Flipper'da kurulu)") },
            singleLine = true,
            colors = cyberTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        status = "Başlatılıyor…"
                        val result = onLaunch(appName, "")
                        status = if (result.isSuccess) "Başlatıldı ✔" else "Hata: ${result.exceptionOrNull()?.message}"
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonCyan, contentColor = CyberBg)
            ) { Text("▶ BAŞLAT") }
        }
        status?.let {
            Text(it, color = NeonCyan.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
        }
        Text(
            text = "Saldırıyı (ör. deauth) başlatmak için Flipper ekranındaki Marauder menüsünü kullanın. " +
                "Yalnızca kendi ağınızda/izniniz olan ortamlarda kullanın.",
            color = NeonCyan.copy(alpha = 0.45f),
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}
