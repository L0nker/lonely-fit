package com.lonelyfit.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.request.transformations
import com.lonelyfit.app.data.ExerciseSpec
import com.lonelyfit.app.data.FitRepository
import com.lonelyfit.app.data.WorkoutCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One cache entry to warm on disk. Requests are deliberately processed serially. */
internal data class ExerciseMediaPrefetchItem(
    val url: String,
    val diskCacheKey: String,
    val targetColor: Int? = null
)

/** One logical image with ordered mirrors; the first successful source wins. */
internal data class ExerciseMediaPrefetchTask(
    val alternatives: List<ExerciseMediaPrefetchItem>,
    val exerciseNames: Set<String> = emptySet()
)

private const val DARK_DEMO_SURFACE = 0xFF252B38.toInt()
private const val LIGHT_DEMO_SURFACE = 0xFFEEF1F6.toInt()
private const val TAG = "LonelyFitMediaCache"

/**
 * Builds the complete media queue for the exercise bank and saved user plans.
 * Both themes and both CDN origins are included, so the UI can open cached media
 * after a restart, without internet, or when the primary raw GitHub host is down.
 */
internal fun buildExerciseMediaPrefetchQueue(
    exercises: List<ExerciseSpec>
): List<ExerciseMediaPrefetchTask> {
    val queue = LinkedHashMap<String, ExerciseMediaPrefetchTask>()

    fun enqueue(key: String, task: ExerciseMediaPrefetchTask) {
        val existing = queue[key]
        queue[key] = if (existing == null) task else existing.copy(
            exerciseNames = existing.exerciseNames + task.exerciseNames
        )
    }

    exercises.forEach { exercise ->
        exactDemoGifUrl(exercise)
            ?.takeIf { it.startsWith("https://") }
            ?.let { url ->
                val key = "lonelyfit-exercise-gif:$url"
                enqueue(
                    key,
                    ExerciseMediaPrefetchTask(
                        alternatives = listOf(ExerciseMediaPrefetchItem(url, key)),
                        exerciseNames = setOf(exercise.name)
                    )
                )
            }

        // Group providers for each frame. The primary host is tried first; jsDelivr
        // is requested only if the original file cannot be retrieved.
        demoCandidateIds(exercise).forEach { demoId ->
            // Do not treat a single still `hold` illustration as a completed demo.
            // If the primary source has no movement frames, the exact-name animated
            // fallback is downloaded below.
            val frames = listOf("start", "end")

            frames.forEach { frame ->
                listOf(DARK_DEMO_SURFACE, LIGHT_DEMO_SURFACE).forEach { targetColor ->
                    val primaryUrl = "$PRIMARY_DEMO_BASE_URL/$demoId/$frame.webp"
                    val mirrorUrl = "$MIRROR_DEMO_BASE_URL/$demoId/$frame.webp"
                    val alternatives = listOf(primaryUrl, mirrorUrl).map { url ->
                        val key = "lonelyfit-exercise-frame:$url:$targetColor"
                        ExerciseMediaPrefetchItem(url, key, targetColor)
                    }
                    val taskKey = "$demoId/$frame/$targetColor"
                    enqueue(
                        taskKey,
                        ExerciseMediaPrefetchTask(
                            alternatives = alternatives,
                            exerciseNames = setOf(exercise.name)
                        )
                    )
                }
            }
        }
    }

    return queue.values.toList()
}

/**
 * Downloads one media asset at a time into Coil's persistent private disk cache.
 * If Android kills the process, the next launch replays the queue; successful
 * entries are served from disk and are not downloaded again.
 */
internal suspend fun prefetchExerciseMedia(
    context: Context,
    imageLoader: ImageLoader,
    exercises: List<ExerciseSpec>
): Int = withContext(Dispatchers.IO) {
    // A complete build-time pack is the source of truth. Do not contact any CDN
    // or hosted exercise API while a complete offline pack is installed.
    if (ExerciseOfflineMediaStore.isComplete(context)) {
        Log.i(TAG, "Pacote offline completo: pré-carga de rede desativada.")
        return@withContext 0
    }

    val queue = buildExerciseMediaPrefetchQueue(exercises)

    var successful = 0
    var processed = 0
    val exercisesNeedingFallback = LinkedHashSet<String>()
    exercises.filter { exactDemoGifUrl(it).isNullOrBlank() && demoCandidateIds(it).isEmpty() }
        .forEach { exercisesNeedingFallback.add(it.name) }

    for (task in queue) {
        var resolved = false
        val allowNetwork = hasValidatedInternet(context)

        // Coil first checks its persistent disk cache; when online it also tries
        // both origins. Never block the startup queue waiting for connectivity:
        // cached alternate media for later exercises must still be discovered offline.
        for (item in task.alternatives) {
            val builder = ImageRequest.Builder(context)
                .data(item.url)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(if (allowNetwork) CachePolicy.ENABLED else CachePolicy.DISABLED)
                .diskCacheKey(item.diskCacheKey)
                .crossfade(false)

            if (item.targetColor != null) {
                builder
                    .allowHardware(false)
                    .transformations(ThemeBackdropCropTransformation(item.targetColor))
            }

            val result = runCatching { imageLoader.execute(builder.build()) }.getOrNull()
            if (result is coil3.request.SuccessResult) {
                successful += 1
                resolved = true
                break // Prefer one working source; do not store duplicate mirrors.
            }
        }

        if (!resolved) exercisesNeedingFallback.addAll(task.exerciseNames)

        processed += 1
        // Keep startup traffic predictable and avoid opening parallel requests.
        delay(90L)
    }

    // Resolve and store the looping video first. The exact-name SVG catalogue is
    // only the final backup, and is never selected by muscle group alone.
    val uniqueExercises = exercises.distinctBy { it.name.lowercase() }
    for (exerciseName in exercisesNeedingFallback) {
        val exercise = uniqueExercises.firstOrNull { it.name.equals(exerciseName, ignoreCase = true) }
            ?: continue
        val allowFallbackNetwork = hasValidatedInternet(context)
        val video = runCatching {
            ExerciseVideoFallback.resolveAndCache(
                context = context,
                exercise = exercise,
                allowNetwork = allowFallbackNetwork
            )
        }.getOrNull()
        if (video != null && video.exists() && video.length() > 1_024L) {
            successful += 1
        } else {
            val animatedFrames = runCatching {
                ExerciseFlowAnimationFallback.resolveAndCache(context, exercise, allowFallbackNetwork)
            }.getOrNull()
            if (animatedFrames != null && animatedFrames.frames.all { it.exists() && it.length() > 0L }) {
                successful += 1
            }
        }
        delay(120L)
    }

    Log.i(
        TAG,
        "Fila concluída: $processed/${queue.size} itens processados; $successful carregados; " +
            "${exercisesNeedingFallback.size} exercícios receberam busca de mídia alternativa."
    )
    successful
}

internal fun hasValidatedInternet(context: Context): Boolean {
    return runCatching {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return@runCatching false
        val capabilities = manager.getNetworkCapabilities(network) ?: return@runCatching false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }.getOrDefault(false)
}

/**
 * Starts from the app process without blocking the first screen. The work is
 * intentionally process-scoped: if Android stops the app, the next launch replays
 * the queue and the persistent Coil disk cache skips already saved media.
 */
internal object ExerciseMediaPrefetcher {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start(context: Context, imageLoader: ImageLoader) {
        val appContext = context.applicationContext
        scope.launch {
            // A complete pack must remain completely offline after installation.
            if (ExerciseOfflineMediaStore.isComplete(appContext)) {
                Log.i(TAG, "Pacote offline completo: nenhuma conexão de mídia será iniciada.")
                return@launch
            }
            // Begin warming media almost immediately without blocking the UI thread.
            delay(250L)
            // Read saved plans off the main thread so app launch is never blocked
            // by profile JSON parsing or a large user-created exercise library.
            val result = runCatching {
                val exercises = withContext(Dispatchers.IO) {
                    buildList {
                        addAll(WorkoutCatalog.exerciseBank)
                        addAll(FitRepository(appContext).loadCustomPlans().flatMap { it.exercises })
                    }
                }
                prefetchExerciseMedia(appContext, imageLoader, exercises)
            }
            result.onFailure {
                Log.w(TAG, "Não foi possível completar a pré-carga das demonstrações.", it)
            }

            // If launch happened offline, the first pass still checks every local
            // cache. Wait for connectivity once, then replay the queue to download
            // any missing media without forcing the user to reopen the app.
            if (!hasValidatedInternet(appContext)) {
                while (!hasValidatedInternet(appContext)) delay(15_000L)
                runCatching {
                    val exercises = withContext(Dispatchers.IO) {
                        buildList {
                            addAll(WorkoutCatalog.exerciseBank)
                            addAll(FitRepository(appContext).loadCustomPlans().flatMap { it.exercises })
                        }
                    }
                    prefetchExerciseMedia(appContext, imageLoader, exercises)
                }.onFailure {
                    Log.w(TAG, "A retomada da pré-carga após conexão falhou.", it)
                }
            }
        }
    }
}
