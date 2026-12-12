package com.flipperdevices.toolstab.impl.model

import com.flipperdevices.deeplink.model.Deeplink
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolsNavigationConfigTest {

    @Test
    fun `null deeplink opens only CyberTools`() {
        val stack = null.toConfigStack()
        assertEquals(listOf(ToolsNavigationConfig.CyberTools), stack)
    }

    @Test
    fun `OpenCyberTools opens only CyberTools`() {
        val stack = Deeplink.BottomBar.ToolsTab.OpenCyberTools.toConfigStack()
        assertEquals(listOf(ToolsNavigationConfig.CyberTools), stack)
    }

    @Test
    fun `OpenRemoteControls pushes RemoteControls on top of CyberTools`() {
        val stack = Deeplink.BottomBar.ToolsTab.OpenRemoteControls.toConfigStack()
        assertEquals(
            listOf(ToolsNavigationConfig.CyberTools, ToolsNavigationConfig.RemoteControls),
            stack
        )
    }

    @Test
    fun `OpenMfKey pushes MfKey32 on top of CyberTools`() {
        val stack = Deeplink.BottomBar.ToolsTab.OpenMfKey.toConfigStack()
        assertEquals(
            listOf(ToolsNavigationConfig.CyberTools, ToolsNavigationConfig.MfKey32),
            stack
        )
    }
}
