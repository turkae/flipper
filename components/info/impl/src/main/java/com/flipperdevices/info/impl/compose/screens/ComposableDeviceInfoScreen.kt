package com.flipperdevices.info.impl.compose.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.ComponentContext
import com.flipperdevices.bridge.connection.feature.protocolversion.model.FlipperSupportedState
import com.flipperdevices.core.preference.pb.HardwareColor
import com.flipperdevices.core.ui.ktx.elements.SwipeRefresh
import com.flipperdevices.core.ui.theme.LocalPallet
import com.flipperdevices.core.ui.theme.LocalPalletV2
import com.flipperdevices.core.ui.theme.composable.getThemedFlipperPallet
import com.flipperdevices.core.ui.theme.composable.pallet.getThemedFlipperPalletV2
import com.flipperdevices.deeplink.model.Deeplink
import com.flipperdevices.info.impl.compose.elements.ComposableCommandCenterHeader
import com.flipperdevices.info.impl.compose.elements.ComposableConnectedDeviceActionCard
import com.flipperdevices.info.impl.compose.elements.ComposableFirmwareUpdate
import com.flipperdevices.info.impl.compose.elements.ComposablePairDeviceActionCard
import com.flipperdevices.info.impl.compose.elements.ComposableQuickActionsCard
import com.flipperdevices.info.impl.compose.elements.ComposableTerminalTicker
import com.flipperdevices.info.impl.compose.info.ComposableInfoCard
import com.flipperdevices.info.impl.model.DeviceStatus
import com.flipperdevices.info.impl.model.FlipperBasicInfo
import com.flipperdevices.info.impl.viewmodel.ConnectViewModel
import com.flipperdevices.updater.api.UpdaterCardApi
import com.flipperdevices.updater.model.FlipperUpdateState
import com.flipperdevices.updater.model.UpdateRequest

private val CyberBackground = Color(0xFF05080A)

/**
 * "Komuta Merkezi" ana ekranı: Flipper'ın varsayılan turuncu arayüzü yerine
 * sade, koyu/neon temalı bir kontrol paneli. Her kart aynı işlevi görmeye
 * devam eder — Flipper tarafındaki hiçbir özellik kaldırılmadı, sadece
 * tek dokunuşla erişilebilir hale getirildi ve görsel olarak sadeleştirildi.
 *
 * Tema, sistem ayarından bağımsız olarak koyu/siber palete zorlanır.
 */
@Composable
@Suppress("NonSkippableComposable", "LongMethod")
fun ComposableDeviceInfoScreen(
    updaterCardApi: UpdaterCardApi,
    componentContext: ComponentContext,
    deeplink: Deeplink.BottomBar.DeviceTab.WebUpdate?,
    deviceStatus: DeviceStatus,
    scrollState: ScrollState,
    connectViewModel: ConnectViewModel,
    hardwareColor: HardwareColor,
    supportedState: FlipperSupportedState,
    updateState: FlipperUpdateState,
    deviceInfo: FlipperBasicInfo,
    onOpenFullDeviceInfo: () -> Unit,
    onOpenOptions: () -> Unit,
    hasAlarm: Boolean,
    alarmOnFlipper: () -> Unit,
    onOpenRemoteControl: () -> Unit,
    onStartUpdateRequest: (UpdateRequest) -> Unit,
    onOpenInfraredQuick: () -> Unit,
    onOpenCyberToolsQuick: () -> Unit,
    onOpenArchiveQuick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var refreshRequested: Boolean by remember { mutableStateOf(false) }
    val synchronizationState by connectViewModel.synchronizationState.collectAsState()

    val darkPallet = getThemedFlipperPallet(isLight = false)
    val darkPalletV2 = getThemedFlipperPalletV2(isLight = false)

    CompositionLocalProvider(
        LocalPallet provides darkPallet,
        LocalPalletV2 provides darkPalletV2,
    ) {
        MaterialTheme(colors = darkColors()) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(CyberBackground)
                    .statusBarsPadding()
            ) {
                // Sabit (pinned) üst telemetri paneli: içerik kaydırıldığında
                // durum çubuğunun altına kaymaz, her zaman görünür kalır.
                ComposableCommandCenterHeader(deviceStatus, connectViewModel, deviceInfo)
                SwipeRefresh(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    onRefresh = { refreshRequested = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CyberBackground)
                            .verticalScroll(scrollState)
                    ) {
                        ComposableQuickActionsCard(
                            modifier = Modifier.padding(top = 14.dp),
                            onOpenInfraredQuick = onOpenInfraredQuick,
                            onOpenCyberToolsQuick = onOpenCyberToolsQuick,
                            onOpenScreenStreaming = onOpenRemoteControl,
                            onOpenOptions = onOpenOptions,
                            onOpenArchiveQuick = onOpenArchiveQuick,
                            onOpenDeviceManagementQuick = onOpenFullDeviceInfo
                        )
                        if (deeplink != null) {
                            // Harici bir "web update" bağlantısından gelindiyse bellenim
                            // güncelleme kartını burada göster; aksi halde bu dev kutu artık
                            // ana ekranda değil, Cihaz Yönetimi ekranında yer alıyor.
                            updaterCardApi.ComposableUpdaterCard(
                                modifier = Modifier.padding(top = 14.dp),
                                onStartUpdateRequest = onStartUpdateRequest,
                                requestRefresh = refreshRequested,
                                onRefreshRequestExecute = { refreshRequested = false },
                                deeplink = deeplink,
                                componentContext = componentContext
                            )
                        }
                        ComposableFirmwareUpdate(
                            modifier = Modifier.padding(top = 14.dp),
                            supportedState = supportedState
                        )
                        ComposableInfoCard(
                            modifier = Modifier.padding(top = 14.dp),
                            onOpenFullDeviceInfo = onOpenFullDeviceInfo,
                            deviceStatus = deviceStatus,
                            updateState = updateState,
                            firmwareUpdateState = supportedState,
                            deviceInfo = deviceInfo
                        )
                        ComposableConnectedDeviceActionCard(
                            modifier = Modifier.padding(top = 14.dp),
                            deviceStatus = deviceStatus,
                            supportedState = supportedState,
                            requestSynchronize = connectViewModel::requestSynchronize,
                            alarmOnFlipper = alarmOnFlipper,
                            hasAlarm = hasAlarm
                        )
                        ComposablePairDeviceActionCard(
                            modifier = Modifier.padding(top = 14.dp, bottom = 14.dp),
                            deviceStatus = deviceStatus,
                            connectViewModel = connectViewModel
                        )
                    }
                }
                ComposableTerminalTicker(
                    deviceStatus = deviceStatus,
                    synchronizationState = synchronizationState,
                    deviceInfo = deviceInfo
                )
            }
        }
    }
}
