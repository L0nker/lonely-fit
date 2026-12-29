package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacySharedWorkoutMigrationTest {
    private fun plan(id: String, name: String = "Treino A") = WorkoutPlan(
        id = id,
        name = name,
        split = "Costas e bíceps",
        goal = "Hipertrofia",
        level = "Intermediário",
        durationMinutes = 45,
        days = "Segunda",
        description = "Ficha salva no aparelho",
        exercises = listOf(
            ExerciseSpec("Puxada frontal", "Costas", "Polia", sets = 3, reps = "10–12"),
            ExerciseSpec("Rosca direta", "Bíceps", "Barra", sets = 3, reps = "10–12")
        )
    )

    @Test
    fun legacyPlansBecomePrivateCustomLibraryEntriesNotScheduledSessions() {
        val migrated = LegacySharedWorkoutMigration.mergeIntoPrivateLibrary(
            existingPlans = emptyList(),
            legacyPlans = listOf(plan("community-wk_123"))
        )

        assertEquals(1, migrated.size)
        assertTrue(migrated.single().isCustom)
        assertFalse(migrated.single().isPersonalized)
        assertTrue(migrated.single().isModified)
        assertTrue(migrated.single().id.startsWith("private-"))
        assertTrue(WorkoutSequence.ordered(migrated).isEmpty())
    }

    @Test
    fun existingPrivateWorkoutIsNotDuplicatedDuringMigration() {
        val existing = plan("custom-1")
        val migrated = LegacySharedWorkoutMigration.mergeIntoPrivateLibrary(
            existingPlans = listOf(existing),
            legacyPlans = listOf(plan("community-copy"))
        )

        assertEquals(1, migrated.size)
        assertEquals("custom-1", migrated.single().id)
    }

    @Test
    fun differentWorkoutsRemainSeparateInPrivateLibrary() {
        val migrated = LegacySharedWorkoutMigration.mergeIntoPrivateLibrary(
            existingPlans = emptyList(),
            legacyPlans = listOf(plan("community-a"), plan("community-b", "Treino B"))
        )

        assertEquals(2, migrated.size)
        assertEquals(2, migrated.map { it.id }.distinct().size)
    }
}
