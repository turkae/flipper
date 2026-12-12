package com.flipperdevices.toolstab.impl.composable.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioInputPull
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioPin
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioPinMode
import com.flipperdevices.bridge.dao.api.model.FlipperKey
import com.flipperdevices.rootscreen.api.LocalRootNavigation
import com.flipperdevices.rootscreen.model.RootScreenConfig
import com.flipperdevices.toolstab.impl.badusb.DuckyScriptValidator
import com.flipperdevices.toolstab.impl.badusb.DuckyScriptTemplates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NeonGreen = Color(0xFF39FF88)
private val NeonCyan = Color(0xFF32E8FF)
private val CyberBg = Color(0xFF0B0F10)
private val CyberCard = Color(0xFF11181A)

private enum class CyberToolsTab(val label: String) {
    ALL("TÜMÜ"),
    BADUSB("BADUSB / KB"),
    SUB_GHZ("SUB-GHZ"),
    NFC_RFID("NFC / RFID"),
    MARAUDER("MARAUDER"),
    GPIO_IBUTTON("GPIO & IBUTTON"),
    MFKEY32("MFKEY32")
}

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
    onOpenFileManager: () -> Unit = {},
    onOpenMfKey32: () -> Unit = {},
    onOpenRemoteControls: () -> Unit = {},
    onUploadScript: suspend (pathOnFlipper: String, content: String) -> Result<Unit> = { _, _ ->
        Result.failure(IllegalStateException("Desteklenmiyor"))
    },
    gpioApi: GpioPanelApi? = null,
    iButtonKeysFlow: Flow<List<FlipperKey>> = emptyFlow(),
    iButtonEmulateButton: @Composable (FlipperKey) -> Unit = {},
    nfcKeysFlow: Flow<List<FlipperKey>> = emptyFlow(),
    nfcEmulateButton: @Composable (FlipperKey) -> Unit = {},
    rfidKeysFlow: Flow<List<FlipperKey>> = emptyFlow(),
    rfidEmulateButton: @Composable (FlipperKey) -> Unit = {},
    subGhzKeysFlow: Flow<List<FlipperKey>> = emptyFlow(),
    subGhzEmulateButton: @Composable (FlipperKey) -> Unit = {},
    onListBadUsbScripts: suspend () -> Result<List<String>> = {
        Result.failure(IllegalStateException("Desteklenmiyor"))
    },
) {
    val rootNavigation = LocalRootNavigation.current
    val onShowFlipperScreen = { rootNavigation.push(RootScreenConfig.ScreenStreaming) }
    var selectedTab by remember { mutableStateOf(CyberToolsTab.ALL) }

    val iButtonKeys by iButtonKeysFlow.collectAsState(initial = emptyList())
    val nfcKeys by nfcKeysFlow.collectAsState(initial = emptyList())
    val rfidKeys by rfidKeysFlow.collectAsState(initial = emptyList())
    val subGhzKeys by subGhzKeysFlow.collectAsState(initial = emptyList())

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CyberBg)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            CyberTopBar(onBack = onBack)
        }

        CyberToolsTabRow(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (selectedTab) {
                CyberToolsTab.ALL -> CyberToolsOverview(
                    subGhzCount = subGhzKeys.size,
                    nfcRfidCount = nfcKeys.size + rfidKeys.size,
                    iButtonCount = iButtonKeys.size,
                    gpioAvailable = gpioApi != null,
                    onSelectTab = { selectedTab = it },
                    onOpenRemoteControls = onOpenRemoteControls
                )

                CyberToolsTab.BADUSB -> BadUsbSection(
                    onLaunch = onLaunch,
                    onOpenFileManager = onOpenFileManager,
                    onUploadScript = onUploadScript,
                    onListScripts = onListBadUsbScripts,
                    onShowFlipperScreen = onShowFlipperScreen
                )

                CyberToolsTab.MARAUDER -> MarauderSection(
                    onLaunch = onLaunch,
                    onShowFlipperScreen = onShowFlipperScreen
                )

                CyberToolsTab.SUB_GHZ -> SubGhzSection(
                    onLaunch = onLaunch,
                    keysFlow = subGhzKeysFlow,
                    emulateButton = subGhzEmulateButton,
                    onShowFlipperScreen = onShowFlipperScreen
                )

                CyberToolsTab.NFC_RFID -> Column {
                    NfcRfidSection(
                        title = "📶 NFC",
                        readLaunchAppName = "NFC",
                        onLaunch = onLaunch,
                        keysFlow = nfcKeysFlow,
                        emulateButton = nfcEmulateButton
                    )
                    Divider(color = NeonGreen.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 16.dp))
                    NfcRfidSection(
                        title = "📶 RFID (125 kHz)",
                        readLaunchAppName = "125 kHz RFID",
                        onLaunch = onLaunch,
                        keysFlow = rfidKeysFlow,
                        emulateButton = rfidEmulateButton
                    )
                }

                CyberToolsTab.GPIO_IBUTTON -> Column {
                    IButtonSection(
                        onLaunch = onLaunch,
                        keysFlow = iButtonKeysFlow,
                        emulateButton = iButtonEmulateButton
                    )
                    if (gpioApi != null) {
                        Divider(
                            color = NeonGreen.copy(alpha = 0.15f),
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                        GpioSection(gpioApi = gpioApi)
                    }
                }

                CyberToolsTab.MFKEY32 -> MfKey32LauncherSection(onOpenMfKey32 = onOpenMfKey32)
            }
        }
    }
}

@Composable
private fun CyberToolsTabRow(selectedTab: CyberToolsTab, onTabSelected: (CyberToolsTab) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CyberToolsTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            Box(
                modifier = Modifier
                    .background(
                        if (isSelected) NeonGreen.copy(alpha = 0.15f) else CyberCard,
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        BorderStroke(1.dp, if (isSelected) NeonGreen else NeonCyan.copy(alpha = 0.2f)),
                        RoundedCornerShape(6.dp)
                    )
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = tab.label,
                    color = if (isSelected) NeonGreen else NeonCyan.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun CyberToolsOverview(
    subGhzCount: Int,
    nfcRfidCount: Int,
    iButtonCount: Int,
    gpioAvailable: Boolean,
    onSelectTab: (CyberToolsTab) -> Unit,
    onOpenRemoteControls: () -> Unit
) {
    Column {
        OverviewRow(
            OverviewCardSpec("⚡ BADUSB / KB", "DuckyScript • Canlı Ekran", CyberToolsTab.BADUSB),
            OverviewCardSpec("📡 MARAUDER", "ESP32 • Canlı HUD", CyberToolsTab.MARAUDER),
            onSelectTab = onSelectTab
        )
        OverviewRow(
            OverviewCardSpec("📶 SUB-GHZ", "$subGhzCount kayıt", CyberToolsTab.SUB_GHZ),
            OverviewCardSpec("📶 NFC / RFID", "$nfcRfidCount kayıt", CyberToolsTab.NFC_RFID),
            onSelectTab = onSelectTab
        )
        OverviewRow(
            OverviewCardSpec(
                "🔧 GPIO & IBUTTON",
                "$iButtonCount iButton" + if (gpioAvailable) " • 8 pin" else "",
                CyberToolsTab.GPIO_IBUTTON
            ),
            OverviewCardSpec("🔑 MFKEY32", "UID/Nonce'dan anahtar hesapla", CyberToolsTab.MFKEY32),
            onSelectTab = onSelectTab
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OverviewCard(
                OverviewCardSpec("📺 KUMANDA KÜTÜPHANESİ", "Marka bazlı IR kurulumu", CyberToolsTab.ALL),
                modifier = Modifier.weight(1f),
                onClick = onOpenRemoteControls
            )
            Box(modifier = Modifier.weight(1f))
        }
    }
}

private data class OverviewCardSpec(val title: String, val subtitle: String, val tab: CyberToolsTab)

@Composable
private fun OverviewRow(
    first: OverviewCardSpec,
    second: OverviewCardSpec?,
    onSelectTab: (CyberToolsTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OverviewCard(first, modifier = Modifier.weight(1f), onClick = { onSelectTab(first.tab) })
        if (second != null) {
            OverviewCard(second, modifier = Modifier.weight(1f), onClick = { onSelectTab(second.tab) })
        } else {
            Box(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun OverviewCard(spec: OverviewCardSpec, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        backgroundColor = CyberCard,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f)),
        elevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = spec.title,
                color = NeonGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.subtitle,
                color = NeonCyan.copy(alpha = 0.6f),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Thin wrapper so the UI layer doesn't need to depend on Result<T> plumbing
 * details of FGpioFeatureApi directly inside the composable file.
 */
interface GpioPanelApi {
    suspend fun setPinMode(pin: FGpioPin, mode: FGpioPinMode): Result<Unit>
    suspend fun setInputPull(pin: FGpioPin, pull: FGpioInputPull): Result<Unit>
    suspend fun readPin(pin: FGpioPin): Result<Boolean>
    suspend fun writePin(pin: FGpioPin, value: Boolean): Result<Unit>
}

@Composable
private fun MfKey32LauncherSection(onOpenMfKey32: () -> Unit) {
    CyberSectionCard(
        title = "🔑 MFKEY32",
        subtitle = "Mifare Classic okuyucudan toplanan nonce/UID verilerinden şifreleme " +
            "anahtarlarını hesaplar. Tam akış (dosya seçimi, hesaplama, sonuç listesi) " +
            "kendi ekranında açılır."
    ) {
        Button(
            onClick = onOpenMfKey32,
            colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
        ) { Text("▶ MFKEY32 EKRANINI AÇ") }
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

private data class BadUsbHistoryEntry(
    val time: String,
    val scriptPath: String,
    val message: String,
    val isSuccess: Boolean,
)

private val historyTimeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

@Composable
private fun BadUsbSection(
    onLaunch: suspend (String, String) -> Result<Unit>,
    onOpenFileManager: () -> Unit,
    onUploadScript: suspend (String, String) -> Result<Unit>,
    onListScripts: suspend () -> Result<List<String>>,
    onShowFlipperScreen: () -> Unit,
) {
    var scriptPath by remember { mutableStateOf("/ext/badusb/script.txt") }
    var scriptContent by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var issues by remember { mutableStateOf<List<DuckyScriptValidator.Issue>>(emptyList()) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf<List<BadUsbHistoryEntry>>(emptyList()) }
    var existingScripts by remember { mutableStateOf<List<String>>(emptyList()) }
    var scriptsError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun refreshScripts() {
        scope.launch {
            onListScripts().fold(
                onSuccess = { existingScripts = it; scriptsError = null },
                onFailure = { scriptsError = it.message }
            )
        }
    }

    fun addHistory(message: String, isSuccess: Boolean) {
        history = (
            listOf(
                BadUsbHistoryEntry(
                    time = historyTimeFormat.format(Date()),
                    scriptPath = scriptPath,
                    message = message,
                    isSuccess = isSuccess
                )
            ) + history
            ).take(10)
    }

    fun runOnFlipper() {
        scope.launch {
            status = "Başlatılıyor…"
            val result = onLaunch("Bad KB", scriptPath)
            val message = if (result.isSuccess) "Başlatıldı ✔" else "Hata: ${result.exceptionOrNull()?.message}"
            status = message
            addHistory(message, result.isSuccess)
        }
    }

    LaunchedEffect(Unit) { refreshScripts() }

    CyberSectionCard(
        title = "⚡ BADUSB (USB / BT)",
        subtitle = "Flipper'daki Bad KB uygulamasını çalıştırır. BLE modu için önce Flipper'da eşleştirme yapın. " +
            "Yalnızca sahip olduğunuz veya test etmeye yetkili olduğunuz cihazlarda kullanın."
    ) {
        TextButton(onClick = onShowFlipperScreen, modifier = Modifier.padding(bottom = 4.dp)) {
            Text(
                "📺 FLIPPER EKRANINI GÖSTER (eşleştirme / hedef seçimi için)",
                color = NeonCyan
            )
        }

        Text(
            text = "/ext/badusb İÇİNDEKİ SCRIPTLER",
            color = NeonGreen.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )
        if (existingScripts.isEmpty() && scriptsError == null) {
            Text(
                "Henüz script bulunamadı veya liste yüklenemedi.",
                color = NeonGreen.copy(alpha = 0.4f)
            )
        }
        scriptsError?.let {
            Text("Liste alınamadı: $it", color = Color(0xFFFF6B6B).copy(alpha = 0.8f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            existingScripts.forEach { path ->
                OutlinedButton(onClick = { scriptPath = path }) {
                    Text(
                        path.substringAfterLast('/'),
                        color = if (scriptPath == path) NeonGreen else NeonGreen.copy(alpha = 0.5f)
                    )
                }
            }
            TextButton(onClick = { refreshScripts() }) { Text("↻", color = NeonCyan) }
        }

        OutlinedTextField(
            value = scriptPath,
            onValueChange = { scriptPath = it },
            label = { Text("Script yolu (Flipper SD kartında)") },
            singleLine = true,
            colors = cyberTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "HAZIR ŞABLONLAR",
            color = NeonGreen.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DuckyScriptTemplates.all.chunked(2).forEach { rowTemplates ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowTemplates.forEach { template ->
                        OutlinedButton(
                            onClick = {
                                scriptContent = template.script
                                issues = emptyList()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                template.label,
                                color = NeonCyan,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "SCRIPT İÇERİĞİ (Ducky Script)",
            color = NeonGreen.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        OutlinedTextField(
            value = scriptContent,
            onValueChange = {
                scriptContent = it
                issues = emptyList()
            },
            label = { Text("Örn: GUI r / DELAY 500 / STRING notepad / ENTER") },
            colors = cyberTextFieldColors(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp)
        )

        val badUsbButtonContentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

        Row(
            modifier = Modifier.padding(top = 10.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { issues = DuckyScriptValidator.validate(scriptContent) },
                contentPadding = badUsbButtonContentPadding,
                modifier = Modifier.weight(1f)
            ) {
                Text("✓ DENETLE", color = NeonCyan, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }

            Button(
                onClick = {
                    val validationIssues = DuckyScriptValidator.validate(scriptContent)
                    issues = validationIssues
                    if (validationIssues.isEmpty()) {
                        scope.launch {
                            status = "Flipper'a yükleniyor…"
                            val uploadResult = onUploadScript(scriptPath, scriptContent)
                            if (uploadResult.isSuccess) {
                                status = "Yüklendi ✔ — çalıştırmak için onaylayın"
                                addHistory("Yüklendi: $scriptPath", true)
                                refreshScripts()
                                showConfirmDialog = true
                            } else {
                                val message = "Yükleme hatası: ${uploadResult.exceptionOrNull()?.message}"
                                status = message
                                addHistory(message, false)
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonCyan, contentColor = CyberBg),
                contentPadding = badUsbButtonContentPadding,
                modifier = Modifier.weight(1f)
            ) {
                Text("⬆ YÜKLE", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }

        Row(
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showConfirmDialog = true },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg),
                contentPadding = badUsbButtonContentPadding,
                modifier = Modifier.weight(1f)
            ) {
                Text("▶ ÇALIŞTIR", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }

            Button(
                onClick = {
                    val validationIssues = DuckyScriptValidator.validate(scriptContent)
                    issues = validationIssues
                    if (validationIssues.isEmpty()) {
                        scope.launch {
                            status = "Flipper'a yükleniyor…"
                            val uploadResult = onUploadScript(scriptPath, scriptContent)
                            if (uploadResult.isSuccess) {
                                refreshScripts()
                                runOnFlipper()
                            } else {
                                val message = "Yükleme hatası: ${uploadResult.exceptionOrNull()?.message}"
                                status = message
                                addHistory(message, false)
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg),
                contentPadding = badUsbButtonContentPadding,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "▶ KAYDET & ÇALIŞTIR",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (issues.isNotEmpty()) {
            Column(Modifier.padding(top = 10.dp)) {
                Text(
                    text = "SÖZDİZİMİ UYARILARI (${issues.size})",
                    color = Color(0xFFFF6B6B),
                    fontWeight = FontWeight.Bold
                )
                issues.forEach { issue ->
                    Text(
                        text = if (issue.lineNumber > 0) {
                            "Satır ${issue.lineNumber}: ${issue.message}"
                        } else {
                            issue.message
                        },
                        color = Color(0xFFFF6B6B).copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        TextButton(onClick = onOpenFileManager, modifier = Modifier.padding(top = 10.dp)) {
            Text("📁 DOSYA YÖNETİMİ (/ext/badusb)", color = NeonCyan)
        }

        status?.let {
            Text(it, color = NeonGreen.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
        }

        if (history.isNotEmpty()) {
            Column(Modifier.padding(top = 14.dp)) {
                Text(
                    text = "İŞLEM GEÇMİŞİ",
                    color = NeonGreen.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                history.forEach { entry ->
                    Text(
                        text = "${entry.time} — ${entry.message}",
                        color = if (entry.isSuccess) {
                            NeonGreen.copy(alpha = 0.6f)
                        } else {
                            Color(0xFFFF6B6B).copy(alpha = 0.7f)
                        },
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            backgroundColor = CyberCard,
            title = { Text("BadUSB script'ini çalıştır?", color = NeonGreen) },
            text = {
                Text(
                    "\"$scriptPath\" Flipper'da çalıştırılacak. Bunu yalnızca sahip olduğunuz veya " +
                        "test etmeye yetkili olduğunuz cihazlarda yapın.",
                    color = NeonGreen.copy(alpha = 0.8f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        runOnFlipper()
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
                ) { Text("ONAYLA VE ÇALIŞTIR") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("VAZGEÇ", color = NeonGreen.copy(alpha = 0.6f))
                }
            }
        )
    }
}

@Composable
private fun MarauderSection(
    onLaunch: suspend (String, String) -> Result<Unit>,
    onShowFlipperScreen: () -> Unit,
) {
    var appName by remember { mutableStateOf("WiFi Marauder") }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    CyberSectionCard(
        title = "📡 WIFI MARAUDER",
        subtitle = "WiFi Dev Board'daki companion uygulamasını başlatır. Uygulama adı sürüme göre değişebilir."
    ) {
        TextButton(onClick = onShowFlipperScreen, modifier = Modifier.padding(bottom = 4.dp)) {
            Text(
                "📺 FLIPPER EKRANINI GÖSTER (canlı HUD + D-Pad ile uzaktan kumanda)",
                color = NeonCyan
            )
        }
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

@Composable
private fun IButtonSection(
    onLaunch: suspend (String, String) -> Result<Unit>,
    keysFlow: Flow<List<FlipperKey>>,
    emulateButton: @Composable (FlipperKey) -> Unit,
) {
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val keys by keysFlow.collectAsState(initial = emptyList())

    CyberSectionCard(
        title = "🔑 I-BUTTON",
        subtitle = "Cihazdaki iButton okuyucuyu başlatın veya kayıtlı anahtarları emüle edin."
    ) {
        Button(
            onClick = {
                scope.launch {
                    status = "Başlatılıyor…"
                    val result = onLaunch("iButton", "")
                    status = if (result.isSuccess) {
                        "Flipper'da iButton uygulaması açıldı ✔"
                    } else {
                        "Hata: ${result.exceptionOrNull()?.message}"
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
        ) { Text("📟 CİHAZDAN OKU") }
        status?.let {
            Text(it, color = NeonGreen.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
        }

        if (keys.isEmpty()) {
            Text(
                text = "Henüz kayıtlı iButton anahtarı yok. Yukarıdaki butonla Flipper'ın okuyucusunu " +
                    "açıp bir anahtar okutun, senkronize olduktan sonra burada listelenecek.",
                color = NeonGreen.copy(alpha = 0.45f),
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            Text(
                text = "KAYITLI ANAHTARLAR",
                color = NeonGreen.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
            )
            keys.forEach { key ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = key.path.nameWithoutExtension,
                        color = NeonGreen,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    emulateButton(key)
                }
            }
        }
    }
}

@Composable
private fun SubGhzSection(
    onLaunch: suspend (String, String) -> Result<Unit>,
    keysFlow: Flow<List<FlipperKey>>,
    emulateButton: @Composable (FlipperKey) -> Unit,
    onShowFlipperScreen: () -> Unit,
) {
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val keys by keysFlow.collectAsState(initial = emptyList())

    CyberSectionCard(
        title = "📶 SUB-GHZ TAKTİK MERKEZİ",
        subtitle = "Kayıtlı .sub sinyallerini tek dokunuşla yayınlayın. Frekans Analizörü ve " +
            "Oku/Oku RAW modları Flipper'ın kendi Sub-GHz menüsündedir; aşağıdaki butonla uygulamayı " +
            "açıp canlı ekran üzerinden telefondan seçebilirsiniz."
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        status = "Başlatılıyor…"
                        val result = onLaunch("Sub-GHz", "")
                        status = if (result.isSuccess) {
                            "Flipper'da Sub-GHz uygulaması açıldı ✔"
                        } else {
                            "Hata: ${result.exceptionOrNull()?.message}"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
            ) { Text("▶ UYGULAMAYI AÇ") }
            TextButton(onClick = onShowFlipperScreen) {
                Text("📺 CANLI EKRAN", color = NeonCyan)
            }
        }
        status?.let {
            Text(it, color = NeonGreen.copy(alpha = 0.8f), modifier = Modifier.padding(bottom = 8.dp))
        }

        if (keys.isEmpty()) {
            Text(
                text = "Henüz senkronize edilmiş Sub-GHz (.sub) kaydı yok.",
                color = NeonGreen.copy(alpha = 0.45f)
            )
        } else {
            Text(
                text = "KAYITLI SİNYALLER",
                color = NeonGreen.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
            keys.forEach { key ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = key.path.nameWithoutExtension,
                        color = NeonGreen,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 8.dp).weight(1f)
                    )
                    emulateButton(key)
                }
            }
        }
    }
}

@Composable
private fun NfcRfidSection(
    title: String,
    readLaunchAppName: String,
    onLaunch: suspend (String, String) -> Result<Unit>,
    keysFlow: Flow<List<FlipperKey>>,
    emulateButton: @Composable (FlipperKey) -> Unit,
) {
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val keys by keysFlow.collectAsState(initial = emptyList())

    CyberSectionCard(
        title = title,
        subtitle = "Kayıtlı kartları UID/protokolüyle listeleyin. Emüle Et butonu durdurana kadar " +
            "aktif kalır - basılı tutmaya gerek yoktur."
    ) {
        Button(
            onClick = {
                scope.launch {
                    status = "Başlatılıyor…"
                    val result = onLaunch(readLaunchAppName, "")
                    status = if (result.isSuccess) {
                        "Flipper'da $readLaunchAppName uygulaması açıldı ✔"
                    } else {
                        "Hata: ${result.exceptionOrNull()?.message}"
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
        ) { Text("📟 KART OKU") }
        status?.let {
            Text(it, color = NeonGreen.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
        }

        if (keys.isEmpty()) {
            Text(
                text = "Henüz kayıtlı kart yok. Yukarıdaki butonla okuyucuyu açıp bir kart okutun, " +
                    "senkronize olduktan sonra burada listelenecek.",
                color = NeonGreen.copy(alpha = 0.45f),
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            Text(
                text = "KAYITLI KARTLAR",
                color = NeonGreen.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
            )
            keys.forEach { key ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = key.path.nameWithoutExtension,
                        color = NeonGreen,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 8.dp).weight(1f)
                    )
                    emulateButton(key)
                }
            }
        }
    }
}

private val GPIO_PINS = listOf(
    FGpioPin.PC0, FGpioPin.PC1, FGpioPin.PC3, FGpioPin.PB2,
    FGpioPin.PB3, FGpioPin.PA4, FGpioPin.PA6, FGpioPin.PA7
)

@Composable
private fun GpioSection(gpioApi: GpioPanelApi) {
    var selectedPin by remember { mutableStateOf(GPIO_PINS.first()) }
    var mode by remember { mutableStateOf<FGpioPinMode?>(null) }
    var pull by remember { mutableStateOf(FGpioInputPull.NONE) }
    var lastReadValue by remember { mutableStateOf<Boolean?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    CyberSectionCard(
        title = "🔌 GPIO",
        subtitle = "Flipper'ın harici pin başlığını doğrudan kontrol edin. " +
            "Pinler 3.3V mantık seviyesindedir ve 5V'a toleranslı DEĞİLDİR; " +
            "harici devrenizi kontrol etmeden ÇIKIŞ moduna almayın."
    ) {
        Text("PİN SEÇ", color = NeonCyan.copy(alpha = 0.6f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GPIO_PINS.take(4).forEach { pin ->
                PinChip(pin, selectedPin == pin) {
                    selectedPin = pin
                    mode = null
                    lastReadValue = null
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GPIO_PINS.drop(4).forEach { pin ->
                PinChip(pin, selectedPin == pin) {
                    selectedPin = pin
                    mode = null
                    lastReadValue = null
                }
            }
        }

        Text("MOD", color = NeonCyan.copy(alpha = 0.6f))
        Row(
            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        val result = gpioApi.setPinMode(selectedPin, FGpioPinMode.OUTPUT)
                        if (result.isSuccess) {
                            mode = FGpioPinMode.OUTPUT
                            status = "${selectedPin.name}: ÇIKIŞ moduna alındı"
                        } else {
                            status = "Hata: ${result.exceptionOrNull()?.message}"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (mode == FGpioPinMode.OUTPUT) NeonCyan else CyberCard,
                    contentColor = if (mode == FGpioPinMode.OUTPUT) CyberBg else NeonCyan
                )
            ) { Text("ÇIKIŞ") }
            Button(
                onClick = {
                    scope.launch {
                        val result = gpioApi.setPinMode(selectedPin, FGpioPinMode.INPUT)
                        if (result.isSuccess) {
                            mode = FGpioPinMode.INPUT
                            gpioApi.setInputPull(selectedPin, pull)
                            status = "${selectedPin.name}: GİRİŞ moduna alındı"
                        } else {
                            status = "Hata: ${result.exceptionOrNull()?.message}"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (mode == FGpioPinMode.INPUT) NeonCyan else CyberCard,
                    contentColor = if (mode == FGpioPinMode.INPUT) CyberBg else NeonCyan
                )
            ) { Text("GİRİŞ") }
        }

        if (mode == FGpioPinMode.OUTPUT) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            val result = gpioApi.writePin(selectedPin, true)
                            status = if (result.isSuccess) {
                                "${selectedPin.name} = YÜKSEK (1)"
                            } else {
                                "Hata: ${result.exceptionOrNull()?.message}"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
                ) { Text("YÜKSEK (1)") }
                Button(
                    onClick = {
                        scope.launch {
                            val result = gpioApi.writePin(selectedPin, false)
                            status = if (result.isSuccess) {
                                "${selectedPin.name} = DÜŞÜK (0)"
                            } else {
                                "Hata: ${result.exceptionOrNull()?.message}"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = CyberCard, contentColor = NeonGreen)
                ) { Text("DÜŞÜK (0)") }
            }
        } else if (mode == FGpioPinMode.INPUT) {
            Row(
                modifier = Modifier.padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    FGpioInputPull.NONE to "YOK",
                    FGpioInputPull.UP to "PULL-UP",
                    FGpioInputPull.DOWN to "PULL-DOWN"
                ).forEach { (pullOption, label) ->
                    OutlinedButton(
                        onClick = {
                            pull = pullOption
                            scope.launch { gpioApi.setInputPull(selectedPin, pullOption) }
                        }
                    ) {
                        Text(label, color = if (pull == pullOption) NeonCyan else NeonCyan.copy(alpha = 0.4f))
                    }
                }
            }
            Button(
                onClick = {
                    scope.launch {
                        val result = gpioApi.readPin(selectedPin)
                        lastReadValue = result.getOrNull()
                        status = if (result.isSuccess) {
                            "${selectedPin.name} okundu"
                        } else {
                            "Hata: ${result.exceptionOrNull()?.message}"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(backgroundColor = NeonCyan, contentColor = CyberBg)
            ) { Text("🔎 OKU") }
            lastReadValue?.let {
                Text(
                    text = "Değer: ${if (it) "YÜKSEK (1)" else "DÜŞÜK (0)"}",
                    color = NeonCyan,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        status?.let {
            Text(it, color = NeonCyan.copy(alpha = 0.8f), modifier = Modifier.padding(top = 10.dp))
        }
    }
}

@Composable
private fun PinChip(pin: FGpioPin, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(backgroundColor = NeonGreen, contentColor = CyberBg)
        ) { Text(pin.name) }
    } else {
        OutlinedButton(onClick = onClick) {
            Text(pin.name, color = NeonGreen.copy(alpha = 0.6f))
        }
    }
}
