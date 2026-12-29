package com.lonelyfit.app.data

import java.time.LocalDate
import java.time.ZoneId


/** One suggested calendar slot. A null plan on a rest slot means no workout is scheduled. */
data class WeeklyWorkoutSlot(
    val weekday: String,
    val plan: WorkoutPlan?,
    val isPreferredRestDay: Boolean = false,
    val isRestDay: Boolean = false,
    val status: String = "PROGRAMADO"
)

/** Circular order and user-configurable weekly calendar for personalized routines. */
object WorkoutSequence {
    val weekdays = listOf("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo")

    fun ordered(plans: List<WorkoutPlan>): List<WorkoutPlan> =
        plans.filter { it.isPersonalized }
            .sortedBy { plan -> plan.id.substringAfterLast('-').toIntOrNull() ?: Int.MAX_VALUE }

    /**
     * Returns the next scheduled personalized sessions in circular routine order.
     * The saved next-plan id is the anchor so Home always reflects the same sequence
     * that the workout completion flow advances.
     */
    fun upcomingPlans(
        plans: List<WorkoutPlan>,
        nextPlanId: String?,
        limit: Int = 3
    ): List<WorkoutPlan> {
        val sequence = ordered(plans)
        if (sequence.isEmpty() || limit <= 0) return emptyList()
        val savedIndex = sequence.indexOfFirst { it.id == nextPlanId }
        val startIndex = savedIndex.takeIf { it >= 0 } ?: 0
        val count = minOf(limit, sequence.size)
        return List(count) { offset -> sequence[(startIndex + offset) % sequence.size] }
    }

    /**
     * Default rest days are the complement of the most evenly-spaced training days,
     * while keeping the legacy preferred day reserved. This also migrates profiles
     * created before the app supported multiple fixed rest days.
     */
    fun defaultRestDays(daysPerWeek: Int, preferredRestDay: String = "Domingo"): List<String> {
        val trainingCount = daysPerWeek.coerceIn(2, 6)
        val preferredIndex = weekdayIndex(preferredRestDay)
        val trainingDays = chooseTrainingDays(trainingCount, preferredIndex).toSet()
        return weekdays.indices.filterNot { it in trainingDays }.map(weekdays::get)
    }

    /**
     * Returns exactly 7 - daysPerWeek fixed rest days. Existing selections are kept
     * whenever possible; the legacy preferred day is retained when the selection
     * must shrink, and evenly-spaced defaults fill any newly required rest days.
     */
    fun normalizeRestDays(
        daysPerWeek: Int,
        selectedRestDays: List<String>,
        preferredRestDay: String = "Domingo"
    ): List<String> {
        val required = 7 - daysPerWeek.coerceIn(2, 6)
        val validSelection = selectedRestDays
            .mapNotNull { selected -> weekdays.firstOrNull { it.equals(selected.trim(), ignoreCase = true) } }
            .distinct()
        val preferred = weekdays[weekdayIndex(preferredRestDay)]
        val result = linkedSetOf<String>()

        if (validSelection.size >= required) {
            if (preferred in validSelection) result += preferred
            validSelection.forEach { if (result.size < required) result += it }
        } else {
            validSelection.forEach { result += it }
            if (result.size < required && preferred !in result) result += preferred
            defaultRestDays(daysPerWeek, preferred).forEach {
                if (result.size < required) result += it
            }
            weekdays.forEach {
                if (result.size < required) result += it
            }
        }
        return weekdays.filter { it in result }
    }

    /**
     * Maps one routine to the seven weekdays. Every non-training day is explicitly
     * a fixed rest day; there is no separate "recovery" category that silently
     * increases the number of days off beyond the user's chosen weekly frequency.
     */
    fun weeklySlots(
        plans: List<WorkoutPlan>,
        daysPerWeek: Int,
        preferredRestDay: String = "Domingo",
        fixedRestDays: List<String> = emptyList()
    ): List<WeeklyWorkoutSlot> {
        val orderedPlans = ordered(plans)
        val trainingCount = daysPerWeek.coerceIn(2, 6)
        val normalizedRestDays = normalizeRestDays(trainingCount, fixedRestDays, preferredRestDay)
        val restDays = normalizedRestDays.toSet()
        val requestedPrimary = weekdays[weekdayIndex(preferredRestDay)]
        val primaryRestDay = if (requestedPrimary in restDays) requestedPrimary else normalizedRestDays.firstOrNull() ?: weekdays.last()
        var planIndex = 0

        return weekdays.map { weekday ->
            val isRestDay = weekday in restDays
            val plan = if (!isRestDay) orderedPlans.getOrNull(planIndex++) else null
            WeeklyWorkoutSlot(
                weekday = weekday,
                plan = plan,
                isPreferredRestDay = weekday == primaryRestDay,
                isRestDay = isRestDay
            )
        }
    }

    private fun weekdayIndex(day: String): Int =
        weekdays.indexOfFirst { it.equals(day.trim(), ignoreCase = true) }.takeIf { it >= 0 } ?: weekdays.lastIndex

    private fun chooseTrainingDays(count: Int, restIndex: Int): List<Int> {
        val candidates = weekdays.indices.filter { it != restIndex }
        val targetGap = 7.0 / count
        var best: List<Int>? = null
        var bestScore = Double.POSITIVE_INFINITY

        fun consider(selected: List<Int>) {
            if (selected.size != count) return
            val gaps = selected.indices.map { position ->
                val current = selected[position]
                val next = selected[(position + 1) % selected.size]
                if (position == selected.lastIndex) next + 7 - current else next - current
            }
            val variance = gaps.sumOf { gap -> (gap - targetGap) * (gap - targetGap) }
            val adjacentFlags = gaps.map { it == 1 }
            val maxAdjacentChain = if (adjacentFlags.all { it }) {
                adjacentFlags.size
            } else {
                (adjacentFlags + adjacentFlags).fold(0 to 0) { (bestRun, currentRun), adjacent ->
                    if (adjacent) {
                        val nextRun = currentRun + 1
                        maxOf(bestRun, nextRun) to nextRun
                    } else bestRun to 0
                }.first.coerceAtMost(adjacentFlags.size)
            }
            val adjacentPenalty = gaps.count { it == 1 } * 0.0001 + maxAdjacentChain * 0.002
            val score = variance + adjacentPenalty
            val previous = best
            val lexicographicallyEarlier = if (previous == null) {
                true
            } else {
                val firstDifference = selected.indices.firstOrNull { selected[it] != previous[it] }
                firstDifference != null && selected[firstDifference] < previous[firstDifference]
            }
            if (score < bestScore - 1e-9 || (kotlin.math.abs(score - bestScore) <= 1e-9 && lexicographicallyEarlier)) {
                best = selected.toList()
                bestScore = score
            }
        }

        fun enumerate(start: Int, selected: MutableList<Int>) {
            if (selected.size == count) {
                consider(selected)
                return
            }
            val stillNeeded = count - selected.size
            for (position in start..(candidates.size - stillNeeded)) {
                selected += candidates[position]
                enumerate(position + 1, selected)
                selected.removeAt(selected.lastIndex)
            }
        }

        enumerate(0, mutableListOf())
        return best.orEmpty()
    }

    /** Pure Monday-first projection. Past dates report history; today/future follow the saved pointer. */
    fun projectWeek(
        today: LocalDate,
        plans: List<WorkoutPlan>,
        pointerId: String?,
        fixedRestDays: List<String>,
        lastResolvedDate: String?,
        logs: List<WorkoutLog>,
        daysPerWeek: Int = ordered(plans).size,
        preferredRestDay: String = "Domingo"
    ): List<WeeklyWorkoutSlot> {
        val routine = ordered(plans)
        if (routine.isEmpty()) return weekdays.map { day ->
            WeeklyWorkoutSlot(day, null, isRestDay = true, status = "FOLGA")
        }
        val rest = normalizeRestDays(daysPerWeek, fixedRestDays, preferredRestDay).toSet()
        val weekStart = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val resolvedToday = lastResolvedDate == today.toString()
        var pointer = routine.indexOfFirst { it.id == pointerId }.takeIf { it >= 0 } ?: 0
        val zone = ZoneId.systemDefault()
        val logsByDate = logs.groupBy { log ->
            java.time.Instant.ofEpochMilli(log.endedAt).atZone(zone).toLocalDate()
        }
        return weekdays.mapIndexed { index, weekday ->
            val date = weekStart.plusDays(index.toLong())
            val isRest = weekday in rest
            val dayLogs = logsByDate[date].orEmpty()
            val completed = dayLogs.maxByOrNull { it.endedAt }
            when {
                isRest && date.isBefore(today) -> WeeklyWorkoutSlot(weekday, null, isRestDay = true, status = if (completed != null) "FEITO NA FOLGA" else "FOLGA")
                isRest && date == today -> WeeklyWorkoutSlot(weekday, null, isRestDay = true, status = if (completed != null) "FEITO NA FOLGA" else "FOLGA")
                isRest -> WeeklyWorkoutSlot(weekday, null, isRestDay = true, status = "FOLGA")
                date.isBefore(today) -> {
                    val loggedPlan = completed?.let { log -> routine.firstOrNull { it.id == log.planId } ?: routine.firstOrNull { it.name == log.planName } }
                    WeeklyWorkoutSlot(weekday, loggedPlan, status = if (completed != null) "FEITO" else "NÃO FEITO")
                }
                date == today && resolvedToday -> {
                    val loggedPlan = completed?.let { log -> routine.firstOrNull { it.id == log.planId } ?: routine.firstOrNull { it.name == log.planName } }
                    WeeklyWorkoutSlot(weekday, loggedPlan, status = if (completed != null) "FEITO" else "PULADO")
                }
                else -> {
                    val plan = routine[pointer % routine.size]
                    pointer = (pointer + 1) % routine.size
                    WeeklyWorkoutSlot(weekday, plan, status = if (date == today) "PENDENTE" else "PREVISTO")
                }
            }
        }
    }

    fun nextAfter(completedPlan: WorkoutPlan, allPlans: List<WorkoutPlan>): WorkoutPlan? {
        if (!completedPlan.isPersonalized) return null
        val sequence = ordered(allPlans)
        if (sequence.isEmpty()) return null
        val index = sequence.indexOfFirst { it.id == completedPlan.id }
        return if (index < 0) sequence.first() else sequence[(index + 1) % sequence.size]
    }
}
