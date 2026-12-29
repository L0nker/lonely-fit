package com.lonelyfit.app

import com.lonelyfit.app.data.ExerciseSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExerciseFlowAnimationFallbackTest {
    private fun entry(name: String, id: String = "0025") = FlowExerciseAnimationEntry(
        id = id,
        name = name,
        framePaths = listOf(
            "assets/$id/frame-00.svg",
            "assets/$id/frame-01.svg",
            "assets/$id/frame-02.svg"
        ),
        sequence = listOf(0, 1, 2, 1),
        frameDurationMs = 180L
    )

    @Test
    fun acceptsOnlyTheExactAllowlistedMovement() {
        val profile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Supino reto", "Peitoral", "Barra")
        )!!

        val match = ExerciseFlowAnimationFallback.matchEntries(
            listOf(entry("incline dumbbell press", "0045"), entry("barbell bench press")),
            profile
        )

        assertNotNull(match)
        assertEquals("barbell bench press", match!!.name)
        assertEquals(listOf(0, 1, 2, 1), match.sequence)
        assertEquals(3, match.framePaths.size)
    }

    @Test
    fun doesNotUseAnotherExerciseFromTheSameMuscleGroup() {
        val profile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Supino reto", "Peitoral", "Barra")
        )!!

        assertNull(
            ExerciseFlowAnimationFallback.matchEntries(
                listOf(entry("incline dumbbell press", "0045")),
                profile
            )
        )
    }


    @Test
    fun matchesDumbbellFlyForCrucifixo() {
        val profile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Crucifixo", "Peitoral", "Halteres")
        )!!

        val match = ExerciseFlowAnimationFallback.matchEntries(
            listOf(entry("dumbbell fly", "0308")),
            profile
        )

        assertNotNull(match)
        assertEquals("dumbbell fly", match!!.name)
    }

    @Test
    fun doesNotReplaceCableCrossoverWithDifferentCableFlyVariant() {
        val profile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Crossover", "Peitoral", "Polia")
        )!!

        assertNull(
            ExerciseFlowAnimationFallback.matchEntries(
                listOf(entry("cable one arm decline chest fly", "0309")),
                profile
            )
        )
    }

    @Test
    fun recognizesTheExactDumbbellKickbackMovement() {
        val profile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Tríceps coice", "Tríceps", "Halteres")
        )!!

        val match = ExerciseFlowAnimationFallback.matchEntries(
            listOf(entry("dumbbell kickback", "0333")),
            profile
        )

        assertNotNull(match)
        assertEquals("dumbbell kickback", match!!.name)
    }
}
