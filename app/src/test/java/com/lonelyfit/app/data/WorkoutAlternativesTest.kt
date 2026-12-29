package com.lonelyfit.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutAlternativesTest {
    @Test
    fun alternativesKeepTheSameMuscleFamilyAndAvoidDuplicates() {
        val benchPress = WorkoutCatalog.exerciseBank.first { it.name == "Supino reto" }
        val existing = listOf(benchPress, WorkoutCatalog.exerciseBank.first { it.name == "Puxada frontal" })

        val alternatives = WorkoutCatalog.similarExercises(benchPress, "Academia", existing)

        assertTrue(alternatives.isNotEmpty())
        assertTrue(alternatives.none { it.name == benchPress.name || existing.any { current -> current.name == it.name } })
        assertTrue(alternatives.all { it.muscle.contains("Peitoral") })
    }

    @Test
    fun homeAlternativesOnlyUseHomeEquipment() {
        val pushUp = WorkoutCatalog.exerciseBank.first { it.name == "Flexão de braço" }

        val alternatives = WorkoutCatalog.similarExercises(pushUp, "Em casa", listOf(pushUp))

        assertTrue(alternatives.isNotEmpty())
        assertTrue(alternatives.all {
            listOf("Peso corporal", "Mochila", "Garrafas", "Miniband", "Colchonete", "Banco", "Degrau")
                .any(it.equipment::contains)
        })
    }

    @Test
    fun movementRestrictionsAreRespectedForSuggestedAlternatives() {
        val benchPress = WorkoutCatalog.exerciseBank.first { it.name == "Supino reto" }
        val existing = listOf(benchPress)

        val alternatives = WorkoutCatalog.similarExercises(
            benchPress,
            "Academia",
            existing,
            restrictions = listOf("Ombros")
        )

        assertTrue(alternatives.isEmpty())
    }

    @Test
    fun nextPersonalizedRevisionChangesTheExerciseCombination() {
        val profile = FitnessProfile(
            goal = FitnessGoals.HYPERTROPHY,
            age = 28,
            maxDurationMinutes = 45,
            daysPerWeek = 4,
            experience = "Intermediário",
            trainingPlace = "Academia",
            planRevision = 0
        )

        val current = PersonalizedWorkoutGenerator.generate(profile, 1000L).first()
        val next = PersonalizedWorkoutGenerator.generate(profile.copy(planRevision = 1), 2000L).first()

        assertFalse(current.exercises.map { it.name } == next.exercises.map { it.name })
    }

    @Test
    fun homePlanDoesNotLeaveGymOnlyHipThrustEquipmentInThePlan() {
        val profile = FitnessProfile(
            goal = FitnessGoals.HYPERTROPHY,
            age = 28,
            maxDurationMinutes = 45,
            daysPerWeek = 3,
            experience = "Intermediário",
            trainingPlace = "Em casa"
        )

        val plans = PersonalizedWorkoutGenerator.generate(profile, 3000L)

        assertTrue(plans.all { plan ->
            plan.exercises.all { exercise ->
                listOf("Peso corporal", "Mochila", "Garrafas", "Miniband", "Colchonete", "Banco", "Degrau")
                    .any(exercise.equipment::contains)
            }
        })
    }
}
