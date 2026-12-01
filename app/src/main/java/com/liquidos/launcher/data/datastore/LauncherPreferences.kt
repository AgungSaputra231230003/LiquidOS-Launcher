package com.liquidos.launcher.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "liquidos_preferences"
)

enum class IconThemeMode { LIGHT, DARK, TINTED }

data class LauncherPrefsState(
    val iconThemeMode: IconThemeMode = IconThemeMode.LIGHT,
    val tintHue: Float = 210f,
    val dockPackages: List<String> = emptyList()
)

class LauncherPreferences(private val context: Context) {
    private object Keys {
        val ICON_THEME = stringPreferencesKey("icon_theme_mode")
        val TINT_HUE = floatPreferencesKey("tint_hue")
        val DOCK_PACKAGES = stringPreferencesKey("dock_packages")
    }

    val state: Flow<LauncherPrefsState> = context.launcherDataStore.data.map { prefs ->
        val theme = prefs[Keys.ICON_THEME]?.let { name ->
            IconThemeMode.entries.firstOrNull { it.name == name }
        } ?: IconThemeMode.LIGHT
        val dock = prefs[Keys.DOCK_PACKAGES]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        LauncherPrefsState(
            iconThemeMode = theme,
            tintHue = prefs[Keys.TINT_HUE] ?: 210f,
            dockPackages = dock
        )
    }

    suspend fun setIconTheme(mode: IconThemeMode) {
        context.launcherDataStore.edit { it[Keys.ICON_THEME] = mode.name }
    }

    suspend fun setTintHue(hue: Float) {
        context.launcherDataStore.edit { it[Keys.TINT_HUE] = hue.coerceIn(0f, 360f) }
    }

    suspend fun setDockPackages(packages: List<String>) {
        context.launcherDataStore.edit {
            it[Keys.DOCK_PACKAGES] = packages.take(4).joinToString(",")
        }
    }
}
