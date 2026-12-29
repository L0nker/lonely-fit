package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeAndLevelTest {
    private val base = FitnessProfile(FitnessGoals.HYPERTROPHY, 30, 60, 5, "Intermediário", "Academia")

    @Test
    fun longSessionsUseMostOfTheInformedTime() {
        for (option in TrainingSplits.all) for (days in option.days) for (minutes in listOf(75, 90)) {
            val plans = SmartWorkoutGenerator.generate(
                base.copy(daysPerWeek = days, maxDurationMinutes = minutes, split = option.name), 1L
            )
            val average = plans.map { SmartWorkoutGenerator.estimatedMinutes(it.exercises) }.average()
            assertTrue("${option.name} $days $minutes: $average", average >= minutes * 0.75 && average <= minutes)
        }
    }

    @Test
    fun beginnersDoNotGetDemandingLifts() {
        val demanding = setOf("Agachamento livre", "Barra fixa", "Remada curvada", "Good morning", "Levantamento terra")
        for (option in TrainingSplits.all) for (days in option.days) for (minutes in listOf(45, 90)) {
            val plans = SmartWorkoutGenerator.generate(
                base.copy(experience = "Iniciante", daysPerWeek = days, maxDurationMinutes = minutes, split = option.name), 1L
            )
            val found = plans.flatMap { it.exercises }.map { it.name }.filter { it in demanding }
            assertTrue("${option.name} $days $minutes: $found", found.isEmpty())
        }
    }

    @Test
    fun warnsOnlyWhenBackToBackDaysRepeatMuscles() {
        val fullBody = base.copy(daysPerWeek = 3, split = TrainingSplits.FULL_BODY)
        val together = fullBody.copy(fixedRestDays = listOf("Quinta", "Sexta", "Sábado", "Domingo"))
        val apart = fullBody.copy(fixedRestDays = listOf("Terça", "Quinta", "Sábado", "Domingo"))
        assertEquals(2, TrainingSplits.backToBackWarnings(together).size)
        assertTrue(TrainingSplits.backToBackWarnings(apart).isEmpty())
    }
}
