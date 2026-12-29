package com.lonelyfit.app

import android.content.Context
import com.lonelyfit.app.data.ExerciseSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.Normalizer

/** Exact-name lookups for the secondary animation catalogue. Each entry describes
 * one movement or a direct equipment variant; muscle-group-only matches are rejected. */
internal data class ExerciseVideoSearchProfile(
    val query: String,
    val acceptedNames: Set<String>,
    val preferFemale: Boolean = false
)

internal data class ExerciseVideoMatch(
    val exerciseName: String,
    val videoUrl: String
)

/** Parsed record from the static, public video catalogue. */
internal data class ExerciseVideoCatalogEntry(
    val name: String,
    val aliases: List<String>,
    val maleUrl: String,
    val femaleUrl: String
)

private fun normalizedExerciseName(value: String): String = Normalizer
    .normalize(value, Normalizer.Form.NFD)
    .replace(Regex("\\p{Mn}+"), "")
    .lowercase()
    .replace(Regex("[^a-z0-9]+"), " ")
    .trim()
    .replace(Regex("\\s+"), " ")

private fun profile(
    query: String,
    vararg acceptedNames: String,
    preferFemale: Boolean = false
) = ExerciseVideoSearchProfile(
    query = query,
    acceptedNames = (acceptedNames.toList() + query).map(::normalizedExerciseName).toSet(),
    preferFemale = preferFemale
)

/**
 * The primary CC0 illustration source is always preferred. This secondary source
 * downloads its static JSON catalogue directly and selects only an exact name or
 * an explicitly allowlisted synonym. It does not depend on a hosted search API.
 */
internal object ExerciseVideoFallback {
    private val profiles = mapOf(
        "agachamento livre" to profile("Barbell Squat", "Barbell Squat", "Barbell Back Squat", "Squat"),
        "agachamento com peso corporal" to profile("Bodyweight Squat", "Bodyweight Squat", "Air Squat"),
        "leg press 45" to profile("Leg Press", "Leg Press", "45 Degree Leg Press"),
        "cadeira extensora" to profile("Leg Extension", "Leg Extension", "Machine Leg Extension"),
        "mesa flexora" to profile("Lying Leg Curl", "Lying Leg Curl", "Leg Curl"),
        "stiff" to profile("Romanian Deadlift", "Romanian Deadlift", "Dumbbell Romanian Deadlift"),
        "stiff com mochila" to profile("Backpack Romanian Deadlift", "Backpack Romanian Deadlift", "Romanian Deadlift With Backpack", preferFemale = true),
        "elevação pélvica" to profile("Barbell Hip Thrust", "Barbell Hip Thrust", "Hip Thrust"),
        "ponte de gluteos" to profile("Glute Bridge", "Glute Bridge"),
        "abducao de quadril" to profile("Hip Abduction Machine", "Hip Abduction Machine", "Seated Hip Abduction"),
        "abducao de quadril com miniband" to profile("Banded Hip Abduction", "Banded Hip Abduction", "Standing Band Hip Abduction", "Band Hip Abduction"),
        "panturrilha em pe" to profile("Standing Calf Raise", "Standing Calf Raise", "Standing Machine Calf Raise"),
        "supino reto" to profile("Barbell Bench Press", "Barbell Bench Press", "Bench Press"),
        "supino inclinado" to profile("Incline Dumbbell Press", "Incline Dumbbell Press", "Incline Bench Press", "Dumbbell Incline Bench Press"),
        "crucifixo" to profile("Dumbbell Fly", "Dumbbell Fly", "Dumbbell Chest Fly", "Lying Dumbbell Fly"),
        "crucifixo com garrafas" to profile("Dumbbell Fly", "Dumbbell Fly", "Dumbbell Chest Fly", "Lying Dumbbell Fly", preferFemale = true),
        "crossover" to profile("Cable Standing Fly", "Cable Standing Fly", "Cable Fly", "Crossover Fly", "Standing Cable Chest Fly", "Cable Chest Crossover"),
        "desenvolvimento" to profile("Dumbbell Shoulder Press", "Dumbbell Shoulder Press", "Overhead Dumbbell Press"),
        "desenvolvimento com garrafas" to profile("Dumbbell Shoulder Press", "Dumbbell Shoulder Press", "Overhead Dumbbell Press", preferFemale = true),
        "elevação lateral" to profile("Dumbbell Lateral Raise", "Dumbbell Lateral Raise", "Lateral Raise"),
        "elevacao lateral com garrafas" to profile("Dumbbell Lateral Raise", "Dumbbell Lateral Raise", "Lateral Raise", preferFemale = true),
        "face pull" to profile("Cable Face Pull", "Cable Face Pull", "Face Pull"),
        "puxada frontal" to profile("Lat Pulldown", "Lat Pulldown", "Wide Grip Lat Pulldown"),
        "puxada neutra" to profile("Cable Close Grip Lat Pulldown", "Cable Close Grip Lat Pulldown", "Close Grip Lat Pulldown", "V-Bar Pulldown", "Cable Lat Pulldown Close Grip"),
        "remada curvada" to profile("Bent Over Barbell Row", "Bent Over Barbell Row", "Barbell Bent Over Row"),
        "remada baixa" to profile("Seated Cable Row", "Seated Cable Row", "Cable Seated Row"),
        "remada unilateral" to profile("Single Arm Dumbbell Row", "Single Arm Dumbbell Row", "One Arm Dumbbell Row"),
        "remada articulada com apoio" to profile("Lever High Row", "Lever High Row", "Machine High Row", "High Row Machine", "Chest Supported Machine Row"),
        "remada com mochila" to profile("Backpack Bent Over Row", "Backpack Bent Over Row", "Backpack Row"),
        "remada unilateral com mochila" to profile("Single Arm Backpack Row", "Single Arm Backpack Row", "One Arm Backpack Row", preferFemale = true),
        "remada com mochila apoiada" to profile("Supported Backpack Row", "Supported Backpack Row", "Chest Supported Backpack Row"),
        "rosca direta" to profile("Barbell Curl", "Barbell Curl", "Barbell Biceps Curl", "Standing Barbell Curl"),
        "rosca martelo" to profile("Dumbbell Hammer Curl", "Dumbbell Hammer Curl", "Hammer Curl"),
        "rosca com mochila" to profile("Backpack Biceps Curl", "Backpack Biceps Curl", "Backpack Curl"),
        "rosca alternada com garrafas" to profile("Alternating Dumbbell Curl", "Alternating Dumbbell Curl"),
        "rosca concentrada" to profile("Concentration Curl", "Concentration Curl", "Dumbbell Concentration Curl"),
        "rosca concentrada com mochila" to profile("Backpack Concentration Curl", "Backpack Concentration Curl", "Concentration Curl With Backpack"),
        "triceps pulley" to profile("Cable Triceps Pushdown", "Cable Triceps Pushdown", "Triceps Pushdown"),
        "triceps frances" to profile("Dumbbell Seated Triceps Extension", "Dumbbell Seated Triceps Extension", "Overhead Dumbbell Triceps Extension", "Dumbbell Overhead Triceps Extension"),
        "triceps testa com mochila" to profile("Dumbbell Seated Triceps Extension", "Dumbbell Seated Triceps Extension", "Overhead Dumbbell Triceps Extension", "Dumbbell Overhead Triceps Extension", preferFemale = true),
        "triceps coice" to profile("Dumbbell Kickback", "Dumbbell Kickback", "Dumbbell Triceps Kickback", "Triceps Kickback"),
        "triceps coice com garrafas" to profile("Dumbbell Kickback", "Dumbbell Kickback", "Dumbbell Triceps Kickback", "Triceps Kickback", preferFemale = true),
        "abdominal crunch" to profile("Crunch", "Crunch", "Abdominal Crunch"),
        "prancha" to profile("Plank", "Plank", "Forearm Plank"),
        "flexao de braco" to profile("Push Up", "Push Up", "Push-Up"),
        "flexao inclinada" to profile("Incline Push Up", "Incline Push Up", "Incline Push-Up"),
        "flexao fechada" to profile("Close Grip Push Up", "Close Grip Push Up", "Diamond Push Up", "Diamond Push-Up"),
        "afundo" to profile("Reverse Lunge", "Reverse Lunge", "Dumbbell Reverse Lunge"),
        "avanco alternado" to profile("Forward Lunge", "Forward Lunge", "Alternating Forward Lunge"),
        "levantamento terra" to profile("Barbell Deadlift", "Barbell Deadlift", "Deadlift"),
        "barra fixa" to profile("Pull Up", "Pull Up", "Pull-Up"),
        "burpee" to profile("Burpee", "Burpee"),
        "polichinelo" to profile("Jumping Jack", "Jumping Jack", "Jumping Jacks"),
        "mergulho no banco" to profile("Bench Dip", "Bench Dip", "Triceps Bench Dip"),
        "good morning" to profile("Barbell Good Morning", "Barbell Good Morning", "Good Morning"),
        "bird dog" to profile("Bird Dog", "Bird Dog"),
        "superman" to profile("Superman Exercise", "Superman Exercise", "Superman"),
        "pullover com garrafa" to profile("Dumbbell Pullover", "Dumbbell Pullover", "Dumbbell Straight Arm Pullover"),
        "pullover com mochila" to profile("Backpack Pullover", "Backpack Pullover", "Pullover With Backpack", preferFemale = true),
        "crucifixo inverso com garrafas" to profile("Bent Over Dumbbell Reverse Fly", "Bent Over Dumbbell Reverse Fly", "Dumbbell Reverse Fly"),
        "crucifixo inverso na polia" to profile("Cable Crossover Reverse Fly", "Cable Crossover Reverse Fly", "Cable Reverse Fly", "Reverse Cable Fly", "Rear Delt Cable Fly"),
        "crucifixo inverso com halteres" to profile("Incline Bench Dumbbell Reverse Fly", "Incline Bench Dumbbell Reverse Fly", "Incline Reverse Fly"),
        "elevação posterior no banco inclinado" to profile("Dumbbell Incline Rear Lateral Raise", "Dumbbell Incline Rear Lateral Raise", "Chest Supported Rear Delt Raise", "Incline Bench Rear Delt Raise"),
        "elevação posterior inclinada com garrafas" to profile("Bent Over Dumbbell Reverse Fly", "Bent Over Dumbbell Reverse Fly", "Dumbbell Reverse Fly", preferFemale = true),
        "elevação em y na polia" to profile("Cable Y Raise", "Cable Y Raise"),
        "retracao escapular na polia" to profile("Cable Scapular Retraction", "Cable Scapular Retraction", "Scapular Retraction"),
        "elevação em y com miniband" to profile("Band Y Raise", "Band Y Raise", "Resistance Band Y Raise"),
        "abertura escapular com miniband" to profile("Band Pull Apart", "Band Pull Apart", "Resistance Band Pull Apart"),
        "crucifixo inverso com miniband" to profile("Band Bent-Over Rear Lateral Raise", "Band Bent-Over Rear Lateral Raise", "Band Bent-Over Reverse Fly", "Band Rear Delt Raise"),
        "mobilidade toracica" to profile("Thoracic Rotation", "Thoracic Rotation", "Open Book Thoracic Rotation"),
        "mobilidade de quadril" to profile("Hip Mobility", "Hip Mobility", "Hip Mobility Drill"),
        "bicicleta ergometrica" to profile("Stationary Bike", "Stationary Bike", "Exercise Bike"),
        "marcha estacionaria" to profile("March In Place", "March In Place", "Marching In Place"),
        "flexao pike" to profile("Pike Push Up", "Pike Push Up", "Pike Push-Up"),
        "elevacao de panturrilha" to profile("Bodyweight Calf Raise", "Bodyweight Calf Raise")
    ).mapKeys { (name, _) -> normalizedExerciseName(name) }

    private val catalogUrls = listOf(
        "https://raw.githubusercontent.com/harshvishu/free-exercise-db-with-videos/main/data/exercises.json",
        "https://cdn.jsdelivr.net/gh/harshvishu/free-exercise-db-with-videos@main/data/exercises.json"
    )

    private const val CATALOG_MAX_BYTES = 10L * 1024L * 1024L
    private const val CATALOG_TTL_MS = 7L * 24L * 60L * 60L * 1_000L
    private const val CATALOG_RETRY_MS = 30_000L
    private const val VIDEO_CDN_HOST = "pub-585d42eb1aa64a67aedf483ec328d3fe.r2.dev"
    private const val VIDEO_CDN_PATH = "/exercise-videos/"

    private const val MIN_VIDEO_BYTES = 1_024L
    private const val MAX_VIDEO_BYTES = 40L * 1024L * 1024L
    private const val MAX_CACHE_BYTES = 180L * 1024L * 1024L

    private val catalogMutex = Mutex()
    private val downloadMutex = Mutex()
    @Volatile private var memoryCatalog: List<ExerciseVideoCatalogEntry>? = null
    @Volatile private var catalogRetryAfterMs: Long = 0L

    fun searchProfile(exercise: ExerciseSpec): ExerciseVideoSearchProfile? =
        profiles[normalizedExerciseName(exercise.name)]

    internal fun orderedVideoUrls(
        searchProfile: ExerciseVideoSearchProfile,
        maleUrl: String,
        femaleUrl: String
    ): List<String> {
        val hasPairedVisualVariant = profiles.values.any { other ->
            other !== searchProfile &&
                other.preferFemale != searchProfile.preferFemale &&
                other.acceptedNames.any { it in searchProfile.acceptedNames }
        }
        return when {
            hasPairedVisualVariant && searchProfile.preferFemale -> listOf(femaleUrl)
            hasPairedVisualVariant -> listOf(maleUrl)
            searchProfile.preferFemale -> listOf(femaleUrl, maleUrl)
            else -> listOf(maleUrl, femaleUrl)
        }.filter { it.isNotBlank() }
    }

    /** Pure matcher used by unit tests; rejects unrelated moves even if muscles overlap. */
    internal fun matchCatalogEntries(
        records: List<ExerciseVideoCatalogEntry>,
        searchProfile: ExerciseVideoSearchProfile
    ): ExerciseVideoMatch? {
        val acceptedNames = searchProfile.acceptedNames
        val exactNames = records.filter { normalizedExerciseName(it.name) in acceptedNames }
        val aliasMatches = records.filter { record ->
            normalizedExerciseName(record.name) !in acceptedNames &&
                record.aliases.any { normalizedExerciseName(it) in acceptedNames }
        }

        for (record in exactNames + aliasMatches) {
            val videoUrl = orderedVideoUrls(searchProfile, record.maleUrl, record.femaleUrl)
                .firstOrNull(::isAllowedCatalogVideoUrl)
                ?: continue
            return ExerciseVideoMatch(record.name, videoUrl)
        }
        return null
    }

    internal fun matchCatalogResponse(
        response: JSONArray,
        searchProfile: ExerciseVideoSearchProfile
    ): ExerciseVideoMatch? {
        val records = buildList {
            for (index in 0 until response.length()) {
                response.optJSONObject(index)?.let(::parseCatalogEntry)?.let(::add)
            }
        }
        return matchCatalogEntries(records, searchProfile)
    }

    private fun parseCatalogEntry(item: JSONObject): ExerciseVideoCatalogEntry? {
        val name = item.optString("name").trim().takeIf { it.isNotEmpty() } ?: return null
        val aliases = buildList {
            val values = item.optJSONArray("aliases") ?: JSONArray()
            for (index in 0 until values.length()) {
                values.optString(index).trim().takeIf { it.isNotEmpty() }?.let(::add)
            }
        }
        val videos = item.optJSONObject("videos") ?: return null
        return ExerciseVideoCatalogEntry(
            name = name,
            aliases = aliases,
            maleUrl = videos.optString("male"),
            femaleUrl = videos.optString("female")
        )
    }

    private fun isAllowedCatalogVideoUrl(value: String): Boolean = runCatching {
        val url = URL(value)
        url.protocol.equals("https", ignoreCase = true) &&
            url.host.equals(VIDEO_CDN_HOST, ignoreCase = true) &&
            url.path.startsWith(VIDEO_CDN_PATH) &&
            url.path.endsWith(".mp4", ignoreCase = true)
    }.getOrDefault(false)

    /** Move previously cached MP4s out of Coil's managed directory before it can prune it. */
    fun migrateLegacyVideoCache(context: Context) {
        val legacy = File(context.filesDir, "exercise_media_cache/fallback-videos")
        val current = File(context.filesDir, "exercise_media_assets/fallback-videos")
        if (!legacy.isDirectory) return
        runCatching { current.mkdirs() }
        legacy.listFiles()?.filter { it.isFile && it.extension.equals("mp4", ignoreCase = true) }?.forEach { source ->
            val destination = File(current, source.name)
            if (destination.exists() && destination.length() >= source.length()) {
                source.delete()
            } else if (!source.renameTo(destination)) {
                runCatching { source.copyTo(destination, overwrite = true); source.delete() }
            }
        }
        runCatching { legacy.delete() }
    }

    suspend fun resolveAndCache(
        context: Context,
        exercise: ExerciseSpec,
        allowNetwork: Boolean = true
    ): File? = withContext(Dispatchers.IO) {
        val packagedVideo = ExerciseOfflineMediaStore.videoFile(context, exercise.name)
        if (packagedVideo != null && looksLikeMp4(packagedVideo)) return@withContext packagedVideo

        val searchProfile = searchProfile(exercise)
        val directUrl = exercise.videoUrl?.takeIf(::isHttpsMp4Url)
        if (searchProfile == null && directUrl == null) return@withContext null

        val cacheDir = File(context.filesDir, "exercise_media_assets/fallback-videos")
        if (!cacheDir.exists() && !cacheDir.mkdirs()) return@withContext null
        val cacheKey = sha256(normalizedExerciseName(exercise.name) + "|" + (directUrl ?: searchProfile?.query.orEmpty()))
        val cached = File(cacheDir, "$cacheKey.mp4")
        if (cached.exists() && cached.length() > MIN_VIDEO_BYTES && looksLikeMp4(cached)) return@withContext cached
        if (!allowNetwork) return@withContext null

        val videoUrl = directUrl ?: run {
            val catalog = loadCatalog(context, allowNetwork) ?: return@withContext null
            searchProfile?.let { matchCatalogEntries(catalog, it)?.videoUrl }
        } ?: return@withContext null

        downloadVideo(videoUrl, cached)
    }

    private suspend fun loadCatalog(
        context: Context,
        allowNetwork: Boolean
    ): List<ExerciseVideoCatalogEntry>? = catalogMutex.withLock {
        val catalogFile = File(context.filesDir, "exercise_media_assets/video-exercises.json")
        val now = System.currentTimeMillis()
        val exists = catalogFile.exists() && catalogFile.length() in 100L..CATALOG_MAX_BYTES
        val fresh = exists && now - catalogFile.lastModified() < CATALOG_TTL_MS

        if (memoryCatalog != null && (fresh || !allowNetwork)) return@withLock memoryCatalog
        if (fresh) {
            val cachedEntries = parseCatalogFile(catalogFile)
            if (!cachedEntries.isNullOrEmpty()) {
                memoryCatalog = cachedEntries
                return@withLock cachedEntries
            }
        }

        if (allowNetwork && now >= catalogRetryAfterMs) {
            val downloaded = downloadCatalog(catalogFile)
            if (downloaded) {
                val entries = parseCatalogFile(catalogFile)
                if (!entries.isNullOrEmpty()) {
                    memoryCatalog = entries
                    catalogRetryAfterMs = 0L
                    return@withLock entries
                }
            }
            catalogRetryAfterMs = System.currentTimeMillis() + CATALOG_RETRY_MS
        }

        val staleEntries = if (exists) parseCatalogFile(catalogFile) else null
        staleEntries?.takeIf { it.isNotEmpty() }?.also { memoryCatalog = it } ?: memoryCatalog
    }

    private fun parseCatalogFile(file: File): List<ExerciseVideoCatalogEntry>? = runCatching {
        val json = JSONArray(file.readText(Charsets.UTF_8))
        buildList {
            for (index in 0 until json.length()) {
                json.optJSONObject(index)?.let(::parseCatalogEntry)?.let(::add)
            }
        }
    }.getOrNull()

    private fun downloadCatalog(destination: File): Boolean {
        destination.parentFile?.let { if (!it.exists()) it.mkdirs() }
        val partial = File(destination.parentFile, destination.name + ".part")
        for (catalogUrl in catalogUrls) {
            val bytes = readUrl(catalogUrl, CATALOG_MAX_BYTES) ?: continue
            val valid = runCatching { JSONArray(String(bytes, Charsets.UTF_8)).length() > 0 }.getOrDefault(false)
            if (!valid) continue
            val saved = runCatching {
                partial.writeBytes(bytes)
                if (destination.exists()) destination.delete()
                if (!partial.renameTo(destination)) {
                    partial.copyTo(destination, overwrite = true)
                    partial.delete()
                }
                destination.exists() && destination.length() == bytes.size.toLong()
            }.getOrDefault(false)
            partial.delete()
            if (saved) return true
        }
        partial.delete()
        return false
    }

    private fun readUrl(url: String, maxBytes: Long): ByteArray? {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 12_000
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "LonelyFit-Android")
        }
        try {
            if (connection.responseCode !in 200..299) return null
            val contentLength = connection.contentLengthLong
            if (contentLength > maxBytes) return null
            val output = ByteArrayOutputStream(if (contentLength > 0L) contentLength.toInt() else 16 * 1024)
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > maxBytes) return null
                    output.write(buffer, 0, count)
                }
            }
            return output.toByteArray()
        } catch (_: Exception) {
            return null
        } finally {
            connection.disconnect()
        }
    }

    private fun isHttpsMp4Url(value: String): Boolean = runCatching {
        val url = URL(value)
        url.protocol.equals("https", ignoreCase = true) &&
            url.path.endsWith(".mp4", ignoreCase = true)
    }.getOrDefault(false)

    private suspend fun downloadVideo(url: String, destination: File): File? {
        if (!isHttpsMp4Url(url)) return null
        return downloadMutex.withLock {
            if (destination.exists() && destination.length() > MIN_VIDEO_BYTES && looksLikeMp4(destination)) {
                return@withLock destination
            }
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 20_000
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "LonelyFit-Android")
            }
            val partial = File(destination.parentFile, destination.name + ".part")
            try {
                if (connection.responseCode !in 200..299) return@withLock null
                val contentType = connection.contentType.orEmpty().lowercase()
                if (contentType.isNotBlank() && !contentType.contains("video") && !contentType.contains("octet-stream")) return@withLock null
                var total = 0L
                connection.inputStream.use { input ->
                    partial.outputStream().buffered().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            if (total > MAX_VIDEO_BYTES) return@withLock null
                            output.write(buffer, 0, count)
                        }
                    }
                }
                if (total < MIN_VIDEO_BYTES || !looksLikeMp4(partial)) return@withLock null
                if (destination.exists()) destination.delete()
                if (!partial.renameTo(destination)) {
                    partial.copyTo(destination, overwrite = true)
                    partial.delete()
                }
                trimCache(destination.parentFile, MAX_CACHE_BYTES, preserve = destination)
                destination.takeIf { it.exists() && it.length() > MIN_VIDEO_BYTES }
            } catch (_: Exception) {
                null
            } finally {
                partial.delete()
                connection.disconnect()
            }
        }
    }

    private fun looksLikeMp4(file: File): Boolean = runCatching {
        file.inputStream().use { input ->
            val header = ByteArray(12)
            input.read(header) == header.size && String(header, 4, 4, Charsets.US_ASCII) == "ftyp"
        }
    }.getOrDefault(false)

    private fun trimCache(directory: File?, maxBytes: Long, preserve: File) {
        val files = directory?.listFiles()?.filter { it.isFile && it.extension == "mp4" }
            ?.sortedBy { it.lastModified() }.orEmpty()
        var total = files.sumOf { it.length() }
        for (file in files) {
            if (total <= maxBytes) break
            if (file.absolutePath == preserve.absolutePath) continue
            val length = file.length()
            if (file.delete()) total -= length
        }
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}
