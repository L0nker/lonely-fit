package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingSplitsTest {
    @Test
    fun everyChosenSplitBuildsAValidWeek() {
        val restrictionSets = listOf(emptyList(), listOf("Joelhos"), listOf("Ombros", "Punhos"), listOf("Lombar", "Sem impacto"))
        var over = 0
        for (option in TrainingSplits.all.drop(1)) for (days in option.days)
            for (goal in listOf(FitnessGoals.HYPERTROPHY, FitnessGoals.STRENGTH, FitnessGoals.FAT_LOSS))
                for (minutes in listOf(45, 60, 90)) for (place in listOf("Academia", "Em casa"))
                    for (restrictions in restrictionSets) for (gender in listOf("Masculino", "Feminino")) {
                        val profile = FitnessProfile(goal, 30, minutes, days, "Intermediário", place,
                            restrictions = restrictions, trainingProfile = gender, split = option.name)
                        val plans = SmartWorkoutGenerator.generate(profile, 1L)
                        assertEquals(days, plans.size)
                        plans.forEach { plan ->
                            val label = "${option.name} $days $goal $minutes $place $restrictions $gender ${plan.name}"
                            assertEquals(label, option.name, plan.split)
                            assertTrue(label, plan.exercises.isNotEmpty())
                            assertEquals(label, plan.exercises.size, plan.exercises.map { it.name }.distinct().size)
                            assertTrue(label, plan.exercises.all { PersonalizedWorkoutGenerator.allowedByRestrictions(it, restrictions) })
                            if (SmartWorkoutGenerator.estimatedMinutes(plan.exercises) > minutes + 5) {
                                over++
                                println("$label ${SmartWorkoutGenerator.estimatedMinutes(plan.exercises)}")
                            }
                        }
                    }
        assertEquals("sessões acima do tempo", 0, over)
    }

    @Test
    fun splitThatDoesNotFitTheDaysFallsBackToAutomatic() {
        assertEquals(TrainingSplits.AUTO, TrainingSplits.resolve(TrainingSplits.FULL_BODY, 5))
        assertEquals(TrainingSplits.ABC, TrainingSplits.resolve(TrainingSplits.ABC, 6))
    }
}
