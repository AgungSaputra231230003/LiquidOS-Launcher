package com.liquidos.launcher

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.liquidos.launcher.ui.home.HomeScreen
import com.liquidos.launcher.ui.theme.LiquidOSTheme
import com.liquidos.launcher.ui.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        val app = application as LiquidApplication
        LauncherViewModel.Factory(app.appRepository, app.preferences)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)

        setContent {
            LiquidOSTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = uiState,
                    onLaunchApp = { app, bounds -> viewModel.launchApp(app, bounds) },
                    onSetJiggleMode = viewModel::setJiggleMode,
                    onToggleMultiSelect = viewModel::toggleMultiSelect,
                    onRemoveItem = viewModel::removePageItem,
                    onOpenFolder = viewModel::openFolder,
                    onRenameFolder = viewModel::renameFolder,
                    onSelectIconTheme = viewModel::setIconTheme,
                    onTintHueChange = viewModel::setTintHue
                )
            }
        }
    }
}
