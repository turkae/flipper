package com.flipperdevices.filemanager.main.impl.viewmodel

import com.flipperdevices.bridge.connection.feature.appstart.api.FAppStartFeatureApi
import com.flipperdevices.bridge.connection.feature.provider.api.FFeatureProvider
import com.flipperdevices.bridge.connection.feature.provider.api.getSync
import com.flipperdevices.core.log.LogTagProvider
import com.flipperdevices.core.log.error
import com.flipperdevices.core.log.info
import com.flipperdevices.core.ui.lifecycle.DecomposeViewModel
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okio.Path

class FapLaunchViewModel @Inject constructor(
    private val fFeatureProvider: FFeatureProvider
) : DecomposeViewModel(), LogTagProvider {
    override val TAG = "FapLaunchViewModel"

    private val _state = MutableStateFlow<FapLaunchState>(FapLaunchState.Idle)
    val state = _state.asStateFlow()

    fun launch(path: Path) {
        viewModelScope.launch {
            _state.value = FapLaunchState.Loading(path.name)
            val appStartApi = fFeatureProvider.getSync<FAppStartFeatureApi>()
            if (appStartApi == null) {
                error { "#launch could not get FAppStartFeatureApi for $path" }
                _state.value = FapLaunchState.Error(path.name)
                return@launch
            }
            appStartApi.startApp(path)
                .onSuccess {
                    info { "#launch started fap app $path" }
                    _state.value = FapLaunchState.Success(path.name)
                }
                .onFailure {
                    error(it) { "#launch could not start fap app $path" }
                    _state.value = FapLaunchState.Error(path.name)
                }
        }
    }

    fun consumeEvent() {
        _state.value = FapLaunchState.Idle
    }

    sealed interface FapLaunchState {
        data object Idle : FapLaunchState
        data class Loading(val appName: String) : FapLaunchState
        data class Success(val appName: String) : FapLaunchState
        data class Error(val appName: String) : FapLaunchState
    }
}
