package com.example.fypcompanion.util

/** Pure date helpers so the countdown logic can be unit tested without Android. */
object DateRules {
    const val ONE_DAY_MS = 86_400_000L

    /** Whole days from [now] until [target]. Negative if the target has passed. */
    fun daysUntil(target: Long, now: Long): Long = (target - now).floorDiv(ONE_DAY_MS)

    /** The date picker gives the start of a day; this returns the last millisecond of that day. */
    fun endOfDay(dayStartMillis: Long): Long = dayStartMillis + ONE_DAY_MS - 1
}
