package com.flipperdevices.bridge.connection.transport.ble.impl

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import com.flipperdevices.bridge.connection.transport.ble.api.BleDeviceConnectionApi
import com.flipperdevices.bridge.connection.transport.ble.api.FBleApi
import com.flipperdevices.bridge.connection.transport.ble.api.FBleDeviceConnectionConfig
import com.flipperdevices.bridge.connection.transport.ble.impl.api.FBleApiImpl
import com.flipperdevices.bridge.connection.transport.ble.impl.api.FBleApiWithSerialFactory
import com.flipperdevices.bridge.connection.transport.ble.impl.model.BLEConnectionPermissionException
import com.flipperdevices.bridge.connection.transport.ble.impl.model.FailedConnectToDeviceException
import com.flipperdevices.bridge.connection.transport.ble.impl.utils.BLEConnectionDeviceHelper
import com.flipperdevices.bridge.connection.transport.ble.impl.utils.BleConstants
import com.flipperdevices.bridge.connection.transport.common.api.FInternalTransportConnectionStatus
import com.flipperdevices.bridge.connection.transport.common.api.FTransportConnectionStatusListener
import com.flipperdevices.core.log.LogTagProvider
import com.flipperdevices.core.log.error
import com.flipperdevices.core.log.info
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import no.nordicsemi.android.kotlin.ble.client.main.callback.ClientBleGatt

class BleDeviceConnectionApiImpl(
    private val context: Context,
    private val bleApiWithSerialFactory: FBleApiWithSerialFactory,
    private val connectionHelper: BLEConnectionDeviceHelper
) : BleDeviceConnectionApi, LogTagProvider {
    override val TAG = "BleDeviceConnectionApi"

    override suspend fun connect(
        scope: CoroutineScope,
        config: FBleDeviceConnectionConfig,
        listener: FTransportConnectionStatusListener
    ): Result<FBleApi> = runCatching {
        return@runCatching connectUnsafe(scope, config, listener)
    }

    private suspend fun connectUnsafe(
        scope: CoroutineScope,
        config: FBleDeviceConnectionConfig,
        listener: FTransportConnectionStatusListener
    ): FBleApi {
        if (context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED ||
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            throw BLEConnectionPermissionException()
        }
        listener.onStatusUpdate(FInternalTransportConnectionStatus.Connecting)
        info { "Finding device with ${BleConstants.CONNECT_TIME_MS} timeout..." }
        val device = withTimeout(BleConstants.CONNECT_TIME_MS) {
            connectionHelper.acceleratedBleConnect(
                context = context,
                macAddress = config.macAddress,
                scope = scope
            )
        }
        info { "Find device" }
        if (!device.isConnected) {
            info { "Device failed to connect, so throw exception" }
            throw FailedConnectToDeviceException()
        }

        // From here on, `device` holds a live native GATT handle. If anything
        // below fails (bonding timeout, service discovery timeout, or any
        // other exception), that handle must be explicitly torn down --
        // otherwise it leaks: the OS keeps the GATT connection open even
        // though this attempt is abandoned, and the next connect attempt for
        // the same device can then fail or hang because the native BLE stack
        // only allows a handful of concurrent GATT connections.
        try {
            return connectAfterLink(scope, device, config, listener)
        } catch (throwable: Throwable) {
            error(throwable) { "Connect attempt failed after link-level connect, releasing GATT" }
            closeDeviceSafely(device)
            throw throwable
        }
    }

    private suspend fun connectAfterLink(
        scope: CoroutineScope,
        device: ClientBleGatt,
        config: FBleDeviceConnectionConfig,
        listener: FTransportConnectionStatusListener
    ): FBleApi {
        listener.onStatusUpdate(FInternalTransportConnectionStatus.Pairing)

        info { "Wait for bonding ${BleConstants.PAIR_TIME_MS}" }
        withTimeout(BleConstants.PAIR_TIME_MS) {
            device.waitForBonding()
        }
        info { "Bonding completed!" }

        info { "Request MTU with ${BleConstants.REQUEST_MTU_TIME_MS} timeout..." }
        try {
            withTimeout(BleConstants.REQUEST_MTU_TIME_MS) {
                device.requestMtu(BleConstants.MAX_MTU)
            }
        } catch (timeout: TimeoutCancellationException) {
            info { "Request MTU timed out, continue with the device's default MTU" }
        }

        info { "Discover services with ${BleConstants.DISCOVER_SERVICES_TIME_MS} timeout..." }
        withTimeout(BleConstants.DISCOVER_SERVICES_TIME_MS) {
            device.discoverServices()
        }

        val serialConfig = config.serialConfig
        return if (serialConfig == null) {
            FBleApiImpl(
                scope = scope,
                client = device,
                statusListener = listener,
                metaInfoGattMap = config.metaInfoGattMap
            )
        } else {
            bleApiWithSerialFactory.build(
                deviceScope = scope,
                scope = scope,
                serialConfig = serialConfig,
                metaInfoGattMap = config.metaInfoGattMap,
                client = device,
                statusListener = listener
            )
        }
    }

    /**
     * Best-effort GATT teardown for an abandoned connect attempt. Must never
     * throw: this runs from a catch block that is already propagating the
     * real failure, and must not be left half-done if the caller gets
     * cancelled while this is cleaning up (NonCancellable).
     */
    private suspend fun closeDeviceSafely(device: ClientBleGatt) {
        withContext(NonCancellable) {
            try {
                device.disconnect()
            } catch (throwable: Throwable) {
                error(throwable) { "Failed to disconnect abandoned GATT link, closing anyway" }
            }
            try {
                device.close()
            } catch (throwable: Throwable) {
                error(throwable) { "Failed to close abandoned GATT link" }
            }
        }
    }
}
