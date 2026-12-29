package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeekTransitionTest {
    @Test
    fun newWeekStartsOnTheSessionThatLeastOverlapsTheLastOne() {
        for (days in 2..6) for (rotation in 0..3) {
            val profile = FitnessProfile(FitnessGoals.HYPERTROPHY, 30, 60, days, "Intermediário", "Academia", rotationWeek = rotation)
            val last = SmartWorkoutGenerator.generate(profile, 1L).last()
            val next = SmartWorkoutGenerator.generate(profile.copy(rotationWeek = rotation + 1), 2L)
            val aligned = SmartWorkoutGenerator.alignAfter(last, next)
            fun overlap(plan: WorkoutPlan) = WorkoutMuscleGroups.recoveryOverlap(last.exercises, plan.exercises).size
            assertEquals(next.minOf(::overlap), overlap(aligned.first()))
            assertEquals(next.map { it.id }, aligned.map { it.id })
            assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(aligned))
        }
    }

    @Test
    fun exerciseSwapsFollowTheSameRestrictionsAsTheGenerator() {
        val dips = WorkoutCatalog.exerciseBank.first { it.name == "Tríceps pulley" }
        val options = WorkoutCatalog.similarExercises(dips, "Academia", listOf(dips), listOf("Punhos"))
        assertTrue(options.all { PersonalizedWorkoutGenerator.allowedByRestrictions(it, listOf("Punhos")) })
    }
}
