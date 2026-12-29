package com.lonelyfit.app.data

import java.text.Normalizer
import java.util.Locale

/**
 * Converts the exercise-level muscle descriptions into concise, user-facing
 * groups for workout cards and shared-plan previews.
 */
object WorkoutMuscleGroups {
    private data class GroupRule(
        val label: String,
        val muscleKeywords: List<String>,
        val exerciseKeywords: List<String> = emptyList()
    )

    private val orderedRules = listOf(
        GroupRule("Peito", listOf("peito", "peitoral"), exerciseKeywords = listOf("mergulho no banco")),
        GroupRule("Costas", listOf("costas", "dorsal")),
        GroupRule("Ombros", listOf("ombro", "deltoide")),
        // Puxadas, remadas e barra fixa também recrutam os flexores do cotovelo.
        GroupRule("Bíceps", listOf("biceps"), exerciseKeywords = listOf("puxada", "remada", "barra fixa")),
        // Supinos, flexões e desenvolvimento recrutam os extensores do cotovelo.
        GroupRule("Tríceps", listOf("triceps"), exerciseKeywords = listOf("supino", "flexao", "desenvolvimento")),
        GroupRule("Pernas", listOf("perna", "quadriceps", "posterior de coxa", "gluteo", "panturrilha", "coxa")),
        GroupRule("Abdômen", listOf("abdomen", "core")),
        GroupRule("Cardio", listOf("cardio", "cardiorrespiratorio")),
        GroupRule("Mobilidade", listOf("mobilidade")),
    )


    /**
     * Muscle groups meaningfully loaded by an exercise, including prime movers
     * and strong synergists. Stabilizers that are not the training target are
     * intentionally not treated as a full fatigue overlap.
     */
    fun fatigueUnits(exercise: ExerciseSpec): Set<String> {
        val name = normalize(exercise.name)
        val muscle = normalize(exercise.muscle)
        val result = linkedSetOf<String>()

        fun hasAny(vararg terms: String): Boolean = terms.any { name.contains(it) || muscle.contains(it) }

        when {
            hasAny("superman") -> result += setOf("LOWER_BACK", "CORE")
            hasAny("puxada", "remada", "barra fixa", "pullover") -> {
                result += setOf("BACK", "BICEPS", "REAR_DELTS", "FOREARMS")
                if (hasAny("remada curvada", "levantamento terra", "superman")) result += setOf("LOWER_BACK", "CORE")
            }
            hasAny("rosca", "biceps") -> result += setOf("BICEPS", "FOREARMS")
            // Posterior-delt fly/Y-raise variations are shoulder work, not chest flys.
            hasAny("face pull", "deltoide posterior", "crucifixo inverso", "elevacao posterior", "elevacao em y", "abertura escapular", "retracao escapular") -> {
                result += setOf("REAR_DELTS", "UPPER_BACK")
            }
            // Fly/crossover movements isolate the chest and do not meaningfully load triceps.
            hasAny("crucifixo", "crossover") -> result += "CHEST"
            hasAny("supino", "flexao de braco", "flexao inclinada", "flexao fechada") || muscle.contains("peitoral") -> {
                result += setOf("CHEST", "FRONT_DELTS", "TRICEPS")
            }
            hasAny("desenvolvimento", "flexao pike") -> result += setOf("FRONT_DELTS", "SIDE_DELTS", "TRICEPS")
            hasAny("elevacao lateral") -> result += "SIDE_DELTS"
            hasAny("mergulho") -> result += setOf("TRICEPS", "CHEST", "FRONT_DELTS")
            hasAny("triceps") -> result += "TRICEPS"
            hasAny("agachamento", "leg press", "cadeira extensora", "afundo", "avanco") -> {
                result += setOf("QUADRICEPS", "GLUTES")
            }
            hasAny("mesa flexora", "stiff", "good morning", "flexao nórdica", "flexao nordica") || muscle.contains("posterior") -> {
                result += setOf("HAMSTRINGS", "GLUTES")
                if (hasAny("stiff", "good morning", "levantamento terra")) result += setOf("LOWER_BACK", "CORE")
            }
            hasAny("elevacao pelvica", "ponte de gluteos") -> result += setOf("GLUTES", "HAMSTRINGS")
            hasAny("abducao de quadril") -> result += "GLUTES"
            hasAny("panturrilha") || muscle.contains("panturrilha") -> result += "CALVES"
            hasAny("bicicleta ergometrica", "marcha estacionaria") -> result += setOf("QUADRICEPS", "CALVES")
            hasAny("abdominal", "prancha", "bird dog") || muscle.contains("abdomen") || muscle.contains("core") -> result += "CORE"
            hasAny("mobilidade") || muscle.contains("mobilidade") -> result += "MOBILITY"
        }

        if (result.isEmpty()) {
            when {
                muscle.contains("costas") || muscle.contains("dorsal") -> result += "BACK"
                muscle.contains("biceps") -> result += "BICEPS"
                muscle.contains("triceps") -> result += "TRICEPS"
                muscle.contains("peitoral") || muscle.contains("peito") -> result += "CHEST"
                muscle.contains("ombro") || muscle.contains("deltoide") -> result += "SHOULDERS"
                muscle.contains("quadriceps") -> result += "QUADRICEPS"
                muscle.contains("posterior") -> result += "HAMSTRINGS"
                muscle.contains("glute") -> result += "GLUTES"
                muscle.contains("panturrilha") -> result += "CALVES"
                muscle.contains("abdomen") || muscle.contains("core") -> result += "CORE"
            }
        }
        return result
    }

    /** True only when sessions share a trained muscle group, including synergists. */
    fun recoveryOverlap(first: List<ExerciseSpec>, second: List<ExerciseSpec>): Set<String> =
        first.filterNot(::isRecoveryNeutralAccessory).flatMapTo(linkedSetOf()) { fatigueUnits(it) }
            .intersect(second.filterNot(::isRecoveryNeutralAccessory).flatMapTo(linkedSetOf()) { fatigueUnits(it) })

    private fun isRecoveryNeutralAccessory(exercise: ExerciseSpec): Boolean {
        val name = normalize(exercise.name)
        val muscle = normalize(exercise.muscle)
        return name in setOf("bicicleta ergometrica", "marcha estacionaria", "abdominal crunch", "prancha", "bird dog", "mobilidade toracica", "mobilidade de quadril") ||
            muscle.contains("cardio") || muscle.contains("cardiorrespiratorio") || muscle.contains("abdomen") ||
            muscle == "core" || muscle.contains("mobilidade")
    }

    /** Returns the main muscle groups, excluding repeatable cardio/core accessories. */
    fun primaryLabels(exercises: List<ExerciseSpec>): List<String> =
        labels(exercises).filterNot { it in setOf("Abdômen", "Cardio", "Mobilidade") }

    /** Returns distinct muscle groups in a stable display order. */
    fun labels(exercises: List<ExerciseSpec>): List<String> {
        if (exercises.isEmpty()) return emptyList()
        val normalizedMuscles = exercises.map { normalize(it.muscle) }
        val normalizedNames = exercises.map { normalize(it.name) }
        return orderedRules.mapNotNull { rule ->
            rule.label.takeIf {
                normalizedMuscles.any { muscle -> rule.muscleKeywords.any { keyword -> muscle.contains(keyword) } } ||
                    normalizedNames.any { name -> rule.exerciseKeywords.any { keyword -> name.contains(keyword) } }
            }
        }
    }

    private fun normalize(value: String): String = Normalizer
        .normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
}
