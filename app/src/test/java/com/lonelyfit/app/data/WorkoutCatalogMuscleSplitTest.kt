package com.lonelyfit.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutCatalogMuscleSplitTest {
    @Test
    fun everyBuiltInWorkoutHasAtMostThreePrimaryMuscleGroups() {
        WorkoutCatalog.builtInPlans.forEach { plan ->
            val groups = WorkoutMuscleGroups.primaryLabels(plan.exercises)
            assertTrue("${plan.name} excedeu três grupos principais: $groups", groups.size <= 3)
        }
    }

    @Test
    fun builtInCatalogDoesNotPresentGenericFullBodyOrUpperLowerNames() {
        val names = WorkoutCatalog.builtInPlans.map { it.name }
        assertFalse(names.any { it.equals("Superior A", ignoreCase = true) })
        assertFalse(names.any { it.equals("Superior B", ignoreCase = true) })
        assertFalse(names.any { it.startsWith("Corpo inteiro", ignoreCase = true) })
        assertFalse(names.any { it.equals("Inferior A", ignoreCase = true) })
    }
}
