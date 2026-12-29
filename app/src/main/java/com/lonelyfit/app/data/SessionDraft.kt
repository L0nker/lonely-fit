package com.lonelyfit.app.data

data class SessionSetDraft(val weight: String, val reps: String, val done: Boolean)

data class SessionDraft(
    val plan: WorkoutPlan,
    val startedAt: Long,
    val rows: List<List<SessionSetDraft>>,
    val skipped: Set<Int>
) {
    companion object {
        const val MAX_AGE_MILLIS = 12L * 60 * 60 * 1000
    }
}
