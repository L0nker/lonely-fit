package com.lonelyfit.app.data

data class ExerciseSpec(
    val name: String,
    val muscle: String,
    val equipment: String,
    val sets: Int = 3,
    val reps: String = "10–12",
    val restSeconds: Int = 60,
    val tip: String = "Priorize a execução controlada e a amplitude confortável.",
    val demoId: String? = null,
    val demoGifUrl: String? = null,
    val steps: List<String> = emptyList(),
    val videoUrl: String? = null,
    val videoCaption: String? = null
)

data class WorkoutPlan(
    val id: String,
    val name: String,
    val split: String,
    val goal: String,
    val level: String,
    val durationMinutes: Int,
    val days: String,
    val description: String,
    val exercises: List<ExerciseSpec>,
    val isCustom: Boolean = false,
    val isPersonalized: Boolean = false,
    /** True after a user changes an independent template or creates a manual workout. */
    val isModified: Boolean = false,
)

data class SetRecord(
    val weightKg: Double,
    val reps: Int,
    val completed: Boolean
)

data class ExerciseRecord(
    val name: String,
    val sets: List<SetRecord>
)

data class WorkoutLog(
    val id: String,
    val planName: String,
    val startedAt: Long,
    val durationMinutes: Int,
    val exercises: List<ExerciseRecord>,
    val planId: String? = null,
    val endedAt: Long = startedAt + durationMinutes.coerceAtLeast(1) * 60_000L
) {
    val completedSets: Int get() = exercises.sumOf { ex -> ex.sets.count { it.completed } }
    val volumeKg: Double get() = exercises.sumOf { ex -> ex.sets.filter { it.completed }.sumOf { it.weightKg * it.reps } }
}


data class FitnessProfile(
    val goal: String,
    val age: Int,
    val maxDurationMinutes: Int,
    val daysPerWeek: Int,
    val experience: String,
    val trainingPlace: String,
    val restrictions: List<String> = emptyList(),
    val preferredRestDay: String = "Domingo",
    val planCreatedAt: Long = System.currentTimeMillis(),
    val planRevision: Int = 0,
    /** Exact user-selected fixed rest days; empty means a legacy profile. */
    val fixedRestDays: List<String> = emptyList(),
    /** User-selected training emphasis, not a biological or medical classification. */
    val trainingProfile: String = "Masculino",
    /** Rotates split families and exercise combinations across 2- to 6-day routines. */
    val rotationWeek: Int = 0
)

/** Removes the older generated "Treino A ·" prefix without changing user-created titles. */
object WorkoutPlanNaming {
    private val redundantPrefix = Regex("^\\s*Treino\\s+[A-Z0-9]+\\s*[·•:–—-]\\s*(.+?)\\s*$", RegexOption.IGNORE_CASE)

    fun displayName(name: String): String {
        val trimmed = name.trim()
        return redundantPrefix.matchEntire(trimmed)?.groupValues?.get(1)?.trim().orEmpty().ifBlank { trimmed }
    }
}


/** One user-entered body-weight checkpoint, stored once per calendar month. */
data class WeightEntry(
    val recordedAt: Long,
    val weightKg: Double
)

object WeightHistory {
    fun monthKey(timestamp: Long): String {
        val calendar = java.util.Calendar.getInstance().apply { timeInMillis = timestamp }
        return "%04d-%02d".format(
            java.util.Locale.US,
            calendar.get(java.util.Calendar.YEAR),
            calendar.get(java.util.Calendar.MONTH) + 1
        )
    }

    fun upsert(entries: List<WeightEntry>, newEntry: WeightEntry): List<WeightEntry> {
        require(newEntry.weightKg > 0.0 && newEntry.weightKg.isFinite())
        val key = monthKey(newEntry.recordedAt)
        return (entries.filterNot { monthKey(it.recordedAt) == key } + newEntry)
            .sortedBy { it.recordedAt }
    }

    fun changeFromFirst(entries: List<WeightEntry>): Double? {
        val ordered = entries.sortedBy { it.recordedAt }
        if (ordered.size < 2) return null
        return ordered.last().weightKg - ordered.first().weightKg
    }
}
