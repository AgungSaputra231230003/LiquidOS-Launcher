package com.liquidos.launcher.domain.model

enum class AppCategory(val displayName: String) {
    SOSIAL("Sosial"),
    GAME("Game"),
    PRODUKTIVITAS("Produktivitas"),
    UTILITAS("Utilitas"),
    HIBURAN("Hiburan"),
    TERSEMBUNYI("Tersembunyi")
}

sealed interface AppItem {
    val id: String
    val label: String

    data class SingleApp(
        val packageName: String,
        val activityName: String,
        override val label: String,
        val category: AppCategory,
        val badgeCount: Int = 0,
        val isLocked: Boolean = false,
        val isHidden: Boolean = false
    ) : AppItem {
        override val id: String = "$packageName/$activityName"
    }

    data class AppFolder(
        override val id: String,
        override val label: String,
        val apps: List<SingleApp>
    ) : AppItem {
        val totalBadgeCount: Int get() = apps.sumOf { it.badgeCount }
    }
}
