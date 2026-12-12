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
    // Siber Komuta Merkezi (CyberTools) artık "Araçlar" sekmesinin doğrudan
    // kök ekranı: ara Hub ekranına uğramadan açılır. Mfkey32 ve Kumanda
    // Kütüphanesi bu kökün üzerine push edilir, böylece geri tuşu yine
    // doğrudan Siber Komuta Merkezi'ne döner.
    val stack = mutableListOf<ToolsNavigationConfig>(ToolsNavigationConfig.CyberTools)
    when (this) {
        is Deeplink.BottomBar.ToolsTab.OpenMfKey -> stack.add(ToolsNavigationConfig.MfKey32)
        is Deeplink.BottomBar.ToolsTab.OpenRemoteControls ->
            stack.add(ToolsNavigationConfig.RemoteControls)
        is Deeplink.BottomBar.ToolsTab.OpenCyberTools -> Unit
        null -> Unit
    }
    return stack
}
