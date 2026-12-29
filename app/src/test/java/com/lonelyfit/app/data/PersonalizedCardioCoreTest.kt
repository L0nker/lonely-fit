package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalizedCardioCoreTest {
    @Test
    fun everyGoalSchedulesCardioAndCoreWithinTheWeeklyRoutine() {
        val days = listOf(2, 3, 4, 5, 6)
        FitnessGoals.all.forEach { goal ->
            days.forEach { daysPerWeek ->
                val profile = FitnessProfile(
                    goal = goal,
                    age = 28,
                    maxDurationMinutes = 45,
                    daysPerWeek = daysPerWeek,
                    experience = "Intermediário",
                    trainingPlace = "Academia"
                )
                val plans = PersonalizedWorkoutGenerator.generate(profile, 20261205L)
                assertEquals("$goal / $daysPerWeek dias: quantidade de fichas", daysPerWeek, plans.size)
                val cardioCount = plans.count { plan -> plan.exercises.any { it.name == "Bicicleta ergométrica" } }
                val coreCount = plans.count { plan -> plan.exercises.any { isCore(it) } }
                val expectedAccessoryDays = if (daysPerWeek <= 3) daysPerWeek else (daysPerWeek + 1) / 2
                assertEquals("$goal / $daysPerWeek dias: cardio semanal", expectedAccessoryDays, cardioCount)
                assertEquals("$goal / $daysPerWeek dias: abdômen semanal", expectedAccessoryDays, coreCount)
            }
        }
    }

    @Test
    fun homeRoutineUsesLowImpactMarchInsteadOfGymBike() {
        val profile = FitnessProfile(
            goal = FitnessGoals.HYPERTROPHY,
            age = 30,
            maxDurationMinutes = 40,
            daysPerWeek = 4,
            experience = "Iniciante",
            trainingPlace = "Em casa"
        )
        val plans = PersonalizedWorkoutGenerator.generate(profile, 7L)
        assertTrue(plans.any { plan -> plan.exercises.any { it.name == "Marcha estacionária" } })
        assertTrue(plans.none { plan -> plan.exercises.any { it.name == "Bicicleta ergométrica" } })
    }

    @Test
    fun cardioUsesTimeBlocksAndDoesNotCreateResistanceLoadSets() {
        val profile = FitnessProfile(
            goal = FitnessGoals.FAT_LOSS,
            age = 32,
            maxDurationMinutes = 30,
            daysPerWeek = 3,
            experience = "Intermediário",
            trainingPlace = "Academia"
        )
        val cardio = PersonalizedWorkoutGenerator.generate(profile, 8L)
            .flatMap { it.exercises }
            .first { it.name == "Bicicleta ergométrica" }
        assertEquals(1, cardio.sets)
        assertEquals(0, cardio.restSeconds)
        assertTrue(cardio.reps.endsWith(" min"))
    }

    private fun isCore(exercise: ExerciseSpec): Boolean =
        exercise.muscle.contains("abdômen", ignoreCase = true) ||
            exercise.muscle.contains("core", ignoreCase = true) ||
            exercise.name in setOf("Abdominal crunch", "Prancha", "Bird dog", "Superman")
}
