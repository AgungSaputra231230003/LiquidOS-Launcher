package com.liquidos.launcher.domain.model

enum class WidgetSize(val displayName: String) {
    MINI_2X1("Kapsul Baterai (2×1)"),
    SMART_STACK_2X2("Smart Stack (2×2)"),
    WIDE_AGENDA_4X2("Agenda Lebar (4×2)")
}

data class TodoItem(
    val id: String,
    val title: String,
    val done: Boolean = false
)

data class WidgetItem(
    val id: String,
    val size: WidgetSize
)
