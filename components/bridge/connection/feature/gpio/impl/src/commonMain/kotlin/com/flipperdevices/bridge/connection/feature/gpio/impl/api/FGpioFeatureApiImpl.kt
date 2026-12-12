package com.flipperdevices.bridge.connection.feature.gpio.impl.api

import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioFeatureApi
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioInputPull
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioOtgMode
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioPin
import com.flipperdevices.bridge.connection.feature.gpio.api.FGpioPinMode
import com.flipperdevices.bridge.connection.feature.rpc.api.FRpcFeatureApi
import com.flipperdevices.bridge.connection.feature.rpc.model.wrapToRequest
import com.flipperdevices.core.log.LogTagProvider
import com.flipperdevices.core.log.info
import com.flipperdevices.protobuf.Main
import com.flipperdevices.protobuf.gpio.GetOtgMode
import com.flipperdevices.protobuf.gpio.GetPinMode
import com.flipperdevices.protobuf.gpio.GpioInputPull
import com.flipperdevices.protobuf.gpio.GpioOtgMode
import com.flipperdevices.protobuf.gpio.GpioPin
import com.flipperdevices.protobuf.gpio.GpioPinMode
import com.flipperdevices.protobuf.gpio.ReadPin
import com.flipperdevices.protobuf.gpio.SetInputPull
import com.flipperdevices.protobuf.gpio.SetOtgMode
import com.flipperdevices.protobuf.gpio.SetPinMode
import com.flipperdevices.protobuf.gpio.WritePin
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject

class FGpioFeatureApiImpl @AssistedInject constructor(
    @Assisted private val rpcFeatureApi: FRpcFeatureApi,
) : FGpioFeatureApi, LogTagProvider {
    override val TAG = "FGpioFeatureApi"

    override suspend fun setPinMode(pin: FGpioPin, mode: FGpioPinMode): Result<Unit> {
        info { "#setPinMode pin=$pin mode=$mode" }
        return rpcFeatureApi.requestOnce(
            Main(
                gpio_set_pin_mode = SetPinMode(pin = pin.toWire(), mode = mode.toWire())
            ).wrapToRequest()
        ).map { }
    }

    override suspend fun getPinMode(pin: FGpioPin): Result<FGpioPinMode> {
        info { "#getPinMode pin=$pin" }
        return rpcFeatureApi.requestOnce(
            Main(gpio_get_pin_mode = GetPinMode(pin = pin.toWire())).wrapToRequest()
        ).mapCatching { requireNotNull(it.gpio_get_pin_mode_response).mode.fromWire() }
    }

    override suspend fun setInputPull(pin: FGpioPin, pull: FGpioInputPull): Result<Unit> {
        info { "#setInputPull pin=$pin pull=$pull" }
        return rpcFeatureApi.requestOnce(
            Main(
                gpio_set_input_pull = SetInputPull(pin = pin.toWire(), pull_mode = pull.toWire())
            ).wrapToRequest()
        ).map { }
    }

    override suspend fun readPin(pin: FGpioPin): Result<Boolean> {
        info { "#readPin pin=$pin" }
        return rpcFeatureApi.requestOnce(
            Main(gpio_read_pin = ReadPin(pin = pin.toWire())).wrapToRequest()
        ).mapCatching { requireNotNull(it.gpio_read_pin_response).value_ != 0 }
    }

    override suspend fun writePin(pin: FGpioPin, value: Boolean): Result<Unit> {
        info { "#writePin pin=$pin value=$value" }
        return rpcFeatureApi.requestOnce(
            Main(
                gpio_write_pin = WritePin(pin = pin.toWire(), value_ = if (value) 1 else 0)
            ).wrapToRequest()
        ).map { }
    }

    override suspend fun getOtgMode(): Result<FGpioOtgMode> {
        info { "#getOtgMode" }
        return rpcFeatureApi.requestOnce(
            Main(gpio_get_otg_mode = GetOtgMode()).wrapToRequest()
        ).mapCatching { requireNotNull(it.gpio_get_otg_mode_response).mode.fromWire() }
    }

    override suspend fun setOtgMode(mode: FGpioOtgMode): Result<Unit> {
        info { "#setOtgMode mode=$mode" }
        return rpcFeatureApi.requestOnce(
            Main(gpio_set_otg_mode = SetOtgMode(mode = mode.toWire())).wrapToRequest()
        ).map { }
    }

    private fun FGpioPin.toWire(): GpioPin = when (this) {
        FGpioPin.PC0 -> GpioPin.PC0
        FGpioPin.PC1 -> GpioPin.PC1
        FGpioPin.PC3 -> GpioPin.PC3
        FGpioPin.PB2 -> GpioPin.PB2
        FGpioPin.PB3 -> GpioPin.PB3
        FGpioPin.PA4 -> GpioPin.PA4
        FGpioPin.PA6 -> GpioPin.PA6
        FGpioPin.PA7 -> GpioPin.PA7
    }

    private fun FGpioPinMode.toWire(): GpioPinMode = when (this) {
        FGpioPinMode.OUTPUT -> GpioPinMode.OUTPUT
        FGpioPinMode.INPUT -> GpioPinMode.INPUT
    }

    private fun GpioPinMode.fromWire(): FGpioPinMode = when (this) {
        GpioPinMode.OUTPUT -> FGpioPinMode.OUTPUT
        GpioPinMode.INPUT -> FGpioPinMode.INPUT
        is GpioPinMode.Unrecognized -> FGpioPinMode.INPUT
    }

    private fun FGpioInputPull.toWire(): GpioInputPull = when (this) {
        FGpioInputPull.NONE -> GpioInputPull.NO
        FGpioInputPull.UP -> GpioInputPull.UP
        FGpioInputPull.DOWN -> GpioInputPull.DOWN
    }

    private fun FGpioOtgMode.toWire(): GpioOtgMode = when (this) {
        FGpioOtgMode.OFF -> GpioOtgMode.OFF
        FGpioOtgMode.ON -> GpioOtgMode.ON
    }

    private fun GpioOtgMode.fromWire(): FGpioOtgMode = when (this) {
        GpioOtgMode.OFF -> FGpioOtgMode.OFF
        GpioOtgMode.ON -> FGpioOtgMode.ON
        is GpioOtgMode.Unrecognized -> FGpioOtgMode.OFF
    }

    @AssistedFactory
    fun interface InternalFactory {
        operator fun invoke(
            rpcFeatureApi: FRpcFeatureApi,
        ): FGpioFeatureApiImpl
    }
}
