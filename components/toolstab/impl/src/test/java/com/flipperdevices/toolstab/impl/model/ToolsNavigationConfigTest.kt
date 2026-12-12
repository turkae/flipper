package com.flipperdevices.toolstab.impl.model

import com.flipperdevices.deeplink.model.Deeplink
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolsNavigationConfigTest {

    @Test
    fun `null deeplink opens only Main`() {
        val stack = null.toConfigStack()
        assertEquals(listOf(ToolsNavigationConfig.Main), stack)
    }

    @Test
    fun `OpenCyberTools pushes CyberTools on top of Main`() {
        val stack = Deeplink.BottomBar.ToolsTab.OpenCyberTools.toConfigStack()
        assertEquals(
            listOf(ToolsNavigationConfig.Main, ToolsNavigationConfig.CyberTools),
            stack
        )
    }

    @Test
    fun `OpenRemoteControls pushes RemoteControls on top of Main`() {
        val stack = Deeplink.BottomBar.ToolsTab.OpenRemoteControls.toConfigStack()
        assertEquals(
            listOf(ToolsNavigationConfig.Main, ToolsNavigationConfig.RemoteControls),
            stack
        )
    }

    @Test
    fun `OpenMfKey pushes MfKey32 on top of Main`() {
        val stack = Deeplink.BottomBar.ToolsTab.OpenMfKey.toConfigStack()
        assertEquals(
            listOf(ToolsNavigationConfig.Main, ToolsNavigationConfig.MfKey32),
            stack
        )
    }
}
