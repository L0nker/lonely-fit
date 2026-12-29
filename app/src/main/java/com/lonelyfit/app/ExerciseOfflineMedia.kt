package com.lonelyfit.app

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.text.Normalizer

/** Copies the build-time media pack into private storage exactly once per pack version. */
internal object ExerciseOfflineMediaInstaller {
    private const val ASSET_ROOT = "exercise_media"
    private const val TAG = "LonelyFitOfflineMedia"

    fun install(context: Context): Boolean {
        val root = File(context.filesDir, "exercise_media_assets")
        val version = runCatching {
            context.assets.open("$ASSET_ROOT/pack-version.txt").bufferedReader().use { it.readText().trim() }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: return false
        val marker = File(root, "offline-pack-version.txt")
        if (marker.exists() && marker.readText().trim() == version) {
            return ExerciseOfflineMediaStore.isComplete(context)
        }
        return runCatching {
            if (!root.exists() && !root.mkdirs()) error("Não foi possível criar $root")
            copyAssetTree(context, ASSET_ROOT, root)
            marker.writeText(version)
            ExerciseOfflineMediaStore.isComplete(context).also { complete ->
                if (!complete) Log.w(TAG, "Pacote de mídia copiado, mas o manifesto ainda não está completo.")
            }
        }.onFailure { Log.e(TAG, "Falha ao instalar o pacote offline.", it) }.getOrDefault(false)
    }

    private fun copyAssetTree(context: Context, assetPath: String, destination: File) {
        val children = context.assets.list(assetPath).orEmpty()
        if (children.isEmpty()) {
            val parent = destination.parentFile ?: error("Diretório de destino ausente")
            if (!parent.exists() && !parent.mkdirs()) error("Não foi possível criar $parent")
            context.assets.open(assetPath).use { input -> destination.outputStream().buffered().use { output -> input.copyTo(output) } }
            return
        }
        if (!destination.exists() && !destination.mkdirs()) error("Não foi possível criar $destination")
        children.forEach { child ->
            copyAssetTree(context, "$assetPath/$child", File(destination, child))
        }
    }
}

/** Stable lookups into files copied from app/src/main/assets/exercise_media. */
internal object ExerciseOfflineMediaStore {
    private const val TAG = "LonelyFitOfflineMedia"

    fun root(context: Context): File = File(context.filesDir, "exercise_media_assets")

    fun slug(value: String): String {
        val ascii = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
        return ascii.replace(Regex("[^a-z0-9]+"), "-").trim('-')
    }

    fun gifFile(context: Context, exerciseName: String): File? =
        File(root(context), "offline/gifs/${slug(exerciseName)}.gif")
            .takeIf { it.isFile && it.length() > 5_000L }

    fun webpFrameFile(context: Context, exerciseId: String, frame: String): File? {
        if (!exerciseId.matches(Regex("[A-Za-z0-9_-]{1,80}"))) return null
        if (frame !in setOf("start", "end", "mid", "hold")) return null
        return File(root(context), "offline/webp/$exerciseId/$frame.webp")
            .takeIf { it.isFile && it.length() > 500L }
    }

    fun videoFile(context: Context, exerciseName: String): File? =
        File(root(context), "offline/videos/${slug(exerciseName)}.mp4")
            .takeIf { it.isFile && it.length() > 1_024L }

    fun isComplete(context: Context): Boolean {
        val manifest = File(root(context), "offline-manifest.json")
        if (!manifest.isFile || manifest.length() < 100L) return false
        return runCatching {
            val data = JSONObject(manifest.readText(Charsets.UTF_8))
            if (!data.optBoolean("complete", false) || data.optInt("exerciseCount") != 75) return false
            val exercises = data.optJSONArray("exercises") ?: return false
            if (exercises.length() != 75) return false
            var requiresFlowCatalog = false
            for (index in 0 until exercises.length()) {
                val exercise = exercises.optJSONObject(index) ?: return false
                if (exercise.optString("mediaType") == "svg") requiresFlowCatalog = true
                val files = exercise.optJSONArray("files") ?: return false
                if (files.length() == 0) return false
                for (fileIndex in 0 until files.length()) {
                    val relative = files.optString(fileIndex)
                    if (relative.isBlank() || relative.startsWith("/") || relative.contains("..")) return false
                    val file = File(root(context), relative)
                    if (!file.isFile || file.length() < 80L) return false
                }
            }
            if (requiresFlowCatalog) {
                val flowCatalog = File(root(context), "flow-exercises.json")
                if (!flowCatalog.isFile || flowCatalog.length() < 100L) return false
            }
            true
        }.onFailure { Log.w(TAG, "Manifesto offline inválido.", it) }.getOrDefault(false)
    }
}
