package com.lonelyfit.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.lonelyfit.app.data.ExerciseSpec
import com.lonelyfit.app.data.OfficialExerciseMediaCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/** Exercise demonstrations are loaded exclusively from the approved local Gifs.zip media pack. */
@Composable
fun ExerciseDemo(exercise: ExerciseSpec, modifier: Modifier = Modifier) {
    val context = LocalPlatformContext.current
    val canonical = remember(exercise.name) {
        OfficialExerciseMediaCatalog.entryFor(exercise.name)?.exerciseName ?: exercise.name
    }
    val mediaStateFlow = remember(context) {
        (context.applicationContext as? LonelyFitApplication)?.mediaInstallState
            ?: MutableStateFlow(ExerciseMediaInstallState.FAILED)
    }
    val mediaInstallState by mediaStateFlow.collectAsState()
    val files = remember(canonical, mediaInstallState) {
        if (mediaInstallState == ExerciseMediaInstallState.READY) {
            ExerciseOfflineMediaStore.mediaFiles(context, canonical)
        } else {
            null
        }
    }
    val palette = fitPalette()
    val shape = RoundedCornerShape(14.dp)
    var gifFailed by remember(canonical) { mutableStateOf(false) }
    var framesFailed by remember(canonical) { mutableStateOf(false) }
    var showEnd by remember(canonical) { mutableStateOf(false) }

    LaunchedEffect(files, gifFailed, framesFailed) {
        if (!gifFailed || files == null || framesFailed) return@LaunchedEffect
        while (true) {
            delay(950L)
            showEnd = !showEnd
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220))
            .aspectRatio(478f / 356f)
            .clip(shape)
            .background(palette.panelRaised),
        contentAlignment = Alignment.Center
    ) {
        when {
            files != null && !gifFailed -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(files.gif)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .networkCachePolicy(CachePolicy.DISABLED)
                        .crossfade(120)
                        .build(),
                    contentDescription = "Demonstração animada oficial de ${exercise.name}",
                    modifier = Modifier.fillMaxSize().clip(shape),
                    contentScale = ContentScale.Fit,
                    onError = { gifFailed = true }
                )
            }
            files != null && !framesFailed -> {
                Crossfade(
                    targetState = showEnd,
                    animationSpec = tween(260),
                    label = "official-exercise-frames-${canonical}"
                ) { endFrame ->
                    val frame = if (endFrame) files.endFrame else files.startFrame
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(frame)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .networkCachePolicy(CachePolicy.DISABLED)
                            .crossfade(120)
                            .build(),
                        contentDescription = "Quadro oficial de ${exercise.name}",
                        modifier = Modifier.fillMaxSize().clip(shape),
                        contentScale = ContentScale.Fit,
                        onError = { framesFailed = true }
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (mediaInstallState == ExerciseMediaInstallState.INSTALLING) {
                            "Preparando biblioteca oficial"
                        } else {
                            "Demonstração indisponível"
                        },
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (mediaInstallState == ExerciseMediaInstallState.INSTALLING) {
                            "Os arquivos oficiais estão sendo preparados no aparelho."
                        } else {
                            "Este exercício não possui mídia válida na biblioteca oficial instalada."
                        },
                        color = palette.muted,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomStart),
            color = palette.background.copy(alpha = 0.76f),
            shape = RoundedCornerShape(topEnd = 9.dp)
        ) {
            Text(
                if (files != null && !gifFailed) "GIF OFICIAL · OFFLINE" else "MÍDIA OFICIAL · OFFLINE",
                color = palette.text,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.55.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
    }
}
