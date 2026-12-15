package com.example.fypcompanion.util

/** Pure scheduling rules for milestone reminders, so they can be unit tested. */
object ReminderRules {
    const val LEAD_TIME_MS = DateRules.ONE_DAY_MS // remind one day before the deadline

    /**
     * Milliseconds to wait before showing the reminder, or null if the deadline has already
     * passed (nothing useful to remind about). If the reminder time has passed but the
     * deadline has not, the delay is 0 so the reminder fires straight away.
     */
    fun reminderDelayMs(dueDate: Long, now: Long, leadTimeMs: Long = LEAD_TIME_MS): Long? {
        if (dueDate <= now) return null
        return maxOf(0L, dueDate - leadTimeMs - now)
    }
}
