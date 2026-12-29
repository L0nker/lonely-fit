package com.lonelyfit.app

import com.lonelyfit.app.data.ExerciseSpec
import com.lonelyfit.app.data.WorkoutCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseVideoFallbackCatalogTest {
    @Test
    fun everyBuiltInExerciseHasAnExactNameFallbackProfile() {
        val missing = WorkoutCatalog.exerciseBank
            .filter { ExerciseVideoFallback.searchProfile(it) == null }
            .map { it.name }
        assertTrue("Exercícios sem perfil de busca de mídia: $missing", missing.isEmpty())
    }

    @Test
    fun fallbackProfilesUseExactExerciseNamesRatherThanMuscleGroup() {
        val neutralPulldown = ExerciseSpec("Puxada neutra", "Costas", "Polia")
        val unrelatedBackExercise = ExerciseSpec("Puxada pronada", "Costas", "Polia")

        assertNotNull(ExerciseVideoFallback.searchProfile(neutralPulldown))
        assertNull(ExerciseVideoFallback.searchProfile(unrelatedBackExercise))
    }

    @Test
    fun staleMediaOverridesFromOlderPlansAreIgnoredForBuiltInExercises() {
        val oldNeutralPulldown = ExerciseSpec(
            name = "Puxada neutra",
            muscle = "Costas",
            equipment = "Polia",
            demoId = "lat-pulldown",
            demoGifUrl = "https://cdn.example/wide-grip-pulldown.gif"
        )

        assertTrue(demoCandidateIds(oldNeutralPulldown).isEmpty())
        assertNull(exactDemoGifUrl(oldNeutralPulldown))
    }

    @Test
    fun equipmentVariantsDoNotReuseTheSameFallbackVideoUrl() {
        val standard = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Desenvolvimento", "Ombros", "Halteres")
        )!!
        val bottles = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Desenvolvimento com garrafas", "Ombros", "Garrafas")
        )!!
        val male = "https://cdn.example/shoulder-press-male.mp4"
        val female = "https://cdn.example/shoulder-press-female.mp4"

        assertEquals(listOf(male), ExerciseVideoFallback.orderedVideoUrls(standard, male, female))
        assertEquals(listOf(female), ExerciseVideoFallback.orderedVideoUrls(bottles, male, female))
    }

    @Test
    fun commonNameNormalizationPreservesCorrectLookup() {
        val shoulderPress = ExerciseSpec("Desenvolvimento com garrafas", "Ombros", "Garrafas")
        val calfRaise = ExerciseSpec("Elevação de panturrilha", "Panturrilhas", "Peso corporal")

        assertNotNull(ExerciseVideoFallback.searchProfile(shoulderPress))
        assertNotNull(ExerciseVideoFallback.searchProfile(calfRaise))
    }
    @Test
    fun staticVideoCatalogueResolvesCableCrossoverByItsExactCanonicalName() {
        val exercise = ExerciseSpec("Crossover", "Peitoral", "Polia")
        val profile = ExerciseVideoFallback.searchProfile(exercise)!!
        val url = "https://pub-585d42eb1aa64a67aedf483ec328d3fe.r2.dev/exercise-videos/male/cable-standing-fly-crossover-fly.mp4"
        val records = listOf(
            ExerciseVideoCatalogEntry("Cable Standing Fly", listOf("crossover fly"), url, "")
        )

        val result = ExerciseVideoFallback.matchCatalogEntries(records, profile)

        assertNotNull(result)
        assertEquals("Cable Standing Fly", result!!.exerciseName)
        assertEquals(url, result.videoUrl)
    }

    @Test
    fun kickbackDoesNotAcceptAnOverheadTricepsExtensionAsItsFallback() {
        val exercise = ExerciseSpec("Tríceps coice", "Tríceps", "Halteres")
        val profile = ExerciseVideoFallback.searchProfile(exercise)!!
        val url = "https://pub-585d42eb1aa64a67aedf483ec328d3fe.r2.dev/exercise-videos/male/dumbbell-seated-triceps-extension.mp4"
        val records = listOf(
            ExerciseVideoCatalogEntry(
                "Dumbbell Seated Triceps Extension",
                listOf("overhead dumbbell triceps extension"),
                url,
                ""
            )
        )

        assertNull(ExerciseVideoFallback.matchCatalogEntries(records, profile))
    }

    @Test
    fun sourceCatalogueAcceptsAnExactKickbackAndChestSupportedMachineRow() {
        val kickbackProfile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Tríceps coice", "Tríceps", "Halteres")
        )!!
        val rowProfile = ExerciseVideoFallback.searchProfile(
            ExerciseSpec("Remada articulada com apoio", "Costas", "Máquina")
        )!!
        val kickbackUrl = "https://pub-585d42eb1aa64a67aedf483ec328d3fe.r2.dev/exercise-videos/male/dumbbell-kickback.mp4"
        val rowUrl = "https://pub-585d42eb1aa64a67aedf483ec328d3fe.r2.dev/exercise-videos/male/lever-high-row.mp4"
        val records = listOf(
            ExerciseVideoCatalogEntry("Dumbbell Kickback", listOf("dumbbell triceps kickback"), kickbackUrl, ""),
            ExerciseVideoCatalogEntry("Lever High Row", listOf("high row machine", "machine high row"), rowUrl, "")
        )

        assertEquals("Dumbbell Kickback", ExerciseVideoFallback.matchCatalogEntries(records, kickbackProfile)?.exerciseName)
        assertEquals("Lever High Row", ExerciseVideoFallback.matchCatalogEntries(records, rowProfile)?.exerciseName)
    }

    @Test
    fun missingPrimaryExerciseFramesAreMappedToTheExactIllustrations() {
        val crucifixo = ExerciseSpec("Crucifixo", "Peitoral", "Halteres")
        val supportedRow = ExerciseSpec("Remada articulada com apoio", "Costas", "Máquina")

        assertEquals(listOf("dumbbell-fly"), demoCandidateIds(crucifixo))
        assertEquals(listOf("machine-row"), demoCandidateIds(supportedRow))
    }

}
