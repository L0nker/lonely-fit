package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class LoadProgressionAdvisorTest {
    private val benchPress = ExerciseSpec(
        name = "Supino reto", muscle = "Peitoral", equipment = "Barra",
        sets = 3, reps = "8–10", restSeconds = 90
    )

    @Test
    fun recommendsSmallIncreaseAfterTwoForTwoInTwoConsecutiveSessions() {
        val logs = listOf(session(3000, 20.0, 12), session(2000, 20.0, 12))
        val recommendation = LoadProgressionAdvisor.recommendationFor(benchPress, logs)
        assertNotNull(recommendation)
        assertEquals(20.0, recommendation!!.currentLoadKg, 0.001)
        assertEquals(20.5, recommendation.suggestedLoadKg, 0.001)
        assertEquals(2.5, recommendation.increasePercent, 0.001)
    }

    @Test
    fun doesNotRecommendIfLastTwoLoadsAreNotStable() {
        val logs = listOf(session(3000, 22.0, 12), session(2000, 20.0, 12))
        assertNull(LoadProgressionAdvisor.recommendationFor(benchPress, logs))
    }

    @Test
    fun doesNotRecommendIfFinalSetHasNotExceededTargetByTwoReps() {
        val logs = listOf(session(3000, 20.0, 11), session(2000, 20.0, 12))
        assertNull(LoadProgressionAdvisor.recommendationFor(benchPress, logs))
    }

    @Test
    fun aRecentSessionThatMissesTheTargetBreaksTheTwoSessionStreak() {
        val logs = listOf(
            session(4000, 20.0, 10), // most recent session missed the extra-rep target
            session(3000, 20.0, 12),
            session(2000, 20.0, 12)
        )
        assertNull(LoadProgressionAdvisor.recommendationFor(benchPress, logs))
    }


    @Test
    fun doesNotRecommendWhenTheSetsUseDifferentLoads() {
        val mixedLog = WorkoutLog(
            id = "mixed", planName = "Treino A", startedAt = 3000L, durationMinutes = 45,
            exercises = listOf(ExerciseRecord("Supino reto", listOf(
                SetRecord(18.0, 10, true), SetRecord(20.0, 10, true), SetRecord(20.0, 12, true)
            )))
        )
        assertNull(LoadProgressionAdvisor.recommendationFor(benchPress, listOf(mixedLog, session(2000, 20.0, 12))))
    }

    @Test
    fun latestWeightForSetReturnsTheLastEnteredWeightAtThatPositionEvenIfSetWasNotCompleted() {
        val older = WorkoutLog(
            id = "older", planName = "Treino A", startedAt = 1000L, durationMinutes = 40,
            exercises = listOf(ExerciseRecord("Supino reto", listOf(
                SetRecord(18.0, 10, true), SetRecord(20.0, 9, true), SetRecord(22.0, 8, true)
            )))
        )
        val newer = WorkoutLog(
            id = "newer", planName = "Treino A", startedAt = 2000L, durationMinutes = 35,
            exercises = listOf(ExerciseRecord("Supino reto", listOf(
                SetRecord(19.0, 10, true), SetRecord(21.0, 8, false), SetRecord(0.0, 0, false)
            )))
        )

        assertEquals(19.0, LoadProgressionAdvisor.latestWeightForSet("Supino reto", 0, listOf(older, newer))!!, 0.001)
        assertEquals(21.0, LoadProgressionAdvisor.latestWeightForSet("Supino reto", 1, listOf(older, newer))!!, 0.001)
        assertEquals(22.0, LoadProgressionAdvisor.latestWeightForSet("Supino reto", 2, listOf(older, newer))!!, 0.001)
        assertNull(LoadProgressionAdvisor.latestWeightForSet("Supino reto", 3, listOf(older, newer)))
    }

    @Test
    fun doesNotRecommendForCardioOrBodyweightRecordsWithoutExternalLoad() {
        val cardio = benchPress.copy(restSeconds = 0)
        val logs = listOf(session(3000, 20.0, 12), session(2000, 20.0, 12))
        assertNull(LoadProgressionAdvisor.recommendationFor(cardio, logs))
        assertNull(LoadProgressionAdvisor.recommendationFor(benchPress, listOf(session(3000, 0.0, 12), session(2000, 0.0, 12))))
    }

    private fun session(startedAt: Long, load: Double, finalReps: Int) = WorkoutLog(
        id = "log-$startedAt", planName = "Treino A", startedAt = startedAt,
        durationMinutes = 45,
        exercises = listOf(ExerciseRecord("Supino reto", listOf(
            SetRecord(load, 10, true), SetRecord(load, 10, true), SetRecord(load, finalReps, true)
        )))
    )
}
