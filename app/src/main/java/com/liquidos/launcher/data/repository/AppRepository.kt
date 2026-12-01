package com.liquidos.launcher.data.repository

import android.graphics.Rect
import com.liquidos.launcher.domain.model.AppItem
import kotlinx.coroutines.flow.StateFlow

interface AppRepository {
    val installedApps: StateFlow<List<AppItem.SingleApp>>
    suspend fun refreshApps()
    fun launchApp(app: AppItem.SingleApp, sourceBounds: Rect? = null): Boolean
}
