package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalPrescriptionTest {
    private fun isCompound(exercise: ExerciseSpec): Boolean {
        val name = exercise.name.lowercase()
        return listOf("agachamento", "leg press", "supino", "puxada", "remada", "barra fixa", "afundo", "avanço", "stiff", "terra", "desenvolvimento", "flexão").any(name::contains)
    }

    @Test fun allSixGoalsProduceDeterministicallyDifferentPrescriptions() {
        val profile = FitnessProfile(FitnessGoals.HYPERTROPHY, 30, 45, 4, "Intermediário", "Academia", fixedRestDays = listOf("Quarta", "Domingo"))
        val signatures = FitnessGoals.all.map { goal ->
            val plans = SmartWorkoutGenerator.generate(profile.copy(goal = goal), cycleId = 8844L)
            val exercises = plans.flatMap { it.exercises }
            val reps = exercises.map { it.reps }.distinct().sorted().joinToString("|")
            val averageRest = exercises.map { it.restSeconds }.average().toInt()
            val totalSets = exercises.sumOf { it.sets }
            val compoundRatio = exercises.count(::isCompound).toDouble() / exercises.size.coerceAtLeast(1)
            val cardioMinutes = exercises.filter { it.reps.endsWith("min") }.sumOf { it.reps.substringBefore(' ').toIntOrNull() ?: 0 }
            listOf(reps, averageRest.toString(), totalSets.toString(), "%.3f".format(java.util.Locale.US, compoundRatio), cardioMinutes.toString()).joinToString(";")
        }
        assertEquals("Each objective must have its own deterministic prescription", signatures.size, signatures.toSet().size)
    }

    @Test fun strengthUsesFewerExercisesThanConditioningAtFortyFiveMinutes() {
        val base = FitnessProfile(FitnessGoals.STRENGTH, 30, 45, 4, "Intermediário", "Academia", fixedRestDays = listOf("Quarta", "Domingo"))
        val strength = SmartWorkoutGenerator.generate(base, 991L)
        val conditioning = SmartWorkoutGenerator.generate(base.copy(goal = FitnessGoals.CONDITIONING), 991L)
        assertTrue(strength.map { it.exercises.size }.average() < conditioning.map { it.exercises.size }.average())
    }
}
