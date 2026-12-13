package com.example.fypcompanion.util

import kotlin.math.roundToInt

/** Pure functions with no Android dependencies, so they are easy to unit test. */
object ProgressCalculator {

    /** Percentage of milestones completed, rounded to a whole number (0-100). */
    fun percentComplete(completed: Int, total: Int): Int {
        if (total <= 0) return 0
        val safeCompleted = completed.coerceIn(0, total)
        return ((safeCompleted * 100.0) / total).roundToInt()
    }

    /** A milestone is overdue if it is not complete and its due date has passed. */
    fun isOverdue(dueDate: Long, isComplete: Boolean, now: Long): Boolean =
        !isComplete && dueDate < now
}
