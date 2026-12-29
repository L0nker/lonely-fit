package com.lonelyfit.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale

/**
 * One-time, offline migration of workouts cached by the retired shared catalogue.
 * The old catalogue and upload queue are converted into private local library entries
 * before their SharedPreferences keys are removed. This class has no network code.
 */
internal object LegacySharedWorkoutMigration {
    data class DecodeResult(
        val plans: List<WorkoutPlan>,
        val isComplete: Boolean
    )

    fun decode(catalogJson: String, outboxJson: String): DecodeResult {
        val plans = mutableListOf<WorkoutPlan>()
        var complete = true

        fun readArray(raw: String): JSONArray? = try {
            JSONArray(raw.ifBlank { "[]" })
        } catch (_: Throwable) {
            complete = false
            null
        }

        readArray(catalogJson)?.let { catalog ->
            for (index in 0 until catalog.length()) {
                val item = catalog.optJSONObject(index)
                val plan = item?.let(::decodeStoredPlan)
                if (plan == null) complete = false else plans += plan
            }
        }

        readArray(outboxJson)?.let { outbox ->
            for (index in 0 until outbox.length()) {
                val item = outbox.optJSONObject(index)
                val storedPlan = item?.optJSONObject("plan")
                val plan = storedPlan?.let(::decodeStoredPlan)
                if (plan == null) complete = false else plans += plan
            }
        }

        return DecodeResult(plans.distinctBy(::identity), complete)
    }

    /** Keeps the old catalog on-device without attaching those entries to the weekly routine. */
    fun mergeIntoPrivateLibrary(
        existingPlans: List<WorkoutPlan>,
        legacyPlans: List<WorkoutPlan>
    ): List<WorkoutPlan> {
        val merged = existingPlans.toMutableList()
        val identities = existingPlans.mapTo(mutableSetOf(), ::identity)
        val ids = existingPlans.mapTo(mutableSetOf()) { it.id }

        legacyPlans.forEach { source ->
            if (source.exercises.isEmpty()) return@forEach
            val key = identity(source)
            if (!identities.add(key)) return@forEach

            val suffix = key.take(16)
            val baseId = "private-$suffix"
            var localId = baseId
            var version = 2
            while (!ids.add(localId)) {
                localId = "$baseId-$version"
                version += 1
            }

            merged += source.copy(
                id = localId,
                isCustom = true,
                isPersonalized = false,
                isModified = true
            )
        }
        return merged
    }

    private fun decodeStoredPlan(item: JSONObject): WorkoutPlan? = runCatching {
        val exerciseArray = item.optJSONArray("exercises") ?: return null
        val exercises = buildList {
            for (index in 0 until exerciseArray.length()) {
                val exercise = exerciseArray.optJSONObject(index) ?: continue
                val name = exercise.optString("name").trim().take(90)
                if (name.isBlank()) continue
                val stepArray = exercise.optJSONArray("steps") ?: JSONArray()
                val steps = buildList {
                    for (stepIndex in 0 until minOf(stepArray.length(), 15)) {
                        stepArray.optString(stepIndex).trim().take(240)
                            .takeIf { it.isNotBlank() }?.let(::add)
                    }
                }
                add(
                    ExerciseSpec(
                        name = name,
                        muscle = exercise.optString("muscle", "Grupo muscular").take(120),
                        equipment = exercise.optString("equipment", "Não informado").take(100),
                        sets = exercise.optInt("sets", 3).coerceIn(1, 20),
                        reps = exercise.optString("reps", "10–12").take(40),
                        restSeconds = exercise.optInt("restSeconds", exercise.optInt("rest", 60)).coerceIn(0, 900),
                        tip = exercise.optString("tip", "Priorize a execução controlada.").take(500),
                        demoId = exercise.optString("demoId").takeIf { it.matches(Regex("[a-z0-9-]{1,72}")) },
                        steps = steps
                    )
                )
            }
        }
        require(exercises.isNotEmpty())

        WorkoutPlan(
            id = item.optString("id").ifBlank { "legacy-private-${identityFrom(item)}" },
            name = item.optString("name", "Treino personalizado").take(100),
            split = item.optString("split", "Personalizado").take(80),
            goal = item.optString("goal", "Condicionamento geral").take(80),
            level = item.optString("level", "Personalizado").take(40),
            durationMinutes = item.optInt("durationMinutes", item.optInt("duration", 45)).coerceIn(10, 240),
            days = item.optString("days", "Conforme sua rotina").take(80),
            description = item.optString("description", "Treino salvo localmente no aparelho.").take(700),
            exercises = exercises,
            isCustom = true,
            isPersonalized = false,
            isModified = true
        )
    }.getOrNull()

    private fun identity(plan: WorkoutPlan): String {
        val canonical = buildString {
            append(normalize(plan.name)).append('|')
            append(normalize(plan.split)).append('|')
            append(normalize(plan.goal)).append('|')
            append(normalize(plan.level)).append('|')
            append(plan.durationMinutes).append('|')
            append(normalize(plan.days)).append('|')
            plan.exercises.forEach { exercise ->
                append(normalize(exercise.name)).append(':')
                append(normalize(exercise.muscle)).append(':')
                append(normalize(exercise.equipment)).append(':')
                append(exercise.sets).append(':')
                append(normalize(exercise.reps)).append(':')
                append(exercise.restSeconds).append(':')
                append(normalize(exercise.tip)).append(':')
                append(exercise.demoId.orEmpty()).append(':')
                exercise.steps.forEach { append(normalize(it)).append(',') }
                append(';')
            }
        }
        return sha256(canonical)
    }

    private fun identityFrom(item: JSONObject): String = sha256(item.toString())

    private fun normalize(value: String): String = value.trim().lowercase(Locale.ROOT)

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}
