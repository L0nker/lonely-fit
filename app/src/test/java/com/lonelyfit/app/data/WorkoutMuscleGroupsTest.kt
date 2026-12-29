package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutMuscleGroupsTest {
    @Test
    fun upperBodyPlanShowsRequestedMuscleGroupsInStableOrder() {
        val exercises = listOf(
            ExerciseSpec("Supino reto", "Peitoral", "Barra"),
            ExerciseSpec("Puxada frontal", "Costas", "Polia"),
            ExerciseSpec("Desenvolvimento", "Ombros", "Halteres"),
            ExerciseSpec("Rosca direta", "Bíceps", "Barra"),
            ExerciseSpec("Tríceps pulley", "Tríceps", "Polia")
        )
        assertEquals(listOf("Peito", "Costas", "Ombros", "Bíceps", "Tríceps"), WorkoutMuscleGroups.labels(exercises))
    }

    @Test
    fun lowerBodyAndCoreAreGroupedAndDuplicatesAreRemoved() {
        val exercises = listOf(
            ExerciseSpec("Agachamento", "Quadríceps e glúteos", "Barra"),
            ExerciseSpec("Stiff", "Posterior e glúteos", "Halteres"),
            ExerciseSpec("Panturrilha", "Panturrilhas", "Máquina"),
            WorkoutCatalog.exerciseBank.first { it.name == "Bird dog" }
        )
        assertEquals(listOf("Pernas", "Abdômen"), WorkoutMuscleGroups.labels(exercises))
    }

    @Test
    fun sharedPlanMuscleTextIncludesCardioAndMobility() {
        val exercises = listOf(
            ExerciseSpec("Bicicleta ergométrica", "Cardiorrespiratório", "Bicicleta"),
            ExerciseSpec("Mobilidade torácica", "Mobilidade da coluna torácica", "Peso corporal")
        )
        assertEquals(listOf("Cardio", "Mobilidade"), WorkoutMuscleGroups.labels(exercises))
    }

    @Test
    fun mixedExerciseCanContributeToMoreThanOneGroup() {
        val exercises = listOf(
            ExerciseSpec("Flexão", "Peitoral e tríceps", "Peso corporal"),
            ExerciseSpec("Barra fixa", "Costas e bíceps", "Barra")
        )
        assertEquals(listOf("Peito", "Costas", "Bíceps", "Tríceps"), WorkoutMuscleGroups.labels(exercises))
    }
    @Test
    fun compoundUpperBodyExercisesIncludeSecondaryArms() {
        val exercises = listOf(
            ExerciseSpec("Supino reto", "Peitoral", "Barra"),
            ExerciseSpec("Puxada frontal", "Costas", "Polia"),
            ExerciseSpec("Desenvolvimento", "Ombros", "Halteres"),
            ExerciseSpec("Remada baixa", "Costas", "Polia")
        )
        assertEquals(
            listOf("Peito", "Costas", "Ombros", "Bíceps", "Tríceps"),
            WorkoutMuscleGroups.labels(exercises)
        )
    }

    @Test
    fun rearDeltoidIsNotMisclassifiedAsLegs() {
        val exercises = listOf(ExerciseSpec("Face pull", "Deltoide posterior", "Polia"))
        assertEquals(listOf("Ombros"), WorkoutMuscleGroups.primaryLabels(exercises))
    }

}
