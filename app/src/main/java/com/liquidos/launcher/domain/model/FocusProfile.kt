package com.liquidos.launcher.domain.model

enum class FocusProfile(val displayName: String) {
    NORMAL("Normal"),
    MAGANG("Magang"),
    GAMING("Gaming");

    fun next(): FocusProfile = when (this) {
        NORMAL -> MAGANG
        MAGANG -> GAMING
        GAMING -> NORMAL
    }
}
