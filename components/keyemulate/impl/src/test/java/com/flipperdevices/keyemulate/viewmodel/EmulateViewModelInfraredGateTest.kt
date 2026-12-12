package com.flipperdevices.keyemulate.viewmodel

import android.app.Application
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.test.core.app.ApplicationProvider
import com.flipperdevices.bridge.connection.config.api.model.FDeviceBaseModel
import com.flipperdevices.bridge.connection.feature.emulate.api.FEmulateFeatureApi
import com.flipperdevices.bridge.connection.feature.emulate.api.helpers.AppEmulateHelper
import com.flipperdevices.bridge.connection.feature.protocolversion.api.FVersionFeatureApi
import com.flipperdevices.bridge.connection.feature.protocolversion.model.FlipperSupportedState
import com.flipperdevices.bridge.connection.feature.provider.api.FFeatureProvider
import com.flipperdevices.bridge.connection.feature.provider.api.FFeatureStatus
import com.flipperdevices.bridge.connection.orchestrator.api.FDeviceOrchestrator
import com.flipperdevices.bridge.connection.orchestrator.api.model.FDeviceConnectStatus
import com.flipperdevices.bridge.connection.transport.common.api.FConnectedDeviceApi
import com.flipperdevices.bridge.synchronization.api.SynchronizationApi
import com.flipperdevices.bridge.synchronization.api.SynchronizationState
import com.flipperdevices.core.preference.pb.Settings
import com.flipperdevices.keyemulate.model.DisableButtonReason
import com.flipperdevices.keyemulate.model.EmulateButtonState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.time.Duration.Companion.seconds

/**
 * Regression test for the bug fixed in EmulateViewModel: the shared emulate button state
 * machine used to gate EVERY key type (Sub-GHz, NFC, RFID, iButton, Infrared) on
 * FEmulateFeatureApi.isInfraredEmulationSupported, which only reflects firmware support
 * for the infrared app. On firmware lacking infrared app-emulation support, this disabled
 * the emulate button for key types that don't need it at all.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.TIRAMISU])
class EmulateViewModelInfraredGateTest {

    private fun connectedState(): FDeviceConnectStatus.Connected {
        val device = mockk<FDeviceBaseModel>(relaxed = true)
        val deviceApi = mockk<FConnectedDeviceApi>(relaxed = true)
        val scope: CoroutineScope = CoroutineScope(SupervisorJob())
        return FDeviceConnectStatus.Connected(scope, device, deviceApi)
    }

    private fun mockFeatureProvider(infraredEmulationSupported: Boolean): FFeatureProvider {
        val versionFeatureApi = mockk<FVersionFeatureApi>(relaxed = true)
        every { versionFeatureApi.getSupportedStateFlow() } returns
            MutableStateFlow(FlipperSupportedState.READY)

        val emulateFeatureApi = mockk<FEmulateFeatureApi>(relaxed = true)
        every { emulateFeatureApi.isInfraredEmulationSupported } returns
            flowOf(infraredEmulationSupported)
        val appEmulateHelper = mockk<AppEmulateHelper>(relaxed = true)
        every { appEmulateHelper.appStateFlow() } returns emptyFlow()
        every { emulateFeatureApi.getAppEmulateHelper() } returns appEmulateHelper

        val fFeatureProvider = mockk<FFeatureProvider>()
        every { fFeatureProvider.get(FVersionFeatureApi::class) } returns
            flowOf(FFeatureStatus.Supported(versionFeatureApi))
        every { fFeatureProvider.get(FEmulateFeatureApi::class) } returns
            flowOf(FFeatureStatus.Supported(emulateFeatureApi))
        return fFeatureProvider
    }

    private fun mockOrchestrator(): FDeviceOrchestrator {
        val orchestrator = mockk<FDeviceOrchestrator>()
        every { orchestrator.getState() } returns MutableStateFlow(connectedState())
        return orchestrator
    }

    private fun mockSynchronizationApi(): SynchronizationApi {
        val synchronizationApi = mockk<SynchronizationApi>()
        every { synchronizationApi.getSynchronizationState() } returns
            MutableStateFlow(SynchronizationState.Finished)
        return synchronizationApi
    }

    private fun mockSettings(): DataStore<Settings> {
        val settings = mockk<DataStore<Settings>>()
        every { settings.data } returns flowOf(Settings())
        return settings
    }

    private suspend fun awaitNonLoading(viewModel: EmulateViewModel): EmulateButtonState =
        withTimeout(5.seconds) {
            viewModel.getEmulateButtonStateFlow().first { it !is EmulateButtonState.Loading }
        }

    @Test
    fun `sub-ghz, nfc, rfid and ibutton stay usable when infrared emulation is unsupported`() = runBlocking {
        val fFeatureProvider = mockFeatureProvider(infraredEmulationSupported = false)
        val application = ApplicationProvider.getApplicationContext<Application>()

        val simpleEmulateViewModel = SimpleEmulateViewModel(
            synchronizationApi = mockSynchronizationApi(),
            closeEmulateAppTaskHolder = mockk(relaxed = true),
            application = application,
            settings = mockSettings(),
            fFeatureProvider = fFeatureProvider,
            fDeviceOrchestrator = mockOrchestrator()
        )

        val subGhzViewModel = SubGhzViewModel(
            synchronizationApi = mockSynchronizationApi(),
            closeEmulateAppTaskHolder = mockk(relaxed = true),
            application = application,
            settings = mockSettings(),
            fFeatureProvider = fFeatureProvider,
            fDeviceOrchestrator = mockOrchestrator()
        )

        assertEquals(EmulateButtonState.Inactive()::class, awaitNonLoading(simpleEmulateViewModel)::class)
        assertEquals(EmulateButtonState.Inactive()::class, awaitNonLoading(subGhzViewModel)::class)
    }

    @Test
    fun `infrared emulate button is disabled when infrared emulation is unsupported`() = runBlocking {
        val fFeatureProvider = mockFeatureProvider(infraredEmulationSupported = false)
        val application = ApplicationProvider.getApplicationContext<Application>()

        val infraredViewModel = InfraredViewModel(
            synchronizationApi = mockSynchronizationApi(),
            closeEmulateAppTaskHolder = mockk(relaxed = true),
            application = application,
            settings = mockSettings(),
            fFeatureProvider = fFeatureProvider,
            fDeviceOrchestrator = mockOrchestrator()
        )

        val state = awaitNonLoading(infraredViewModel)
        assertEquals(EmulateButtonState.Disabled(DisableButtonReason.UPDATE_FLIPPER), state)
    }

    @Test
    fun `infrared emulate button is usable when infrared emulation is supported`() = runBlocking {
        val fFeatureProvider = mockFeatureProvider(infraredEmulationSupported = true)
        val application = ApplicationProvider.getApplicationContext<Application>()

        val infraredViewModel = InfraredViewModel(
            synchronizationApi = mockSynchronizationApi(),
            closeEmulateAppTaskHolder = mockk(relaxed = true),
            application = application,
            settings = mockSettings(),
            fFeatureProvider = fFeatureProvider,
            fDeviceOrchestrator = mockOrchestrator()
        )

        assertEquals(
            EmulateButtonState.Inactive()::class,
            awaitNonLoading(infraredViewModel)::class
        )
    }
}
