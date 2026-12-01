package com.liquidos.launcher.ui.viewmodel

import android.graphics.Rect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.liquidos.launcher.data.datastore.IconThemeMode
import com.liquidos.launcher.data.datastore.LauncherPreferences
import com.liquidos.launcher.data.datastore.LauncherPrefsState
import com.liquidos.launcher.data.repository.AppRepository
import com.liquidos.launcher.data.repository.NotificationRepoImpl
import com.liquidos.launcher.domain.model.AppCategory
import com.liquidos.launcher.domain.model.AppItem
import com.liquidos.launcher.domain.model.NotificationSummaryState
import com.liquidos.launcher.domain.usecase.GridReflowUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
    val homePage1Items: List<AppItem> = emptyList(),
    val homePage2Items: List<AppItem> = emptyList(),
    val dockApps: List<AppItem.SingleApp> = emptyList(),
    val allApps: List<AppItem.SingleApp> = emptyList(),
    val categorizedApps: Map<AppCategory, List<AppItem.SingleApp>> = emptyMap(),
    val prefs: LauncherPrefsState = LauncherPrefsState(),
    val isJiggleMode: Boolean = false,
    val selectedMultiDragIds: Set<String> = emptySet(),
    val openFolder: AppItem.AppFolder? = null,
    val notificationSummary: NotificationSummaryState = NotificationSummaryState()
)

private data class GridEditState(
    val customPage1: List<AppItem>? = null,
    val customPage2: List<AppItem>? = null,
    val isJiggleMode: Boolean = false,
    val selectedMultiDragIds: Set<String> = emptySet(),
    val openFolderId: String? = null
)

class LauncherViewModel(
    private val appRepository: AppRepository,
    private val preferences: LauncherPreferences
) : ViewModel() {

    private val editState = MutableStateFlow(GridEditState())

    val uiState: StateFlow<LauncherUiState> = combine(
        appRepository.installedApps,
        preferences.state,
        editState,
        NotificationRepoImpl.summaryState
    ) { apps, prefs, edit, notifSummary ->
        val badges = notifSummary.badgeCountsByPackage
        val visibleApps = apps
            .filterNot { it.isHidden }
            .map { app -> app.copy(badgeCount = badges[app.packageName] ?: 0) }
        val dockApps = if (prefs.dockPackages.isNotEmpty()) {
            prefs.dockPackages.mapNotNull { pkg -> visibleApps.firstOrNull { it.packageName == pkg } }
        } else {
            visibleApps.take(4)
        }
        val dockIds = dockApps.map { it.id }.toSet()
        val gridApps = visibleApps.filterNot { it.id in dockIds }

        fun applyBadges(items: List<AppItem>): List<AppItem> = items.map { item ->
            when (item) {
                is AppItem.SingleApp -> item.copy(badgeCount = badges[item.packageName] ?: 0)
                is AppItem.AppFolder -> item.copy(
                    apps = item.apps.map { a -> a.copy(badgeCount = badges[a.packageName] ?: 0) }
                )
            }
        }

        val page1: List<AppItem> = applyBadges(edit.customPage1 ?: gridApps.take(20))
        val page2: List<AppItem> = applyBadges(edit.customPage2 ?: gridApps.drop(20).take(20))
        val openFolder = (page1 + page2)
            .filterIsInstance<AppItem.AppFolder>()
            .firstOrNull { it.id == edit.openFolderId }

        LauncherUiState(
            homePage1Items = page1,
            homePage2Items = page2,
            dockApps = dockApps,
            allApps = visibleApps,
            categorizedApps = visibleApps.groupBy { it.category },
            prefs = prefs,
            isJiggleMode = edit.isJiggleMode,
            selectedMultiDragIds = edit.selectedMultiDragIds,
            openFolder = openFolder,
            notificationSummary = notifSummary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    fun launchApp(app: AppItem.SingleApp, sourceBounds: Rect? = null) {
        NotificationRepoImpl.clearForPackage(app.packageName)
        appRepository.launchApp(app, sourceBounds)
    }

    fun setJiggleMode(enabled: Boolean) {
        editState.update {
            it.copy(
                isJiggleMode = enabled,
                selectedMultiDragIds = if (enabled) it.selectedMultiDragIds else emptySet()
            )
        }
    }

    fun toggleMultiSelect(itemId: String) {
        editState.update { state ->
            val next = if (itemId in state.selectedMultiDragIds) {
                state.selectedMultiDragIds - itemId
            } else {
                state.selectedMultiDragIds + itemId
            }
            state.copy(selectedMultiDragIds = next)
        }
    }

    fun reorderPageItem(pageIndex: Int, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch(Dispatchers.Default) {
            updatePageItems(pageIndex) { items ->
                GridReflowUseCase.reorder(items, fromIndex, toIndex)
            }
        }
    }

    fun mergeItemsIntoFolder(pageIndex: Int, draggedId: String, targetId: String) {
        viewModelScope.launch(Dispatchers.Default) {
            updatePageItems(pageIndex) { items ->
                GridReflowUseCase.mergeIntoFolder(items, draggedId, targetId)
            }
        }
    }

    fun moveMultiSelectedTo(pageIndex: Int, targetIndex: Int) {
        val selected = editState.value.selectedMultiDragIds
        if (selected.isEmpty()) return
        viewModelScope.launch(Dispatchers.Default) {
            updatePageItems(pageIndex) { items ->
                GridReflowUseCase.moveMultiSelect(items, selected, targetIndex)
            }
            editState.update { it.copy(selectedMultiDragIds = emptySet()) }
        }
    }

    fun removePageItem(pageIndex: Int, itemId: String) {
        viewModelScope.launch(Dispatchers.Default) {
            updatePageItems(pageIndex) { items ->
                GridReflowUseCase.removeItem(items, itemId)
            }
        }
    }

    fun openFolder(folderId: String?) {
        editState.update { it.copy(openFolderId = folderId) }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch(Dispatchers.Default) {
            val current = uiState.value
            editState.update {
                it.copy(
                    customPage1 = GridReflowUseCase.renameFolder(current.homePage1Items, folderId, newName),
                    customPage2 = GridReflowUseCase.renameFolder(current.homePage2Items, folderId, newName)
                )
            }
        }
    }

    fun setIconTheme(mode: IconThemeMode) {
        viewModelScope.launch { preferences.setIconTheme(mode) }
    }

    fun setTintHue(hue: Float) {
        viewModelScope.launch { preferences.setTintHue(hue) }
    }

    private fun updatePageItems(pageIndex: Int, transform: (List<AppItem>) -> List<AppItem>) {
        val current = uiState.value
        editState.update { state ->
            when (pageIndex) {
                1 -> state.copy(customPage1 = transform(current.homePage1Items))
                2 -> state.copy(customPage2 = transform(current.homePage2Items))
                else -> state
            }
        }
    }

    class Factory(
        private val appRepository: AppRepository,
        private val preferences: LauncherPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(appRepository, preferences) as T
        }
    }
}
