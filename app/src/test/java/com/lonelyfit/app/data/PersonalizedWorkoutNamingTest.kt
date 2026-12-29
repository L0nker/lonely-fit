package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PersonalizedWorkoutNamingTest {
    @Test
    fun fourDayRoutineShowsOnlyTheMusclesBeingTrained() {
        val profile = FitnessProfile(
            goal = FitnessGoals.HYPERTROPHY,
            age = 28,
            maxDurationMinutes = 45,
            daysPerWeek = 4,
            experience = "Intermediário",
            trainingPlace = "Academia"
        )

        val names = PersonalizedWorkoutGenerator.generate(profile, 10L).map { it.name }
        assertEquals(
            listOf("Costas e bíceps", "Pernas", "Costas e bíceps", "Peito, ombros e tríceps"),
            names
        )
        assertFalse(names.any { it.startsWith("Superior") || it.startsWith("Inferior") || it.startsWith("Corpo inteiro") })
        assertFalse(names.any { it.startsWith("Treino ") || it.matches(Regex(".*\\s[AB]$")) })
    }

    @Test
    fun sixDayRoutineRepeatsOnlyTheMuscleGroupNamesForSecondVariations() {
        val profile = FitnessProfile(
            goal = FitnessGoals.HYPERTROPHY,
            age = 28,
            maxDurationMinutes = 45,
            daysPerWeek = 6,
            experience = "Intermediário",
            trainingPlace = "Academia"
        )

        val names = PersonalizedWorkoutGenerator.generate(profile, 11L).map { it.name }
        assertEquals(
            listOf(
                "Costas e bíceps", "Pernas", "Peito, ombros e tríceps",
                "Costas e bíceps", "Pernas", "Peito, ombros e tríceps"
            ),
            names
        )
        assertFalse(names.any { it.contains("·") || it.startsWith("Treino ") || it.startsWith("Superior") })
    }
}
