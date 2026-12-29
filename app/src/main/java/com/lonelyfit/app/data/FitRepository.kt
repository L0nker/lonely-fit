package com.lonelyfit.app.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.FileOutputStream
import org.json.JSONArray
import org.json.JSONObject

class FitRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("lonely_fit_local", Context.MODE_PRIVATE)
    private val profilePhotoFile = File(appContext.filesDir, "profile_photo.jpg")

    init {
        migrateRetiredSharedLibraryToPrivateStorage()
    }

    fun profilePhotoPath(): String? = profilePhotoFile.takeIf { it.isFile && it.length() > 0L }?.absolutePath

    /** Copies a selected gallery image into private app storage; no broad media permission is needed. */
    fun saveProfilePhoto(contentResolver: ContentResolver, uri: Uri): Boolean = runCatching {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxDimension = maxOf(info.size.width, info.size.height).coerceAtLeast(1)
                if (maxDimension > 900) {
                    val scale = 900f / maxDimension
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1)
                    )
                }
                decoder.isMutableRequired = false
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val largest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            val sample = (largest / 900).coerceAtLeast(1)
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                ?: error("Não foi possível abrir a imagem selecionada")
        }
        val temp = File(appContext.filesDir, "profile_photo.tmp")
        FileOutputStream(temp).use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)) { "Não foi possível salvar a foto" }
            output.fd.sync()
        }
        if (bitmap.isRecycled.not()) bitmap.recycle()
        if (profilePhotoFile.exists() && !profilePhotoFile.delete()) error("Não foi possível substituir a foto anterior")
        check(temp.renameTo(profilePhotoFile)) { "Não foi possível finalizar o salvamento da foto" }
        true
    }.getOrDefault(false)

    fun deleteProfilePhoto() {
        profilePhotoFile.delete()
        File(appContext.filesDir, "profile_photo.tmp").delete()
    }

    fun profileName(): String = preferences.getString("profile_name", "Atleta") ?: "Atleta"

    fun isCardioCoreMigrationApplied(): Boolean =
        preferences.getBoolean("cardio_core_plan_migration_1_0_15", false)

    fun markCardioCoreMigrationApplied() {
        preferences.edit().putBoolean("cardio_core_plan_migration_1_0_15", true).apply()
    }

    fun isMuscleSplitMigrationApplied(): Boolean =
        preferences.getBoolean("muscle_split_plan_migration_1_0_23", false)

    fun markMuscleSplitMigrationApplied() {
        preferences.edit().putBoolean("muscle_split_plan_migration_1_0_23", true).apply()
    }

    fun isMuscleSplitDisplayNameMigrationApplied(): Boolean =
        preferences.getBoolean("muscle_split_display_name_migration_1_0_24", false)

    fun markMuscleSplitDisplayNameMigrationApplied() {
        preferences.edit().putBoolean("muscle_split_display_name_migration_1_0_24", true).apply()
    }

    fun isRecoveryAwareSplitMigrationApplied(): Boolean =
        preferences.getBoolean("recovery_aware_split_migration_1_0_25", false)

    fun markRecoveryAwareSplitMigrationApplied() {
        preferences.edit().putBoolean("recovery_aware_split_migration_1_0_25", true).apply()
    }

    fun isWeeklyMuscleBalanceMigrationApplied(): Boolean =
        preferences.getBoolean("weekly_muscle_balance_migration_1_0_29", false)

    fun markWeeklyMuscleBalanceMigrationApplied() {
        preferences.edit().putBoolean("weekly_muscle_balance_migration_1_0_29", true).apply()
    }

    fun isMinimumWorkoutDurationMigrationApplied(): Boolean =
        preferences.getBoolean("minimum_workout_duration_migration_1_0_36", false)

    fun markMinimumWorkoutDurationMigrationApplied() {
        preferences.edit().putBoolean("minimum_workout_duration_migration_1_0_36", true).apply()
    }

    fun saveProfileName(name: String) {
        preferences.edit().putString("profile_name", name.trim().ifBlank { "Atleta" }).apply()
    }

    fun isDarkTheme(): Boolean = preferences.getBoolean("dark_theme", true)

    fun saveDarkTheme(enabled: Boolean) {
        preferences.edit().putBoolean("dark_theme", enabled).apply()
    }

    fun loadNextRoutinePlanId(): String? = preferences.getString("next_routine_plan_id", null)

    fun saveNextRoutinePlanId(id: String?) {
        preferences.edit().apply {
            if (id.isNullOrBlank()) remove("next_routine_plan_id") else putString("next_routine_plan_id", id)
        }.apply()
    }

    fun loadLastWorkoutResolvedDate(): String? = preferences.getString("last_workout_resolved_date", null)

    fun saveLastWorkoutResolvedDate(date: String = java.time.LocalDate.now().toString()) {
        preferences.edit().putString("last_workout_resolved_date", date).apply()
    }

    /** Remove obsolete retired external-catalog cache/preferences left by older installations. */
    fun clearRetiredExerciseCatalogCache() {
        appContext.getSharedPreferences("lonely_fit_wger_engine", Context.MODE_PRIVATE).edit().clear().apply()
        listOf("wger_public_catalog_v2.json", "wger_public_catalog_v2.tmp").forEach { File(appContext.filesDir, it).delete() }
    }

    /** Last typed load for each exercise/set, stored immediately so it survives leaving a session. */
    fun loadExerciseSetWeightInput(exercise: ExerciseSpec, setIndex: Int): String? {
        if (setIndex < 0) return null
        return preferences.getString(exerciseSetWeightPreferenceKey(exercise, setIndex), null)
    }

    fun saveExerciseSetWeightInput(exercise: ExerciseSpec, setIndex: Int, value: String) {
        if (setIndex < 0) return
        preferences.edit()
            .putString(exerciseSetWeightPreferenceKey(exercise, setIndex), value)
            .apply()
    }

    private fun exerciseSetWeightPreferenceKey(exercise: ExerciseSpec, setIndex: Int): String {
        fun normalize(value: String): String = java.text.Normalizer
            .normalize(value.trim().lowercase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(72)

        val exercisePart = normalize(exercise.name).ifBlank { "exercicio" }
        val equipmentPart = normalize(exercise.equipment).ifBlank { "sem_equipamento" }
        return "last_set_weight_${exercisePart}_${equipmentPart}_$setIndex"
    }

    fun hasTrainingProfileSelection(): Boolean {
        val raw = preferences.getString("fitness_profile", null) ?: return false
        return runCatching { JSONObject(raw).has("trainingProfile") }.getOrDefault(false)
    }

    fun loadFitnessProfile(): FitnessProfile? {
        val raw = preferences.getString("fitness_profile", null) ?: return null
        return runCatching {
            val item = JSONObject(raw)
            val restrictionsJson = item.optJSONArray("restrictions") ?: JSONArray()
            val restrictions = buildList {
                for (i in 0 until restrictionsJson.length()) add(restrictionsJson.optString(i))
            }
            val fixedRestJson = item.optJSONArray("fixedRestDays") ?: JSONArray()
            val fixedRestDays = buildList {
                for (i in 0 until fixedRestJson.length()) add(fixedRestJson.optString(i))
            }
            FitnessProfile(
                goal = item.optString("goal", "Hipertrofia"),
                age = item.optInt("age", 24),
                maxDurationMinutes = item.optInt("duration", 45),
                daysPerWeek = item.optInt("days", 3),
                experience = item.optString("experience", "Iniciante"),
                trainingPlace = item.optString("place", "Academia"),
                restrictions = restrictions,
                preferredRestDay = item.optString("preferredRestDay", "Domingo").ifBlank { "Domingo" },
                planCreatedAt = item.optLong("planCreatedAt", System.currentTimeMillis()),
                planRevision = item.optInt("planRevision", 0),
                fixedRestDays = fixedRestDays,
                trainingProfile = item.optString("trainingProfile", "Masculino").ifBlank { "Masculino" },
                rotationWeek = item.optInt("rotationWeek", 0).coerceAtLeast(0),
                split = item.optString("split", TrainingSplits.AUTO).ifBlank { TrainingSplits.AUTO }
            )
        }.getOrNull()
    }

    fun saveFitnessProfile(profile: FitnessProfile) {
        val restrictions = JSONArray().apply { profile.restrictions.forEach { put(it) } }
        val item = JSONObject().apply {
            put("goal", profile.goal)
            put("age", profile.age)
            put("duration", profile.maxDurationMinutes)
            put("days", profile.daysPerWeek)
            put("experience", profile.experience)
            put("place", profile.trainingPlace)
            put("restrictions", restrictions)
            put("preferredRestDay", profile.preferredRestDay)
            put("fixedRestDays", JSONArray().apply { profile.fixedRestDays.forEach { put(it) } })
            put("planCreatedAt", profile.planCreatedAt)
            put("planRevision", profile.planRevision)
            put("trainingProfile", profile.trainingProfile)
            put("rotationWeek", profile.rotationWeek)
            put("split", profile.split)
        }
        preferences.edit().putString("fitness_profile", item.toString()).apply()
    }

    fun isPlanReviewDue(now: Long = System.currentTimeMillis()): Boolean {
        val profile = loadFitnessProfile() ?: return false
        val snoozeUntil = preferences.getLong("plan_review_snooze_until", 0L)
        val reviewAt = java.util.Calendar.getInstance().apply {
            timeInMillis = profile.planCreatedAt
            add(java.util.Calendar.MONTH, 6)
        }.timeInMillis
        return now >= snoozeUntil && now >= reviewAt
    }

    fun snoozePlanReview(days: Int = 7) {
        val until = System.currentTimeMillis() + days.coerceIn(1, 30) * 24L * 60L * 60L * 1000L
        preferences.edit().putLong("plan_review_snooze_until", until).apply()
    }

    fun markPlanReviewKept() {
        val profile = loadFitnessProfile() ?: return
        saveFitnessProfile(profile.copy(planCreatedAt = System.currentTimeMillis()))
        preferences.edit().remove("plan_review_snooze_until").apply()
    }

    fun loadCustomPlans(): List<WorkoutPlan> {
        val raw = preferences.getString("custom_plans", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            val profile = loadFitnessProfile()
            val canonicalPersonalizedPlans = profile?.let { PersonalizedWorkoutGenerator.generate(it, cycleId = 1L) }.orEmpty()
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val exArray = item.optJSONArray("exercises") ?: JSONArray()
                    val exercises = buildList {
                        for (j in 0 until exArray.length()) {
                            val ex = exArray.getJSONObject(j)
                            val savedName = ex.optString("name").trim()
                            val canonical = WorkoutCatalog.exerciseBank.firstOrNull { it.name.equals(savedName, ignoreCase = true) }
                                ?: continue // Removes exercises retired from the official 75-item media catalogue.
                            add(canonical.copy(
                                sets = ex.optInt("sets", canonical.sets).coerceIn(1, 12),
                                reps = ex.optString("reps", canonical.reps),
                                restSeconds = ex.optInt("rest", canonical.restSeconds).coerceIn(0, 600),
                                tip = ex.optString("tip", canonical.tip),
                            ))
                        }
                    }
                    val planId = item.optString("id")
                    val personalized = item.optBoolean("isPersonalized", false)
                    val restoredPlan = WorkoutPlan(
                        id = planId,
                        name = WorkoutPlanNaming.displayName(item.optString("name")),
                        split = item.optString("split", "Personalizado"),
                        goal = item.optString("goal", "Condicionamento geral"),
                        level = item.optString("level", "Personalizado"),
                        durationMinutes = item.optInt("duration", 45),
                        days = item.optString("days", "Conforme sua rotina"),
                        description = item.optString("description", "Treino criado por você."),
                        exercises = exercises,
                        isCustom = true,
                        isPersonalized = personalized,
                        isModified = false,
                    )
                    val legacyModified = if (item.has("isModified")) {
                        item.optBoolean("isModified")
                    } else if (personalized) {
                        // Older releases did not persist the modification flag. Compare the saved
                        // exercise recipe with the current deterministic generator to distinguish
                        // untouched generated sessions from edited ones.
                        val dayIndex = (planId.substringAfterLast('-').toIntOrNull() ?: 0) - 1
                        val canonical = canonicalPersonalizedPlans.getOrNull(dayIndex)
                        canonical == null || canonical.exercises != restoredPlan.exercises
                    } else {
                        true // Legacy manual/imported fichas are conservatively treated as modified.
                    }
                    add(restoredPlan.copy(isModified = legacyModified))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomPlans(plans: List<WorkoutPlan>) {
        val array = JSONArray()
        plans.filter { it.isCustom || it.isPersonalized }.forEach { plan ->
            val exercises = JSONArray()
            plan.exercises.forEach { ex ->
                exercises.put(JSONObject().apply {
                    put("name", ex.name)
                    put("muscle", ex.muscle)
                    put("equipment", ex.equipment)
                    put("sets", ex.sets)
                    put("reps", ex.reps)
                    put("rest", ex.restSeconds)
                    put("tip", ex.tip)
                    put("steps", JSONArray().apply { ex.steps.forEach { put(it) } })
                })
            }
            array.put(JSONObject().apply {
                put("id", plan.id)
                put("name", plan.name)
                put("split", plan.split)
                put("goal", plan.goal)
                put("level", plan.level)
                put("duration", plan.durationMinutes)
                put("days", plan.days)
                put("description", plan.description)
                put("isPersonalized", plan.isPersonalized)
                put("isCustom", plan.isCustom)
                put("isModified", plan.isModified)
                put("exercises", exercises)
            })
        }
        preferences.edit().putString("custom_plans", array.toString()).apply()
    }


    /**
     * Preserves any catalogue entries cached by older community-enabled builds.
     * All migrated entries become private, local-only library items and are not
     * inserted into the user's scheduled weekly routine.
     */
    private fun migrateRetiredSharedLibraryToPrivateStorage() {
        val migrationKey = "private_workout_library_migration_1_0_55"
        if (preferences.getBoolean(migrationKey, false)) return

        val catalogRaw = preferences.getString("community_workout_catalog_v1", "[]") ?: "[]"
        val outboxRaw = preferences.getString("community_workout_outbox_v1", "[]") ?: "[]"
        val decoded = LegacySharedWorkoutMigration.decode(catalogRaw, outboxRaw)
        if (!decoded.isComplete) return

        val existing = loadCustomPlans()
        val merged = LegacySharedWorkoutMigration.mergeIntoPrivateLibrary(existing, decoded.plans)
        if (merged != existing) saveCustomPlans(merged)

        preferences.edit()
            .remove("community_workout_catalog_v1")
            .remove("community_workout_outbox_v1")
            .putBoolean(migrationKey, true)
            .apply()
    }

    fun loadLogs(): List<WorkoutLog> {
        val raw = preferences.getString("workout_logs", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val exerciseArray = item.optJSONArray("exercises") ?: JSONArray()
                    val exercises = buildList {
                        for (j in 0 until exerciseArray.length()) {
                            val ex = exerciseArray.getJSONObject(j)
                            val setsArray = ex.optJSONArray("sets") ?: JSONArray()
                            val sets = buildList {
                                for (k in 0 until setsArray.length()) {
                                    val set = setsArray.getJSONObject(k)
                                    add(SetRecord(set.optDouble("weight", 0.0), set.optInt("reps", 0), set.optBoolean("completed", false)))
                                }
                            }
                            add(ExerciseRecord(ex.optString("name"), sets))
                        }
                    }
                    add(WorkoutLog(
                        item.optString("id"), WorkoutPlanNaming.displayName(item.optString("planName")),
                        item.optLong("startedAt"), item.optInt("duration"), exercises,
                        item.optString("planId").takeIf { it.isNotBlank() },
                        item.optLong("endedAt", item.optLong("startedAt") + item.optInt("duration") * 60_000L)
                    ))
                }
            }.sortedByDescending { it.startedAt }
        }.getOrDefault(emptyList())
    }

    fun saveLog(log: WorkoutLog) {
        preserveUnreadableHistory()
        val logs = loadLogs().toMutableList()
        logs.add(0, log)
        val array = JSONArray()
        logs.take(3000).forEach { item ->
            val exerciseArray = JSONArray()
            item.exercises.forEach { ex ->
                val setArray = JSONArray()
                ex.sets.forEach { set ->
                    setArray.put(JSONObject().apply {
                        put("weight", set.weightKg)
                        put("reps", set.reps)
                        put("completed", set.completed)
                    })
                }
                exerciseArray.put(JSONObject().apply {
                    put("name", ex.name)
                    put("sets", setArray)
                })
            }
            array.put(JSONObject().apply {
                put("id", item.id)
                put("planName", item.planName)
                put("startedAt", item.startedAt)
                put("duration", item.durationMinutes)
                put("planId", item.planId ?: "")
                put("endedAt", item.endedAt)
                put("exercises", exerciseArray)
            })
        }
        preferences.edit().putString("workout_logs", array.toString()).putString(
            "last_workout_resolved_date",
            java.time.Instant.ofEpochMilli(log.endedAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()
        ).apply()
    }

    fun loadWeightEntries(): List<WeightEntry> {
        val raw = preferences.getString("monthly_weight_entries", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val timestamp = item.optLong("recordedAt", 0L)
                    val weight = item.optDouble("weightKg", 0.0)
                    if (timestamp > 0L && weight > 0.0 && weight.isFinite()) {
                        add(WeightEntry(timestamp, weight))
                    }
                }
            }.sortedBy { it.recordedAt }
        }.getOrDefault(emptyList())
    }

    /** Saves or replaces the current calendar month's weigh-in without touching workout history. */
    fun saveMonthlyWeight(weightKg: Double, recordedAt: Long = System.currentTimeMillis()) {
        require(weightKg > 0.0 && weightKg.isFinite())
        val updated = WeightHistory.upsert(loadWeightEntries(), WeightEntry(recordedAt, weightKg))
        val array = JSONArray().apply {
            updated.forEach { entry ->
                put(JSONObject().apply {
                    put("recordedAt", entry.recordedAt)
                    put("weightKg", entry.weightKg)
                })
            }
        }
        preferences.edit().putString("monthly_weight_entries", array.toString()).apply()
    }

    /** Keeps a copy of a history that cannot be parsed, so saving a new log never destroys it. */
    private fun preserveUnreadableHistory() {
        val raw = preferences.getString("workout_logs", null) ?: return
        if (runCatching { JSONArray(raw) }.isFailure) {
            preferences.edit().putString("workout_logs_unreadable", raw).apply()
        }
    }

    /** An unfinished workout, kept so leaving the screen or closing the app does not lose it. */
    fun saveSessionDraft(draft: SessionDraft) {
        val exercises = JSONArray()
        draft.plan.exercises.forEach { ex ->
            exercises.put(JSONObject().apply {
                put("name", ex.name); put("sets", ex.sets); put("reps", ex.reps)
                put("rest", ex.restSeconds); put("tip", ex.tip)
            })
        }
        val rows = JSONArray()
        draft.rows.forEach { row ->
            rows.put(JSONArray().apply {
                row.forEach { put(JSONObject().apply { put("w", it.weight); put("r", it.reps); put("d", it.done) }) }
            })
        }
        val item = JSONObject().apply {
            put("planId", draft.plan.id); put("planName", draft.plan.name)
            put("startedAt", draft.startedAt); put("exercises", exercises); put("rows", rows)
            put("skipped", JSONArray().apply { draft.skipped.forEach { put(it) } })
        }
        preferences.edit().putString("session_draft", item.toString()).apply()
    }

    fun loadSessionDraft(plans: List<WorkoutPlan>, now: Long = System.currentTimeMillis()): SessionDraft? {
        val raw = preferences.getString("session_draft", null) ?: return null
        return runCatching {
            val item = JSONObject(raw)
            val startedAt = item.getLong("startedAt")
            if (now - startedAt > SessionDraft.MAX_AGE_MILLIS) return@runCatching null
            val plan = plans.firstOrNull { it.id == item.getString("planId") } ?: return@runCatching null
            val exercisesJson = item.getJSONArray("exercises")
            val exercises = List(exercisesJson.length()) { index ->
                val ex = exercisesJson.getJSONObject(index)
                val canonical = WorkoutCatalog.exerciseBank.first { it.name == ex.getString("name") }
                canonical.copy(
                    sets = ex.getInt("sets"), reps = ex.getString("reps"),
                    restSeconds = ex.getInt("rest"), tip = ex.getString("tip")
                )
            }
            val rowsJson = item.getJSONArray("rows")
            val rows = List(rowsJson.length()) { index ->
                val row = rowsJson.getJSONArray(index)
                List(row.length()) { set ->
                    val value = row.getJSONObject(set)
                    SessionSetDraft(value.getString("w"), value.getString("r"), value.getBoolean("d"))
                }
            }
            if (rows.size != exercises.size) return@runCatching null
            val skippedJson = item.getJSONArray("skipped")
            val skipped = List(skippedJson.length()) { skippedJson.getInt(it) }.toSet()
            SessionDraft(plan.copy(name = item.getString("planName"), exercises = exercises), startedAt, rows, skipped)
        }.getOrNull()
    }

    fun clearSessionDraft() {
        preferences.edit().remove("session_draft").apply()
    }

    /** Everything stored in preferences, with types, so it can be restored after a reinstall. */
    fun exportBackup(): String {
        val values = JSONObject()
        preferences.all.forEach { (key, value) ->
            val type = when (value) {
                is String -> "s"
                is Boolean -> "b"
                is Int -> "i"
                is Long -> "l"
                is Float -> "f"
                else -> null
            }
            if (type != null) values.put(key, JSONObject().apply { put("t", type); put("v", value) })
        }
        return JSONObject().apply {
            put("app", "lonelyfit"); put("format", 1); put("values", values)
        }.toString()
    }

    /** Replaces the local data with a backup. Returns false, changing nothing, for an invalid file. */
    fun importBackup(raw: String): Boolean = runCatching {
        val root = JSONObject(raw)
        require(root.getString("app") == "lonelyfit" && root.getInt("format") == 1)
        val values = root.getJSONObject("values")
        val editor = preferences.edit().clear()
        values.keys().forEach { key ->
            val item = values.getJSONObject(key)
            when (item.getString("t")) {
                "s" -> editor.putString(key, item.getString("v"))
                "b" -> editor.putBoolean(key, item.getBoolean("v"))
                "i" -> editor.putInt(key, item.getInt("v"))
                "l" -> editor.putLong(key, item.getLong("v"))
                "f" -> editor.putFloat(key, item.getDouble("v").toFloat())
                else -> error("Tipo desconhecido no backup")
            }
        }
        editor.commit()
    }.getOrDefault(false)

    fun deleteCustomPlan(plans: List<WorkoutPlan>, id: String): List<WorkoutPlan> =
        plans.filterNot { it.id == id && !it.isPersonalized }.also(::saveCustomPlans)

    fun clearHistory() {
        preferences.edit().remove("workout_logs").apply()
    }
}
