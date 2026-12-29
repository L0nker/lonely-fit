package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WorkoutSequenceTest {
    @Test
    fun personalizedPlansAdvanceAndWrapBackToA() {
        val plans = listOf(plan(1), plan(2), plan(3))
        assertEquals("Treino B", WorkoutSequence.nextAfter(plans[0], plans)?.name)
        assertEquals("Treino C", WorkoutSequence.nextAfter(plans[1], plans)?.name)
        assertEquals("Treino A", WorkoutSequence.nextAfter(plans[2], plans)?.name)
    }

    @Test
    fun upcomingPlansFollowTheSavedNextSessionAndWrapInRoutineOrder() {
        val plans = listOf(plan(3), plan(1), plan(2))
        assertEquals(
            listOf("Treino B", "Treino C", "Treino A"),
            WorkoutSequence.upcomingPlans(plans, "personalized-100-2", limit = 3).map { it.name }
        )
    }

    @Test
    fun upcomingPlansFallBackToTheFirstSessionWhenTheSavedIdIsMissing() {
        val plans = listOf(plan(2), plan(1), plan(3))
        assertEquals(
            listOf("Treino A", "Treino B"),
            WorkoutSequence.upcomingPlans(plans, "deleted-plan", limit = 2).map { it.name }
        )
        assertTrue(WorkoutSequence.upcomingPlans(plans, null, limit = 0).isEmpty())
    }

    @Test
    fun upcomingPlansOnlyShowTheAppGeneratedPersonalizedRoutine() {
        val builtIn = plan(9).copy(id = "built-in", name = "Treino pronto", isPersonalized = false)
        val upcoming = WorkoutSequence.upcomingPlans(listOf(builtIn, plan(1), plan(2)), "personalized-100-1", limit = 6)
        assertEquals(listOf("Treino A", "Treino B"), upcoming.map { it.name })
    }

    @Test
    fun defaultRestDayIsReservedAndThreeTrainingDaysAreBalanced() {
        val slots = WorkoutSequence.weeklySlots((1..3).map(::plan), 3)
        assertEquals(7, slots.size)
        assertEquals(listOf("Segunda", "Quarta", "Sexta"), slots.filter { it.plan != null }.map { it.weekday })
        assertEquals("Domingo", slots.single { it.isPreferredRestDay }.weekday)
        assertEquals(4, slots.count { it.plan == null })
        assertEquals(4, slots.count { it.isRestDay })
        assertEquals(listOf("Treino A", "Treino B", "Treino C"), slots.mapNotNull { it.plan?.name })
    }

    @Test
    fun fourAndFiveDaySchedulesSpreadSessionsWithoutUsingThePreferredRestDay() {
        val four = WorkoutSequence.weeklySlots((1..4).map(::plan), 4)
        assertEquals(listOf("Segunda", "Terça", "Quinta", "Sábado"), four.filter { it.plan != null }.map { it.weekday })
        assertEquals(3, four.count { it.plan == null })

        val five = WorkoutSequence.weeklySlots((1..5).map(::plan), 5)
        assertEquals(listOf("Segunda", "Terça", "Quarta", "Sexta", "Sábado"), five.filter { it.plan != null }.map { it.weekday })
        assertEquals(2, five.count { it.plan == null })
    }

    @Test
    fun selectedRestDayIsNeverScheduledAndIsPersistentlyMarkedForEveryWeekday() {
        val plans = (1..3).map(::plan)
        WorkoutSequence.weekdays.forEach { restDay ->
            val slots = WorkoutSequence.weeklySlots(plans, 3, restDay)
            val selectedRest = slots.single { it.isPreferredRestDay }
            assertEquals(restDay, selectedRest.weekday)
            assertEquals(null, selectedRest.plan)
            assertEquals(3, slots.count { it.plan != null })
            assertEquals(4, slots.count { it.plan == null })
            assertEquals(4, slots.count { it.isRestDay })
            assertFalse(slots.any { it.weekday == restDay && it.plan != null })
        }
    }

    @Test
    fun twoAndSixDaySchedulesAlwaysShowAllSevenDays() {
        assertEquals(7, WorkoutSequence.weeklySlots(listOf(plan(1), plan(2)), 2).size)
        val six = WorkoutSequence.weeklySlots((1..6).map(::plan), 6)
        assertEquals(7, six.size)
        assertEquals(1, six.count { it.plan == null })
        assertEquals("Domingo", six.single { it.plan == null }.weekday)
    }


    @Test
    fun sixTrainingDaysProduceExactlyOneUserSelectedFixedRestDay() {
        val plans = (1..6).map(::plan)
        val slots = WorkoutSequence.weeklySlots(plans, 6, "Quarta", listOf("Quarta"))
        assertEquals(6, slots.count { it.plan != null })
        assertEquals(1, slots.count { it.isRestDay })
        assertEquals(listOf("Quarta"), slots.filter { it.isRestDay }.map { it.weekday })
    }

    @Test
    fun fourTrainingDaysProduceExactlyThreeUserSelectedFixedRestDays() {
        val plans = (1..4).map(::plan)
        val fixedDays = listOf("Terça", "Quinta", "Domingo")
        val slots = WorkoutSequence.weeklySlots(plans, 4, "Domingo", fixedDays)
        assertEquals(4, slots.count { it.plan != null })
        assertEquals(3, slots.count { it.isRestDay })
        assertEquals(fixedDays, slots.filter { it.isRestDay }.map { it.weekday })
        assertEquals(listOf("Segunda", "Quarta", "Sexta", "Sábado"), slots.filter { it.plan != null }.map { it.weekday })
    }

    @Test
    fun legacySinglePreferredRestDayIsExpandedToTheRequiredNumberOfRestDays() {
        val fourDayRestList = WorkoutSequence.normalizeRestDays(4, emptyList(), "Domingo")
        assertEquals(3, fourDayRestList.size)
        assertTrue("Domingo" in fourDayRestList)
        val sixDayRestList = WorkoutSequence.normalizeRestDays(6, emptyList(), "Sábado")
        assertEquals(listOf("Sábado"), sixDayRestList)
    }

    @Test
    fun changingWeeklyFrequencyPreservesExistingRestDaysAndAdjustsTheCount() {
        val selected = listOf("Terça", "Quinta", "Domingo")
        val sixDays = WorkoutSequence.normalizeRestDays(6, selected, "Domingo")
        assertEquals(listOf("Domingo"), sixDays)
        val threeDays = WorkoutSequence.normalizeRestDays(3, sixDays, "Domingo")
        assertEquals(4, threeDays.size)
        assertTrue("Domingo" in threeDays)
    }

    @Test
    fun projectWeekKeepsFixedRestDaysAndAssignsCircularPointerAcrossTrainingDays() {
        val plans = (1..3).map(::plan)
        val monday = LocalDate.of(2026, 12, 7)
        val slots = WorkoutSequence.projectWeek(
            today = monday, plans = plans, pointerId = plans[1].id,
            fixedRestDays = listOf("Quarta", "Sexta", "Domingo"),
            lastResolvedDate = null, logs = emptyList(), daysPerWeek = 4
        )
        assertEquals(listOf("Treino B", "Treino C", "Treino A", "Treino B"), slots.mapNotNull { it.plan?.name })
        assertTrue(slots.single { it.weekday == "Quarta" }.isRestDay)
        assertTrue(slots.single { it.weekday == "Sexta" }.isRestDay)
    }

    @Test
    fun projectWeekFallsBackToFirstPlanForInvalidPointer() {
        val plans = (1..2).map(::plan)
        val slots = WorkoutSequence.projectWeek(
            LocalDate.of(2026, 12, 7), plans, "removed-id", listOf("Terça", "Quinta", "Sábado", "Domingo"),
            null, emptyList(), 3
        )
        assertEquals("Treino A", slots.first { it.plan != null }.plan?.name)
    }

    @Test
    fun noMissesOnMondayMatchesTheExistingWeeklyDistribution() {
        val plans = (1..4).map(::plan)
        val monday = LocalDate.of(2026, 12, 7)
        val restDays = WorkoutSequence.defaultRestDays(4)
        val current = WorkoutSequence.weeklySlots(plans, 4, "Domingo", restDays)
        val projected = WorkoutSequence.projectWeek(monday, plans, plans.first().id, restDays, null, emptyList(), 4)
        assertEquals(current.map { it.plan?.id }, projected.map { it.plan?.id })
    }

    @Test
    fun missedYesterdayKeepsPendingWorkoutForToday() {
        val plans = (1..3).map(::plan)
        val today = LocalDate.of(2026, 12, 9) // Wednesday
        val slots = WorkoutSequence.projectWeek(today, plans, plans[0].id,
            listOf("Quinta", "Sexta", "Sábado", "Domingo"), null, emptyList(), 3)
        assertEquals("Treino A", slots.first { it.weekday == "Quarta" }.plan?.name)
    }

    @Test
    fun missedLastTrainingDayBeforeFixedRestCarriesIntoNextWeek() {
        val plans = (1..5).map(::plan)
        val monday = LocalDate.of(2026, 12, 7)
        val slots = WorkoutSequence.projectWeek(monday, plans, plans[4].id,
            listOf("Sábado", "Domingo"), null, emptyList(), 5)
        assertEquals("Treino E", slots.first { it.weekday == "Segunda" }.plan?.name)
        assertTrue(slots.single { it.weekday == "Sábado" }.isRestDay)
    }

    @Test
    fun trainingOnFixedRestDayLeavesRestDayAndUsesNextPointerOnNextTrainingDay() {
        val plans = (1..3).map(::plan)
        val wednesday = LocalDate.of(2026, 12, 9)
        val endAt = wednesday.atTime(12, 45).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val log = WorkoutLog("log", "Treino A", endAt - 45 * 60_000L, 45,
            emptyList(), plans[0].id, endAt)
        val slots = WorkoutSequence.projectWeek(wednesday, plans, plans[1].id,
            listOf("Quarta", "Sexta", "Sábado", "Domingo"), wednesday.toString(), listOf(log), 3)
        assertTrue(slots.single { it.weekday == "Quarta" }.isRestDay)
        assertEquals("FEITO NA FOLGA", slots.single { it.weekday == "Quarta" }.status)
        assertEquals("Treino B", slots.first { it.weekday == "Quinta" }.plan?.name)
    }

    @Test
    fun skipResolvesTodayButStartingAloneDoesNot() {
        val plans = (1..3).map(::plan)
        val today = LocalDate.of(2026, 12, 7)
        val notResolved = WorkoutSequence.projectWeek(today, plans, plans[0].id,
            listOf("Quinta", "Sexta", "Sábado", "Domingo"), null, emptyList(), 3)
        val skipped = WorkoutSequence.projectWeek(today, plans, plans[1].id,
            listOf("Quinta", "Sexta", "Sábado", "Domingo"), today.toString(), emptyList(), 3)
        assertEquals("PENDENTE", notResolved.first().status)
        assertEquals("PULADO", skipped.first().status)
        assertEquals("Treino B", skipped.first { it.weekday == "Terça" }.plan?.name)
    }

    @Test
    fun sessionEndingAfterMidnightIsRecordedOnEndDate() {
        val plans = (1..3).map(::plan)
        val start = java.time.Instant.parse("2026-12-07T23:50:00Z").toEpochMilli()
        val end = java.time.Instant.parse("2026-12-08T00:25:00Z").toEpochMilli()
        val endDate = java.time.Instant.ofEpochMilli(end).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val log = WorkoutLog("night", "Treino A", start, 35, emptyList(), plans[0].id, end)
        val slots = WorkoutSequence.projectWeek(endDate, plans, plans[1].id,
            listOf("Quinta", "Sexta", "Sábado", "Domingo"), endDate.toString(), listOf(log), 3)
        val endedWeekday = WorkoutSequence.weekdays[endDate.dayOfWeek.value - 1]
        assertEquals("FEITO", slots.single { it.weekday == endedWeekday }.status)
    }

    @Test
    fun pointerWrapsAcrossWeekBoundaryForSixTrainingDays() {
        val plans = (1..6).map(::plan)
        val monday = LocalDate.of(2026, 12, 7)
        val slots = WorkoutSequence.projectWeek(monday, plans, plans[5].id,
            listOf("Domingo"), null, emptyList(), 6)
        assertEquals(listOf("Treino F", "Treino A", "Treino B", "Treino C", "Treino D", "Treino E"), slots.mapNotNull { it.plan?.name })
        assertTrue(slots.single { it.weekday == "Domingo" }.isRestDay)
    }

    @Test
    fun nonPersonalizedPlanDoesNotEnterTheRoutineSequence() {
        val personal = plan(1)
        val independent = personal.copy(id = "free-plan", isPersonalized = false)
        assertEquals(null, WorkoutSequence.nextAfter(independent, listOf(personal, independent)))
    }

    private fun plan(index: Int) = WorkoutPlan(
        id = "personalized-100-$index", name = "Treino ${('A'.code + index - 1).toChar()}",
        split = "ABC", goal = "Hipertrofia", level = "Iniciante", durationMinutes = 40,
        days = "3x", description = "Ficha", exercises = emptyList(),
        isCustom = true, isPersonalized = true
    )
}
