package com.flipperdevices.toolstab.impl.api

import androidx.compose.runtime.Composable
import com.arkivanov.decompose.ComponentContext
import com.flipperdevices.bridge.connection.feature.appstart.api.FAppStartFeatureApi
import com.flipperdevices.bridge.connection.feature.provider.api.FFeatureProvider
import com.flipperdevices.bridge.connection.feature.provider.api.getSync
import com.flipperdevices.toolstab.impl.composable.screens.ComposableCyberToolsScreen
import com.flipperdevices.ui.decompose.ScreenDecomposeComponent
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import okio.Path.Companion.toPath

class CyberToolsScreenDecomposeComponentImpl @AssistedInject constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted private val onBack: () -> Unit,
    private val fFeatureProvider: FFeatureProvider,
) : ScreenDecomposeComponent(componentContext) {
    @Composable
    @Suppress("NonSkippableComposable")
    override fun Render() {
        ComposableCyberToolsScreen(
            onBack = onBack,
            onLaunch = { appName, args ->
                val api = fFeatureProvider.getSync<FAppStartFeatureApi>()
                if (api == null) {
                    Result.failure(IllegalStateException("Flipper'a bağlı değil veya özellik desteklenmiyor"))
                } else {
                    api.startApp(appName.toPath(), args)
                }
            }
        )
    }

    @AssistedFactory
    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onBack: () -> Unit,
        ): CyberToolsScreenDecomposeComponentImpl
    }
}
