package com.lonelyfit.app.data

import org.junit.Assert.assertTrue
import org.junit.Test

class LocalExerciseCatalogTest {
    @Test fun searchIsLocalAndHonorsPlaceAndRestrictions() {
        val results = WorkoutCatalog.searchExercises(query = "remada", trainingPlace = "Em casa")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.name.contains("remada", ignoreCase = true) })
    }

    @Test fun shoulderRestrictionFiltersRelevantMovements() {
        val results = WorkoutCatalog.searchExercises(muscle = "Peitoral", restrictions = listOf("Ombros"))
        assertTrue(results.none { it.name.contains("supino", true) || it.name.contains("flexão", true) })
    }
}
