package com.flipperdevices.bridge.connection.feature.gpio.api

import com.flipperdevices.bridge.connection.feature.common.api.FDeviceFeatureApi

/**
 * Flipper Zero's external GPIO header pins (see device pinout silkscreen).
 * These map 1:1 to the firmware's PB_Gpio.GpioPin enum.
 */
enum class FGpioPin {
    PC0, PC1, PC3, PB2, PB3, PA4, PA6, PA7
}

enum class FGpioPinMode {
    OUTPUT, INPUT
}

enum class FGpioInputPull {
    NONE, UP, DOWN
}

enum class FGpioOtgMode {
    OFF, ON
}

/**
 * Direct control of the Flipper Zero's GPIO header over RPC.
 *
 * Safety: pins are 3.3V logic and NOT 5V tolerant. Writing to a pin that is
 * externally driven, or driving a pin into a short, can damage the device.
 * Callers (UI) are responsible for only allowing writePin() once the pin has
 * been explicitly switched to OUTPUT mode by the user.
 */
interface FGpioFeatureApi : FDeviceFeatureApi {
    suspend fun setPinMode(pin: FGpioPin, mode: FGpioPinMode): Result<Unit>
    suspend fun getPinMode(pin: FGpioPin): Result<FGpioPinMode>
    suspend fun setInputPull(pin: FGpioPin, pull: FGpioInputPull): Result<Unit>
    suspend fun readPin(pin: FGpioPin): Result<Boolean>
    suspend fun writePin(pin: FGpioPin, value: Boolean): Result<Unit>
    suspend fun getOtgMode(): Result<FGpioOtgMode>
    suspend fun setOtgMode(mode: FGpioOtgMode): Result<Unit>
}
