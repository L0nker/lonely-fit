package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartWorkoutGeneratorTest {
    private fun profile(
        days: Int,
        place: String = "Academia",
        goal: String = FitnessGoals.HYPERTROPHY,
        experience: String = "Intermediário",
        rotation: Int = 0
    ) = FitnessProfile(
        goal = goal,
        age = 30,
        maxDurationMinutes = 60,
        daysPerWeek = days,
        experience = experience,
        trainingPlace = place,
        rotationWeek = rotation
    )

    @Test
    fun everyFrequencyCreatesTheRequestedNumberOfSessionsAndMaintainsRecoveryAcrossTheCycle() {
        for (days in 2..6) {
            for (rotation in 0..5) {
                val plans = SmartWorkoutGenerator.generate(profile(days, rotation = rotation), 10_000L + days * 10L + rotation)
                assertEquals("$days days / rotation $rotation", days, plans.size)
                assertTrue("Recovery overlap in $days days / rotation $rotation", SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
                assertTrue("A session should offer at least five compatible movements", plans.all { it.exercises.size >= 5 })
            }
        }
    }

    @Test
    fun maleTwoDayRoutineCombinesPullWithLegsThenPushWithoutOverlap() {
        val plans = SmartWorkoutGenerator.generate(profile(2), 21L)
        assertEquals("Costas, bíceps e pernas", plans.first().name)
        assertEquals("Peito, ombros e tríceps", plans.last().name)
        assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
        assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(profile(2), plans))
    }

    @Test
    fun threeDayRotationChangesTheCombinationOrderWithoutCreatingAdjacentOverlap() {
        val first = SmartWorkoutGenerator.generate(profile(3, rotation = 0), 30L)
        val second = SmartWorkoutGenerator.generate(profile(3, rotation = 1), 31L)
        assertFalse(first.map { it.name } == second.map { it.name })
        assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(first))
        assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(second))
    }


    @Test
    fun maleWeeklyExposureIsBalancedForEveryFrequencyAndRotation() {
        for (days in 2..6) {
            for (place in listOf("Academia", "Em casa")) {
                for (rotation in 0..2) {
                    val p = profile(days, place = place, rotation = rotation)
                    val plans = SmartWorkoutGenerator.generate(p, 34_000L + days * 100L + rotation)
                    val counts = SmartWorkoutGenerator.weeklyPrimaryExposure(plans)
                    val chest = counts.getValue("Peito")
                    val back = counts.getValue("Costas")
                    val shoulders = counts.getValue("Ombros")
                    val legs = counts.getValue("Pernas")

                    assertTrue("$days days / $place / rotation $rotation: $counts", counts.values.all { it <= 2 })
                    assertTrue("Legs must not exceed chest: $days/$place/$rotation $counts", legs <= chest)
                    assertTrue("Legs must not exceed back: $days/$place/$rotation $counts", legs <= back)
                    if (days >= 3) {
                        assertTrue("Chest missing: $days/$place/$rotation $counts", chest >= 1)
                        assertTrue("Back missing: $days/$place/$rotation $counts", back >= 1)
                        assertTrue("Shoulders missing: $days/$place/$rotation $counts", shoulders >= 1)
                        assertTrue("Legs missing: $days/$place/$rotation $counts", legs >= 1)
                    }
                    if (days in 4..5) assertEquals("Legs must be once: $days/$place/$rotation", 1, legs)
                    if (days == 6 && legs == 2) {
                        assertEquals("Chest must also be twice: $place/$rotation", 2, chest)
                        assertEquals("Back must also be twice: $place/$rotation", 2, back)
                    }
                    assertTrue("Recovery overlap: $days/$place/$rotation", SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
                    assertTrue("Exposure validator: $days/$place/$rotation $counts", SmartWorkoutGenerator.hasValidWeeklyExposure(p, plans))
                }
            }
        }
    }

    @Test
    fun maleFourDayBlueprintHasAllFourBalancedGroupsForEveryRotation() {
        for (rotation in 0..2) {
            val p = profile(4, rotation = rotation)
            val plans = SmartWorkoutGenerator.generate(p, 35L + rotation)
            assertEquals(
                listOf("Peito e tríceps", "Costas e bíceps", "Ombros", "Pernas"),
                plans.map { it.name }
            )
            assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
            assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(p, plans))
            assertEquals(1, SmartWorkoutGenerator.weeklyPrimaryExposure(plans).getValue("Pernas"))
        }
    }

    @Test
    fun maleFiveDayRotationsKeepAllGroupsBalancedWithoutRepeatingLegs() {
        val expected = listOf(
            mapOf("Peito" to 1, "Costas" to 2, "Ombros" to 1, "Pernas" to 1),
            mapOf("Peito" to 2, "Costas" to 1, "Ombros" to 1, "Pernas" to 1),
            mapOf("Peito" to 1, "Costas" to 1, "Ombros" to 2, "Pernas" to 1)
        )
        for (rotation in 0..2) {
            val p = profile(5, rotation = rotation)
            val plans = SmartWorkoutGenerator.generate(p, 37L + rotation)
            val counts = SmartWorkoutGenerator.weeklyPrimaryExposure(plans)
            assertEquals(5, plans.size)
            assertEquals("rotation $rotation: $counts", expected[rotation], counts)
            assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
            assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(p, plans))
        }
    }

    @Test
    fun maleFiveDayExtraChestRotationKeepsTheBaseShoulderDayWithPosteriorDeltOnly() {
        val p = profile(5, rotation = 1)
        val plans = SmartWorkoutGenerator.generate(p, 49L)
        val shoulderDay = plans.single { it.name == "Ombros · deltoide posterior" }
        assertEquals(5, plans.size)
        assertTrue(shoulderDay.exercises.size >= 5)
        assertTrue(WorkoutMuscleGroups.labels(shoulderDay.exercises).contains("Ombros"))
        assertFalse(WorkoutMuscleGroups.labels(shoulderDay.exercises).contains("Tríceps"))
        assertEquals(mapOf("Peito" to 2, "Costas" to 1, "Ombros" to 1, "Pernas" to 1), SmartWorkoutGenerator.weeklyPrimaryExposure(plans))
        assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
        assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(p, plans))
    }

    @Test
    fun maleSixDayBlueprintBalancesTwoLegExposuresWithTwoChestAndBackExposures() {
        for (rotation in 0..2) {
            val p = profile(6, rotation = rotation)
            val plans = SmartWorkoutGenerator.generate(p, 38L + rotation)
            val counts = SmartWorkoutGenerator.weeklyPrimaryExposure(plans)
            assertEquals(
                listOf("Costas e bíceps", "Pernas", "Peito e tríceps", "Costas e bíceps", "Pernas", "Ombros"),
                plans.map { it.name }
            )
            assertEquals(2, counts.getValue("Pernas"))
            assertEquals(2, counts.getValue("Peito"))
            assertEquals(2, counts.getValue("Costas"))
            assertTrue(counts.getValue("Ombros") >= 1)
            assertTrue(counts.values.all { it <= 2 })
            assertTrue(plans.all { WorkoutMuscleGroups.primaryLabels(it.exercises).size <= 3 })
            assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
            assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(p, plans))
        }
    }

    @Test
    fun maleFiveDayShoulderRotationUsesPosteriorDeltSessionWithoutAddingTricepsFatigue() {
        val p = profile(5, rotation = 2)
        val plans = SmartWorkoutGenerator.generate(p, 51L)
        val posteriorShoulders = plans.last()
        assertEquals("Ombros · deltoide posterior", posteriorShoulders.name)
        assertTrue(posteriorShoulders.exercises.size >= 5)
        assertTrue(WorkoutMuscleGroups.labels(posteriorShoulders.exercises).contains("Ombros"))
        assertFalse(WorkoutMuscleGroups.labels(posteriorShoulders.exercises).contains("Tríceps"))
        assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
    }

    @Test
    fun femaleFourToSixDayProfilesKeepAtLeastTwoLowerBodyExposures() {
        for (days in 4..6) {
            for (place in listOf("Academia", "Em casa")) {
                for (rotation in 0..2) {
                    val p = profile(days, place = place, rotation = rotation).copy(trainingProfile = "Feminino")
                    val plans = SmartWorkoutGenerator.generate(p, 45L + days * 100L + rotation)
                    val counts = SmartWorkoutGenerator.weeklyPrimaryExposure(plans)
                    assertTrue("$days days / $place / rotation $rotation: $counts", counts.getValue("Pernas") >= 2)
                    assertTrue("$days days / $place / rotation $rotation: $counts", counts.getValue("Pernas") <= 2)
                    assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(plans))
                    assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(p, plans))
                }
            }
        }
    }

    @Test
    fun smartGeneratorIsDeterministicForTheSameProfileAndCycle() {
        val p = profile(5, rotation = 2)
        val first = SmartWorkoutGenerator.generate(p, 8_888L)
        val second = SmartWorkoutGenerator.generate(p, 8_888L)
        assertEquals(first, second)
    }

    @Test
    fun smartGeneratorRemainsDeterministicWithTheSameWorkoutHistory() {
        val p = profile(5, rotation = 2)
        val history = listOf(
            WorkoutLog(
                id = "fixed-history",
                planName = "Costas e bíceps",
                startedAt = 1_750_000_000_000L,
                durationMinutes = 48,
                exercises = listOf(
                    ExerciseRecord("Puxada frontal", listOf(SetRecord(30.0, 10, true), SetRecord(30.0, 8, true))),
                    ExerciseRecord("Rosca direta", listOf(SetRecord(10.0, 12, true), SetRecord(10.0, 10, false)))
                )
            )
        )
        val first = SmartWorkoutGenerator.generate(p, 9_999L, history)
        val second = SmartWorkoutGenerator.generate(p, 9_999L, history)
        assertEquals(first, second)
    }

    @Test
    fun lastSessionPerformanceAddsIndividualTechniqueGuidance() {
        val pullNames = listOf(
            "Puxada frontal", "Puxada neutra", "Remada baixa", "Remada unilateral",
            "Remada articulada com apoio", "Barra fixa", "Rosca direta", "Rosca martelo", "Face pull"
        )
        val recent = WorkoutLog(
            id = "incomplete-pull-session",
            planName = "Costas e bíceps",
            startedAt = System.currentTimeMillis(),
            durationMinutes = 45,
            exercises = pullNames.map { name ->
                ExerciseRecord(name, listOf(SetRecord(20.0, 8, true), SetRecord(20.0, 6, false)))
            }
        )
        val plan = SmartWorkoutGenerator.generate(profile(3), 41L, listOf(recent)).first()
        assertTrue(plan.exercises.isNotEmpty())
        assertTrue(plan.exercises.all { it.tip.contains("Na última sessão", ignoreCase = true) })
    }

    @Test
    fun fatigueMapIncludesStrongSynergistsRatherThanOnlyDisplayedPrimaryMuscle() {
        val bench = WorkoutCatalog.exerciseBank.first { it.name == "Supino reto" }
        val row = WorkoutCatalog.exerciseBank.first { it.name == "Remada baixa" }
        val legHinge = WorkoutCatalog.exerciseBank.first { it.name == "Stiff" }
        val reverseFly = WorkoutCatalog.exerciseBank.first { it.name == "Crucifixo inverso com garrafas" }
        assertTrue(WorkoutMuscleGroups.fatigueUnits(bench).containsAll(setOf("CHEST", "FRONT_DELTS", "TRICEPS")))
        assertTrue(WorkoutMuscleGroups.fatigueUnits(row).containsAll(setOf("BACK", "BICEPS")))
        assertTrue(WorkoutMuscleGroups.fatigueUnits(legHinge).containsAll(setOf("HAMSTRINGS", "GLUTES", "LOWER_BACK", "CORE")))
        assertTrue(WorkoutMuscleGroups.fatigueUnits(reverseFly).containsAll(setOf("REAR_DELTS", "UPPER_BACK")))
        assertFalse(WorkoutMuscleGroups.fatigueUnits(reverseFly).contains("CHEST"))
        assertTrue(WorkoutMuscleGroups.labels(listOf(reverseFly)).contains("Ombros"))
    }

    @Test
    fun individualExerciseSelectionAdaptsToGymAndHomeEquipment() {
        val gym = SmartWorkoutGenerator.generate(profile(3, place = "Academia"), 40L)
        val home = SmartWorkoutGenerator.generate(profile(3, place = "Em casa"), 40L)
        assertTrue(gym.flattenExerciseNames().any { it == "Puxada frontal" || it == "Remada baixa" })
        assertTrue(home.flattenExerciseNames().any { it.contains("mochila", ignoreCase = true) || it.contains("garrafas", ignoreCase = true) })
        assertTrue(home.flatMap { it.exercises }.none { it.equipment.equals("Polia", true) || it.equipment.equals("Máquina", true) })
        for (rotation in 0..2) {
            val variedHome = SmartWorkoutGenerator.generate(profile(5, place = "Em casa", rotation = rotation), 42L + rotation)
            assertEquals(5, variedHome.size)
            assertTrue(variedHome.all { it.exercises.size >= 5 })
            assertTrue(variedHome.flatMap { it.exercises }.none { it.equipment.equals("Polia", true) || it.equipment.equals("Máquina", true) })
            assertTrue(SmartWorkoutGenerator.hasSafeRecoveryBetween(variedHome))
            assertTrue(SmartWorkoutGenerator.hasValidWeeklyExposure(profile(5, place = "Em casa", rotation = rotation), variedHome))
        }
    }

    @Test
    fun recentWorkoutHistoryPenalizesRepeatedMovementsAndEncouragesAlternatives() {
        val baseProfile = profile(3)
        val withoutHistory = SmartWorkoutGenerator.generate(baseProfile, 50L).first().exercises.map { it.name }.toSet()
        val recent = WorkoutLog(
            id = "history-1",
            planName = "Costas e bíceps",
            startedAt = System.currentTimeMillis(),
            durationMinutes = 50,
            exercises = withoutHistory.map { name ->
                ExerciseRecord(name, listOf(SetRecord(20.0, 10, true), SetRecord(20.0, 10, true)))
            }
        )
        val withHistory = SmartWorkoutGenerator.generate(baseProfile, 50L, listOf(recent)).first().exercises.map { it.name }.toSet()
        assertTrue("Recent history should encourage at least one different movement", withHistory.any { it !in withoutHistory } || withHistory.size < withoutHistory.size)
    }

    @Test
    fun restrictionsAreAppliedBeforeExerciseSelection() {
        val restricted = SmartWorkoutGenerator.generate(
            profile(3).copy(restrictions = listOf("Joelhos")),
            60L
        )
        val forbidden = listOf("agachamento", "leg press", "extensora", "flexora", "afundo", "avanço", "panturrilha", "burpee", "polichinelo", "bicicleta", "marcha estacionária")
        assertTrue(restricted.flatMap { it.exercises }.none { exercise ->
            forbidden.any { exercise.name.contains(it, ignoreCase = true) }
        })
    }

    @Test
    fun strengthAndHypertrophyProfilesReceiveDifferentSetAndRepPrescriptions() {
        val strength = SmartWorkoutGenerator.generate(profile(3, goal = FitnessGoals.STRENGTH), 70L)
        val hypertrophy = SmartWorkoutGenerator.generate(profile(3, goal = FitnessGoals.HYPERTROPHY), 70L)
        assertTrue(strength.flatMap { it.exercises }.any { it.reps == "3–6" })
        assertTrue(hypertrophy.flatMap { it.exercises }.any { it.reps == "6–10" })
    }

    private fun List<WorkoutPlan>.flattenExerciseNames(): List<String> = flatMap { it.exercises.map(ExerciseSpec::name) }
}
