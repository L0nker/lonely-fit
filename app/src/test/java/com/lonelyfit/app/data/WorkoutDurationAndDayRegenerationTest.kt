package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutDurationAndDayRegenerationTest {
    private fun profile(maxMinutes: Int = 45, days: Int = 3) = FitnessProfile(
        goal = FitnessGoals.HYPERTROPHY,
        age = 30,
        maxDurationMinutes = maxMinutes,
        daysPerWeek = days,
        experience = "Intermediário",
        trainingPlace = "Academia"
    )

    @Test
    fun generatedWorkoutNeverFallsBelowFortyFiveMinutes() {
        listOf(10, 20, 30, 45).forEach { inputMinutes ->
            val plan = PersonalizedWorkoutGenerator.generate(profile(inputMinutes), 1_000L + inputMinutes).first()
            assertEquals("Entrada de $inputMinutes min", 45, plan.durationMinutes)
            assertEquals("Ficha de $inputMinutes min deve ter ao menos cinco exercícios", 5, plan.exercises.size)
        }
    }

    @Test
    fun exerciseCountScalesWithTheSelectedMaximumTime() {
        val expected = mapOf(45 to 5, 60 to 6, 75 to 7, 90 to 7)
        expected.forEach { (minutes, exerciseCount) ->
            val plan = PersonalizedWorkoutGenerator.generate(profile(minutes), 2_000L + minutes).first()
            assertEquals(minutes, plan.durationMinutes)
            assertEquals("Tempo máximo de $minutes min", exerciseCount, plan.exercises.size)
        }
    }

    @Test
    fun regeneratingADayPreservesTheMuscleSplitAndChangesTheExerciseSelection() {
        val source = profile(60, 4)
        val currentRoutine = PersonalizedWorkoutGenerator.generate(source, 3_000L)
        val dayIndex = 1
        val current = currentRoutine[dayIndex]
        val replacement = PersonalizedWorkoutGenerator.generateAlternativeDay(source, dayIndex, 3_001L)

        assertNotNull(replacement)
        assertEquals(current.name, replacement!!.name)
        assertEquals(current.split, replacement.split)
        assertEquals(
            WorkoutMuscleGroups.primaryLabels(current.exercises).toSet(),
            WorkoutMuscleGroups.primaryLabels(replacement.exercises).toSet()
        )
        assertNotEquals(current.exercises.map { it.name }, replacement.exercises.map { it.name })
    }

    @Test
    fun invalidDayCannotBeRegenerated() {
        assertTrue(PersonalizedWorkoutGenerator.generateAlternativeDay(profile(45, 3), -1, 4_000L) == null)
        assertTrue(PersonalizedWorkoutGenerator.generateAlternativeDay(profile(45, 3), 3, 4_001L) == null)
    }
}
