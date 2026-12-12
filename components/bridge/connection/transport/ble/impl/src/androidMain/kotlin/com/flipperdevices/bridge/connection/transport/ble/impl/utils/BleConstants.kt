package com.flipperdevices.bridge.connection.transport.ble.impl.utils

import java.util.concurrent.TimeUnit

object BleConstants {
    private const val CONNECT_TIME_SEC = 30L
    private const val FAST_CONNECT_TIME_SEC = 3L
    private const val PAIR_TIME_SEC = 60L

    // Android's BluetoothGatt callback for requestMtu/discoverServices can
    // silently never fire on some OEM BLE stacks (known platform flakiness),
    // especially right after bonding. Without a deadline here, the whole
    // connect flow hangs forever with the UI stuck on "Connecting" and no
    // error ever surfaces. These ceilings let FailedConnectToDeviceException
    // propagate so the orchestrator can move to Disconnected and the user
    // can retry instead of waiting indefinitely.
    private const val REQUEST_MTU_TIME_SEC = 15L
    private const val DISCOVER_SERVICES_TIME_SEC = 20L

    val CONNECT_TIME_MS = TimeUnit.MILLISECONDS.convert(CONNECT_TIME_SEC, TimeUnit.SECONDS)
    val FAST_CONNECT_TIME_MS = TimeUnit.MILLISECONDS.convert(FAST_CONNECT_TIME_SEC, TimeUnit.SECONDS)
    val PAIR_TIME_MS = TimeUnit.MILLISECONDS.convert(PAIR_TIME_SEC, TimeUnit.SECONDS)
    val REQUEST_MTU_TIME_MS = TimeUnit.MILLISECONDS.convert(REQUEST_MTU_TIME_SEC, TimeUnit.SECONDS)
    val DISCOVER_SERVICES_TIME_MS =
        TimeUnit.MILLISECONDS.convert(DISCOVER_SERVICES_TIME_SEC, TimeUnit.SECONDS)
    const val MAX_MTU = 512
}
