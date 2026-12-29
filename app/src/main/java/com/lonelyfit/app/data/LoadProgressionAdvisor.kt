package com.lonelyfit.app.data

import kotlin.math.ceil
import kotlin.math.abs

/**
 * Conservative load suggestions based on the 2-for-2 progression principle:
 * the final set exceeds the top of the prescribed rep range by two reps in
 * each of the two most recent sessions, with the same external load.
 * The app suggests a change; it never changes a user's load automatically.
 */
data class LoadProgressionRecommendation(
    val currentLoadKg: Double,
    val suggestedLoadKg: Double,
    val increasePercent: Double,
    val targetTopReps: Int,
    val achievedFinalSetReps: Int
)

object LoadProgressionAdvisor {
    fun recommendationFor(
        exercise: ExerciseSpec,
        logs: List<WorkoutLog>
    ): LoadProgressionRecommendation? {
        if (exercise.restSeconds <= 0) return null // cardio / timed movement
        val targetTop = targetUpperReps(exercise.reps) ?: return null
        val mostRecentRecords = logs.asSequence()
            .sortedByDescending { it.startedAt }
            .mapNotNull { log -> log.exercises.firstOrNull { it.name.equals(exercise.name, ignoreCase = true) } }
            .take(2)
            .toList()
        if (mostRecentRecords.size < 2) return null

        // Both most recent exposures must qualify. A failed/unfinished recent session
        // breaks the streak; older good sessions cannot be used to skip over it.
        val newest = qualifyingSession(mostRecentRecords[0], exercise.sets, targetTop) ?: return null
        val previous = qualifyingSession(mostRecentRecords[1], exercise.sets, targetTop) ?: return null
        if (abs(newest.loadKg - previous.loadKg) > 0.01) return null

        val suggested = ceil((newest.loadKg * 1.025) * 4.0) / 4.0
        if (suggested <= newest.loadKg) return null
        val increase = ((suggested - newest.loadKg) / newest.loadKg) * 100.0
        // Very light loads can turn the smallest practical increment into a large jump.
        if (increase > 10.0) return null

        return LoadProgressionRecommendation(
            currentLoadKg = newest.loadKg,
            suggestedLoadKg = suggested,
            increasePercent = increase,
            targetTopReps = targetTop,
            achievedFinalSetReps = newest.finalSetReps
        )
    }

    fun latestCompletedWeight(exerciseName: String, logs: List<WorkoutLog>): Double? =
        logs.asSequence()
            .sortedByDescending { it.startedAt }
            .mapNotNull { log -> log.exercises.firstOrNull { it.name.equals(exerciseName, true) } }
            .mapNotNull { record ->
                record.sets.lastOrNull { it.completed && it.weightKg > 0.0 }?.weightKg
            }
            .firstOrNull()

    /** Most recently entered load at a specific set position, including unfinished sets. */
    fun latestWeightForSet(exerciseName: String, setIndex: Int, logs: List<WorkoutLog>): Double? {
        if (setIndex < 0) return null
        return logs.asSequence()
            .sortedByDescending { it.startedAt }
            .mapNotNull { log -> log.exercises.firstOrNull { it.name.equals(exerciseName, ignoreCase = true) } }
            .mapNotNull { record -> record.sets.getOrNull(setIndex)?.weightKg?.takeIf { it > 0.0 && it.isFinite() } }
            .firstOrNull()
    }

    private data class QualifiedSession(val loadKg: Double, val finalSetReps: Int)

    private fun qualifyingSession(
        record: ExerciseRecord,
        prescribedSets: Int,
        targetTopReps: Int
    ): QualifiedSession? {
        val completed = record.sets.filter { it.completed }
        if (completed.size < prescribedSets || completed.isEmpty()) return null
        if (completed.any { it.weightKg <= 0.0 || it.reps <= 0 }) return null
        val referenceLoad = completed.first().weightKg
        if (completed.any { abs(it.weightKg - referenceLoad) > 0.01 }) return null
        val finalSet = completed.last()
        if (finalSet.reps < targetTopReps + 2) return null
        return QualifiedSession(finalSet.weightKg, finalSet.reps)
    }

    private fun targetUpperReps(reps: String): Int? {
        val range = Regex("(\\d+)\\s*[–-]\\s*(\\d+)").find(reps)
        return range?.groupValues?.getOrNull(2)?.toIntOrNull()
            ?: Regex("^\\s*(\\d+)").find(reps)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }
}
