package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalizedMuscleSplitMigrationTest {
    private fun profile() = FitnessProfile(
        goal = FitnessGoals.HYPERTROPHY,
        age = 30,
        maxDurationMinutes = 45,
        daysPerWeek = 4,
        experience = "Intermediário",
        trainingPlace = "Academia",
        planCreatedAt = 123456L
    )

    @Test
    fun untouchedLegacyRoutineIsMigratedAndKeepsItsStableIds() {
        val expectedCurrent = PersonalizedWorkoutGenerator.generate(profile(), 123456L)
        // Build a faithful 1.0.24 fixture using the legacy generator. This preserves
        // both the old muscle order and the stable IDs that the migration must retain.
        val legacy = PersonalizedWorkoutGenerator.generateLegacyRoutineForMigration(profile(), 123456L)
            .map { it.copy(isModified = false) }
        val manual = WorkoutPlan(
            id = "my-plan", name = "Meu treino", split = "Manual", goal = "Geral", level = "Iniciante",
            durationMinutes = 30, days = "1x", description = "Manual", exercises = listOf(WorkoutCatalog.exerciseBank.first { it.name == "Bird dog" }),
            isCustom = true, isPersonalized = false, isModified = true
        )

        val migrated = PersonalizedWorkoutGenerator.migrateUnmodifiedPersonalizedPlansToMuscleSplit(
            legacy + manual, profile()
        )
        val migratedRoutine = WorkoutSequence.ordered(migrated)

        assertEquals(expectedCurrent.map { it.name }, migratedRoutine.map { it.name })
        assertEquals(legacy.map { it.id }, migratedRoutine.map { it.id })
        assertSame(manual, migrated.first { it.id == "my-plan" })
        assertTrue(migratedRoutine.none { it.isModified })
    }

    @Test
    fun userModifiedRoutineIsNeverOverwritten() {
        val generated = PersonalizedWorkoutGenerator.generate(profile(), 123456L)
        val edited = generated.mapIndexed { index, plan ->
            if (index == 1) plan.copy(isModified = true, name = "Minha sessão ajustada") else plan
        }

        val result = PersonalizedWorkoutGenerator.migrateUnmodifiedPersonalizedPlansToMuscleSplit(edited, profile())
        assertEquals(edited, result)
    }

    @Test
    fun currentRoutineIsLeftUntouched() {
        val generated = PersonalizedWorkoutGenerator.generate(profile(), 123456L)
        val result = PersonalizedWorkoutGenerator.migrateUnmodifiedPersonalizedPlansToMuscleSplit(generated, profile())
        assertEquals(generated, result)
        assertNotEquals(emptyList<WorkoutPlan>(), result)
    }
}
