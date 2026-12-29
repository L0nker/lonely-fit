package com.lonelyfit.app

import android.content.Context
import android.util.Log
import com.lonelyfit.app.data.OfficialExerciseMediaCatalog
import com.lonelyfit.app.data.WorkoutCatalog
import java.io.File

/** Installs only the official exercise media shipped in the APK. */
internal object ExerciseOfflineMediaInstaller {
    private const val ASSET_ROOT = "exercise_media"
    private const val TAG = "LonelyFitOfficialMedia"

    fun install(context: Context): Boolean {
        val root = ExerciseOfflineMediaStore.root(context)
        val version = runCatching {
            context.assets.open("$ASSET_ROOT/pack-version.txt").bufferedReader().use { it.readText().trim() }
        }.getOrNull()?.takeIf { it == "official-gifs-v1.0.62" } ?: return false
        val marker = File(root, "official-pack-version.txt")
        if (marker.isFile && marker.readText().trim() == version && ExerciseOfflineMediaStore.isComplete(context)) {
            return true
        }

        return runCatching {
            // Remove old downloaded/legacy media so older external sources cannot be reused.
            if (root.exists() && !root.deleteRecursively()) error("Não foi possível remover o pacote antigo de mídia.")
            val oldCacheDirectories = listOf(
                File(context.filesDir, "exercise_media_cache"),
                File(context.cacheDir, "image_cache")
            )
            oldCacheDirectories.forEach { oldCache -> if (oldCache.exists()) oldCache.deleteRecursively() }
            if (!root.mkdirs() && !root.isDirectory) error("Não foi possível criar $root")
            copyAssetTree(context, ASSET_ROOT, root)
            marker.writeText(version)
            ExerciseOfflineMediaStore.isComplete(context).also { complete ->
                if (!complete) error("O pacote oficial de demonstrações não passou na validação.")
            }
        }.onFailure { Log.e(TAG, "Falha ao instalar a biblioteca oficial de exercícios.", it) }.getOrDefault(false)
    }

    private fun copyAssetTree(context: Context, assetPath: String, destination: File) {
        val children = context.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            val parent = destination.parentFile ?: error("Diretório de destino ausente")
            if (!parent.exists() && !parent.mkdirs()) error("Não foi possível criar $parent")
            context.assets.open(assetPath).use { input ->
                destination.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            return
        }
        if (!destination.exists() && !destination.mkdirs()) error("Não foi possível criar $destination")
        children.forEach { child -> copyAssetTree(context, "$assetPath/$child", File(destination, child)) }
    }
}

internal data class OfficialExerciseMediaFiles(
    val gif: File,
    val startFrame: File,
    val endFrame: File
)

/** Strict lookup into the 75-entry media allowlist. Unknown names have no fallback. */
internal object ExerciseOfflineMediaStore {
    private const val MIN_GIF_BYTES = 5_000L
    private const val MIN_WEBP_BYTES = 500L

    fun root(context: Context): File = File(context.filesDir, "exercise_media_assets")

    fun slug(value: String): String = OfficialExerciseMediaCatalog.slug(value)

    fun mediaFiles(context: Context, exerciseName: String): OfficialExerciseMediaFiles? {
        val entry = OfficialExerciseMediaCatalog.entryFor(exerciseName) ?: return null
        val directory = File(root(context), "official/${entry.assetKey}")
        val gif = File(directory, "demo.gif")
        val start = File(directory, "start.webp")
        val end = File(directory, "end.webp")
        if (!isValid(gif, MIN_GIF_BYTES) || !isValid(start, MIN_WEBP_BYTES) || !isValid(end, MIN_WEBP_BYTES)) return null
        return OfficialExerciseMediaFiles(gif = gif, startFrame = start, endFrame = end)
    }

    fun gifFile(context: Context, exerciseName: String): File? = mediaFiles(context, exerciseName)?.gif

    fun webpFrameFile(context: Context, exerciseName: String, frame: String): File? {
        val files = mediaFiles(context, exerciseName) ?: return null
        return when (frame) {
            "start" -> files.startFrame
            "end" -> files.endFrame
            else -> null
        }
    }

    fun isComplete(context: Context): Boolean {
        val entries = OfficialExerciseMediaCatalog.entries
        if (entries.size != 75 || entries.map { it.exerciseName }.toSet().size != 75) return false
        if (entries.map { it.assetKey }.toSet().size != 75) return false
        val bankNames = WorkoutCatalog.exerciseBank.map { it.name }.toSet()
        if (bankNames.size != 75 || bankNames != entries.map { it.exerciseName }.toSet()) return false
        return entries.all { entry ->
            val directory = File(root(context), "official/${entry.assetKey}")
            isValid(File(directory, "demo.gif"), MIN_GIF_BYTES) &&
                isValid(File(directory, "start.webp"), MIN_WEBP_BYTES) &&
                isValid(File(directory, "end.webp"), MIN_WEBP_BYTES)
        }
    }

    private fun isValid(file: File, minimumBytes: Long): Boolean = file.isFile && file.length() >= minimumBytes
}
