package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSkipPolicyTest {
    @Test
    fun preSkippedExerciseNamesResolveOnlyToTheirMatchingSessionIndices() {
        assertEquals(
            setOf(1),
            WorkoutSkipPolicy.indicesForSkippedExerciseNames(
                exerciseNames = listOf("Agachamento", "Supino reto", "Remada baixa"),
                skippedExerciseNames = setOf("Supino reto", "Exercício que não existe")
            )
        )
    }

    @Test
    fun noPreSkippedExercisesProducesAnEmptyIndexSet() {
        assertTrue(
            WorkoutSkipPolicy.indicesForSkippedExerciseNames(
                exerciseNames = listOf("Agachamento", "Supino reto"),
                skippedExerciseNames = emptySet()
            ).isEmpty()
        )
    }

    @Test
    fun skippingExerciseRemovesOnlyItsUnfinishedSetsFromProgressDenominator() {
        assertEquals(
            5,
            WorkoutSkipPolicy.trackedSetCount(
                setCounts = listOf(3, 4),
                completedCounts = listOf(1, 2),
                skippedExerciseIndices = setOf(0)
            )
        )
    }

    @Test
    fun completedSetsOfSkippedExerciseRemainInProgressDenominator() {
        assertEquals(
            2,
            WorkoutSkipPolicy.trackedSetCount(
                setCounts = listOf(4),
                completedCounts = listOf(2),
                skippedExerciseIndices = setOf(0)
            )
        )
    }

    @Test
    fun skippedExerciseWithoutCompletedSetsIsNotWrittenToHistory() {
        assertFalse(WorkoutSkipPolicy.shouldKeepExerciseRecord(isSkipped = true, completedSetCount = 0))
    }

    @Test
    fun skippedExerciseWithCompletedSetsRemainsInHistory() {
        assertTrue(WorkoutSkipPolicy.shouldKeepExerciseRecord(isSkipped = true, completedSetCount = 1))
    }

    @Test
    fun exerciseThatWasNotSkippedRemainsInHistoryEvenIfNoSetWasCompleted() {
        assertTrue(WorkoutSkipPolicy.shouldKeepExerciseRecord(isSkipped = false, completedSetCount = 0))
    }
}
