package com.liquidos.launcher.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.os.Process
import android.os.UserHandle
import com.liquidos.launcher.domain.model.AppItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepositoryImpl(
    private val context: Context,
    private val scope: CoroutineScope
) : AppRepository {

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val _installedApps = MutableStateFlow<List<AppItem.SingleApp>>(emptyList())
    override val installedApps: StateFlow<List<AppItem.SingleApp>> = _installedApps.asStateFlow()

    private val packageCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = triggerRefresh()
        override fun onPackageAdded(packageName: String, user: UserHandle) = triggerRefresh()
        override fun onPackageChanged(packageName: String, user: UserHandle) = triggerRefresh()
        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = triggerRefresh()
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = triggerRefresh()
    }

    init {
        launcherApps.registerCallback(packageCallback)
        triggerRefresh()
    }

    private fun triggerRefresh() {
        scope.launch { refreshApps() }
    }

    override suspend fun refreshApps() = withContext(Dispatchers.IO) {
        val selfPackage = context.packageName
        val activities = launcherApps.getActivityList(null, Process.myUserHandle())
        val mapped = activities
            .filter { it.applicationInfo.packageName != selfPackage }
            .map { info ->
                val appInfo = info.applicationInfo
                val label = info.label?.toString()?.ifBlank { appInfo.packageName } ?: appInfo.packageName
                AppItem.SingleApp(
                    packageName = appInfo.packageName,
                    activityName = info.componentName.className,
                    label = label,
                    category = AppCategorizer.categorize(appInfo.category, appInfo.packageName, label)
                )
            }
            .sortedBy { it.label.lowercase() }

        _installedApps.value = mapped
    }

    override fun launchApp(app: AppItem.SingleApp, sourceBounds: Rect?): Boolean {
        return runCatching {
            val component = ComponentName(app.packageName, app.activityName)
            launcherApps.startMainActivity(component, Process.myUserHandle(), sourceBounds, null)
            true
        }.getOrDefault(false)
    }
}
