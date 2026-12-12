package com.flipperdevices.bridge.connection.ble.impl

import com.flipperdevices.bridge.connection.config.api.model.FDeviceBaseModel
import com.flipperdevices.bridge.connection.configbuilder.api.FDeviceConnectionConfigMapper
import com.flipperdevices.bridge.connection.orchestrator.api.FDeviceOrchestrator
import com.flipperdevices.core.di.AppGraph
import com.flipperdevices.core.ktx.jre.withLock
import com.flipperdevices.core.log.LogTagProvider
import com.flipperdevices.core.log.error
import com.flipperdevices.core.log.info
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.sync.Mutex
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import java.util.concurrent.atomic.AtomicInteger

@SingleIn(AppGraph::class)
@ContributesBinding(AppGraph::class, binding<FDeviceOrchestrator>())
class FDeviceOrchestratorImpl @Inject constructor(
    private val deviceHolderFactory: FDeviceHolderFactory,
    private val deviceConnectionConfigMapper: FDeviceConnectionConfigMapper
) : FDeviceOrchestrator, LogTagProvider {
    override val TAG = "FDeviceOrchestrator"

    private val transportListener = FTransportListenerImpl()
    private var currentDevice: FDeviceHolder<*>? = null
    private val mutex = Mutex()

    // disconnectInternalUnsafe() below already cancels and *joins* the
    // previous device holder's whole scope before a new one is created, so
    // in the normal case no stale callback can reach transportListener after
    // that point. This counter is a second, independent safety net: every
    // connect() gets its own generation, and a callback is only forwarded if
    // its generation is still the current one. This guards against the
    // narrower case where a BLE callback was already queued on a dispatcher
    // before cancellation took effect, so it still executes once scheduled,
    // but arrives for a connection attempt the orchestrator has since moved
    // on from.
    private val generation = AtomicInteger(0)

    override suspend fun connect(config: FDeviceBaseModel) = withLock(mutex, "connect") {
        info { "Request connect for config $config" }

        disconnectInternalUnsafe()

        val myGeneration = generation.incrementAndGet()
        info { "Create new device, generation=$myGeneration" }
        currentDevice = deviceHolderFactory.build(
            config = deviceConnectionConfigMapper.getConnectionConfig(config),
            listener = {
                if (generation.get() == myGeneration) {
                    transportListener.onStatusUpdate(config, it)
                } else {
                    info { "Ignore stale status update from generation $myGeneration (current ${generation.get()})" }
                }
            },
            onConnectError = {
                if (generation.get() == myGeneration) {
                    transportListener.onErrorDuringConnect(config, it)
                } else {
                    info { "Ignore stale connect error from generation $myGeneration (current ${generation.get()})" }
                }
                error(it) { "Failed connect" }
            },
            exceptionHandler = CoroutineExceptionHandler { _, exception ->
                if (generation.get() == myGeneration) {
                    transportListener.onErrorDuringConnect(config, exception)
                } else {
                    info { "Ignore stale exception from generation $myGeneration (current ${generation.get()})" }
                }
            }
        )
    }

    override fun getState() = transportListener.getState()

    override suspend fun disconnectCurrent() = withLock(mutex, "disconnect") {
        generation.incrementAndGet()
        disconnectInternalUnsafe()
    }

    private suspend fun disconnectInternalUnsafe() {
        val currentDeviceLocal = currentDevice
        if (currentDeviceLocal != null) {
            info { "Found current device, wait until disconnect" }
            currentDeviceLocal.disconnect()
        }
        currentDevice = null
    }
}
