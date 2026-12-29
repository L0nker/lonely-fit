package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseDemoCatalogTest {
    @Test
    fun officialMediaCatalogueMatchesTheEntireExerciseBankOneToOne() {
        val entries = OfficialExerciseMediaCatalog.entries
        val bank = WorkoutCatalog.exerciseBank

        assertEquals("O pacote oficial deve conter exatamente 75 exercícios", 75, entries.size)
        assertEquals("Todos os nomes da lista oficial devem ser únicos", 75, entries.map { it.exerciseName }.toSet().size)
        assertEquals("Todas as chaves de mídia devem ser únicas", 75, entries.map { it.assetKey }.toSet().size)
        assertEquals("O catálogo do app deve ser exatamente o catálogo de mídia aprovado", bank.map { it.name }.toSet(), entries.map { it.exerciseName }.toSet())
    }

    @Test
    fun everyExerciseHasAnExactOfficialMediaFolderAndWrittenInstructions() {
        WorkoutCatalog.exerciseBank.forEach { exercise ->
            val entry = OfficialExerciseMediaCatalog.entryFor(exercise.name)
            assertNotNull("${exercise.name} precisa de uma pasta oficial", entry)
            assertTrue("${exercise.name} precisa apontar para uma pasta Gifs/", entry!!.sourceDirectory.startsWith("Gifs/"))
            assertFalse("${exercise.name} não pode ficar sem instruções", exercise.steps.isEmpty())
        }
    }

    @Test
    fun neutralPulldownUsesItsExactOfficialFolderInsteadOfBorrowingAnotherExercise() {
        val neutralPulldown = OfficialExerciseMediaCatalog.entryFor("Puxada neutra")
        assertNotNull(neutralPulldown)
        assertEquals("Gifs/Puxada neutra na polia alta", neutralPulldown!!.sourceDirectory)
        assertEquals("puxada-neutra", neutralPulldown.assetKey)
    }

    @Test
    fun exercisesOutsideTheOfficialCatalogueHaveNoMediaFallback() {
        assertNull(OfficialExerciseMediaCatalog.entryFor("Exercício não cadastrado"))
        assertNull(OfficialExerciseMediaCatalog.entryFor("Prancha"))
    }
}
