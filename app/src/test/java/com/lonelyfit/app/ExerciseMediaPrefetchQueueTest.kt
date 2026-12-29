package com.lonelyfit.app

import com.lonelyfit.app.data.ExerciseSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseMediaPrefetchQueueTest {
    @Test
    fun eachExerciseFrameHasPrimaryAndCdnFallbackInOrder() {
        // A known exercise must use its canonical catalog media, even when an
        // older saved plan contains a stale demoId override.
        val exercise = ExerciseSpec(
            name = "Supino reto",
            muscle = "Peitoral",
            equipment = "Barra",
            demoId = "squat"
        )

        val queue = buildExerciseMediaPrefetchQueue(listOf(exercise))
        val benchPressStartDark = queue.firstOrNull { task ->
            task.alternatives.firstOrNull()?.url == "$PRIMARY_DEMO_BASE_URL/bench-press/start.webp" &&
                task.alternatives.firstOrNull()?.targetColor == 0xFF252B38.toInt()
        }

        assertNotNull(benchPressStartDark)
        assertEquals(2, benchPressStartDark!!.alternatives.size)
        assertEquals(
            "$MIRROR_DEMO_BASE_URL/bench-press/start.webp",
            benchPressStartDark.alternatives[1].url
        )
        assertEquals(0xFF252B38.toInt(), benchPressStartDark.alternatives[0].targetColor)
        assertTrue(benchPressStartDark.exerciseNames.contains("Supino reto"))
    }

    @Test
    fun queueIncludesStartAndEndFramesForBothThemes() {
        val exercise = ExerciseSpec(
            name = "Puxada frontal",
            muscle = "Costas",
            equipment = "Polia",
            demoId = "bench-press"
        )

        val queue = buildExerciseMediaPrefetchQueue(listOf(exercise))
        val urls = queue.flatMap { it.alternatives }.map { it.url }.toSet()

        // The canonical exercise catalog wins over stale per-plan media IDs.
        assertTrue(urls.contains("$PRIMARY_DEMO_BASE_URL/lat-pulldown/start.webp"))
        assertTrue(urls.contains("$PRIMARY_DEMO_BASE_URL/lat-pulldown/end.webp"))
        assertTrue(urls.contains("$MIRROR_DEMO_BASE_URL/lat-pulldown/start.webp"))
        assertTrue(urls.contains("$MIRROR_DEMO_BASE_URL/lat-pulldown/end.webp"))
        assertTrue(queue.any { task -> task.alternatives.any { it.targetColor == 0xFFEEF1F6.toInt() } })
    }

    @Test
    fun isometricExerciseStillRequestsAnAnimatedMovementCycle() {
        val exercise = ExerciseSpec(
            name = "Prancha",
            muscle = "Core",
            equipment = "Peso corporal",
            demoId = "plank"
        )

        val queue = buildExerciseMediaPrefetchQueue(listOf(exercise))
        val urls = queue.flatMap { it.alternatives }.map { it.url }

        assertTrue(urls.contains("$PRIMARY_DEMO_BASE_URL/plank/start.webp"))
        assertTrue(urls.contains("$PRIMARY_DEMO_BASE_URL/plank/end.webp"))
        assertTrue(urls.none { it.contains("/plank/hold.webp") })
    }

    @Test
    fun isometricPrimaryFramesAlternateInsteadOfUsingAStaticHold() {
        assertEquals("start", demoFrameName(showEnd = false))
        assertEquals("end", demoFrameName(showEnd = true))
    }

    @Test
    fun duplicateExercisesDoNotCreateDuplicateCacheJobs() {
        val exercise = ExerciseSpec(
            name = "Supino reto",
            muscle = "Peitoral",
            equipment = "Barra",
            demoId = "bench-press"
        )

        val single = buildExerciseMediaPrefetchQueue(listOf(exercise))
        val duplicated = buildExerciseMediaPrefetchQueue(listOf(exercise, exercise))

        assertEquals(single.map { it.alternatives.first().diskCacheKey }, duplicated.map { it.alternatives.first().diskCacheKey })
    }

    @Test
    fun unknownExerciseNameDoesNotBorrowAnotherMovementAnimation() {
        val exercise = ExerciseSpec(
            name = "Movimento personalizado",
            muscle = "Quadríceps e glúteos",
            equipment = "Peso corporal"
        )

        val ids = demoCandidateIds(exercise)

        assertTrue(ids.isEmpty())
    }

    @Test
    fun gifUrlIsAddedToTheQueueWithItsUiCacheKey() {
        val gifUrl = "https://media.example.test/exercise.gif"
        // User-created exercises keep their own explicit GIF URL. Built-in
        // exercises intentionally use the canonical media attached to the catalog.
        val exercise = ExerciseSpec(
            name = "Supino personalizado de teste",
            muscle = "Peitoral",
            equipment = "Barra",
            demoGifUrl = gifUrl
        )

        val gifTask = buildExerciseMediaPrefetchQueue(listOf(exercise)).firstOrNull {
            it.alternatives.firstOrNull()?.url == gifUrl
        }

        assertNotNull(gifTask)
        assertEquals("lonelyfit-exercise-gif:$gifUrl", gifTask!!.alternatives.single().diskCacheKey)
    }
}
