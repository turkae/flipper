package com.flipperdevices.info.impl.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import com.flipperdevices.core.ui.lifecycle.viewModelWithFactory
import com.flipperdevices.info.impl.compose.screens.ComposableFullDeviceInfoScreen
import com.flipperdevices.info.impl.viewmodel.DeviceStatusViewModel
import com.flipperdevices.info.impl.viewmodel.deviceinfo.BasicInfoViewModel
import com.flipperdevices.info.impl.viewmodel.deviceinfo.FullInfoViewModel
import com.flipperdevices.info.impl.viewmodel.deviceinfo.ShareFullInfoFileViewModel
import com.flipperdevices.rootscreen.api.LocalRootNavigation
import com.flipperdevices.rootscreen.model.RootScreenConfig
import com.flipperdevices.ui.decompose.DecomposeOnBackParameter
import com.flipperdevices.ui.decompose.ScreenDecomposeComponent
import com.flipperdevices.updater.api.UpdaterCardApi
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.Provider

class FullInfoDecomposeComponent @AssistedInject constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted private val onBack: DecomposeOnBackParameter,
    private val shareFullInfoViewModelProvider: Provider<ShareFullInfoFileViewModel>,
    private val basicInfoViewModelProvider: Provider<BasicInfoViewModel>,
    private val fullInfoViewModelProvider: Provider<FullInfoViewModel>,
    private val deviceStatusViewModelProvider: Provider<DeviceStatusViewModel>,
    private val updaterCardApi: UpdaterCardApi
) : ScreenDecomposeComponent(componentContext) {
    @Composable
    @Suppress("NonSkippableComposable")
    override fun Render() {
        val rootNavigation = LocalRootNavigation.current
        var requestRefresh by remember { mutableStateOf(false) }
        ComposableFullDeviceInfoScreen(
            onBack = onBack::invoke,
            shareViewModel = viewModelWithFactory(key = null) {
                shareFullInfoViewModelProvider.invoke()
            },
            basicInfoViewModel = viewModelWithFactory(key = null) {
                basicInfoViewModelProvider.invoke()
            },
            fullInfoViewModel = viewModelWithFactory(key = null) {
                fullInfoViewModelProvider.invoke()
            },
            deviceStatusViewModel = viewModelWithFactory(key = null) {
                deviceStatusViewModelProvider.invoke()
            },
            updaterCardApi = updaterCardApi,
            componentContext = this,
            onStartUpdateRequest = { rootNavigation.push(RootScreenConfig.UpdateScreen(it)) },
            requestRefresh = requestRefresh,
            onRefreshRequestExecute = { requestRefresh = false }
        )
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onBack: DecomposeOnBackParameter
        ): FullInfoDecomposeComponent
    }
}
