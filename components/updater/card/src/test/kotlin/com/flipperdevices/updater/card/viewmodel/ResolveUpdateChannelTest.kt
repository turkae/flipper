package com.flipperdevices.updater.card.viewmodel

import com.flipperdevices.updater.model.FirmwareChannel
import com.flipperdevices.updater.model.FirmwareVersion
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Regression test for the bug where a Momentum (custom) firmware would still get offered
 * an official-firmware update: the stored channel preference (which defaults to RELEASE)
 * used to always win over the live-detected device channel unless the preference was null.
 */
class ResolveUpdateChannelTest {

    @Test
    fun `detected custom firmware always wins over a stored RELEASE preference`() {
        val result = resolveUpdateChannel(
            flipperFirmwareVersion = FirmwareVersion(
                channel = FirmwareChannel.CUSTOM,
                version = "1.5.1-mntm-012"
            ),
            storedChannelPreference = FirmwareChannel.RELEASE
        )
        assertEquals(FirmwareChannel.CUSTOM, result)
    }

    @Test
    fun `detected custom firmware wins even over a stored DEV preference`() {
        val result = resolveUpdateChannel(
            flipperFirmwareVersion = FirmwareVersion(
                channel = FirmwareChannel.CUSTOM,
                version = "1.5.1-mntm-012"
            ),
            storedChannelPreference = FirmwareChannel.DEV
        )
        assertEquals(FirmwareChannel.CUSTOM, result)
    }

    @Test
    fun `no stored preference falls back to the detected device channel`() {
        val result = resolveUpdateChannel(
            flipperFirmwareVersion = FirmwareVersion(
                channel = FirmwareChannel.RELEASE_CANDIDATE,
                version = "0.62.1"
            ),
            storedChannelPreference = null
        )
        assertEquals(FirmwareChannel.RELEASE_CANDIDATE, result)
    }

    @Test
    fun `a stored preference is respected on official firmware`() {
        val result = resolveUpdateChannel(
            flipperFirmwareVersion = FirmwareVersion(
                channel = FirmwareChannel.RELEASE,
                version = "1.5.1"
            ),
            storedChannelPreference = FirmwareChannel.DEV
        )
        assertEquals(FirmwareChannel.DEV, result)
    }

    @Test
    fun `no device info and no preference resolves to null`() {
        val result = resolveUpdateChannel(
            flipperFirmwareVersion = null,
            storedChannelPreference = null
        )
        assertEquals(null, result)
    }
}
