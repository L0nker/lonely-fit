package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalizedCardioCoreMigrationTest {
    @Test
    fun migrationAddsCardioAndAbsToOlderSavedPlansWithoutLosingEdits() {
        val profile = FitnessProfile(
            goal = FitnessGoals.HYPERTROPHY,
            age = 28,
            maxDurationMinutes = 45,
            daysPerWeek = 4,
            experience = "Intermediário",
            trainingPlace = "Academia"
        )
        val originalExercise = ExerciseSpec(
            name = "Supino reto",
            muscle = "Peitoral",
            equipment = "Barra",
            sets = 4,
            reps = "7–9",
            restSeconds = 110,
            tip = "Edição manual preservada"
        )
        val oldPlans = (0 until 4).map { index ->
            WorkoutPlan(
                id = "saved-$index",
                name = if (index == 0) "Superior A" else "Ficha $index",
                split = "Personalizado",
                goal = profile.goal,
                level = "Intermediário",
                durationMinutes = 45,
                days = "4x por semana",
                description = "Ficha salva anteriormente",
                exercises = listOf(originalExercise),
                isCustom = true,
                isPersonalized = true
            )
        } + WorkoutPlan(
            id = "manual",
            name = "Ficha manual",
            split = "Livre",
            goal = profile.goal,
            level = "Personalizado",
            durationMinutes = 30,
            days = "Livre",
            description = "Não deve ser alterada",
            exercises = listOf(originalExercise),
            isCustom = true,
            isPersonalized = false
        )

        val migrated = PersonalizedWorkoutGenerator.addMissingWeeklyAccessoriesToSavedPlans(oldPlans, profile)

        assertEquals(oldPlans.size, migrated.size)
        assertEquals(originalExercise, migrated[0].exercises.first())
        assertEquals("Edição manual preservada", migrated[0].exercises.first().tip)
        assertTrue(migrated[0].exercises.any { it.name == "Bicicleta ergométrica" })
        assertTrue(migrated[0].exercises.any { isCore(it) })
        assertFalse(migrated[1].exercises.any { it.name == "Bicicleta ergométrica" })
        assertFalse(migrated[1].exercises.any { isCore(it) })
        assertTrue(migrated[2].exercises.any { it.name == "Bicicleta ergométrica" })
        assertTrue(migrated[2].exercises.any { isCore(it) })
        assertEquals(oldPlans[4], migrated[4])
    }

    @Test
    fun migrationIsIdempotentAndDoesNotDuplicateAccessories() {
        val profile = FitnessProfile(
            goal = FitnessGoals.FAT_LOSS,
            age = 34,
            maxDurationMinutes = 30,
            daysPerWeek = 3,
            experience = "Iniciante",
            trainingPlace = "Em casa"
        )
        val oldPlans = (0 until 3).map { index ->
            WorkoutPlan(
                id = "old-$index",
                name = "Corpo inteiro ${index + 1}",
                split = "Full body",
                goal = profile.goal,
                level = profile.experience,
                durationMinutes = 30,
                days = "3x por semana",
                description = "Ficha antiga",
                exercises = listOf(WorkoutCatalog.exerciseBank.first { it.name == "Agachamento com peso corporal" }),
                isCustom = true,
                isPersonalized = true
            )
        }

        val once = PersonalizedWorkoutGenerator.addMissingWeeklyAccessoriesToSavedPlans(oldPlans, profile)
        val twice = PersonalizedWorkoutGenerator.addMissingWeeklyAccessoriesToSavedPlans(once, profile)

        assertEquals(once, twice)
        once.forEach { plan ->
            assertEquals(1, plan.exercises.count { it.name == "Marcha estacionária" })
            assertEquals(1, plan.exercises.count { isCore(it) })
        }
    }


    @Test
    fun migrationRecognizesExistingCoreStabilityExerciseWithoutAddingDuplicateAbWork() {
        val profile = FitnessProfile(
            goal = FitnessGoals.WELLNESS,
            age = 42,
            maxDurationMinutes = 45,
            daysPerWeek = 2,
            experience = "Iniciante",
            trainingPlace = "Em casa"
        )
        val birdDog = WorkoutCatalog.exerciseBank.first { it.name == "Bird dog" }
        val plan = WorkoutPlan(
            id = "wellness-a",
            name = "Mobilidade e força A",
            split = "Saúde e mobilidade",
            goal = profile.goal,
            level = profile.experience,
            durationMinutes = 45,
            days = "2x por semana",
            description = "Ficha anterior",
            exercises = listOf(birdDog),
            isCustom = true,
            isPersonalized = true
        )

        val migrated = PersonalizedWorkoutGenerator.addMissingWeeklyAccessoriesToSavedPlans(listOf(plan), profile).single()

        assertEquals(1, migrated.exercises.count { isCore(it) })
        assertTrue(migrated.exercises.any { it.name == "Bird dog" })
        assertTrue(migrated.exercises.any { it.name == "Marcha estacionária" })
    }

    @Test
    fun migrationLeavesPlansBeyondSelectedWeeklyFrequencyUntouched() {
        val profile = FitnessProfile(
            goal = FitnessGoals.STRENGTH,
            age = 30,
            maxDurationMinutes = 45,
            daysPerWeek = 2,
            experience = "Intermediário",
            trainingPlace = "Academia"
        )
        val plans = (0 until 3).map { index ->
            WorkoutPlan(
                id = "plan-$index",
                name = "Ficha $index",
                split = "Personalizado",
                goal = profile.goal,
                level = profile.experience,
                durationMinutes = 45,
                days = "2x por semana",
                description = "Salvo",
                exercises = listOf(WorkoutCatalog.exerciseBank.first { it.name == "Supino reto" }),
                isCustom = true,
                isPersonalized = true
            )
        }

        val migrated = PersonalizedWorkoutGenerator.addMissingWeeklyAccessoriesToSavedPlans(plans, profile)

        assertTrue(migrated[0].exercises.any { it.name == "Bicicleta ergométrica" })
        assertTrue(migrated[1].exercises.any { it.name == "Bicicleta ergométrica" })
        assertEquals(plans[2], migrated[2])
    }

    private fun isCore(exercise: ExerciseSpec): Boolean =
        exercise.muscle.contains("abdômen", ignoreCase = true) ||
            exercise.muscle.contains("core", ignoreCase = true) ||
            exercise.name in setOf("Abdominal crunch", "Prancha", "Bird dog", "Superman")
}
