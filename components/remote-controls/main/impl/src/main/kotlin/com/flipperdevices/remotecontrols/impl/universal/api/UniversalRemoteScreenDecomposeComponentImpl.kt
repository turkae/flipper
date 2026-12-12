package com.flipperdevices.remotecontrols.impl.universal.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.arkivanov.decompose.ComponentContext
import com.flipperdevices.core.di.AppGraph
import com.flipperdevices.core.ui.lifecycle.viewModelWithFactoryWithoutRemember
import com.flipperdevices.remotecontrols.api.UniversalRemoteScreenDecomposeComponent
import com.flipperdevices.remotecontrols.impl.universal.composable.ComposableUniversalRemoteScreen
import com.flipperdevices.remotecontrols.impl.universal.viewmodel.UniversalRemoteViewModel
import com.flipperdevices.ui.decompose.DecomposeOnBackParameter
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.Provider
import uk.kulikov.metro.assisted.ContributesAssistedFactory

@ContributesAssistedFactory(AppGraph::class, UniversalRemoteScreenDecomposeComponent.Factory::class)
class UniversalRemoteScreenDecomposeComponentImpl @AssistedInject constructor(
    @Assisted componentContext: ComponentContext,
    @Assisted private val onBack: DecomposeOnBackParameter,
    @Assisted private val onOpenAdvancedWizard: () -> Unit,
    private val viewModelFactory: Provider<UniversalRemoteViewModel>
) : UniversalRemoteScreenDecomposeComponent(componentContext) {

    private val viewModel = viewModelWithFactoryWithoutRemember("universalRemoteViewModel") {
        viewModelFactory.invoke()
    }

    @Composable
    override fun Render() {
        val state by viewModel.state.collectAsState()
        val sendingProgress by viewModel.sendingProgress.collectAsState()
        ComposableUniversalRemoteScreen(
            state = state,
            sendingProgress = sendingProgress,
            onBack = onBack::invoke,
            onButtonPress = viewModel::onButtonPress,
            onCancelSending = viewModel::onCancelSending,
            onRetry = viewModel::retry,
            onOpenAdvancedWizard = onOpenAdvancedWizard
        )
    }
}
