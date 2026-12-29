package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileConsistencyTest {
    private fun profile(
        goal: String = FitnessGoals.HYPERTROPHY,
        days: Int = 3,
        minutes: Int = 60,
        experience: String = "Intermediário",
        sex: String = "Masculino",
        place: String = "Academia",
        restrictions: List<String> = emptyList()
    ) = FitnessProfile(goal, 30, minutes, days, experience, place, restrictions, trainingProfile = sex)

    @Test
    fun noRestrictionLeavesADayEmpty() {
        val options = listOf("Joelhos", "Lombar", "Ombros", "Punhos", "Sem impacto")
        for (mask in 0 until 32) for (days in 2..6) for (place in listOf("Academia", "Em casa")) {
            for (sex in listOf("Masculino", "Feminino")) {
                val chosen = options.filterIndexed { i, _ -> mask and (1 shl i) != 0 }
                val plans = SmartWorkoutGenerator.generate(profile(days = days, sex = sex, place = place, restrictions = chosen), 1L)
                assertTrue("$sex $days $place $chosen", plans.all { it.exercises.isNotEmpty() })
                assertTrue(plans.flatMap { it.exercises }.all { PersonalizedWorkoutGenerator.allowedByRestrictions(it, chosen) || it.muscle.contains("Mobilidade") })
            }
        }
    }

    @Test
    fun wristRestrictionRemovesBenchDips() {
        val plans = SmartWorkoutGenerator.generate(profile(restrictions = listOf("Punhos")), 1L)
        assertFalse(plans.flatMap { it.exercises }.any { it.name == "Mergulho no banco" })
    }

    @Test
    fun beginnerStrengthAvoidsHeavyPrescription() {
        val exercises = SmartWorkoutGenerator.generate(profile(FitnessGoals.STRENGTH, experience = "Iniciante"), 1L).flatMap { it.exercises }
        assertTrue(exercises.none { it.reps == "3–6" })
        assertTrue(exercises.all { it.sets <= 3 })
    }

    @Test
    fun sessionsRespectTheAvailableTime() {
        for (goal in FitnessGoals.all) for (minutes in listOf(45, 60, 75, 90)) for (days in 2..6) {
            for (sex in listOf("Masculino", "Feminino")) for (experience in listOf("Iniciante", "Intermediário", "Avançado")) {
                SmartWorkoutGenerator.generate(profile(goal, days, minutes, experience, sex), 1L).forEach {
                    val estimate = SmartWorkoutGenerator.estimatedMinutes(it.exercises)
                    assertTrue("$goal $minutes $days $sex $experience ${it.name}: $estimate", estimate <= minutes)
                }
            }
        }
    }

    @Test
    fun femaleProfileGetsPromisedAccessoriesAndWholeBody() {
        for (goal in FitnessGoals.all) for (days in 2..6) {
            val plans = SmartWorkoutGenerator.generate(profile(goal, days, sex = "Feminino"), 1L)
            val names = plans.flatMap { it.exercises }.map { it.name }
            assertTrue("$goal $days cardio", "Bicicleta ergométrica" in names)
            assertTrue("$goal $days core", names.any { it in setOf("Abdominal crunch", "Bird dog", "Superman") })
            plans.filter { it.name.startsWith("Pernas") }.forEach { plan ->
                assertTrue("$goal $days hip", plan.exercises.any { it.name == "Elevação pélvica" })
            }
        }
        val twoDays = SmartWorkoutGenerator.generate(profile(days = 2, sex = "Feminino"), 1L)
        assertEquals(setOf("Peito", "Costas", "Ombros", "Pernas"),
            SmartWorkoutGenerator.weeklyPrimaryExposure(twoDays).filterValues { it > 0 }.keys)
    }
}
