package com.lonelyfit.app

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.gif.GifDecoder
import coil3.memory.MemoryCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class ExerciseMediaInstallState {
    INSTALLING,
    READY,
    FAILED
}

/** Shared Coil loader configured only for bundled local GIF files. */
class LonelyFitApplication : Application(), SingletonImageLoader.Factory {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutableMediaInstallState = MutableStateFlow(ExerciseMediaInstallState.INSTALLING)
    internal val mediaInstallState: StateFlow<ExerciseMediaInstallState> = mutableMediaInstallState.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        // The official pack is large. Copy and validate it off the main thread to avoid a startup freeze.
        applicationScope.launch {
            val installed = ExerciseOfflineMediaInstaller.install(applicationContext)
            mutableMediaInstallState.value = if (installed) {
                android.util.Log.i(
                    "LonelyFitOfficialMedia",
                    "75 demonstrações oficiais instaladas; reprodução sem rede habilitada."
                )
                ExerciseMediaInstallState.READY
            } else {
                android.util.Log.e(
                    "LonelyFitOfficialMedia",
                    "A biblioteca oficial não passou na instalação/validação."
                )
                ExerciseMediaInstallState.FAILED
            }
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
            .components {
                add(GifDecoder.Factory())
            }
            .build()
    }
}
