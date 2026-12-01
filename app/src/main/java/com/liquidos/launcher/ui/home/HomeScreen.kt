package com.liquidos.launcher.ui.home

import android.graphics.Rect
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.liquidos.launcher.data.datastore.IconThemeMode
import com.liquidos.launcher.domain.model.AppItem
import com.liquidos.launcher.sensor.rememberGyroParallaxState
import com.liquidos.launcher.service.LiquidAccessibilityService
import com.liquidos.launcher.ui.components.AppFolderIconView
import com.liquidos.launcher.ui.components.AppIconView
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.components.ZoomLaunchContainer
import com.liquidos.launcher.ui.island.DynamicIslandState
import com.liquidos.launcher.ui.island.DynamicIslandView
import com.liquidos.launcher.ui.overlay.AssistiveTouchOrb
import com.liquidos.launcher.ui.overlay.ControlCenterOverlay
import com.liquidos.launcher.ui.overlay.NotificationCenterOverlay
import com.liquidos.launcher.ui.overlay.SpotlightOverlay
import com.liquidos.launcher.ui.overlay.StandByScreenOverlay
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography
import com.liquidos.launcher.ui.viewmodel.LauncherUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit,
    onSetJiggleMode: (Boolean) -> Unit,
    onToggleMultiSelect: (String) -> Unit,
    onRemoveItem: (Int, String) -> Unit,
    onOpenFolder: (String?) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onSelectIconTheme: (IconThemeMode) -> Unit,
    onTintHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 4 })
    val parallax by rememberGyroParallaxState()
    val maxShiftPx = with(LocalDensity.current) { 14.dp.toPx() }

    var pendingLaunch by remember { mutableStateOf<Pair<AppItem.SingleApp, Rect?>?>(null) }
    var showThemePanel by remember { mutableStateOf(false) }
    var showNotificationCenter by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var showStandBy by remember { mutableStateOf(false) }
    var fallbackDimmerAlpha by remember { mutableFloatStateOf(0f) }
    var islandState by remember { mutableStateOf(DynamicIslandState()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(islandState.timerSecondsLeft) {
        if (islandState.timerSecondsLeft > 0) {
            delay(1000)
            islandState = islandState.copy(timerSecondsLeft = islandState.timerSecondsLeft - 1)
        }
    }

    ZoomLaunchContainer(
        launchOrigin = pendingLaunch?.second,
        onLaunchTransitionFinished = {
            pendingLaunch?.let { (app, bounds) -> onLaunchApp(app, bounds) }
            pendingLaunch = null
        },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    var startX = 0f
                    var totalDragY = 0f
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            startX = offset.x
                            totalDragY = 0f
                        },
                        onVerticalDrag = { _, dragAmount ->
                            totalDragY += dragAmount
                            if (totalDragY > 120f) {
                                if (startX < size.width / 2f) {
                                    showNotificationCenter = true
                                } else {
                                    showControlCenter = true
                                }
                                totalDragY = 0f
                            }
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .graphicsLayer {
                        translationX = -parallax.tilt.x * maxShiftPx * 0.35f
                        translationY = -parallax.tilt.y * maxShiftPx * 0.35f
                    }
            ) {
                DynamicIslandView(
                    state = islandState,
                    onToggleExpand = { islandState = islandState.copy(expanded = !islandState.expanded) },
                    onTogglePlayPause = { islandState = islandState.copy(isPlaying = !islandState.isPlaying) },
                    onStartOrCancelTimer = {
                        islandState = islandState.copy(
                            timerSecondsLeft = if (islandState.timerSecondsLeft > 0) 0 else 300,
                            toastMessage = if (islandState.timerSecondsLeft > 0) "Timer Dibatalkan" else "Timer 05:00 Aktif"
                        )
                    },
                    onClearToast = { islandState = islandState.copy(toastMessage = null) },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 6.dp)
                )
                if (uiState.isJiggleMode) {
                    JiggleTopBar(
                        selectedCount = uiState.selectedMultiDragIds.size,
                        specularOffset = parallax.specularCenter,
                        onThemeClick = { showThemePanel = !showThemePanel },
                        onDoneClick = {
                            showThemePanel = false
                            onSetJiggleMode(false)
                        }
                    )
                }

                if (showThemePanel && uiState.isJiggleMode) {
                    ThemeCustomizationPanel(
                        currentMode = uiState.prefs.iconThemeMode,
                        currentHue = uiState.prefs.tintHue,
                        specularOffset = parallax.specularCenter,
                        onSelectMode = onSelectIconTheme,
                        onHueChange = onTintHueChange,
                        onDismiss = { showThemePanel = false }
                    )
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    when (page) {
                        0 -> TodayViewPage()
                        1 -> HomeAppGrid(
                            items = uiState.homePage1Items,
                            uiState = uiState,
                            specularOffset = parallax.specularCenter,
                            onLaunchApp = { app, bounds -> pendingLaunch = app to bounds },
                            onEnterJiggle = { onSetJiggleMode(true) },
                            onToggleMultiSelect = onToggleMultiSelect,
                            onRemoveItem = { id -> onRemoveItem(1, id) },
                            onOpenFolder = onOpenFolder
                        )
                        2 -> HomeAppGrid(
                            items = uiState.homePage2Items,
                            uiState = uiState,
                            specularOffset = parallax.specularCenter,
                            onLaunchApp = { app, bounds -> pendingLaunch = app to bounds },
                            onEnterJiggle = { onSetJiggleMode(true) },
                            onToggleMultiSelect = onToggleMultiSelect,
                            onRemoveItem = { id -> onRemoveItem(2, id) },
                            onOpenFolder = onOpenFolder
                        )
                        3 -> AppLibraryPage(
                            allApps = uiState.allApps,
                            categorizedApps = uiState.categorizedApps,
                            onLaunchApp = { app, bounds -> pendingLaunch = app to bounds }
                        )
                    }
                }

                PageIndicator(
                    pageCount = 4,
                    currentPage = pagerState.currentPage,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(10.dp))

                FloatingDock(
                    dockApps = uiState.dockApps,
                    themeMode = uiState.prefs.iconThemeMode,
                    tintHue = uiState.prefs.tintHue,
                    specularOffset = parallax.specularCenter,
                    onLaunchApp = { app, bounds -> pendingLaunch = app to bounds }
                )
            }

            uiState.openFolder?.let { folder ->
                FolderModalOverlay(
                    folder = folder,
                    themeMode = uiState.prefs.iconThemeMode,
                    tintHue = uiState.prefs.tintHue,
                    specularOffset = parallax.specularCenter,
                    onLaunchApp = { app, bounds ->
                        onOpenFolder(null)
                        pendingLaunch = app to bounds
                    },
                    onRename = { newName -> onRenameFolder(folder.id, newName) },
                    onDismiss = { onOpenFolder(null) }
                )
            }

            if (showNotificationCenter) {
                NotificationCenterOverlay(
                    summaryState = uiState.notificationSummary,
                    specularOffset = parallax.specularCenter,
                    onDismiss = { showNotificationCenter = false }
                )
            }

            if (showControlCenter) {
                ControlCenterOverlay(
                    specularOffset = parallax.specularCenter,
                    onFallbackDimmerChange = { fallbackDimmerAlpha = it },
                    onDismiss = { showControlCenter = false }
                )
            }

            AssistiveTouchOrb(
                specularOffset = parallax.specularCenter,
                onAction = { action ->
                    when (action) {
                        "notif" -> showNotificationCenter = true
                        "cc" -> showControlCenter = true
                        "spotlight" -> showSpotlight = true
                        "standby" -> showStandBy = true
                        "home" -> scope.launch { pagerState.animateScrollToPage(1) }
                        "timer" -> islandState = islandState.copy(timerSecondsLeft = 300, toastMessage = "Timer 05:00 Aktif")
                        "lock" -> {
                            val ok = LiquidAccessibilityService.lockScreen()
                            if (!ok) islandState = islandState.copy(toastMessage = "Aktifkan Aksesibilitas untuk Kunci Layar")
                        }
                        "screenshot" -> {
                            val ok = LiquidAccessibilityService.takeScreenshot()
                            islandState = islandState.copy(
                                toastMessage = if (ok) "Screenshot Tersimpan" else "Aktifkan Aksesibilitas untuk Screenshot"
                            )
                        }
                    }
                }
            )

            if (showSpotlight) {
                SpotlightOverlay(
                    allApps = uiState.allApps,
                    specularOffset = parallax.specularCenter,
                    onLaunchApp = { app, bounds -> pendingLaunch = app to bounds },
                    onQuickToggle = { key ->
                        when (key) {
                            "standby" -> showStandBy = true
                            "senter" -> islandState = islandState.copy(toastMessage = "Senter Diubah")
                            "wifi" -> islandState = islandState.copy(toastMessage = "Pengaturan Wi-Fi")
                        }
                    },
                    onDismiss = { showSpotlight = false }
                )
            }

            if (showStandBy) {
                StandByScreenOverlay(onDismiss = { showStandBy = false })
            }

            if (fallbackDimmerAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = fallbackDimmerAlpha))
                )
            }
        }
    }
}

@Composable
private fun JiggleTopBar(
    selectedCount: Int,
    specularOffset: Offset,
    onThemeClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidGlassSurface(
            cornerRadius = 18.dp,
            specularOffset = specularOffset,
            modifier = Modifier.clickable { onThemeClick() }
        ) {
            Text(
                text = "Tema",
                style = LiquidTypography.cardTitle,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (selectedCount > 0) {
            Text(
                text = "$selectedCount dipilih",
                style = LiquidTypography.cardTitle.copy(color = LiquidColors.ActiveGreen)
            )
        }

        LiquidGlassSurface(
            cornerRadius = 18.dp,
            specularOffset = specularOffset,
            modifier = Modifier.clickable { onDoneClick() }
        ) {
            Text(
                text = "Selesai",
                style = LiquidTypography.cardTitle,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun HomeAppGrid(
    items: List<AppItem>,
    uiState: LauncherUiState,
    specularOffset: Offset,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit,
    onEnterJiggle: () -> Unit,
    onToggleMultiSelect: (String) -> Unit,
    onRemoveItem: (String) -> Unit,
    onOpenFolder: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        itemsIndexed(items, key = { _, item -> item.id }) { _, item ->
            when (item) {
                is AppItem.SingleApp -> {
                    val selected = item.id in uiState.selectedMultiDragIds
                    AppIconView(
                        app = item,
                        onClick = { bounds ->
                            if (uiState.isJiggleMode) {
                                onToggleMultiSelect(item.id)
                            } else {
                                onLaunchApp(item, bounds)
                            }
                        },
                        iconSize = 60.dp,
                        showLabel = true,
                        themeMode = uiState.prefs.iconThemeMode,
                        tintHue = uiState.prefs.tintHue,
                        isJiggleMode = uiState.isJiggleMode,
                        isSelectedForMultiDrag = selected,
                        multiDragCount = uiState.selectedMultiDragIds.size,
                        onLongClick = onEnterJiggle,
                        onRemoveClick = { onRemoveItem(item.id) }
                    )
                }
                is AppItem.AppFolder -> {
                    AppFolderIconView(
                        folder = item,
                        onClick = { onOpenFolder(item.id) },
                        specularOffset = specularOffset,
                        isJiggleMode = uiState.isJiggleMode,
                        onLongClick = onEnterJiggle,
                        onRemoveClick = { onRemoveItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderModalOverlay(
    folder: AppItem.AppFolder,
    themeMode: IconThemeMode,
    tintHue: Float,
    specularOffset: Offset,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var folderTitle by remember(folder.id, folder.label) { mutableStateOf(folder.label) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LiquidColors.OverlayScrim.copy(alpha = 0.55f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clickable(enabled = false) {},
            cornerRadius = 32.dp,
            specularOffset = specularOffset
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = folderTitle,
                    onValueChange = {
                        folderTitle = it
                        onRename(it)
                    },
                    singleLine = true,
                    textStyle = LiquidTypography.cardTitle
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.height(220.dp)
                ) {
                    itemsIndexed(folder.apps, key = { _, app -> app.id }) { _, app ->
                        AppIconView(
                            app = app,
                            onClick = { bounds -> onLaunchApp(app, bounds) },
                            iconSize = 56.dp,
                            themeMode = themeMode,
                            tintHue = tintHue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == currentPage) 7.dp else 5.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == currentPage) Color.White else Color.White.copy(alpha = 0.4f)
                    )
            )
        }
    }
}

@Composable
private fun FloatingDock(
    dockApps: List<AppItem.SingleApp>,
    themeMode: IconThemeMode,
    tintHue: Float,
    specularOffset: Offset,
    onLaunchApp: (AppItem.SingleApp, Rect?) -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 13.dp, end = 13.dp, bottom = 16.dp),
        cornerRadius = 34.dp,
        specularOffset = specularOffset
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(4).forEach { app ->
                AppIconView(
                    app = app,
                    onClick = { bounds -> onLaunchApp(app, bounds) },
                    iconSize = 58.dp,
                    showLabel = false,
                    themeMode = themeMode,
                    tintHue = tintHue
                )
            }
        }
    }
}
