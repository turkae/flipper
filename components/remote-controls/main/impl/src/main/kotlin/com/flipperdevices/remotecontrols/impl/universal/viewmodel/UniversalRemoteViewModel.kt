package com.flipperdevices.remotecontrols.impl.universal.viewmodel

import com.flipperdevices.bridge.connection.feature.emulate.api.FEmulateFeatureApi
import com.flipperdevices.bridge.connection.feature.emulate.api.model.EmulateConfig
import com.flipperdevices.bridge.connection.feature.provider.api.FFeatureProvider
import com.flipperdevices.bridge.connection.feature.provider.api.getSync
import com.flipperdevices.bridge.connection.feature.storage.api.FStorageFeatureApi
import com.flipperdevices.bridge.dao.api.model.FlipperFileFormat
import com.flipperdevices.bridge.dao.api.model.FlipperFilePath
import com.flipperdevices.bridge.dao.api.model.FlipperKeyType
import com.flipperdevices.core.FlipperStorageProvider
import com.flipperdevices.core.log.LogTagProvider
import com.flipperdevices.core.log.error
import com.flipperdevices.core.log.info
import com.flipperdevices.core.ui.lifecycle.DecomposeViewModel
import com.flipperdevices.infrared.editor.core.parser.InfraredKeyParser
import com.flipperdevices.remotecontrols.impl.universal.model.UniversalButton
import com.flipperdevices.remotecontrols.impl.universal.model.UniversalSource
import dev.zacsweers.metro.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okio.buffer
import okio.use

private const val UNIVERSAL_REMOTE_FOLDER = "infrared/assets"
private const val SIGNAL_DELAY_MS = 80L
private const val BUTTON_NAME_SUFFIX_REGEX = "_\\d+$"
private const val SD_SCAN_TIMEOUT_MS = 4000L

class UniversalRemoteViewModel @Inject constructor(
    private val fFeatureProvider: FFeatureProvider,
    private val storageProvider: FlipperStorageProvider
) : DecomposeViewModel(), LogTagProvider {
    override val TAG = "UniversalRemoteViewModel"

    private val _state = MutableStateFlow<State>(State.Loading)
    val state = _state.asStateFlow()

    private val _sendingProgress = MutableStateFlow<SendingProgress?>(null)
    val sendingProgress = _sendingProgress.asStateFlow()

    private var sendingJob: Job? = null

    init {
        viewModelScope.launch { load() }
    }

    fun retry() {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        _state.value = State.Loading
        val storageApi = fFeatureProvider.getSync<FStorageFeatureApi>()
        if (storageApi == null) {
            _state.value = State.NotConnected
            return
        }

        // SD karttaki dosya listesi RPC yanıt vermezse ekran sonsuza kadar
        // "taranıyor" durumunda kalmasın: en fazla 4 saniye bekle.
        val scanResult = withTimeoutOrNull(SD_SCAN_TIMEOUT_MS) {
            val existingFileNames = storageApi.listingApi()
                .ls("/ext/$UNIVERSAL_REMOTE_FOLDER")
                .getOrNull()
                .orEmpty()
                .map { it.fileName }
                .toSet()

            val availableSources = UniversalSource.entries.filter { it.fileName in existingFileNames }
            val buttonsBySource = linkedMapOf<UniversalSource, ImmutableList<UniversalButton>>()
            for (source in availableSources) {
                val buttons = runCatching { loadButtons(storageApi, source) }
                    .onFailure { error(it) { "#load could not read ${source.fileName}" } }
                    .getOrNull()
                if (buttons != null && buttons.isNotEmpty()) {
                    buttonsBySource[source] = buttons
                }
            }
            buttonsBySource
        }

        _state.value = if (scanResult.isNullOrEmpty()) {
            if (scanResult == null) {
                info { "#load SD card scan timed out after ${SD_SCAN_TIMEOUT_MS}ms" }
            }
            State.NoUniversalFiles
        } else {
            State.Loaded(scanResult)
        }
    }

    private suspend fun loadButtons(
        storageApi: FStorageFeatureApi,
        source: UniversalSource
    ): ImmutableList<UniversalButton> {
        val keyPath = FlipperFilePath(UNIVERSAL_REMOTE_FOLDER, source.fileName)
        val fileContent = storageProvider.useTemporaryFile { tempPath ->
            storageApi.downloadApi()
                .download(keyPath.getPathOnFlipper(), tempPath)
                .getOrThrow()
            storageProvider.fileSystem.source(tempPath).buffer().use { it.readUtf8() }
        }
        val remotes = InfraredKeyParser.mapParsedKeyToInfraredRemotes(
            FlipperFileFormat.fromFileContent(fileContent)
        )

        val suffixRegex = Regex(BUTTON_NAME_SUFFIX_REGEX)
        val grouped = linkedMapOf<String, MutableList<Int>>()
        remotes.forEachIndexed { index, remote ->
            val groupName = remote.name.replace(suffixRegex, "")
            grouped.getOrPut(groupName) { mutableListOf() }.add(index)
        }
        return grouped.map { (name, indices) -> UniversalButton(name, indices) }.toImmutableList()
    }

    fun onButtonPress(source: UniversalSource, button: UniversalButton) {
        if (sendingProgress.value != null) {
            info { "#onButtonPress ignored, already sending" }
            return
        }
        sendingJob = viewModelScope.launch {
            val emulateApi = fFeatureProvider.getSync<FEmulateFeatureApi>()
            if (emulateApi == null) {
                error { "#onButtonPress could not get FEmulateFeatureApi" }
                return@launch
            }
            val emulateHelper = emulateApi.getEmulateHelper()
            val keyPath = FlipperFilePath(UNIVERSAL_REMOTE_FOLDER, source.fileName)
            val total = button.signalIndices.size
            try {
                button.signalIndices.forEachIndexed { sentCount, index ->
                    _sendingProgress.value = SendingProgress(
                        buttonName = button.name,
                        sent = sentCount,
                        total = total
                    )
                    val config = EmulateConfig(
                        keyType = FlipperKeyType.INFRARED,
                        keyPath = keyPath,
                        index = index,
                        isPressRelease = true
                    )
                    runCatching {
                        if (emulateHelper.startEmulate(viewModelScope, config)) {
                            delay(SIGNAL_DELAY_MS)
                        }
                        emulateHelper.stopEmulateForce(isPressRelease = true)
                    }.onFailure {
                        error(it) { "#onButtonPress failed to send signal $index of ${source.fileName}" }
                    }
                }
            } finally {
                emulateHelper.stopEmulateForce(isPressRelease = true)
                _sendingProgress.value = null
            }
        }
    }

    fun onCancelSending() {
        sendingJob?.cancel()
        sendingJob = null
        _sendingProgress.value = null
    }

    data class SendingProgress(
        val buttonName: String,
        val sent: Int,
        val total: Int
    )

    sealed interface State {
        data object Loading : State
        data object NotConnected : State
        data object NoUniversalFiles : State
        data class Loaded(
            val buttonsBySource: Map<UniversalSource, ImmutableList<UniversalButton>>
        ) : State
    }
}
