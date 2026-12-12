package com.flipperdevices.remotecontrols.impl.universal.model

enum class UniversalSource(val fileName: String, val displayName: String) {
    TV("tv.ir", "TV"),
    AC("ac.ir", "Klima"),
    PROJECTOR("projectors.ir", "Projeksiyon"),
    AUDIO("audio.ir", "Ses Sistemi")
}

data class UniversalButton(
    val name: String,
    val signalIndices: List<Int>
)
