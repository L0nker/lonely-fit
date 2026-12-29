package com.lonelyfit.app

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.svg.SvgDecoder

/** Shared Coil loader with a persistent on-device cache for exercise demonstrations. */
class LonelyFitApplication : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        // Install bundled media before the demo UI or fallback resolvers are initialized.
        val offlinePackInstalled = ExerciseOfflineMediaInstaller.install(applicationContext) &&
            ExerciseOfflineMediaStore.isComplete(applicationContext)
        // Keep previously downloaded fallback MP4s outside Coil's managed cache.
        ExerciseVideoFallback.migrateLegacyVideoCache(applicationContext)
        if (offlinePackInstalled) {
            android.util.Log.i("LonelyFitOfflineMedia", "Pacote local completo: demos sem rede habilitada.")
        } else {
            // A source checkout without a prepared media pack keeps the existing first-run downloader.
            val loader = SingletonImageLoader.get(applicationContext)
            ExerciseMediaPrefetcher.start(applicationContext, loader)
        }
    }

    override fun newImageLoader(context: Context): ImageLoader {
        val appContext = applicationContext
        return ImageLoader.Builder(appContext)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(appContext, 0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(appContext.filesDir.resolve("exercise_media_cache"))
                    .maxSizeBytes(200L * 1024L * 1024L)
                    .build()
            }
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }
}
