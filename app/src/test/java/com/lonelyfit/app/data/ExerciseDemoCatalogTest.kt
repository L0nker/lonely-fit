package com.lonelyfit.app.data

import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseDemoCatalogTest {
    @Test
    fun differentCatalogExercisesNeverShareTheSameDemonstrationId() {
        val duplicates = WorkoutCatalog.exerciseBank
            .filter { !it.demoId.isNullOrBlank() }
            .groupBy { it.demoId }
            .filterValues { it.size > 1 }
            .mapValues { (_, exercises) -> exercises.map { it.name } }
        assertTrue("Demonstrações repetidas entre exercícios: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun neutralPulldownDoesNotBorrowWideGripMedia() {
        val neutralPulldown = WorkoutCatalog.exerciseBank.first { it.name == "Puxada neutra" }
        assertTrue("Puxada neutra não pode usar o GIF de puxada frontal", neutralPulldown.demoId.isNullOrBlank())
    }

    @Test
    fun exercisesWithoutExactMediaStillHaveInstructions() {
        val missingInstructions = WorkoutCatalog.exerciseBank
            .filter { it.demoId.isNullOrBlank() && it.steps.isEmpty() }
            .map { it.name }
        assertTrue("Exercícios sem mídia e sem instruções: $missingInstructions", missingInstructions.isEmpty())
    }
}
