package com.flipperdevices.toolstab.impl.model

import com.flipperdevices.deeplink.model.Deeplink
import kotlinx.serialization.Serializable

@Serializable
sealed class ToolsNavigationConfig {
    @Serializable
    data object Main : ToolsNavigationConfig()

    @Serializable
    data object MfKey32 : ToolsNavigationConfig()

    @Serializable
    data object RemoteControls : ToolsNavigationConfig()

    @Serializable
    data object CyberTools : ToolsNavigationConfig()

    @Serializable
    data object BadUsbFileManager : ToolsNavigationConfig()
}

fun Deeplink.BottomBar.ToolsTab?.toConfigStack(): List<ToolsNavigationConfig> {
    val stack = mutableListOf<ToolsNavigationConfig>(ToolsNavigationConfig.Main)
    when (this) {
        is Deeplink.BottomBar.ToolsTab.OpenMfKey -> stack.add(ToolsNavigationConfig.MfKey32)
        is Deeplink.BottomBar.ToolsTab.OpenRemoteControls ->
            stack.add(ToolsNavigationConfig.RemoteControls)
        is Deeplink.BottomBar.ToolsTab.OpenCyberTools ->
            stack.add(ToolsNavigationConfig.CyberTools)
        null -> {}
    }
    return stack
}
