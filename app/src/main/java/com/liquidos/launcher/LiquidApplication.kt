package com.liquidos.launcher

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.DataSource
import coil.fetch.DrawableResult
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.memory.MemoryCache
import coil.request.Options
import com.liquidos.launcher.data.datastore.LauncherPreferences
import com.liquidos.launcher.data.repository.AppRepository
import com.liquidos.launcher.data.repository.AppRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

data class AppIconKey(val packageName: String, val activityName: String)

private class AppIconFetcher(
    private val context: Context,
    private val key: AppIconKey
) : Fetcher {
    override suspend fun fetch(): FetchResult? {
        val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return null
        val activityInfo = launcherApps
            .getActivityList(key.packageName, Process.myUserHandle())
            .firstOrNull { it.componentName == ComponentName(key.packageName, key.activityName) }
            ?: return null
        val drawable = activityInfo.getBadgedIcon(0)
        return DrawableResult(
            drawable = drawable,
            isSampled = false,
            dataSource = DataSource.DISK
        )
    }

    class Factory(private val context: Context) : Fetcher.Factory<AppIconKey> {
        override fun create(data: AppIconKey, options: Options, imageLoader: ImageLoader): Fetcher {
            return AppIconFetcher(context, data)
        }
    }
}

class LiquidApplication : Application(), ImageLoaderFactory {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var appRepository: AppRepository
        private set
    lateinit var preferences: LauncherPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = LauncherPreferences(this)
        appRepository = AppRepositoryImpl(this, appScope)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(AppIconFetcher.Factory(applicationContext))
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    // Cap icon memory cache to keep idle RAM well below 85 MB
                    .maxSizePercent(0.10)
                    .build()
            }
            .crossfade(false)
            .build()
    }
}
