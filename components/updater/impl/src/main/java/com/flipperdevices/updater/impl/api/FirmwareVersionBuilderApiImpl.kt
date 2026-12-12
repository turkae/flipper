package com.flipperdevices.updater.impl.api

import com.flipperdevices.core.di.AppGraph
import com.flipperdevices.updater.api.FirmwareVersionBuilderApi
import com.flipperdevices.updater.model.FirmwareChannel
import com.flipperdevices.updater.model.FirmwareVersion
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

private const val DEVICE_VERSION_PART_COUNT = 4
private const val DEVICE_VERSION_COMMIT_INDEX = 0
private const val DEVICE_VERSION_TYPE_INDEX = 1
private const val DEVICE_VERSION_TYPE_DEV = "dev"
private const val DEVICE_VERSION_TYPE_RC = "rc"
private const val DEVICE_VERSION_TYPE_RC_REGEX = "^\\d+\\.\\d+\\.\\d+-rc"
private const val DEVICE_VERSION_TYPE_RELEASE_REGEX = "^\\d+\\.\\d+\\.\\d+"
private const val DEVICE_VERSION_DATE_INDEX = 3

// Custom-firmware build markers that must never be classified as RELEASE/UNKNOWN:
// an unrecognized branch string being treated as UNKNOWN makes the update card force
// an official-firmware update offer, which would let a user overwrite a custom
// firmware (e.g. Momentum, whose GATT version string looks like "1.5.1-mntm-012").
private val CUSTOM_FIRMWARE_MARKERS = listOf("mntm", "momentum")

@ContributesBinding(AppGraph::class, binding<FirmwareVersionBuilderApi>())
class FirmwareVersionBuilderApiImpl @Inject constructor() : FirmwareVersionBuilderApi {
    override fun getFirmwareChannel(branch: String): FirmwareChannel {
        val preparedBranch = branch.trim().lowercase()
        if (preparedBranch == DEVICE_VERSION_TYPE_DEV) {
            return FirmwareChannel.DEV
        }

        if (CUSTOM_FIRMWARE_MARKERS.any { preparedBranch.contains(it) }) {
            return FirmwareChannel.CUSTOM
        }

        if (DEVICE_VERSION_TYPE_RC_REGEX.toRegex() matches preparedBranch) {
            return FirmwareChannel.RELEASE_CANDIDATE
        }

        if (DEVICE_VERSION_TYPE_RELEASE_REGEX.toRegex() matches preparedBranch) {
            return FirmwareChannel.RELEASE
        }

        return FirmwareChannel.UNKNOWN
    }

    override fun buildFirmwareVersionFromString(
        firmwareVersion: String
    ): FirmwareVersion {
        val unparsedArray = firmwareVersion.split(" ").filterNot { it.isBlank() }
        if (unparsedArray.size < DEVICE_VERSION_PART_COUNT) {
            return FirmwareVersion(
                channel = FirmwareChannel.UNKNOWN,
                version = firmwareVersion,
                buildDate = null
            )
        }
        val hash = unparsedArray[DEVICE_VERSION_COMMIT_INDEX]
        val typeVersion = unparsedArray[DEVICE_VERSION_TYPE_INDEX]
        val date = unparsedArray[DEVICE_VERSION_DATE_INDEX]

        return when (val channel = getFirmwareChannel(typeVersion)) {
            FirmwareChannel.DEV -> FirmwareVersion(
                channel = channel,
                version = hash,
                buildDate = date
            )
            FirmwareChannel.RELEASE_CANDIDATE -> FirmwareVersion(
                channel = channel,
                version = typeVersion.replace(
                    "-$DEVICE_VERSION_TYPE_RC",
                    ""
                ),
                buildDate = date
            )
            FirmwareChannel.RELEASE,
            FirmwareChannel.UNKNOWN,
            FirmwareChannel.CUSTOM -> FirmwareVersion(
                channel = channel,
                version = typeVersion,
                buildDate = date
            )
        }
    }
}
