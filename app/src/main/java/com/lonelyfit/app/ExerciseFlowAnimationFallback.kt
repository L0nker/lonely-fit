package com.lonelyfit.app

import android.content.Context
import com.lonelyfit.app.data.ExerciseSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer

/** A downloaded, exact-exercise SVG animation stored in the app's private files directory. */
internal data class CachedExerciseAnimation(
    val exerciseName: String,
    val frames: List<File>,
    val sequence: List<Int>,
    val frameDurationMs: Long
)

internal data class FlowExerciseAnimationEntry(
    val id: String,
    val name: String,
    val framePaths: List<String>,
    val sequence: List<Int>,
    val frameDurationMs: Long
)

/**
 * Last-resort animated illustration source. The data catalogue is searched by the
 * exact English exercise names/synonyms already allowlisted for each Lonely Fit
 * exercise. It never searches by muscle group and never substitutes a different
 * movement just because it targets the same muscle.
 *
 * Only assets individually marked CC0-1.0 by the source dataset are accepted.
 */
internal object ExerciseFlowAnimationFallback {
    private const val CATALOG_URL =
        "https://raw.githubusercontent.com/ozansozuozgit/flow-exercise-dataset/main/data/exercises.json"
    private const val CATALOG_MIRROR_URL =
        "https://cdn.jsdelivr.net/gh/ozansozuozgit/flow-exercise-dataset@main/data/exercises.json"
    private const val RAW_ASSET_BASE =
        "https://raw.githubusercontent.com/ozansozuozgit/flow-exercise-dataset/main/"
    private const val MIRROR_ASSET_BASE =
        "https://cdn.jsdelivr.net/gh/ozansozuozgit/flow-exercise-dataset@main/"

    private const val CATALOG_MAX_BYTES = 12L * 1024L * 1024L
    private const val SVG_MAX_BYTES = 700L * 1024L
    private const val SVG_MIN_BYTES = 80L
    private const val CATALOG_TTL_MS = 7L * 24L * 60L * 60L * 1_000L
    private const val FAILED_CATALOG_RETRY_MS = 30_000L
    private const val MAX_SVG_CACHE_BYTES = 260L * 1024L * 1024L

    private val catalogMutex = Mutex()
    private val assetMutex = Mutex()
    @Volatile private var memoryCatalog: List<FlowExerciseAnimationEntry>? = null
    @Volatile private var catalogRetryAfterMs: Long = 0L

    /** Pure matcher exposed to unit tests. A result must have exact allowlisted name. */
    internal fun matchEntries(
        entries: List<FlowExerciseAnimationEntry>,
        searchProfile: ExerciseVideoSearchProfile
    ): FlowExerciseAnimationEntry? {
        val accepted = searchProfile.acceptedNames.map(::normalizeName).toSet()
        val preferredName = normalizeName(searchProfile.query)
        return entries
            .filter { normalizeName(it.name) in accepted }
            .sortedWith(
                compareBy<FlowExerciseAnimationEntry> { if (normalizeName(it.name) == preferredName) 0 else 1 }
                    .thenBy { it.framePaths.size }
            )
            .firstOrNull()
    }

    private fun matchCatalogResponse(
        response: JSONArray,
        searchProfile: ExerciseVideoSearchProfile
    ): FlowExerciseAnimationEntry? {
        val entries = buildList {
            for (index in 0 until response.length()) {
                response.optJSONObject(index)?.let(::parseEntry)?.let(::add)
            }
        }
        return matchEntries(entries, searchProfile)
    }

    suspend fun resolveAndCache(
        context: Context,
        exercise: ExerciseSpec,
        allowNetwork: Boolean = true
    ): CachedExerciseAnimation? = withContext(Dispatchers.IO) {
            val searchProfile = ExerciseVideoFallback.searchProfile(exercise) ?: return@withContext null
            val catalog = loadCatalog(context, allowNetwork) ?: return@withContext null
            val entry = matchCatalogResponse(catalog, searchProfile) ?: return@withContext null
            val cacheDir = File(context.filesDir, "exercise_media_assets/flow-svg/${entry.id}")
            if (!cacheDir.exists() && !cacheDir.mkdirs()) return@withContext null

            val files = entry.framePaths.mapIndexed { index, path ->
                assetMutex.withLock {
                    val destination = File(cacheDir, "frame-$index.svg")
                    if (destination.exists() && isValidSvg(destination)) {
                        destination
                    } else {
                        if (allowNetwork) downloadSvg(path, destination) else null
                    }
                } ?: return@withContext null
            }

            if (files.size < 2 || entry.sequence.size < 2 || entry.sequence.any { it !in files.indices }) {
                return@withContext null
            }
            trimSvgCache(File(context.filesDir, "exercise_media_assets/flow-svg"))
            CachedExerciseAnimation(
                exerciseName = entry.name,
                frames = files,
                sequence = entry.sequence,
                frameDurationMs = entry.frameDurationMs.coerceIn(140L, 900L)
            )
        }

    private suspend fun loadCatalog(
        context: Context,
        allowNetwork: Boolean
    ): List<FlowExerciseAnimationEntry>? = catalogMutex.withLock {
        memoryCatalog?.let { return@withLock it }
        val catalogFile = File(context.filesDir, "exercise_media_assets/flow-exercises.json")
        val fileIsFresh = catalogFile.exists() &&
            catalogFile.length() in 100L..CATALOG_MAX_BYTES &&
            System.currentTimeMillis() - catalogFile.lastModified() < CATALOG_TTL_MS

        if (allowNetwork && !fileIsFresh && System.currentTimeMillis() >= catalogRetryAfterMs) {
            val downloaded = downloadCatalog(catalogFile)
            if (downloaded == null) {
                catalogRetryAfterMs = System.currentTimeMillis() + FAILED_CATALOG_RETRY_MS
            }
        }

        if (!catalogFile.exists() || catalogFile.length() !in 100L..CATALOG_MAX_BYTES) {
            return@withLock null
        }

        val parsed = runCatching {
            val json = JSONArray(catalogFile.readText(Charsets.UTF_8))
            buildList {
                for (index in 0 until json.length()) {
                    json.optJSONObject(index)?.let(::parseEntry)?.let(::add)
                }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }

        memoryCatalog = parsed
        parsed
    }

    private fun parseEntry(item: JSONObject): FlowExerciseAnimationEntry? {
        val animation = item.optJSONObject("animation") ?: return null
        if (!animation.optString("license").equals("CC0-1.0", ignoreCase = true)) return null
        if (item.optString("mediaStatus") != "custom-svg") return null

        val id = item.optString("id").takeIf { it.matches(Regex("[A-Za-z0-9_-]{1,12}")) } ?: return null
        val name = item.optString("name").trim().takeIf { it.isNotEmpty() } ?: return null
        val framesArray = animation.optJSONArray("frames") ?: return null
        if (framesArray.length() !in 2..4) return null

        val paths = buildList {
            for (index in 0 until framesArray.length()) {
                val path = framesArray.optString(index)
                if (!path.matches(Regex("assets/[A-Za-z0-9_-]{1,12}/frame-0[0-3]\\.svg"))) return null
                add(path)
            }
        }

        val sequenceArray = animation.optJSONArray("sequence") ?: return null
        val sequence = buildList {
            for (index in 0 until sequenceArray.length()) {
                val frameIndex = sequenceArray.optInt(index, -1)
                if (frameIndex !in paths.indices) return null
                add(frameIndex)
            }
        }
        if (sequence.size !in 2..24 || sequence.distinct().size < 2) return null

        return FlowExerciseAnimationEntry(
            id = id,
            name = name,
            framePaths = paths,
            sequence = sequence,
            frameDurationMs = animation.optLong("frameDurationMs", 240L).coerceIn(100L, 1_200L)
        )
    }

    private fun downloadCatalog(destination: File): File? {
        destination.parentFile?.let { if (!it.exists()) it.mkdirs() }
        val partial = File(destination.parentFile, destination.name + ".part")
        val bytes = readUrl(CATALOG_URL, CATALOG_MAX_BYTES)
            ?: readUrl(CATALOG_MIRROR_URL, CATALOG_MAX_BYTES)
            ?: return null
        val valid = runCatching { JSONArray(String(bytes, Charsets.UTF_8)).length() > 0 }.getOrDefault(false)
        if (!valid) return null
        return runCatching {
            partial.writeBytes(bytes)
            if (destination.exists()) destination.delete()
            if (!partial.renameTo(destination)) {
                partial.copyTo(destination, overwrite = true)
                partial.delete()
            }
            destination
        }.getOrNull().also { partial.delete() }
    }

    private fun downloadSvg(relativePath: String, destination: File): File? {
        if (!relativePath.matches(Regex("assets/[A-Za-z0-9_-]{1,12}/frame-0[0-3]\\.svg"))) return null
        val partial = File(destination.parentFile, destination.name + ".part")
        val bytes = readUrl(RAW_ASSET_BASE + relativePath, SVG_MAX_BYTES)
            ?: readUrl(MIRROR_ASSET_BASE + relativePath, SVG_MAX_BYTES)
            ?: return null
        val svgText = String(bytes, Charsets.UTF_8)
        if (bytes.size.toLong() < SVG_MIN_BYTES || !svgText.contains("<svg", ignoreCase = true)) return null
        return runCatching {
            partial.writeBytes(bytes)
            if (destination.exists()) destination.delete()
            if (!partial.renameTo(destination)) {
                partial.copyTo(destination, overwrite = true)
                partial.delete()
            }
            destination.takeIf(::isValidSvg)
        }.getOrNull().also { partial.delete() }
    }

    private fun readUrl(url: String, maxBytes: Long): ByteArray? {
        val parsed = runCatching { URL(url) }.getOrNull() ?: return null
        if (parsed.protocol != "https" || parsed.host !in setOf("raw.githubusercontent.com", "cdn.jsdelivr.net")) return null
        val connection = (parsed.openConnection() as HttpURLConnection).apply {
            connectTimeout = 7_000
            readTimeout = 10_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "LonelyFit-Android")
            setRequestProperty("Accept", "application/json,image/svg+xml,text/plain,*/*")
            instanceFollowRedirects = true
        }
        try {
            if (connection.responseCode !in 200..299) return null
            val length = connection.contentLengthLong
            if (length > maxBytes) return null
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(8 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > maxBytes) return null
                    output.write(buffer, 0, read)
                }
            }
            return output.toByteArray()
        } catch (_: Exception) {
            return null
        } finally {
            connection.disconnect()
        }
    }

    private fun isValidSvg(file: File): Boolean {
        if (!file.isFile || file.length() !in SVG_MIN_BYTES..SVG_MAX_BYTES) return false
        return runCatching {
            file.inputStream().bufferedReader(Charsets.UTF_8).use { reader ->
                val header = CharArray(2_048)
                val read = reader.read(header)
                read > 0 && String(header, 0, read).contains("<svg", ignoreCase = true)
            }
        }.getOrDefault(false)
    }

    private fun trimSvgCache(directory: File) {
        val files = directory.walkTopDown()
            .filter { it.isFile && it.extension.equals("svg", ignoreCase = true) }
            .sortedBy { it.lastModified() }
            .toList()
        var total = files.sumOf { it.length() }
        for (file in files) {
            if (total <= MAX_SVG_CACHE_BYTES) break
            val size = file.length()
            if (file.delete()) total -= size
        }
    }

    private fun normalizeName(value: String): String = Normalizer
        .normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")
}
