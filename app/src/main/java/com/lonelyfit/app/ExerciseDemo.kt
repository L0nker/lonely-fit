package com.lonelyfit.app

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.widget.VideoView
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.request.transformations
import coil3.size.Size
import coil3.transform.Transformation
import com.lonelyfit.app.data.ExerciseSpec
import com.lonelyfit.app.data.WorkoutCatalog
import com.lonelyfit.app.data.PixelContentCrop
import kotlinx.coroutines.delay
import java.io.File

/** Crops large dark canvas margins, then blends the remaining studio backdrop into the active theme. */
internal class ThemeBackdropCropTransformation(private val targetColor: Int) : Transformation() {
    override val cacheKey: String = "lonely-fit-theme-backdrop-crop-v1-$targetColor"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val sourcePixels = IntArray(input.width * input.height)
        input.getPixels(sourcePixels, 0, input.width, 0, 0, input.width, input.height)
        val bounds = PixelContentCrop.findBounds(sourcePixels, input.width, input.height)
        val cropWidth = bounds.width.coerceAtLeast(1)
        val cropHeight = bounds.height.coerceAtLeast(1)

        val bgR = AndroidColor.red(targetColor)
        val bgG = AndroidColor.green(targetColor)
        val bgB = AndroidColor.blue(targetColor)
        val outputPixels = IntArray(cropWidth * cropHeight)

        for (y in 0 until cropHeight) {
            val sourceRow = (bounds.top + y) * input.width + bounds.left
            val outputRow = y * cropWidth
            for (x in 0 until cropWidth) {
                val source = sourcePixels[sourceRow + x]
                val red = AndroidColor.red(source)
                val green = AndroidColor.green(source)
                val blue = AndroidColor.blue(source)
                val brightness = red * 0.2126f + green * 0.7152f + blue * 0.0722f
                val foreground = ((brightness - 5f) / 30f).coerceIn(0f, 1f)
                val outRed = (bgR + (red - bgR) * foreground).toInt().coerceIn(0, 255)
                val outGreen = (bgG + (green - bgG) * foreground).toInt().coerceIn(0, 255)
                val outBlue = (bgB + (blue - bgB) * foreground).toInt().coerceIn(0, 255)
                outputPixels[outputRow + x] = AndroidColor.argb(255, outRed, outGreen, outBlue)
            }
        }

        return Bitmap.createBitmap(cropWidth, cropHeight, Bitmap.Config.ARGB_8888).apply {
            setPixels(outputPixels, 0, cropWidth, 0, 0, cropWidth, cropHeight)
        }
    }
}

/** Canonical media metadata always wins over stale media saved by older app versions. */
internal fun canonicalExerciseMediaSpec(exercise: ExerciseSpec): ExerciseSpec =
    WorkoutCatalog.exerciseBank.firstOrNull { it.name.equals(exercise.name, ignoreCase = true) } ?: exercise

/** Returns only a primary visual explicitly assigned to this exact catalogue exercise. */
internal fun demoCandidateIds(exercise: ExerciseSpec): List<String> {
    val catalogEntry = WorkoutCatalog.exerciseBank.firstOrNull { it.name.equals(exercise.name, ignoreCase = true) }
    val exactId = catalogEntry?.demoId
    return listOfNotNull(exactId?.takeIf { it.matches(Regex("[a-z0-9-]{1,72}")) })
}

/** Uses a custom URL only for free-form exercises; built-in exercises ignore old overrides. */
internal fun exactDemoGifUrl(exercise: ExerciseSpec): String? = canonicalExerciseMediaSpec(exercise).demoGifUrl

internal data class ExerciseDemoCandidate(val id: String, val baseUrl: String)

internal const val PRIMARY_DEMO_BASE_URL =
    "https://raw.githubusercontent.com/MarvinNazari/exercise-images/main/images"
internal const val MIRROR_DEMO_BASE_URL =
    "https://cdn.jsdelivr.net/gh/MarvinNazari/exercise-images@main/images"

/** Only mirrors of the same exact exercise are tried; the movement never changes. */
internal fun demoCandidates(exercise: ExerciseSpec): List<ExerciseDemoCandidate> =
    demoCandidateIds(exercise).flatMap { id ->
        listOf(
            ExerciseDemoCandidate(id, PRIMARY_DEMO_BASE_URL),
            ExerciseDemoCandidate(id, MIRROR_DEMO_BASE_URL)
        )
    }

/** Returns one of the two frames used to animate the movement cycle. */
internal fun demoFrameName(showEnd: Boolean): String =
    if (showEnd) "end" else "start"

@Composable
fun ExerciseDemo(exercise: ExerciseSpec, modifier: Modifier = Modifier) {
    val mediaExercise = canonicalExerciseMediaSpec(exercise)
    val gifUrl = mediaExercise.demoGifUrl
    val context = LocalPlatformContext.current
    val offlinePackReady = remember(context) { ExerciseOfflineMediaStore.isComplete(context) }
    val packagedGifFile = remember(mediaExercise.name) {
        ExerciseOfflineMediaStore.gifFile(context, mediaExercise.name)
    }
    val gifSource: Any? = packagedGifFile ?: if (offlinePackReady) null else gifUrl
    val packagedVideoFile = remember(mediaExercise.name) {
        ExerciseOfflineMediaStore.videoFile(context, mediaExercise.name)
    }
    val mediaKey = "${mediaExercise.name}|${mediaExercise.demoId}|$gifSource|${mediaExercise.videoUrl}"
    val candidates = remember(mediaKey, offlinePackReady) {
        val sourceCandidates = demoCandidates(mediaExercise)
        if (!offlinePackReady) sourceCandidates else sourceCandidates.filter { candidate ->
            ExerciseOfflineMediaStore.webpFrameFile(context, candidate.id, "start") != null &&
                ExerciseOfflineMediaStore.webpFrameFile(context, candidate.id, "end") != null
        }
    }
    var candidateIndex by remember(mediaKey) { mutableStateOf(0) }
    val activeCandidate = candidates.getOrNull(candidateIndex)
    val activeDemoId = activeCandidate?.id
    val palette = fitPalette()
    val demoSurface = palette.panelRaised
    val targetColor = demoSurface.toArgb()
    val shape = RoundedCornerShape(14.dp)

    var mediaAspectRatio by remember(mediaKey) { mutableStateOf(1.05f) }
    var mediaAspectRatioLocked by remember(mediaKey) { mutableStateOf(false) }
    var showEnd by remember(mediaKey) { mutableStateOf(false) }
    var gifFailed by remember(mediaKey) { mutableStateOf(false) }
    var mediaLoaded by remember(mediaKey) { mutableStateOf(false) }
    var failedFrames by remember(activeCandidate, mediaKey) { mutableStateOf(emptySet<String>()) }
    var flowAnimation by remember(mediaKey) { mutableStateOf<CachedExerciseAnimation?>(null) }
    var flowFrameCursor by remember(mediaKey) { mutableStateOf(0) }
    var fallbackVideoPath by remember(mediaKey) { mutableStateOf<String?>(null) }
    var fallbackState by remember(mediaKey) { mutableStateOf("idle") }
    var flowSourceRejected by remember(mediaKey) { mutableStateOf(false) }
    var videoSourceRejected by remember(mediaKey) { mutableStateOf(false) }
    var fallbackRetrySignal by remember(mediaKey) { mutableStateOf(0) }

    // Every exercise must display a movement cycle. Even isometric exercises
    // use an animated demonstration of the setup/position changes when available.
    val requiredFrames = setOf("start", "end")

    val currentCandidateFailed = activeDemoId != null && failedFrames.isNotEmpty()
    val primaryExhausted = activeDemoId != null && candidateIndex >= candidates.lastIndex &&
        (failedFrames.containsAll(requiredFrames) || currentCandidateFailed)
    val hasGifSource = packagedGifFile?.isFile == true || (!offlinePackReady && !gifUrl.isNullOrBlank())
    val needsFallbackAnimation = (hasGifSource && gifFailed) ||
        (candidates.isEmpty() && !hasGifSource) || primaryExhausted

    fun updateAspectRatio(width: Int, height: Int) {
        if (!mediaAspectRatioLocked && width > 0 && height > 0) {
            mediaAspectRatio = (width.toFloat() / height.toFloat()).coerceIn(0.48f, 2.1f)
            mediaAspectRatioLocked = true
        }
    }

    // Try the exact, looping MP4 first so the fallback keeps the visual style of
    // the exercise demo. The CC0 SVG catalogue is a final backup, never a substitute
    // chosen only because it targets the same muscle. Failed lookups keep retrying.
    LaunchedEffect(mediaKey, needsFallbackAnimation, fallbackRetrySignal) {
        if (!needsFallbackAnimation || flowAnimation != null || fallbackVideoPath != null) return@LaunchedEffect
        packagedVideoFile?.takeIf { it.isFile && it.length() > 1_024L }?.let { localVideo ->
            fallbackVideoPath = localVideo.absolutePath
            fallbackAnimation = null
            fallbackState = "ready"
            mediaLoaded = true
            mediaAspectRatio = 16f / 9f
            mediaAspectRatioLocked = true
            return@LaunchedEffect
        }
        var retryDelayMs = 20_000L
        while (flowAnimation == null && fallbackVideoPath == null) {
            fallbackState = "loading"

            if (!videoSourceRejected) {
                val file = runCatching {
                    ExerciseVideoFallback.resolveAndCache(
                        context = context,
                        exercise = mediaExercise,
                        allowNetwork = !offlinePackReady && hasValidatedInternet(context)
                    )
                }.getOrNull()
                if (file != null && file.exists() && file.length() > 1_024L) {
                    fallbackVideoPath = file.absolutePath
                    fallbackState = "ready"
                    mediaAspectRatio = 16f / 9f
                    mediaAspectRatioLocked = true
                    mediaLoaded = true
                    break
                }
            }

            if (!flowSourceRejected) {
                val animation = runCatching {
                    ExerciseFlowAnimationFallback.resolveAndCache(
                        context = context,
                        exercise = mediaExercise,
                        allowNetwork = !offlinePackReady && hasValidatedInternet(context)
                    )
                }.getOrNull()
                if (animation != null && animation.frames.size >= 2 && animation.frames.all { it.exists() && it.length() > 0L }) {
                    flowAnimation = animation
                    flowFrameCursor = 0
                    fallbackState = "ready"
                    mediaLoaded = false
                    mediaAspectRatioLocked = false
                    break
                }
            }

            fallbackState = "waiting"
            delay(retryDelayMs)
            retryDelayMs = (retryDelayMs + 20_000L).coerceAtMost(120_000L)
        }
    }

    LaunchedEffect(flowSourceRejected, mediaKey) {
        if (!flowSourceRejected) return@LaunchedEffect
        delay(45_000L)
        flowSourceRejected = false
        fallbackRetrySignal += 1
    }

    LaunchedEffect(videoSourceRejected, mediaKey) {
        if (!videoSourceRejected) return@LaunchedEffect
        // Give the source a cool-down, then allow a fresh download attempt in case
        // the previous response was transient or the cached MP4 was incomplete.
        delay(30_000L)
        videoSourceRejected = false
        fallbackRetrySignal += 1
    }

    LaunchedEffect(flowAnimation) {
        val animation = flowAnimation ?: return@LaunchedEffect
        flowFrameCursor = 0
        var cursor = 0
        while (true) {
            delay(animation.frameDurationMs.coerceIn(140L, 900L))
            cursor = (cursor + 1) % animation.sequence.size
            flowFrameCursor = cursor
        }
    }

    LaunchedEffect(activeCandidate, gifUrl, gifFailed, failedFrames, mediaKey) {
        if (activeDemoId == null || (hasGifSource && !gifFailed)) {
            showEnd = false
            return@LaunchedEffect
        }
        if (failedFrames.isNotEmpty()) {
            if (candidateIndex < candidates.lastIndex) {
                candidateIndex += 1
                mediaLoaded = false
                return@LaunchedEffect
            }
            if (failedFrames.contains("start") && !failedFrames.contains("end")) {
                showEnd = true
                return@LaunchedEffect
            }
            if (failedFrames.contains("end") && !failedFrames.contains("start")) {
                showEnd = false
                return@LaunchedEffect
            }
            if (failedFrames.containsAll(requiredFrames)) return@LaunchedEffect
        }
        while (true) {
            delay(950)
            showEnd = !showEnd
        }
    }

    val videoFile = fallbackVideoPath?.let(::File)
    val flowFrame = flowAnimation?.let { animation ->
        val sequenceIndex = animation.sequence.getOrNull(flowFrameCursor) ?: 0
        animation.frames.getOrNull(sequenceIndex)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(240))
            .aspectRatio(mediaAspectRatio)
            .clip(shape)
            .background(demoSurface),
        contentAlignment = Alignment.Center
    ) {
        when {
            hasGifSource && !gifFailed -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(packagedGifFile ?: gifUrl)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .networkCachePolicy(if (offlinePackReady || packagedGifFile?.isFile == true) CachePolicy.DISABLED else CachePolicy.ENABLED)
                        .diskCacheKey("lonelyfit-exercise-gif:${packagedGifFile?.absolutePath ?: gifUrl}")
                        .crossfade(160)
                        .build(),
                    contentDescription = "Demonstração animada de ${exercise.name}",
                    modifier = Modifier.fillMaxSize().clip(shape),
                    contentScale = ContentScale.Fit,
                    onSuccess = { state ->
                        mediaLoaded = true
                        updateAspectRatio(state.result.image.width, state.result.image.height)
                    },
                    onError = {
                        gifFailed = true
                        mediaLoaded = false
                    }
                )
            }
            videoFile != null && videoFile.exists() -> {
                LoopingExerciseVideo(
                    file = videoFile,
                    modifier = Modifier.fillMaxSize(),
                    onError = {
                        videoFile.delete()
                        fallbackVideoPath = null
                        videoSourceRejected = true
                        fallbackState = "waiting"
                        mediaLoaded = false
                        fallbackRetrySignal += 1
                    }
                )
            }
            flowFrame != null && flowFrame.exists() -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(flowFrame)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .networkCachePolicy(CachePolicy.DISABLED)
                        .crossfade(90)
                        .build(),
                    contentDescription = "Animação alternativa de ${exercise.name}",
                    modifier = Modifier.fillMaxSize().clip(shape),
                    contentScale = ContentScale.Fit,
                    // The source artwork is warm-white and transparent; tint it with
                    // the active theme text color to keep contrast in both themes.
                    colorFilter = ColorFilter.tint(palette.text),
                    onSuccess = { state ->
                        mediaLoaded = true
                        updateAspectRatio(state.result.image.width, state.result.image.height)
                    },
                    onError = {
                        flowFrame.delete()
                        flowSourceRejected = true
                        flowAnimation = null
                        mediaLoaded = false
                        fallbackState = "loading"
                        fallbackRetrySignal += 1
                    }
                )
            }
            activeDemoId != null -> {
                Crossfade(
                    targetState = showEnd,
                    animationSpec = tween(durationMillis = 360),
                    label = "exercise-demo-$activeDemoId"
                ) { endFrame ->
                    val frame = demoFrameName(endFrame)
                    val url = "${activeCandidate?.baseUrl}/$activeDemoId/$frame.webp"
                    val localFrameFile = remember(activeDemoId, frame) {
                        ExerciseOfflineMediaStore.webpFrameFile(context, activeDemoId, frame)
                    }
                    val frameSource: Any = localFrameFile ?: url
                    val request = remember(url, localFrameFile, targetColor) {
                        ImageRequest.Builder(context)
                            .data(frameSource)
                            .allowHardware(false)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .networkCachePolicy(if (offlinePackReady || localFrameFile?.isFile == true) CachePolicy.DISABLED else CachePolicy.ENABLED)
                            .diskCacheKey("lonelyfit-exercise-frame:$url:$targetColor")
                            .crossfade(160)
                            .transformations(ThemeBackdropCropTransformation(targetColor))
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        contentDescription = "Demonstração ilustrativa de ${exercise.name}",
                        modifier = Modifier.fillMaxSize().clip(shape),
                        contentScale = ContentScale.Crop,
                        onSuccess = { state ->
                            mediaLoaded = true
                            updateAspectRatio(state.result.image.width, state.result.image.height)
                        },
                        onError = {
                            failedFrames = failedFrames + frame
                            mediaLoaded = false
                        }
                    )
                }
            }
        }

        if (!mediaLoaded) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = palette.accent,
                    strokeWidth = 2.dp
                )
                Text(
                    when (fallbackState) {
                        "loading" -> "Baixando a demonstração animada exata..."
                        "waiting" -> if (hasValidatedInternet(context)) {
                            "Procurando o vídeo exato do exercício..."
                        } else {
                            "Aguardando conexão para baixar a demonstração..."
                        }
                        else -> if (candidateIndex == 0) "Carregando demonstração..." else "Tentando a fonte alternativa..."
                    },
                    color = palette.muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomStart),
            color = palette.background.copy(alpha = 0.76f),
            shape = RoundedCornerShape(topEnd = 9.dp, bottomStart = 0.dp)
        ) {
            Text(
                when {
                    hasGifSource && !gifFailed -> "GIF DO EXERCÍCIO"
                    flowAnimation != null -> "ANIMAÇÃO ALTERNATIVA · CC0"
                    videoFile != null -> "VÍDEO DO EXERCÍCIO"
                    else -> "ANIMAÇÃO DO EXERCÍCIO"
                },
                color = palette.text,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun LoopingExerciseVideo(
    file: File,
    modifier: Modifier = Modifier,
    onError: () -> Unit
) {
    val videoRef = remember(file.absolutePath) { mutableStateOf<VideoView?>(null) }
    AndroidView(
        factory = { viewContext ->
            VideoView(viewContext).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                setVideoPath(file.absolutePath)
                setOnPreparedListener { player ->
                    player.isLooping = true
                    player.setVolume(0f, 0f)
                    start()
                }
                setOnCompletionListener { start() }
                setOnErrorListener { _, _, _ ->
                    onError()
                    true
                }
            }.also { videoRef.value = it }
        },
        update = { view ->
            if (!view.isPlaying) view.start()
        },
        modifier = modifier
    )
    DisposableEffect(file.absolutePath) {
        onDispose {
            videoRef.value?.stopPlayback()
            videoRef.value = null
        }
    }
}
