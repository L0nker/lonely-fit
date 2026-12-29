package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalizedMuscleSplitTest {
    private fun profile(days: Int, goal: String = FitnessGoals.HYPERTROPHY) = FitnessProfile(
        goal = goal,
        age = 30,
        maxDurationMinutes = 45,
        daysPerWeek = days,
        experience = "Intermediário",
        trainingPlace = "Academia"
    )

    @Test
    fun threeDayRoutineUsesOnlyTheRequestedPushPullLegsGroups() {
        val plans = PersonalizedWorkoutGenerator.generate(profile(3), 10L)
        assertEquals(
            listOf("Costas e bíceps", "Pernas", "Peito, ombros e tríceps"),
            plans.map { it.name }
        )
        assertEquals(listOf("Costas", "Bíceps"), WorkoutMuscleGroups.primaryLabels(plans[0].exercises))
        assertEquals(listOf("Pernas"), WorkoutMuscleGroups.primaryLabels(plans[1].exercises))
        assertEquals(listOf("Peito", "Ombros", "Tríceps"), WorkoutMuscleGroups.primaryLabels(plans[2].exercises))
    }

    @Test
    fun sixDayRoutineRepeatsEachMainGroupAtMostOnceAndNeverOnAdjacentDays() {
        val plans = PersonalizedWorkoutGenerator.generate(profile(6), 11L)
        assertEquals(
            listOf(
                "Costas e bíceps", "Pernas", "Peito, ombros e tríceps",
                "Costas e bíceps", "Pernas", "Peito, ombros e tríceps"
            ),
            plans.map { it.name }
        )
        assertSafeWeeklySplit(plans)
    }

    @Test
    fun twoDayRoutineHasAtMostThreeMainGroupsPerSession() {
        val plans = PersonalizedWorkoutGenerator.generate(profile(2), 12L)
        assertEquals(listOf("Costas, bíceps e pernas", "Peito, ombros e tríceps"), plans.map { it.name })
        assertEquals(listOf("Costas", "Bíceps", "Pernas"), WorkoutMuscleGroups.primaryLabels(plans[0].exercises))
        assertEquals(3, WorkoutMuscleGroups.primaryLabels(plans[1].exercises).size)
        assertSafeWeeklySplit(plans)
    }

    @Test
    fun fourAndFiveDayRoutinesUseOnlyNamedMuscleGroupsAndRespectRecovery() {
        val four = PersonalizedWorkoutGenerator.generate(profile(4), 13L)
        assertEquals(
            listOf("Costas e bíceps", "Pernas", "Costas e bíceps", "Peito, ombros e tríceps"),
            four.map { it.name }
        )
        assertSafeWeeklySplit(four)

        val five = PersonalizedWorkoutGenerator.generate(profile(5), 14L)
        assertEquals(
            listOf("Costas e bíceps", "Pernas", "Peito, ombros e tríceps", "Costas e bíceps", "Pernas"),
            five.map { it.name }
        )
        assertSafeWeeklySplit(five)
    }


    @Test
    fun fourAndFiveDayFocusRotatesSoEveryMainFamilyGetsEqualExposureAcrossThreeWeeks() {
        listOf(4, 5).forEach { days ->
            val weeks = (0..2).map { week -> PersonalizedWorkoutGenerator.weeklyFocusOrder(days, week) }
            weeks.forEachIndexed { index, order ->
                assertEquals(days, order.size)
                assertTrue("A primeira e a última sessão repetem o foco: $order", order.first() != order.last())
                order.zipWithNext().forEach { (first, second) -> assertTrue(first != second) }
                val nextWeek = weeks[(index + 1) % weeks.size]
                assertTrue("A transição entre semanas repete o foco: ${order.last()} -> ${nextWeek.first()}", order.last() != nextWeek.first())
            }
            val totals = weeks.flatten().groupingBy { it }.eachCount()
            assertEquals(mapOf("PULL" to days, "LEGS" to days, "PUSH" to days), totals)
        }
    }

    @Test
    fun everyRoutineStartsAndEndsWithDifferentFocusFamilies() {
        (2..6).forEach { days ->
            val order = PersonalizedWorkoutGenerator.weeklyFocusOrder(days)
            assertEquals(days, order.size)
            assertTrue("A rotina de $days dias começa e termina com o mesmo foco: $order", order.first() != order.last())
            order.zipWithNext().forEach { (first, second) -> assertTrue(first != second) }
        }
    }


    @Test
    fun everyTrainingProfileAndRotationAvoidsRepeatingPrimaryMusclesAcrossConsecutiveSessionsAndWeekBoundaries() {
        listOf("Masculino", "Feminino").forEach { trainingProfile ->
            (2..6).forEach { days ->
                val weeks = (0..2).map { rotation ->
                    PersonalizedWorkoutGenerator.generate(
                        profile(days).copy(trainingProfile = trainingProfile, rotationWeek = rotation),
                        300L + days * 10L + rotation
                    )
                }
                weeks.forEachIndexed { weekIndex, plans ->
                    plans.zipWithNext().forEach { (first, second) ->
                        val firstGroups = WorkoutMuscleGroups.primaryLabels(first.exercises).toSet()
                        val secondGroups = WorkoutMuscleGroups.primaryLabels(second.exercises).toSet()
                        assertTrue(
                            "$trainingProfile/$days dias: ${first.name} -> ${second.name} repetiu ${firstGroups.intersect(secondGroups)}",
                            firstGroups.intersect(secondGroups).isEmpty()
                        )
                    }
                    val nextWeek = weeks[(weekIndex + 1) % weeks.size]
                    val lastGroups = WorkoutMuscleGroups.primaryLabels(plans.last().exercises).toSet()
                    val nextGroups = WorkoutMuscleGroups.primaryLabels(nextWeek.first().exercises).toSet()
                    assertTrue(
                        "$trainingProfile/$days dias: transição de semana repetiu ${lastGroups.intersect(nextGroups)}",
                        lastGroups.intersect(nextGroups).isEmpty()
                    )
                }
            }
        }
    }

    @Test
    fun femaleTrainingProfileAddsLowerBodyAndGluteEmphasisForGymAndHome() {
        val femaleGym = PersonalizedWorkoutGenerator.generate(profile(3).copy(trainingProfile = "Feminino"), 31L)
        val legDayGym = femaleGym.first { it.name == "Pernas e glúteos" }
        assertTrue(legDayGym.exercises.any { it.name == "Abdução de quadril" })
        assertTrue(legDayGym.exercises.count { it.muscle.contains("Glúteos", ignoreCase = true) } >= 2)

        val femaleHome = PersonalizedWorkoutGenerator.generate(
            profile(3).copy(trainingProfile = "Feminino", trainingPlace = "Em casa"), 32L
        )
        val legDayHome = femaleHome.first { it.name == "Pernas e glúteos" }
        assertTrue(legDayHome.exercises.any { it.name == "Abdução de quadril com miniband" })

        val maleGym = PersonalizedWorkoutGenerator.generate(profile(3).copy(trainingProfile = "Masculino"), 33L)
        assertFalse(maleGym.any { plan -> plan.exercises.any { it.name == "Abdução de quadril" } })
    }

    @Test
    fun femaleProfileSchedulesCardioAndAbdomenAtLeastThreeTimesForFourToSixDays() {
        (4..6).forEach { days ->
            val plans = PersonalizedWorkoutGenerator.generate(
                profile(days).copy(trainingProfile = "Feminino"), 40L + days
            )
            val cardioSessions = plans.count { plan ->
                plan.exercises.any { it.name in setOf("Bicicleta ergométrica", "Marcha estacionária") }
            }
            val abdomenSessions = plans.count { plan ->
                plan.exercises.any { it.muscle.contains("abdômen", ignoreCase = true) || it.name in setOf("Abdominal crunch", "Bird dog", "Superman") }
            }
            assertTrue("Cardio feminino em $days dias: $cardioSessions", cardioSessions >= 3)
            assertTrue("Abdômen feminino em $days dias: $abdomenSessions", abdomenSessions >= 3)
        }
    }

    @Test
    fun accessorySessionsStayBalancedAndRespectTheTrainingProfile() {
        assertEquals(setOf(0, 2), PersonalizedWorkoutGenerator.accessoryTrainingDays(4, "Masculino"))
        assertEquals(setOf(0, 2, 3), PersonalizedWorkoutGenerator.accessoryTrainingDays(4, "Feminino"))
        assertEquals(setOf(0, 2, 4), PersonalizedWorkoutGenerator.accessoryTrainingDays(5, "Feminino"))
        assertEquals(setOf(0, 2, 4), PersonalizedWorkoutGenerator.accessoryTrainingDays(6, "Feminino"))
    }

    @Test
    fun everyFitnessGoalUsesTheSameSafeMuscleSeparation() {
        FitnessGoals.all.forEach { goal ->
            (2..6).forEach { days ->
                val plans = PersonalizedWorkoutGenerator.generate(profile(days, goal), 20L + days)
                assertEquals("$goal / $days dias", days, plans.size)
                assertSafeWeeklySplit(plans)
            }
        }
    }

    @Test
    fun exerciseRotationDoesNotChangeTheMuscleGroupsOrTheirOrder() {
        val revised = profile(3).copy(planRevision = 1)
        val plans = PersonalizedWorkoutGenerator.generate(revised, 17L)
        assertEquals(listOf("Costas e bíceps", "Pernas", "Peito, ombros e tríceps"), plans.map { it.name })
        assertEquals(listOf("Costas", "Bíceps"), WorkoutMuscleGroups.primaryLabels(plans[0].exercises))
        assertEquals(listOf("Pernas"), WorkoutMuscleGroups.primaryLabels(plans[1].exercises))
        assertEquals(listOf("Peito", "Ombros", "Tríceps"), WorkoutMuscleGroups.primaryLabels(plans[2].exercises))
    }

    @Test
    fun homePplKeepsTheSamePushPullLegsMusclePairingWithoutGymEquipment() {
        val home = profile(3).copy(trainingPlace = "Em casa")
        val plans = PersonalizedWorkoutGenerator.generate(home, 16L)
        assertEquals(listOf("Costas", "Bíceps"), WorkoutMuscleGroups.primaryLabels(plans[0].exercises))
        assertEquals(listOf("Pernas"), WorkoutMuscleGroups.primaryLabels(plans[1].exercises))
        assertEquals(listOf("Peito", "Ombros", "Tríceps"), WorkoutMuscleGroups.primaryLabels(plans[2].exercises))
        assertTrue(plans.first().exercises.map { it.name }.distinct().size >= 5)
        assertTrue(plans.flatMap { it.exercises }.none { it.equipment == "Polia" || it.equipment == "Máquina" })
    }

    private fun assertSafeWeeklySplit(plans: List<WorkoutPlan>) {
        val groups = plans.map { WorkoutMuscleGroups.primaryLabels(it.exercises) }
        groups.forEachIndexed { index, dayGroups ->
            assertTrue("${plans[index].name} excedeu três grupos: $dayGroups", dayGroups.size <= 3)
            if (index > 0) {
                val overlap = groups[index - 1].intersect(dayGroups.toSet())
                assertTrue("${plans[index - 1].name} e ${plans[index].name} repetem $overlap em dias consecutivos", overlap.isEmpty())
            }
        }
        val weeklyExposure = groups.flatten().groupingBy { it }.eachCount()
        weeklyExposure.forEach { (group, count) ->
            assertTrue("$group aparece $count vezes; o limite é duas", count <= 2)
        }
        assertFalse(groups.any { it.contains("Corpo inteiro") })
    }
}
