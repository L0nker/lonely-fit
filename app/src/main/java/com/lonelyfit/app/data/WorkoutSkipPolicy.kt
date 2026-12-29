package com.lonelyfit.app.data

/** Progress and history rules when an athlete skips one exercise during a session. */
object WorkoutSkipPolicy {
    /** Resolves per-day exercise exclusions by name to the stable indices used by a session. */
    fun indicesForSkippedExerciseNames(
        exerciseNames: List<String>,
        skippedExerciseNames: Set<String>
    ): Set<Int> = exerciseNames.mapIndexedNotNull { index, name ->
        index.takeIf { name in skippedExerciseNames }
    }.toSet()

    /**
     * Keeps completed sets from skipped exercises in the progress denominator,
     * while removing only their unfinished sets from the remaining workload.
     */
    fun trackedSetCount(
        setCounts: List<Int>,
        completedCounts: List<Int>,
        skippedExerciseIndices: Set<Int>
    ): Int {
        require(setCounts.size == completedCounts.size) { "Set counts and completed counts must align" }
        return setCounts.indices.sumOf { index ->
            val total = setCounts[index].coerceAtLeast(0)
            if (index in skippedExerciseIndices) completedCounts[index].coerceIn(0, total) else total
        }
    }

    /** A skipped exercise appears in history only when at least one set was completed. */
    fun shouldKeepExerciseRecord(isSkipped: Boolean, completedSetCount: Int): Boolean =
        !isSkipped || completedSetCount > 0
}
