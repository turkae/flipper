package com.flipperdevices.toolstab.impl.api

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import com.flipperdevices.bridge.connection.feature.appstart.api.FAppStartFeatureApi
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioFeatureApi
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioInputPull
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioPin
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioPinMode
import com.flipperdevices.bridge.connection.feature.provider.api.FFeatureProvider
import com.flipperdevices.bridge.connection.feature.provider.api.getSync
import com.flipperdevices.bridge.connection.feature.emulate.api.model.EmulateConfig
import com.flipperdevices.bridge.connection.feature.storage.api.FStorageFeatureApi
import com.flipperdevices.bridge.connection.feature.storage.api.model.FileType
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import com.flipperdevices.bridge.dao.api.delegates.key.SimpleKeyApi
import com.flipperdevices.bridge.dao.api.model.FlipperKey
import com.flipperdevices.bridge.dao.api.model.FlipperKeyType
import com.flipperdevices.core.FlipperStorageProvider
import com.flipperdevices.keyemulate.api.KeyEmulateApi
import com.flipperdevices.toolstab.impl.composable.screens.ComposableCyberToolsScreen
import com.flipperdevices.toolstab.impl.composable.screens.GpioPanelApi
import com.flipperdevices.ui.decompose.ScreenDecomposeComponent
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import okio.Path.Companion.toPath
import okio.buffer

private const val BADUSB_FOLDER = "/ext/badusb"

class CyberToolsScreenDecomposeComponentImpl @AssistedInject constructor(
    @Assisted private val componentContext: ComponentContext,
    @Assisted private val onBack: () -> Unit,
    @Assisted private val onOpenFileManager: () -> Unit,
    @Assisted private val onOpenMfKey32: () -> Unit,
    @Assisted private val onOpenRemoteControls: () -> Unit,
    private val fFeatureProvider: FFeatureProvider,
    private val simpleKeyApi: SimpleKeyApi,
    private val keyEmulateApi: KeyEmulateApi,
    private val storageProvider: FlipperStorageProvider,
) : ScreenDecomposeComponent(componentContext) {

    private suspend fun uploadScript(pathOnFlipper: String, content: String): Result<Unit> {
        val api = fFeatureProvider.getSync<FStorageFeatureApi>()
            ?: return Result.failure(IllegalStateException("Flipper'a bağlı değil veya depolama desteklenmiyor"))
        return storageProvider.useTemporaryFile { tempPath ->
            storageProvider.fileSystem.sink(tempPath).buffer().use { sink ->
                sink.writeUtf8(content)
            }
            api.uploadApi().upload(pathOnFlipper = pathOnFlipper, fileOnAndroid = tempPath)
        }
    }

    private suspend fun listBadUsbScripts(): Result<List<String>> {
        val api = fFeatureProvider.getSync<FStorageFeatureApi>()
            ?: return Result.failure(IllegalStateException("Flipper'a bağlı değil veya depolama desteklenmiyor"))
        return api.listingApi().ls(BADUSB_FOLDER).mapCatching { items ->
            items.filter { it.fileType != FileType.DIR }
                .map { "$BADUSB_FOLDER/${it.fileName}" }
        }
    }

    @Composable
    @Suppress("NonSkippableComposable")
    override fun Render() {
        ComposableCyberToolsScreen(
            onBack = onBack,
            onOpenFileManager = onOpenFileManager,
            onOpenMfKey32 = onOpenMfKey32,
            onOpenRemoteControls = onOpenRemoteControls,
            onUploadScript = ::uploadScript,
            onLaunch = { appName, args ->
                val api = fFeatureProvider.getSync<FAppStartFeatureApi>()
                if (api == null) {
                    Result.failure(IllegalStateException("Flipper'a bağlı değil veya özellik desteklenmiyor"))
                } else {
                    api.startApp(appName.toPath(), args)
                }
            },
            gpioApi = object : GpioPanelApi {
                override suspend fun setPinMode(pin: FGpioPin, mode: FGpioPinMode): Result<Unit> {
                    val api = fFeatureProvider.getSync<FGpioFeatureApi>()
                        ?: return Result.failure(IllegalStateException("Flipper'a bağlı değil"))
                    return api.setPinMode(pin, mode)
                }

                override suspend fun setInputPull(pin: FGpioPin, pull: FGpioInputPull): Result<Unit> {
                    val api = fFeatureProvider.getSync<FGpioFeatureApi>()
                        ?: return Result.failure(IllegalStateException("Flipper'a bağlı değil"))
                    return api.setInputPull(pin, pull)
                }

                override suspend fun readPin(pin: FGpioPin): Result<Boolean> {
                    val api = fFeatureProvider.getSync<FGpioFeatureApi>()
                        ?: return Result.failure(IllegalStateException("Flipper'a bağlı değil"))
                    return api.readPin(pin)
                }

                override suspend fun writePin(pin: FGpioPin, value: Boolean): Result<Unit> {
                    val api = fFeatureProvider.getSync<FGpioFeatureApi>()
                        ?: return Result.failure(IllegalStateException("Flipper'a bağlı değil"))
                    return api.writePin(pin, value)
                }
            },
            iButtonKeysFlow = simpleKeyApi.getExistKeysAsFlow(FlipperKeyType.I_BUTTON),
            iButtonEmulateButton = { key -> emulateButtonFor(FlipperKeyType.I_BUTTON, key) },
            nfcKeysFlow = simpleKeyApi.getExistKeysAsFlow(FlipperKeyType.NFC),
            nfcEmulateButton = { key -> emulateButtonFor(FlipperKeyType.NFC, key) },
            rfidKeysFlow = simpleKeyApi.getExistKeysAsFlow(FlipperKeyType.RFID),
            rfidEmulateButton = { key -> emulateButtonFor(FlipperKeyType.RFID, key) },
            subGhzKeysFlow = simpleKeyApi.getExistKeysAsFlow(FlipperKeyType.SUB_GHZ),
            subGhzEmulateButton = { key -> emulateButtonFor(FlipperKeyType.SUB_GHZ, key) },
            onListBadUsbScripts = ::listBadUsbScripts
        )
    }

    @Composable
    private fun emulateButtonFor(keyType: FlipperKeyType, key: FlipperKey) {
        keyEmulateApi.ComposableEmulateButton(
            modifier = androidx.compose.ui.Modifier.widthIn(min = 96.dp, max = 150.dp),
            emulateConfig = EmulateConfig(
                keyType = keyType,
                keyPath = key.path
            ),
            isSynchronized = key.synchronized,
            componentContext = componentContext
        )
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onBack: () -> Unit,
            onOpenFileManager: () -> Unit,
            onOpenMfKey32: () -> Unit,
            onOpenRemoteControls: () -> Unit,
        ): CyberToolsScreenDecomposeComponentImpl
    }
}
